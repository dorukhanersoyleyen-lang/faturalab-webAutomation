package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.driver.DriverManager;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** OP#6107 testi: ortak yardimcilar (anotasyon yok; adimlar Repro6107StepDefs'te). */
abstract class Repro6107Base {

    static final String RUN_DATE = "20261125";
    static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    static final String WEB_APP = "C:\\Users\\dorukhane\\Desktop\\web-application";
    static final long TEMPLATE_ADMIN_ID = 1412L;
    static final String PGP_OPT = "compress-algo=1, cipher-algo=aes256";
    static final String SHELL_LABEL = "yeni menu tasarimi (dasein v2) - kullanici tipleri";
    static final String MISSION = "QA 6107 Test Admin";
    static final int WAIT_S = 25;
    static final Path STATE = Paths.get("target", "r6107_state.properties");

    static long userId;
    static String email;
    static String ownPassword;
    static String stamp;
    static String prevShell;
    static String secretKey;

    ReproKit kit;
    int seq;

    int nextSeq() {
        int max = 0;
        java.io.File[] fs = kit.shotDir.toFile().listFiles((d, n) -> n.matches("adim_\\d+\\.png"));
        if (fs != null) {
            for (java.io.File f : fs) {
                max = Math.max(max, Integer.parseInt(f.getName().replaceAll("\\D", "")));
            }
        }
        return max;
    }

    void loadState() {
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
            prevShell = p.getProperty("prevShell");
        } catch (Exception e) {
            kit.progress("state okunamadi: " + e.getMessage());
        }
    }

    void saveState() {
        try {
            Files.createDirectories(STATE.getParent());
            Properties p = new Properties();
            p.setProperty("userId", String.valueOf(userId));
            p.setProperty("email", email == null ? "" : email);
            p.setProperty("stamp", stamp == null ? "" : stamp);
            p.setProperty("prevShell", prevShell == null ? "" : prevShell);
            if (ownPassword != null) {
                p.setProperty("ownPassword", ownPassword);
            }
            try (OutputStream out = Files.newOutputStream(STATE)) {
                p.store(out, "6107 test admin durumu (target/ git disi)");
            }
        } catch (Exception e) {
            kit.progress("state yazilamadi: " + e.getMessage());
        }
    }

    void step(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = String.valueOf(++seq);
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

    WebDriver d() {
        return DriverManager.getDriver();
    }

    String baseUrl() {
        String b = ConfigReader.getProperty("base.url");
        return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
    }

    String password() {
        return ownPassword != null ? ownPassword : ConfigReader.getProperty("admin.password");
    }

    static Connection wconn() throws Exception {
        return java.sql.DriverManager.getConnection(ConfigReader.getProperty("loadtest.db.url"),
                ConfigReader.getProperty("loadtest.db.user"), ConfigReader.getProperty("loadtest.db.password"));
    }

    static String secret() throws Exception {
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

    String settingValue(String key) {
        List<Map<String, String>> r = kit.db("SELECT value FROM appsettings WHERE key=?", key);
        return r.isEmpty() || r.get(0).get("value") == null ? "" : r.get(0).get("value");
    }

    String shellDb() {
        return settingValue("NEW_SHELL_USER_TYPES");
    }

    // ---- giris / kabuk ----

    boolean isNewShell() {
        return Boolean.TRUE.equals(kit.js("var s=document.querySelector('.dasein-sidebar');var n=document.querySelector('.dsn-navbar');return !!(s&&vis(s)&&n&&vis(n));"));
    }

    void freshLoginPage() {
        try {
            d().manage().deleteAllCookies();
        } catch (RuntimeException ignored) {
            // oturum yoksa sorun degil
        }
        d().get(baseUrl());
        Assert.assertTrue(waitBody("beni hatirla", WAIT_S), "Giris ekrani yuklenmedi");
    }

    void logoutToLogin() {
        try {
            d().get(baseUrl() + "/logout");
        } catch (RuntimeException ignored) {
            // cerez temizligi oturumu dusurur
        }
        freshLoginPage();
    }

    void loginForm(String mail, String pwd) {
        Object em = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Object pw = kit.js("return Array.from(document.querySelectorAll('input[type=password]')).filter(vis)[0]||null;");
        Assert.assertTrue(em instanceof WebElement && pw instanceof WebElement, "Giris alanlari bulunamadi");
        setValue((WebElement) em, mail);
        setValue((WebElement) pw, pwd);
        Assert.assertTrue(clickButton("giris yap"), "'Giris Yap' tiklanamadi");
    }

    String tryLogin(String mail, String pwd) {
        logoutToLogin();
        loginForm(mail, pwd);
        long end = System.currentTimeMillis() + 40000;
        while (System.currentTimeMillis() < end) {
            if (waitHome(1)) {
                return "HOME";
            }
            String t = kit.toasts();
            if (!t.isEmpty() && !ReproKit.fold(t).contains("giris basarili")) {
                return "RED:" + t;
            }
            ReproKit.sleep(500);
        }
        return "RED:(zaman asimi) toast=" + kit.toasts();
    }

    boolean waitHome(int seconds) {
        return waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('beni hatirla')<0&&(t.indexOf('yonetim paneli')>=0||t.indexOf('hesap ayarlari')>=0||t.indexOf('raporlar')>=0);", seconds);
    }

    String loginAndShell() throws Exception {
        Assert.assertTrue(userId > 0, "test admin yok; once @r6107-kurulum");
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
        waitIdle(15);
        return r;
    }

    void resetPasswordViaFlow() throws Exception {
        freshLoginPage();
        Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Sifremi unuttum' bulunamadi");
        Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Sifremi unuttum ekranina gecilmedi");
        WebElement in = firstTextInput();
        in.click();
        in.sendKeys(email);
        Assert.assertTrue(clickButton("sifreyi yenile"), "'Sifreyi Yenile' tiklanamadi");
        kit.note("Sifremi unuttum toast: " + kit.pollToast("e-posta", 12));
        long end = System.currentTimeMillis() + 25000;
        List<Map<String, String>> k = kit.db("SELECT key FROM validationkey WHERE userid=? AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1", userId);
        while (k.isEmpty() && System.currentTimeMillis() < end) {
            ReproKit.sleep(1000);
            k = kit.db("SELECT key FROM validationkey WHERE userid=? AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1", userId);
        }
        Assert.assertFalse(k.isEmpty(), "Aktif sifirlama anahtari DB'de yok");
        d().manage().deleteAllCookies();
        d().get(baseUrl() + "/?" + Base64.getEncoder().encodeToString(("changepassword/" + email + "/" + k.get(0).get("key")).getBytes(StandardCharsets.UTF_8)));
        Assert.assertTrue(waitBody("sifreyi sifirla", WAIT_S), "Sifre sifirlama ekrani acilmadi");
        String np = "S6107!" + stamp.substring(6) + "aZ";
        fillExact("sifre", np);
        fillExact("sifre tekrar", np);
        clickButton("sifreyi sifirla");
        kit.note("sifirlama toast: " + kit.pollToast("degistirildi", 12));
        ownPassword = np;
        saveState();
    }

    // ---- genel JS yardimcilari ----

    boolean waitIdle(int seconds) {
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

    boolean waitFor(String boolScript, int seconds, Object... args) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (Boolean.TRUE.equals(kit.js(boolScript, args))) {
                return true;
            }
            ReproKit.sleep(400);
        }
        return false;
    }

    boolean waitBody(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf(arguments[0])>=0;", seconds, foldNeedle);
    }

    boolean waitBodyGone(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf(arguments[0])<0;", seconds, foldNeedle);
    }

    boolean clickText(String exactFold) {
        return kit.clickElementFromPolled(15, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    boolean clickAnyText(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,button,a,span,div')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&e.children.length===0;});return all.length?all[0]:null;", exactFold);
    }

    boolean clickButton(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&!e.disabled;});if(!b.length)return null;b[b.length-1].scrollIntoView({block:'center'});return b[b.length-1];", exactFold);
    }

    boolean clickSidebar(String exactFold) {
        return kit.clickElementFromPolled(12, "var t=arguments[0];var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis)"
                + ".filter(function(e){return fold(e.innerText||e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    static final String OV = "var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis);var o=ov.length?ov[ov.length-1]:null;";

    String overlayText() {
        Object o = kit.js(OV + "return o?(o.textContent||'').replace(/\\s+/g,' ').trim():'';");
        return o == null ? "" : String.valueOf(o);
    }

    String confirmClick(String btnFold) {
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

    WebElement firstTextInput() {
        Object o = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Assert.assertNotNull(o, "Metin alani bulunamadi");
        return (WebElement) o;
    }

    void fillExact(String labelFold, String value) {
        Object o = kit.js("var L=arguments[0];function lab(f){var s=dl(f)||f.getAttribute('placeholder')||'';return fold(s).replace(/\\s*\\(zorunlu\\)$/,'').replace(/\\*$/,'').trim();}"
                + "var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field')).filter(vis);"
                + "var f=fs.filter(function(x){return lab(x)===L;})[0];if(!f)return null;return f.inputElement||f.querySelector('input,textarea');", labelFold);
        Assert.assertTrue(o instanceof WebElement, "Alan bulunamadi: " + labelFold);
        setValue((WebElement) o, value);
    }

    void setValue(WebElement in, String value) {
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
                if (got.equals(value)) {
                    in.sendKeys(Keys.TAB);
                    return;
                }
            } catch (org.openqa.selenium.WebDriverException e) {
                // toast/overlay engeli olabilir; tekrar
            }
            ReproKit.sleep(2500);
        }
        kit.js("var i=arguments[0];i.scrollIntoView({block:'center'});i.focus();i.select&&i.select();return 1;", in);
        Actions a = new Actions(d());
        a.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE).perform();
        if (!value.isEmpty()) {
            a.sendKeys(value).perform();
        }
        a.sendKeys(Keys.TAB).perform();
    }

    // ---- Navbar gozlemi ----

    static final String JS_NAVBAR = "var o={};var n=document.querySelector('.dsn-navbar');o.exists=!!n;"
            + "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "if(n){var t=n.querySelector('.dsn-navbar__title');o.title=t?T(t):'';"
            + "o.tabs=Array.from(n.querySelectorAll('.dsn-tabbar__item')).filter(vis).map(function(e){return T(e)+(e.classList.contains('dsn-tabbar__item--selected')?'(SECILI)':'');});"
            + "var tbr=n.querySelector('.dsn-navbar__tabbar-row');o.tabbarRow=!!(tbr&&vis(tbr));"
            + "var ar=n.querySelector('.dsn-navbar__action-row');o.actionRow=ar&&vis(ar)?T(ar):'';"
            + "o.searchBtns=Array.from(n.querySelectorAll('.dsn-navbar__search-row .dsn-navbar-pill-btn')).filter(vis).map(T);"
            + "o.tags=Array.from(n.querySelectorAll('.dsn-navbar-tag')).filter(vis).map(T);"
            + "var ca=n.querySelector('.dsn-navbar__clear-all');o.clearAll=!!(ca&&vis(ca));"
            + "var tr=n.querySelector('.dsn-navbar__tags-row');o.tagsRow=!!(tr&&vis(tr));"
            + "var ti=n.querySelector('.dsn-navbar__tag-info');o.tagInfo=!!(ti&&vis(ti));"
            + "var cr=n.querySelector('.dsn-navbar__cards-row');o.cardsRow=!!(cr&&vis(cr));"
            + "o.headerBtns=Array.from(n.querySelectorAll('.dsn-navbar__title-btn-group vaadin-button,.dsn-navbar__title-btn-group button')).filter(vis).map(T);}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "o.gridHdr=g?Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,14).map(T).filter(function(x){return x.length;}).join(' | '):'';"
            + "o.gridCount=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"
            + "return o;";

    @SuppressWarnings("unchecked")
    Map<String, Object> navbar() {
        return (Map<String, Object>) kit.js(JS_NAVBAR);
    }

    String navbarSummary() {
        Map<String, Object> n = navbar();
        return "title='" + n.get("title") + "' tabs=" + n.get("tabs") + " eylem='" + n.get("actionRow") + "' arama=" + n.get("searchBtns")
                + " etiket=" + n.get("tags") + " tumunuTemizle=" + n.get("clearAll") + " kartlar=" + n.get("cardsRow")
                + " baslikBtn=" + n.get("headerBtns");
    }

    Map<String, Object> noteNavbar(String label) {
        Map<String, Object> n = navbar();
        kit.note("NAVBAR[" + label + "] " + navbarSummary());
        kit.note("NAVBAR[" + label + "] grid basliklari: " + n.get("gridHdr") + " | gorunur grid=" + n.get("gridCount"));
        return n;
    }

    boolean openRaporlarNew() {
        boolean ok = clickSidebar("raporlar");
        if (!ok) {
            kit.note("Sidebar ogeleri: " + kit.js("return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim().substring(0,40);}).join(' | ');"));
        }
        ReproKit.sleep(2500);
        waitIdle(25);
        return ok;
    }

    void setShell(String want) throws Exception {
        com.faturalab.automation.context.RoleSessionManager.clearSession(com.faturalab.automation.context.RoleSessionManager.Role.ADMIN);
        com.faturalab.automation.context.RoleSessionManager.loginAs(d(), com.faturalab.automation.context.RoleSessionManager.Role.ADMIN,
                ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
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
        String before = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili ['+(c.selectedItems||[]).map(function(x){return typeof x==='string'?x:JSON.stringify(x);}).join(',')+'] | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.note("Alan onceki durum: " + before);
        boolean selected = before.toUpperCase().contains("ADMIN");
        boolean wantAdmin = want.toUpperCase().contains("ADMIN");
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
        String after = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili ['+(c.selectedItems||[]).map(function(x){return typeof x==='string'?x:JSON.stringify(x);}).join(',')+'] | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.note("Alan sonraki durum: " + after);
        kit.check("kurulum", "Alan secimi '" + want + "'", wantAdmin == after.toUpperCase().contains("ADMIN"), after);
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && wantAdmin != shellDb().toUpperCase().contains("ADMIN")) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES ADMIN " + (wantAdmin ? "var" : "yok"), wantAdmin == shellDb().toUpperCase().contains("ADMIN"), "deger='" + shellDb() + "'");
    }
}
