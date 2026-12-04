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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * OP#6231/6232/6233 Alici menu siniflari yeni kabuga tasima (commit 039f13281). Parola degerleri kanita yazilmaz.
 * Admin (config) ayari degistirir; alici rolune filtreli impersonation ile gecilir (Selenium yeniden admin login yapabilir).
 */
public class Repro6231StepDefs extends Repro6107Base {

    static final Path DIR = Paths.get("target", "r6231");
    static final List<String> GROUPS = Arrays.asList("ana sayfa", "tedarikci yonetimi", "yonetim paneli");
    static final String N_JS = "function N(e){return fold(e.innerText||e.textContent).replace(/<\\/?br\\/?>/g,' ').replace(/\\s*[!\\u25CF\\u2022]?\\s*\\d*\\s*$/,'').replace(/\\s+/g,' ').trim();}";

    static String prev6231;
    static final Map<String, String[]> BUYERS = new LinkedHashMap<>();

    static {
        BUYERS.put("SUPER", new String[] {"596", "2"});     // ALBC, Super Kullanici (rol 12)
        BUYERS.put("YONETICI", new String[] {"595", "2"});  // ALBC, Yonetici (rol 15)
        BUYERS.put("IMZACI", new String[] {"1724", "44"});  // Cinar Alici, Imzaci (rol 17)
    }

    @Before(value = "@repro-6231", order = 0)
    public void prepare(Scenario sc) throws IOException {
        kit = new ReproKit("R6231",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_6231_20261125"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_6231.md"));
        kit.prepare("6231 " + sc.getName(), sc.getName().contains("KURULUM"));
        seq = Math.max(nextSeq(), 100);
        Files.createDirectories(DIR);
        if (prev6231 == null && Files.exists(DIR.resolve("prev.txt"))) {
            prev6231 = new String(Files.readAllBytes(DIR.resolve("prev.txt")), StandardCharsets.UTF_8);
        }
    }

    @Then("[6231] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_6231_checks_" + LocalDateTime.now().format(STAMP) + ".json"), "");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // ---------------------------------------------------------------- kurulum / temizlik

    @When("[6231] on durum DB'den okunur")
    public void onDurum() throws Exception {
        step("On durum (DB salt-okunur)", false, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            String dbNow = shellDb();
            if (dbNow.contains("BUYER")) {
                kit.warn("kurulum", "DB'de BUYER zaten var (paralel oturum gecici ayari); gercek onceki deger '' kabul edilir (gorev: '' olmali)", "deger='" + dbNow + "'");
                dbNow = "";
            }
            prev6231 = dbNow;
            Files.write(DIR.resolve("prev.txt"), prev6231.getBytes(StandardCharsets.UTF_8));
            kit.note("KAYDEDILEN ONCEKI DEGER NEW_SHELL_USER_TYPES='" + prev6231 + "'");
            kit.progress("ON DEGER NEW_SHELL_USER_TYPES='" + prev6231 + "'");
            kit.check("kurulum", "On deger bos ('') beklenir", prev6231.isEmpty(), "deger='" + prev6231 + "'");
            kit.check("kurulum", "CAPTCHA KAPALI", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
            for (String[] b : BUYERS.values()) {
                kit.dumpRows("buyer " + b[1], kit.db("SELECT id,name,invoiceloadertype,onlydtf,supplierbasedinvoiceuploadrequested FROM buyer WHERE id=?", Long.parseLong(b[1])));
                kit.dumpRows("aktif kullanici rolleri buyer " + b[1], kit.db("SELECT approleid, count(*) AS adet FROM appuser WHERE buyerid=? AND state='ACTIVE' GROUP BY approleid ORDER BY 1", Long.parseLong(b[1])));
            }
            kit.dumpRows("rol yetkileri (menu)", kit.db("SELECT approleid, string_agg(privilege::text, ',' ORDER BY privilege) AS yetkiler FROM approleprivilege WHERE approleid IN (12,13,14,15,17) GROUP BY approleid ORDER BY 1"));
        });
    }

    @When("[6231] Web Ayarlari'nda yeni kabuk tipleri BUYER olarak acilir")
    public void buyerAc() throws Exception {
        step("Web Ayarlari: NEW_SHELL_USER_TYPES BUYER ekle", true, () -> setBuyerShell(true));
    }

    @When("[6231] Web Ayarlari'nda yeni kabuk tipleri onceki degere alinir")
    public void buyerGeri() throws Exception {
        step("Web Ayarlari: NEW_SHELL_USER_TYPES onceki degere geri al", true, () -> {
            String target = prev6231 == null ? "" : prev6231;
            if (shellDb().equals(target)) {
                kit.note("DB zaten onceki degerde: '" + target + "'");
                kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degerde", true, "deger='" + target + "'");
                return;
            }
            setBuyerShell(false);
        });
    }

    private void setBuyerShell(boolean on) throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        waitIdle(15);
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
        kit.note("Alan onceki durum: " + kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.js("arguments[0].scrollIntoView({block:'center'});", box);
        Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
        ReproKit.sleep(900);
        kit.note("Acilan secenekler: " + kit.js("return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');"));
        Object st = kit.js("var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){var t=fold(e.textContent);return t==='buyer'||t==='alici';})[0];"
                + "return it?(it.hasAttribute('selected')||it.getAttribute('aria-selected')==='true'):null;");
        Assert.assertNotNull(st, "BUYER secenegi listede yok");
        if (Boolean.TRUE.equals(st) != on) {
            Assert.assertTrue(kit.clickElementFromPolled(10, "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis)"
                    + ".filter(function(e){var t=fold(e.textContent);return t==='buyer'||t==='alici';});return it.length?it[0]:null;"), "BUYER secenegi tiklanamadi");
            ReproKit.sleep(700);
        }
        kit.js("arguments[0].opened=false;", box);
        ReproKit.sleep(500);
        kit.note("Alan sonraki durum: " + kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        final String target = on ? "" : (prev6231 == null ? "" : prev6231);
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && !(on ? shellDb().contains("BUYER") : target.equals(shellDb()))) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check(on ? "kurulum" : "temizlik", "DB read-back NEW_SHELL_USER_TYPES " + (on ? "BUYER iceriyor" : "= '" + target + "'"),
                on ? shellDb().contains("BUYER") : target.equals(shellDb()), "deger='" + shellDb() + "'");
    }

    @When("[6231] temizlik dogrulanir")
    public void temizlik() throws Exception {
        step("Temizlik dogrulamasi (DB)", true, () -> {
            String target = prev6231 == null ? "" : prev6231;
            kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degere esit", target.equals(shellDb()), "deger='" + shellDb() + "' hedef='" + target + "'");
            kit.check("temizlik", "CAPTCHA_ENABLED CLOSED", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
            kit.check("temizlik", "INVOICE_GIB_VALIDATION_STATE CLOSED", "CLOSED".equals(settingValue("INVOICE_GIB_VALIDATION_STATE")), settingValue("INVOICE_GIB_VALIDATION_STATE"));
            kit.note("Test verisi uretilmedi (test admin kullanilmadi, config admin ile impersonation); DB'ye baska yazma yok.");
        });
    }

    // ---------------------------------------------------------------- envanter

    @When("[6231] {string} alicisi ile {string} kabukta envanter cikarilir ve ogeler tiklanir")
    public void envanter(String buyerKey, String shell) throws Exception {
        final String[] b = BUYERS.get(buyerKey);
        final boolean wantNew = shell.equals("yeni");
        step(buyerKey + " alicisi / " + shell + " kabuk: giris", true, () -> {
            gitById(b[0]);
            ReproKit.sleep(2500);
            waitIdle(20);
            dismissOverlays();
            boolean nowNew = waitFor("var s=document.querySelector('.dasein-sidebar');return !!(s&&vis(s));", 8);
            kit.note("Kabuk gozlemi: yeniKabuk=" + nowNew + " ; beklenen=" + wantNew);
            kit.check(shell, buyerKey + ": " + shell + " kabuk gorunur", nowNew == wantNew, "yeniKabuk=" + nowNew);
            Assert.assertEquals(nowNew, wantNew, "Beklenmeyen kabuk");
            kit.note("Gorunur ust seviye: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,.dasein-sidebar-menu-group__title')).filter(vis).map(function(e){return String(e.className).substring(0,30)+':'+fold(e.textContent).substring(0,30);}).slice(0,40).join(' ; ');"));
            if (wantNew) {
                kit.note("SIDEBAR AGACI: " + kit.js("var s=document.querySelector('.dasein-sidebar');function w(e,d){if(d>6)return '';var c=(typeof e.className==='string'?e.className:'');return '<'+e.tagName.toLowerCase()+' .'+c.substring(0,60)+'>'+Array.from(e.children).slice(0,12).map(function(x){return w(x,d+1);}).join('');}return s?w(s,0).substring(0,3500):'yok';"));
            }
        });
        step(buyerKey + " alicisi / " + shell + " kabuk: envanter + tiklama", true, () -> runInventory(buyerKey, b, wantNew, shell));
    }


    private void gitById(String userId) throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        new com.faturalab.automation.pages.AdminPanelPage(d()).clickSidebarItem("Kullan\u0131c\u0131lar");
        ReproKit.sleep(2500);
        waitIdle(20);
        kit.js("var t=Array.from(document.querySelectorAll('vaadin-button')).filter(function(b){return fold(b.textContent)==='alici';});if(t.length)t[0].click();return t.length;");
        ReproKit.sleep(2500);
        waitIdle(20);
        boolean f = com.faturalab.automation.utils.VaadinGridFilterHelper.applyOnlyValuesWithRetry(d(), "Kullan\u0131c\u0131 ID", java.util.Collections.singletonList(userId), 3);
        kit.check("giris", "Kullanici ID=" + userId + " kolon filtresi uygulandi", f, "");
        Assert.assertTrue(f, "Kullanici ID filtresi uygulanamadi");
        ReproKit.sleep(1500);
        waitIdle(15);
        Object rows = kit.js("return Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return (c.innerText||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;}).slice(0,40).join(' | ');");
        kit.note("Filtreli grid: " + rows);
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
    }

    private void runInventory(String buyerKey, String[] b, boolean wantNew, String shell) throws Exception {
        long buyerId = Long.parseLong(b[1]);
        Map<String, List<String>> observed = new LinkedHashMap<>();
        StringBuilder rec = new StringBuilder();
        List<String> groupsSeen = new ArrayList<>();
        for (String g : GROUPS) {
            boolean clicked = wantNew ? clickNewGroup(g) : clickOldGroup(g);
            if (!clicked && !wantNew && g.equals("ana sayfa")) {
                clicked = true; // eski kabukta Ana Sayfa ogeleri acilista gorunur; ust butona basmadan dogrudan ogelere tiklanir
            }
            if (!clicked) {
                kit.note("Grup bulunamadi/gorunmuyor: " + g);
                continue;
            }
            groupsSeen.add(g);
            ReproKit.sleep(1500);
            waitIdle(15);
            dismissOverlays();
            List<String> items = wantNew ? listNewItems(g) : listOldItems();
            observed.put(g, items);
            kit.note("GRUP '" + g + "' ogeler (" + items.size() + "): " + items);
            int k = 0;
            for (String it : items) {
                k++;
                boolean ok = wantNew ? clickNewItem(g, it) : clickOldItem(it);
                String sig = "";
                String err = "";
                if (ok) {
                    ReproKit.sleep(1200);
                    waitIdle(15);
                    sig = pollSignature();
                    err = toastErr();
                }
                String title = "";
                boolean active = false;
                if (ok) {
                    Object t = kit.js("var n=document.querySelector('.dsn-navbar__title');return n?(n.innerText||n.textContent||'').replace(/\\s+/g,' ').trim():'';");
                    title = t == null ? "" : String.valueOf(t);
                    Object a = wantNew
                            ? kit.js(N_JS + "var i=arguments[0];return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item--active')).filter(vis).some(function(c){return N(c.querySelector('.dasein-sidebar-menu-child-item__title')||c)===i;});", it)
                            : kit.js(N_JS + "var i=arguments[0];return Array.from(document.querySelectorAll('vaadin-button.menu-button.selected')).filter(vis).some(function(c){return N(c)===i;});", it);
                    active = Boolean.TRUE.equals(a);
                }
                kit.note("oge='" + it + "' navbarBaslik='" + title + "' aktif/secili=" + active);
                kit.check(shell, buyerKey + " [" + g + "] '" + it + "' menude aktif/secili isaretlendi", active, "navbarBaslik='" + title + "'");
                kit.shot(buyerKey + "_" + shell + "_" + seq + "_" + abbrev(g) + "_" + String.format("%02d", k));
                kit.check(shell, buyerKey + " [" + g + "] '" + it + "' tiklandi ve ekran acildi", ok && !sig.isEmpty() && err.isEmpty(),
                        "imza=" + sig + (err.isEmpty() ? "" : " HATA-TOAST=" + err));
                rec.append(g).append('\t').append(it).append('\t').append(sig).append('\n');
            }
        }
        Files.write(DIR.resolve("inv_" + shell + "_" + buyerKey + ".txt"), rec.toString().getBytes(StandardCharsets.UTF_8));
        verifyExpected(buyerKey, buyerId, observed, shell);
    }

    private static String userKey(String buyerKey) {
        return BUYERS.get(buyerKey)[0];
    }

    private static String abbrev(String g) {
        return g.startsWith("ana") ? "ana" : g.startsWith("ted") ? "ted" : "yon";
    }

    private String toastErr() {
        String t = ReproKit.fold(kit.toasts());
        return (t.contains("hata") || t.contains("beklenmeyen") || t.contains("error")) ? kit.toasts() : "";
    }

    private boolean clickNewGroup(String g) {
        Object exp = kit.js(N_JS + "var t=arguments[0];var gr=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(vis)"
                + ".filter(function(e){return N(e.querySelector('.dasein-sidebar-menu-group__title')||e)===t;})[0];return gr?gr.classList.contains('dasein-sidebar-menu-group--expanded'):null;", g);
        if (Boolean.TRUE.equals(exp)) {
            return true;
        }
        return kit.clickElementFromPolled(8, N_JS + "var t=arguments[0];var h=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__header')).filter(vis)"
                + ".filter(function(e){return N(e.querySelector('.dasein-sidebar-menu-group__title')||e)===t;})[0];return h||null;", g);
    }

    @SuppressWarnings("unchecked")
    private List<String> listNewItems(String g) {
        Object o = kit.js(N_JS + "var t=arguments[0];var gr=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(vis)"
                + ".filter(function(e){return N(e.querySelector('.dasein-sidebar-menu-group__title')||e)===t;})[0];if(!gr)return [];"
                + "return Array.from(gr.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).map(function(c){return N(c.querySelector('.dasein-sidebar-menu-child-item__title')||c);});", g);
        return o == null ? new ArrayList<>() : (List<String>) o;
    }

    private boolean clickNewItem(String g, String it) {
        return kit.clickElementFromPolled(8, N_JS + "var t=arguments[0],i=arguments[1];var gr=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(vis)"
                + ".filter(function(e){return N(e.querySelector('.dasein-sidebar-menu-group__title')||e)===t;})[0];if(!gr)return null;"
                + "var c=Array.from(gr.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis).filter(function(x){return N(x.querySelector('.dasein-sidebar-menu-child-item__title')||x)===i;})[0];"
                + "if(c)c.scrollIntoView({block:'center'});return c||null;", g, it);
    }

    private boolean clickOldGroup(String g) {
        return kit.clickElementFromPolled(8, N_JS + "var t=arguments[0];var h=Array.from(document.querySelectorAll('vaadin-button')).filter(vis)"
                + ".filter(function(e){return N(e)===t;})[0];return h||null;", g);
    }

    @SuppressWarnings("unchecked")
    private List<String> listOldItems() {
        Object o = kit.js(N_JS + "return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return e.classList.contains('menu-button');})"
                + ".sort(function(a,b){return a.getBoundingClientRect().top-b.getBoundingClientRect().top;}).map(N);");
        return o == null ? new ArrayList<>() : (List<String>) o;
    }

    private boolean clickOldItem(String it) {
        return kit.clickElementFromPolled(8, N_JS + "var i=arguments[0];var c=Array.from(document.querySelectorAll('vaadin-button')).filter(vis)"
                + ".filter(function(e){return e.classList.contains('menu-button')&&N(e)===i;})[0];if(c)c.scrollIntoView({block:'center'});return c||null;", it);
    }

    private static final String SIG_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "var gh=g?Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,16).map(T).filter(function(x){return x.length;}).join('|'):'';"
            + "var lb=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-email-field,vaadin-number-field,vaadin-integer-field,vaadin-combo-box,vaadin-select,vaadin-checkbox,vaadin-radio-group,vaadin-date-picker,vaadin-text-area,vaadin-password-field,vaadin-multi-select-combo-box'))"
            + ".filter(function(f){return vis(f)&&!f.closest('.dasein-sidebar');}).map(function(f){return fold(dl(f)||f.label||T(f)).substring(0,40);}).filter(function(x){return x.length;}).slice(0,8).join('|');"
            + "var hd=Array.from(document.querySelectorAll('h1,h2,h3,h4')).filter(function(f){return vis(f)&&!f.closest('.dasein-sidebar');}).map(function(f){return fold(T(f)).substring(0,40);}).slice(0,3).join('|');"
            + "var lf=[];Array.from(document.querySelectorAll('span,div,label,b,strong,p,td,th')).forEach(function(e){if(e.children.length>0||!vis(e))return;if(e.closest('.dasein-sidebar,vaadin-button,vaadin-notification-card,.dsn-navbar'))return;var x=T(e);if(x.length>=3&&x.length<=40&&lf.indexOf(fold(x))<0)lf.push(fold(x));});"
            + "return (gh?'grid['+fold(gh)+']':'')+(lb?' alan['+lb+']':'')+(!gh&&!lb?' metin['+lf.slice(0,8).join('|')+']':'');";

    private String pollSignature() {
        long end = System.currentTimeMillis() + 12000;
        String last = "";
        while (System.currentTimeMillis() < end) {
            Object o = kit.js(SIG_JS);
            String s = o == null ? "" : String.valueOf(o).trim();
            if (!s.isEmpty() && s.equals(last)) {
                return s;
            }
            last = s;
            ReproKit.sleep(900);
        }
        return last;
    }

    private void dismissOverlays() {
        for (int i = 0; i < 4; i++) {
            String t = overlayText();
            if (t.isEmpty()) {
                return;
            }
            kit.note("Acik dialog (kapatiliyor): " + ReproKit.abbreviate(t, 200));
            boolean done = false;
            for (String lbl : new String[] {"kapat", "sonra", "simdi degil", "atla", "iptal", "hayir", "tamam"}) {
                if (kit.clickElementFrom(OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis);"
                        + "for(var b of bs){if(fold(b.textContent)===arguments[0]&&!b.disabled)return b;}return null;", lbl)) {
                    done = true;
                    break;
                }
            }
            if (!done) {
                return;
            }
            ReproKit.sleep(800);
        }
    }

    // ---------------------------------------------------------------- beklenen liste (kod + DB)

    private void verifyExpected(String buyerKey, long buyerId, Map<String, List<String>> observed, String shell) {
        Map<String, String> bf = kit.db("SELECT invoiceloadertype, onlydtf, supplierbasedinvoiceuploadrequested FROM buyer WHERE id=?", buyerId).get(0);
        String loader = bf.get("invoiceloadertype");
        boolean onlyDtf = bf.get("onlydtf").toLowerCase().startsWith("t");
        boolean supplierBased = bf.get("supplierbasedinvoiceuploadrequested").toLowerCase().startsWith("t");
        String roleId = kit.db("SELECT approleid FROM appuser WHERE id=?", Long.parseLong(userKey(buyerKey))).get(0).get("approleid");
        Set<Integer> p = new HashSet<>();
        for (Map<String, String> pr : kit.db("SELECT privilege FROM approleprivilege WHERE approleid=?", Long.parseLong(roleId))) {
            p.add(Integer.parseInt(pr.get("privilege")));
        }
        Map<String, List<String>> exp = expected(p, loader, onlyDtf, supplierBased);
        Map<String, List<String>> obs = new LinkedHashMap<>();
        observed.forEach((k, v) -> obs.put(k, new ArrayList<>(v)));
        if ("BUYER".equals(loader)) { // 'Onay Bekleyenler' yalniz bekleyen kayit varsa gorunur (veri kosuluna bagli)
            exp.values().forEach(l -> l.remove("onay bekleyenler"));
            obs.values().forEach(l -> l.remove("onay bekleyenler"));
        }
        exp.values().removeIf(List::isEmpty);
        obs.values().removeIf(List::isEmpty);
        String best = exp.equals(obs) ? roleId : null;
        List<String> allMismatch = new ArrayList<>();
        allMismatch.add("rol " + roleId + " beklenen=" + exp + " gozlenen=" + obs);
        kit.note("Beklenen-liste karsilastirmasi (kod kosullari + DB yetkisi): alici=" + buyerKey + " loader=" + loader + " onlyDtf=" + onlyDtf + " tedarikciTabanli=" + supplierBased
                + (best != null ? " -> uyumlu rol " + best : " -> UYUMSUZ: " + allMismatch));
        kit.check(shell, buyerKey + ": gozlenen menu (metin+sira+gizlenme) kodun beklentisiyle bir rol icin birebir ayni",
                best != null, best != null ? "uyumlu rol=" + best : String.valueOf(allMismatch));
        Set<String> legacyGone = new HashSet<>(Arrays.asList("fatura yukle & sil", "yeni tedarikci", "yeni kullanici"));
        boolean leak = false;
        for (List<String> l : observed.values()) {
            for (String s : l) {
                leak |= legacyGone.contains(s);
            }
        }
        kit.check(shell, buyerKey + ": aksiyon butonlari menu ogesi olarak listelenmedi", !leak, "");
    }

    private static Map<String, List<String>> expected(Set<Integer> p, String loader, boolean onlyDtf, boolean supplierBased) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        List<String> d = new ArrayList<>();
        if (p.contains(4131)) { d.add("fatura yukleme talepleri"); }
        if (p.contains(4133) && supplierBased) { d.add("tedarikci yukleme talepleri"); }
        if (p.contains(4410)) { d.add("onay bekleyenler"); }
        if (p.contains(4420)) { d.add("onaylananlar"); }
        if (p.contains(4450)) { d.add("iskonto edebileceklerim"); }
        if (p.contains(4430)) { d.add("iskonto surecindekiler"); }
        if (p.contains(4440)) {
            d.add("iskonto ettiklerim");
            d.add("iskonto edilenler");
            if (p.contains(4460)) { d.add("ihaleler"); }
        }
        m.put("ana sayfa", d);
        boolean panel = p.contains(4100);
        List<String> s = new ArrayList<>();
        if (panel) {
            if (p.contains(4300)) { s.add("tedarikciler"); }
            if (p.contains(4603) || p.contains(4602)) { s.add("tedarikci gruplari"); }
            if (p.contains(4502) || p.contains(4501)) { s.add("kriter tablolari"); }
            if (p.contains(4340)) { s.add("cari hesap"); s.add("bakiyeler"); }
            if (p.contains(4320) && !onlyDtf) { s.add("finansal kurumlar"); }
            if ((p.contains(4709) || p.contains(4710)) && !onlyDtf) { s.add("finansal kurum gruplari"); }
            if (p.contains(4322)) { s.add("fiyat ve limit gecmisi"); }
            if (p.contains(4320)) { s.add("ayarlar"); }
        }
        m.put("tedarikci yonetimi", s);
        List<String> a = new ArrayList<>();
        if (panel) {
            if (p.contains(4110)) { a.add("sirket bilgileri"); a.add("entegrasyon ayarlari"); }
            if (p.contains(4120)) { a.add("kullanicilar"); }
            if (p.contains(4221)) { a.add("onay talepleri"); }
            if (p.contains(4130)) { a.add("bildirimler"); }
            if (p.contains(4163)) { a.add("sozlesmeler"); }
            if (p.contains(4140)) { a.add("firma engelle"); }
            if (p.contains(4220)) { a.add("referans onayi"); }
            if (p.contains(4607)) { a.add("tatiller"); }
        }
        m.put("yonetim paneli", a);
        return m;
    }

    // ---------------------------------------------------------------- eski/yeni karsilastirma

    @When("[6231] eski ve yeni kabuk envanterleri karsilastirilir")
    public void karsilastir() throws Exception {
        step("Eski <-> yeni kabuk karsilastirma", false, () -> {
            for (String bk : BUYERS.keySet()) {
                Path pn = DIR.resolve("inv_yeni_" + bk + ".txt");
                Path po = DIR.resolve("inv_eski_" + bk + ".txt");
                kit.check("karsilastirma", bk + ": iki envanter dosyasi var", Files.exists(pn) && Files.exists(po), "");
                if (!Files.exists(pn) || !Files.exists(po)) {
                    continue;
                }
                List<String> ln = Files.readAllLines(pn, StandardCharsets.UTF_8);
                List<String> lo = Files.readAllLines(po, StandardCharsets.UTF_8);
                List<String> kn = new ArrayList<>();
                List<String> ko = new ArrayList<>();
                for (String l : ln) { kn.add(l.substring(0, l.lastIndexOf('\t'))); }
                for (String l : lo) { ko.add(l.substring(0, l.lastIndexOf('\t'))); }
                kit.note(bk + " YENI : " + kn);
                kit.note(bk + " ESKI : " + ko);
                kit.check("karsilastirma", bk + ": grup/oge metin+sira birebir (" + kn.size() + " vs " + ko.size() + ")", kn.equals(ko), kn.equals(ko) ? "" : "yeni=" + kn + " eski=" + ko);
                for (int i = 0; i < Math.min(ln.size(), lo.size()); i++) {
                    String sn = ln.get(i).substring(ln.get(i).lastIndexOf('\t') + 1);
                    String so = lo.get(i).substring(lo.get(i).lastIndexOf('\t') + 1);
                    boolean same = sn.equals(so);
                    double ov = 1.0;
                    if (!same) {
                        Set<String> ta = new HashSet<>(Arrays.asList(sn.replaceAll("^[a-z]+\\[|\\]$", "").split("[|\\[\\] ]+")));
                        Set<String> tc = new HashSet<>(Arrays.asList(so.replaceAll("^[a-z]+\\[|\\]$", "").split("[|\\[\\] ]+")));
                        Set<String> inter = new HashSet<>(ta);
                        inter.retainAll(tc);
                        ov = Math.min(ta.size(), tc.size()) == 0 ? 0 : (double) inter.size() / Math.min(ta.size(), tc.size());
                        same = ov >= 0.5;
                    }
                    kit.check("karsilastirma", bk + ": '" + ko.get(i).replace('\t', '/') + "' ayni ekran imzasi", same, String.format("ortusme=%.0f%% ", ov * 100) + "yeni=" + sn + " | eski=" + so);
                }
            }
        });
    }
}
