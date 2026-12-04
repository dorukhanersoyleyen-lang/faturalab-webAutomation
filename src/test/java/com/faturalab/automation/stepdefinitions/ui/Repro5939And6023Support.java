package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.utils.HolidayCalendar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * #5939 + #6023 fix-dogrulama senaryosu icin yardimcilar: runtime XML uretimi, dev DB okuma
 * (yalniz cleanup'ta DELETE) ve dev2log pencere taramasi (python subprocess, salt-okuma).
 */
final class Repro5939And6023Support {

    private static final Logger log = LogManager.getLogger(Repro5939And6023Support.class);

    static final long COMPANY_ID = 1049L;      // TpcD MUHENDISLIK MUSAVIRLIK
    static final long FACTORING_ID = 62L;      // Denizbank A.S.
    static final String QA_ROOT = "C:\\Users\\dorukhane\\Desktop\\v2_QA";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    private Repro5939And6023Support() {
    }

    // ─── XML uretimi ─────────────────────────────────────────────────────────

    /** Sablondan benzersiz numarali XML uretir; dosya yolunu doner. suffix: "1" / "2". */
    static String[] generateXml(String templateResource, String suffix, LocalDate due) throws Exception {
        String template = readResource("testdata/" + templateResource);
        LocalDateTime now = LocalDateTime.now().minusMinutes(2);
        String invoiceId = "TPC" + LocalDateTime.now().format(STAMP) + suffix;
        String content = template
                .replace("{INVOICE_ID}", invoiceId)
                .replace("{UUID}", UUID.randomUUID().toString().toUpperCase())
                .replace("{ISSUE_DATE}", now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .replace("{ISSUE_TIME}", now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .replace("{DUE_DATE}", due.format(DateTimeFormatter.ISO_LOCAL_DATE));
        File dir = new File("target/test-data");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("target/test-data olusturulamadi");
        }
        File xml = new File(dir, invoiceId + ".xml");
        Files.write(xml.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return new String[]{invoiceId, xml.getAbsolutePath()};
    }

    /** 2027-01-21 (Persembe) varsayilan vade; is gunu degilse sonraki is gunu. */
    static LocalDate resolveDueDate() {
        LocalDate due = LocalDate.of(2027, 1, 21);
        return HolidayCalendar.isBusinessDay(due) ? due : HolidayCalendar.nextBusinessDay(due);
    }

    private static String readResource(String path) throws Exception {
        URL url = Repro5939And6023Support.class.getClassLoader().getResource(path);
        if (url != null) {
            try (InputStream in = url.openStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        return new String(Files.readAllBytes(Paths.get("src/test/resources/" + path)), StandardCharsets.UTF_8);
    }

    // ─── DB ──────────────────────────────────────────────────────────────────

    private static Connection connect() throws Exception {
        return DriverManager.getConnection(ConfigReader.getProperty("loadtest.db.url"),
                ConfigReader.getProperty("loadtest.db.user"), ConfigReader.getProperty("loadtest.db.password"));
    }

    /** Salt-okunur sorgu; satirlar kolon->metin map'i. */
    static List<Map<String, String>> query(String sql, Object... params) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (Connection c = connect()) {
            c.setReadOnly(true);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData md = rs.getMetaData();
                    while (rs.next()) {
                        Map<String, String> row = new LinkedHashMap<>();
                        for (int i = 1; i <= md.getColumnCount(); i++) {
                            Object v = rs.getObject(i);
                            row.put(md.getColumnLabel(i), v == null ? null : String.valueOf(v));
                        }
                        rows.add(row);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("DB sorgusu basarisiz: " + e.getMessage() + " | " + sql, e);
        }
        return rows;
    }

    static long contractCount() {
        return Long.parseLong(query("SELECT count(*) AS c FROM contract WHERE companyid = ?", COMPANY_ID)
                .get(0).get("c"));
    }

    /** SADECE @After temizligi: test firmasinin (1049) sozlesmelerini siler. Silinen satir sayisini doner. */
    static int deleteTestCompanyContracts() {
        try (Connection c = connect()) {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM contract WHERE companyid = ?")) {
                ps.setLong(1, COMPANY_ID);
                return ps.executeUpdate();
            }
        } catch (Exception e) {
            throw new RuntimeException("contract temizligi basarisiz: " + e.getMessage(), e);
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    // ─── Graylog (dev2log, salt-okuma) ───────────────────────────────────────

    /** python scripts/utils/graylog_5939_6023_window.py; cikti JSON metnini doner (hata halinde aciklama). */
    static String graylogWindow(String fromTr, String toTr, Path outFile) {
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add("python");
            cmd.add("scripts/utils/graylog_5939_6023_window.py");
            cmd.add("--from");
            cmd.add(fromTr);
            if (toTr != null) {
                cmd.add("--to");
                cmd.add(toTr);
            }
            cmd.add("--out");
            cmd.add(outFile.toString());
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(new File(QA_ROOT));
            pb.environment().put("PYTHONIOENCODING", "utf-8");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!p.waitFor(180, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return "{\"hata\":\"graylog script zaman asimi\"}";
            }
            if (Files.exists(outFile)) {
                return new String(Files.readAllBytes(outFile), StandardCharsets.UTF_8);
            }
            return "{\"hata\":\"cikti dosyasi yok\",\"stdout\":" + quote(out) + "}";
        } catch (Exception e) {
            log.warn("graylogWindow: {}", e.getMessage());
            return "{\"hata\":" + quote(String.valueOf(e.getMessage())) + "}";
        }
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "'").replace("\n", " ") + "\"";
    }
}
