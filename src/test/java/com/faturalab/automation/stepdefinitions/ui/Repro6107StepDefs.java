package com.faturalab.automation.stepdefinitions.ui;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * OP#6107 Raporlar ekrani header yeni tasarim (commit 22bce2926). S133 kalibini (SQL test admin, NEW_SHELL_USER_TYPES,
 * ReproKit) kullanir. Parola degerleri kanita yazilmaz.
 */
public class Repro6107StepDefs extends Repro6107Base {

    /** Filtre basligi (Navbar) olan sekmeler (kod: filterHeaderVisible=true) - fold edilmis. */
    private static final List<String> FILTER_TABS = Arrays.asList("teklif talepleri", "fatura raporlama", "fatura gecmisi",
            "cari hesap", "ihaleler", "tahsilat islemleri", "raporlar");
    /** Indirme butonu olan sekmeler (kod: updateExportDownloadLayout). */
    private static final List<String> DOWNLOAD_TABS = Arrays.asList("teklif talepleri", "fatura raporlama", "fatura gecmisi",
            "cari hesap", "ihaleler");
    /** Sekme -> gorunur grid'de beklenen anahtar (ilk kosumda DOM'dan gozlenen basliklar). */
    private static final Map<String, String> EXPECT_HDR = new java.util.HashMap<>();

    static {
        EXPECT_HDR.put("gunluk islemler", "bordro no");
        EXPECT_HDR.put("teklif talepleri", "bordro no");
        EXPECT_HDR.put("fatura raporlama", "fatura numarasi");
        EXPECT_HDR.put("fatura gecmisi", "iskonto numarasi");
        EXPECT_HDR.put("cari hesap", "islem no");
        EXPECT_HDR.put("bakiyeler", "bakiye");
    }

    private static final Path DOWNLOADS = Paths.get(System.getProperty("user.home"), "Downloads");

    private List<String> initialTags = new ArrayList<>();
    private boolean eskiGunlukHasFilter;
    private boolean eskiGunlukHasIndir;

    private static long testStartMillis = System.currentTimeMillis();

    @Before(value = "@repro-6107", order = 0)
    public void prepare(Scenario sc) throws IOException {
        kit = new ReproKit("R6107",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_6107_" + RUN_DATE),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_6107.md"));
        kit.prepare("6107 " + sc.getName(), false);
        seq = nextSeq();
        loadState();
    }

    @Then("[6107] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_6107_checks_" + LocalDateTime.now().format(STAMP) + ".json"),
                " \"testAdminId\": \"" + userId + "\",\n");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // ============================================================================================
    // Kurulum / temizlik
    // ============================================================================================

    @When("[6107] on durum DB'den okunur")
    public void onDurum() throws Exception {
        step("On durum (DB salt-okunur)", false, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            prevShell = shellDb();
            saveState();
            kit.note("KAYDEDILEN ONCEKI DEGER NEW_SHELL_USER_TYPES='" + prevShell + "'");
            kit.progress("ON DEGER NEW_SHELL_USER_TYPES='" + prevShell + "'");
            kit.check("kurulum", "CAPTCHA KAPALI", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), "CAPTCHA_ENABLED=" + settingValue("CAPTCHA_ENABLED"));
        });
    }

    @When("[6107] test admin SQL ile uretilir")
    public void testAdminUret() throws Exception {
        step("Test admin uretimi (sablon appuser 1412, sifreli ad/e-posta)", true, () -> {
            stamp = LocalDateTime.now().format(STAMP);
            email = "qas6107adm" + stamp + "@yahoo.com.test";
            String name = "QA 6107 Admin " + stamp;
            String sql = "INSERT INTO appuser (name, email, mission, state, createdon, updatedon, verified, verifiedon, otpstatus, otpsecretkey, "
                    + "issuperadmin, language, usertype, companyid, factoringid, password, phonenumber, approleid, createduserid, processtype, "
                    + "existmobile, debugenabled, buyerid, taxnumber, invoiceapprovallimit, currency) "
                    + "SELECT pgp_sym_encrypt(?,?,'" + PGP_OPT + "'), pgp_sym_encrypt(?,?,'" + PGP_OPT + "'), '" + MISSION + "', 'ACTIVE', now(), now(), "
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
        });
    }

    @When("[6107] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES {string} yapilir")
    public void shellSet(String want) throws Exception {
        step("Admin: Web Ayarlari > Yeni Menu Tasarimi kullanici tipleri = '" + want + "'", true, () -> setShell(want));
    }

    @When("[6107] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void shellRevert() throws Exception {
        step("NEW_SHELL_USER_TYPES onceki degere geri al", true, () -> {
            String target = prevShell == null ? "" : prevShell;
            String v = shellDb();
            kit.note("DB degeri: '" + v + "' ; hedef (onceki) = '" + target + "'");
            if (!v.equals(target)) {
                setShell(target);
            }
            kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degere esit (DB read-back)", target.equals(shellDb()), "deger='" + shellDb() + "' hedef='" + target + "'");
            kit.check("temizlik", "NEW_UI_ENABLED dokunulmadi (true)", "true".equals(settingValue("NEW_UI_ENABLED")), "deger=" + settingValue("NEW_UI_ENABLED"));
            kit.check("temizlik", "CAPTCHA_ENABLED CLOSED", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
        });
    }

    @When("[6107] test admin ve bagli satirlar silinir")
    public void testAdminSil() throws Exception {
        step("Test admin ve bagli satirlar silinir", true, () -> {
            Assert.assertTrue(userId > 0, "userId yok (state)");
            List<Long> uids = new ArrayList<>();
            uids.add(userId);
            for (Map<String, String> ex : kit.db("SELECT id FROM appuser WHERE mission=? AND id<>? ORDER BY id", MISSION, userId)) {
                uids.add(Long.parseLong(ex.get("id")));
                kit.note("Artik test admin silinecek: id=" + ex.get("id"));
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
                            ps.setString(1, "%qas6107%");
                            kit.note("silindi " + t + " (mailtolist qas6107): " + ps.executeUpdate());
                        }
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM appuser WHERE id = ?")) {
                        ps.setLong(1, uid);
                        kit.note("silindi appuser: " + ps.executeUpdate());
                    }
                }
                for (String[] t : new String[][] {{"appuser", "id"}, {"validationkey", "userid"}, {"onetimepassword", "userid"}, {"useractions", "userid"}, {"notificationuser", "userid"}}) {
                    String n = kit.db("SELECT count(*) AS c FROM " + t[0] + " WHERE " + t[1] + "=?", uid).get(0).get("c");
                    kit.check("temizlik", "Kalan " + t[0] + " (uid " + uid + ") = 0", "0".equals(n), "adet=" + n);
                }
            }
            String n = kit.db("SELECT count(*) AS c FROM appuser WHERE mission=?", MISSION).get(0).get("c");
            kit.check("temizlik", "Kalan '" + MISSION + "' kullanici = 0", "0".equals(n), "adet=" + n);
            deleteTestDownloads();
            Files.deleteIfExists(STATE);
        });
    }

    /** Test sirasinda Indirilenler klasorune dusen rapor dosyalarini siler (yalniz bu kosumdan sonra olusanlar). */
    private void deleteTestDownloads() throws IOException {
        if (!Files.isDirectory(DOWNLOADS)) {
            return;
        }
        List<Path> victims;
        try (Stream<Path> st = Files.list(DOWNLOADS)) {
            victims = st.filter(p -> p.getFileName().toString().startsWith("IskontoSurecleri-25.11.2026")).collect(Collectors.toList());
        }
        for (Path p : victims) {
            kit.note("test indirmesi silindi: " + p.getFileName());
            Files.deleteIfExists(p);
        }
        kit.check("temizlik", "Indirilenler'de test raporu dosyasi (IskontoSurecleri-25.11.2026*) kalmadi", Files.list(DOWNLOADS).noneMatch(p -> p.getFileName().toString().startsWith("IskontoSurecleri-25.11.2026")), "");
    }

    private List<Path> downloadsSinceStart() throws IOException {
        if (!Files.isDirectory(DOWNLOADS)) {
            return new ArrayList<>();
        }
        try (Stream<Path> s = Files.list(DOWNLOADS)) {
            return s.filter(p -> {
                String n = p.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
                return (n.endsWith(".xls") || n.endsWith(".xlsx") || n.endsWith(".csv"))
                        && p.toFile().lastModified() >= testStartMillis - 5000;
            }).collect(Collectors.toList());
        }
    }

    // ============================================================================================
    // Girisler
    // ============================================================================================

    @When("[6107] test admin giris yapar ve yeni kabuk dogrulanir")
    public void testAdminGirisYeni() throws Exception {
        step("Test admin form girisi + yeni kabuk", true, () -> {
            loginAndShell();
            kit.check("yeni", "Yeni kabuk (Dasein sidebar + Navbar) gorunur", isNewShell(), "navbar='" + navbarSummary() + "'");
        });
    }

    @When("[6107] test admin giris yapar ve eski kabuk dogrulanir")
    public void testAdminGirisEski() throws Exception {
        step("Test admin form girisi + eski kabuk", true, () -> {
            loginAndShell();
            kit.check("eski", "Eski kabuk (Dasein sidebar/Navbar YOK)", !isNewShell(), "sidebar=" + kit.js("return !!document.querySelector('.dasein-sidebar');"));
        });
    }

    // ============================================================================================
    // Yeni kabuk
    // ============================================================================================

    @When("[6107] Raporlar acilir ve Navbar yapisi dogrulanir")
    public void raporlarAcNavbar() throws Exception {
        step("Admin > Raporlar acilir; Navbar baslik + Tabbar + eylem/arama/etiket satirlari", true, () -> {
            noteNavbar("Raporlar oncesi (ana sayfa)");
            Assert.assertTrue(openRaporlarNew(), "Sidebar'da 'Raporlar' bulunamadi");
            Map<String, Object> n = noteNavbar("Raporlar acildi");
            @SuppressWarnings("unchecked")
            List<String> tabs = (List<String>) n.get("tabs");
            kit.check("yeni", "Navbar basligi 'Raporlar'", ReproKit.fold(String.valueOf(n.get("title"))).equals("raporlar"), "title='" + n.get("title") + "'");
            kit.check("yeni", "Navbar'da Tabbar gorunur ve >=2 sekme", Boolean.TRUE.equals(n.get("tabbarRow")) && tabs != null && tabs.size() >= 2, "sekmeler=" + tabs);
            kit.check("yeni", "Tam olarak bir sekme SECILI", tabs != null && tabs.stream().filter(x -> x.endsWith("(SECILI)")).count() == 1, "sekmeler=" + tabs);
            kit.check("yeni", "Govdede eski sekme satiri yok (vaadin-tab)", !Boolean.TRUE.equals(kit.js("return Array.from(document.querySelectorAll('vaadin-tab')).filter(vis).length>0;")), "");
            String sel = tabs == null ? "" : tabs.stream().filter(x -> x.endsWith("(SECILI)")).findFirst().orElse("");
            kit.check("yeni", "Varsayilan sekme GUNLUK ISLEMLER (kod: ilk yetkili sekme)", ReproKit.fold(sel).startsWith("gunluk islemler"), sel);
        });
    }

    @When("[6107] tum sekmeler gezilir ve Navbar icerigi sekmeye gore dogrulanir")
    public void sekmeGez() throws Exception {
        step("Tum sekmeler gezilir (Navbar tabbar) - icerik/etiket artigi/Filtrele/Raporlari Indir matrisi", true, () -> {
            @SuppressWarnings("unchecked")
            List<String> tabs = (List<String>) navbar().get("tabs");
            Assert.assertNotNull(tabs);
            List<String> labels = new ArrayList<>();
            for (String t : tabs) {
                labels.add(t.replace("(SECILI)", "").trim());
            }
            kit.note("Sekmeler: " + labels);
            String prevHdr = String.valueOf(navbar().get("gridHdr"));
            String prevTab = labels.get(0);
            int i = 0;
            for (String label : labels) {
                i++;
                final String f = ReproKit.fold(label);
                boolean clicked = clickTab(f);
                Map<String, Object> n = noteNavbar("sekme " + label);
                kit.check("yeni", "Sekme tiklandi: " + label, clicked, "");
                @SuppressWarnings("unchecked")
                List<String> ts = (List<String>) n.get("tabs");
                kit.check("yeni", "[" + label + "] sekme SECILI oldu", ts != null && ts.stream().anyMatch(x -> ReproKit.fold(x).equals(f + "(secili)")), "sekmeler=" + ts);
                kit.check("yeni", "[" + label + "] Navbar basligi 'Raporlar'", ReproKit.fold(String.valueOf(n.get("title"))).equals("raporlar"), "title=" + n.get("title"));
                @SuppressWarnings("unchecked")
                List<String> btns = (List<String>) n.get("searchBtns");
                String btnFold = ReproKit.fold(String.valueOf(btns));
                boolean wantFilter = FILTER_TABS.contains(f);
                boolean wantDownload = DOWNLOAD_TABS.contains(f);
                kit.check("yeni", "[" + label + "] Filtrele pill " + (wantFilter ? "GORUNUR" : "YOK"), wantFilter == btnFold.contains("filtrele"), "arama=" + btns);
                kit.check("yeni", "[" + label + "] Indir pill " + (wantDownload ? "GORUNUR" : "YOK"), wantDownload == btnFold.contains("indir"), "arama=" + btns);
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) n.get("tags");
                if (!wantFilter) {
                    kit.check("yeni", "[" + label + "] etiket/Tumunu Temizle artigi yok (onceki sekme: " + prevTab + ")",
                            (tags == null || tags.isEmpty()) && !Boolean.TRUE.equals(n.get("clearAll")), "etiket=" + tags + " clearAll=" + n.get("clearAll"));
                }
                String hdr = String.valueOf(n.get("gridHdr"));
                String exp = EXPECT_HDR.get(f);
                if (exp != null) {
                    kit.check("yeni", "[" + label + "] icerik dogru: grid '" + exp + "' iceriyor", ReproKit.fold(hdr).contains(exp), "grid='" + ReproKit.abbreviate(hdr, 120) + "'");
                } else {
                    kit.note("[" + label + "] beklenen icerik anahtari tanimli degil; grid='" + ReproKit.abbreviate(hdr, 160) + "' onceki='" + ReproKit.abbreviate(prevHdr, 60) + "'");
                }
                kit.check("yeni", "[" + label + "] 'Beklenmeyen hata' toast'i yok", !ReproKit.fold(kit.toasts()).contains("beklenmeyen"), kit.toasts());
                kit.shot("tab_" + seq + "_" + i);
                prevHdr = hdr;
                prevTab = label;
            }
        });
    }

    /** Sekmeyi tiklar; SECILI olana kadar (yavas sekmelerde 60 sn) poll eder, sonra sunucu bosta olana kadar bekler. */
    private boolean clickTab(String labelFold) {
        String sel = "var t=arguments[0];var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-tabbar__item')).filter(vis).filter(function(e){return fold(e.textContent)===t;});";
        boolean already = Boolean.TRUE.equals(kit.js(sel + "return a.length>0&&a[0].classList.contains('dsn-tabbar__item--selected');", labelFold));
        boolean ok = already;
        for (int attempt = 1; attempt <= 3 && !ok; attempt++) {
            try {
                Object el = kit.js(sel + "if(!a.length)return null;a[0].scrollIntoView({block:'nearest',inline:'center'});return a[0];", labelFold);
                if (el instanceof WebElement) {
                    ReproKit.sleep(300);
                    ((WebElement) el).click();
                    ok = true;
                }
            } catch (org.openqa.selenium.WebDriverException e) {
                kit.note("sekme tiklama denemesi " + attempt + ": " + e.getClass().getSimpleName() + " -> JS click fallback");
                kit.js(sel + "if(a.length)a[0].click();return 1;", labelFold);
                ok = true;
            }
            ReproKit.sleep(700);
        }
        long t0 = System.currentTimeMillis();
        boolean selected = waitFor(sel + "return a.length>0&&a[0].classList.contains('dsn-tabbar__item--selected');", 180, labelFold);
        kit.note("sekme '" + labelFold + "' SECILI olma suresi: " + (System.currentTimeMillis() - t0) / 1000 + " sn");
        waitIdle(40);
        ReproKit.sleep(800);
        return ok && selected;
    }

    private int tagCount() {
        @SuppressWarnings("unchecked")
        List<String> t = (List<String>) navbar().get("tags");
        return t == null ? 0 : t.size();
    }

    /** Filtrele > Fatura Turu radyosu 'E-Fatura' > Uygula; dialog kapanana kadar bekler. */
    private void applyEFaturaFilter() {
        Assert.assertTrue(clickPill("filtrele"), "Filtrele pill tiklanamadi");
        Assert.assertTrue(waitFor(OV + "return !!o&&fold(o.textContent).indexOf('fatura turu')>=0;", 20), "Filtre dialogu acilmadi");
        ReproKit.sleep(800);
        Assert.assertTrue(kit.clickElementFromPolled(10, OV + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(vis).filter(function(e){return fold(e.textContent)==='e-fatura';});return r.length?r[0]:null;"),
                "Dialogda 'E-Fatura' radyosu tiklanamadi");
        ReproKit.sleep(500);
        kit.note("Dialog (Uygula oncesi) secili radyo: " + kit.js(OV + "return o?Array.from(o.querySelectorAll('vaadin-radio-button')).filter(function(r){return r.checked;}).map(function(r){return fold(r.textContent);}).join(','):'';"));
        Assert.assertTrue(kit.clickElementFromPolled(10, OV + "if(!o)return null;var b=Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='uygula'&&!e.disabled;});return b.length?b[0]:null;"),
                "Dialogda 'Uygula' tiklanamadi");
        Assert.assertTrue(waitFor(OV + "return !o;", 20), "Filtre dialogu Uygula sonrasi kapanmadi; toast=" + kit.toasts());
        ReproKit.sleep(1500);
        waitIdle(30);
    }

    @When("[6107] Teklif Talepleri sekmesinde filtre uygulanir etiket kapatilir ve Tumunu Temizle calisir")
    public void filtreAkisi() throws Exception {
        step("Teklif Talepleri: Filtrele dialogu acilir, filtre uygulanir, etiket olusur", true, () -> {
            Assert.assertTrue(clickTab("teklif talepleri"), "Teklif Talepleri sekmesi tiklanamadi");
            Map<String, Object> n0 = noteNavbar("filtre oncesi");
            kit.note("Baslangic etiketleri (varsayilan kayitli filtre): " + n0.get("tags"));
            @SuppressWarnings("unchecked")
            List<String> init = (List<String>) n0.get("tags");
            initialTags = new ArrayList<>(init);
            int before = tagCount();
            applyEFaturaFilter();
            Map<String, Object> n1 = noteNavbar("E-Fatura filtresi uygulandi");
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) n1.get("tags");
            kit.check("filtre", "Filtre uygulaninca yeni etiket olustu (sayi artti)", tags != null && tags.size() > before, "oncesi=" + before + " sonrasi=" + tags);
            kit.check("filtre", "Etiketlerden biri 'E-Fatura' iceriyor", tags != null && ReproKit.fold(String.valueOf(tags)).contains("e-fatura"), "etiketler=" + tags);
            kit.check("filtre", "Tumunu Temizle gorunur", Boolean.TRUE.equals(n1.get("clearAll")), "");
            long efCount = tags == null ? 0 : tags.stream().filter(t -> ReproKit.fold(t).contains("e-fatura")).count();
            if (efCount > 1) {
                kit.warn("filtre", "Ayni 'Fatura Turu: E-Fatura' etiketi " + efCount + " kez gosteriliyor", "AdminReportsHeaderFilterView'da InvoiceType kutucugu iki kez uretiliyor (eski tasarimda da var; #6107 oncesi) etiketler=" + tags);
            }
            kit.check("filtre", "'Beklenmeyen hata' toast'i yok", !ReproKit.fold(kit.toasts()).contains("beklenmeyen"), kit.toasts());
        });
        step("Teklif Talepleri: etiket kapatma (x) yalniz o etiketi kaldirir", true, () -> {
            @SuppressWarnings("unchecked")
            List<String> before = (List<String>) navbar().get("tags");
            kit.note("Kapatma oncesi etiketler: " + before);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-tag')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('e-fatura')>=0;});"
                    + "if(!a.length)return null;var c=a[0].querySelector('.dsn-navbar-tag__close');return c&&vis(c)?c:a[0];"), "E-Fatura etiketi kapatma ikonu tiklanamadi");
            ReproKit.sleep(1500);
            waitIdle(30);
            Map<String, Object> n = noteNavbar("etiket kapatildi");
            @SuppressWarnings("unchecked")
            List<String> after = (List<String>) n.get("tags");
            kit.check("filtre", "E-Fatura etiketi kalkti", after != null && !ReproKit.fold(String.valueOf(after)).contains("e-fatura"), "sonrasi=" + after);
            kit.check("filtre", "Diger etiket(ler) yerinde: kalan = filtre oncesi baslangic etiketleri", after != null && after.equals(initialTags), "baslangic=" + initialTags + " sonrasi=" + after);
        });
        step("Teklif Talepleri: filtre tekrar uygulanir, Tumunu Temizle tum etiketleri kaldirir", true, () -> {
            applyEFaturaFilter();
            Map<String, Object> n1 = noteNavbar("filtre tekrar uygulandi");
            kit.check("filtre", "Etiketler tekrar olustu", tagCount() >= 2, "etiketler=" + n1.get("tags"));
            Assert.assertTrue(kit.clickElementFromPolled(10, "var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar__clear-all')).filter(vis);return a.length?a[0]:null;"), "'Tumunu Temizle' tiklanamadi");
            ReproKit.sleep(1500);
            waitIdle(30);
            Map<String, Object> n = noteNavbar("Tumunu Temizle sonrasi");
            @SuppressWarnings("unchecked")
            List<String> after = (List<String>) n.get("tags");
            kit.check("filtre", "Tumunu Temizle sonrasi E-Fatura etiketi kalmadi", after != null && !ReproKit.fold(String.valueOf(after)).contains("e-fatura"), "etiketler=" + after);
            kit.check("filtre", "Tumunu Temizle bos (varsayilan) filtre durumuna doner: etiketler = baslangic etiketleri (kod: getEmptyAuctionFilter -> Baslama Tarihi Bugun)", after != null && after.equals(initialTags), "baslangic=" + initialTags + " sonrasi=" + after);
            kit.check("filtre", "Sekme ve Filtrele/Indir butonlari yerinde", String.valueOf(n.get("searchBtns")).contains("Filtrele"), "arama=" + n.get("searchBtns"));
            kit.check("filtre", "'Beklenmeyen hata' toast'i yok", !ReproKit.fold(kit.toasts()).contains("beklenmeyen"), kit.toasts());
        });
        step("Teklif Talepleri: son etiket (varsayilan tarih) kapatilinca etiket satiri ve Tumunu Temizle gizlenir", true, () -> {
            Assert.assertTrue(kit.clickElementFromPolled(10, "var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-tag')).filter(vis);if(!a.length)return null;var c=a[0].querySelector('.dsn-navbar-tag__close');return c&&vis(c)?c:a[0];"), "Kalan etiket kapatma ikonu tiklanamadi");
            ReproKit.sleep(1500);
            waitIdle(30);
            Map<String, Object> n = noteNavbar("son etiket kapatildi");
            kit.check("filtre", "Tum etiketler kalkti", String.valueOf(n.get("tags")).equals("[]"), "etiketler=" + n.get("tags"));
            kit.check("filtre", "Tumunu Temizle gizlendi; etiket satiri yalniz kayit siniri uyari ikonu (tag-info) icin gorunur", !Boolean.TRUE.equals(n.get("clearAll")) && (!Boolean.TRUE.equals(n.get("tagsRow")) || Boolean.TRUE.equals(n.get("tagInfo"))), "clearAll=" + n.get("clearAll") + " tagsRow=" + n.get("tagsRow") + " tagInfo(uyari ikonu)=" + n.get("tagInfo"));
            kit.check("filtre", "Filtrele + Indir pill ve tabbar yerinde", String.valueOf(n.get("searchBtns")).contains("Filtrele") && Boolean.TRUE.equals(n.get("tabbarRow")), "arama=" + n.get("searchBtns"));
        });
        step("Etiket artigi: filtreli sekmeden baska sekmeye gecis", true, () -> {
            applyEFaturaFilter();
            kit.note("Gecis oncesi etiketler (Teklif Talepleri): " + navbar().get("tags"));
            Assert.assertTrue(clickTab("fatura raporlama"), "Fatura Raporlama sekmesi tiklanamadi");
            Map<String, Object> n = noteNavbar("Fatura Raporlama (gecis sonrasi)");
            kit.check("filtre", "Fatura Raporlama'da 'E-Fatura' etiketi TASINMADI", !ReproKit.fold(String.valueOf(n.get("tags"))).contains("e-fatura"), "etiketler=" + n.get("tags"));
            Assert.assertTrue(clickTab("gunluk islemler"), "Gunluk Islemler sekmesi tiklanamadi");
            Map<String, Object> g = noteNavbar("Gunluk Islemler (gecis sonrasi)");
            kit.check("filtre", "Gunluk Islemler'de etiket/Filtrele/Tumunu Temizle yok",
                    String.valueOf(g.get("tags")).equals("[]") && !Boolean.TRUE.equals(g.get("clearAll")) && String.valueOf(g.get("searchBtns")).equals("[]"), "etiket=" + g.get("tags") + " arama=" + g.get("searchBtns"));
        });
    }

    private boolean clickPill(String foldNeedle) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-pill-btn')).filter(vis).filter(function(e){return fold(e.textContent).indexOf(t)>=0;});return a.length?a[0]:null;", foldNeedle);
    }

    private long downloadActionCount() {
        return Long.parseLong(kit.db("SELECT count(*) AS c FROM useractions WHERE userid=? AND actiondate > now() - interval '1 day'", userId).get(0).get("c"));
    }

    @When("[6107] Raporu Indir cift tiklamada hata vermez")
    public void indirCift() throws Exception {
        step("Teklif Talepleri > Raporlari Indir: cift tiklama tek is, hata toast'i yok, buton yeniden etkin", true, () -> {
            Assert.assertTrue(clickTab("teklif talepleri"), "Teklif Talepleri sekmesi tiklanamadi");
            Map<String, Object> n0 = noteNavbar("indirme oncesi");
            Assert.assertTrue(ReproKit.fold(String.valueOf(n0.get("searchBtns"))).contains("indir"), "Indir pill yok: " + n0.get("searchBtns"));
            long ua0 = downloadActionCount();
            int dl0 = downloadsSinceStart().size();
            kit.dumpRows("useractions (indirme oncesi, son 3)", kit.db("SELECT id, action, actionstatus, errormessage, actiondate FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 3", userId));
            Object pill = kit.js("var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-pill-btn')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('indir')>=0;});return a.length?a[0]:null;");
            Assert.assertTrue(pill instanceof WebElement, "Indir pill bulunamadi");
            new Actions(d()).doubleClick((WebElement) pill).perform();
            List<String> seen = new ArrayList<>();
            long end = System.currentTimeMillis() + 25000;
            while (System.currentTimeMillis() < end) {
                String t = kit.toasts();
                if (!t.isEmpty() && !seen.contains(t)) {
                    seen.add(t);
                }
                ReproKit.sleep(300);
            }
            kit.note("Cift tiklama sonrasi 25 sn icinde gorulen toast'lar: " + seen);
            waitIdle(30);
            long ua1 = downloadActionCount();
            kit.dumpRows("useractions (cift tiklama sonrasi, son 5)", kit.db("SELECT id, action, actionstatus, errormessage, actiondate FROM useractions WHERE userid=? ORDER BY id DESC LIMIT 5", userId));
            List<Path> files = downloadsSinceStart();
            kit.note("Indirilenler'e dusen dosyalar: " + files);
            kit.check("indir", "Hata toast'i yok (vaadin-notification-card)", seen.stream().noneMatch(t -> ReproKit.fold(t).contains("hata") || ReproKit.fold(t).contains("beklenmeyen")), "toast'lar=" + seen);
            kit.check("indir", "Cift tiklama TEK is uretti (useractions +1)", ua1 - ua0 == 1, "oncesi=" + ua0 + " sonrasi=" + ua1);
            kit.check("indir", "Tarayici indirmesi: 1 yeni dosya (xls/csv)", files.size() - dl0 == 1, "yeni=" + (files.size() - dl0) + " dosyalar=" + files);
            Object enabled = kit.js("var a=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-pill-btn')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('indir')>=0;});return a.length?!a[0].hasAttribute('disabled'):null;");
            kit.check("indir", "Is bitince Indir pill yeniden ETKIN (disabled yok)", Boolean.TRUE.equals(enabled), "etkin=" + enabled);
            Assert.assertTrue(clickPill("indir"), "Indir pill (ikinci) tiklanamadi");
            ReproKit.sleep(8000);
            waitIdle(30);
            long ua2 = downloadActionCount();
            kit.check("indir", "Tek tiklama ile ikinci indirme calisti (useractions +1)", ua2 - ua1 == 1, "once=" + ua1 + " sonra=" + ua2);
            kit.check("indir", "Ikinci indirmede de hata toast'i yok", !ReproKit.fold(kit.toasts()).contains("hata"), kit.toasts());
        });
    }

    @When("[6107] baska menuye gecilince Navbar Raporlar parcalarindan temizlenir")
    public void baskaMenu() throws Exception {
        step("Raporlar'dan baska menuye gecis: Navbar sekme/filtre/etiket/kart kalmaz; geri donuste taze", true, () -> {
            Assert.assertTrue(clickTab("teklif talepleri"), "Teklif Talepleri sekmesi tiklanamadi");
            applyEFaturaFilter();
            Map<String, Object> r = noteNavbar("Raporlar (filtreli, gecis oncesi)");
            kit.check("gecis", "Gecis oncesi Raporlar parcalari var (tabbar+etiket+filtre)", ReproKit.fold(String.valueOf(r.get("tags"))).contains("fatura") && String.valueOf(r.get("tabs")).length() > 10, "etiket=" + r.get("tags"));
            kit.note("Sidebar ogeleri: " + kit.js("return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).map(function(e){return fold(e.innerText||'').substring(0,30);}).filter(function(x){return x.length;}).join(' | ');"));
            String target = null;
            for (String cand : new String[] {"kullanicilar", "firma listesi", "tatiller", "dashboard", "yonetim paneli", "uygulama ayarlari"}) {
                if (clickSidebar(cand)) {
                    target = cand;
                    break;
                }
            }
            Assert.assertNotNull(target, "Gecis icin sidebar ogesi bulunamadi");
            kit.note("Gecilen menu: " + target);
            ReproKit.sleep(2500);
            waitIdle(30);
            Map<String, Object> n = noteNavbar("baska menu: " + target);
            kit.check("gecis", "Navbar basligi degisti (artik 'Raporlar' degil)", !ReproKit.fold(String.valueOf(n.get("title"))).equals("raporlar"), "title=" + n.get("title"));
            @SuppressWarnings("unchecked")
            List<String> tabs = (List<String>) n.get("tabs");
            kit.check("gecis", "Raporlar sekmeleri (tabbar) Navbar'da kalmadi", tabs == null || tabs.stream().noneMatch(x -> ReproKit.fold(x).contains("gunluk islemler") || ReproKit.fold(x).contains("teklif talepleri")), "sekmeler=" + tabs);
            kit.check("gecis", "Filtrele/Indir pill kalmadi", String.valueOf(n.get("searchBtns")).equals("[]"), "arama=" + n.get("searchBtns"));
            kit.check("gecis", "Etiket + Tumunu Temizle kalmadi", String.valueOf(n.get("tags")).equals("[]") && !Boolean.TRUE.equals(n.get("clearAll")), "etiket=" + n.get("tags") + " clearAll=" + n.get("clearAll"));
            kit.check("gecis", "Kart/eylem artigi kalmadi", !Boolean.TRUE.equals(n.get("cardsRow")) && !ReproKit.fold(String.valueOf(n.get("actionRow"))).contains("bakiyeleri indir"), "kart=" + n.get("cardsRow") + " eylem='" + n.get("actionRow") + "'");
            Assert.assertTrue(openRaporlarNew(), "Raporlar'a geri donulemedi");
            Map<String, Object> b = noteNavbar("Raporlar'a geri donus");
            @SuppressWarnings("unchecked")
            List<String> tb = (List<String>) b.get("tabs");
            kit.check("gecis", "Geri donuste taze ekran: ilk sekme GUNLUK ISLEMLER secili", tb != null && !tb.isEmpty() && ReproKit.fold(tb.get(0)).equals("gunluk islemler(secili)"), "sekmeler=" + tb);
            kit.check("gecis", "Geri donuste onceki filtre etiketi tasinmadi", !ReproKit.fold(String.valueOf(b.get("tags"))).contains("e-fatura"), "etiket=" + b.get("tags"));
        });
    }

    @When("[6107] eski tasarimda Raporlar acilir sekmeler ve filtre dogrulanir")
    public void eskiRaporlar() throws Exception {
        step("Eski tasarim: Raporlar acilir; Navbar yok, eski sekme butonlari ve Filtrele", true, () -> {
            boolean ok = kit.clickElementFromPolled(15, "var a=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='raporlar'&&e.getBoundingClientRect().left<320;});return a.length?a[0]:null;");
            if (!ok) {
                kit.note("Eski menu butonlari: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis).map(function(e){return fold(e.textContent).substring(0,30);}).join(' | ');"));
            }
            Assert.assertTrue(ok, "Eski menude 'Raporlar' bulunamadi");
            ReproKit.sleep(2500);
            waitIdle(40);
            Object tabs = kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;}).join(' | ');");
            kit.note("Eski tasarim gorunur butonlar: " + tabs);
            String tf = ReproKit.fold(String.valueOf(tabs));
            kit.check("eski", "Dasein Navbar YOK (eski tasarim)", !isNewShell() && !Boolean.TRUE.equals(kit.js("var n=document.querySelector('.dsn-navbar');return !!(n&&vis(n));")), "");
            kit.check("eski", "Eski sekme butonlari var: GUNLUK ISLEMLER ve TEKLIF TALEPLERI", tf.contains("gunluk islemler") && tf.contains("teklif talepleri"), "butonlar=" + tabs);
            kit.shot("eski_gunluk");
            Object hdrBtns = kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(b){var t=fold(b.textContent);return t==='filtrele'||t.indexOf('indir')>=0;}).map(function(b){var r=b.getBoundingClientRect();return (b.textContent||'').trim()+'@('+Math.round(r.left)+','+Math.round(r.top)+')';}).join(' | ');");
            kit.note("ESKI Gunluk Islemler (varsayilan sekme) Filtrele/Indir butonlari + konum: " + hdrBtns);
            kit.note("ESKI Gunluk Islemler govde metni (ilk 400): " + ReproKit.abbreviate(kit.bodyFold(), 400));
            String gb = kit.bodyFold();
            eskiGunlukHasFilter = ReproKit.fold(String.valueOf(hdrBtns)).contains("filtrele");
            eskiGunlukHasIndir = ReproKit.fold(String.valueOf(hdrBtns)).contains("raporu indir");
            kit.check("eski", "Gunluk Islemler icerigi yuklendi (govde: Bordro No)", gb.contains("bordro no"), "");
            Assert.assertTrue(clickText("teklif talepleri"), "Eski: Teklif Talepleri sekmesi tiklanamadi");
            ReproKit.sleep(2000);
            waitIdle(40);
            kit.shot("eski_teklif");
            String body = kit.bodyFold();
            kit.check("eski", "Teklif Talepleri: eski header'da Filtrele butonu var", Boolean.TRUE.equals(kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).some(function(b){return fold(b.textContent)==='filtrele';});")), "");
            kit.check("eski", "Teklif Talepleri: indirme butonu (Raporlari Indir) var", body.contains("raporlari indir"), "");
            Assert.assertTrue(clickButton("filtrele"), "Eski: Filtrele tiklanamadi");
            Assert.assertTrue(waitFor(OV + "return !!o&&fold(o.textContent).indexOf('fatura turu')>=0;", 20), "Eski: Filtre dialogu acilmadi");
            kit.shot("eski_filtre_dialog");
            Assert.assertTrue(kit.clickElementFromPolled(10, OV + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(vis).filter(function(e){return fold(e.textContent)==='e-fatura';});return r.length?r[0]:null;"), "Eski: E-Fatura radyosu");
            ReproKit.sleep(400);
            Assert.assertTrue(kit.clickElementFromPolled(10, OV + "if(!o)return null;var b=Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='uygula'&&!e.disabled;});return b.length?b[0]:null;"), "Eski: Uygula");
            Assert.assertTrue(waitFor(OV + "return !o;", 20), "Eski: dialog kapanmadi");
            ReproKit.sleep(1500);
            waitIdle(30);
            String b2 = kit.bodyFold();
            kit.check("eski", "Eski header'da filtre kutucugu olustu ('E-Fatura' govdede)", b2.contains("e-fatura"), "");
            kit.check("eski", "'Beklenmeyen hata' toast'i yok", !ReproKit.fold(kit.toasts()).contains("beklenmeyen"), kit.toasts());
        });
    }
}
