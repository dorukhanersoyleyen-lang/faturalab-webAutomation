package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * #5379 / #6032 repro senaryolari icin ortak yardimci: adim iskeleti (kanit dosyasi + screenshot +
 * checkpoint), soft kontroller, DOM/JS yardimcilari, dev DB okuma ve dev2log pencere taramasi.
 * Senaryo basina bir ornek (instance durumu senaryoya ozeldir).
 */
final class ReproKit {

    private static final Logger log = LogManager.getLogger(ReproKit.class);

    static final String QA_ROOT = Repro5939And6023Support.QA_ROOT;
    static final ZoneId TR = ZoneId.of("Europe/Istanbul");
    static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static final String PRELUDE =
            "function fold(s){return (s||'').replace(/[İıI]/g,'i').replace(/[şŞ]/g,'s')"
                    + ".replace(/[ğĞ]/g,'g').replace(/[üÜ]/g,'u').replace(/[öÖ]/g,'o')"
                    + ".replace(/[çÇ]/g,'c').toLowerCase().replace(/\\s+/g,' ').trim();}"
                    + "function vis(e){var r=e.getBoundingClientRect();return r.width>2&&r.height>2;}"
                    + "function dl(f){var w=f.closest&&f.closest('div.dsn-field');var m=w&&w.querySelector('.dsn-form-field-label__main');return f.label||(m?m.textContent:'')||f.getAttribute('aria-label')||'';}"
                    + "function ovs(){return Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis);}"
                    + "function ovBy(m,ex){var l=ovs().filter(function(o){var t=fold(o.textContent);"
                    + "return t.indexOf(m)>=0&&(!ex||t.indexOf(ex)<0);});return l.length?l[l.length-1]:null;}";

    static final class Check {
        final String step;
        final String task;
        final String label;
        final String status; // PASS | FAIL | WARN
        final String detail;

        Check(String step, String task, String label, String status, String detail) {
            this.step = step;
            this.task = task;
            this.label = label;
            this.status = status;
            this.detail = detail;
        }
    }

    interface Body {
        void run() throws Exception;
    }

    final List<Check> checks = new ArrayList<>();
    private final List<String> evidence = new ArrayList<>();
    private final String tag;
    final Path shotDir;
    final Path reportDir;
    private final Path progress;
    String currentStep = "0";
    /** true iken runStep sonundaki otomatik screenshot atlanir (ornegin kart formu acikken — ekran goruntusu kart verisi icerebilir). */
    boolean noFinalShot;

    ReproKit(String tag, Path shotDir, Path reportDir, Path progress) {
        this.tag = tag;
        this.shotDir = shotDir;
        this.reportDir = reportDir;
        this.progress = progress;
    }

    // ─── hazirlik ────────────────────────────────────────────────────────────

    void prepare(String title) throws IOException {
        prepare(title, true);
    }

    void prepare(String title, boolean cleanStale) throws IOException {
        Files.createDirectories(shotDir);
        Files.createDirectories(reportDir);
        File[] stale = cleanStale ? shotDir.toFile().listFiles((d, n) -> n.startsWith("adim_") || n.startsWith("evidence_")) : null;
        if (stale != null) {
            for (File f : stale) {
                Files.deleteIfExists(f.toPath());
            }
        }
        Files.write(progress, ("# Checkpoint " + title + " (" + now() + ")" + System.lineSeparator())
                .getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static String now() {
        return ZonedDateTime.now(TR).format(TS);
    }

    // ─── kanit / kontrol ─────────────────────────────────────────────────────

    void runStep(String id, String title, boolean critical, Body body) throws Exception {
        currentStep = id;
        evidence.clear();
        evidence("ADIM " + id + " - " + title);
        evidence("Zaman: " + now() + " (UTC+3)");
        Throwable error = null;
        try {
            body.run();
        } catch (Throwable t) {
            error = t;
            check("ortak", "ADIM HATASI: " + t.getClass().getSimpleName(), false, abbreviate(String.valueOf(t.getMessage()), 500));
        } finally {
            try {
                evidence("URL: " + driver().getCurrentUrl());
                evidence("Gorunur toast: " + toasts());
                if (noFinalShot) {
                    evidence("Screenshot: ATLANDI (kart formu acik olabilir — kart verisi goruntuye girmesin)");
                } else {
                    shot(id);
                }
            } catch (Throwable t2) {
                evidence("(kanit toplama hatasi: " + t2 + ")");
            }
            writeText(shotDir.resolve("evidence_adim_" + id + ".txt"), String.join(System.lineSeparator(), evidence));
            progress("Adim " + id + " (" + title + "): " + (error == null ? "OK" : "HATA: "
                    + abbreviate(String.valueOf(error.getMessage()), 300)));
        }
        if (error != null && critical) {
            if (error instanceof Exception) {
                throw (Exception) error;
            }
            throw new RuntimeException(error);
        }
    }

    void check(String task, String label, boolean ok, String detail) {
        checks.add(new Check(currentStep, task, label, ok ? "PASS" : "FAIL", detail));
        evidence((ok ? "[OK]   " : "[FAIL] ") + "[" + task + "] " + label
                + (detail == null || detail.isEmpty() ? "" : " | " + detail));
    }

    void warn(String task, String label, String detail) {
        checks.add(new Check(currentStep, task, label, "WARN", detail));
        evidence("[WARN] [" + task + "] " + label + (detail == null || detail.isEmpty() ? "" : " | " + detail));
    }

    void note(String line) {
        evidence("[NOT]  " + line);
    }

    void evidence(String line) {
        evidence.add(line);
        log.info("[{}-{}] {}", tag, currentStep, line);
    }

    void dumpRows(String title, List<Map<String, String>> rows) {
        evidence("DB " + title + " (" + rows.size() + " satir):");
        for (Map<String, String> r : rows) {
            evidence("  " + r);
        }
    }

    void shot(String name) {
        try {
            // Parola alanlari goruntuye GIRMEZ: ekran goruntusu suresince parola input'lari gizlenir (sonra geri alinir)
            try { js("document.querySelectorAll('input[type=password]').forEach(function(i){i.setAttribute('data-pv-prev',i.style.visibility||'');i.style.visibility='hidden';});return 1;"); } catch (Exception ignored) { }
            File src = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.FILE);
            try { js("document.querySelectorAll('input[data-pv-prev]').forEach(function(i){i.style.visibility=i.getAttribute('data-pv-prev');i.removeAttribute('data-pv-prev');});return 1;"); } catch (Exception ignored) { }
            Path dest = shotDir.resolve("adim_" + name + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            evidence("Screenshot: " + dest.getFileName());
        } catch (Exception e) {
            evidence("Screenshot alinamadi: " + e.getMessage());
        }
    }

    void progress(String line) {
        try {
            Files.write(progress, (now() + " | [" + tag + "] " + line + System.lineSeparator())
                    .getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.warn("progress yazilamadi: {}", e.getMessage());
        }
    }

    void writeText(Path p, String text) {
        try {
            Files.createDirectories(p.getParent());
            Files.write(p, (text + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            log.warn("yazilamadi {}: {}", p, e.getMessage());
        }
    }

    void writeSummary(Path out, String metaJsonFragment) throws IOException {
        StringBuilder sb = new StringBuilder("{\n \"tarih\": \"" + now() + "\",\n");
        sb.append(metaJsonFragment).append(" \"kontroller\": [\n");
        for (int i = 0; i < checks.size(); i++) {
            Check c = checks.get(i);
            sb.append("  {\"adim\": \"").append(c.step).append("\", \"task\": \"").append(c.task)
                    .append("\", \"sonuc\": \"").append(c.status).append("\", \"kontrol\": \"").append(esc(c.label))
                    .append("\", \"detay\": \"").append(esc(c.detail)).append("\"}")
                    .append(i < checks.size() - 1 ? "," : "").append("\n");
        }
        sb.append(" ]\n}\n");
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    List<String> failures() {
        List<String> failed = new ArrayList<>();
        for (Check c : checks) {
            if ("FAIL".equals(c.status)) {
                failed.add("[" + c.task + "] adim " + c.step + ": " + c.label + " | " + c.detail);
            }
        }
        return failed;
    }

    static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "'").replace("\n", " ").replace("\r", " ");
    }

    static String abbreviate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    // ─── DOM / JS ────────────────────────────────────────────────────────────

    WebDriver driver() {
        return DriverManager.getDriver();
    }

    Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver()).executeScript(PRELUDE + script, args);
    }

    /** Script bir WebElement dondurur; gercek Selenium click (stale/intercept halinde 4 deneme). */
    boolean clickElementFrom(String script, Object... args) {
        for (int i = 0; i < 4; i++) {
            try {
                Object el = js(script, args);
                if (!(el instanceof WebElement)) {
                    return false;
                }
                ((WebElement) el).click();
                return true;
            } catch (org.openqa.selenium.StaleElementReferenceException
                    | org.openqa.selenium.ElementClickInterceptedException e) {
                sleep(600);
            }
        }
        return false;
    }

    /** Poll'lu: element gorunene kadar (max sn) tekrar dener. */
    boolean clickElementFromPolled(int seconds, String script, Object... args) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (clickElementFrom(script, args)) {
                return true;
            }
            sleep(700);
        }
        return false;
    }

    static String fold(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('İ', 'i').replace('ı', 'i').replace('I', 'i').replace('ş', 's')
                .replace('Ş', 's').replace('ğ', 'g').replace('Ğ', 'g').replace('ü', 'u')
                .replace('Ü', 'u').replace('ö', 'o').replace('Ö', 'o').replace('ç', 'c')
                .replace('Ç', 'c').toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    String bodyFold() {
        return String.valueOf(js("return fold(document.body?document.body.innerText:'');"));
    }

    /** Gorunur vaadin-notification-card metinleri (birebir). */
    String toasts() {
        try {
            Object o = js("return Array.from(document.querySelectorAll('vaadin-notification-card')).filter(vis)"
                    + ".map(function(c){return (c.textContent||'').replace(/\\s+/g,' ').trim();}).join(' || ');");
            return o == null ? "" : String.valueOf(o);
        } catch (Exception e) {
            return "";
        }
    }

    /** Toast metni belirli bir ifadeyi icerene kadar poll eder (kisa omurlu toast). Bulamazsa son gorulen. */
    String pollToast(String containsFold, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        String last = "";
        while (System.currentTimeMillis() < end) {
            String t = toasts();
            if (!t.isEmpty()) {
                last = t;
                if (fold(t).contains(containsFold)) {
                    return t;
                }
            }
            sleep(300);
        }
        return last;
    }

    String overlaysSummary() {
        return String.valueOf(js("return ovs().map(function(o){return (o.textContent||'').replace(/\\s+/g,' ').trim().substring(0,80);}).join(' || ');"));
    }

    /** Overlay'in metin/buton/grid hucre dokumu (kesif + kanit). */
    String dumpOverlay(String mark, String exclude) {
        Object o = js("var o=ovBy(arguments[0],arguments[1]);if(!o)return 'OVERLAY_YOK';var out=[];"
                + "out.push('TEXT: '+(o.textContent||'').replace(/\\s+/g,' ').trim().substring(0,1200));"
                + "out.push('BUTTONS: '+Array.from(o.querySelectorAll('vaadin-button,button,vaadin-tab')).filter(vis).map(function(b){"
                + "return '['+(b.textContent||'').replace(/\\s+/g,' ').trim()+(b.disabled?',DISABLED':'')+(b.className?',cls='+b.className:'')+']';}).join(' '));"
                + "out.push('CELLS: '+Array.from(o.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,90)"
                + ".map(function(c){var t=(c.textContent||'').replace(/\\s+/g,' ').trim();var bs=c.querySelectorAll('vaadin-button');"
                + "return t.length?t:(bs.length?'<btn>':'');}).filter(function(t){return t.length>0;}).join(' | '));"
                + "return out.join('\\n');", mark, exclude);
        return String.valueOf(o);
    }

    // ─── DB / Graylog ────────────────────────────────────────────────────────

    List<Map<String, String>> db(String sql, Object... params) {
        return Repro5939And6023Support.query(sql, params);
    }

    /** python scripts/utils/graylog_repro_window.py --profile P --from F; cikti JSON metni. */
    String graylog(String profile, String fromTr, String outName) {
        Path outFile = reportDir.resolve(outName);
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add("python");
            cmd.add("scripts/utils/graylog_repro_window.py");
            cmd.add("--profile");
            cmd.add(profile);
            cmd.add("--from");
            cmd.add(fromTr);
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
            return "{\"hata\":\"cikti dosyasi yok\",\"stdout\":\"" + esc(out) + "\"}";
        } catch (Exception e) {
            return "{\"hata\":\"" + esc(String.valueOf(e.getMessage())) + "\"}";
        }
    }

    /** JSON'daki "key": [ ... ] dizisinin eleman sayisi (kabaca "msg" alani sayimi); anahtar yoksa -1. */
    static int countOf(String json, String key) {
        int i = json.indexOf("\"" + key + "\"");
        if (i < 0) {
            return -1;
        }
        int open = json.indexOf('[', i);
        int close = json.indexOf(']', open);
        if (open < 0 || close < open) {
            return -1;
        }
        String body = json.substring(open + 1, close);
        int n = 0;
        int idx = 0;
        while ((idx = body.indexOf("\"msg\"", idx)) >= 0) {
            n++;
            idx += 5;
        }
        return n;
    }
}
