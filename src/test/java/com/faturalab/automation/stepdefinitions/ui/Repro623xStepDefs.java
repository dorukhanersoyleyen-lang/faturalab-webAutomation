package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** OP#6231-6233 Buyer menuleri (commit 039f13281). Repro6107Base/ReproKit kalibi. */
public class Repro623xStepDefs extends Repro6107Base {

    @Before(value = "@repro-623x", order = 0)
    public void prepare(Scenario sc) throws IOException {
        kit = new ReproKit("R623X",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_6231_" + RUN_DATE),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_6231.md"));
        kit.prepare("6231-6233 " + sc.getName(), false);
        seq = nextSeqB();
    }

    int nextSeqB() {
        int max = 0;
        java.io.File[] fs = kit.shotDir.toFile().listFiles((dd, n) -> n.matches("adim_B\\d+\\.png"));
        if (fs != null) {
            for (java.io.File f : fs) {
                max = Math.max(max, Integer.parseInt(f.getName().replaceAll("\\D", "")));
            }
        }
        return max;
    }

    /** Baska bir koşum ayni klasore adim_<N> yazdigi icin bu test adimlari "B<N>" onekli (adim_B<N>.png). */
    void stepB(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = "B" + (++seq);
        kit.noFinalShot = true;
        kit.progress("ADIM " + sid + " basladi: " + title);
        kit.runStep(sid, title, critical, () -> {
            try {
                body.run();
            } finally {
                try {
                    kit.shot(sid);
                } catch (RuntimeException ignored) {
                    // screenshot alinamadiysa adim sonucu etkilenmesin
                }
                kit.progress("ADIM " + sid + " bitti (" + kit.failures().size() + " FAIL birikmis)");
            }
        });
    }

    @Then("[623x] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_623x_checks_" + LocalDateTime.now().format(STAMP) + ".json"), "");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // ---- kesif ----
    @When("[623x] kullanici grid kesfi yapilir")
    public void kesif() throws Exception {
        stepB("Kesif: Kullanicilar > Alici sekmesi grid basliklari", false, () -> {
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            new com.faturalab.automation.pages.AdminPanelPage(d()).clickSidebarItem("Kullanıcılar");
            ReproKit.sleep(2500);
            waitIdle(20);
            kit.note("BUTONLAR(oncesi): " + kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(b){return (b.textContent||'').trim().substring(0,30);}).join(' | ');"));
            kit.js("var kw='alici';var t=Array.from(document.querySelectorAll('vaadin-button')).filter(function(b){return fold(b.textContent)===kw;});if(t.length)t[0].click();return t.length;");
            ReproKit.sleep(2500);
            waitIdle(20);
            kit.note("BASLIKLAR: " + kit.js("return Array.from(document.querySelectorAll('vaadin-grid-cell-content .filter-header-cell')).map(function(h){return (h.innerText||'').trim();}).join(' | ');"));
            kit.note("ILK HUCRELER: " + kit.js("return Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,60).map(function(c){return (c.innerText||'').replace(/\\s+/g,' ').trim().substring(0,40);}).join(' | ');"));
        });
    }

    // ---- kurulum ----
    @When("[623x] on durum DB okunur")
    public void onDurum() throws Exception {
        stepB("On durum (DB salt-okunur)", false, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            kit.progress("ON DEGER NEW_SHELL_USER_TYPES='" + shellDb() + "'");
            kit.check("kurulum", "NEW_SHELL_USER_TYPES baslangic bos", shellDb().isEmpty(), "deger='" + shellDb() + "'");
            kit.check("kurulum", "CAPTCHA KAPALI", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
        });
    }

    @When("[623x] admin Web Ayarlari NEW_SHELL_USER_TYPES {string} yapilir")
    public void shellSet(String want) throws Exception {
        stepB("Admin: Web Ayarlari > Yeni Menu Tasarimi kullanici tipleri = '" + want + "'", true, () -> setShellTypes(want));
    }

    @When("[623x] NEW_SHELL_USER_TYPES bos degere geri alinir")
    public void shellRevert() throws Exception {
        stepB("NEW_SHELL_USER_TYPES '' (onceki) degere geri al", true, () -> {
            if (!shellDb().isEmpty()) {
                setShellTypes("");
            }
            kit.check("temizlik", "NEW_SHELL_USER_TYPES = '' (DB read-back)", shellDb().isEmpty(), "deger='" + shellDb() + "'");
            kit.check("temizlik", "NEW_UI_ENABLED dokunulmadi (true)", "true".equals(settingValue("NEW_UI_ENABLED")), settingValue("NEW_UI_ENABLED"));
            kit.check("temizlik", "CAPTCHA_ENABLED CLOSED", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
        });
    }

    /** want: "" veya "BUYER" (virgullu liste de olur). Admin eski kabukta kalmali. */
    void setShellTypes(String want) throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        boolean nw = isNewShell();
        kit.note("Admin kabugu: " + (nw ? "YENI" : "ESKI"));
        if (nw) {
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
        java.util.Set<String> desired = new java.util.TreeSet<>();
        for (String s : want.split(",")) {
            if (!s.trim().isEmpty()) {
                desired.add(s.trim().toLowerCase(java.util.Locale.ROOT));
            }
        }
        String curJs = "var c=arguments[0];return (c.selectedItems||[]).map(function(x){return fold(String(typeof x==='object'?(x.label||x.name||JSON.stringify(x)):x));}).join(',');";
        String cur = String.valueOf(kit.js(curJs, box));
        kit.note("Alan onceki secili: '" + cur + "' | istenen: " + desired);
        java.util.Set<String> have = new java.util.TreeSet<>();
        for (String s : cur.split(",")) {
            if (!s.isEmpty()) {
                have.add(s);
            }
        }
        java.util.Set<String> toggle = new java.util.TreeSet<>(desired);
        toggle.addAll(have);
        java.util.Set<String> keep = new java.util.TreeSet<>(desired);
        keep.retainAll(have);
        toggle.removeAll(keep);
        for (String item : toggle) {
            kit.js("arguments[0].scrollIntoView({block:'center'});", box);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
            ReproKit.sleep(900);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent).indexOf('" + item + "')>=0;});return it.length?it[0]:null;"), "'" + item + "' secenegi bulunamadi");
            ReproKit.sleep(700);
            kit.js("var c=arguments[0];c.opened=false;", box);
            ReproKit.sleep(500);
        }
        String after = String.valueOf(kit.js(curJs, box));
        kit.note("Alan sonraki secili: '" + after + "'");
        java.util.Set<String> afterSet = new java.util.TreeSet<>();
        for (String s : after.split(",")) {
            if (!s.isEmpty()) {
                afterSet.add(s);
            }
        }
        kit.check("kurulum", "Alan secimi '" + want + "'", afterSet.equals(desired), after);
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && !want.equalsIgnoreCase(shellDb())) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES = '" + want + "'", want.equalsIgnoreCase(shellDb()), "deger='" + shellDb() + "'");
    }

    // ---- impersonation (belirli kullanici: Kullanici ID kolon filtresi) ----
    static final String SUPER_ID = "596";
    static final String OPS_ID = "1725";

    void gitAs(String who) throws Exception {
        final String id = "Super".equals(who) ? SUPER_ID : OPS_ID;
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        new com.faturalab.automation.pages.AdminPanelPage(d()).clickSidebarItem("Kullanıcılar");
        ReproKit.sleep(2500);
        waitIdle(20);
        kit.js("var t=Array.from(document.querySelectorAll('vaadin-button')).filter(function(b){return fold(b.textContent)==='alici';});if(t.length)t[0].click();return t.length;");
        ReproKit.sleep(2500);
        waitIdle(20);
        boolean f = com.faturalab.automation.utils.VaadinGridFilterHelper.applyOnlyValuesWithRetry(d(), "Kullanıcı ID", java.util.Collections.singletonList(id), 3);
        kit.check("giris", "Kullanici ID=" + id + " kolon filtresi uygulandi", f, "");
        Assert.assertTrue(f, "Kullanici ID filtresi uygulanamadi");
        ReproKit.sleep(1500);
        waitIdle(15);
        Object rows = kit.js("return Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return (c.innerText||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;}).slice(0,40).join(' | ');");
        kit.note("Filtreli grid: " + rows);
        kit.check("giris", "Filtreli grid hedef kullanici id=" + id + " satirini iceriyor", String.valueOf(rows).contains(" " + id + " ") || String.valueOf(rows).contains("| " + id + " |") || String.valueOf(rows).contains("| " + id), String.valueOf(rows));
        boolean clicked = false;
        for (int attempt = 1; attempt <= 3 && !clicked; attempt++) {
            Assert.assertTrue(kit.clickElementFromPolled(15, "var b=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='git';});return b.length?b[0]:null;"), "GIT bulunamadi");
            String t = "";
            long end = System.currentTimeMillis() + 7000;
            while (System.currentTimeMillis() < end && t.isEmpty()) {
                ReproKit.sleep(500);
                t = overlayText();
            }
            if (!t.isEmpty()) {
                kit.note("GIT onay modali: " + t);
                clicked = !confirmClick("evet").isEmpty();
            }
        }
        Assert.assertTrue(clicked, "GIT onay modali Evet");
        Assert.assertTrue(waitFor("var t=fold(document.body.innerText);return t.indexOf('yeni admin ekle')<0&&t.indexOf('ana sayfa')>=0;", 40), "GIT sonrasi ana sayfa gelmedi");
        ReproKit.sleep(2500);
        waitIdle(20);
    }

    String shellName() {
        return isNewShell() ? "YENI" : "ESKI";
    }

    @When("[623x] alici {string} olarak GIT yapilir ve yeni kabuk dogrulanir")
    public void gitYeni(String who) throws Exception {
        stepB("Admin > Kullanicilar > Alici > ID filtre > GIT > Evet (" + who + ")", true, () -> {
            gitAs(who);
            kit.check("yeni", "Yeni kabuk (Dasein sidebar + Navbar) gorunur [" + who + "]", isNewShell(), "kabuk=" + shellName());
            kit.note("Kullanici govdesi: " + kit.js("return fold(document.body.innerText).substring(0,300);"));
        });
    }

    static final java.util.Map<String, java.util.List<String>> EXPECT_SUPER = new java.util.LinkedHashMap<>();
    static final java.util.Map<String, String> SIG = new java.util.LinkedHashMap<>();
    static final java.util.Set<String> BUTTONS_SEEN = new java.util.TreeSet<>();
    static final java.nio.file.Path SIG_FILE = Paths.get("target", "r623x_sig_yeni.txt");

    static {
        EXPECT_SUPER.put("ana sayfa", java.util.Arrays.asList("fatura yukleme talepleri", "onay bekleyenler", "onaylananlar",
                "iskonto edebileceklerim", "iskonto surecindekiler", "iskonto ettiklerim", "iskonto edilenler", "ihaleler"));
        EXPECT_SUPER.put("yonetim paneli", java.util.Arrays.asList("sirket bilgileri", "entegrasyon ayarlari", "kullanicilar", "onay talepleri",
                "bildirimler", "sozlesmeler", "firma engelle", "referans onayi", "tatiller"));
        EXPECT_SUPER.put("tedarikci yonetimi", java.util.Arrays.asList("tedarikciler", "tedarikci gruplari", "kriter tablolari", "cari hesap",
                "bakiyeler", "finansal kurumlar", "finansal kurum gruplari", "fiyat ve limit gecmisi", "ayarlar"));
    }

    static final String JS_GROUPS = "return Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(vis).map(function(g){"
            + "var t=g.querySelector('.dasein-sidebar-menu-group__title');return fold(t?t.textContent:'')+(g.classList.contains('dasein-sidebar-menu-group--has-warning')?'(UYARI)':'')+(g.classList.contains('dasein-sidebar-menu-group--expanded')?'(ACIK)':'');});";

    static final String JS_FIND_GROUP = "var L=arguments[0];var g=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(function(g){var t=g.querySelector('.dasein-sidebar-menu-group__title');return t&&fold(t.textContent)===L;})[0];";
    static final String JS_FIND_ITEM = JS_FIND_GROUP + "var N=arguments[1];if(!g)return null;var c=Array.from(g.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).filter(function(c){var t=c.querySelector('.dasein-sidebar-menu-child-item__title');return t&&fold(t.textContent)===N;})[0];return c||null;";

    String groupItems(String groupFold) {
        Object o = kit.js(JS_FIND_GROUP
                + "if(!g)return 'GRUP_YOK';return Array.from(g.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).map(function(c){var t=c.querySelector('.dasein-sidebar-menu-child-item__title');var b=c.querySelector('.dasein-sidebar-menu-child-item__badge-text');"
                + "var w=Array.from(c.classList).filter(function(x){return /warn/.test(x);}).join('+');return fold(t?t.textContent:'')+(b?'['+b.textContent.trim()+']':'')+(w?'{'+w+'}':'');}).join(' ; ');", groupFold);
        return String.valueOf(o);
    }

    boolean expandGroup(String groupFold) {
        Object exp = kit.js(JS_FIND_GROUP + "return g?g.classList.contains('dasein-sidebar-menu-group--expanded'):null;", groupFold);
        if (exp == null) {
            return false;
        }
        if (Boolean.TRUE.equals(exp)) {
            return true;
        }
        boolean ok = kit.clickElementFromPolled(8, JS_FIND_GROUP + "return g?g.querySelector('.dasein-sidebar-menu-group__header'):null;", groupFold);
        ReproKit.sleep(900);
        waitIdle(10);
        return ok;
    }

    String mainSnippet() {
        Object o = kit.js("var s=document.querySelector('.dasein-sidebar');var t=fold(document.body.innerText);var st=s?fold(s.innerText):'';if(st)t=t.split(st).join(' ');return t.replace(/\\s+/g,' ').trim().substring(0,260);");
        return String.valueOf(o);
    }

    void collectButtons(String where) {
        Object o = kit.js("var out=[];Array.from(document.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn,[role=button]')).filter(vis).forEach(function(b){var t=fold(b.innerText||b.textContent);if(t&&t.length<40)out.push(t);});return out.join('|');");
        for (String b : String.valueOf(o).split("\\|")) {
            if (!b.isEmpty()) {
                BUTTONS_SEEN.add(b + " @" + where);
            }
        }
    }

    void clickItem(String groupFold, String name) {
        expandGroup(groupFold);
        Assert.assertTrue(kit.clickElementFromPolled(10, JS_FIND_ITEM, groupFold, name), "Oge tiklanamadi: " + groupFold + " > " + name);
        ReproKit.sleep(1500);
        waitIdle(20);
        ReproKit.sleep(500);
    }

    void walkGroup(String groupFold, java.util.List<String> expected, boolean clickItems) throws Exception {
        Assert.assertTrue(expandGroup(groupFold), "Grup bulunamadi/acilamadi: " + groupFold);
        String items = groupItems(groupFold);
        kit.note("GRUP '" + groupFold + "' ogeleri (sira, [rozet], {uyari}): " + items);
        java.util.List<String> actual = new java.util.ArrayList<>();
        for (String it : items.split(" ; ")) {
            if (!it.isEmpty() && !it.equals("GRUP_YOK")) {
                actual.add(it.replaceAll("\\[.*?\\]", "").replaceAll("\\{.*?\\}", "").trim());
            }
        }
        if (expected != null) {
            kit.check("menu", "[" + groupFold + "] oge listesi ve SIRASI beklenenle birebir (" + expected.size() + " oge)", actual.equals(expected), "gercek=" + actual + " beklenen=" + expected);
        }
        if (!clickItems) {
            return;
        }
        int n = 0;
        for (String name : actual) {
            n++;
            boolean ok = true;
            try {
                clickItem(groupFold, name);
            } catch (AssertionError e) {
                ok = false;
            }
            Map<String, Object> nb = navbar();
            String toast = kit.toasts();
            String main = mainSnippet();
            Object act = kit.js(JS_FIND_GROUP + "var N=arguments[1];if(!g)return false;var c=Array.from(g.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(function(c){var t=c.querySelector('.dasein-sidebar-menu-child-item__title');return t&&fold(t.textContent)===N;})[0];return !!(c&&c.classList.contains('dasein-sidebar-menu-child-item--active'));", groupFold, name);
            String title = ReproKit.fold(String.valueOf(nb.get("title")));
            kit.note("OGE[" + groupFold + " > " + name + "] navbarBaslik='" + nb.get("title") + "' sekmeler=" + nb.get("tabs") + " eylem='" + nb.get("actionRow") + "' arama=" + nb.get("searchBtns")
                    + " grid='" + ReproKit.abbreviate(String.valueOf(nb.get("gridHdr")), 140) + "' aktifVurgu=" + act + " toast='" + toast + "'");
            kit.note("OGE[" + name + "] ekran metni: " + main);
            kit.check("menu", "[" + groupFold + " > " + name + "] tiklandi", ok, "");
            kit.check("menu", "[" + groupFold + " > " + name + "] secili oge vurgulu", Boolean.TRUE.equals(act), "aktif=" + act);
            kit.check("menu", "[" + groupFold + " > " + name + "] Navbar basligi oge adina esit", title.equals(name), "baslik='" + nb.get("title") + "'");
            kit.check("menu", "[" + groupFold + " > " + name + "] hata/beklenmeyen toast'i yok", !ReproKit.fold(toast).contains("hata") && !ReproKit.fold(toast).contains("beklenmeyen"), toast);
            kit.check("menu", "[" + groupFold + " > " + name + "] ekran icerigi dolu", main.length() > 25, main);
            kit.shot("B" + seq + "_" + groupFold.replace(' ', '_') + "_" + n);
            collectButtons(groupFold + ">" + name);
            SIG.put(groupFold + "|" + name, title + "|" + ReproKit.abbreviate(String.valueOf(nb.get("gridHdr")), 160));
        }
    }

    @When("[623x] yeni kabuk menu gruplari ve ogeleri dogrulanir")
    public void yeniMenu() throws Exception {
        stepB("Yeni kabuk: grup sirasi + Ana Sayfa (#6231) ogeleri/tiklama", true, () -> {
            Object g = kit.js(JS_GROUPS);
            kit.note("SIDEBAR GRUPLARI (sira): " + g);
            @SuppressWarnings("unchecked")
            List<String> gl = (List<String>) g;
            java.util.List<String> plain = new java.util.ArrayList<>();
            for (String x : gl) {
                plain.add(x.replaceAll("\\(.*?\\)", ""));
            }
            kit.check("grup", "Grup sirasi: Ana Sayfa / Tedarikci Yonetimi / Yonetim Paneli / Hesap Ayarlari", plain.equals(java.util.Arrays.asList("ana sayfa", "tedarikci yonetimi", "yonetim paneli", "hesap ayarlari")), "gercek=" + gl);
            kit.check("grup", "Tedarikci Yonetimi grup basliginda UYARI noktasi var (beklenen: ALBC MAPPING + bos sozlesmeli FK)", gl.stream().anyMatch(x -> x.startsWith("tedarikci yonetimi") && x.contains("(UYARI)")), "gruplar=" + gl);
            kit.check("grup", "Tedarikci Yonetimi grubu: DOM'da gorunur warning ogesi", Boolean.TRUE.equals(kit.js("var w=document.querySelector('.dasein-sidebar-menu-group--has-warning .dasein-sidebar-menu-group__warning');return !!(w&&vis(w));")), "");
            kit.note("SIDEBAR TUM METIN: " + kit.js("return fold(document.querySelector('.dasein-sidebar').innerText).replace(/\\s+/g,' ');"));
            walkGroup("ana sayfa", EXPECT_SUPER.get("ana sayfa"), true);
        });
        stepB("Yeni kabuk: Tedarikci Yonetimi (#6233) ogeleri/tiklama", true, () -> {
            walkGroup("tedarikci yonetimi", EXPECT_SUPER.get("tedarikci yonetimi"), true);
        });
        stepB("Yeni kabuk: Yonetim Paneli (#6232) ogeleri/tiklama", true, () -> {
            walkGroup("yonetim paneli", EXPECT_SUPER.get("yonetim paneli"), true);
        });
        stepB("Yeni kabuk: Hesap Ayarlari ogeleri/tiklama (envanter)", false, () -> {
            walkGroup("hesap ayarlari", null, true);
            kit.check("menu", "Ana Sayfa'da 'Tedarikci Yukleme Talepleri' YOK (rol 12: 4133 yok)", !groupItems("ana sayfa").contains("tedarikci yukleme talepleri"), groupItems("ana sayfa"));
            try {
                java.nio.file.Files.createDirectories(SIG_FILE.getParent());
                java.nio.file.Files.write(SIG_FILE, SIG.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(java.util.stream.Collectors.toList()), java.nio.charset.StandardCharsets.UTF_8);
            } catch (IOException e) {
                kit.note("sig yazilamadi " + e);
            }
        });
        stepB("Yeni kabuk: sayfa yenileme (F5) sonrasi ilk acilan oge", false, () -> {
            d().navigate().refresh();
            ReproKit.sleep(3000);
            waitIdle(25);
            kit.note("F5 sonrasi: kabuk=" + shellName() + " navbarBaslik=" + navbar().get("title") + " aktifOge=" + kit.js("var a=document.querySelector('.dasein-sidebar-menu-child-item--active .dasein-sidebar-menu-child-item__title');return a?a.textContent.trim():'(yok)';"));
            kit.check("menu", "F5 sonrasi hala yeni kabuk", isNewShell(), shellName());
        });
    }

    @When("[623x] yeni kabukta B1 butonlari aranir")
    public void b1() throws Exception {
        stepB("B1: FATURA YUKLE & SIL / YENI KULLANICI / YENI TEDARIKCI butonlari yeni kabukta var mi", true, () -> {
            String[] kws = {"fatura yukle & sil", "yeni kullanici", "yeni tedarikci"};
            String[][] screens = {{"ana sayfa", "fatura yukleme talepleri"}, {"yonetim paneli", "kullanicilar"}, {"tedarikci yonetimi", "tedarikciler"}};
            for (String[] sc : screens) {
                clickItem(sc[0], sc[1]);
                collectButtons(sc[0] + ">" + sc[1]);
                kit.note("[" + sc[1] + "] B1 anahtar kelime eslesen ELEMENTLER: " + kit.js("var kws=['fatura yukle & sil','yeni kullanici','yeni tedarikci'];var out=[];Array.from(document.querySelectorAll('*')).filter(vis).forEach(function(e){if(e.children.length>2)return;var t=fold(e.innerText||e.textContent);kws.forEach(function(k){if(t.indexOf(k)>=0&&t.length<60){var r=e.getBoundingClientRect();out.push(k+' <'+e.tagName.toLowerCase()+'.'+String(e.className).substring(0,40)+'> metin='+t+' y='+Math.round(r.top)+' x='+Math.round(r.left)+' ata='+(e.parentElement?e.parentElement.tagName.toLowerCase()+'.'+String(e.parentElement.className).substring(0,40):''));}});});return out.slice(0,8).join(' || ')||'(yok)';"));
                String body = kit.bodyFold();
                for (String kw : kws) {
                    kit.note("[" + sc[1] + "] govdede '" + kw + "' gecen metin: " + body.contains(kw));
                }
                kit.shot("B" + seq + "_b1_" + sc[1].replace(' ', '_'));
            }
            kit.note("GORULEN TUM BUTONLAR: " + BUTTONS_SEEN);
            for (String kw : kws) {
                final String k = kw;
                boolean any = BUTTONS_SEEN.stream().anyMatch(x -> x.startsWith(k));
                kit.check("B1", "Yeni kabukta '" + kw + "' butonu bulunabiliyor (eski kabukta var)", any, any ? "bulundu" : "HICBIR ekranda/navbar'da/sidebar'da yok");
            }
        });
    }

    @When("[623x] operasyon kullanicisi menu gruplari dogrulanir")
    public void ops() throws Exception {
        stepB("Negatif: Operasyon Kullanicisi (rol 13) yeni kabuk gruplari", true, () -> {
            Object g = kit.js(JS_GROUPS);
            kit.note("SIDEBAR GRUPLARI (Operasyon): " + g);
            kit.note("SIDEBAR TUM METIN (Operasyon): " + kit.js("return fold(document.querySelector('.dasein-sidebar').innerText).replace(/\\s+/g,' ');"));
            @SuppressWarnings("unchecked")
            List<String> gl = (List<String>) g;
            String all = String.valueOf(gl);
            kit.check("negatif", "Operasyon: 'Tedarikci Yonetimi' grubu GIZLI", !all.contains("tedarikci yonetimi"), all);
            kit.check("negatif", "Operasyon: 'Yonetim Paneli' grubu GIZLI", !all.contains("yonetim paneli"), all);
            kit.check("negatif", "Operasyon: 'Ana Sayfa' ve 'Hesap Ayarlari' gorunur", all.contains("ana sayfa") && all.contains("hesap ayarlari"), all);
            expandGroup("ana sayfa");
            String items = groupItems("ana sayfa");
            kit.note("Operasyon Ana Sayfa ogeleri: " + items);
            kit.check("negatif", "Operasyon: 'Ihaleler' YOK (4460 yok), 'Fatura Yukleme Talepleri' YOK (4131 yok)", !items.contains("ihaleler") && !items.contains("fatura yukleme talepleri"), items);
        });
    }

    @When("[623x] alici {string} olarak GIT yapilir ve eski kabuk dogrulanir")
    public void gitEski(String who) throws Exception {
        stepB("Admin > Kullanicilar > Alici > ID filtre > GIT > Evet (" + who + ", eski kabuk)", true, () -> {
            gitAs(who);
            kit.check("eski", "Eski kabuk (Dasein sidebar/Navbar YOK) [" + who + "]", !isNewShell(), "kabuk=" + shellName());
        });
    }

    @When("[623x] eski kabukta operasyon kullanicisi gruplari dogrulanir")
    public void eskiOps() throws Exception {
        stepB("Negatif (eski kabuk): Operasyon Kullanicisi (rol 13) ust menu gruplari", true, () -> {
            Object o = kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return String(e.className).indexOf('menu-inline')>=0&&String(e.className).indexOf('logout')<0;}).map(function(e){return fold(e.innerText||e.textContent);}).join(' | ');");
            String all = String.valueOf(o);
            kit.note("ESKI Operasyon ust menu gruplari: " + all);
            kit.note("ESKI Operasyon tum butonlar: " + kit.js(JS_OLD_ALLBTN));
            kit.check("negatif", "ESKI kabuk Operasyon: 'tedarikci yonetimi' grubu GIZLI", !all.contains("tedarikci yonetimi"), all);
            kit.check("negatif", "ESKI kabuk Operasyon: 'yonetim paneli' grubu GIZLI", !all.contains("yonetim paneli"), all);
            kit.check("negatif", "ESKI kabuk Operasyon: 'ana sayfa' ve 'hesap ayarlari' gorunur", all.contains("ana sayfa") && all.contains("hesap ayarlari"), all);
        });
    }

    static final String JS_OLD_ITEMS = "return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return String(e.className).indexOf('menu-button')>=0;})"
            + ".sort(function(a,b){return a.getBoundingClientRect().top-b.getBoundingClientRect().top||a.getBoundingClientRect().left-b.getBoundingClientRect().left;}).map(function(e){return fold(e.innerText||e.textContent);});";
    static final String JS_OLD_ALLBTN = "return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(e){return fold(e.innerText||e.textContent)+'<'+String(e.className).substring(0,28)+'>';}).filter(function(x){return x.indexOf('<')>0;}).join(' | ');";

    @SuppressWarnings("unchecked")
    @When("[623x] eski kabuk menu ogeleri ve butonlar dogrulanir")
    public void eskiMenu() throws Exception {
        final java.util.Map<String, java.util.List<String>> oldItems = new java.util.LinkedHashMap<>();
        final java.util.Map<String, String> oldSig = new java.util.LinkedHashMap<>();
        for (String grp : new String[] {"ana sayfa", "tedarikci yonetimi", "yonetim paneli", "hesap ayarlari"}) {
            final String gname = grp;
            stepB("Eski kabuk: " + grp + " ogeleri ve tiklama", true, () -> {
                if (gname.equals("ana sayfa")) {
                    kit.note("ESKI KABUK ust duzey butonlar (sira,<class>): " + kit.js(JS_OLD_ALLBTN));
                }
                collectButtons("eski:" + gname + ":grup-oncesi");
                String grpJs = "var t=arguments[0];return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.innerText||e.textContent)===t&&String(e.className).indexOf('menu-button')<0;})[0]||null;";
                boolean g = kit.clickElementFromPolled(6, grpJs, gname);
                if (!g) {
                    Object el = kit.js(grpJs, gname);
                    if (el instanceof WebElement) {
                        kit.js("arguments[0].click();return 1;", el);
                        g = true;
                        kit.note("Eski grup '" + gname + "' gercek click engellendi; JS click kullanildi");
                    }
                }
                kit.check("eski", "Eski kabuk ust menude '" + gname + "' grubu var", g, "");
                if (!g) {
                    return;
                }
                ReproKit.sleep(1500);
                waitIdle(15);
                java.util.List<String> items = (java.util.List<String>) kit.js(JS_OLD_ITEMS);
                oldItems.put(gname, items);
                kit.note("ESKI '" + gname + "' ogeleri (" + items.size() + "): " + items);
                kit.note("ESKI '" + gname + "' tum gorunur butonlar: " + kit.js(JS_OLD_ALLBTN));
                collectButtons("eski:" + gname);
                int n = 0;
                for (String it : items) {
                    n++;
                    boolean ok = kit.clickElementFromPolled(10, "var i=arguments[0];var c=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return String(e.className).indexOf('menu-button')>=0&&fold(e.innerText||e.textContent)===i;})[0];if(c)c.scrollIntoView({block:'center'});return c||null;", it);
                    ReproKit.sleep(1500);
                    waitIdle(20);
                    ReproKit.sleep(500);
                    Map<String, Object> nb = navbar();
                    String toast = kit.toasts();
                    String main = mainSnippet();
                    String hdr = String.valueOf(nb.get("gridHdr"));
                    kit.note("ESKI OGE[" + gname + " > " + it + "] grid='" + ReproKit.abbreviate(hdr, 140) + "' toast='" + toast + "' ekran: " + ReproKit.abbreviate(main, 160));
                    kit.check("eski", "[" + gname + " > " + it + "] tiklandi, ekran dolu, hata toast'i yok", ok && main.length() > 25 && !ReproKit.fold(toast).contains("hata") && !ReproKit.fold(toast).contains("beklenmeyen"), "ekran=" + ReproKit.abbreviate(main, 100) + " toast=" + toast);
                    kit.shot("B" + seq + "_eski_" + gname.replace(' ', '_') + "_" + n);
                    oldSig.put(gname + "|" + it, hdr);
                }
            });
        }
        stepB("Eski kabuk <-> yeni kabuk parite (oge listesi + sira + grid basliklari) ve B1 butonlari", true, () -> {
            java.util.Map<String, java.util.List<String>> exp = EXPECT_SUPER;
            for (java.util.Map.Entry<String, java.util.List<String>> e : exp.entrySet()) {
                kit.check("parite", "[" + e.getKey() + "] ESKI kabuk oge listesi+sirasi = beklenen (= yeni kabuk)", e.getValue().equals(oldItems.get(e.getKey())), "eski=" + oldItems.get(e.getKey()) + " beklenen=" + e.getValue());
            }
            java.util.Map<String, String> yeni = new java.util.LinkedHashMap<>();
            try {
                for (String line : java.nio.file.Files.readAllLines(SIG_FILE, java.nio.charset.StandardCharsets.UTF_8)) {
                    int i = line.indexOf('=');
                    if (i > 0) {
                        yeni.put(line.substring(0, i), line.substring(i + 1));
                    }
                }
            } catch (IOException ex) {
                kit.note("yeni sig okunamadi: " + ex);
            }
            for (java.util.Map.Entry<String, String> e : oldSig.entrySet()) {
                String y = yeni.get(e.getKey());
                if (y == null) {
                    kit.note("PARITE[" + e.getKey() + "] yeni kabuk imzasi yok (yeni kosum ayri kosuldu)");
                    continue;
                }
                String ygrid = y.substring(y.indexOf('|') + 1);
                kit.check("parite", "[" + e.getKey() + "] ESKI ve YENI kabuk ayni ekran (grid basliklari)", ReproKit.fold(ygrid).equals(ReproKit.fold(ReproKit.abbreviate(e.getValue(), 160))), "eski='" + ReproKit.abbreviate(e.getValue(), 160) + "' yeni='" + ygrid + "'");
            }
            for (String kw : new String[] {"fatura yukle & sil", "yeni kullanici", "yeni tedarikci"}) {
                final String k = kw;
                boolean any = BUTTONS_SEEN.stream().anyMatch(x -> x.startsWith(k) && x.contains("@eski:"));
                kit.check("B1", "ESKI kabukta '" + kw + "' butonu VAR (parite referansi)", any, any ? "bulundu" : "eski kabukta bile bulunamadi");
            }
        });
    }
}
