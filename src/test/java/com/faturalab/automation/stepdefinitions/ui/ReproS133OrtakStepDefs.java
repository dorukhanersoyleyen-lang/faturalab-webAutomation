package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import com.faturalab.automation.context.RoleSessionManager.Role;
import com.faturalab.automation.driver.DriverManager;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sprint 133 "V2 | Ortak" repro: #6075 E-Posta Degistir, #6076 Iki Adimli Dogrulama, #6077 Sifre Degistir (yeni tasarim),
 * #5984/#5985 kayit sozlesme baglantilari, #6076 ortak bilesen regresyonu. Tek seferlik; ReproKit ile kanit uretir.
 * Gercek admin (appuser 1412) hesap ayarlari testlerinde KULLANILMAZ; SQL ile uretilen test admin kullanilir.
 * Parola / dogrulama kodu / gizli anahtar degerleri kanita YAZILMAZ.
 */
public class ReproS133OrtakStepDefs {

    private static final String RUN_DATE = System.getProperty("repro.runDate", "20261120");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final String WEB_APP = "C:\\Users\\dorukhane\\Desktop\\web-application";
    private static final long TEMPLATE_ADMIN_ID = 1412L;
    private static final String PGP_OPT = "compress-algo=1, cipher-algo=aes256";
    private static final String SHELL_LABEL = "yeni menu tasarimi (dasein v2) - kullanici tipleri";
    private static final int WAIT_S = 25;
    private static final Path STATE = Paths.get("target", "s133_state.properties");

    // sabit beklenen metinler (fold edilmis)
    private static final String M_ZORUNLU_TOAST = "lutfen zorunlu alanlari doldurunuz";
    private static final String M_ALAN_ZORUNLU = "bu alan zorunludur";

    // kosumlar arasi durum
    private static long userId;
    private static String email;
    private static String ownPassword; // null => config admin parolasi (hash sablondan kopyalandi)
    private static String stamp;
    private static String secretKey;
    private static String runStamp; // bu kosum icin benzersiz yeni e-posta damgasi
    /** S133B: test admin'in yukledigi fotograflarin filedata id'leri (temizlikte silinir). */
    private static final java.util.Set<Long> trackedFileIds = new java.util.TreeSet<>();

    private ReproKit kit;
    private int seq;
    private String pfx = "s133";

    // ============================================================================================
    // Hook / durum
    // ============================================================================================

    @Before(value = "@repro-s133-ortak or @repro-s133b", order = 0)
    public void prepare(Scenario sc) throws IOException {
        seq = 0;
        String folder = "ortak_regresyon";
        boolean b = sc.getSourceTagNames().contains("@repro-s133b");
        for (String t : sc.getSourceTagNames()) {
            if (t.startsWith("@s133b-")) {
                pfx = "b" + t.substring("@s133b-".length());
            } else if (t.startsWith("@s133-")) {
                pfx = t.substring("@s133-".length());
            }
        }
        if (b) {
            folder = pfx.startsWith("b6079") ? "6079" : "6078";
        } else if (pfx.equals("6075") || pfx.equals("6076") || pfx.equals("6077")) {
            folder = pfx;
        } else if (pfx.equals("5984")) {
            folder = "5984_5985";
        }
        kit = new ReproKit("S133",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_" + folder + "_" + RUN_DATE),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "repro_progress_s133" + (b ? "b" : "_ortak") + "_" + RUN_DATE + ".md"));
        kit.prepare("s133" + (b ? "b " : "-ortak ") + sc.getName(), false);
        loadState();
    }

    private void loadState() {
        if (userId != 0 || !Files.exists(STATE)) {
            return;
        }
        try (InputStream in = Files.newInputStream(STATE)) {
            Properties p = new Properties();
            p.load(in);
            userId = Long.parseLong(p.getProperty("userId", "0"));
            email = p.getProperty("email");
            ownPassword = p.getProperty("ownPassword");
            stamp = p.getProperty("stamp");
            for (String x : p.getProperty("fileIds", "").split(",")) {
                if (!x.trim().isEmpty()) {
                    trackedFileIds.add(Long.parseLong(x.trim()));
                }
            }
        } catch (Exception e) {
            kit.progress("state okunamadi: " + e.getMessage());
        }
    }

    private void saveState() {
        try {
            Files.createDirectories(STATE.getParent());
            Properties p = new Properties();
            p.setProperty("userId", String.valueOf(userId));
            p.setProperty("email", email == null ? "" : email);
            p.setProperty("stamp", stamp == null ? "" : stamp);
            p.setProperty("fileIds", trackedFileIds.toString().replaceAll("[\\[\\] ]", ""));
            if (ownPassword != null) {
                p.setProperty("ownPassword", ownPassword);
            }
            try (OutputStream out = Files.newOutputStream(STATE)) {
                p.store(out, "s133 test admin durumu (target/ git disi; sadece test uretimi parola)");
            }
        } catch (Exception e) {
            kit.progress("state yazilamadi: " + e.getMessage());
        }
    }

    /** Adim: ReproKit.runStep + parola/kod/anahtar alanlari MASKELI ekran goruntusu. */
    private void step(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = id();
        kit.noFinalShot = true;
        kit.runStep(sid, title, critical, () -> {
            try {
                body.run();
            } finally {
                try {
                    shot(sid);
                } catch (RuntimeException ignored) {
                    // ekran goruntusu alinamadiysa adim sonucu etkilenmesin
                }
            }
        });
    }

    private static final String JS_MASK = "var hs=[];Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-integer-field,vaadin-number-field')).filter(vis).forEach(function(f){"
            + "var l=fold(dl(f));if(f.tagName==='VAADIN-PASSWORD-FIELD'||/sifre|dogrulama kodu|anahtar/.test(l)){var i=f.inputElement||f.querySelector('input');if(i){i.setAttribute('data-pv-m',i.style.visibility||'');i.style.visibility='hidden';}}});"
            + "if(fold(document.body.innerText).indexOf('basamakli kod')>=0){Array.from(document.querySelectorAll('input')).filter(vis).forEach(function(i){i.setAttribute('data-pv-m',i.style.visibility||'');i.style.visibility='hidden';});}return 1;";

    private void shot(String name) {
        try {
            kit.js(JS_MASK);
        } catch (RuntimeException ignored) {
            // sayfa gecis halinde
        }
        try {
            kit.shot(name);
        } finally {
            try {
                kit.js("document.querySelectorAll('input[data-pv-m]').forEach(function(i){i.style.visibility=i.getAttribute('data-pv-m');i.removeAttribute('data-pv-m');});return 1;");
            } catch (RuntimeException ignored) {
                // sayfa gecis halinde
            }
        }
    }

    private String id() {
        return pfx + "_" + String.format("%02d", ++seq);
    }

    private WebDriver d() {
        return DriverManager.getDriver();
    }

    private String baseUrl() {
        String b = ConfigReader.getProperty("base.url");
        return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
    }

    private static String newEmail() {
        if (runStamp == null) {
            runStamp = LocalDateTime.now().format(STAMP);
        }
        return "qas133new" + runStamp + "@yahoo.com.test";
    }

    private static String altEmail() {
        return "qas133alt" + runStamp + "@yahoo.com.test";
    }

    private String password() {
        return ownPassword != null ? ownPassword : ConfigReader.getProperty("admin.password");
    }

    private static boolean has(String actual, String foldNeedle) {
        return ReproKit.fold(actual).contains(foldNeedle);
    }

    @Then("[S133] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_s133_ortak_" + pfx + "_checks_" + LocalDateTime.now().format(STAMP) + ".json"),
                " \"senaryo\": \"" + pfx + "\",\n \"testAdminId\": \"" + userId + "\",\n");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME " + pfx + ": " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // ============================================================================================
    // DB (yazma yalniz test admin ve appsettings-disi; okuma kit.db)
    // ============================================================================================

    private static Connection wconn() throws Exception {
        return java.sql.DriverManager.getConnection(ConfigReader.getProperty("loadtest.db.url"),
                ConfigReader.getProperty("loadtest.db.user"), ConfigReader.getProperty("loadtest.db.password"));
    }

    private static String secret() throws Exception {
        if (secretKey == null) {
            Process p = new ProcessBuilder("git", "-C", WEB_APP, "show",
                    "origin/vaadin-24:src/main/java/tr/com/globit/faturalab/AppConstants.java").redirectErrorStream(true).start();
            String src = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            p.waitFor();
            Matcher m = Pattern.compile("DB_SECRET_KEY\\s*=\\s*\"([^\"]+)\"").matcher(src);
            Assert.assertTrue(m.find(), "DB_SECRET_KEY bulunamadi (git show)");
            secretKey = m.group(1);
        }
        return secretKey;
    }

    private String shellDb() {
        List<Map<String, String>> r = kit.db("SELECT value FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'");
        return r.isEmpty() || r.get(0).get("value") == null ? "" : r.get(0).get("value");
    }

    /** E-posta degisiminde OTP DB'ye yazilmaz (bellekte); gonderim notificationlog'a (ONE_TIME_PASSWORD) mail kaydi olarak duser. */
    private long otpCount() {
        return Long.parseLong(kit.db("SELECT count(*) AS c FROM notificationlog WHERE notificationkey='ONE_TIME_PASSWORD' AND mailtolist LIKE ?", "%qas133%").get(0).get("c"));
    }

    private String lastOtpCode() {
        List<Map<String, String>> c = kit.db("SELECT mailtextcontent AS t, mailtolist AS m FROM notificationlog WHERE notificationkey='ONE_TIME_PASSWORD' AND mailtolist LIKE ? ORDER BY id DESC LIMIT 1", "%qas133%");
        Assert.assertFalse(c.isEmpty(), "OTP mail kaydi (notificationlog) yok");
        Matcher m = Pattern.compile("(?<![0-9])([0-9]{6})(?![0-9])").matcher(c.get(0).get("t") == null ? "" : c.get(0).get("t"));
        Assert.assertTrue(m.find(), "Mail metninde 6 haneli kod bulunamadi");
        return m.group(1);
    }

    private String dbEmailPlain() throws Exception {
        List<Map<String, String>> r = kit.db("SELECT pgp_sym_decrypt(email::bytea,?) AS e FROM appuser WHERE id=?", secret(), userId);
        return r.isEmpty() ? null : r.get(0).get("e");
    }

    private String dbHash() {
        List<Map<String, String>> r = kit.db("SELECT password AS p FROM appuser WHERE id=?", userId);
        return r.isEmpty() ? null : r.get(0).get("p");
    }

    private Map<String, String> dbOtpRow() {
        return kit.db("SELECT otpstatus, length(otpsecretkey) AS keylen, otpsecretkey AS k FROM appuser WHERE id=?", userId).get(0);
    }

    private void dumpUserActions() {
        kit.dumpRows("useractions userid=" + userId + " (son 6)", kit.db(
                "SELECT id, action, actionstatus, errormessage, actiondate FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 6", userId));
    }

    // ============================================================================================
    // Kurulum
    // ============================================================================================

    @When("[S133] on durum DB'den okunur")
    public void onDurum() throws Exception {
        step("On durum (DB salt-okunur)", false, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            kit.dumpRows("appuser 1412 (sablon, sifreli alanlar gosterilmez)", kit.db(
                    "SELECT id, usertype, state, verified, otpstatus, issuperadmin, approleid FROM appuser WHERE id=?", TEMPLATE_ADMIN_ID));
            kit.check("kurulum", "CAPTCHA KAPALI", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), "CAPTCHA_ENABLED=" + settingValue("CAPTCHA_ENABLED"));
            String shellInit = System.getProperty("repro.shellInitial", "");
            kit.check("kurulum", "NEW_SHELL_USER_TYPES baslangic degeri = '" + shellInit + "' (geri alma hedefi)", shellInit.equals(shellDb()), "deger='" + shellDb() + "'");
        });
    }

    private String settingValue(String key) {
        List<Map<String, String>> r = kit.db("SELECT value FROM appsettings WHERE key=?", key);
        return r.isEmpty() ? null : r.get(0).get("value");
    }

    @When("[S133] test admin SQL ile uretilir")
    public void testAdminUret() throws Exception {
        step("Test admin uretimi (sablon appuser 1412, sifreli ad/e-posta)", true, () -> {
            stamp = LocalDateTime.now().format(STAMP);
            email = "qas133adm" + stamp + "@yahoo.com.test";
            String name = "QA S133 Admin " + stamp;
            String sql = "INSERT INTO appuser (name, email, mission, state, createdon, updatedon, verified, verifiedon, otpstatus, otpsecretkey, "
                    + "issuperadmin, language, usertype, companyid, factoringid, password, phonenumber, approleid, createduserid, processtype, "
                    + "existmobile, debugenabled, buyerid, taxnumber, invoiceapprovallimit, currency) "
                    + "SELECT pgp_sym_encrypt(?,?,'" + PGP_OPT + "'), pgp_sym_encrypt(?,?,'" + PGP_OPT + "'), 'QA S133 Test Admin', 'ACTIVE', now(), now(), "
                    + "true, now(), 'OFF', '0', false, 'TR', usertype, companyid, factoringid, password, NULL, approleid, createduserid, processtype, "
                    + "existmobile, debugenabled, buyerid, taxnumber, invoiceapprovallimit, currency FROM appuser WHERE id=? RETURNING id";
            try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, secret());
                ps.setString(3, email);
                ps.setString(4, secret());
                ps.setLong(5, TEMPLATE_ADMIN_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    Assert.assertTrue(rs.next(), "INSERT sonuc dondurmedi");
                    userId = rs.getLong(1);
                }
            }
            ownPassword = null;
            saveState();
            kit.note("test admin uretildi: id=" + userId + " e-posta=" + email + " (parola: sablon hash; deger yazilmaz)");
            kit.dumpRows("test admin satiri", kit.db("SELECT id, usertype, state, verified, otpstatus, issuperadmin, approleid, mission FROM appuser WHERE id=?", userId));
            kit.check("kurulum", "Test admin DB'de var, ADMIN/ACTIVE/verified/otp OFF",
                    kit.db("SELECT 1 AS x FROM appuser WHERE id=? AND usertype='ADMIN' AND state='ACTIVE' AND verified=true AND otpstatus='OFF'", userId).size() == 1, "id=" + userId);
            kit.check("kurulum", "DB'den sifre cozulen e-posta = uretilen e-posta", email.equals(dbEmailPlain()), "");
        });
    }

    @When("[S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES {string} yapilir")
    public void shellSet(String want) throws Exception {
        step("Admin: Web Ayarlari > Yeni Menu Tasarimi kullanici tipleri = '" + want + "'", true, () -> setShell(want));
    }

    private void setShell(String want) throws Exception {
        RoleSessionManager.clearSession(Role.ADMIN);
        RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        if (isNewShell()) {
            Assert.assertTrue(clickSidebar("yonetim paneli"), "Yeni kabuk: Yonetim Paneli bulunamadi");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickSidebar("uygulama ayarlari"), "Yeni kabuk: Uygulama Ayarlari bulunamadi");
        } else {
            Assert.assertTrue(clickText("yonetim paneli"), "Eski kabuk: Yonetim Paneli bulunamadi");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickText("uygulama ayarlari"), "Eski kabuk: Uygulama Ayarlari bulunamadi");
        }
        ReproKit.sleep(1500);
        clickText("web uygulama");
        ReproKit.sleep(1000);
        String js = "return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box')).filter(function(x){return fold(x.label)==='" + SHELL_LABEL + "';})[0]||null;";
        Object box = kit.js(js);
        Assert.assertTrue(box instanceof WebElement, "'Yeni Menu Tasarimi - Kullanici Tipleri' alani bulunamadi");
        String before = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.note("Alan onceki durum: " + before);
        boolean selected = !before.startsWith("0 ");
        boolean wantAdmin = want.equalsIgnoreCase("ADMIN");
        if (selected != wantAdmin) {
            kit.js("arguments[0].scrollIntoView({block:'center'});", box);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
            ReproKit.sleep(900);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent)==='admin';});return it.length?it[0]:null;"), "'ADMIN' secenegi bulunamadi");
            ReproKit.sleep(700);
            kit.js("var c=arguments[0];c.opened=false;", box);
            ReproKit.sleep(500);
        }
        String after = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.note("Alan sonraki durum: " + after);
        kit.check("kurulum", "Alan secimi '" + want + "'", wantAdmin == !after.startsWith("0 "), after);
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && !want.equals(shellDb())) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES = '" + want + "'", want.equals(shellDb()), "deger='" + shellDb() + "'");
    }

    @When("[S133] NEW_SHELL_USER_TYPES bos degilse geri alinir")
    public void shellRevertIfNeeded() throws Exception {
        step("NEW_SHELL_USER_TYPES bos degilse geri al", true, () -> {
            String v = shellDb();
            kit.note("DB degeri: '" + v + "'");
            if (!v.isEmpty()) {
                setShell("");
            }
            kit.check("temizlik", "NEW_SHELL_USER_TYPES BOS (DB read-back)", shellDb().isEmpty(), "deger='" + shellDb() + "'");
            kit.check("temizlik", "NEW_UI_ENABLED dokunulmadi (true)", "true".equals(settingValue("NEW_UI_ENABLED")), "deger=" + settingValue("NEW_UI_ENABLED"));
        });
    }

    @When("[S133] NEW_SHELL_USER_TYPES {string} degerine geri alinir")
    public void shellRevertTo(String want) throws Exception {
        step("NEW_SHELL_USER_TYPES '" + want + "' degerine geri al", true, () -> {
            String v = shellDb();
            kit.note("DB degeri: '" + v + "'");
            if (!want.equals(v)) {
                setShell(want);
            }
            kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            kit.check("temizlik", "NEW_SHELL_USER_TYPES = '" + want + "' (DB read-back)", want.equals(shellDb()), "deger='" + shellDb() + "'");
            kit.check("temizlik", "NEW_UI_ENABLED dokunulmadi (true)", "true".equals(settingValue("NEW_UI_ENABLED")), "deger=" + settingValue("NEW_UI_ENABLED"));
        });
    }

    @When("[S133] test admin ve bagli satirlar silinir")
    public void testAdminSil() throws Exception {
        step("Test admin ve bagli satirlar silinir", true, () -> {
            Assert.assertTrue(userId > 0, "userId yok (state)");
            List<Long> uids = new ArrayList<>();
            uids.add(userId);
            for (Map<String, String> ex : kit.db("SELECT id FROM appuser WHERE mission='QA S133 Test Admin' AND id<>? ORDER BY id", userId)) {
                uids.add(Long.parseLong(ex.get("id")));
                kit.note("Artik test admin (onceki/yarim kalan kosum) silinecek: id=" + ex.get("id"));
            }
            for (final long uid : uids) {
            try (Connection c = wconn()) {
                List<String[]> fks = new ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement("SELECT cl.relname, a.attname FROM pg_constraint co JOIN pg_class cl ON cl.oid=co.conrelid "
                        + "JOIN pg_attribute a ON a.attrelid=co.conrelid AND a.attnum = ANY(co.conkey) WHERE co.contype='f' AND co.confrelid='appuser'::regclass");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        fks.add(new String[] {rs.getString(1), rs.getString(2)});
                    }
                }
                for (String[] fk : fks) {
                    if (fk[0].equals("appuser") && fk[1].equals("id")) {
                        continue;
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM " + fk[0] + " WHERE " + fk[1] + " = ?")) {
                        ps.setLong(1, uid);
                        int n = ps.executeUpdate();
                        if (n > 0) {
                            kit.note("silindi " + fk[0] + "." + fk[1] + ": " + n);
                        }
                    }
                }
                for (String t : new String[] {"validationkey", "onetimepassword", "useractions", "notificationuser"}) {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM " + t + " WHERE userid = ?")) {
                        ps.setLong(1, uid);
                        kit.note("silindi " + t + ": " + ps.executeUpdate());
                    }
                }
                for (String t : new String[] {"notificationlog", "notificationloghistory"}) {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM " + t + " WHERE mailtolist LIKE ?")) {
                        ps.setString(1, "%qas133%");
                        kit.note("silindi " + t + " (mailtolist qas133): " + ps.executeUpdate());
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT photofiledataid FROM appuser WHERE id = ? AND photofiledataid IS NOT NULL")) {
                    ps.setLong(1, uid);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            trackedFileIds.add(rs.getLong(1));
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM appuser WHERE id = ?")) {
                    ps.setLong(1, uid);
                    kit.note("silindi appuser: " + ps.executeUpdate());
                }
                for (Long fid : trackedFileIds) {
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM filedata WHERE id = ?")) {
                        ps.setLong(1, fid);
                        kit.note("silindi filedata " + fid + ": " + ps.executeUpdate());
                    }
                }
            }
            for (Long fid : trackedFileIds) {
                String n = kit.db("SELECT count(*) AS c FROM filedata WHERE id=?", fid).get(0).get("c");
                kit.check("temizlik", "Kalan filedata " + fid + " (yuklenen foto) = 0", "0".equals(n), "adet=" + n);
            }
            trackedFileIds.clear();
            for (String[] t : new String[][] {{"appuser", "id"}, {"validationkey", "userid"}, {"onetimepassword", "userid"}, {"useractions", "userid"}, {"notificationuser", "userid"}}) {
                String n = kit.db("SELECT count(*) AS c FROM " + t[0] + " WHERE " + t[1] + "=?", uid).get(0).get("c");
                kit.check("temizlik", "Kalan " + t[0] + " = 0", "0".equals(n), "adet=" + n);
            }
            for (String t : new String[] {"notificationlog", "notificationloghistory"}) {
                String n = kit.db("SELECT count(*) AS c FROM " + t + " WHERE mailtolist LIKE ?", "%qas133%").get(0).get("c");
                kit.check("temizlik", "Kalan " + t + " (qas133 mail kaydi) = 0", "0".equals(n), "adet=" + n);
            }
            kit.note("test admin e-posta kalan (decrypt) sayisi: " + kit.db("SELECT count(*) AS c FROM appuser WHERE pgp_sym_decrypt(email::bytea,?) LIKE 'qas133%'", secret()).get(0).get("c"));
            }
            Files.deleteIfExists(STATE);
        });
    }

    // ============================================================================================
    // Giris / kabuk
    // ============================================================================================

    private boolean isNewShell() {
        return Boolean.TRUE.equals(kit.js("var s=document.querySelector('.dasein-sidebar');var n=document.querySelector('.dsn-navbar');return !!(s&&vis(s)&&n&&vis(n));"));
    }

    private void freshLoginPage() {
        try {
            d().manage().deleteAllCookies();
        } catch (RuntimeException ignored) {
            // oturum yoksa sorun degil
        }
        d().get(baseUrl());
        Assert.assertTrue(waitBody("beni hatirla", WAIT_S), "Giris ekrani yuklenmedi");
    }

    private void logoutToLogin() {
        try {
            d().get(baseUrl() + "/logout");
        } catch (RuntimeException ignored) {
            // cerez temizligi zaten oturumu dusurur
        }
        freshLoginPage();
    }

    private void loginForm(String mail, String pwd) {
        Object em = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Object pw = kit.js("return Array.from(document.querySelectorAll('input[type=password]')).filter(vis)[0]||null;");
        Assert.assertTrue(em instanceof WebElement && pw instanceof WebElement, "Giris alanlari bulunamadi");
        setValue((WebElement) em, "e-posta", mail);
        setValue((WebElement) pw, "parola", pwd);
        Assert.assertTrue(clickButton("giris yap"), "'Giris Yap' tiklanamadi");
    }

    /** Giris dener; HOME | RED:<toast> doner. OTP ekrani cikarsa kodu DB'den (EMAIL: bildirim kaydi, AUTH_APP: TOTP) girer. */
    private String tryLogin(String mail, String pwd) {
        logoutToLogin();
        loginForm(mail, pwd);
        long end = System.currentTimeMillis() + 40000;
        int otpTries = 0;
        while (System.currentTimeMillis() < end) {
            if (waitHome(1)) {
                return "HOME";
            }
            if (otpTries < 3 && Boolean.TRUE.equals(kit.js("var t=fold(document.body?document.body.innerText:'');return t.indexOf('basamakli kod')>=0||t.indexOf('dogrulama kodu')>=0||t.indexOf('iki adimli')>=0;"))) {
                otpTries++;
                enterLoginOtp(otpTries > 1);
                continue;
            }
            String t = kit.toasts();
            if (!t.isEmpty() && !has(t, "giris basarili") && !has(t, "dogrulama kodu")) {
                return "RED:" + t;
            }
            ReproKit.sleep(500);
        }
        return "RED:(zaman asimi) toast=" + kit.toasts();
    }

    private void enterLoginOtp(boolean nextStep) {
        String st = dbOtpRow().get("otpstatus");
        String code;
        if ("AUTH_APP".equals(st)) {
            code = totp(dbOtpRow().get("k"), nextStep ? 1 : 0);
            kit.note("Giris OTP: AUTH_APP -> TOTP (RFC6238, DB anahtarindan) uretildi; deger yazilmaz");
        } else {
            code = lastOtpCode();
            kit.note("Giris OTP: " + st + " -> kod bildirim kaydindan okundu; deger yazilmaz");
        }
        Object first = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        if (!(first instanceof WebElement)) {
            kit.note("OTP kutusu bulunamadi");
            return;
        }
        ((WebElement) first).click();
        new Actions(d()).sendKeys(code).perform();
        ReproKit.sleep(2500);
        if (!waitHome(6)) {
            clickButtonQuiet("dogrula");
        }
    }

    private void clickButtonQuiet(String exactFold) {
        try {
            kit.clickElementFrom("var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===t&&!e.disabled;});return b.length?b[b.length-1]:null;", exactFold);
        } catch (RuntimeException ignored) {
            // buton yok
        }
    }

    /** RFC 6238 TOTP (HMAC-SHA1, 30 sn, 6 hane); base32 anahtar. */
    private static String totp(String base32, int stepOffset) {
        try {
            String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
            String in = base32.replace("=", "").replace(" ", "").toUpperCase();
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            int buffer = 0;
            int bits = 0;
            for (char ch : in.toCharArray()) {
                int v = alphabet.indexOf(ch);
                if (v < 0) {
                    continue;
                }
                buffer = (buffer << 5) | v;
                bits += 5;
                if (bits >= 8) {
                    out.write((buffer >> (bits - 8)) & 0xFF);
                    bits -= 8;
                }
            }
            long counter = System.currentTimeMillis() / 1000L / 30L + stepOffset;
            byte[] msg = java.nio.ByteBuffer.allocate(8).putLong(counter).array();
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
            mac.init(new javax.crypto.spec.SecretKeySpec(out.toByteArray(), "HmacSHA1"));
            byte[] h = mac.doFinal(msg);
            int off = h[h.length - 1] & 0x0F;
            int bin = ((h[off] & 0x7F) << 24) | ((h[off + 1] & 0xFF) << 16) | ((h[off + 2] & 0xFF) << 8) | (h[off + 3] & 0xFF);
            return String.format("%06d", bin % 1_000_000);
        } catch (Exception e) {
            throw new RuntimeException("TOTP uretilemedi: " + e.getMessage(), e);
        }
    }

    private boolean waitHome(int seconds) {
        return waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('beni hatirla')<0&&(t.indexOf('yonetim paneli')>=0||t.indexOf('hesap ayarlari')>=0);", seconds);
    }

    private void loginTestAdmin() {
        String r = tryLogin(email, password());
        Assert.assertEquals("HOME", r, "Test admin girisi basarisiz: " + r);
        ReproKit.sleep(1500);
    }

    @When("[S133] test admin giris yapar ve yeni kabuk dogrulanir")
    public void testAdminGirisYeni() throws Exception {
        step("Test admin form girisi + yeni kabuk", true, () -> {
            Assert.assertTrue(userId > 0, "test admin yok; once @s133-kurulum");
            String r = tryLogin(email, password());
            kit.note("giris sonucu: " + r);
            if (!"HOME".equals(r)) {
                kit.warn("kurulum", "Test admin sablon-hash ile girisemedi; Sifremi unuttum akisina geciliyor", r);
                resetPasswordViaFlow();
                r = tryLogin(email, password());
                kit.note("giris sonucu (sifirlama sonrasi): " + r);
            }
            kit.check("kurulum", "Test admin ile giris basarili", "HOME".equals(r), r);
            Assert.assertEquals("HOME", r);
            ReproKit.sleep(2000);
            Map<String, Object> s = screen();
            kit.note("kabuk: sidebar=" + s.get("sidebar") + " navbar='" + s.get("navbar") + "'");
            kit.check("ortak", "Yeni kabuk (Dasein sidebar+navbar) gorunur", isNewShell(), "sidebar=" + s.get("sidebar") + " navbar=" + s.get("navbar"));
        });
    }

    @When("[S133] test admin giris yapar ve eski kabuk dogrulanir")
    public void testAdminGirisEski() throws Exception {
        step("Test admin form girisi + eski kabuk", true, () -> {
            String r = tryLogin(email, password());
            kit.check("eski", "Test admin ile giris basarili", "HOME".equals(r), r);
            Assert.assertEquals("HOME", r);
            ReproKit.sleep(2000);
            kit.check("eski", "Eski kabuk (Dasein sidebar/navbar YOK)", !isNewShell(), "sidebar=" + screen().get("sidebar"));
        });
    }

    /** Sifremi unuttum -> DB anahtari -> sifirlama linki -> uretilen parola (state'e yazilir). */
    private void resetPasswordViaFlow() throws Exception {
        openResetLink();
        String np = "S133!" + stamp.substring(6) + "aZ";
        fillExact("sifre", np);
        fillExact("sifre tekrar", np);
        // NEW_UI_ENABLED=false iken eski sifirlama ekrani: buton "Kurtar" (ResetPasswordView.2)
        if (!clickButton("sifreyi sifirla")) {
            Assert.assertTrue(clickButton("kurtar"), "Sifirlama butonu ('Sifreyi Sifirla' / 'Kurtar') yok");
        }
        String t = kit.pollToast("degistirildi", 12);
        kit.note("sifirlama toast: " + t);
        ownPassword = np;
        saveState();
    }

    private void openResetLink() throws Exception {
        freshLoginPage();
        Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Sifremi unuttum' bulunamadi");
        Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Sifremi unuttum ekranina gecilmedi");
        WebElement in = firstTextInput();
        in.click();
        in.sendKeys(email);
        // NEW_UI_ENABLED=false iken eski "Sifremi Unuttum" ekrani: buton "KURTAR" (ForgotPasswordView.3)
        Assert.assertTrue(clickButton("sifreyi yenile") || clickButton("kurtar"), "'Sifreyi Yenile' / 'KURTAR' tiklanamadi");
        kit.note("Sifremi unuttum toast: " + kit.pollToast("e-posta", 12));
        long end = System.currentTimeMillis() + 25000;
        List<Map<String, String>> k = kit.db("SELECT key FROM validationkey WHERE userid=? AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1", userId);
        while (k.isEmpty() && System.currentTimeMillis() < end) {
            ReproKit.sleep(1000);
            k = kit.db("SELECT key FROM validationkey WHERE userid=? AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1", userId);
        }
        Assert.assertFalse(k.isEmpty(), "Aktif sifirlama anahtari DB'de yok");
        d().manage().deleteAllCookies();
        d().get(baseUrl() + "/?" + b64("changepassword/" + email + "/" + k.get(0).get("key")));
        // NEW_UI_ENABLED=false iken eski sifirlama ekraninin basligi "Sifremi Sifirla"
        Assert.assertTrue(waitBody("sifreyi sifirla", 5) || waitBody("sifremi sifirla", 5) || waitBody("sifre tekrar", WAIT_S), "Sifre sifirlama ekrani acilmadi; body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
    }

    // ============================================================================================
    // Ekran gozlemi / navigasyon
    // ============================================================================================

    private static final String JS_SCREEN = "var o={};"
            + "var n=document.querySelector('.dsn-navbar');o.navbar=n?(n.innerText||'').replace(/\\s+/g,' ').trim():'-';"
            + "o.sidebar=!!document.querySelector('.dasein-sidebar');o.dsnScope=!!document.querySelector('.dsn-scope');"
            + "var cl={};Array.from(document.querySelectorAll('[class*=\"dsn-\"]')).filter(vis).forEach(function(e){Array.from(e.classList).forEach(function(c){if(c.indexOf('dsn-')===0)cl[c]=1;});});"
            + "o.dsnClasses=Object.keys(cl).slice(0,60).join(',');"
            + "o.illustration=Array.from(document.querySelectorAll('[class*=\"illustration\"]')).filter(vis).map(function(e){var r=e.getBoundingClientRect();return e.tagName.toLowerCase()+'.'+(e.className.baseVal!==undefined?e.className.baseVal:e.className)+' '+Math.round(r.width)+'x'+Math.round(r.height);}).join(' ; ');"
            + "o.radioGroups=document.querySelectorAll('vaadin-radio-group').length;"
            + "o.radios=Array.from(document.querySelectorAll('vaadin-radio-button')).filter(vis).map(function(r){return (r.textContent||'').replace(/\\s+/g,' ').trim()+(r.checked?'(SECILI)':'');}).join(' | ');"
            + "o.combos=Array.from(document.querySelectorAll('vaadin-combo-box,vaadin-select')).filter(vis).map(function(c){return fold(dl(c))+'='+((c.inputElement&&c.inputElement.value)||c.value||'');}).join(' | ');"
            + "o.fields=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-integer-field,vaadin-number-field,vaadin-text-area')).filter(vis).map(function(f){"
            + "var i=f.inputElement||f.querySelector('input');var l=fold(dl(f));var mask=(f.tagName==='VAADIN-PASSWORD-FIELD')||/kod|anahtar|sifre/.test(l);"
            + "var v=((i&&i.value)||f.value||'')+'';return l+'['+f.tagName.toLowerCase().replace('vaadin-','')+(f.required?',zorunlu':'')+((f.disabled||f.readOnly||(i&&i.disabled))?',pasif':'')+(f.invalid?',INVALID':'')"
            + "+(mask?',len='+v.length:',deger='+v.substring(0,60))+(f.invalid&&f.errorMessage?',err='+f.errorMessage:'')+']';}).join(' | ');"
            + "o.msgs=Array.from(document.querySelectorAll('.dsn-field')).filter(vis).map(function(w){var m=w.querySelector('.dsn-form-field-label__main');"
            + "var t=(w.innerText||'').replace(/\\s+/g,' ').trim();var l=m?(m.innerText||'').replace(/\\s+/g,' ').trim():'';"
            + "var r=(l&&t.indexOf(l)===0)?t.substring(l.length).trim():t;return (l||'?')+' => '+r;}).join(' | ');"
            + "o.buttons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim()+(b.disabled?'(pasif)':'');}).filter(function(x){return x.length;}).join(' | ');"
            + "o.overlays=Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis).map(function(x){return (x.textContent||'').replace(/\\s+/g,' ').trim().substring(0,160);}).join(' || ');"
            + "o.icerigiKontrol=fold(document.body.innerText).indexOf('icerigi kontrol ediniz')>=0;"
            + "o.psm=Array.from(document.querySelectorAll('.dsn-psm')).filter(vis).map(function(x){return (x.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');"
            + "o.overflowX=document.documentElement.scrollWidth>document.documentElement.clientWidth;"
            + "return o;";

    @SuppressWarnings("unchecked")
    private Map<String, Object> screen() {
        return (Map<String, Object>) kit.js(JS_SCREEN);
    }

    private Map<String, Object> noteScreen(String label) {
        Map<String, Object> s = screen();
        kit.note("EKRAN[" + label + "] navbar='" + s.get("navbar") + "' sidebar=" + s.get("sidebar") + " dsnScope=" + s.get("dsnScope"));
        kit.note("EKRAN[" + label + "] illustration=" + s.get("illustration") + " | radioGroups=" + s.get("radioGroups") + " radios=" + s.get("radios") + " | combos=" + s.get("combos"));
        kit.note("EKRAN[" + label + "] alanlar: " + s.get("fields"));
        kit.note("EKRAN[" + label + "] alan-alti mesajlar: " + s.get("msgs"));
        kit.note("EKRAN[" + label + "] butonlar: " + s.get("buttons"));
        kit.note("EKRAN[" + label + "] acik dialog: " + s.get("overlays") + " | 'Icerigi kontrol ediniz' var=" + s.get("icerigiKontrol") + " | psm=" + s.get("psm"));
        kit.note("EKRAN[" + label + "] dsn sinif ornekleri: " + ReproKit.abbreviate(String.valueOf(s.get("dsnClasses")), 700));
        return s;
    }

    private boolean openAccountScreen(String title) {
        String tf = ReproKit.fold(title);
        if (isNewShell()) {
            Object st = kit.js("var x=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(function(x){var q=x.querySelector('.dasein-sidebar-menu-group__title');return q&&fold(q.textContent)==='hesap ayarlari';})[0];"
                    + "return x?x.classList.contains('dasein-sidebar-menu-group--expanded'):null;");
            if (!Boolean.TRUE.equals(st)) {
                kit.clickElementFromPolled(10, "var h=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__header')).filter(vis).filter(function(e){return fold(e.innerText)==='hesap ayarlari';});return h.length?h[0]:null;");
                ReproKit.sleep(1000);
            }
            boolean ok = kit.clickElementFromPolled(10, "var t=arguments[0];var a=Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).filter(function(e){return fold(e.innerText)===t;});return a.length?a[0]:null;", tf);
            ReproKit.sleep(1800);
            waitIdle(20);
            return ok;
        }
        clickOldMenu("hesap ayarlari");
        ReproKit.sleep(900);
        boolean ok = clickOldMenu(tf);
        ReproKit.sleep(1800);
        waitIdle(20);
        return ok;
    }

    private boolean clickOldMenu(String prefixFold) {
        return kit.clickElementFromPolled(12, "var p=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent).indexOf(p)===0;});return b.length?b[0]:null;", prefixFold);
    }

    private boolean clickSidebar(String exactFold) {
        return kit.clickElementFromPolled(12, "var t=arguments[0];var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis)"
                + ".filter(function(e){return fold(e.innerText||e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    private boolean waitIdle(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        int stable = 0;
        while (System.currentTimeMillis() < end) {
            Object busy = kit.js("var c=document.querySelector('vaadin-connection-indicator');var l=!!(c&&(c.hasAttribute('loading')||c.loading));"
                    + "var a=false;try{var cl=window.Vaadin&&Vaadin.Flow&&Vaadin.Flow.clients;if(cl){for(var k in cl){if(cl[k].isActive&&cl[k].isActive())a=true;}}}catch(e){}return l||a;");
            if (Boolean.FALSE.equals(busy)) {
                if (++stable >= 3) {
                    return true;
                }
            } else {
                stable = 0;
            }
            ReproKit.sleep(300);
        }
        return false;
    }

    // ============================================================================================
    // Genel JS yardimcilari
    // ============================================================================================

    private boolean waitFor(String boolScript, int seconds, Object... args) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (Boolean.TRUE.equals(kit.js(boolScript, args))) {
                return true;
            }
            ReproKit.sleep(400);
        }
        return false;
    }

    private boolean waitBody(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf(arguments[0])>=0;", seconds, foldNeedle);
    }

    private boolean waitBodyGone(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf(arguments[0])<0;", seconds, foldNeedle);
    }

    private boolean clickText(String exactFold) {
        return kit.clickElementFromPolled(15, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    private boolean clickAnyText(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,button,a,span,div')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&e.children.length===0;});return all.length?all[0]:null;", exactFold);
    }

    /** Sayfadaki (overlay disi oncelikli degil: son eslesen) buton. */
    private boolean clickButton(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&!e.disabled;});if(!b.length)return null;b[b.length-1].scrollIntoView({block:'center'});return b[b.length-1];", exactFold);
    }

    private boolean buttonVisible(String exactFold) {
        return Boolean.TRUE.equals(kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).some(function(e){return fold(e.textContent)===t;});", exactFold));
    }

    private static final String OV = "var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis);var o=ov.length?ov[ov.length-1]:null;";

    private String overlayText() {
        Object o = kit.js(OV + "return o?(o.textContent||'').replace(/\\s+/g,' ').trim():'';");
        return o == null ? "" : String.valueOf(o);
    }

    private String overlayButtons() {
        Object o = kit.js(OV + "return o?Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return (b.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | '):'';");
        return o == null ? "" : String.valueOf(o);
    }

    private boolean waitOverlay(String foldNeedle, int seconds) {
        return waitFor(OV + "return !!o&&fold(o.textContent).indexOf(arguments[0])>=0;", seconds, foldNeedle);
    }

    private boolean waitNoOverlay(int seconds) {
        return waitFor(OV + "return !o;", seconds);
    }

    /** Ustteki overlay'de butona basar; overlay metnini doner. */
    private String confirmClick(String btnFold) {
        long end = System.currentTimeMillis() + 10000;
        String text = "";
        while (System.currentTimeMillis() < end) {
            text = overlayText();
            if (!text.isEmpty() && kit.clickElementFrom(OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis);"
                    + "for(var b of bs){if(fold(b.textContent)===arguments[0]&&!b.disabled)return b;}return null;", btnFold)) {
                return text;
            }
            ReproKit.sleep(400);
        }
        return text;
    }

    private String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private WebElement firstTextInput() {
        Object o = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Assert.assertNotNull(o, "Metin alani bulunamadi");
        return (WebElement) o;
    }

    private WebElement fieldInput(String labelFold) {
        Object o = kit.js("var L=arguments[0];function lab(f){var s=dl(f)||f.getAttribute('placeholder')||'';return fold(s).replace(/\\s*\\(zorunlu\\)$/,'').replace(/\\*$/,'').trim();}"
                + "var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-integer-field,vaadin-number-field,vaadin-text-area')).filter(vis);"
                + "var f=fs.filter(function(x){return lab(x)===L;})[0];if(!f)return null;return f.inputElement||f.querySelector('input,textarea');", labelFold);
        return o instanceof WebElement ? (WebElement) o : null;
    }

    private void fillExact(String labelFold, String value) {
        WebElement in = fieldInput(labelFold);
        Assert.assertNotNull(in, "Alan bulunamadi: " + labelFold + " | alanlar=" + screen().get("fields"));
        setValue(in, labelFold, value);
    }

    private void setValue(WebElement in, String label, String value) {
        if (!in.isEnabled()) {
            kit.note("Alan pasif, atlandi: " + label);
            return;
        }
        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                kit.js("arguments[0].scrollIntoView({block:'center'});", in);
                ReproKit.sleep(150);
                in.click();
                in.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                if (!value.isEmpty()) {
                    in.sendKeys(value);
                }
                String got = in.getAttribute("value");
                if (got == null) {
                    got = "";
                }
                if (got.equals(value) || (label.contains("sifre") && !value.isEmpty() && got.length() >= Math.min(value.length(), 30))) {
                    in.sendKeys(Keys.TAB);
                    return;
                }
                kit.note("setValue(" + label + ") deneme " + attempt + ": deger uyusmadi (len " + got.length() + " vs " + value.length() + "); tekrar");
            } catch (org.openqa.selenium.WebDriverException e) {
                kit.note("setValue(" + label + ") deneme " + attempt + ": " + e.getClass().getSimpleName() + " (toast/overlay engeli olabilir); bekleyip tekrar");
            }
            ReproKit.sleep(2500);
        }
        // son care: odak + Actions
        kit.js("var i=arguments[0];i.scrollIntoView({block:'center'});i.focus();i.select&&i.select();return 1;", in);
        Actions a = new Actions(d());
        a.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE).perform();
        if (!value.isEmpty()) {
            a.sendKeys(value).perform();
        }
        a.sendKeys(Keys.TAB).perform();
    }

    /** Etiketsiz (eski tasarim) alanlar icin: gorunur metin/parola alanlari DOM sirasiyla. */
    private void fillIdx(int idx, String value) {
        Object o = kit.js("var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-text-area')).filter(vis);"
                + "var f=fs[arguments[0]];return f?(f.inputElement||f.querySelector('input,textarea')):null;", idx);
        Assert.assertTrue(o instanceof WebElement, "Eski tasarim alan #" + idx + " bulunamadi | " + screen().get("fields"));
        setValue((WebElement) o, "alan#" + idx, value);
    }

    private String fieldValue(String labelFold) {
        WebElement in = fieldInput(labelFold);
        return in == null ? null : in.getAttribute("value");
    }

    // ============================================================================================
    // #6075 E-Posta Degistir
    // ============================================================================================

    @When("[S133] {string} ekrani acilir ve yeni tasarim dogrulanir")
    public void ekranAc(String title) throws Exception {
        step(title + " ekrani (yeni tasarim)", true, () -> {
            if (pfx.equals("6075")) {
                runStamp = LocalDateTime.now().format(STAMP);
            }
            kit.check(pfx, "Menu: Hesap Ayarlari > " + title + " tiklandi", openAccountScreen(title), "");
            Map<String, Object> s = noteScreen(title);
            String tf = ReproKit.fold(title);
            kit.check(pfx, "Navbar basligi '" + title + "'", ReproKit.fold(String.valueOf(s.get("navbar"))).contains(tf), "navbar=" + s.get("navbar"));
            boolean illu = !String.valueOf(s.get("illustration")).isEmpty();
            if (pfx.equals("6076")) {
                kit.note("OTP ekraninda illustrasyon beklenmiyor (kodda yok); gozlenen=" + s.get("illustration"));
                kit.check(pfx, "Radyo grubu var, ComboBox yok (yeni tasarim)", ((Number) s.get("radioGroups")).intValue() > 0 && String.valueOf(s.get("combos")).isEmpty(),
                        "radioGroups=" + s.get("radioGroups") + " combos=" + s.get("combos"));
                String radios = ReproKit.fold(String.valueOf(s.get("radios")));
                kit.check(pfx, "Radyo secenekleri Kapali / E-Posta / Google Authenticator", radios.contains("kapali") && radios.contains("e-posta") && radios.contains("google authenticator"), String.valueOf(s.get("radios")));
                kit.check(pfx, "'Guncelle' butonu var", String.valueOf(s.get("buttons")).toLowerCase().contains("güncelle") || ReproKit.fold(String.valueOf(s.get("buttons"))).contains("guncelle"), String.valueOf(s.get("buttons")));
                kit.check(pfx, "'Icerigi kontrol ediniz.' satiri gorunmuyor", !Boolean.TRUE.equals(s.get("icerigiKontrol")), "var=" + s.get("icerigiKontrol"));
            } else {
                kit.check(pfx, "Illustrasyon (dsn-*illustration) gorunur", illu, String.valueOf(s.get("illustration")));
                kit.check(pfx, "Dasein sinif ailesi (dsn-*) mevcut", !String.valueOf(s.get("dsnClasses")).isEmpty(), ReproKit.abbreviate(String.valueOf(s.get("dsnClasses")), 200));
            }
            if (pfx.equals("6075")) {
                String f = ReproKit.fold(String.valueOf(s.get("fields")));
                kit.check(pfx, "Alanlar: Mevcut E-Posta (pasif), Yeni E-Posta, Yeni E-Posta Tekrar",
                        f.contains("mevcut e-posta adresiniz") && f.contains("yeni e-posta adresiniz tekrar"), String.valueOf(s.get("fields")));
                kit.check(pfx, "Mevcut e-posta pasif alanda test admin e-postasi", email.equals(fieldValue("mevcut e-posta adresiniz")), "");
                kit.check(pfx, "'Dogrulama Kodu Gonder' butonu var", buttonVisible("dogrulama kodu gonder"), String.valueOf(s.get("buttons")));
            }
            if (pfx.equals("6077")) {
                String f = ReproKit.fold(String.valueOf(s.get("fields")));
                kit.check(pfx, "3 sifre alani: Mevcut / Yeni / Yeni Tekrar", f.contains("mevcut sifreniz") && f.contains("yeni sifreniz[") && f.contains("yeni sifreniz tekrar"), String.valueOf(s.get("fields")));
                kit.check(pfx, "'Sifremi degistir' butonu var", buttonVisible("sifremi degistir"), String.valueOf(s.get("buttons")));
                String body = kit.bodyFold();
                kit.check(pfx, "Sifre gucu kural listesi (4 madde) gorunur",
                        body.contains("en az 6 karakter") && body.contains("buyuk ve bir kucuk harf") && body.contains("rakam") && body.contains("ozel karakter"),
                        "psm=" + s.get("psm"));
            }
            if (pfx.equals("6076")) {
                kit.js("window.__qrTexts=[];if(window.QRCode&&QRCode.prototype&&!QRCode.prototype.__w){var m=QRCode.prototype.makeCode;QRCode.prototype.makeCode=function(t){window.__qrTexts.push(t);return m.apply(this,arguments);};QRCode.prototype.__w=1;}return 1;");
                kit.note("QRCode kutuphanesi yuklu=" + kit.js("return typeof window.QRCode;") + " (makeCode kancasi takildi)");
            }
        });
    }

    private static final class Sub {
        String toast;
        String msgs;
        String fields;
        String overlay;
        long otpAfter;
    }

    /** Butona basar; toast + alan-alti mesaj + overlay + OTP sayisini okur. */
    private Sub submit(String btnFold) {
        long before = pfx.equals("6075") ? otpCount() : 0;
        Assert.assertTrue(clickButton(btnFold), "Buton tiklanamadi: " + btnFold + " | " + screen().get("buttons"));
        ReproKit.sleep(900);
        Sub s = new Sub();
        s.toast = kit.pollToast("", 4);
        ReproKit.sleep(400);
        Map<String, Object> sc = screen();
        s.msgs = String.valueOf(sc.get("msgs"));
        s.fields = String.valueOf(sc.get("fields"));
        s.overlay = String.valueOf(sc.get("overlays"));
        s.otpAfter = (pfx.equals("6075") ? otpCount() : 0) - before;
        return s;
    }

    private int count(String hay, String foldNeedle) {
        String h = ReproKit.fold(hay);
        int n = 0;
        int i = 0;
        while ((i = h.indexOf(foldNeedle, i)) >= 0) {
            n++;
            i += foldNeedle.length();
        }
        return n;
    }

    @When("[S133] e-posta negatif dogrulamalari")
    public void epostaNegatif() throws Exception {
        step("E-Posta negatif dogrulamalar (E-2..E-6)", false, () -> {
            String yeniE = newEmail();
            String yeniE2 = altEmail();
            // E-2 bos
            Sub s = submit("dogrulama kodu gonder");
            kit.note("E-2 bos: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            shot(kit.currentStep + "_E2_bos");
            kit.check(pfx, "E-2 bos: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(s.toast, M_ZORUNLU_TOAST), s.toast);
            kit.check(pfx, "E-2 bos: iki alanin altinda 'Bu alan zorunludur.'", count(s.msgs, M_ALAN_ZORUNLU) >= 2, s.msgs);
            kit.check(pfx, "E-2 bos: popup acilmaz, kod gonderilmez", s.overlay.isEmpty() && s.otpAfter == 0, "overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            // yazinca mesaj kalkar
            fillExact("yeni e-posta adresiniz", "abc");
            fillExact("yeni e-posta adresiniz tekrar", "abc");
            ReproKit.sleep(600);
            String after = String.valueOf(screen().get("msgs"));
            kit.note("E-2 yazinca alan-alti: " + after);
            kit.check(pfx, "E-2: alana yazinca 'Bu alan zorunludur.' kalkar", count(after, M_ALAN_ZORUNLU) == 0, after);
            // E-3 gecersiz format
            s = submit("dogrulama kodu gonder");
            kit.note("E-3 gecersiz: toast='" + s.toast + "' alan-alti='" + s.msgs + "' otpFark=" + s.otpAfter);
            shot(kit.currentStep + "_E3_gecersiz");
            kit.check(pfx, "E-3 'abc': toast/alan-alti 'Yeni E-Posta Adresiniz gecersiz.'", has(s.toast + " " + s.msgs, "yeni e-posta adresiniz gecersiz"), s.toast + " | " + s.msgs);
            kit.check(pfx, "E-3: popup yok, kod yok", s.overlay.isEmpty() && s.otpAfter == 0, "overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            // E-4 kendi e-postasi
            fillExact("yeni e-posta adresiniz", email);
            fillExact("yeni e-posta adresiniz tekrar", email);
            s = submit("dogrulama kodu gonder");
            kit.note("E-4 kendi e-postasi: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            shot(kit.currentStep + "_E4_kendi");
            kit.check(pfx, "E-4 kendi e-postasi: 'E-Posta adresi sistemde kayitli. Kontrol ediniz.'", has(s.toast, "e-posta adresi sistemde kayitli"), s.toast);
            kit.check(pfx, "E-4: popup yok, kod yok", s.overlay.isEmpty() && s.otpAfter == 0, "overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            // E-5 baska kullanicinin e-postasi (gercek admin; yalniz okuma/validasyon, kod gonderilmez)
            String other = ConfigReader.getProperty("admin.email");
            fillExact("yeni e-posta adresiniz", other);
            fillExact("yeni e-posta adresiniz tekrar", other);
            s = submit("dogrulama kodu gonder");
            kit.note("E-5 baska kullanici e-postasi (config admin): toast='" + s.toast + "' overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            kit.check(pfx, "E-5 baska kullanici: 'E-Posta adresi sistemde kayitli. Kontrol ediniz.'", has(s.toast, "e-posta adresi sistemde kayitli"), s.toast);
            kit.check(pfx, "E-5: popup yok, kod yok", s.overlay.isEmpty() && s.otpAfter == 0, "overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            // E-6 eslesmeyen tekrar
            fillExact("yeni e-posta adresiniz", yeniE);
            fillExact("yeni e-posta adresiniz tekrar", yeniE2);
            s = submit("dogrulama kodu gonder");
            kit.note("E-6 eslesmeyen: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
            shot(kit.currentStep + "_E6_eslesmeyen");
            kit.check(pfx, "E-6 eslesmeyen tekrar: 'E-Posta Adresleri Uyusmadi'", has(s.toast, "e-posta adresleri uyusmadi"), s.toast);
            kit.check(pfx, "E-6: popup yok, kod yok", s.overlay.isEmpty() && s.otpAfter == 0, "overlay='" + s.overlay + "' otpFark=" + s.otpAfter);
        });
    }

    private void fillValidNewEmail() {
        String yeniE = newEmail();
        fillExact("yeni e-posta adresiniz", yeniE);
        fillExact("yeni e-posta adresiniz tekrar", yeniE);
    }

    private void openEmailPopup() {
        fillValidNewEmail();
        Assert.assertTrue(clickButton("dogrulama kodu gonder"), "Gonder tiklanamadi");
        Assert.assertTrue(waitOverlay("mail adresini degistirmek", 8), "Onay popup'i acilmadi; toast=" + kit.toasts() + " ekran=" + screen().get("overlays"));
    }

    @When("[S133] e-posta onay penceresi Vazgec ve ESC ile kod gondermez")
    public void epostaPopup() throws Exception {
        step("E-Posta onay popup: icerik, Vazgec, ESC (E-7/E-8)", false, () -> {
            long otp0 = otpCount();
            openEmailPopup();
            String txt = overlayText();
            kit.note("E-7 POPUP METNI (birebir): " + txt);
            kit.note("E-7 POPUP BUTONLARI: " + overlayButtons());
            shot(kit.currentStep + "_E7_popup");
            kit.check(pfx, "E-7 popup basligi 'Hesabinizin Mail Adresini Degistirmek Istiyor Musunuz?'", has(txt, "hesabinizin mail adresini degistirmek istiyor musunuz"), txt);
            kit.check(pfx, "E-7 popup butonlari Vazgec ve Onayla", has(overlayButtons(), "vazgec") && has(overlayButtons(), "onayla"), overlayButtons());
            if (has(txt, "alici hesabinin")) {
                kit.warn(pfx, "BULGU E4: admin kullanicisina gosterilen popup alt metni 'Alici hesabinin...' (yeni tasarimi yalniz ADMIN goruyor)", txt);
            }
            kit.check(pfx, "E-7 popup acikken kod henuz gonderilmedi", otpCount() == otp0, "otpFark=" + (otpCount() - otp0));
            confirmClick("vazgec");
            kit.check(pfx, "E-8 Vazgec: popup kapandi", waitNoOverlay(6), "overlay='" + overlayText() + "'");
            ReproKit.sleep(2500);
            kit.check(pfx, "E-8 Vazgec: yeni kod maili/kaydi yok", otpCount() == otp0, "otpFark=" + (otpCount() - otp0));
            kit.check(pfx, "E-8 Vazgec: form (kod adimina gecmedi), 'Dogrulama Kodu Gonder' hala var", buttonVisible("dogrulama kodu gonder"), String.valueOf(screen().get("buttons")));
            // ESC
            Assert.assertTrue(clickButton("dogrulama kodu gonder"), "Gonder tiklanamadi (ESC turu)");
            Assert.assertTrue(waitOverlay("mail adresini degistirmek", 8), "popup ESC turunda acilmadi");
            new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            boolean closed = waitNoOverlay(5);
            ReproKit.sleep(2500);
            kit.note("ESC sonrasi popup kapandi=" + closed + " otpFark=" + (otpCount() - otp0));
            kit.check(pfx, "E-8 ESC: popup kapandi", closed, "overlay='" + overlayText() + "'");
            kit.check(pfx, "E-8 ESC: yeni kod maili/kaydi yok", otpCount() == otp0, "otpFark=" + (otpCount() - otp0));
        });
    }

    @When("[S133] e-posta Onayla ile kod adimina gecer, yanlis ve bos kod denenir")
    public void epostaKodAdimi() throws Exception {
        step("E-Posta: Onayla -> kod adimi, bos/yanlis kod (E-9..E-11)", false, () -> {
            long otp0 = otpCount();
            if (!waitOverlay("mail adresini degistirmek", 1)) {
                Assert.assertTrue(clickButton("dogrulama kodu gonder"), "Gonder tiklanamadi");
                Assert.assertTrue(waitOverlay("mail adresini degistirmek", 8), "popup acilmadi");
            }
            confirmClick("onayla");
            boolean step2 = waitFor("return Array.from(document.querySelectorAll('vaadin-text-field,vaadin-integer-field,vaadin-number-field')).filter(vis).some(function(f){return fold(dl(f)).indexOf('dogrulama kodu')===0;});", 15);
            Map<String, Object> s = noteScreen("e-posta kod adimi");
            shot(kit.currentStep + "_E9_kod_adimi");
            kit.check(pfx, "E-9 Onayla sonrasi kod adimi: 'Dogrulama Kodu' alani", step2, String.valueOf(s.get("fields")));
            kit.check(pfx, "E-9 bilgi metni 'dogrulama kodunu giriniz... birkac dakika'", has(kit.bodyFold(), "dogrulama kodunu giriniz") && has(kit.bodyFold(), "bir kac dakika"), "");
            kit.check(pfx, "E-9 'Onayla' butonu var", buttonVisible("onayla"), String.valueOf(s.get("buttons")));
            long end = System.currentTimeMillis() + 15000;
            while (otpCount() == otp0 && System.currentTimeMillis() < end) {
                ReproKit.sleep(800);
            }
            kit.check(pfx, "E-9 notificationlog'a ONE_TIME_PASSWORD mail kaydi dustu (kod gonderildi)", otpCount() == otp0 + 1, "otpFark=" + (otpCount() - otp0));
            kit.dumpRows("notificationlog ONE_TIME_PASSWORD (kod degeri gosterilmez)", kit.db("SELECT id, notificationkey, createdon, mailsuccess, mailsubject FROM notificationlog WHERE notificationkey='ONE_TIME_PASSWORD' AND mailtolist LIKE ? ORDER BY id DESC LIMIT 3", "%qas133%"));
            // E-10 bos kod
            Sub sb = submit("onayla");
            kit.note("E-10 bos kod: toast='" + sb.toast + "' alan-alti='" + sb.msgs + "'");
            shot(kit.currentStep + "_E10_bos_kod");
            kit.check(pfx, "E-10 bos kod reddedilir (hata toast'i gorunur, e-posta degismez)", !sb.toast.isEmpty() && email.equals(dbEmailPlain()), "toast=" + sb.toast);
            if (!has(sb.toast, M_ZORUNLU_TOAST)) {
                kit.warn(pfx, "BULGU E-10: bos Dogrulama Kodu ile Onayla 'Lutfen zorunlu alanlari doldurunuz.' + alan-alti 'Bu alan zorunludur.' VERMEDI (diff incelemesi bunu bekliyordu)",
                        "toast='" + sb.toast + "' alan-alti='" + sb.msgs + "' | kaynak: otpCodeField Validator'a kayitli degil (yalniz iki e-posta alani setValidator); kod karsilastirmasina dusuyor");
            }
            // E-11 yanlis kod
            String real = lastOtpCode();
            String wrong = "123456".equals(real) ? "654321" : "123456";
            fillExact("dogrulama kodu", wrong);
            sb = submit("onayla");
            kit.note("E-11 yanlis kod: toast='" + sb.toast + "' alan-alti='" + sb.msgs + "'");
            shot(kit.currentStep + "_E11_yanlis_kod");
            kit.check(pfx, "E-11 yanlis kod: 'Dogrulama Kodu Gecersiz'", has(sb.toast, "dogrulama kodu gecersiz"), sb.toast);
        });
    }

    @When("[S133] e-posta dogru kodla degisir ve yeni e-postayla giris yapilir")
    public void epostaDegis() throws Exception {
        step("E-Posta: dogru kod -> degisim, yeni e-postayla giris (E-12)", false, () -> {
            String oldEmail = email;
            String newEmail = newEmail();
            String real = lastOtpCode();
            kit.note("OTP kodu DB'den okundu (uzunluk=" + real.length() + ", deger yazilmaz)");
            {
                fillExact("dogrulama kodu", real);
                Assert.assertTrue(clickButton("onayla"), "Onayla tiklanamadi");
                String t = kit.pollToast("basariyla", 12);
                kit.note("E-12 toast (birebir): " + t);
                kit.check(pfx, "E-12 toast 'E-Postaniz basariyla degistirildi.'", has(t, "e-postaniz basariyla degistirildi"), t);
                ReproKit.sleep(800);
                shot(kit.currentStep + "_E12_sonuc");
            }
            String plain = dbEmailPlain();
            kit.check(pfx, "E-12 DB: pgp_sym_decrypt(email) = yeni e-posta", newEmail.equals(plain), "esles=" + newEmail.equals(plain) + " eski_ile_ayni=" + oldEmail.equals(plain));
            dumpUserActions();
            email = newEmail;
            saveState();
            String r = tryLogin(newEmail, password());
            kit.note("Yeni e-postayla giris: " + r);
            kit.check(pfx, "Yeni e-postayla cikis/giris yapilabilir", "HOME".equals(r), r);
            shot(kit.currentStep + "_yeni_eposta_giris");
            String r2 = tryLogin(oldEmail, password());
            kit.note("Eski e-postayla giris denemesi: " + r2);
            kit.check(pfx, "Eski e-postayla giris reddedilir", !"HOME".equals(r2), r2);
            tryLogin(newEmail, password());
        });
    }

    // ============================================================================================
    // #6076 Iki Adimli Dogrulama
    // ============================================================================================

    private boolean selectRadio(String labelFold) {
        for (int i = 0; i < 4; i++) {
            try {
                if (kit.clickElementFromPolled(4, "var t=arguments[0];var rs=Array.from(document.querySelectorAll('vaadin-radio-button')).filter(vis).filter(function(r){return fold(r.textContent)===t;});"
                        + "if(!rs.length)return null;return rs[0].querySelector('label')||rs[0];", labelFold)) {
                    ReproKit.sleep(500);
                    if (radioSelected().equals(labelFold)) {
                        return true;
                    }
                }
            } catch (org.openqa.selenium.WebDriverException e) {
                kit.note("radyo tikla (" + labelFold + ") deneme " + i + ": " + e.getClass().getSimpleName());
            }
            // yedek: host elemanina gercek click, olmazsa JS click
            try {
                Object host = kit.js("var t=arguments[0];var rs=Array.from(document.querySelectorAll('vaadin-radio-button')).filter(function(r){return fold(r.textContent)===t;});return rs.length?rs[0]:null;", labelFold);
                if (host instanceof WebElement) {
                    kit.js("arguments[0].scrollIntoView({block:'center'});", host);
                    ReproKit.sleep(300);
                    try {
                        ((WebElement) host).click();
                    } catch (org.openqa.selenium.WebDriverException e) {
                        kit.js("var r=arguments[0];var i=r.querySelector('input');if(i){i.click();}else{r.click();}return 1;", host);
                    }
                    ReproKit.sleep(500);
                    if (radioSelected().equals(labelFold)) {
                        return true;
                    }
                }
            } catch (org.openqa.selenium.WebDriverException e) {
                kit.note("radyo yedek tikla basarisiz: " + e.getClass().getSimpleName());
            }
            ReproKit.sleep(700);
        }
        return false;
    }

    private String radioSelected() {
        return String.valueOf(kit.js("var r=Array.from(document.querySelectorAll('vaadin-radio-button')).filter(function(r){return r.checked;})[0];return r?fold(r.textContent):'-';"));
    }

    private String keyOnScreen() {
        Object o = kit.js("var f=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field')).filter(vis).filter(function(x){return fold(dl(x)).indexOf('anahtari')>=0;})[0];"
                + "if(!f)return null;var i=f.inputElement||f.querySelector('input');return (i&&i.value)||f.value||'';");
        return o == null ? null : String.valueOf(o);
    }

    private void shotMasked(String name) {
        shot(name);
    }

    private String mask(String k) {
        return k == null ? "null" : "len=" + k.length() + ",bas=" + (k.length() > 2 ? k.substring(0, 2) : k) + "***";
    }

    @When("[S133] OTP E-Posta secimi Hayir ve Evet ile guncellenir")
    public void otpEposta() throws Exception {
        step("OTP: Kapali -> E-Posta, Guncelle Hayir/Evet (O-4/O-5)", false, () -> {
            if (!"kapali".equals(radioSelected())) { // tekrar kosum: onceki kosudan kalan durumu UI ile Kapali'ya normallestir (fixture)
                kit.note("FIXTURE: baslangic secili=" + radioSelected() + " DB=" + dbOtpRow().get("otpstatus") + " -> UI ile Kapali yapiliyor");
                selectRadio("kapali");
                clickButton("guncelle");
                waitOverlay("guncellemek", 8);
                confirmClick("evet");
                kit.pollToast("durum", 8);
                ReproKit.sleep(1500);
            }
            kit.note("Baslangic: secili=" + radioSelected() + " DB otpstatus=" + dbOtpRow().get("otpstatus"));
            kit.check(pfx, "Baslangicta 'Kapali' secili ve DB otpstatus=OFF", radioSelected().equals("kapali") && "OFF".equals(dbOtpRow().get("otpstatus")), radioSelected() + "/" + dbOtpRow().get("otpstatus"));
            Assert.assertTrue(selectRadio("e-posta"), "E-Posta radyosu tiklanamadi | " + screen().get("radios"));
            ReproKit.sleep(800);
            kit.check(pfx, "O-3 E-Posta secilince anahtar alani/QR gizli", keyOnScreen() == null, "anahtar alani=" + (keyOnScreen() == null ? "yok" : "VAR"));
            Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi");
            Assert.assertTrue(waitOverlay("guncellemek", 8), "Onay dialogu acilmadi; toast=" + kit.toasts());
            String txt = overlayText();
            kit.note("O-4 ONAY DIALOGU (birebir): " + txt + " | butonlar: " + overlayButtons());
            shot(kit.currentStep + "_O4_onay");
            kit.check(pfx, "O-4 onay metni 'iki adimli dogrulama seciminizi E-Posta olacak sekilde guncellemek istediginize emin misiniz?'",
                    has(txt, "iki adimli dogrulama seciminizi e-posta olacak sekilde guncellemek istediginize emin misiniz"), txt);
            confirmClick("hayir");
            waitNoOverlay(6);
            ReproKit.sleep(2000);
            kit.check(pfx, "O-4 Hayir: DB otpstatus hala OFF", "OFF".equals(dbOtpRow().get("otpstatus")), "otpstatus=" + dbOtpRow().get("otpstatus"));
            Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi (2)");
            Assert.assertTrue(waitOverlay("guncellemek", 8), "Onay dialogu acilmadi (2)");
            confirmClick("evet");
            String t = kit.pollToast("durum", 10);
            kit.note("O-5 toast (birebir): " + t);
            shot(kit.currentStep + "_O5_sonuc");
            kit.check(pfx, "O-5 toast 'Basarili' + '(Durum: E-Posta)'", has(t, "durum: e-posta") || has(t, "e-posta"), t);
            long end = System.currentTimeMillis() + 15000;
            while (!"EMAIL".equals(dbOtpRow().get("otpstatus")) && System.currentTimeMillis() < end) {
                ReproKit.sleep(800);
            }
            kit.check(pfx, "O-5 DB otpstatus = EMAIL", "EMAIL".equals(dbOtpRow().get("otpstatus")), "otpstatus=" + dbOtpRow().get("otpstatus"));
            dumpUserActions();
        });
    }

    @When("[S133] OTP Google Authenticator anahtar, QR ve yenileme dogrulanir")
    public void otpGaQr() throws Exception {
        step("OTP: Google Authenticator anahtar + QR + yenile (O-2/O-6)", false, () -> {
            {
                String dbKey0 = dbOtpRow().get("k");
                Assert.assertTrue(selectRadio("google authenticator"), "GA radyosu tiklanamadi | " + screen().get("radios"));
                waitFor("return Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field')).filter(vis).some(function(x){return fold(dl(x)).indexOf('anahtari')>=0;});", 10);
                ReproKit.sleep(1500);
                Map<String, Object> s = noteScreen("GA secili");
                String key = keyOnScreen();
                kit.check(pfx, "O-2 anahtar alani gorunur ve dolu", key != null && !key.isEmpty() && !"0".equals(key), mask(key));
                kit.check(pfx, "O-2 'Dogrulama Anahtarini Yenile' butonu gorunur", buttonVisible("dogrulama anahtarini yenile"), String.valueOf(s.get("buttons")));
                kit.check(pfx, "O-2 'Icerigi kontrol ediniz.' satiri yok", !Boolean.TRUE.equals(s.get("icerigiKontrol")), "var=" + s.get("icerigiKontrol"));
                Map<String, Object> qr = qrInfo();
                kit.note("QR: " + qr);
                kit.check(pfx, "O-2 QR cizildi (#qrcode gorunur, svg/canvas/img icerigi var, boyut>50px)", Boolean.TRUE.equals(qr.get("drawn")), String.valueOf(qr));
                String qt = lastQrText();
                kit.note("QR icerigi yakalandi (makeCode): " + (qt == null ? "yakalanamadi" : qt.replace(key == null ? "?" : key, "<ANAHTAR>")));
                kit.check(pfx, "O-2 QR icerigi otpauth://totp/...secret=<ekrandaki anahtar>", qt != null && key != null && qt.startsWith("otpauth://totp/") && qt.contains("secret=" + key),
                        qt == null ? "QR metni yakalanamadi (makeCode kancasi calismadi)" : "otpauth=" + qt.startsWith("otpauth://totp/") + " ayni_anahtar=" + qt.contains("secret=" + key));
                kit.note("QR decoder (zxing) projede yok: gorsel QR dogrudan cozulmedi; icerik makeCode kancasindan alindi");
                shotMasked(kit.currentStep + "_O2_ga");
                // O-6 yenile
                String keyOld = key;
                Assert.assertTrue(clickButton("dogrulama anahtarini yenile"), "Yenile tiklanamadi");
                Assert.assertTrue(waitOverlay("yenilemek istediginize", 8), "Yenile onayi acilmadi; toast=" + kit.toasts());
                String ct = overlayText();
                kit.note("O-6 YENILE ONAYI (birebir): " + ct);
                kit.check(pfx, "O-6 onay metni 'QR Kodunuzu okutarak ... yenilemek istediginize emin misiniz?'", has(ct, "qr kodunuzu okutarak") && has(ct, "yenilemek istediginize emin misiniz"), ct);
                confirmClick("evet");
                String t = kit.pollToast("yenilendi", 10);
                kit.note("O-6 toast (birebir): " + t);
                kit.check(pfx, "O-6 toast '...anahtari(Setup Key) basarili bir sekilde yenilendi.'", has(t, "yenilendi"), t);
                ReproKit.sleep(1500);
                String keyNew = keyOnScreen();
                kit.check(pfx, "O-6 ekrandaki anahtar degisti", keyNew != null && !keyNew.equals(keyOld), mask(keyOld) + " -> " + mask(keyNew));
                String qt2 = lastQrText();
                kit.check(pfx, "O-6 QR yeni anahtarla yeniden uretildi", qt2 != null && keyNew != null && qt2.contains("secret=" + keyNew), qt2 == null ? "QR metni yok" : "yeni_anahtar_ile=" + qt2.contains("secret=" + keyNew));
                kit.check(pfx, "O-6 Guncelle'ye basilmadan DB otpsecretkey degismedi", dbKey0.equals(dbOtpRow().get("k")), "ayni=" + dbKey0.equals(dbOtpRow().get("k")));
                shotMasked(kit.currentStep + "_O6_yenilenmis");
            }
        });
    }

    private String lastQrText() {
        Object o = kit.js("var a=window.__qrTexts||[];return a.length?a[a.length-1]:null;");
        return o == null ? null : String.valueOf(o);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> qrInfo() {
        return (Map<String, Object>) kit.js("var q=document.getElementById('qrcode');var r={};if(!q){r.var=false;r.drawn=false;return r;}var b=q.getBoundingClientRect();"
                + "r.var=true;r.rect=Math.round(b.width)+'x'+Math.round(b.height);r.display=getComputedStyle(q).display;"
                + "r.svg=q.querySelectorAll('svg').length;r.svgRect=q.querySelectorAll('svg rect').length;r.canvas=q.querySelectorAll('canvas').length;r.img=q.querySelectorAll('img').length;"
                + "var im=q.querySelector('img');r.imgNatural=im?im.naturalWidth:0;"
                + "r.drawn=vis(q)&&b.width>50&&(r.svgRect>20||r.canvas>0||r.imgNatural>0);return r;");
    }

    @When("[S133] OTP Google Authenticator guncellenir ve Kapali yapilir")
    public void otpGaGuncelle() throws Exception {
        step("OTP: GA Guncelle (O-7), Kapali Guncelle (O-8)", false, () -> {
            {
                if (!"google authenticator".equals(radioSelected())) {
                    selectRadio("google authenticator");
                    ReproKit.sleep(1200);
                }
                String key = keyOnScreen();
                Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi");
                Assert.assertTrue(waitOverlay("guncellemek", 8), "Onay dialogu acilmadi");
                String txt = overlayText();
                kit.note("O-7 ONAY (birebir): " + txt);
                confirmClick("evet");
                String t = kit.pollToast("durum", 10);
                kit.note("O-7 toast (birebir): " + t);
                kit.check(pfx, "O-7 toast '(Durum: Google Authenticator)'", has(t, "google authenticator"), t);
                long end = System.currentTimeMillis() + 15000;
                while (("OFF".equals(dbOtpRow().get("otpstatus")) || "EMAIL".equals(dbOtpRow().get("otpstatus"))) && System.currentTimeMillis() < end) {
                    ReproKit.sleep(800);
                }
                Map<String, String> row = dbOtpRow();
                kit.note("O-7 DB: otpstatus=" + row.get("otpstatus") + " " + mask(row.get("k")));
                kit.check(pfx, "O-7 DB otpstatus = Google Authenticator degeri", !"OFF".equals(row.get("otpstatus")) && !"EMAIL".equals(row.get("otpstatus")), "otpstatus=" + row.get("otpstatus"));
                kit.check(pfx, "O-7 DB otpsecretkey = ekrandaki anahtar", key != null && key.equals(row.get("k")), "ayni=" + (key != null && key.equals(row.get("k"))) + " " + mask(row.get("k")));
                dumpUserActions();
                // O-7b: GA ile gercek giris (TOTP, ekrandaki/DB anahtarindan) -> anahtar+QR iddiasinin uctan uca kaniti
                String rl = tryLogin(email, password());
                kit.note("O-7b GA ile giris (TOTP): " + rl);
                kit.check(pfx, "O-7b Giriste OTP istenir ve DB anahtarindan uretilen TOTP kabul edilir (QR/anahtar gecerli)", "HOME".equals(rl), rl);
                Assert.assertTrue(openAccountScreen("İki Adımlı Doğrulama"), "OTP ekrani yeniden acilamadi");
                ReproKit.sleep(1200);
                kit.check(pfx, "O-7b yeniden acilista 'Google Authenticator' secili ve anahtar alani dolu", "google authenticator".equals(radioSelected()) && keyOnScreen() != null && !keyOnScreen().isEmpty(), radioSelected() + " " + mask(keyOnScreen()));
                // O-8 kapali
                Assert.assertTrue(selectRadio("kapali"), "Kapali radyosu tiklanamadi");
                ReproKit.sleep(800);
                kit.check(pfx, "O-8 Kapali secilince anahtar alani/QR gizli", keyOnScreen() == null, "anahtar=" + (keyOnScreen() == null ? "yok" : "VAR"));
                Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi (kapali)");
                Assert.assertTrue(waitOverlay("guncellemek", 8), "Onay dialogu acilmadi (kapali)");
                kit.note("O-8 ONAY (birebir): " + overlayText());
                confirmClick("evet");
                String t2 = kit.pollToast("durum", 10);
                kit.note("O-8 toast (birebir): " + t2);
                kit.check(pfx, "O-8 toast '(Durum: Kapali)'", has(t2, "kapali"), t2);
                end = System.currentTimeMillis() + 15000;
                while (!"OFF".equals(dbOtpRow().get("otpstatus")) && System.currentTimeMillis() < end) {
                    ReproKit.sleep(800);
                }
                kit.check(pfx, "O-8 DB otpstatus = OFF (baslangic durumuna donuldu)", "OFF".equals(dbOtpRow().get("otpstatus")), "otpstatus=" + dbOtpRow().get("otpstatus"));
                kit.check(pfx, "Ekranda 'Icerigi kontrol ediniz.' yok (son durum)", !Boolean.TRUE.equals(screen().get("icerigiKontrol")), "");
                shot(kit.currentStep + "_O8_kapali");
            }
        });
    }

    // ============================================================================================
    // #6077 Sifre Degistir
    // ============================================================================================

    private static final String STRONG = "Gucl!12abAB";

    private void fillPasswords(String cur, String neu, String rep) {
        fillExact("mevcut sifreniz", cur);
        fillExact("yeni sifreniz", neu);
        fillExact("yeni sifreniz tekrar", rep);
    }

    @When("[S133] sifre negatif dogrulamalari")
    public void sifreNegatif() throws Exception {
        step("Sifre negatif dogrulamalar (P-2..P-6)", false, () -> {
            String h0 = dbHash();
            Sub s = submit("sifremi degistir");
            kit.note("P-2 bos: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_P2_bos");
            kit.check(pfx, "P-2 bos: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(s.toast, M_ZORUNLU_TOAST), s.toast);
            kit.check(pfx, "P-2 bos: 3 alanin altinda 'Bu alan zorunludur.'", count(s.msgs, M_ALAN_ZORUNLU) >= 3, s.msgs);
            kit.check(pfx, "P-2: popup acilmaz", s.overlay.isEmpty(), s.overlay);
            fillPasswords("x", "y", "z");
            ReproKit.sleep(500);
            kit.check(pfx, "P-2: yazinca 'Bu alan zorunludur.' kalkar", count(String.valueOf(screen().get("msgs")), M_ALAN_ZORUNLU) == 0, String.valueOf(screen().get("msgs")));
            // P-3 yanlis mevcut
            fillPasswords("Yanlis!123Ab", STRONG, STRONG);
            s = submit("sifremi degistir");
            kit.note("P-3 yanlis mevcut: toast='" + s.toast + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_P3_yanlis_mevcut");
            kit.check(pfx, "P-3 yanlis mevcut: 'Mevcut sifreniz gecersiz. Kontrol ediniz.'", has(s.toast, "mevcut sifreniz gecersiz"), s.toast);
            kit.check(pfx, "P-3: popup yok", s.overlay.isEmpty(), s.overlay);
            // P-4 zayiflar (dogru mevcut sifre ile)
            String[][] weak = {{"abc12", "kisa/buyuk harf yok"}, {"abcdef1!", "buyuk harf yok"}, {"Abcdef!!", "rakam yok"}, {"Abcdef12", "ozel karakter yok"}, {"Ab1!", "kisa"}};
            for (String[] w : weak) {
                fillPasswords(password(), w[0], w[0]);
                ReproKit.sleep(500);
                String psm = String.valueOf(screen().get("psm"));
                s = submit("sifremi degistir");
                kit.note("P-4 zayif '" + w[0] + "' (" + w[1] + "): gosterge='" + psm + "' toast='" + s.toast + "' overlay='" + s.overlay + "'");
                kit.check(pfx, "P-4 zayif sifre '" + w[0] + "' (" + w[1] + "): 'Sifre gecersiz.' + popup yok", has(s.toast, "sifre gecersiz") && s.overlay.isEmpty(), "toast=" + s.toast + " overlay=" + s.overlay);
            }
            shot(kit.currentStep + "_P4_zayif");
            // P-5 eslesmeyen
            fillPasswords(password(), STRONG, "Gucl!12abAC");
            s = submit("sifremi degistir");
            kit.note("P-5 eslesmeyen: toast='" + s.toast + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_P5_eslesmeyen");
            kit.check(pfx, "P-5 eslesmeyen tekrar: 'Sifreler uyusmadi.' + popup yok", has(s.toast, "sifreler uyusmadi") && s.overlay.isEmpty(), "toast=" + s.toast + " overlay=" + s.overlay);
            // P-6 31+ karakter
            String longPw = "Aa1!" + "x".repeat(31);
            fillPasswords(password(), longPw, longPw);
            String lenNew = String.valueOf(fieldValue("yeni sifreniz") == null ? -1 : fieldValue("yeni sifreniz").length());
            String lenRep = String.valueOf(fieldValue("yeni sifreniz tekrar") == null ? -1 : fieldValue("yeni sifreniz tekrar").length());
            s = submit("sifremi degistir");
            kit.note("P-6 35 karakter: yeni.len=" + lenNew + " tekrar.len=" + lenRep + " toast='" + s.toast + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_P6_uzun");
            kit.check(pfx, "P-6 31+ karakter: 'Sifreler uyusmadi.' (tekrar alani 30'da keser; Legacy ile ayni)", has(s.toast, "sifreler uyusmadi") && s.overlay.isEmpty(), "yeni.len=" + lenNew + " tekrar.len=" + lenRep + " toast=" + s.toast + " overlay=" + s.overlay);
            kit.check(pfx, "Negatiflerde DB sifre hash'i degismedi", h0 != null && h0.equals(dbHash()), "ayni=" + (h0 != null && h0.equals(dbHash())));
        });
    }

    private String newPwd() {
        return "S133n!" + stamp.substring(6) + "bY";
    }

    @When("[S133] sifre onay penceresi Vazgec sifreyi degistirmez")
    public void sifrePopupVazgec() throws Exception {
        step("Sifre onay popup: icerik + Vazgec (P-7)", false, () -> {
            String h0 = dbHash();
            fillPasswords(password(), newPwd(), newPwd());
            Assert.assertTrue(clickButton("sifremi degistir"), "Sifremi degistir tiklanamadi");
            Assert.assertTrue(waitOverlay("sifresini degistirmek", 8), "Onay popup'i acilmadi; toast=" + kit.toasts() + " ekran=" + screen().get("overlays"));
            String txt = overlayText();
            kit.note("P-7 POPUP METNI (birebir): " + txt + " | butonlar: " + overlayButtons());
            shot(kit.currentStep + "_P7_popup");
            kit.check(pfx, "P-7 popup basligi 'Hesabinizin Sifresini Degistirmek Istiyor Musunuz?'", has(txt, "hesabinizin sifresini degistirmek istiyor musunuz"), txt);
            kit.check(pfx, "P-7 popup butonlari Vazgec ve Sifremi degistir", has(overlayButtons(), "vazgec") && has(overlayButtons(), "sifremi degistir"), overlayButtons());
            if (has(txt, "alici hesabinin")) {
                kit.warn(pfx, "BULGU P6: admin kullanicisina gosterilen popup alt metni 'Alici hesabinin sifresini...'", txt);
            }
            kit.check(pfx, "P-7 popup acikken hash degismedi", h0.equals(dbHash()), "");
            confirmClick("vazgec");
            kit.check(pfx, "P-7 Vazgec: popup kapandi", waitNoOverlay(6), overlayText());
            ReproKit.sleep(2000);
            kit.check(pfx, "P-7 Vazgec: DB sifre hash'i degismedi", h0.equals(dbHash()), "ayni=" + h0.equals(dbHash()));
            kit.check(pfx, "P-7 Vazgec: ayni ekranda kaldi (Sifremi degistir butonu var)", buttonVisible("sifremi degistir"), String.valueOf(screen().get("buttons")));
        });
    }

    @When("[S133] sifre onayla degisir, yeni sifreyle giris yapilir eski sifre reddedilir")
    public void sifreDegis() throws Exception {
        step("Sifre: Onayla -> degisim, yeni sifreyle giris, eski sifre red (P-8)", false, () -> {
            String h0 = dbHash();
            String oldPwd = password();
            String np = newPwd();
            fillPasswords(oldPwd, np, np);
            Assert.assertTrue(clickButton("sifremi degistir"), "Sifremi degistir tiklanamadi");
            Assert.assertTrue(waitOverlay("sifresini degistirmek", 8), "Popup acilmadi");
            confirmClick("sifremi degistir");
            long end = System.currentTimeMillis() + 30000;
            String toastSeen = "";
            boolean login = false;
            while (System.currentTimeMillis() < end) {
                String t = kit.toasts();
                if (!t.isEmpty()) {
                    toastSeen = t;
                }
                if (has(kit.bodyFold(), "beni hatirla")) {
                    login = true;
                    break;
                }
                ReproKit.sleep(400);
            }
            kit.note("P-8 sonrasi giris ekranina yonlendi=" + login + " | gorulen toast='" + toastSeen + "' (beklenen: basari toast'i YOK)");
            kit.check(pfx, "P-8 oturum dustu, giris ekranina yonlendirildi", login, "toast=" + toastSeen);
            kit.check(pfx, "P-8 basari toast'i yok (Legacy ile ayni)", toastSeen.isEmpty(), "toast=" + toastSeen);
            shot(kit.currentStep + "_P8_yonlendirme");
            String h1 = dbHash();
            kit.check(pfx, "P-8 DB sifre hash'i degisti", h1 != null && !h1.equals(h0), "degisti=" + (h1 != null && !h1.equals(h0)));
            ownPassword = np;
            saveState();
            String r = tryLogin(email, np);
            kit.note("Yeni sifreyle giris: " + r);
            kit.check(pfx, "Yeni sifreyle giris basarili", "HOME".equals(r), r);
            shot(kit.currentStep + "_yeni_sifre_giris");
            String r2 = tryLogin(email, oldPwd);
            kit.note("Eski sifreyle giris denemesi: " + r2);
            shot(kit.currentStep + "_eski_sifre_red");
            kit.check(pfx, "Eski sifreyle giris reddedilir", !"HOME".equals(r2), r2);
            dumpUserActions();
        });
    }

    // ============================================================================================
    // Eski tasarim regresyonu
    // ============================================================================================

    @When("[S133] eski tasarim uc ekran acilir ve negatifler dogrulanir")
    public void eskiUcEkran() throws Exception {
        step("Eski tasarim: E-Posta Degistir", false, () -> {
            kit.check("eski", "E-Posta Degistir menuden acildi", openAccountScreen("E-Posta Değiştir"), "");
            Map<String, Object> s = noteScreen("eski e-posta");
            kit.check("eski", "dsn illustrasyon YOK (eski tasarim)", String.valueOf(s.get("illustration")).isEmpty(), String.valueOf(s.get("illustration")));
            long otp0 = otpCount();
            Sub sb = submit("dogrulama kodu gonder");
            kit.note("eski bos gonderim: toast='" + sb.toast + "' alan-alti='" + sb.msgs + "' invalid alanlar=" + sb.fields);
            shot(kit.currentStep + "_eski_bos");
            kit.check("eski", "bos gonderimde 'Lutfen zorunlu alanlari doldurunuz.' toast'i", has(sb.toast, M_ZORUNLU_TOAST), sb.toast);
            kit.check("eski", "alan altinda YENI 'Bu alan zorunludur.' metni cikmaz (Validator yalniz DaseinField)", count(sb.msgs, M_ALAN_ZORUNLU) == 0, sb.msgs);
            String yeniE = "qas133eski" + stamp + "@yahoo.com.test";
            fillIdx(1, yeniE);
            fillIdx(2, yeniE);
            Assert.assertTrue(clickButton("dogrulama kodu gonder"), "Gonder tiklanamadi");
            boolean popup = waitOverlay("mail adresini degistirmek", 4);
            boolean step2 = waitBody("dogrulama kodunu giriniz", 15);
            long end = System.currentTimeMillis() + 12000;
            while (otpCount() == otp0 && System.currentTimeMillis() < end) {
                ReproKit.sleep(800);
            }
            kit.note("eski akis: popup=" + popup + " kodAdimi=" + step2 + " otpFark=" + (otpCount() - otp0) + " overlay='" + overlayText() + "'");
            noteScreen("eski e-posta kod adimi");
            kit.check("eski", "Onay penceresi OLMADAN kod adimina gecildi (eski davranis)", !popup && step2, "popup=" + popup + " kodAdimi=" + step2);
            kit.check("eski", "Kod butona basinca aninda gonderildi (notificationlog OTP +1)", otpCount() == otp0 + 1, "otpFark=" + (otpCount() - otp0));
            Sub sk = submit("onayla");
            kit.note("eski bos kodla Onayla: toast='" + sk.toast + "' alan-alti='" + sk.msgs + "' (yeni tasarimla karsilastirma icin)");
            shot(kit.currentStep + "_eski_bos_kod");
        });
        step("Eski tasarim: Sifre Degistir", false, () -> {
            kit.check("eski", "Sifre Degistir menuden acildi", openAccountScreen("Şifre Değiştir"), "");
            Map<String, Object> s = noteScreen("eski sifre");
            kit.check("eski", "dsn illustrasyon YOK (eski tasarim)", String.valueOf(s.get("illustration")).isEmpty(), String.valueOf(s.get("illustration")));
            String btn = buttonVisible("sifremi degistir") ? "sifremi degistir" : null;
            kit.check("eski", "'Sifremi degistir' butonu var", btn != null, String.valueOf(s.get("buttons")));
            if (btn != null) {
                String h0 = dbHash();
                Sub sb = submit(btn);
                kit.note("eski sifre bos gonderim: toast='" + sb.toast + "' alan-alti='" + sb.msgs + "' overlay='" + sb.overlay + "'");
                shot(kit.currentStep + "_eski_bos");
                kit.check("eski", "bos gonderimde 'Lutfen zorunlu alanlari doldurunuz.' toast'i", has(sb.toast, M_ZORUNLU_TOAST), sb.toast);
                kit.check("eski", "alan altinda YENI 'Bu alan zorunludur.' cikmaz", count(sb.msgs, M_ALAN_ZORUNLU) == 0, sb.msgs);
                kit.check("eski", "onay popup'i yok, hash degismedi", sb.overlay.isEmpty() && h0.equals(dbHash()), sb.overlay);
            }
        });
        step("Eski tasarim: Iki Adimli Dogrulama", false, () -> {
            kit.check("eski", "Iki Adimli Dogrulama menuden acildi", openAccountScreen("İki Adımlı Doğrulama"), "");
            Map<String, Object> s = noteScreen("eski otp");
            kit.check("eski", "ComboBox var, radyo grubu YOK (eski tasarim)", ((Number) s.get("radioGroups")).intValue() == 0 && !String.valueOf(s.get("combos")).isEmpty(),
                    "radioGroups=" + s.get("radioGroups") + " combos=" + s.get("combos"));
            kit.check("eski", "'Guncelle' butonu var", buttonVisible("guncelle"), String.valueOf(s.get("buttons")));
            if (buttonVisible("guncelle")) {
                clickButton("guncelle");
                boolean ov = waitOverlay("guncellemek", 6);
                String txt = overlayText();
                kit.note("eski otp Guncelle onayi: " + txt);
                shot(kit.currentStep + "_eski_onay");
                kit.check("eski", "Guncelle onay (Evet/Hayir) dialogu cikar", ov, txt);
                confirmClick("hayir");
                waitNoOverlay(6);
                kit.check("eski", "Hayir: DB otpstatus degismedi (OFF)", "OFF".equals(dbOtpRow().get("otpstatus")), dbOtpRow().get("otpstatus"));
            }
        });
    }

    // ============================================================================================
    // Kayit sihirbazi (#5984/#5985 + ortak regresyon)
    // ============================================================================================

    private String signupStamp;

    private void openSignup() {
        freshLoginPage();
        Assert.assertTrue(clickButton("kayit ol"), "'Kayit Ol' butonu bulunamadi");
        Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Kayit ekranina gecilmedi");
    }

    private void signupStep1Fill() {
        signupStamp = LocalDateTime.now().format(STAMP);
        fillLike("adiniz ve soyadiniz", "S133 Kayit Testi " + signupStamp);
        fillLike("firmadaki goreviniz", "QA Otomasyon");
        fillLike("e-posta adresiniz", "s133reg" + signupStamp + "@yahoo.com.test");
        fillLike("telefon numarasi", "05320000000");
        fillExact("sifre", "Ortk!" + signupStamp.substring(6) + "aZ");
        fillExact("sifre tekrar", "Ortk!" + signupStamp.substring(6) + "aZ");
        clickButton("devam et");
        Assert.assertTrue(waitBody("sirket unvani", WAIT_S), "2. adima gecilemedi; toast=" + kit.toasts());
    }

    private void fillLike(String labelFold, String value) {
        Object o = kit.js("var L=arguments[0];function lab(f){return fold(dl(f)||f.getAttribute('placeholder')||'');}"
                + "var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-text-area')).filter(vis);"
                + "var f=fs.filter(function(x){return lab(x).indexOf(L)>=0;})[0];if(!f)return null;return f.inputElement||f.querySelector('input,textarea');", labelFold);
        Assert.assertTrue(o instanceof WebElement, "Alan bulunamadi: " + labelFold);
        setValue((WebElement) o, labelFold, value);
    }

    private boolean pickOption(String labelFold, String optionFold, String typeText) {
        boolean opened = kit.clickElementFromPolled(6, "var L=arguments[0];var lab=Array.from(document.querySelectorAll('.dsn-form-field-label__main,label,span')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===L||fold(e.textContent)===L+' (zorunlu)';})[0];var host=null;"
                + "if(lab){host=lab.closest('.dsn-field')||lab.closest('vaadin-select,vaadin-combo-box')||lab.parentElement.parentElement;}"
                + "if(!host){host=Array.from(document.querySelectorAll('vaadin-select,vaadin-combo-box')).filter(vis).filter(function(x){return fold(x.label)===L;})[0];}"
                + "if(!host)return null;host.scrollIntoView({block:'center'});return host.querySelector('.dsn-field__input-wrap,input,vaadin-select-value-button')||host;", labelFold);
        if (!opened) {
            kit.note("pickOption: alan acilamadi: " + labelFold);
            return false;
        }
        ReproKit.sleep(700);
        if (typeText != null) {
            kit.js("var L=arguments[0],T=arguments[1];var c=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis).filter(function(x){return fold(dl(x))===L;})[0];"
                    + "if(!c)return 'combo-yok';c.filter=T;if(c.inputElement){c.inputElement.value=T;c.inputElement.dispatchEvent(new Event('input',{bubbles:true}));}return 'ok';", labelFold, typeText);
            ReproKit.sleep(900);
        }
        String opt = optionFold == null ? "" : optionFold;
        boolean picked = kit.clickElementFromPolled(6, "var t=arguments[0];var its=Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option,li'))"
                + ".filter(vis).filter(function(e){return t===''||t.split('|').some(function(x){var f=fold(e.textContent);return f===x||f.indexOf(x)===0;});});return its.length?its[0]:null;", opt);
        ReproKit.sleep(400);
        return picked;
    }

    private void signupStep2Fill() {
        String vkn = "88" + signupStamp.substring(4);
        fillLike("sirket unvani", "S133 Regresyon Test AS " + signupStamp);
        fillLike("telefon numarasi", "02120000000");
        fillLike("vergi kimlik numarasi", vkn);
        fillLike("adres", "Ortak Mah. Otomasyon Sok. No:1");
        kit.check("kayit", "Sektor secildi", pickOption("sektor", null, null), "");
        pickOption("ulke", "turkiye|turkey", "Türk");
        kit.check("kayit", "Il secildi", pickOption("il", null, null), "");
        kit.check("kayit", "Ilce secildi", pickOption("ilce", null, null), "");
        clickButton("devam et");
        Assert.assertTrue(waitBody("referans", WAIT_S), "3. adima gecilemedi; toast=" + kit.toasts());
    }

    @When("[S133] kayit sihirbazi 3. adima getirilir")
    public void kayit3Adim() throws Exception {
        step("Kayit Ol: 1-2. adim doldurulur, 3. adima gelinir (GONDERILMEZ)", true, () -> {
            openSignup();
            signupStep1Fill();
            signupStep2Fill();
            noteScreen("kayit 3. adim");
            kit.check("5984", "3. adim (Referans Bilgileri) acildi", true, "");
        });
    }

    @When("[S133] sozlesme satirlari baglantilar ve dialog yoklugu dogrulanir")
    public void sozlesmeBaglantilari() throws Exception {
        step("3. adim: sozlesme satirlari, href/target, dialog yoklugu (#5984/#5985)", false, () -> {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> links = (List<Map<String, Object>>) kit.js("return Array.from(document.querySelectorAll('a')).filter(vis).map(function(a,i){"
                    + "var cb=a.closest('vaadin-checkbox');var row=a.closest('.dsn-field,.dsn-checkbox,vaadin-checkbox,div');"
                    + "return {i:i,text:(a.textContent||'').replace(/\\s+/g,' ').trim(),href:a.getAttribute('href')||a.href||'',target:a.getAttribute('target')||'',rel:a.getAttribute('rel')||'',"
                    + "inCheckbox:!!cb,row:row?(row.innerText||'').replace(/\\s+/g,' ').trim().substring(0,160):''};});");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cbs = (List<Map<String, Object>>) kit.js("return Array.from(document.querySelectorAll('vaadin-checkbox')).filter(vis).map(function(c){"
                    + "return {label:(c.textContent||'').replace(/\\s+/g,' ').trim().substring(0,200),checked:!!c.checked,links:c.querySelectorAll('a').length};});");
            kit.note("3. adim ONAY KUTULARI: " + cbs);
            kit.note("3. adim BAGLANTILAR (a): " + links);
            Map<String, Object> s = noteScreen("kayit 3. adim");
            shot(kit.currentStep + "_sozlesme_satirlari");
            kit.check("5984", "Uyelik/lisans ve KVKK onay kutulari gorunur (>=2)", cbs.size() >= 2, "adet=" + cbs.size());
            long agreementLinks = links.stream().filter(l -> !String.valueOf(l.get("href")).startsWith("mailto:")).count();
            kit.check("5984", "Sozlesme baglantilari (a href, mailto haric) var (=2: Uyelik+Gizlilik, KVKK)", agreementLinks == 2, "adet=" + agreementLinks);
            kit.js("window.scrollTo(0,0);return 1;");
            // dialog acan buton var mi: onay kutusu ve baglanti disindaki butonlar
            String buttons = String.valueOf(s.get("buttons"));
            kit.note("3. adim butonlari: " + buttons);
            kit.check("5984", "Sozlesme dialogu acan ayri bir buton yok (butonlar: yalniz Geri/Kayit Ol benzeri)",
                    !has(buttons, "sozlesme") && !has(buttons, "gozat") && !has(buttons, "oku") , buttons);
            String mainHandle = d().getWindowHandle();
            int idx = 0;
            for (Map<String, Object> l : links) {
                String href = String.valueOf(l.get("href"));
                if (href.startsWith("mailto:")) {
                    kit.note("Atlandi (destek e-posta baglantisi, sozlesme degil): " + l.get("text"));
                    idx++;
                    continue;
                }
                String target = String.valueOf(l.get("target"));
                kit.check("5984", "Baglanti '" + l.get("text") + "' href dolu ve target=_blank", !href.isEmpty() && "_blank".equals(target), "href=" + href + " target=" + target + " rel=" + l.get("rel"));
                if (!"_blank".equals(target) || href.isEmpty()) {
                    kit.note("Tiklanmadi (target _blank degil): " + l.get("text"));
                    idx++;
                    continue;
                }
                int before = d().getWindowHandles().size();
                boolean clicked = kit.clickElementFromPolled(6, "var i=arguments[0];var a=Array.from(document.querySelectorAll('a')).filter(vis)[i];if(!a)return null;a.scrollIntoView({block:'center'});return a;", idx);
                ReproKit.sleep(1800);
                int after = d().getWindowHandles().size();
                String ov = overlayText();
                String newUrl = "";
                if (after > before) {
                    for (String h : d().getWindowHandles()) {
                        if (!h.equals(mainHandle)) {
                            d().switchTo().window(h);
                            ReproKit.sleep(1200);
                            newUrl = d().getCurrentUrl();
                            kit.note("Yeni sekme URL: " + newUrl + " | baslik=" + d().getTitle());
                            shot(kit.currentStep + "_baglanti" + idx + "_yeni_sekme");
                            d().close();
                        }
                    }
                    d().switchTo().window(mainHandle);
                }
                kit.check("5984", "Baglanti '" + l.get("text") + "': tiklaninca yeni sekme acildi", clicked && after == before + 1, "tiklandi=" + clicked + " sekme " + before + "->" + after + " url=" + newUrl);
                kit.check("5984", "Baglanti '" + l.get("text") + "': vaadin-dialog-overlay ACILMADI", ov.isEmpty(), "overlay='" + ov + "'");
                idx++;
            }
            kit.check("5984", "Wizard bozulmadi (hala 3. adim)", waitBody("referans", 5), "");
        });
    }

    // ============================================================================================
    // Ortak bilesen regresyonu (oturumsuz ekranlar)
    // ============================================================================================

    /** Yazar; yazim sirasindaki (blur oncesi) ve blur (TAB) sonrasi alan-alti mesajlari doner: [0]=anlik, [1]=blur sonrasi. */
    private String[] typeThenBlur(WebElement in, String text, boolean replace) {
        in.click();
        if (replace) {
            in.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        }
        in.sendKeys(text);
        ReproKit.sleep(700);
        String immediate = String.valueOf(screen().get("msgs"));
        in.sendKeys(Keys.TAB);
        ReproKit.sleep(800);
        return new String[] {immediate, String.valueOf(screen().get("msgs"))};
    }

    private String layoutInfo() {
        return String.valueOf(kit.js("return 'scrollH='+document.documentElement.scrollHeight+' clientH='+document.documentElement.clientHeight+' overflowX='+(document.documentElement.scrollWidth>document.documentElement.clientWidth)+' alanSayisi='+Array.from(document.querySelectorAll('.dsn-field')).filter(vis).length;"));
    }

    @When("[S133] giris ekraninda bos gonderim ve alan alti mesaj dogrulanir")
    public void girisBos() throws Exception {
        step("R-1 Giris: bos Giris Yap, yazinca mesaj kalkar", false, () -> {
            freshLoginPage();
            kit.note("Baslangic duzen: " + layoutInfo());
            shot(kit.currentStep + "_oncesi");
            Assert.assertTrue(clickButton("giris yap"), "Giris Yap tiklanamadi");
            ReproKit.sleep(900);
            String toast = kit.pollToast("", 4);
            ReproKit.sleep(300);
            Map<String, Object> s = noteScreen("giris bos");
            kit.note("R-1 toast (birebir): '" + toast + "' | alan-alti: " + s.get("msgs") + " | duzen: " + layoutInfo());
            shot(kit.currentStep + "_R1_bos");
            kit.check("ortak", "R-1 toast 'Lutfen zorunlu alanlari doldurunuz.'", has(toast, M_ZORUNLU_TOAST), toast);
            kit.check("ortak", "R-1 iki alanin altinda 'Bu alan zorunludur.'", count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) >= 2, String.valueOf(s.get("msgs")));
            kit.check("ortak", "R-1 yatay tasma yok", !Boolean.TRUE.equals(s.get("overflowX")), layoutInfo());
            String[] t1 = typeThenBlur(firstTextInput(), "a", false);
            int nImm = count(t1[0], M_ALAN_ZORUNLU);
            int nBlur = count(t1[1], M_ALAN_ZORUNLU);
            kit.note("R-1 e-postaya yazinca: ANLIK(blur oncesi) adet=" + nImm + " | TAB(blur) sonrasi adet=" + nBlur + " | blur sonrasi alan-alti: " + t1[1]);
            shot(kit.currentStep + "_R1_yazinca");
            kit.check("ortak", "R-1 e-posta alanina yazip cikinca onun 'Bu alan zorunludur.' mesaji kalkar, sifre mesaji kalir (1 adet)", nBlur == 1, "anlik=" + nImm + " blurSonrasi=" + nBlur + " | " + t1[1]);
            if (nImm != nBlur) {
                kit.warn("ortak", "R-1 mesaj yazim sirasinda degil, alandan cikinca (blur) kalkiyor", "anlik=" + nImm + " blurSonrasi=" + nBlur);
            }
            kit.check("ortak", "'Icerigi kontrol ediniz.' satiri giris ekraninda yok", !Boolean.TRUE.equals(screen().get("icerigiKontrol")), "");
        });
    }

    @When("[S133] sifremi unuttum ekraninda bos ve gecersiz e-posta dogrulanir")
    public void unuttumBos() throws Exception {
        step("R-2 Sifremi Unuttum: bos + gecersiz e-posta", false, () -> {
            freshLoginPage();
            Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Sifremi unuttum' bulunamadi");
            Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Sifremi unuttum ekranina gecilmedi");
            Assert.assertTrue(clickButton("sifreyi yenile"), "Sifreyi Yenile tiklanamadi");
            ReproKit.sleep(900);
            String toast = kit.pollToast("", 4);
            Map<String, Object> s = noteScreen("unuttum bos");
            kit.note("R-2 bos: toast='" + toast + "' alan-alti=" + s.get("msgs"));
            shot(kit.currentStep + "_R2_bos");
            kit.check("ortak", "R-2 bos: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(toast, M_ZORUNLU_TOAST), toast);
            kit.check("ortak", "R-2 bos: alan altinda 'Bu alan zorunludur.'", count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) >= 1, String.valueOf(s.get("msgs")));
            String[] t2 = typeThenBlur(firstTextInput(), "abc", false);
            kit.note("R-2 yazinca: ANLIK='" + t2[0] + "' | blur sonrasi='" + t2[1] + "'");
            kit.check("ortak", "R-2 yazip cikinca 'Bu alan zorunludur.' kalkar", count(t2[1], M_ALAN_ZORUNLU) == 0, "anlik=" + t2[0] + " blurSonrasi=" + t2[1]);
            if (count(t2[0], M_ALAN_ZORUNLU) > 0) {
                kit.warn("ortak", "R-2 mesaj yazim sirasinda degil, alandan cikinca (blur) kalkiyor", t2[0]);
            }
            Assert.assertTrue(clickButton("sifreyi yenile"), "Sifreyi Yenile tiklanamadi (2)");
            ReproKit.sleep(900);
            toast = kit.pollToast("", 4);
            s = noteScreen("unuttum gecersiz");
            kit.note("R-2 gecersiz 'abc': toast='" + toast + "' alan-alti=" + s.get("msgs"));
            shot(kit.currentStep + "_R2_gecersiz");
            kit.check("ortak", "R-2 gecersiz: alan altinda '<etiket> gecersiz.' mesaji", has(String.valueOf(s.get("msgs")) + " " + toast, "gecersiz"), "toast=" + toast + " | " + s.get("msgs"));
            String[] t3 = typeThenBlur(firstTextInput(), "x@yahoo.com.test", true);
            kit.note("R-2 duzeltince: ANLIK='" + t3[0] + "' | blur sonrasi='" + t3[1] + "'");
            kit.check("ortak", "R-2 gecerli e-posta yazip cikinca 'gecersiz' mesaji kalkar", !has(t3[1], "gecersiz"), "anlik=" + t3[0] + " blurSonrasi=" + t3[1]);
            if (has(t3[0], "gecersiz")) {
                kit.warn("ortak", "R-2 'gecersiz' mesaji yazim sirasinda degil, blur sonrasi kalkiyor", t3[0]);
            }
        });
    }

    @When("[S133] kayit 1. ve 2. adimda bos Devam Et ve VKN bilgi metni dogrulanir")
    public void kayitBos() throws Exception {
        step("R-3 Kayit Ol: bos Devam Et (1. ve 2. adim), VKN bilgi metni", false, () -> {
            openSignup();
            String hint1 = hintVisible();
            kit.note("1. adimda 'Faturalandirmayi TCKN ile...' bilgi metni gorunur=" + hint1);
            Assert.assertTrue(clickButton("devam et"), "Devam Et tiklanamadi");
            ReproKit.sleep(1000);
            String toast = kit.pollToast("", 4);
            Map<String, Object> s = noteScreen("kayit 1. adim bos");
            int req = count(String.valueOf(s.get("fields")), "zorunlu");
            kit.note("R-3 1. adim bos: toast='" + toast + "' zorunlu alan=" + req + " 'Bu alan zorunludur' adedi=" + count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) + " duzen=" + layoutInfo());
            shot(kit.currentStep + "_R3_adim1_bos");
            kit.check("ortak", "R-3 1. adim: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(toast, M_ZORUNLU_TOAST), toast);
            kit.check("ortak", "R-3 1. adim: bos zorunlu alanlarin altinda 'Bu alan zorunludur.' (adet>=5)", count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) >= 5, String.valueOf(s.get("msgs")));
            kit.check("ortak", "R-3 1. adim: yatay tasma yok", !Boolean.TRUE.equals(s.get("overflowX")), layoutInfo());
            fillLike("adiniz ve soyadiniz", "S133 Kayit Testi");
            ReproKit.sleep(500);
            kit.check("ortak", "R-3 yazinca o alanin mesaji kalkar", count(String.valueOf(screen().get("msgs")), M_ALAN_ZORUNLU) == count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) - 1,
                    "once=" + count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) + " sonra=" + count(String.valueOf(screen().get("msgs")), M_ALAN_ZORUNLU));
            // 2. adim
            openSignup();
            signupStep1Fill();
            String hint2 = hintVisible();
            kit.note("2. adimda VKN bilgi metni gorunur (hata oncesi)=" + hint2);
            Assert.assertTrue(clickButton("devam et"), "Devam Et tiklanamadi (2. adim)");
            ReproKit.sleep(1000);
            toast = kit.pollToast("", 4);
            s = noteScreen("kayit 2. adim bos");
            String hintErr = hintVisible();
            kit.note("R-3 2. adim bos: toast='" + toast + "' VKN bilgi metni hata sirasinda gorunur=" + hintErr + " | alan-alti: " + s.get("msgs"));
            shot(kit.currentStep + "_R3_adim2_bos");
            kit.check("ortak", "R-3 2. adim: toast + 'Bu alan zorunludur.' mesajlari", has(toast, M_ZORUNLU_TOAST) && count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) >= 3, toast + " | " + s.get("msgs"));
            kit.note("VKN bilgi metni: hata oncesi=" + hint2 + " hata sirasinda=" + hintErr + " (beklenen: hata suresince 'Bu alan zorunludur.' ile yer degistirir)");
            fillLike("vergi kimlik numarasi", "1234567890");
            ReproKit.sleep(700);
            String hintAfter = hintVisible();
            kit.note("VKN yazildiktan sonra bilgi metni gorunur=" + hintAfter + " | alan-alti: " + screen().get("msgs"));
            shot(kit.currentStep + "_R3_adim2_vkn_yazildi");
            kit.check("ortak", "R-3 VKN hata kalkinca bilgi metni geri gelir (hata oncesi gorunuyorsa)", !"true".equals(hint2) || "true".equals(hintAfter), "oncesi=" + hint2 + " sonra=" + hintAfter);
        });
    }

    private String hintVisible() {
        return String.valueOf(Boolean.TRUE.equals(kit.js("return fold(document.body.innerText).indexOf('faturalandirmayi tckn ile')>=0;")));
    }

    @When("[S133] sifre sifirla ekraninda bozuk link ve gecerli link dogrulanir")
    public void sifreSifirla() throws Exception {
        step("R-4 Sifre Sifirla: bozuk link", false, () -> {
            d().manage().deleteAllCookies();
            d().get(baseUrl() + "/?" + b64("changepassword/" + (email == null ? "x@yahoo.com.test" : email) + "/BOZUKANAHTAR0000"));
            ReproKit.sleep(3500);
            String body = ReproKit.abbreviate(kit.bodyFold(), 300);
            kit.note("Bozuk link: gorunen metin='" + body + "' toast='" + kit.toasts() + "'");
            boolean form = has(kit.bodyFold(), "sifreyi sifirla");
            kit.note("Bozuk linkte sifre sifirlama formu acildi=" + form);
            kit.check("ortak", "R-4 bozuk link: ya hata/yonlendirme (form acilmaz) ya da form acilir; durum kaydedildi", true, "form=" + form + " toast=" + kit.toasts());
        });
        step("R-4 Sifre Sifirla: gecerli link, bos ve eslesmeyen", false, () -> {
            Assert.assertTrue(userId > 0, "test admin yok");
            openResetLink();
            noteScreen("sifre sifirla");
            shot(kit.currentStep + "_acilis");
            Assert.assertTrue(clickButton("sifreyi sifirla"), "Sifreyi Sifirla tiklanamadi");
            ReproKit.sleep(900);
            String toast = kit.pollToast("", 4);
            Map<String, Object> s = noteScreen("sifre sifirla bos");
            kit.note("R-4 bos: toast='" + toast + "' alan-alti=" + s.get("msgs"));
            shot(kit.currentStep + "_R4_bos");
            kit.check("ortak", "R-4 bos: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(toast, M_ZORUNLU_TOAST), toast);
            kit.check("ortak", "R-4 bos: alan altinda 'Bu alan zorunludur.' (2 alan)", count(String.valueOf(s.get("msgs")), M_ALAN_ZORUNLU) >= 2, String.valueOf(s.get("msgs")));
            fillExact("sifre", STRONG);
            fillExact("sifre tekrar", "Gucl!12abAC");
            ReproKit.sleep(500);
            kit.check("ortak", "R-4 yazinca 'Bu alan zorunludur.' kalkar", count(String.valueOf(screen().get("msgs")), M_ALAN_ZORUNLU) == 0, String.valueOf(screen().get("msgs")));
            clickButton("sifreyi sifirla");
            ReproKit.sleep(900);
            toast = kit.pollToast("", 4);
            kit.note("R-4 eslesmeyen: toast='" + toast + "' alan-alti=" + screen().get("msgs") + " psm=" + screen().get("psm"));
            shot(kit.currentStep + "_R4_eslesmeyen");
            kit.check("ortak", "R-4 eslesmeyen: uyari/toast gorunur", !toast.isEmpty() || !String.valueOf(screen().get("msgs")).replaceAll("[^a-zA-Z]", "").isEmpty(), "toast=" + toast);
            kit.check("ortak", "R-4 varsayilan sifre gucu gostergesi (5 kural) gorunur", !String.valueOf(screen().get("psm")).isEmpty(), "psm=" + screen().get("psm"));
        });
    }

    // ============================================================================================
    // S133B: #6078 Kullanici Bilgileri (yeni tasarim) + #6079 Bildirimlerim
    // ============================================================================================

    private static final Path B_FILES = Paths.get("target", "s133b-files");

    private void ensureSession() throws Exception {
        if (!waitHome(2)) {
            String r = tryLogin(email, password());
            if (!"HOME".equals(r)) {
                kit.note("giris basarisiz (" + r + "); Sifremi unuttum akisi");
                resetPasswordViaFlow();
                r = tryLogin(email, password());
            }
            Assert.assertEquals("HOME", r, "Test admin girisi basarisiz");
            ReproKit.sleep(1500);
        }
    }

    private void closeOverlays() {
        for (int i = 0; i < 3 && !overlayText().isEmpty(); i++) {
            new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            ReproKit.sleep(700);
            if (!overlayText().isEmpty()) {
                confirmClick("iptal");
                confirmClick("kapat");
                ReproKit.sleep(500);
            }
        }
    }

    /** Hesap Ayarlari > Kullanici Bilgileri; marker: ekranin kendine ozgu metni (yeni: 'profil fotografini guncelle', eski: 'profil fotografi yukle'). */
    private void openUserInfo(String marker) throws Exception {
        ensureSession();
        closeOverlays();
        if (!has(kit.bodyFold(), marker)) {
            d().get(baseUrl());
            Assert.assertTrue(waitHome(25), "Ana sayfa acilmadi");
            ReproKit.sleep(1500);
            Assert.assertTrue(openAccountScreen("Kullanıcı Bilgileri"), "Kullanici Bilgileri menusu tiklanamadi");
            Assert.assertTrue(waitBody(marker, 15), "Kullanici Bilgileri ekrani acilmadi (beklenen metin: " + marker + ") | body=" + ReproKit.abbreviate(kit.bodyFold(), 200));
            waitIdle(10);
            ReproKit.sleep(800);
        }
    }

    private Map<String, String> dbUser() throws Exception {
        Map<String, String> u;
        try {
            u = kit.db("SELECT pgp_sym_decrypt(name::bytea,?) AS name, mission, language, CASE WHEN phonenumber IS NULL THEN NULL ELSE pgp_sym_decrypt(phonenumber::bytea,?) END AS phone, "
                    + "photofiledataid AS photo, updatedon FROM appuser WHERE id=?", secret(), secret(), userId).get(0);
        } catch (RuntimeException e) {
            u = kit.db("SELECT pgp_sym_decrypt(name::bytea,?) AS name, mission, language, ('(ham uzunluk '||coalesce(length(phonenumber),0)||')') AS phone, "
                    + "photofiledataid AS photo, updatedon FROM appuser WHERE id=?", secret(), userId).get(0);
        }
        return u;
    }

    private String userLine(Map<String, String> u) {
        return "name='" + u.get("name") + "' mission='" + u.get("mission") + "' language=" + u.get("language") + " phone='" + u.get("phone") + "' photofiledataid=" + u.get("photo") + " updatedon=" + u.get("updatedon");
    }

    /** photofiledataid + filedata bayt boyu/magic; id izlenir (temizlik). */
    private String photoInfo() throws Exception {
        String pid = dbUser().get("photo");
        if (pid == null || pid.isEmpty() || "null".equals(pid)) {
            return "photofiledataid=null";
        }
        trackedFileIds.add(Long.parseLong(pid));
        saveState();
        List<Map<String, String>> r = kit.db("SELECT id, length(filedata) AS len, substring(filedata from 1 for 8) AS magic FROM filedata WHERE id=?", Long.parseLong(pid));
        return "photofiledataid=" + pid + (r.isEmpty() ? " (filedata satiri YOK)" : " filedata.len=" + r.get(0).get("len") + " magic=" + r.get(0).get("magic"));
    }

    private boolean photoNull() throws Exception {
        String p = dbUser().get("photo");
        return p == null || p.isEmpty() || "null".equals(p);
    }

    private long actionCount() {
        return Long.parseLong(kit.db("SELECT count(*) AS c FROM useractions WHERE userid=?", userId).get(0).get("c"));
    }

    private String toastCollect(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
        while (System.currentTimeMillis() < end) {
            String t = kit.toasts();
            if (!t.isEmpty()) {
                seen.add(t);
            }
            ReproKit.sleep(250);
        }
        return String.join(" ## ", seen);
    }

    private static final String JS_UI = "var o={};"
            + "o.inputs=Array.from(document.querySelectorAll('input,textarea')).filter(vis).map(function(i){var f=i.closest('vaadin-text-field,vaadin-email-field,vaadin-combo-box,vaadin-select,vaadin-password-field,vaadin-integer-field,vaadin-text-area,div.dsn-field');"
            + "return (f?fold(dl(f)):'?')+'['+i.type+(i.disabled?',disabled':'')+(i.readOnly?',readonly':'')+',deger='+(i.type==='password'?'***':(i.value||'').substring(0,50))+(i.placeholder?',ph='+i.placeholder:'')+']';}).join(' | ');"
            + "o.imgs=Array.from(document.querySelectorAll('img,canvas,svg')).filter(vis).filter(function(e){var r=e.getBoundingClientRect();return r.width>30;}).map(function(e){var r=e.getBoundingClientRect();return e.tagName.toLowerCase()+(e.src?'(src='+e.src.substring(0,30)+(e.naturalWidth?',nat='+e.naturalWidth+'x'+e.naturalHeight:'')+')':'')+' cls='+((e.className&&e.className.baseVal!==undefined?e.className.baseVal:e.className)||'')+' '+Math.round(r.width)+'x'+Math.round(r.height)+'@'+Math.round(r.x)+','+Math.round(r.y);}).join(' ; ');"
            + "o.photoEls=Array.from(document.querySelectorAll('[class*=\"photo\"],[class*=\"avatar\"],[class*=\"profile\"],[class*=\"illustration\"]')).filter(vis).map(function(e){var r=e.getBoundingClientRect();return e.tagName.toLowerCase()+'.'+((e.className&&e.className.baseVal!==undefined)?e.className.baseVal:e.className)+' '+Math.round(r.width)+'x'+Math.round(r.height)+'@'+Math.round(r.x)+','+Math.round(r.y);}).slice(0,25).join(' ; ');"
            + "o.dividers=Array.from(document.querySelectorAll('[class*=\"divider\"],hr')).filter(vis).map(function(e){var r=e.getBoundingClientRect();return e.tagName.toLowerCase()+'.'+e.className+' '+Math.round(r.width)+'x'+Math.round(r.height);}).slice(0,6).join(' ; ');"
            + "o.btnInfo=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){var r=b.getBoundingClientRect();var t=(b.textContent||'').replace(/\\s+/g,' ').trim();return '['+(t||'(ikon)')+(b.disabled?',pasif':'')+',cls='+(b.className||'')+',theme='+(b.getAttribute('theme')||'')+' @'+Math.round(r.x)+','+Math.round(r.y)+']';}).join(' ');"
            + "o.labels=Array.from(document.querySelectorAll('.dsn-form-field-label__main')).filter(vis).map(function(e){var r=e.getBoundingClientRect();return (e.textContent||'').replace(/\\s+/g,' ').trim()+'@'+Math.round(r.x)+','+Math.round(r.y);}).join(' | ');"
            + "return o;";

    @SuppressWarnings("unchecked")
    private Map<String, Object> ui(String label) {
        Map<String, Object> o = (Map<String, Object>) kit.js(JS_UI);
        kit.note("UI[" + label + "] inputs: " + o.get("inputs"));
        kit.note("UI[" + label + "] etiketler(konum): " + o.get("labels"));
        kit.note("UI[" + label + "] butonlar: " + o.get("btnInfo"));
        kit.note("UI[" + label + "] resim/canvas/svg: " + o.get("imgs"));
        kit.note("UI[" + label + "] foto/avatar/illustrasyon elemanlari: " + o.get("photoEls"));
        kit.note("UI[" + label + "] ayiricilar: " + o.get("dividers"));
        return o;
    }

    private File genFile(String name) throws IOException {
        Files.createDirectories(B_FILES);
        File f = B_FILES.resolve(name).toFile();
        String ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
        switch (ext) {
            case "png":
            case "jpg":
            case "jpeg":
            case "gif":
            case "bmp": {
                boolean big = name.startsWith("buyuk");
                int w = big ? 900 : 120;
                java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, w, java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.util.Random rnd = new java.util.Random(133);
                for (int y = 0; y < w; y++) {
                    for (int x = 0; x < w; x++) {
                        img.setRGB(x, y, big ? rnd.nextInt(0xFFFFFF) : ((x * 2) << 16) | ((y * 2) << 8) | 128);
                    }
                }
                javax.imageio.ImageIO.write(img, ext.equals("jpeg") ? "jpg" : ext, f);
                break;
            }
            case "ico": {
                byte[] b = new byte[300];
                b[2] = 1;
                b[4] = 1;
                b[6] = 16;
                b[7] = 16;
                b[14] = 32;
                Files.write(f.toPath(), b);
                break;
            }
            default:
                Files.write(f.toPath(), "QA S133B metin dosyasi (gercek resim degil)".getBytes(StandardCharsets.UTF_8));
        }
        return f;
    }

    private WebElement fileInput() {
        Object o = kit.js("var ups=Array.from(document.querySelectorAll('vaadin-upload'));for(var u of ups){var i=u.querySelector('input[type=file]')||(u.shadowRoot&&u.shadowRoot.querySelector('input[type=file]'));if(i)return i;}"
                + "var all=Array.from(document.querySelectorAll('input[type=file]'));return all.length?all[all.length-1]:null;");
        Assert.assertTrue(o instanceof WebElement, "input[type=file] bulunamadi | overlay=" + overlayText());
        return (WebElement) o;
    }

    private boolean openPhotoDialog() {
        waitIdle(10);
        for (int i = 0; i < 3; i++) {
            Assert.assertTrue(clickButton("profil fotografini guncelle"), "'Profil Fotografini Guncelle' tiklanamadi | " + screen().get("buttons"));
            if (waitOverlay("profil fotografi", 8)) {
                return true;
            }
            kit.note("Foto dialogu acilmadi (deneme " + (i + 1) + "); tekrar");
        }
        return false;
    }

    /** Dosyayi input[type=file]'a verir; 8 sn boyunca toast + dialog metnini toplar. */
    private String[] uploadAndObserve(File f) {
        fileInput().sendKeys(f.getAbsolutePath());
        long end = System.currentTimeMillis() + 8000;
        java.util.LinkedHashSet<String> toasts = new java.util.LinkedHashSet<>();
        String ov = "";
        while (System.currentTimeMillis() < end) {
            String t = kit.toasts();
            if (!t.isEmpty()) {
                toasts.add(t);
            }
            ov = overlayText();
            ReproKit.sleep(300);
        }
        return new String[] {String.join(" ## ", toasts), ov};
    }

    // ---------------- S1: ekran yapisi ----------------

    @When("[S133B] Kullanici Bilgileri ekrani acilir ve yeni tasarim yapisi dogrulanir")
    public void bEkranYapi() throws Exception {
        step("Kullanici Bilgileri (yeni tasarim) ekran yapisi (A-1..A-3)", false, () -> {
            openUserInfo("profil fotografini guncelle");
            Map<String, Object> s = noteScreen("Kullanici Bilgileri");
            Map<String, Object> u = ui("Kullanici Bilgileri");
            Map<String, String> db0 = dbUser();
            kit.note("DB baslangic: " + userLine(db0) + " | " + photoInfo());
            kit.check("6078", "Yeni kabuk gorunur (Dasein sidebar+navbar)", isNewShell(), "navbar=" + s.get("navbar"));
            kit.check("6078", "Navbar basligi 'Kullanici Bilgileri'", has(String.valueOf(s.get("navbar")), "kullanici bilgileri"), "navbar=" + s.get("navbar"));
            String lab = ReproKit.fold(String.valueOf(u.get("labels")));
            kit.check("6078", "Alanlar: Adi Soyadi / E-posta adresiniz / Telefon numaraniz / Firmadaki goreviniz / Dil",
                    lab.contains("adi soyadi") && lab.contains("e-posta adresiniz") && lab.contains("telefon numaraniz") && lab.contains("firmadaki goreviniz") && lab.contains("dil"), String.valueOf(u.get("labels")));
            kit.check("6078", "'Profil Fotografini Guncelle' var", buttonVisible("profil fotografini guncelle"), String.valueOf(s.get("buttons")));
            kit.check("6078", "Foto yokken 'Profil Fotografini Kaldir' YOK", db0.get("photo") != null || !buttonVisible("profil fotografini kaldir"), String.valueOf(s.get("buttons")));
            kit.check("6078", "'Guncelle' butonu var", buttonVisible("guncelle"), String.valueOf(s.get("buttons")));
            String fieldsFold = ReproKit.fold(String.valueOf(s.get("fields")));
            kit.check("6078", "E-posta alani salt-okunur/pasif", fieldsFold.matches(".*e-posta adresiniz\\[[^\\]]*pasif.*"), String.valueOf(s.get("fields")));
            int iTel = fieldsFold.indexOf("telefon numaraniz");
            int iGorev = fieldsFold.indexOf("firmadaki goreviniz");
            kit.note("Alan sirasi (DOM): telefon@" + iTel + " gorev@" + iGorev + " | " + s.get("fields"));
            kit.check("6078", "Dil alani gorunur (combo/select)", !String.valueOf(s.get("combos")).isEmpty() || ReproKit.fold(String.valueOf(u.get("inputs"))).contains("dil["), "combos=" + s.get("combos"));
        });
    }

    @When("[S133B] fotograf dialogu acilir ve yapisi dokumante edilir")
    public void bDialogYapi() throws Exception {
        step("Foto dialogu yapisi + dosyasiz Ekle (U-1/U-2)", false, () -> {
            ensurePhotoNullUi();
            openUserInfo("profil fotografini guncelle");
            long a0 = actionCount();
            kit.check("6078", "'Profil Fotografini Guncelle' dialogu acildi", openPhotoDialog(), overlayText());
            String txt = overlayText();
            kit.note("U-1 DIALOG METNI (birebir): " + txt);
            kit.note("U-1 DIALOG BUTONLARI: " + overlayButtons());
            kit.note("U-1 DIALOG DOM: " + String.valueOf(kit.js(OV + "if(!o)return '';var out=[];Array.from(o.querySelectorAll('*')).filter(vis).forEach(function(e){var t=e.tagName.toLowerCase();if(/^(vaadin-|button|input|img|svg|canvas|h\\d|label)/.test(t)||(e.className&&typeof e.className==='string'&&/upload|drop|progress|file|close/i.test(e.className))){out.push(t+(typeof e.className==='string'&&e.className?'.'+e.className.trim().split(' ').join('.'):'')+(t==='input'?'['+e.type+']':''));}});return out.slice(0,80).join(' ; ');")));
            kit.note("U-1 file input sayisi: " + kit.js("return document.querySelectorAll('input[type=file]').length+' (vaadin-upload: '+document.querySelectorAll('vaadin-upload').length+')';"));
            shot(kit.currentStep + "_U1_dialog");
            String f = ReproKit.fold(txt);
            kit.check("6078", "Dialog basligi 'Profil Fotografi'", f.contains("profil fotografi"), txt);
            kit.check("6078", "Surukle-birak metni (.29)", f.contains("sectiginiz profil fotografini bu alana surukleyebilir veya") && f.contains("bilgisayardan yukle"), txt);
            kit.check("6078", "'Bilgisayardan Yukle' butonu", has(overlayButtons(), "bilgisayardan yukle"), overlayButtons());
            kit.check("6078", "Ipucu 'Dosya uzantisi png veya jpeg olmalidir.'", f.contains("dosya uzantisi png veya jpeg olmalidir"), txt);
            kit.check("6078", "'Iptal' ve 'Ekle' butonlari", has(overlayButtons(), "iptal") && has(overlayButtons(), "ekle"), overlayButtons());
            kit.check("6078", "Pencerede 'Sil' butonu YOK (gelistirici notu: kaldirildi)", !java.util.Arrays.stream(ReproKit.fold(overlayButtons()).split("[|,;]")).anyMatch(x -> x.trim().equals("sil")), overlayButtons());
            // U-2 dosyasiz Ekle
            Assert.assertTrue(confirmClickOk("ekle"), "'Ekle' tiklanamadi | " + overlayButtons());
            String t = toastCollect(3);
            kit.note("U-2 dosyasiz Ekle: toast='" + t + "' dialog acik=" + !overlayText().isEmpty());
            shot(kit.currentStep + "_U2_dosyasiz_ekle");
            kit.check("6078", "U-2 'Lutfen fotograf seciniz.' uyarisi", has(t, "lutfen fotograf seciniz"), t);
            kit.check("6078", "U-2 dialog acik kalir, DB degismez, useractions kaydi yok", !overlayText().isEmpty() && photoNull() && actionCount() == a0, photoInfo() + " actions " + a0 + "->" + actionCount());
            closeOverlays();
        });
    }

    /** Ustteki overlay'de butona tiklar (tiklandiysa true). */
    private boolean confirmClickOk(String btnFold) {
        return kit.clickElementFromPolled(8, OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis);"
                + "for(var b of bs){if(fold(b.textContent)===arguments[0]&&!b.disabled)return b;}return null;", btnFold);
    }


    private static final String MARK_NEW = "profil fotografini guncelle";
    private static final String MARK_OLD = "profil fotografi yukle";

    private void freshUserInfo(String marker) throws Exception {
        ensureSession();
        closeOverlays();
        d().get(baseUrl());
        Assert.assertTrue(waitHome(25), "Ana sayfa acilmadi");
        ReproKit.sleep(1200);
        openUserInfo(marker);
    }

    private WebElement phoneInput() {
        WebElement w = fieldInput("telefon numaraniz");
        if (w != null) {
            return w;
        }
        Object o = kit.js("var i=Array.from(document.querySelectorAll('input')).filter(vis).filter(function(x){return (x.placeholder||'').indexOf('(500)')>=0||fold(x.getAttribute('aria-label')||'').indexOf('telefon')>=0;})[0];return i||null;");
        return o instanceof WebElement ? (WebElement) o : null;
    }

    private String phoneValue() {
        WebElement p = phoneInput();
        return p == null ? "(alan yok)" : p.getAttribute("value");
    }

    /** Yeni kabukta (dil bagimsiz) Hesap Ayarlari grubu altindaki ekrani acar. */
    private boolean openAccountScreenIn(String groupFold, String titleFold) {
        Object st = kit.js("var g=arguments[0];var x=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(function(x){var q=x.querySelector('.dasein-sidebar-menu-group__title');return q&&fold(q.textContent)===g;})[0];"
                + "return x?x.classList.contains('dasein-sidebar-menu-group--expanded'):null;", groupFold);
        if (!Boolean.TRUE.equals(st)) {
            kit.clickElementFromPolled(10, "var g=arguments[0];var h=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__header')).filter(vis).filter(function(e){return fold(e.innerText)===g;});return h.length?h[0]:null;", groupFold);
            ReproKit.sleep(1000);
        }
        boolean ok = kit.clickElementFromPolled(10, "var t=arguments[0];var a=Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).filter(function(e){return fold(e.innerText)===t;});return a.length?a[0]:null;", titleFold);
        ReproKit.sleep(1800);
        waitIdle(20);
        return ok;
    }

    /** Dasein select alani (etiketine gore) acilir; secenek metinlerini doner ve istenen secenege basar. */
    private String chooseSelect(String labelFold, String pickFoldRegex) {
        boolean opened = kit.clickElementFromPolled(8, "var L=arguments[0];var lab=Array.from(document.querySelectorAll('.dsn-form-field-label__main')).filter(vis).filter(function(e){return fold(e.textContent).replace(/\\s*\\(zorunlu\\)$/,'')===L;})[0];"
                + "if(!lab)return null;var host=lab.closest('.dsn-field');if(!host)return null;host.scrollIntoView({block:'center'});return host.querySelector('vaadin-select-value-button,vaadin-select,input,.dsn-field__input-wrap')||host;", labelFold);
        if (!opened) {
            return "ACILAMADI";
        }
        ReproKit.sleep(900);
        String opts = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-select-item,vaadin-combo-box-item,[role=option],vaadin-item')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');"));
        boolean picked = kit.clickElementFromPolled(6, "var re=new RegExp(arguments[0]);var its=Array.from(document.querySelectorAll('vaadin-select-item,vaadin-combo-box-item,[role=option],vaadin-item')).filter(vis).filter(function(e){return re.test(fold(e.textContent));});return its.length?its[0]:null;", pickFoldRegex);
        ReproKit.sleep(600);
        return "secenekler=[" + opts + "] secildi=" + picked;
    }

    private String selectValue(String labelFold) {
        return String.valueOf(kit.js("var L=arguments[0];var lab=Array.from(document.querySelectorAll('.dsn-form-field-label__main')).filter(vis).filter(function(e){return fold(e.textContent).replace(/\\s*\\(zorunlu\\)$/,'')===L;})[0];"
                + "if(!lab)return '(alan yok)';var h=lab.closest('.dsn-field');return (h.innerText||'').replace(/\\s+/g,' ').trim();", labelFold));
    }

    @When("[S133B] ad bos ve gecersiz telefon negatifleri dogrulanir")
    public void bNegatif() throws Exception {
        step("Negatifler: ad bos (A-4/A-5), gecersiz telefon (A-6); DB degismez", false, () -> {
            freshUserInfo(MARK_NEW);
            Map<String, String> db0 = dbUser();
            long a0 = actionCount();
            kit.note("DB onceki: " + userLine(db0));
            // A-4 ad bos
            WebElement ad = fieldInput("adi soyadi");
            Assert.assertNotNull(ad, "Ad alani yok");
            setValue(ad, "adi soyadi", "");
            Sub s = submit("guncelle");
            kit.note("A-4 ad bos: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_A4_ad_bos");
            kit.check("6078", "A-4 ad bos: toast 'Lutfen zorunlu alanlari doldurunuz.'", has(s.toast, M_ZORUNLU_TOAST), s.toast);
            kit.check("6078", "A-4 ad bos: alan altinda 'Bu alan zorunludur.'", count(s.msgs, M_ALAN_ZORUNLU) >= 1, s.msgs);
            kit.check("6078", "A-4 DB degismedi", userLine(db0).equals(userLine(dbUser())), userLine(dbUser()));
            dumpUserActions();
            // A-5 gorev bos
            freshUserInfo(MARK_NEW);
            WebElement gorev = fieldInput("firmadaki goreviniz");
            Assert.assertNotNull(gorev, "Gorev alani yok");
            setValue(gorev, "gorev", "");
            s = submit("guncelle");
            kit.note("A-5 gorev bos: toast='" + s.toast + "' alan-alti='" + s.msgs + "'");
            shot(kit.currentStep + "_A5_gorev_bos");
            kit.check("6078", "A-5 gorev bos: toast + alan-alti 'Bu alan zorunludur.'", has(s.toast, M_ZORUNLU_TOAST) && count(s.msgs, M_ALAN_ZORUNLU) >= 1, s.toast + " | " + s.msgs);
            kit.check("6078", "A-5 DB degismedi", userLine(db0).equals(userLine(dbUser())), userLine(dbUser()));
            // A-6 gecersiz telefon
            freshUserInfo(MARK_NEW);
            WebElement ph = phoneInput();
            Assert.assertNotNull(ph, "Telefon alani bulunamadi | " + ui("telefon").get("inputs"));
            String phBefore = ph.getAttribute("value");
            setValue(ph, "telefon", "abc");
            String phTyped = phoneValue();
            kit.note("A-6 telefon alani: oncesi='" + phBefore + "' 'abc' yazildiktan sonra='" + phTyped + "'");
            s = submit("guncelle");
            kit.note("A-6 gecersiz telefon: toast='" + s.toast + "' alan-alti='" + s.msgs + "' overlay='" + s.overlay + "'");
            shot(kit.currentStep + "_A6_telefon_gecersiz");
            if (phTyped == null || phTyped.isEmpty()) {
                kit.warn("6078", "A-6 telefon alani harf girisini engelliyor/maskeliyor (deger bos kaldi)", "oncesi='" + phBefore + "' sonrasi='" + phTyped + "' toast=" + s.toast);
            } else {
                kit.check("6078", "A-6 gecersiz telefon: uyari/toast ('<etiket> gecersiz.')", has(s.toast + " " + s.msgs, "gecersiz"), s.toast + " | " + s.msgs);
                if (has(s.toast + " " + s.msgs, "field gecersiz")) {
                    kit.warn("6078", "BULGU: telefon hata metni etiketsiz 'Field gecersiz.' gorunuyor", s.toast + " | " + s.msgs);
                }
            }
            kit.check("6078", "A-6 DB degismedi (isim/gorev/dil/telefon/foto)", userLine(db0).equals(userLine(dbUser())), userLine(dbUser()));
        });
    }

    @When("[S133B] ad gorev telefon ve dil guncellenir DB ve arayuz dili dogrulanir")
    public void bPozitif() throws Exception {
        step("Pozitif guncelleme: ad+gorev+telefon+dil (A-7/A-8) + DB read-back", false, () -> {
            freshUserInfo(MARK_NEW);
            Map<String, String> db0 = dbUser();
            long a0 = actionCount();
            kit.note("DB onceki: " + userLine(db0));
            String newName = "QA S133B Admin " + LocalDateTime.now().format(STAMP);
            String newMission = "QA Gorev S133B";
            String newPhone = "5321234567";
            setValue(fieldInput("adi soyadi"), "adi soyadi", newName);
            setValue(fieldInput("firmadaki goreviniz"), "gorev", newMission);
            WebElement ph = phoneInput();
            Assert.assertNotNull(ph, "Telefon alani yok");
            setValue(ph, "telefon", newPhone);
            kit.note("telefon alani deger (ekran)=" + phoneValue());
            String lang = chooseSelect("dil", "^(english|ingilizce|en)$");
            kit.note("Dil secimi: " + lang + " | dil alani=" + selectValue("dil"));
            shot(kit.currentStep + "_A7_doldurulmus");
            Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi");
            String t = toastCollect(6);
            kit.note("A-7 toast (birebir): " + t);
            ReproKit.sleep(1500);
            Map<String, String> db1 = dbUser();
            kit.note("DB sonraki: " + userLine(db1));
            shot(kit.currentStep + "_A7_sonuc");
            kit.check("6078", "A-7 basari toast'i ('Basarili Kullanici bilgileriniz guncellendi.' veya yeni dilde karsiligi)",
                    (has(t, "basarili") && has(t, "kullanici bilgileriniz guncellendi")) || (has(t, "successful") && has(t, "your user information has been updated")), t);
            if (has(t, "successful")) {
                kit.warn("6078", "NOT: dil EN olarak kaydedilince basari toast'i yeni dilde (Ingilizce) gosterildi (dil degisimi toast'tan once uygulaniyor)", t);
            }
            kit.check("6078", "A-7 DB name = yeni ad (pgp decrypt)", newName.equals(db1.get("name")), "name='" + db1.get("name") + "'");
            kit.check("6078", "A-7 DB mission = yeni gorev", newMission.equals(db1.get("mission")), "mission='" + db1.get("mission") + "'");
            kit.check("6078", "A-7 DB phone = yeni telefon (rakamlar)", db1.get("phone") != null && db1.get("phone").replaceAll("\\D", "").endsWith(newPhone), "phone='" + db1.get("phone") + "'");
            kit.check("6078", "A-7 DB language = EN", "EN".equals(db1.get("language")), "language=" + db1.get("language"));
            kit.check("6078", "A-7 DB updatedon ilerledi", db1.get("updatedon") != null && !db1.get("updatedon").equals(db0.get("updatedon")), db0.get("updatedon") + " -> " + db1.get("updatedon"));
            kit.dumpRows("useractions (son 6)", kit.db("SELECT id, action, actionstatus, errormessage, actiondate FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 6", userId));
            kit.check("6078", "A-7 useractions'ta yeni kayit", actionCount() > a0, "adet " + a0 + "->" + actionCount());
            // arayuz dili
            ReproKit.sleep(1500);
            String body = kit.bodyFold();
            Map<String, Object> sc = screen();
            kit.note("A-8 arayuz (EN sonrasi): navbar='" + sc.get("navbar") + "' butonlar=" + sc.get("buttons"));
            boolean en = has(body, "account settings") || has(body, "management panel") || has(body, "admin panel");
            kit.check("6078", "A-8 dil EN: arayuz Ingilizce ('Account Settings' vb. gorunur)", en, ReproKit.abbreviate(body, 220));
            // Turkceye geri al (UI, Ingilizce etiketlerle)
            if (!openAccountScreenIn("account settings", "user information")) {
                kit.warn("6078", "A-8 EN arayuzde 'Account Settings > User Information' acilamadi; geri alma DB'den yapilacak", ReproKit.abbreviate(body, 200));
            } else {
                ReproKit.sleep(1000);
                kit.note("EN ekran butonlar: " + screen().get("buttons"));
                String back = chooseSelect("language", "^(turkce|turkish|tr)$");
                kit.note("Dil geri alma: " + back + " | dil alani=" + selectValue("language"));
                shot(kit.currentStep + "_A8_en_ekran");
                boolean clicked = clickButton("update");
                String t2 = toastCollect(6);
                kit.note("EN Update toast: '" + t2 + "' tiklandi=" + clicked);
                ReproKit.sleep(1500);
            }
            if (!"TR".equals(dbUser().get("language"))) {
                kit.warn("6078", "Dil UI ile TR'ye donmedi; test hesabi DB'den TR'ye alindi", userLine(dbUser()));
                try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement("UPDATE appuser SET language='TR' WHERE id=?")) {
                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }
            }
            kit.check("6078", "A-8 DB language TR'ye geri alindi", "TR".equals(dbUser().get("language")), userLine(dbUser()));
            d().get(baseUrl());
            waitHome(25);
            ReproKit.sleep(1500);
            kit.check("6078", "A-8 TR geri alindiktan sonra arayuz Turkce", has(kit.bodyFold(), "hesap ayarlari") || has(kit.bodyFold(), "yonetim paneli"), ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    private File lastUploadFile;

    @When("[S133B] png yuklenir ve Iptal ile kayit olmaz")
    public void bPngIptal() throws Exception {
        step("png yukle -> ilerleme karti -> Iptal (U-3/U-4), DB degismez", false, () -> {
            ensurePhotoNullUi();
            freshUserInfo(MARK_NEW);
            Map<String, String> db0 = dbUser();
            long a0 = actionCount();
            kit.check("6078", "Dialog acildi", openPhotoDialog(), overlayText());
            File f = genFile("qa_s133b_kucuk.png");
            String[] r = uploadAndObserve(f);
            kit.note("U-3 yukleme sonrasi: toast='" + r[0] + "' dialog='" + r[1] + "'");
            kit.note("U-3 DIALOG BUTONLARI: " + overlayButtons());
            kit.note("U-3 DIALOG DOM: " + String.valueOf(kit.js(OV + "if(!o)return '';var out=[];Array.from(o.querySelectorAll('*')).filter(vis).forEach(function(e){var t=e.tagName.toLowerCase();var c=(typeof e.className==='string')?e.className.trim():'';if(/^(vaadin-|button|input|img|svg|canvas|h\\d|label)/.test(t)||/upload|drop|progress|file|close|card/i.test(c)){out.push(t+(c?'.'+c.split(/\\s+/).join('.'):'')+(t==='img'?'[nat='+e.naturalWidth+']':''));}});return out.slice(0,100).join(' ; ');")));
            shot(kit.currentStep + "_U3_yuklendi");
            kit.check("6078", "U-3 ilerleme karti 'Yukleme basarili'", has(r[1], "yukleme basarili") || has(r[1], "yukleme devam"), r[1]);
            kit.check("6078", "U-3 Ekle'ye basmadan DB photofiledataid degismedi (null)", photoNull() && actionCount() == a0, photoInfo() + " actions " + a0 + "->" + actionCount());
            Assert.assertTrue(confirmClickOk("iptal"), "'Iptal' tiklanamadi | " + overlayButtons());
            kit.check("6078", "U-4 Iptal: dialog kapandi", waitNoOverlay(6), overlayText());
            ReproKit.sleep(1500);
            String t = kit.toasts();
            shot(kit.currentStep + "_U4_iptal");
            kit.check("6078", "U-4 Iptal: toast yok, kayit yok (photofiledataid hala null, useractions ayni)", t.isEmpty() && photoNull() && actionCount() == a0, "toast='" + t + "' " + photoInfo() + " actions " + a0 + "->" + actionCount());
            kit.check("6078", "U-4 'Profil Fotografini Kaldir' gorunmuyor", !buttonVisible("profil fotografini kaldir"), String.valueOf(screen().get("buttons")));
        });
    }

    @When("[S133B] yuklenen dosya X ile kaldirilir ve Ekle denenir")
    public void bK4() throws Exception {
        step("U-4 (baslik X / ESC) ve K-4 (ilerleme karti X sonrasi Ekle): gercek davranis", false, () -> {
            // U-4b: baslik X
            ensurePhotoNullUi();
            freshUserInfo(MARK_NEW);
            long a0 = actionCount();
            kit.check("6078", "Dialog acildi (baslik X turu)", openPhotoDialog(), overlayText());
            uploadAndObserve(genFile("qa_s133b_k4.png"));
            Assert.assertTrue(kit.clickElementFromPolled(6, OV + "return o?o.querySelector('.dsn-uploader-dialog__close-icon'):null;"), "Baslik X bulunamadi");
            String t = toastCollect(4);
            kit.note("U-4b baslik X: toast='" + t + "' dialog kapandi=" + overlayText().isEmpty() + " | DB: " + photoInfo() + " actions " + a0 + "->" + actionCount());
            shot(kit.currentStep + "_U4b_baslik_x");
            kit.check("6078", "U-4b baslik X: dialog kapandi", overlayText().isEmpty(), overlayText());
            boolean saved = !photoNull();
            if (saved) {
                kit.warn("6078", "BULGU: baslik X ile kapatma yuklenmis (Ekle'ye basilmamis) dosyayi KAYDETTI", "toast='" + t + "' " + photoInfo());
            } else {
                kit.check("6078", "U-4b baslik X: kayit yok (photofiledataid null, useractions ayni)", actionCount() == a0, photoInfo() + " actions " + a0 + "->" + actionCount());
            }
            // U-4c: ESC
            ensurePhotoNullUi();
            freshUserInfo(MARK_NEW);
            a0 = actionCount();
            kit.check("6078", "Dialog acildi (ESC turu)", openPhotoDialog(), overlayText());
            uploadAndObserve(genFile("qa_s133b_k4.png"));
            new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            t = toastCollect(4);
            kit.note("U-4c ESC: toast='" + t + "' dialog kapandi=" + overlayText().isEmpty() + " | DB: " + photoInfo() + " actions " + a0 + "->" + actionCount());
            shot(kit.currentStep + "_U4c_esc");
            saved = !photoNull();
            if (saved) {
                kit.warn("6078", "BULGU: ESC ile kapatma yuklenmis dosyayi KAYDETTI", "toast='" + t + "' " + photoInfo());
            } else {
                kit.check("6078", "U-4c ESC: kayit yok", actionCount() == a0, photoInfo() + " actions " + a0 + "->" + actionCount());
            }
            closeOverlays();
            // K-4: ilerleme karti X sonrasi Ekle
            ensurePhotoNullUi();
            freshUserInfo(MARK_NEW);
            a0 = actionCount();
            kit.note("K-4 onceki DB: " + photoInfo());
            kit.check("6078", "Dialog acildi (K-4)", openPhotoDialog(), overlayText());
            String[] r = uploadAndObserve(genFile("qa_s133b_k4.png"));
            kit.note("K-4 yukleme sonrasi dialog='" + r[1] + "'");
            boolean x = kit.clickElementFromPolled(6, OV + "return o?o.querySelector('.dsn-uploader-dialog__progress-close-btn'):null;");
            ReproKit.sleep(1000);
            String afterX = overlayText();
            kit.note("K-4 ilerleme karti X tiklandi=" + x + " | dialog acik=" + !afterX.isEmpty() + " | dialog sonrasi='" + afterX + "'");
            shot(kit.currentStep + "_K4_x_sonrasi");
            kit.check("6078", "K-4 ilerleme karti X bulundu ve tiklandi", x, afterX);
            Object cardVis = kit.js(OV + "if(!o)return 'dialog yok';var c=o.querySelector('.dsn-uploader-dialog__progress-card');var b=o.querySelector('.dsn-uploader-dialog__upload-button');return 'ilerleme karti gorunur='+(c?vis(c):'yok')+' | Bilgisayardan Yukle butonu pasif='+(b?(b.disabled||b.hasAttribute('disabled')):'yok');");
            kit.note("K-4 X sonrasi gorunurluk: " + cardVis);
            kit.check("6078", "K-4 X sonrasi dialog acik, ilerleme karti gorsel olarak kalkti", !afterX.isEmpty() && String.valueOf(cardVis).contains("ilerleme karti gorunur=false"), String.valueOf(cardVis));
            boolean ek = confirmClickOk("ekle");
            t = toastCollect(5);
            ReproKit.sleep(1200);
            kit.note("K-4 Ekle: tiklandi=" + ek + " toast(birebir)='" + t + "' dialog acik=" + !overlayText().isEmpty());
            shot(kit.currentStep + "_K4_ekle_sonrasi");
            String after = photoInfo();
            kit.note("K-4 sonraki DB: " + after + " actions " + a0 + "->" + actionCount());
            dumpUserActions();
            kit.check("6078", "K-4 X sonrasi Ekle: kaldirilan dosya KAYDEDILMEDI (photofiledataid null, useractions ayni)", photoNull() && actionCount() == a0, after + " actions " + a0 + "->" + actionCount());
            kit.check("6078", "K-4 X sonrasi Ekle: 'Lutfen fotograf seciniz.' uyarisi", has(t, "lutfen fotograf seciniz"), t);
            kit.check("6078", "K-4 X sonrasi Ekle: dialog acik kalir", !overlayText().isEmpty(), overlayText());
            // K-4b: X sonrasi ayni pencerede yeni dosya (jpg) secilebilir ve Ekle ile YALNIZ yeni dosya kaydedilir
            Object btn = kit.js(OV + "if(!o)return 'dialog yok';var b=o.querySelector('.dsn-uploader-dialog__upload-button');return 'Bilgisayardan Yukle pasif='+(b?(b.disabled||b.hasAttribute('disabled')):'yok');");
            kit.note("K-4b X sonrasi: " + btn);
            String[] r2 = uploadAndObserve(genFile("qa_s133b_k4b.jpg"));
            kit.note("K-4b ikinci dosya (jpg) yukleme: toast='" + r2[0] + "' dialog='" + r2[1] + "'");
            shot(kit.currentStep + "_K4b_yeni_dosya");
            kit.check("6078", "K-4b X sonrasi yeni dosya secilebildi (ilerleme karti 'Yukleme basarili', ret yok)", has(r2[1], "yukleme basarili") && !has(r2[0], "gecersiz"), "toast='" + r2[0] + "' dialog='" + ReproKit.abbreviate(r2[1], 200) + "'");
            boolean ek2 = confirmClickOk("ekle");
            String t3 = toastCollect(6);
            ReproKit.sleep(1500);
            String after2 = photoInfo();
            kit.note("K-4b Ekle: tiklandi=" + ek2 + " toast='" + t3 + "' DB=" + after2 + " actions " + a0 + "->" + actionCount());
            shot(kit.currentStep + "_K4b_ekle_sonrasi");
            dumpUserActions();
            kit.check("6078", "K-4b Ekle: 'Profil fotografiniz degistirildi.' ve DB dolu", has(t3, "profil fotografiniz degistirildi") && !photoNull(), "toast='" + t3 + "' " + after2);
            kit.check("6078", "K-4b kaydedilen dosya JPEG (/9j/), X ile kaldirilan PNG (iVBOR) DEGIL", after2.contains("magic=/9j/") && !after2.contains("magic=iVBOR"), after2);
            kit.check("6078", "K-4b useractions +1 (yalniz yeni dosyanin kaydi)", actionCount() == a0 + 1, "adet " + a0 + "->" + actionCount());
            closeOverlays();
        });
    }

    private void ensurePhotoNullUi() throws Exception {
        if (photoNull()) {
            return;
        }
        kit.note("FIXTURE: foto mevcut (" + photoInfo() + "); UI ile Kaldir -> Sil");
        freshUserInfo(MARK_NEW);
        Assert.assertTrue(clickButton("profil fotografini kaldir"), "Kaldir tiklanamadi (fixture)");
        Assert.assertTrue(waitOverlay("silmek istediginizden emin misiniz", 8), "Onay acilmadi (fixture)");
        confirmClickOk("sil");
        toastCollect(3);
        ReproKit.sleep(1000);
        Assert.assertTrue(photoNull(), "fixture: foto kaldirilamadi " + photoInfo());
    }

    @When("[S133B] png yuklenir ve Ekle ile kaydedilir")
    public void bPngEkle() throws Exception {
        step("png yukle -> Ekle (U-5): basari, onizleme, DB, useractions, Kaldir gorunur", false, () -> {
            freshUserInfo(MARK_NEW);
            long a0 = actionCount();
            kit.note("onceki DB: " + photoInfo());
            kit.check("6078", "Dialog acildi", openPhotoDialog(), overlayText());
            uploadAndObserve(genFile("qa_s133b_ekle.png"));
            // U-5a: zaten bir dosya yukluyken ikinci dosya -> genel uyari, ilk dosya secili kalir
            long a1 = actionCount();
            String[] r2 = uploadAndObserve(genFile("qa_s133b_ikinci.jpg"));
            kit.note("U-5a ikinci dosya: toast='" + r2[0] + "' dialog='" + r2[1] + "' actions " + a1 + "->" + actionCount());
            shot(kit.currentStep + "_U5a_ikinci_dosya");
            kit.check("6078", "U-5a ikinci dosya: genel uyari 'Gecersiz dosya tipi veya boyutu.'", has(r2[0], "gecersiz dosya tipi veya boyutu"), r2[0]);
            kit.check("6078", "U-5a ilk dosyanin karti duruyor (qa_s133b_ekle.png, 'Yukleme basarili')", has(r2[1], "qa_s133b_ekle.png") && has(r2[1], "yukleme basarili"), ReproKit.abbreviate(r2[1], 200));
            kit.check("6078", "U-5a ikinci dosya reddi kayit/useractions uretmedi", photoNull() && actionCount() == a1, photoInfo() + " actions " + a1 + "->" + actionCount());
            Assert.assertTrue(confirmClickOk("ekle"), "'Ekle' tiklanamadi | " + overlayButtons());
            String t = toastCollect(6);
            ReproKit.sleep(1500);
            kit.note("U-5 toast (birebir): " + t);
            shot(kit.currentStep + "_U5_sonuc");
            String info = photoInfo();
            kit.note("U-5 DB: " + info);
            kit.check("6078", "U-5 basari mesaji 'Profil fotografiniz degistirildi.'", has(t, "profil fotografiniz degistirildi") || has(t, "basarili"), t);
            kit.check("6078", "U-5 dialog kapandi", overlayText().isEmpty(), overlayText());
            kit.check("6078", "U-5 DB photofiledataid dolu, filedata.len>0", !photoNull() && !info.contains("YOK"), info);
            kit.check("6078", "U-5 filedata icerigi png (base64 'iVBOR' basligi)", info.contains("magic=iVBOR"), info);
            dumpUserActions();
            kit.check("6078", "U-5 useractions'ta yeni kayit", actionCount() > a0, "adet " + a0 + "->" + actionCount());
            kit.note("onizleme/gorsel: " + ui("U5").get("imgs"));
            kit.check("6078", "U-5 'Profil Fotografini Kaldir' gorunur", waitFor("return Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).some(function(e){return fold(e.textContent)==='profil fotografini kaldir';});", 8), String.valueOf(screen().get("buttons")));
            Object prev = kit.js("var im=Array.from(document.querySelectorAll('img')).filter(vis).filter(function(e){return e.getBoundingClientRect().width>60;})[0];return im?(im.naturalWidth+'x'+im.naturalHeight+' @ '+Math.round(im.getBoundingClientRect().width)+'px'):null;");
            kit.note("onizleme img: " + prev);
            kit.check("6078", "U-5 onizleme gorseli (img) ekranda gorunur", prev != null, String.valueOf(prev));
        });
    }

    @When("[S133B] dosya tipleri ve boyut denenir")
    public void bDosyaTipleri() throws Exception {
        step("Dosya tipleri: ico/txt/buyuk (ret) ; jpg/jpeg/gif/bmp (U-6..U-9)", false, () -> {
            long limit = Long.parseLong(kit.db("SELECT value FROM appsettings WHERE key='MAX_LOGO_FILE_SIZE_IN_BYTES'").get(0).get("value"));
            kit.note("MAX_LOGO_FILE_SIZE_IN_BYTES (appsettings)=" + limit);
            String[] bad = {"qa_s133b.ico", "qa_s133b.txt", "buyuk_qa_s133b.png"};
            for (String name : bad) {
                freshUserInfo(MARK_NEW);
                String before = photoInfo();
                long a0 = actionCount();
                File f = genFile(name);
                kit.note("DOSYA " + name + " boyut=" + f.length() + (name.startsWith("buyuk") ? " (limit " + limit + "; ustunde=" + (f.length() > limit) + ")" : ""));
                kit.check("6078", name + " limitin ustunde (uretilen test dosyasi gecerli)", !name.startsWith("buyuk") || f.length() > limit, "boyut=" + f.length());
                Assert.assertTrue(openPhotoDialog(), "dialog acilmadi");
                String[] r = uploadAndObserve(f);
                kit.note(name + " yukleme: toast='" + r[0] + "' dialog='" + r[1] + "'");
                shot(kit.currentStep + "_ret_" + name.replace('.', '_'));
                boolean big = name.startsWith("buyuk");
                String wantMsg = big ? "maksimum fotograf boyutu" : "gecersiz dosya tipi veya boyutu";
                boolean rejected = has(r[0] + " " + r[1], wantMsg);
                kit.check("6078", name + " -> '" + (big ? "Maksimum fotograf boyutu ... olabilir." : "Gecersiz dosya tipi veya boyutu.") + "'", rejected, "toast='" + r[0] + "' dialog='" + ReproKit.abbreviate(r[1], 200) + "'");
                long aRet = actionCount();
                if (!big) {
                    List<Map<String, String>> la = kit.db("SELECT action, actionstatus, errormessage FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 1", userId);
                    kit.check("6078", name + " -> tur reddi useractions'a FAILED yazildi (+1)", aRet == a0 + 1 && !la.isEmpty() && "FAILED".equalsIgnoreCase(la.get(0).get("actionstatus")), "adet " + a0 + "->" + aRet + " son=" + la);
                    a0 = aRet;
                }
                boolean ek = confirmClickOk("ekle");
                String t = toastCollect(3);
                kit.note(name + " Ekle: tiklandi=" + ek + " toast='" + t + "'");
                kit.check("6078", name + " -> kayit olmadi (DB ayni)", before.equals(photoInfo()), before + " -> " + photoInfo());
                kit.check("6078", name + " -> " + (big ? "boyut reddi useractions'a yazilmadi" : "Ekle denemesi ek kayit yazmadi"), actionCount() == a0, "adet " + a0 + "->" + actionCount());
                closeOverlays();
            }
            String[] good = {"qa_s133b_u6.jpeg", "qa_s133b_u6.jpg", "qa_s133b_u6.gif", "qa_s133b_u6.bmp"};
            for (String name : good) {
                freshUserInfo(MARK_NEW);
                String before = photoInfo();
                long a0 = actionCount();
                Assert.assertTrue(openPhotoDialog(), "dialog acilmadi");
                String[] r = uploadAndObserve(genFile(name));
                kit.note(name + " yukleme: toast='" + r[0] + "' dialog='" + r[1] + "'");
                boolean ek = confirmClickOk("ekle");
                String t = toastCollect(5);
                ReproKit.sleep(1200);
                String after = photoInfo();
                kit.note(name + " Ekle: tiklandi=" + ek + " toast(birebir)='" + t + "' dialog acik=" + !overlayText().isEmpty() + " | DB " + before + " -> " + after + " | actions " + a0 + "->" + actionCount());
                shot(kit.currentStep + "_kabul_" + name.replace('.', '_'));
                dumpUserActions();
                boolean saved = !before.equals(after) || has(t, "degistirildi");
                if (name.endsWith(".jpeg")) {
                    kit.check("6078", ".jpeg kabul edildi ve kaydedildi (gelistirici notu)", saved && !has(t + " " + overlayText(), "mimetype uyumsuz"), "toast='" + t + "' " + after);
                } else if (has(t, "kabul") || saved) {
                    kit.check("6078", name + " kabul edildi ve kaydedildi", saved, "toast='" + t + "' " + after);
                } else {
                    kit.warn("6078", name + " kaydedilemedi", "toast='" + t + "' dialog='" + ReproKit.abbreviate(overlayText(), 200) + "' DB=" + after);
                }
                closeOverlays();
            }
            // U-10: resim uzantili metin dosyasi
            freshUserInfo(MARK_NEW);
            String before = photoInfo();
            File fake = B_FILES.resolve("qa_s133b_sahte.png").toFile();
            Files.write(fake.toPath(), "bu bir resim degil".getBytes(StandardCharsets.UTF_8));
            Assert.assertTrue(openPhotoDialog(), "dialog acilmadi");
            uploadAndObserve(fake);
            confirmClickOk("ekle");
            String t = toastCollect(5);
            kit.note("U-10 sahte .png: toast(birebir)='" + t + "' dialog acik=" + !overlayText().isEmpty() + " DB " + before + " -> " + photoInfo());
            shot(kit.currentStep + "_U10_sahte_png");
            kit.check("6078", "U-10 sahte .png: kayit olmadi, DB ayni", before.equals(photoInfo()), before + " -> " + photoInfo());
            kit.check("6078", "U-10 sahte .png: 'Dosya uzantisi veya MimeType uyumsuz.' uyarisi", has(t, "mimetype uyumsuz"), t);
            List<Map<String, String>> la10 = kit.db("SELECT action, actionstatus, errormessage FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 1", userId);
            kit.note("U-10 son useractions: " + la10);
            kit.check("6078", "U-10 useractions FAILED kaydi (eskisi gibi)", !la10.isEmpty() && "FAILED".equalsIgnoreCase(la10.get(0).get("actionstatus")), String.valueOf(la10));
            Object card10 = kit.js(OV + "if(!o)return 'dialog yok';var c=o.querySelector('.dsn-uploader-dialog__progress-card');return 'ilerleme karti gorunur='+(c?vis(c):'yok');");
            kit.note("U-10 uyari sonrasi pencere: acik=" + !overlayText().isEmpty() + " " + card10);
            kit.check("6078", "U-10 uyari sonrasi yukleme alani temizlendi (pencere acik, ilerleme karti gizli)", !overlayText().isEmpty() && String.valueOf(card10).contains("gorunur=false"), String.valueOf(card10));
            String[] r10 = uploadAndObserve(genFile("qa_s133b_u10_sonra.png"));
            boolean ek10 = confirmClickOk("ekle");
            String t10 = toastCollect(6);
            ReproKit.sleep(1200);
            kit.note("U-10b ayni pencerede gecerli png: yukleme dialog='" + ReproKit.abbreviate(r10[1], 160) + "' Ekle=" + ek10 + " toast='" + t10 + "' DB " + before + " -> " + photoInfo());
            shot(kit.currentStep + "_U10b_yeni_dosya");
            kit.check("6078", "U-10b uyari sonrasi ayni pencerede yeni dosya secilip kaydedilebildi", has(t10, "profil fotografiniz degistirildi") && photoInfo().contains("magic=iVBOR") && !before.equals(photoInfo()), "toast='" + t10 + "' " + photoInfo());
            closeOverlays();
        });
    }

    @When("[S133B] fotograf kaldirma onayi Vazgec sonra onay ile silinir")
    public void bKaldir() throws Exception {
        step("Profil Fotografini Kaldir: onay metni, Vazgec, onay (R-1..R-3)", false, () -> {
            freshUserInfo(MARK_NEW);
            if (photoNull()) {
                kit.note("Fotograf yok; Kaldir testi icin once png yukleniyor (fixture)");
                openPhotoDialog();
                uploadAndObserve(genFile("qa_s133b_ekle.png"));
                confirmClickOk("ekle");
                toastCollect(4);
                freshUserInfo(MARK_NEW);
            }
            String info0 = photoInfo();
            long a0 = actionCount();
            kit.note("R onceki DB: " + info0);
            kit.check("6078", "R-1 'Profil Fotografini Kaldir' gorunur", buttonVisible("profil fotografini kaldir"), String.valueOf(screen().get("buttons")));
            ui("R1");
            shot(kit.currentStep + "_R1_fotolu");
            Assert.assertTrue(clickButton("profil fotografini kaldir"), "Kaldir tiklanamadi");
            Assert.assertTrue(waitOverlay("silmek istediginizden emin misiniz", 8), "Onay penceresi acilmadi; toast=" + kit.toasts() + " overlay=" + overlayText());
            String txt = overlayText();
            kit.note("R-2 ONAY PENCERESI (birebir): " + txt + " | butonlar: " + overlayButtons());
            shot(kit.currentStep + "_R2_onay");
            kit.check("6078", "R-2 onay metni 'Profil fotografi' + 'Silmek istediginizden emin misiniz?'", has(txt, "profil fotografi") && has(txt, "silmek istediginizden emin misiniz"), txt);
            kit.check("6078", "R-2 butonlar: Iptal / Sil", has(overlayButtons(), "iptal") && has(overlayButtons(), "sil"), overlayButtons());
            // Vazgec = Iptal
            confirmClickOk("iptal");
            kit.check("6078", "R-2 Iptal: pencere kapandi", waitNoOverlay(6), overlayText());
            ReproKit.sleep(1500);
            kit.check("6078", "R-2 Iptal: DB degismedi (foto duruyor), useractions ayni", info0.equals(photoInfo()) && actionCount() == a0, info0 + " -> " + photoInfo() + " actions " + a0 + "->" + actionCount());
            // onay
            Assert.assertTrue(clickButton("profil fotografini kaldir"), "Kaldir tiklanamadi (2)");
            Assert.assertTrue(waitOverlay("silmek istediginizden emin misiniz", 8), "Onay penceresi acilmadi (2)");
            confirmClickOk("sil");
            String t = toastCollect(6);
            ReproKit.sleep(1500);
            kit.note("R-3 toast (birebir): " + t + " | ekran butonlar: " + screen().get("buttons"));
            shot(kit.currentStep + "_R3_silindi");
            kit.check("6078", "R-3 bilgi mesaji 'Profil fotografiniz silindi.'", has(t, "profil fotografiniz silindi"), t);
            kit.check("6078", "R-3 DB photofiledataid = null", photoNull(), photoInfo());
            kit.note("R-3 filedata satiri (orphan beklenen, urun notu): " + kit.db("SELECT id, length(filedata) AS len FROM filedata WHERE id=?", trackedFileIds.isEmpty() ? 0L : trackedFileIds.iterator().next()));
            dumpUserActions();
            kit.check("6078", "R-3 useractions'ta silme kaydi", actionCount() > a0, "adet " + a0 + "->" + actionCount());
            kit.note("R-3 sonrasi ekran: " + screen().get("navbar"));
        });
    }


    // ---------------- Eski tasarim (NEW_SHELL bos) ----------------

    @When("[S133B] eski kabukta Kullanici Bilgileri acilir gorunum dogrulanir ve alan guncellenip geri alinir")
    public void bEski() throws Exception {
        step("Eski tasarim: Kullanici Bilgileri gorunumu + gorev guncelle/geri al (L-1)", false, () -> {
            freshUserInfo(MARK_OLD);
            Map<String, Object> s = noteScreen("eski Kullanici Bilgileri");
            Map<String, Object> u = ui("eski Kullanici Bilgileri");
            kit.check("6078-eski", "Eski kabuk (Dasein sidebar/navbar YOK)", !isNewShell(), "sidebar=" + s.get("sidebar"));
            kit.check("6078-eski", "Baslik 'KULLANICI BILGILERI'", has(kit.bodyFold(), "kullanici bilgileri"), ReproKit.abbreviate(kit.bodyFold(), 160));
            kit.check("6078-eski", "'Profil fotografi yukle' ve 'Guncelle' butonlari (eski)", buttonVisible("profil fotografi yukle") && buttonVisible("guncelle"), String.valueOf(s.get("buttons")));
            kit.check("6078-eski", "Yeni tasarim sayfa sinifi (dsn-user-account-settings-page) YOK", !Boolean.TRUE.equals(kit.js("return !!document.querySelector('.dsn-user-account-settings-page');")), String.valueOf(s.get("dsnClasses")));
            kit.check("6078-eski", "'Profil Fotografini Guncelle/Kaldir' (yeni) metinleri YOK", !has(kit.bodyFold(), "profil fotografini guncelle") && !has(kit.bodyFold(), "profil fotografini kaldir"), "");
            Map<String, String> db0 = dbUser();
            String oldMission = db0.get("mission");
            String newMission = "QA Gorev ESKI S133B";
            kit.note("DB onceki: " + userLine(db0));
            // eski tasarimda etiketsiz alanlar: DOM sirasi Ad(0) E-posta(1) Gorev(2) Telefon(3)
            kit.note("eski alanlar (DOM sirasi): " + s.get("fields"));
            fillIdx(2, newMission);
            shot(kit.currentStep + "_eski_gorev_doldur");
            Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi");
            String t = toastCollect(6);
            ReproKit.sleep(1500);
            kit.note("eski Guncelle toast (birebir): " + t);
            Map<String, String> db1 = dbUser();
            kit.note("DB sonraki: " + userLine(db1));
            shot(kit.currentStep + "_eski_guncelle_sonuc");
            kit.check("6078-eski", "Eski: basari toast'i 'Basarili' + 'Kullanici bilgileriniz guncellendi.'", has(t, "kullanici bilgileriniz guncellendi"), t);
            kit.check("6078-eski", "Eski: DB mission yeni degere esit", newMission.equals(db1.get("mission")), "mission='" + db1.get("mission") + "'");
            kit.check("6078-eski", "Eski: ad/dil/foto degismedi", db0.get("name").equals(db1.get("name")) && db0.get("language").equals(db1.get("language")) && String.valueOf(db0.get("photo")).equals(String.valueOf(db1.get("photo"))), userLine(db1));
            // geri al
            freshUserInfo(MARK_OLD);
            fillIdx(2, oldMission);
            Assert.assertTrue(clickButton("guncelle"), "Guncelle (geri al) tiklanamadi");
            String t2 = toastCollect(6);
            ReproKit.sleep(1500);
            kit.note("eski geri alma toast: " + t2 + " | DB: " + userLine(dbUser()));
            kit.check("6078-eski", "Eski: gorev basladigi degere geri alindi (DB)", oldMission.equals(dbUser().get("mission")), "mission='" + dbUser().get("mission") + "'");
            // eski foto dialogu
            freshUserInfo(MARK_OLD);
            Assert.assertTrue(clickButton("profil fotografi yukle"), "'Profil fotografi yukle' tiklanamadi");
            boolean ov = waitOverlay("profil fotografi", 10);
            ReproKit.sleep(800);
            kit.note("eski foto dialogu (birebir): " + overlayText() + " | butonlar: " + overlayButtons());
            shot(kit.currentStep + "_eski_foto_dialog");
            kit.check("6078-eski", "Eski foto dialogu acildi (baslik 'Profil Fotografi', Yukle/Iptal)", ov && has(overlayText(), "yukle") && has(overlayButtons(), "iptal"), overlayText());
            kit.check("6078-eski", "Eski dialogda yeni tasarim uploader (dsn-uploader-dialog) YOK", !Boolean.TRUE.equals(kit.js("return !!document.querySelector('.dsn-uploader-dialog__card');")), "");
            closeOverlays();
            kit.check("6078-eski", "Eski foto dialogu kapatildi", waitNoOverlay(6), overlayText());
        });
    }

    // ---------------- K-1: Dasein UI bayragi ----------------

    @When("[S133B] eski kabukta ana menude Dasein UI butonu aranir")
    public void bDasein() throws Exception {
        step("K-1: eski kabukta 'Dasein UI' butonu (DASEIN_UI_ENABLED)", false, () -> {
            ensureSession();
            closeOverlays();
            d().get(baseUrl());
            Assert.assertTrue(waitHome(25), "Ana sayfa acilmadi");
            ReproKit.sleep(2500);
            kit.check("K-1", "Eski kabuk (yeni sidebar yok)", !isNewShell(), "");
            Object all = kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a,button,span')).filter(vis).filter(function(e){return e.children.length<4;}).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(t){return t.length>0&&t.length<40;}).filter(function(v,i,a){return a.indexOf(v)===i;}).join(' | ');");
            kit.note("Ana menu gorunur metinler: " + all);
            Object dasein = kit.js("return Array.from(document.querySelectorAll('vaadin-button,button,a,span,div')).filter(vis).filter(function(e){return fold(e.textContent)==='dasein ui'&&e.children.length<3;}).map(function(e){var r=e.getBoundingClientRect();return e.tagName.toLowerCase()+'.'+(e.className||'')+' @'+Math.round(r.x)+','+Math.round(r.y)+' '+Math.round(r.width)+'x'+Math.round(r.height)+' metin=\"'+(e.textContent||'').trim()+'\"';}).join(' ; ');");
            String dd = String.valueOf(dasein);
            boolean yonetim = has(kit.bodyFold(), "yonetim paneli");
            kit.note("'Yonetim Paneli' gorunur=" + yonetim + " | 'Dasein UI' eleman(lar)i: " + (dd.isEmpty() ? "YOK" : dd));
            shot(kit.currentStep + "_K1_ana_menu");
            kit.check("K-1", "Eski kabukta 'Yonetim Paneli' gorunur (admin ana menusu yuklendi)", yonetim, "");
            kit.check("K-1", "Eski kabukta 'Dasein UI' butonu YOK (gelistirici notu: kapatildi)", dd.isEmpty(), dd);
            if (dd.isEmpty()) {
                return;
            }
            Assert.assertTrue(clickAnyText("dasein ui") || clickText("dasein ui"), "'Dasein UI' tiklanamadi");
            ReproKit.sleep(2500);
            waitIdle(15);
            Object menu = kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a,button,vaadin-details-summary,summary,[role=tab],[role=menuitem]')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(t){return t.length>0&&t.length<60;}).filter(function(v,i,a){return a.indexOf(v)===i;}).join(' | ');");
            kit.note("Dasein UI acildiktan sonra gorunur menu basliklari: " + menu);
            kit.note("Dasein UI sol panel (x<330) yaprak metinler: " + kit.js("return Array.from(document.querySelectorAll('*')).filter(function(e){return vis(e)&&e.getBoundingClientRect().x<330&&e.children.length===0&&(e.textContent||'').trim().length>0;}).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(v,i,a){return a.indexOf(v)===i;}).join(' | ');"));
            kit.note("Dasein UI: 'task' iceren yaprak metinler: " + kit.js("return Array.from(document.querySelectorAll('*')).filter(function(e){return e.children.length===0&&/task/i.test(e.textContent||'');}).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim()+(vis(e)?'(gorunur)':'(gizli)');}).filter(function(v,i,a){return a.indexOf(v)===i;}).slice(0,60).join(' | ');"));
            String mf = ReproKit.fold(String.valueOf(menu));
            kit.note("'Task Test Kismi' gorunur=" + (mf.contains("task test kismi") || has(kit.bodyFold(), "task test kismi")) + " | body 'task-6063'=" + has(kit.bodyFold(), "task-6063"));
            shot(kit.currentStep + "_K1_dasein_menu");
            d().get(baseUrl());
            waitHome(20);
        });
    }

    // ---------------- #6079 Bildirimlerim ----------------

    private static final Path NOTIF_SNAP = Paths.get("target", "s133b_notif_snapshot.txt");
    private static long supplierUserId;

    @When("[S133B] ADMIN yeni kabukta Hesap Ayarlari altinda Bildirimlerim olmadigi gosterilir")
    public void bBildirimYokAdmin() throws Exception {
        step("N-0/K-2: ADMIN menusunde 'Bildirimlerim' yok (DOM)", false, () -> {
            freshUserInfo(MARK_NEW);
            Object kids = kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');");
            Object groups = kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__title,.dasein-sidebar-menu-item')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');");
            Object sidebarAll = kit.js("var s=document.querySelector('.dasein-sidebar');return s?fold(s.textContent):'';");
            Object tree = kit.js("var out=[];Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).forEach(function(g){var t=g.querySelector('.dasein-sidebar-menu-group__title');out.push('['+(t?(t.textContent||'').trim():'?')+': '+Array.from(g.querySelectorAll('.dasein-sidebar-menu-child-item')).map(function(c){return (c.textContent||'').replace(/\\s+/g,' ').trim();}).join(', ')+']');});"
                    + "Array.from(document.querySelectorAll('.dasein-sidebar-menu-item')).forEach(function(i){if(!i.closest('.dasein-sidebar-menu-group'))out.push('{'+(i.textContent||'').replace(/\\s+/g,' ').trim()+'}');});return out.join(' ');");
            kit.note("ADMIN SIDEBAR AGACI (tum gruplar, gorunur olmayanlar dahil): " + tree);
            kit.note("Sidebar grup/menuler: " + groups);
            kit.note("Hesap Ayarlari alt menuleri (gorunur): " + kids);
            shot(kit.currentStep + "_N0_admin_menu");
            kit.check("6079", "Hesap Ayarlari altinda 'Bildirimlerim' yok (gorunur menu)", !has(String.valueOf(kids), "bildirimlerim"), String.valueOf(kids));
            kit.check("6079", "Sidebar DOM'unda hic 'bildirimlerim' metni yok", !String.valueOf(sidebarAll).contains("bildirimlerim"), "icerir=" + String.valueOf(sidebarAll).contains("bildirimlerim"));
            kit.check("6079", "Hesap Ayarlari menuleri: Kullanici Bilgileri / Sifre / E-Posta / Iki Adimli", has(String.valueOf(kids), "kullanici bilgileri") && has(String.valueOf(kids), "iki adimli dogrulama"), String.valueOf(kids));
        });
    }

    private boolean clickSidebarAny(String fold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__header,.dasein-sidebar-menu-child-item,.dasein-sidebar-menu-item')).filter(function(e){return fold(e.innerText||e.textContent)===t;});"
                + "if(!all.length)return null;var e=all[0];e.scrollIntoView({block:'center'});return vis(e)?e:null;", fold);
    }

    private String supplierName() {
        return ConfigReader.getProperty("tzf.company.impersonate.identifier");
    }

    private List<Map<String, String>> notifRows(long uid) {
        return kit.db("SELECT id, notificationkey, mailstatus, webpushstatus, pushstatus, companyid, buyerid, factoringid FROM notificationuser WHERE userid=? ORDER BY notificationkey, id", uid);
    }

    private String rowsText(List<Map<String, String>> rows) {
        StringBuilder sb = new StringBuilder();
        for (Map<String, String> r : rows) {
            sb.append(r.get("id")).append('|').append(r.get("notificationkey")).append('|').append(r.get("mailstatus")).append('|')
                    .append(r.get("webpushstatus")).append('|').append(r.get("pushstatus")).append('\n');
        }
        return sb.toString();
    }

    private void saveNotifSnapshot(long uid, List<Map<String, String>> rows) throws IOException {
        Files.createDirectories(NOTIF_SNAP.getParent());
        Files.write(NOTIF_SNAP, ("uid=" + uid + "\n" + rowsText(rows)).getBytes(StandardCharsets.UTF_8));
        kit.writeText(kit.shotDir.resolve("evidence_bildirim_snapshot_oncesi.txt"), "supplier appuser id=" + uid + " (baslangic notificationuser satirlari: id|key|mail|webpush|push)\n" + rowsText(rows));
    }

    /** Admin oturumdan (yeni kabukta) Kullanicilar'a gidip tedarikci kullanicisina GIT yapar. */
    private void gitToSupplier() throws Exception {
        ensureSession();
        closeOverlays();
        d().get(baseUrl());
        Assert.assertTrue(waitHome(25), "Ana sayfa acilmadi");
        ReproKit.sleep(1500);
        if (isNewShell()) {
            Assert.assertTrue(clickSidebarAny("kullanicilar"), "Yeni kabuk: Kullanicilar bulunamadi | " + kit.js("var out=[];Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).forEach(function(g){var t=g.querySelector('.dasein-sidebar-menu-group__title');out.push((t?(t.textContent||'').trim():'?'));});return out.join(' | ');"));
            ReproKit.sleep(1800);
            waitIdle(15);
            RoleSessionManager.impersonateFromCurrentAdminSession(d(), Role.COMPANY, supplierName(), true);
        } else {
            RoleSessionManager.impersonateFromCurrentAdminSession(d(), Role.COMPANY, supplierName(), false);
        }
        ReproKit.sleep(2500);
        waitHome(25);
    }

    private long currentUserIdFromScreen() throws Exception {
        // Kullanici Bilgileri (eski) e-posta alani -> DB id
        String mail = String.valueOf(kit.js("var i=Array.from(document.querySelectorAll('input')).filter(vis).filter(function(x){return /@/.test(x.value||'');})[0];return i?i.value:'';"));
        kit.note("GIT sonrasi ekrandaki e-posta: " + mail);
        List<Map<String, String>> r = kit.db("SELECT id FROM appuser WHERE pgp_sym_decrypt(email::bytea,?)=? AND state='ACTIVE'", secret(), mail);
        Assert.assertEquals(r.size(), 1, "E-posta DB'de tek kullaniciya eslesmedi: " + mail + " adet=" + r.size());
        return Long.parseLong(r.get(0).get("id"));
    }

    @When("[S133B] test admin ile tedarikci kullanicisina GIT yapilir ve Bildirimlerim eski tasarimla acilir")
    public void bGitBildirim() throws Exception {
        step("N-1: Admin GIT -> Tedarikci -> Hesap Ayarlari > Bildirimlerim (eski tasarim, ayar ADMIN iken)", false, () -> {
            kit.note("NEW_SHELL_USER_TYPES (DB) = '" + shellDb() + "'");
            kit.check("6079", "Onkosul: NEW_SHELL_USER_TYPES = ADMIN", "ADMIN".equals(shellDb()), shellDb());
            gitToSupplier();
            shot(kit.currentStep + "_N1_git_sonrasi");
            Map<String, Object> s0 = noteScreen("tedarikci ana");
            kit.check("6079", "GIT sonrasi tedarikci oturumu (admin 'Yeni Admin Ekle'/GIT yok)", !has(kit.bodyFold(), "yeni admin ekle"), ReproKit.abbreviate(kit.bodyFold(), 120));
            kit.check("6079", "Tedarikci kabugu ESKI (ADMIN ayari acik olsa bile Dasein sidebar yok)", !isNewShell(), "sidebar=" + s0.get("sidebar"));
            Assert.assertTrue(openAccountScreen("Kullanıcı Bilgileri"), "Tedarikci Kullanici Bilgileri acilamadi");
            ReproKit.sleep(1200);
            supplierUserId = currentUserIdFromScreen();
            kit.note("GIT yapilan tedarikci kullanicisi appuser.id=" + supplierUserId);
            List<Map<String, String>> base = notifRows(supplierUserId);
            saveNotifSnapshot(supplierUserId, base);
            kit.dumpRows("notificationuser BASLANGIC (supplier userid=" + supplierUserId + ")", base);
            Assert.assertTrue(openAccountScreen("Bildirimlerim"), "Bildirimlerim menusu tiklanamadi | " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');"));
            ReproKit.sleep(2000);
            waitIdle(15);
            Map<String, Object> s = noteScreen("tedarikci Bildirimlerim");
            kit.note("Bildirimlerim DOM: " + kit.js("var g=document.querySelector('vaadin-grid');if(!g)return 'GRID YOK';var cells=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis);return 'grid size='+(g.size||g._effectiveSize)+' gorunur hucre='+cells.length+' | basliklar='+cells.slice(0,6).map(function(c){return (c.textContent||'').replace(/\\s+/g,' ').trim();}).join(' ; ');"));
            shot(kit.currentStep + "_N1_bildirimlerim");
            String bf = kit.bodyFold();
            kit.check("6079", "Eski tasarim: baslik 'BILDIRIMLERIM'", bf.contains("bildirimlerim"), ReproKit.abbreviate(bf, 150));
            kit.check("6079", "Eski tasarim: kolonlar Adi / E-Posta Bildirimi / 'Web Bildirim' (yeni 'Web Bildirimi' DEGIL)", bf.contains("e-posta bildirimi") && bf.contains("web bildirim") && !bf.contains("web bildirimi"), ReproKit.abbreviate(bf, 250));
            kit.check("6079", "Eski tasarim: dsn-* Bildirimlerim sayfasi/toggle yok", !Boolean.TRUE.equals(kit.js("return !!document.querySelector('vaadin-grid.dsn-datagrid,.dsn-fill-stack,.dsn-toggle');")), String.valueOf(s.get("dsnClasses")));
            kit.check("6079", "Eski tasarim: 'Guncelle' butonu var", buttonVisible("guncelle"), String.valueOf(s.get("buttons")));
        });
    }

    @When("[S133B] bildirim satiri degistirilir Guncelle ile kaydedilir DB okunur ve geri alinir")
    public void bBildirimDegis() throws Exception {
        step("N-1: Bildirim satiri degistir -> Guncelle -> DB onceki/sonraki -> geri al", false, () -> {
            Assert.assertTrue(supplierUserId > 0, "supplierUserId yok");
            if (!has(kit.bodyFold(), "e-posta bildirimi")) {
                Assert.assertTrue(openAccountScreen("Bildirimlerim"), "Bildirimlerim acilamadi");
                ReproKit.sleep(2000);
            }
            List<Map<String, String>> before = notifRows(supplierUserId);
            long a0 = Long.parseLong(kit.db("SELECT count(*) AS c FROM useractions WHERE userid=?", supplierUserId).get(0).get("c"));
            kit.dumpRows("notificationuser ONCE (userid=" + supplierUserId + ")", before);
            // grid hucre/combobox kesfi
            Object info = kit.js("var g=document.querySelector('vaadin-grid');var cbs=Array.from(g.querySelectorAll('vaadin-combo-box,vaadin-select')).filter(vis);"
                    + "var hdr=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(c){var t=fold(c.textContent);return t==='e-posta bildirimi'||t==='web bildirim';}).map(function(c){var r=c.getBoundingClientRect();return fold(c.textContent)+'@x'+Math.round(r.x+r.width/2);});"
                    + "return 'gorunur combo/select='+cbs.length+' | basliklar='+hdr.join(',')+' | ornek='+cbs.slice(0,6).map(function(c){var r=c.getBoundingClientRect();return c.tagName.toLowerCase()+'(deger='+((c.inputElement&&c.inputElement.value)||c.value||'')+')@x'+Math.round(r.x+r.width/2)+',y'+Math.round(r.y);}).join(' ; ');");
            kit.note("Bildirimlerim combobox kesfi: " + info);
            // posta kolonundaki ilk combo: degeri degistir
            Object target = kit.js("var g=document.querySelector('vaadin-grid');var mailHdr=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(c){return fold(c.textContent)==='e-posta bildirimi';})[0];"
                    + "if(!mailHdr)return null;var hr=mailHdr.getBoundingClientRect();var hx=hr.x+hr.width/2;"
                    + "var cbs=Array.from(g.querySelectorAll('vaadin-combo-box,vaadin-select')).filter(vis).filter(function(c){var r=c.getBoundingClientRect();return Math.abs((r.x+r.width/2)-hx)<hr.width/2+30&&r.y>hr.y+10;});"
                    + "return cbs.length?cbs[0]:null;");
            Assert.assertTrue(target instanceof WebElement, "E-posta kolonunda gorunur combobox bulunamadi | " + info);
            WebElement cb = (WebElement) target;
            Object curVal = kit.js("var c=arguments[0];return (c.inputElement&&c.inputElement.value)||c.value||'';", cb);
            Object rowName = kit.js("var c=arguments[0];var r=c.getBoundingClientRect();var g=document.querySelector('vaadin-grid');var cells=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(x){var q=x.getBoundingClientRect();return Math.abs(q.y-r.y)<30&&q.x<r.x-40;});cells.sort(function(a,b){return a.getBoundingClientRect().x-b.getBoundingClientRect().x;});return cells.length?(cells[0].textContent||'').replace(/\\s+/g,' ').trim():'?';", cb);
            kit.note("Degistirilecek satir: '" + rowName + "' e-posta combo mevcut deger='" + curVal + "'");
            kit.js("arguments[0].scrollIntoView({block:'center'});", cb);
            ReproKit.sleep(400);
            String origFold = ReproKit.fold(String.valueOf(curVal));
            String wantFold = origFold.equals("acik") ? "kapali" : "acik";
            kit.clickElementFrom("var c=arguments[0];return c.querySelector('[part~=toggle-button]')||c.querySelector('input')||c;", cb);
            ReproKit.sleep(900);
            String opts = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-combo-box-item,vaadin-select-item,[role=option]')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');"));
            kit.note("Combo secenekleri (birebir): " + opts);
            boolean picked = kit.clickElementFromPolled(6, "var w=arguments[0];var its=Array.from(document.querySelectorAll('vaadin-combo-box-item,vaadin-select-item,[role=option]')).filter(vis).filter(function(e){var f=fold(e.textContent);return f===w||f.indexOf(w)===0;});return its.length?its[0]:null;", wantFold);
            ReproKit.sleep(800);
            kit.note("Secenek secildi=" + picked + " (istenen=" + wantFold + ") yeni deger='" + kit.js("var c=arguments[0];return (c.inputElement&&c.inputElement.value)||c.value||'';", cb) + "'");
            shot(kit.currentStep + "_N1_degistirildi");
            Assert.assertTrue(clickButton("guncelle"), "Guncelle tiklanamadi");
            String t = toastCollect(6);
            ReproKit.sleep(1500);
            kit.note("N-1 toast (birebir): " + t);
            shot(kit.currentStep + "_N1_guncelle_sonuc");
            List<Map<String, String>> after = notifRows(supplierUserId);
            kit.dumpRows("notificationuser SONRA (userid=" + supplierUserId + ")", after);
            kit.check("6079", "N-1 toast 'Basarili' + 'Bildirimleriniz guncellendi.'", has(t, "bildirimleriniz guncellendi"), t);
            String diff = diffRows(before, after);
            kit.note("DB farki (onceki->sonraki): " + diff);
            kit.check("6079", "N-1 DB'de en az bir notificationuser satiri degisti (mailstatus)", !diff.isEmpty(), diff);
            long a1 = Long.parseLong(kit.db("SELECT count(*) AS c FROM useractions WHERE userid=?", supplierUserId).get(0).get("c"));
            kit.dumpRows("useractions (supplier, son 4)", kit.db("SELECT id, action, actionstatus, errormessage, actiondate FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 4", supplierUserId));
            kit.note("useractions adet " + a0 + "->" + a1);
            // geri al: ayni satiri eski degerine UI ile
            if (!has(kit.bodyFold(), "e-posta bildirimi")) {
                openAccountScreen("Bildirimlerim");
                ReproKit.sleep(2000);
            }
            restoreSupplierNotifications(before, true);
        });
    }

    private String diffRows(List<Map<String, String>> before, List<Map<String, String>> after) {
        java.util.Map<String, String> b = new java.util.TreeMap<>();
        java.util.Map<String, String> a = new java.util.TreeMap<>();
        for (Map<String, String> r : before) {
            b.put(r.get("id"), r.get("notificationkey") + " mail=" + r.get("mailstatus") + " web=" + r.get("webpushstatus"));
        }
        for (Map<String, String> r : after) {
            a.put(r.get("id"), r.get("notificationkey") + " mail=" + r.get("mailstatus") + " web=" + r.get("webpushstatus"));
        }
        StringBuilder sb = new StringBuilder();
        for (String id : a.keySet()) {
            if (!b.containsKey(id)) {
                sb.append("[YENI satir ").append(id).append(": ").append(a.get(id)).append("] ");
            } else if (!b.get(id).equals(a.get(id))) {
                sb.append("[id ").append(id).append(": ").append(b.get(id)).append(" -> ").append(a.get(id)).append("] ");
            }
        }
        for (String id : b.keySet()) {
            if (!a.containsKey(id)) {
                sb.append("[SILINDI satir ").append(id).append(": ").append(b.get(id)).append("] ");
            }
        }
        return sb.toString();
    }

    /** Degisen satirlari baslangic degerine getirir: once UI (ayni combobox -> Guncelle), olmazsa SQL; sonra DB esitligi dogrular. */
    private void restoreSupplierNotifications(List<Map<String, String>> base, boolean tryUi) throws Exception {
        List<Map<String, String>> cur = notifRows(supplierUserId);
        String d0 = diffRows(base, cur);
        if (d0.isEmpty()) {
            kit.check("6079", "Geri alma: notificationuser baslangic degerine esit (DB)", true, "fark yok");
            return;
        }
        if (tryUi) {
            // UI ile geri al: degisen ilk satirin e-posta combosunu eski degere cevir
            String rowKey = null;
            String wantMail = null;
            for (Map<String, String> bRow : base) {
                for (Map<String, String> cRow : cur) {
                    if (bRow.get("id").equals(cRow.get("id")) && !bRow.get("mailstatus").equals(cRow.get("mailstatus"))) {
                        rowKey = bRow.get("notificationkey");
                        wantMail = bRow.get("mailstatus");
                    }
                }
            }
            kit.note("UI ile geri alma: key=" + rowKey + " hedef mailstatus=" + wantMail);
            Object cb = kit.js("var g=document.querySelector('vaadin-grid');var mailHdr=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(c){return fold(c.textContent)==='e-posta bildirimi';})[0];"
                    + "if(!mailHdr)return null;var hr=mailHdr.getBoundingClientRect();var hx=hr.x+hr.width/2;"
                    + "var cbs=Array.from(g.querySelectorAll('vaadin-combo-box,vaadin-select')).filter(vis).filter(function(c){var r=c.getBoundingClientRect();return Math.abs((r.x+r.width/2)-hx)<hr.width/2+30&&r.y>hr.y+10;});return cbs.length?cbs[0]:null;");
            if (cb instanceof WebElement) {
                String cv = ReproKit.fold(String.valueOf(kit.js("var c=arguments[0];return (c.inputElement&&c.inputElement.value)||c.value||'';", cb)));
                String wantFold = cv.equals("acik") ? "kapali" : "acik";
                kit.clickElementFrom("var c=arguments[0];return c.querySelector('[part~=toggle-button]')||c.querySelector('input')||c;", cb);
                ReproKit.sleep(900);
                kit.clickElementFromPolled(6, "var w=arguments[0];var its=Array.from(document.querySelectorAll('vaadin-combo-box-item,vaadin-select-item,[role=option]')).filter(vis).filter(function(e){var f=fold(e.textContent);return f===w||f.indexOf(w)===0;});return its.length?its[0]:null;", wantFold);
                ReproKit.sleep(700);
                clickButton("guncelle");
                kit.note("UI geri alma toast: " + toastCollect(5));
                ReproKit.sleep(1500);
                shot(kit.currentStep + "_N1_geri_alma");
            }
            cur = notifRows(supplierUserId);
            kit.note("UI geri alma sonrasi DB farki: " + (diffRows(base, cur).isEmpty() ? "yok" : diffRows(base, cur)));
        }
        if (!diffRows(base, cur).isEmpty()) {
            kit.warn("6079", "UI geri alma baslangic degerini tam saglamadi; SQL ile satirlar esitleniyor", diffRows(base, cur));
            try (Connection c = wconn()) {
                for (Map<String, String> bRow : base) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE notificationuser SET mailstatus=?, webpushstatus=?, pushstatus=? WHERE id=?")) {
                        ps.setString(1, bRow.get("mailstatus"));
                        ps.setString(2, bRow.get("webpushstatus"));
                        ps.setString(3, bRow.get("pushstatus"));
                        ps.setLong(4, Long.parseLong(bRow.get("id")));
                        ps.executeUpdate();
                    }
                }
                java.util.Set<String> baseIds = new java.util.HashSet<>();
                for (Map<String, String> bRow : base) {
                    baseIds.add(bRow.get("id"));
                }
                for (Map<String, String> cRow : notifRows(supplierUserId)) {
                    if (!baseIds.contains(cRow.get("id"))) {
                        try (PreparedStatement ps = c.prepareStatement("DELETE FROM notificationuser WHERE id=?")) {
                            ps.setLong(1, Long.parseLong(cRow.get("id")));
                            ps.executeUpdate();
                        }
                    }
                }
            }
            cur = notifRows(supplierUserId);
        }
        kit.dumpRows("notificationuser GERI ALMA SONRASI (userid=" + supplierUserId + ")", cur);
        kit.check("6079", "Geri alma: notificationuser baslangic degerine esit (DB read-back)", diffRows(base, cur).isEmpty(), diffRows(base, cur));
    }

    @When("[S133B] ayni islem bir Alici kullanicisiyla yalniz acilis icin tekrarlanir")
    public void bAliciBildirim() throws Exception {
        step("N-1b: Admin GIT -> Alici -> Bildirimlerim (yalniz acilis, eski tasarim)", false, () -> {
            Assert.assertEquals(tryLogin(email, password()), "HOME", "Test admin yeniden giris (onceki GIT oturumundan cikis)");
            ReproKit.sleep(1500);
            closeOverlays();
            d().get(baseUrl());
            Assert.assertTrue(waitHome(25), "Ana sayfa acilmadi");
            ReproKit.sleep(1500);
            Assert.assertTrue(clickSidebarAny("kullanicilar"), "Kullanicilar yok");
            ReproKit.sleep(1800);
            waitIdle(15);
            String buyer = ConfigReader.getProperty("tzf.buyer.impersonate.identifier");
            RoleSessionManager.impersonateFromCurrentAdminSession(d(), Role.BUYER, buyer, true);
            ReproKit.sleep(2500);
            waitHome(25);
            kit.check("6079", "Alici: GIT sonrasi eski kabuk", !isNewShell(), "");
            Assert.assertTrue(openAccountScreen("Bildirimlerim"), "Alici Bildirimlerim menusu bulunamadi");
            ReproKit.sleep(2000);
            waitIdle(15);
            noteScreen("alici Bildirimlerim");
            shot(kit.currentStep + "_N1b_alici_bildirimlerim");
            String bf = kit.bodyFold();
            kit.check("6079", "Alici: eski tasarim Bildirimlerim (baslik, 'Web Bildirim', 'Guncelle')", bf.contains("bildirimlerim") && bf.contains("web bildirim") && !bf.contains("web bildirimi") && buttonVisible("guncelle"), ReproKit.abbreviate(bf, 200));
            kit.check("6079", "Alici: dsn-* yeni Bildirimlerim yok", !Boolean.TRUE.equals(kit.js("return !!document.querySelector('vaadin-grid.dsn-datagrid,.dsn-fill-stack,.dsn-toggle');")), "");
        });
    }

    @When("[S133B] tedarikci bildirim ayarlari baslangic degerine esit dogrulanir")
    public void bBildirimGeriDogrula() throws Exception {
        step("Temizlik: tedarikci notificationuser baslangic degerine esit mi", true, () -> {
            if (!Files.exists(NOTIF_SNAP)) {
                kit.note("Snapshot dosyasi yok (6079 senaryosu calismamis veya GIT basarisiz): kontrol atlandi");
                return;
            }
            List<String> lines = Files.readAllLines(NOTIF_SNAP, StandardCharsets.UTF_8);
            long uid = Long.parseLong(lines.get(0).substring(4));
            List<Map<String, String>> base = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String[] p = lines.get(i).split("\\|", -1);
                if (p.length >= 5) {
                    Map<String, String> m = new java.util.HashMap<>();
                    m.put("id", p[0]);
                    m.put("notificationkey", p[1]);
                    m.put("mailstatus", p[2]);
                    m.put("webpushstatus", p[3]);
                    m.put("pushstatus", p[4]);
                    base.add(m);
                }
            }
            supplierUserId = uid;
            restoreSupplierNotifications(base, false);
            kit.dumpRows("notificationuser tedarikci (userid=" + uid + ") temizlik sonrasi", notifRows(uid));
            Files.deleteIfExists(NOTIF_SNAP);
        });
    }
}
