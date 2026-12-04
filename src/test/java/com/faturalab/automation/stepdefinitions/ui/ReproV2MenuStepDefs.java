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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * V2 menu tasima task'lari (#6234, #6285-#6288, #6355-#6357; commit 039f13281) icin genel menu paritesi testi.
 * Task no, senaryo etiketinden (@repro-NNNN) alinir. Beklenen oge listesi feature'daki kural blogundan hesaplanir:
 * her satir "oge metni (fold) ; kosul". Kosul: "*" her zaman, "4430|4440" yetkilerden biri, "4100&4110" hepsi,
 * "sql:SELECT ... WHERE u.id=?" (kullanici id parametreli, true/false doner), "~" veri kosullu (karsilastirma disi).
 * "grup ; kosul" satiri grubun kendi gorunme kosuludur. Parola kanita yazilmaz.
 */
public class ReproV2MenuStepDefs extends Repro6107Base {

    static final String TODAY = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
    static final String N_JS = "function N(e){return fold(e.innerText||e.textContent).replace(/<\\/?br\\/?>/g,' ').replace(/\\s*[!\\u25CF\\u2022]?\\s*\\d*\\s*$/,'').replace(/\\s+/g,' ').trim();}";
    static final Map<String, String[]> TYPE_OPTIONS = new LinkedHashMap<>();

    static {
        TYPE_OPTIONS.put("BUYER", new String[] {"buyer", "alici"});
        TYPE_OPTIONS.put("COMPANY", new String[] {"company", "ticari isletme", "tedarikci"});
        TYPE_OPTIONS.put("FACTORING", new String[] {"factoring", "finansal kurum"});
        TYPE_OPTIONS.put("ADMIN", new String[] {"admin", "yonetici", "sistem yoneticisi"});
    }

    static String taskId;
    static String prevValue;
    static String currentUser;
    static String currentShell;
    static String expectOverride;
    Path dir;

    @Before(value = "@repro-v2menu", order = 0)
    public void prepare(Scenario sc) throws IOException {
        taskId = sc.getSourceTagNames().stream().filter(t -> t.matches("@repro-\\d+")).map(t -> t.substring(7)).findFirst().orElse("0000");
        kit = new ReproKit("V2M-" + taskId,
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_" + taskId + "_" + TODAY),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_" + taskId + ".md"));
        kit.prepare(taskId + " " + sc.getName(), sc.getName().contains("KURULUM"));
        seq = Math.max(nextSeq(), 100);
        dir = Paths.get("target", "v2m", taskId);
        Files.createDirectories(dir);
        if (prevValue == null && Files.exists(dir.resolve("prev.txt"))) {
            prevValue = new String(Files.readAllBytes(dir.resolve("prev.txt")), StandardCharsets.UTF_8);
        }
    }

    @Then("[v2m] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_" + taskId + "_checks_" + LocalDateTime.now().format(STAMP) + ".json"), "");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // ---------------------------------------------------------------- kurulum / temizlik

    @When("[v2m] on durum okunur ve yeni kabuk tipi {string} acilir")
    public void kurulum(String type) throws Exception {
        step("On durum (DB salt-okunur)", true, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            prevValue = shellDb();
            Files.write(dir.resolve("prev.txt"), prevValue.getBytes(StandardCharsets.UTF_8));
            kit.progress("ON DEGER NEW_SHELL_USER_TYPES='" + prevValue + "'");
            kit.check("kurulum", "On deger " + type + " icermiyor", !tokens(prevValue).contains(type), "deger='" + prevValue + "'");
            kit.check("kurulum", "CAPTCHA KAPALI", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
        });
        step("Web Ayarlari: NEW_SHELL_USER_TYPES " + type + " ekle", true, () -> setShellType(type, true));
    }

    @When("[v2m] yeni kabuk tipi {string} onceki degere alinir")
    public void geriAl(String type) throws Exception {
        step("Web Ayarlari: NEW_SHELL_USER_TYPES onceki degere geri al", true, () -> {
            String target = prevValue == null ? "" : prevValue;
            if (shellDb().equals(target)) {
                kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degerde", true, "deger='" + target + "'");
                return;
            }
            setShellType(type, false);
        });
    }

    @When("[v2m] temizlik dogrulanir")
    public void temizlik() throws Exception {
        step("Temizlik dogrulamasi (DB)", true, () -> {
            String target = prevValue == null ? "" : prevValue;
            kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degere esit", target.equals(shellDb()), "deger='" + shellDb() + "' hedef='" + target + "'");
            kit.check("temizlik", "CAPTCHA_ENABLED CLOSED", "CLOSED".equals(settingValue("CAPTCHA_ENABLED")), settingValue("CAPTCHA_ENABLED"));
            kit.check("temizlik", "INVOICE_GIB_VALIDATION_STATE CLOSED", "CLOSED".equals(settingValue("INVOICE_GIB_VALIDATION_STATE")), settingValue("INVOICE_GIB_VALIDATION_STATE"));
            kit.note("Test verisi uretilmedi (config admin ile mevcut kullanicilara impersonation); DB'ye ayar disinda yazma yok.");
        });
    }

    private static Set<String> tokens(String v) {
        Set<String> s = new HashSet<>();
        for (String t : (v == null ? "" : v).split("[,;\\s]+")) {
            if (!t.isEmpty()) {
                s.add(t.trim().toUpperCase());
            }
        }
        return s;
    }

    private void adminLogin() throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        try {
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        } catch (RuntimeException e) {
            // Soguk acilista sayfa bos kalip login formu 20 sn'de gelmeyebiliyor (27.11: R6095 ilk senaryo) -> bir kez yeniden dene
            kit.note("Admin login ilk deneme basarisiz, yeniden deneniyor: " + ReproKit.abbreviate(String.valueOf(e.getMessage()), 160));
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            ReproKit.sleep(5000);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        }
        ReproKit.sleep(2000);
        waitIdle(15);
    }

    private void setShellType(String type, boolean on) throws Exception {
        adminLogin();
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
        Object box = kit.js("return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box')).filter(function(x){return fold(x.label)==='" + SHELL_LABEL + "';})[0]||null;");
        Assert.assertTrue(box instanceof WebElement, "'Yeni Menu Tasarimi - Kullanici Tipleri' alani bulunamadi");
        kit.note("Alan onceki durum: " + kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.js("arguments[0].scrollIntoView({block:'center'});", box);
        Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
        ReproKit.sleep(900);
        kit.note("Acilan secenekler: " + kit.js("return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');"));
        String names = "['" + String.join("','", TYPE_OPTIONS.get(type)) + "']";
        String pick = "var ns=" + names + ";var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){return ns.indexOf(fold(e.textContent))>=0;});";
        Object st = kit.js(pick + "return it.length?(it[0].hasAttribute('selected')||it[0].getAttribute('aria-selected')==='true'):null;");
        Assert.assertNotNull(st, type + " secenegi listede yok");
        if (Boolean.TRUE.equals(st) != on) {
            Assert.assertTrue(kit.clickElementFromPolled(10, pick + "return it.length?it[0]:null;"), type + " secenegi tiklanamadi");
            ReproKit.sleep(700);
        }
        kit.js("arguments[0].opened=false;", box);
        ReproKit.sleep(500);
        kit.note("Alan sonraki durum: " + kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
        kit.shot("ayar_" + type + "_" + (on ? "ac" : "kapat"));
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        final String target = expectOverride != null ? expectOverride : (prevValue == null ? "" : prevValue);
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && !(on ? tokens(shellDb()).contains(type) : target.equals(shellDb()))) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check(on ? "kurulum" : "temizlik", "DB read-back NEW_SHELL_USER_TYPES " + (on ? type + " iceriyor" : "= '" + target + "'"),
                on ? tokens(shellDb()).contains(type) : target.equals(shellDb()), "deger='" + shellDb() + "'");
    }

    // ---------------------------------------------------------------- giris

    @When("[v2m] {string} sekmesinden {string} kullanicisi {string} kabukta acilir")
    public void giris(String tabFold, String userId, String shell) throws Exception {
        final boolean wantNew = shell.equals("yeni");
        currentUser = userId;
        currentShell = shell;
        step("Kullanici " + userId + " / " + shell + " kabuk: GIT", true, () -> {
            kit.dumpRows("kullanici " + userId, kit.db("SELECT u.id,u.approleid,r.name AS rol,u.buyerid,u.companyid,u.factoringid,u.state FROM appuser u JOIN approle r ON r.id=u.approleid WHERE u.id=?", Long.parseLong(userId)));
            gitById(tabFold, userId);
            ReproKit.sleep(2500);
            waitIdle(20);
            dismissOverlays();
            boolean nowNew = waitFor("var s=document.querySelector('.dasein-sidebar');return !!(s&&vis(s));", 8);
            kit.check(shell, userId + ": " + shell + " kabuk gorunur", nowNew == wantNew, "yeniKabuk=" + nowNew);
            Assert.assertEquals(nowNew, wantNew, "Beklenmeyen kabuk");
            kit.note("Gorunur gruplar/ust butonlar: " + kit.js(wantNew
                    ? N_JS + "return Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__title')).filter(vis).map(N).join(' ; ');"
                    : N_JS + "return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return !e.classList.contains('menu-button');}).map(N).filter(function(x){return x.length&&x.length<40;}).join(' ; ');"));
        });
    }

    private void gitById(String tabFold, String userId) throws Exception {
        adminLogin();
        if (isNewShell()) {
            // ADMIN de yeni kabuktaysa (NEW_SHELL_USER_TYPES=ADMIN,...) Kullanicilar sidebar ogesidir
            if (!clickSidebar("kullanicilar")) {
                clickSidebar("ana sayfa");
                ReproKit.sleep(1000);
                Assert.assertTrue(clickSidebar("kullanicilar"), "Yeni kabuk admin: Kullanicilar bulunamadi");
            }
        } else {
            new com.faturalab.automation.pages.AdminPanelPage(d()).clickSidebarItem("Kullanıcılar");
        }
        ReproKit.sleep(2500);
        waitIdle(20);
        kit.note("Kullanicilar sekmeleri: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab')).filter(vis).map(function(b){return fold(b.textContent);}).filter(function(x){return x.length&&x.length<30;}).slice(0,30).join(' ; ');"));
        Object n = kit.js("var a=arguments[0];var t=Array.from(document.querySelectorAll('vaadin-button,vaadin-tab')).filter(vis).filter(function(b){return fold(b.textContent)===a;});if(t.length)t[0].click();return t.length;", tabFold);
        kit.check("giris", "Kullanicilar '" + tabFold + "' sekmesi bulundu", n instanceof Number && ((Number) n).intValue() > 0, String.valueOf(n));
        ReproKit.sleep(2500);
        waitIdle(20);
        boolean f = com.faturalab.automation.utils.VaadinGridFilterHelper.applyOnlyValuesWithRetry(d(), "Kullanıcı ID", java.util.Collections.singletonList(userId), 3);
        kit.check("giris", "Kullanici ID=" + userId + " kolon filtresi uygulandi", f, "");
        Assert.assertTrue(f, "Kullanici ID filtresi uygulanamadi");
        ReproKit.sleep(1500);
        waitIdle(15);
        kit.note("Filtreli grid: " + kit.js("return Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return (c.innerText||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;}).slice(0,40).join(' | ');"));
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
        // Ana Sayfa grubu bos olan kullanicida (orn. FK rol 7) yeni kabukta "Ana Sayfa" metni hic olmaz; kullanici kabugu "Guvenli Cikis" ile anlasilir
        Assert.assertTrue(waitFor("var t=fold(document.body.innerText);return t.indexOf('yeni admin ekle')<0&&(t.indexOf('ana sayfa')>=0||t.indexOf('guvenli cikis')>=0);", 40), "GIT sonrasi kullanici kabugu gelmedi");
    }

    // ---------------------------------------------------------------- envanter

    @When("[v2m] {string} grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:")
    public void envanter(String group, String rules) throws Exception {
        final boolean wantNew = "yeni".equals(currentShell);
        final String user = currentUser;
        step(user + " / " + currentShell + " kabuk / grup '" + group + "': envanter + tiklama", true, () -> {
            Map<String, String> itemRules = new LinkedHashMap<>();
            String groupRule = "*";
            for (String line : rules.split("\\r?\\n")) {
                String l = line.trim();
                if (l.isEmpty() || l.startsWith("#")) {
                    continue;
                }
                int i = l.indexOf(';');
                String k = ReproKit.fold(l.substring(0, i).trim());
                String c = l.substring(i + 1).trim();
                if (k.equals("grup")) {
                    groupRule = c;
                } else {
                    itemRules.put(k, c);
                }
            }
            Set<Integer> priv = privileges(user);
            boolean groupExpected = eval(groupRule, priv, user);
            boolean clicked = wantNew ? clickNewGroup(group) : clickOldGroup(group);
            // Ust buton zaten secili (acilis grubu) ise tiklanamaz; Ana Sayfa disinda butonun gorunur olmasi da sart
            if (!clicked && !wantNew && (slug(group).equals("ana_sayfa") || oldTopButtonVisible(group))) {
                // eski kabukta Ana Sayfa ogeleri acilis ekraninda zaten gorunur; ust buton locator'i calismazsa ogelerden dogrulanir.
                // MainView.clickFirstItem() tum gruplardaki ilk menu ogesini acar: Ana Sayfa ogesi olmayan kullanicida acilis ekrani
                // baska grubun (orn. Yonetim Paneli) ogeleridir. Bu yuzden yalniz bu grubun kural listesindeki ogeler sayilir.
                List<String> opening = listOldItems();
                List<String> own = new ArrayList<>();
                for (String it : opening) {
                    if (itemRules.containsKey(it)) {
                        own.add(it);
                    }
                }
                clicked = !own.isEmpty();
                kit.note("Eski kabuk '" + group + "' ust butonu tiklanamadi; acilis ekranindaki oge sayisi=" + opening.size()
                        + " ; bunlardan bu grubun kural listesinde olan=" + own.size() + " ; acilis ogeleri=" + opening);
            }
            kit.note("Grup '" + group + "' kosul=" + groupRule + " beklenen gorunur=" + groupExpected + " ; tiklandi/var=" + clicked);
            kit.check(currentShell, user + " ['" + group + "'] grup gorunurlugu beklenenle ayni", clicked == groupExpected, "beklenen=" + groupExpected + " gozlenen=" + clicked);
            if (!clicked) {
                kit.shot(currentShell + "_" + user + "_" + slug(group) + "_yok");
                return;
            }
            ReproKit.sleep(1500);
            waitIdle(15);
            dismissOverlays();
            List<String> items = wantNew ? listNewItems(group) : listOldItems();
            kit.note("GRUP '" + group + "' ogeler (" + items.size() + "): " + items);
            StringBuilder rec = new StringBuilder();
            int k = 0;
            for (String it : items) {
                k++;
                boolean ok = wantNew ? clickNewItem(group, it) : clickOldItem(it);
                String sig = "";
                String err = "";
                boolean active = false;
                String title = "";
                if (ok) {
                    ReproKit.sleep(1200);
                    waitIdle(15);
                    sig = pollSignature();
                    err = toastErr();
                    Object t = kit.js("var n=document.querySelector('.dsn-navbar__title');return n?(n.innerText||n.textContent||'').replace(/\\s+/g,' ').trim():'';");
                    title = t == null ? "" : String.valueOf(t);
                    Object a = wantNew
                            ? kit.js(N_JS + "var i=arguments[0];return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item--active')).filter(vis).some(function(c){return N(c.querySelector('.dasein-sidebar-menu-child-item__title')||c)===i;});", it)
                            : kit.js(N_JS + "var i=arguments[0];return Array.from(document.querySelectorAll('vaadin-button.menu-button.selected')).filter(vis).some(function(c){return N(c)===i;});", it);
                    active = Boolean.TRUE.equals(a);
                }
                kit.note("oge='" + it + "' navbarBaslik='" + title + "' aktif=" + active + " imza=" + sig);
                kit.shot(currentShell + "_" + user + "_" + slug(group) + "_" + String.format("%02d", k));
                kit.check(currentShell, user + " [" + group + "] '" + it + "' menude aktif/secili", active, "navbarBaslik='" + title + "'");
                kit.check(currentShell, user + " [" + group + "] '" + it + "' tiklandi, ekran acildi, hata toast'i yok", ok && !sig.isEmpty() && err.isEmpty(),
                        "imza=" + sig + (err.isEmpty() ? "" : " HATA-TOAST=" + err));
                rec.append(it).append('\t').append(sig).append('\n');
            }
            Files.write(dir.resolve("inv_" + currentShell + "_" + user + "_" + slug(group) + ".txt"), rec.toString().getBytes(StandardCharsets.UTF_8));
            List<String> exp = new ArrayList<>();
            List<String> obs = new ArrayList<>(items);
            for (Map.Entry<String, String> e : itemRules.entrySet()) {
                if (e.getValue().equals("~")) {
                    obs.remove(e.getKey());
                } else if (eval(e.getValue(), priv, user)) {
                    exp.add(e.getKey());
                }
            }
            kit.check(currentShell, user + " ['" + group + "'] ogeler (metin+sira+gizlenme) kodun beklentisiyle birebir", exp.equals(obs), "beklenen=" + exp + " gozlenen=" + obs);
        });
    }

    private Set<Integer> privileges(String user) {
        String roleId = kit.db("SELECT approleid FROM appuser WHERE id=?", Long.parseLong(user)).get(0).get("approleid");
        Set<Integer> p = new HashSet<>();
        for (Map<String, String> pr : kit.db("SELECT privilege FROM approleprivilege WHERE approleid=?", Long.parseLong(roleId))) {
            p.add(Integer.parseInt(pr.get("privilege")));
        }
        kit.note("kullanici " + user + " rol " + roleId + " yetki sayisi=" + p.size());
        return p;
    }

    /** "*" | "a|b" | "a&b" | "sql:..." | "!x" ; '&' ile ayrilan terimler VE, terim icinde '|' VEYA. */
    private boolean eval(String rule, Set<Integer> p, String user) {
        if (rule.equals("*")) {
            return true;
        }
        for (String term : rule.split("&")) {
            String t = term.trim();
            boolean neg = t.startsWith("!");
            if (neg) {
                t = t.substring(1).trim();
            }
            boolean v;
            if (t.startsWith("sql:")) {
                List<Map<String, String>> r = kit.db(t.substring(4), Long.parseLong(user));
                String val = r.isEmpty() ? "" : String.valueOf(r.get(0).values().iterator().next());
                v = val.toLowerCase().startsWith("t");
                kit.note("kosul " + t + " -> " + val);
            } else {
                v = false;
                for (String o : t.split("\\|")) {
                    v |= p.contains(Integer.parseInt(o.trim()));
                }
            }
            if (neg == v) {
                return false;
            }
        }
        return true;
    }

    private static String slug(String g) {
        return ReproKit.fold(g).replaceAll("[^a-z0-9]+", "_");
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
                + ".filter(function(e){return !e.classList.contains('menu-button')&&N(e)===t;})[0];return h||null;", g);
    }

    private boolean oldTopButtonVisible(String g) {
        Object n = kit.js(N_JS + "var t=arguments[0];return Array.from(document.querySelectorAll('vaadin-button')).filter(vis)"
                + ".filter(function(e){return !e.classList.contains('menu-button')&&N(e)===t;}).length;", g);
        return n instanceof Number && ((Number) n).intValue() > 0;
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
            + "var lf=[];Array.from(document.querySelectorAll('span,div,label,b,strong,p,td,th')).forEach(function(e){if(e.children.length>0||!vis(e))return;if(e.closest('.dasein-sidebar,vaadin-button,vaadin-notification-card,.dsn-navbar,.user-menu-layout'))return;var x=T(e);if(x.length>=3&&x.length<=40&&lf.indexOf(fold(x))<0)lf.push(fold(x));});"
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

    // ---------------------------------------------------------------- eski/yeni karsilastirma

    @When("[v2m] eski ve yeni kabuk envanterleri karsilastirilir")
    public void karsilastir() throws Exception {
        step("Eski <-> yeni kabuk karsilastirma", false, () -> {
            java.io.File[] news = dir.toFile().listFiles((d, n) -> n.startsWith("inv_yeni_"));
            if (news == null) {
                return;
            }
            Arrays.sort(news);
            for (java.io.File fn : news) {
                Path po = dir.resolve(fn.getName().replace("inv_yeni_", "inv_eski_"));
                String key = fn.getName().replace("inv_yeni_", "").replace(".txt", "");
                kit.check("karsilastirma", key + ": iki envanter dosyasi var", Files.exists(po), "");
                if (!Files.exists(po)) {
                    continue;
                }
                Map<String, String> mn = readInv(fn.toPath());
                Map<String, String> mo = readInv(po);
                kit.note(key + " YENI : " + mn.keySet());
                kit.note(key + " ESKI : " + mo.keySet());
                kit.check("karsilastirma", key + ": oge metin+sira birebir (" + mn.size() + " vs " + mo.size() + ")",
                        new ArrayList<>(mn.keySet()).equals(new ArrayList<>(mo.keySet())), "yeni=" + mn.keySet() + " eski=" + mo.keySet());
                for (Map.Entry<String, String> e : mn.entrySet()) {
                    String so = mo.get(e.getKey());
                    if (so == null) {
                        continue;
                    }
                    String sn = e.getValue();
                    double ov = overlap(sn, so);
                    kit.check("karsilastirma", key + ": '" + e.getKey() + "' ayni ekran", ov >= 0.5, String.format("ortusme=%.0f%% ", ov * 100) + "yeni=" + sn + " | eski=" + so);
                }
            }
        });
    }

    private static Map<String, String> readInv(Path p) throws IOException {
        Map<String, String> m = new LinkedHashMap<>();
        for (String l : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            int i = l.indexOf('\t');
            if (i > 0) {
                m.put(l.substring(0, i), l.substring(i + 1));
            }
        }
        return m;
    }

    private static double overlap(String a, String b) {
        if (a.equals(b)) {
            return 1.0;
        }
        Set<String> ta = new HashSet<>(Arrays.asList(a.replaceAll("^[a-z]+\\[|\\]$", "").split("[|\\[\\] ]+")));
        Set<String> tc = new HashSet<>(Arrays.asList(b.replaceAll("^[a-z]+\\[|\\]$", "").split("[|\\[\\] ]+")));
        ta.remove("");
        tc.remove("");
        Set<String> inter = new HashSet<>(ta);
        inter.retainAll(tc);
        return Math.min(ta.size(), tc.size()) == 0 ? 0 : (double) inter.size() / Math.min(ta.size(), tc.size());
    }

    // ---------------------------------------------------------------- #6106: eski kabukta admin ust butonlari

    @When("[v2m] admin eski kabuga alinir")
    public void adminEskiKabuk() throws Exception {
        step("On durum + NEW_SHELL_USER_TYPES'tan ADMIN cikar", true, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','NEW_SHELL_USER_TYPES','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
            }
            prevValue = shellDb();
            Files.write(dir.resolve("prev.txt"), prevValue.getBytes(StandardCharsets.UTF_8));
            Set<String> rest = tokens(prevValue);
            rest.remove("ADMIN");
            kit.progress("ON DEGER NEW_SHELL_USER_TYPES='" + prevValue + "'");
            if (!tokens(prevValue).contains("ADMIN")) {
                kit.note("ADMIN zaten eski kabukta");
                return;
            }
            expectOverride = String.join(",", rest);
            try {
                adminLoginForShell();
                setShellType("ADMIN", false);
                kit.check("kurulum", "DB: NEW_SHELL_USER_TYPES ADMIN icermiyor", !tokens(shellDb()).contains("ADMIN"), "deger='" + shellDb() + "'");
            } finally {
                expectOverride = null;
            }
        });
    }

    private void adminLoginForShell() {
        // setShellType kendi icinde adminLogin yapar; burada yalniz kayit icin
        kit.note("Admin girisi config admin hesabi ile (parola kanita yazilmaz)");
    }

    @When("[v2m] eski kabukta admin ust butonlari ve Dasein UI denetlenir")
    public void daseinDenetim() throws Exception {
        step("Eski kabuk admin: ust butonlar", true, () -> {
            adminLogin();
            boolean nowNew = isNewShell();
            kit.check("dasein", "Admin eski kabukta", !nowNew, "yeniKabuk=" + nowNew);
            Object btns = kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(e){return fold(e.innerText||e.textContent).replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length&&x.length<40;}).join(' ; ');");
            kit.note("Gorunur butonlar: " + btns);
            String b = String.valueOf(btns);
            kit.check("dasein", "'Yonetim Paneli' butonu gorunur", b.contains("yonetim paneli"), "");
            kit.check("dasein", "'Dasein UI' butonu YOK", !b.contains("dasein"), "");
            Object any = kit.js("return (document.body.innerText||'').toLowerCase().indexOf('dasein');");
            kit.check("dasein", "Sayfa metninde 'dasein' gecmiyor", String.valueOf(any).equals("-1"), "indexOf=" + any);
            Object cls = kit.js("var y=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='yonetim paneli';})[0];return y?y.className+'|'+y.getAttribute('class'):'yok';");
            kit.note("Yonetim Paneli buton sinifi: " + cls);
            kit.check("dasein", "Yonetim Paneli normal genislik (menu-inline-button, medium degil)", String.valueOf(cls).contains("menu-inline-button") && !String.valueOf(cls).contains("medium"), String.valueOf(cls));
            kit.shot("eski_kabuk_admin_ust_butonlar");
        });
        step("Eski kabuk admin: Yonetim Paneli calisir", true, () -> {
            Assert.assertTrue(clickText("yonetim paneli"), "Yonetim Paneli tiklanamadi");
            ReproKit.sleep(2500);
            waitIdle(15);
            Object items = kit.js("return Array.from(document.querySelectorAll('vaadin-button.menu-button,vaadin-button')).filter(vis).map(function(e){return fold(e.innerText||e.textContent).replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length&&x.length<45;}).join(' ; ');");
            kit.note("Yonetim Paneli sonrasi butonlar: " + items);
            String s2 = String.valueOf(items);
            kit.check("dasein", "Yonetim Paneli menusu acildi (Kullanicilar ve Uygulama Ayarlari ogeleri)", s2.contains("kullanicilar") && s2.contains("uygulama ayarlari"), "");
            kit.check("dasein", "Yonetim Paneli menusunde demo/Task Test ogesi yok", !s2.contains("dasein") && !s2.contains("task-6") && !s2.contains("typography") && !s2.contains("demo"), "");
            kit.shot("eski_kabuk_yonetim_paneli_menusu");
            Assert.assertTrue(clickText("kullanicilar"), "Kullanicilar tiklanamadi");
            ReproKit.sleep(2500);
            waitIdle(15);
            Object rows = kit.js("var g=document.querySelector('vaadin-grid');return g?(g.size||g.items&&g.items.length||'?'):'grid yok';");
            kit.check("dasein", "Kullanicilar ekrani grid ile acildi", !String.valueOf(rows).equals("grid yok"), "size=" + rows);
            kit.shot("eski_kabuk_kullanicilar");
        });
    }

    @When("[v2m] admin yeni kabuga geri alinir")
    public void adminGeriAl() throws Exception {
        step("NEW_SHELL_USER_TYPES onceki degere (ADMIN) geri al", true, () -> {
            String target = prevValue == null ? "" : prevValue;
            if (target.equals(shellDb())) {
                kit.check("temizlik", "NEW_SHELL_USER_TYPES onceki degerde", true, "deger='" + target + "'");
                return;
            }
            setShellType("ADMIN", tokens(target).contains("ADMIN"));
            kit.check("temizlik", "DB read-back onceki deger", target.equals(shellDb()), "deger='" + shellDb() + "' hedef='" + target + "'");
        });
    }

    // S133 admin ekranlari: config admin oturumu dogrudan (impersonation yok)
    @When("[v2m] admin {string} kabukta acilir")
    public void adminKabukta(String shell) throws Exception {
        final boolean wantNew = shell.equals("yeni");
        currentUser = "admin";
        currentShell = shell;
        step("Admin / " + shell + " kabuk giris", true, () -> {
            adminLogin();
            dismissOverlays();
            boolean nowNew = isNewShell();
            kit.check(shell, "admin: " + shell + " kabuk gorunur", nowNew == wantNew, "yeniKabuk=" + nowNew);
            kit.shot("giris_admin_" + shell);
        });
    }

    // S133 dogrulama: grid ILK gorunur satirindaki butona gercek fare tiklamasi (Actions)
    @When("[v2m] grid ilk satirdaki {string} butonuna fareyle tiklanir")
    public void gridIlkSatirFare(String textFold) throws Exception {
        step("Grid ilk satir '" + textFold + "' fare tiklamasi (" + currentShell + ")", false, () -> {
            Object el = kit.js("var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-grid vaadin-button, vaadin-grid button, vaadin-grid-cell-content vaadin-button, vaadin-grid-cell-content button')).filter(vis)"
                    + ".filter(function(e){return fold(e.innerText||e.textContent).replace(/\\s+/g,' ').trim()===t;});"
                    + "if(!all.length)return null;all.sort(function(a,b){return a.getBoundingClientRect().top-b.getBoundingClientRect().top;});var e=all[0];e.scrollIntoView({block:'center'});return e;", textFold);
            kit.check(currentShell, "grid butonu bulundu: " + textFold, el instanceof org.openqa.selenium.WebElement, String.valueOf(el));
            if (!(el instanceof org.openqa.selenium.WebElement)) {
                return;
            }
            ReproKit.sleep(800);
            kit.note("Tiklanan satir: " + kit.js("var r=arguments[0].closest('vaadin-grid-cell-content');return r?r.getAttribute('slot'):'?';", el));
            new org.openqa.selenium.interactions.Actions(d()).moveToElement((org.openqa.selenium.WebElement) el).pause(java.time.Duration.ofMillis(300)).click().perform();
            String ov = "";
            long end = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < end && (ov = overlayText()).isEmpty()) {
                ReproKit.sleep(400);
            }
            kit.note("Acilan dialog: " + ov);
            kit.check(currentShell, "'" + textFold + "' sonrasi onay penceresi acildi", !ov.isEmpty(), ov);
            kit.shot("fare_" + currentShell + "_" + textFold.replaceAll("[^a-z0-9]+", "_"));
        });
    }

    // ---------------------------------------------------------------- V2 ekran task'lari: genel ekran envanteri

    static final Map<String, String> SCREEN_HDR = new LinkedHashMap<>();

    static final String JS_GRID = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var gs=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis);var out=[];"
            + "gs.forEach(function(g){var h=[];try{Array.from(g.shadowRoot.querySelectorAll('thead th')).forEach(function(th){var s=th.querySelector('slot');var n=s?s.assignedElements()[0]:null;var t=n?T(n):'';if(t)h.push(t);});}catch(e){}"
            + "var rows=[];try{Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(tr){return !tr.hidden&&tr.style.display!=='none';}).slice(0,4).forEach(function(tr){var c=[];tr.querySelectorAll('td').forEach(function(td){var s=td.querySelector('slot');var n=s?s.assignedElements()[0]:null;c.push(n?T(n).slice(0,40):'');});if(c.join('').length)rows.push(c.join(' | '));});}catch(e){}"
            + "out.push({size:g.size,hdr:h.join(' | '),rows:rows,dsn:(g.className||'')+' '+(g.parentElement?g.parentElement.className:'')});});return JSON.stringify(out);";

    static final String JS_ERRTOAST = "return Array.from(document.querySelectorAll('vaadin-notification-card,.dsn-alert,.dsn-toast')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' || ');";

    private boolean clickPrefix(String sel, String t) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll(arguments[1])).filter(vis)"
                + ".filter(function(e){var x=fold(e.innerText||e.textContent).replace(/\\s+/g,' ').trim();return x===t||(x.indexOf(t)===0&&x.length<=t.length+5);});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", t, sel);
    }

    private void openMenu(String groupFold, String itemFold) {
        for (int k = 0; k < 3 && !overlayText().isEmpty(); k++) {
            kit.note("Menu oncesi acik dialog kapatiliyor: " + overlayText());
            dismissOverlays();
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            ReproKit.sleep(800);
            if (!overlayText().isEmpty()) {
                kit.clickElementFrom(OV + "if(!o)return null;var c=Array.from(o.querySelectorAll('[class*=close],[class*=Close],vaadin-icon,[aria-label]')).filter(vis);return c.length?c[c.length-1]:null;");
                ReproKit.sleep(800);
            }
        }
        kit.check(currentShell, "Menu oncesi dialog kapandi", overlayText().isEmpty(), overlayText());
        boolean nowNew = isNewShell();
        String side = "[class*=dasein-sidebar-menu]";
        String old = "vaadin-button,vaadin-tab,vaadin-side-nav-item,a";
        if (nowNew) {
            if (!clickPrefix(side, itemFold)) {
                clickPrefix(side, groupFold);
                ReproKit.sleep(1200);
                Assert.assertTrue(clickPrefix(side, itemFold), "Yeni kabuk: '" + itemFold + "' bulunamadi");
            }
        } else {
            if (!groupFold.equals("-")) {
                clickPrefix(old, groupFold);
                ReproKit.sleep(1500);
            }
            Assert.assertTrue(clickPrefix(old, itemFold), "Eski kabuk: '" + itemFold + "' bulunamadi");
        }
        ReproKit.sleep(2500);
        waitIdle(20);
    }

    @When("[v2m] {string} grubunda {string} ekrani acilir ve envanterlenir")
    public void ekranEnvanter(String groupFold, String itemFold) throws Exception {
        step("Ekran: " + groupFold + " > " + itemFold + " (" + currentShell + " kabuk, kullanici " + currentUser + ")", true, () -> {
            openMenu(groupFold, itemFold);
            boolean nowNew = isNewShell();
            String grid = String.valueOf(kit.js(JS_GRID));
            String err = String.valueOf(kit.js(JS_ERRTOAST));
            kit.note("Grid: " + grid);
            kit.note("Bildirim/toast: " + err);
            if (nowNew) {
                Object nav = kit.js(JS_NAVBAR);
                kit.note("Navbar: " + nav);
                Object dsn = kit.js("return Array.from(new Set(Array.from(document.querySelectorAll('[class*=\"dsn-\"]')).filter(vis).map(function(e){return String(e.className.baseVal||e.className).split(' ').filter(function(x){return x.indexOf('dsn-')===0;})[0];}))).slice(0,50).join(',');");
                kit.note("Gorunur dsn- siniflari: " + dsn);
                kit.check(currentShell, itemFold + ": yeni tasarim (dsn-navbar basligi)", String.valueOf(nav).contains("exists=true"), String.valueOf(nav));
                kit.check(currentShell, itemFold + ": Dasein DataGrid (dsn-datagrid)", String.valueOf(dsn).contains("dsn-datagrid") || grid.contains("dsn-datagrid"), String.valueOf(dsn));
            } else {
                Object nav = kit.js("return !!document.querySelector('.dsn-navbar');");
                kit.check(currentShell, itemFold + ": eski kabukta eski (Legacy) ekran - dsn-navbar yok", !Boolean.TRUE.equals(nav), String.valueOf(nav));
            }
            kit.check(currentShell, itemFold + ": hata bildirimi yok", !ReproKit.fold(err).contains("hata") && !ReproKit.fold(err).contains("beklenmeyen"), err);
            String hdr = grid.replaceAll("(?s).*?\"hdr\":\"([^\"]*)\".*", "$1");
            SCREEN_HDR.put(itemFold + "|" + currentShell, hdr);
            kit.shot("ekran_" + currentShell + "_" + currentUser + "_" + itemFold.replaceAll("[^a-z0-9]+", "_"));
        });
    }

    @When("[v2m] ekranda {string} tiklanir ve sonuc kaydedilir")
    public void ekrandaTikla(String textFold) throws Exception {
        step("Ekranda '" + textFold + "' (" + currentShell + ")", false, () -> {
            boolean ok = clickText(textFold) || clickButton(textFold) || clickAnyText(textFold);
            kit.check(currentShell, "'" + textFold + "' tiklandi", ok, "");
            ReproKit.sleep(2500);
            waitIdle(15);
            String ov = overlayText();
            kit.note("Acilan dialog: " + (ov.length() > 700 ? ov.substring(0, 700) : ov));
            kit.note("Bildirim/toast: " + kit.js(JS_ERRTOAST));
            kit.note("Grid: " + kit.js(JS_GRID));
            if (isNewShell()) {
                kit.note("Navbar: " + kit.js(JS_NAVBAR));
            }
            kit.shot("tikla_" + currentShell + "_" + textFold.replaceAll("[^a-z0-9]+", "_"));
        });
    }

    @When("[v2m] acik dialog {string} ile kapatilir")
    public void dialogKapat(String btnFold) throws Exception {
        step("Dialog kapat: " + btnFold, false, () -> {
            String t = overlayText();
            if (t.isEmpty()) {
                kit.note("Acik dialog yok");
                return;
            }
            if (btnFold.equals("esc")) {
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            } else {
                confirmClick(btnFold);
            }
            ReproKit.sleep(1200);
            kit.check(currentShell, "Dialog kapandi (" + btnFold + ")", overlayText().isEmpty(), overlayText());
        });
    }

    @When("[v2m] eski ve yeni ekran grid basliklari karsilastirilir: {string}")
    public void baslikKarsilastir(String itemFold) throws Exception {
        step("Grid basliklari eski/yeni: " + itemFold, false, () -> {
            String a = SCREEN_HDR.getOrDefault(itemFold + "|yeni", "");
            String b = SCREEN_HDR.getOrDefault(itemFold + "|eski", "");
            Set<String> sa = new HashSet<>();
            Set<String> sb = new HashSet<>();
            for (String x : a.split("\\s*\\|\\s*")) {
                if (!x.isEmpty()) {
                    sa.add(ReproKit.fold(x));
                }
            }
            for (String x : b.split("\\s*\\|\\s*")) {
                if (!x.isEmpty()) {
                    sb.add(ReproKit.fold(x));
                }
            }
            Set<String> onlyNew = new HashSet<>(sa);
            onlyNew.removeAll(sb);
            Set<String> onlyOld = new HashSet<>(sb);
            onlyOld.removeAll(sa);
            kit.note("Yeni: " + a);
            kit.note("Eski: " + b);
            kit.note("Yalniz yenide: " + onlyNew + " | Yalniz eskide: " + onlyOld);
            kit.check("karsilastirma", itemFold + ": eski kolonlarin hepsi yenide var", onlyOld.isEmpty() && !sa.isEmpty(), "eksik=" + onlyOld);
        });
    }

    // S133 ek dogrulama: grid satiri secimi (ust grid -> alt grid yuklenmesi)
    @When("[v2m] gridde {string} satiri secilir")
    public void gridSatirSec(String cellFold) throws Exception {
        step("Grid satiri sec: " + cellFold + " (" + currentShell + ")", false, () -> {
            boolean ok = kit.clickElementFromPolled(12, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent).replace(/\\s+/g,' ').trim()===t;});if(!all.length)return null;var e=all[0];"
                    + "var leaf=e.querySelector('span,div');var c=leaf&&vis(leaf)?leaf:e;c.scrollIntoView({block:'center'});return c;", cellFold);
            kit.check(currentShell, "'" + cellFold + "' satiri secildi", ok, "");
            ReproKit.sleep(2500);
            waitIdle(15);
            String grid = String.valueOf(kit.js(JS_GRID));
            kit.note("Grid: " + grid);
            kit.note("Bildirim/toast: " + kit.js(JS_ERRTOAST));
            kit.shot("satir_" + currentShell + "_" + cellFold.replaceAll("[^a-z0-9]+", "_"));
        });
    }

    // S133 ek dogrulama: kolon basligi filtre dialogu (TableFilterManager)
    @When("[v2m] grid basligi {string} tiklanir ve filtre dialogu kaydedilir")
    public void baslikFiltre(String hdrFold) throws Exception {
        step("Grid basligi filtre: " + hdrFold + " (" + currentShell + ")", false, () -> {
            Object icons = kit.js("return Array.from(document.querySelectorAll('.filter-header-cell')).filter(vis).map(function(h){var i=h.querySelector('.filter-icon');"
                    + "var cs=i?getComputedStyle(i):null;return (h.innerText||'').replace(/\\s+/g,' ').trim()+'{ikon='+(i?(cs.display+'/'+cs.visibility+'/'+Math.round(i.getBoundingClientRect().width)+'px/'+(cs.backgroundImage||'').slice(0,60)):'yok')+'}';}).join(' ; ');");
            kit.note("Filtre basliklari: " + icons);
            boolean ok = kit.clickElementFromPolled(12, "var t=arguments[0];var all=Array.from(document.querySelectorAll('.filter-header-cell')).filter(vis)"
                    + ".filter(function(e){return fold(e.innerText||e.textContent).replace(/\\s+/g,' ').trim().indexOf(t)>=0;});if(!all.length)return null;var e=all[0];"
                    + "var x=e.querySelector('.filter-text')||e;x.scrollIntoView({block:'center'});return x;", hdrFold);
            kit.check(currentShell, "'" + hdrFold + "' basligi (filter-header-cell) bulundu ve tiklandi", ok, "");
            ReproKit.sleep(2000);
            String ov = overlayText();
            kit.note("Acilan dialog: " + (ov.length() > 900 ? ov.substring(0, 900) : ov));
            kit.check(currentShell, "'" + hdrFold + "' filtre dialogu acildi", !ov.isEmpty(), ov.length() > 200 ? ov.substring(0, 200) : ov);
            kit.note("Bildirim/toast: " + kit.js(JS_ERRTOAST));
            kit.shot("filtre_" + currentShell + "_" + hdrFold.replaceAll("[^a-z0-9]+", "_"));
        });
    }

    // ---------------------------------------------------------------- #6095 XML yukleme onay paketi (+ #6093 onay limiti)
    // ALBC (buyer 2). Yukleyen 155, onaylayan 596 (rol 12: 4131+4221, limit 1e7 TL). Ayar (buyer.invoiceuploadapprovalprocesscontrol)
    // kosum disinda dev DB'den acilir/kapatilir; bu adimlar yalniz okur ve dogrular.

    static final Map<String, List<String>> X_INV = new LinkedHashMap<>();
    static final Map<String, String> X_PKG = new LinkedHashMap<>();
    static final Map<String, String> X_FILE = new LinkedHashMap<>();
    static final String NO_SUP_VKN = "8812031338"; // company 1076 (Ortak Dasein Test AS 261112031338): hicbir alicinin tedarikcisi degil
    static final String FILE_INPUT_JS = "function f(s){var st=[s];while(st.length){var n=st.pop();if(!n||n.nodeType!==1&&n.nodeType!==11)continue;"
            + "if(n.tagName&&n.tagName.toLowerCase()==='input'&&n.type==='file')return n;if(n.tagName&&n.tagName.toLowerCase()==='vaadin-upload'&&n.shadowRoot){var i=n.shadowRoot.querySelector('input[type=file]');if(i)return i;}"
            + "if(n.shadowRoot)st.push(n.shadowRoot);var c=n.children;if(c)for(var k=c.length-1;k>=0;k--)st.push(c[k]);}return null;}"
            + "var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis);var o=ov.length?ov[ov.length-1]:null;var r=o?f(o):null;return r||f(document.body);";

    private long maxId(String table) {
        return Long.parseLong(kit.db("SELECT coalesce(max(id),0) AS m FROM " + table).get(0).get("m"));
    }

    private static String ph(int n) {
        String[] a = new String[n];
        Arrays.fill(a, "?");
        return String.join(",", a);
    }

    private static boolean truthy(String v) {
        return v != null && (v.equalsIgnoreCase("true") || v.equalsIgnoreCase("t"));
    }

    private static String invNoOf(String path) {
        String n = Paths.get(path).getFileName().toString();
        return n.endsWith(".xml") ? n.substring(0, n.length() - 4) : n;
    }

    private static String rewrite(String path, String regex, String repl) throws IOException {
        Path p = Paths.get(path);
        String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
        String t = s.replaceAll(regex, repl);
        Files.write(p, t.getBytes(StandardCharsets.UTF_8));
        return s.equals(t) ? "DEGISMEDI" : "degisti";
    }

    @When("[v2m] 6095 baslangic durumu kaydedilir, onay sureci {string} beklenir")
    public void x6095Baslangic(String expect) throws Exception {
        step("6095 baslangic durumu (DB salt-okunur)", true, () -> {
            List<Map<String, String>> b = kit.db("SELECT id,name,invoiceuploadapprovalprocesscontrol AS pc,invoiceuploadapprovalnumber AS n FROM buyer WHERE id=2");
            kit.dumpRows("buyer 2 (ALBC) onay ayari", b);
            boolean want = expect.equals("acik");
            kit.check("kurulum", "ALBC fatura yukleme onay sureci " + expect, truthy(b.get(0).get("pc")) == want, String.valueOf(b.get(0)));
            kit.dumpRows("yukleyen/onaylayan", kit.db("SELECT u.id,u.approleid,u.invoiceapprovallimit,u.currency,u.state,(SELECT string_agg(privilege::text,',') FROM approleprivilege p "
                    + "WHERE p.approleid=u.approleid AND privilege IN (4131,4134,4221)) AS yetki FROM appuser u WHERE u.id IN (155,596) ORDER BY u.id"));
            kit.note("baslangic max id: package=" + maxId("package") + " invoice=" + maxId("invoice") + " preinvoice=" + maxId("preinvoice") + " useractions=" + maxId("useractions"));
        });
    }

    @When("[v2m] 6095 {string} yuklemesi yapilir")
    public void x6095Yukle(String kind) throws Exception {
        step("6095 yukleme: " + kind + " (kullanici " + currentUser + ")", true, () -> {
            List<String> files = new ArrayList<>();
            List<String> valid = new ArrayList<>();
            List<String> bad = new ArrayList<>();
            switch (kind) {
                case "tek":
                case "kapali": {
                    String p = com.faturalab.automation.utils.XmlInvoiceGenerator.generateAlbcXml("1");
                    files.add(p);
                    valid.add(invNoOf(p));
                    break;
                }
                case "zip": {
                    files.add(com.faturalab.automation.utils.XmlInvoiceGenerator.generateAlbcXmlZip(2));
                    for (com.faturalab.automation.context.TzfScenarioContext.TzfInvoice i : com.faturalab.automation.context.TzfScenarioContext.getInvoices()) {
                        valid.add(i.invoiceNo);
                    }
                    break;
                }
                case "coklu": {
                    com.faturalab.automation.context.TzfScenarioContext.reset();
                    for (int i = 1; i <= 4; i++) {
                        String p = com.faturalab.automation.utils.XmlInvoiceGenerator.generateAlbcXml(String.valueOf(i));
                        files.add(p);
                        if (i == 3) {
                            kit.note("Vadesiz XML (PaymentDueDate silindi): " + rewrite(p, "<cbc:PaymentDueDate>[^<]*</cbc:PaymentDueDate>", ""));
                            bad.add(invNoOf(p));
                        } else if (i == 4) {
                            String past = LocalDate.now().minusDays(10).toString();
                            kit.note("Gecmis vadeli XML (" + past + "): " + rewrite(p, "<cbc:PaymentDueDate>[^<]*</cbc:PaymentDueDate>", "<cbc:PaymentDueDate>" + past + "</cbc:PaymentDueDate>"));
                            bad.add(invNoOf(p));
                        } else {
                            valid.add(invNoOf(p));
                        }
                    }
                    break;
                }
                case "mukerrer": {
                    Assert.assertNotNull(X_FILE.get("tek"), "Mukerrer icin once 'tek' yuklemesi gerekli");
                    files.add(X_FILE.get("tek"));
                    bad.addAll(X_INV.get("tek"));
                    break;
                }
                case "tedarikcisiz":
                case "tedarikcisiz-tek":
                case "tedarikcisiz-kapali": {
                    // tedarikcisiz: company 1076 (2 XML, surec acik) | -tek: 1064 (1 XML, surec acik) | -kapali: 1063 (2 XML, surec kapali)
                    String vkn = kind.equals("tedarikcisiz") ? NO_SUP_VKN : kind.equals("tedarikcisiz-tek") ? "8828165212" : "8828163704";
                    int cnt = kind.equals("tedarikcisiz-tek") ? 1 : 2;
                    kit.dumpRows("tedarikcisiz firma (" + vkn + ") supplier kayitlari once", kit.db("SELECT s.id,s.buyerid,s.companyid,s.state FROM supplier s JOIN company c ON c.id=s.companyid WHERE c.taxnumber=?", vkn));
                    for (int i = 1; i <= cnt; i++) {
                        String p = com.faturalab.automation.utils.XmlInvoiceGenerator.generateDfpXml(vkn, String.valueOf(i));
                        files.add(p);
                        valid.add(invNoOf(p));
                    }
                    break;
                }
                default:
                    throw new IllegalArgumentException("Bilinmeyen tur: " + kind);
            }
            if (!kind.equals("mukerrer")) {
                X_FILE.put(kind, files.get(0));
                X_INV.put(kind, valid);
            }
            kit.note("Dosyalar: " + files);
            kit.note("Gecerli fatura no: " + valid + " | hatali beklenen: " + bad);
            long pkgBase = maxId("package");
            long invBase = maxId("invoice");
            long uaBase = maxId("useractions");

            com.faturalab.automation.pages.BuyerBulkUploadPage page = new com.faturalab.automation.pages.BuyerBulkUploadPage(d());
            Assert.assertTrue(page.openUploadDialog(), "'Fatura Yukle & Sil' dialogu acilamadi");
            ReproKit.sleep(1500);
            kit.note("Yukleme dialogu: " + ReproKit.abbreviate(overlayText(), 400));
            Object inp = kit.js(FILE_INPUT_JS);
            Assert.assertTrue(inp instanceof WebElement, "Dosya input'u bulunamadi");
            kit.note("input multiple=" + kit.js("return arguments[0].multiple;", inp));
            kit.js("arguments[0].style.cssText='display:block!important;visibility:visible!important;opacity:1!important;';", inp);
            ((WebElement) inp).sendKeys(String.join("\n", files));
            ReproKit.sleep(2500);
            kit.shot("x6095_" + kind + "_secildi");
            if (files.size() == 1) {
                page.clickYukle();
            }
            Set<String> seen = new java.util.LinkedHashSet<>();
            String lastOv = "";
            long end = System.currentTimeMillis() + 25000;
            boolean shot = false;
            while (System.currentTimeMillis() < end) {
                String t = kit.toasts();
                if (!t.isEmpty()) {
                    seen.add(t);
                }
                String ov = overlayText();
                if (!ov.isEmpty()) {
                    lastOv = ov;
                }
                if (!shot && (!t.isEmpty() || ReproKit.fold(ov).contains("basarili") || ReproKit.fold(ov).contains("hatali"))) {
                    kit.shot("x6095_" + kind + "_sonuc");
                    shot = true;
                }
                ReproKit.sleep(400);
            }
            if (!shot) {
                kit.shot("x6095_" + kind + "_sonuc");
            }
            String toastAll = String.join(" || ", seen);
            kit.evidence("Bildirimler: " + toastAll);
            kit.evidence("Son dialog: " + ReproKit.abbreviate(lastOv, 900));
            String allFold = ReproKit.fold(toastAll + " " + lastOv);

            List<Map<String, String>> pk = kit.db("SELECT id,packageno,status,createduserid,invoicecount,amount,currency FROM package WHERE buyerid=2 AND id>? ORDER BY id", pkgBase);
            kit.dumpRows("yeni paketler (" + kind + ")", pk);
            List<String> all = new ArrayList<>(valid);
            all.addAll(bad);
            List<Map<String, String>> pre = all.isEmpty() ? new ArrayList<>() : kit.db("SELECT id,invoiceno,currentpackageid,packageno,state,invoiceettn,signatoryname,invoicefiledataid,invoicefilename,duedate,payableamount,companyid,suppliername FROM preinvoice WHERE invoiceno IN (" + ph(all.size()) + ") ORDER BY id", all.toArray());
            kit.dumpRows("preinvoice (" + kind + ")", pre);
            List<Map<String, String>> inv = kit.db("SELECT id,invoiceno,state,companyid,invoiceettn,signatoryname,invoicefiledataid FROM invoice WHERE id>? AND invoiceno IN (" + ph(all.size()) + ") ORDER BY id", concat(invBase, all));
            kit.dumpRows("yeni invoice (" + kind + ")", inv);
            kit.dumpRows("useractions (" + kind + ")", kit.db("SELECT id,userid,action,actionstatus,left(errormessage,160) AS hata FROM useractions WHERE id>? AND userid=? ORDER BY id", uaBase, Long.parseLong(currentUser)));

            switch (kind) {
                case "tek":
                case "zip":
                case "coklu":
                case "tedarikcisiz":
                case "tedarikcisiz-tek": {
                    int n = valid.size();
                    kit.check("6095", kind + ": tek yeni onay paketi olustu", pk.size() == 1, "paket=" + pk.size());
                    if (pk.size() == 1) {
                        Map<String, String> p = pk.get(0);
                        X_PKG.put(kind, p.get("packageno"));
                        kit.check("6095", kind + ": paket durumu INITIATED", "INITIATED".equals(p.get("status")), p.get("status"));
                        kit.check("6095", kind + ": paket fatura sayisi " + n, String.valueOf(n).equals(p.get("invoicecount")), p.get("invoicecount"));
                        kit.check("6095", kind + ": bildirim 'onay paketine eklendi (Paket No: " + p.get("packageno") + ")'", allFold.contains("onay paketine eklendi") && allFold.contains(ReproKit.fold(p.get("packageno"))), toastAll);
                        long inPkg = pre.stream().filter(r -> p.get("id").equals(r.get("currentpackageid"))).count();
                        kit.check("6095", kind + ": " + n + " preinvoice pakete bagli", inPkg == n, "bagli=" + inPkg);
                        boolean xmlFields = pre.stream().filter(r -> valid.contains(r.get("invoiceno"))).allMatch(r -> r.get("invoiceettn") != null && !"None".equals(r.get("invoiceettn")) && r.get("invoicefiledataid") != null);
                        kit.check("6095", kind + ": preinvoice XML alanlari dolu (ETTN, XML dosyasi)", xmlFields, "");
                    }
                    kit.check("6095", kind + ": dogrudan fatura (invoice) olusmadi", inv.isEmpty(), "yeni invoice=" + inv.size());
                    if (!bad.isEmpty()) {
                        long badPre = pre.stream().filter(r -> bad.contains(r.get("invoiceno"))).count();
                        kit.check("6095", kind + ": hatali XML'ler pakete girmedi", badPre == 0, "hatali preinvoice=" + badPre);
                        kit.check("6095", kind + ": vadesiz satir hatasi 'Vade tarihini giriniz'", allFold.contains("vade tarihini giriniz"), "");
                        kit.check("6095", kind + ": gecmis vade satir hatasi", allFold.contains("vade tarihi gecmis") || allFold.contains("gecmis"), "");
                    }
                    break;
                }
                case "mukerrer":
                    kit.check("6095", "mukerrer: yeni paket olusmadi", pk.isEmpty(), "paket=" + pk.size());
                    kit.check("6095", "mukerrer: yeni invoice olusmadi", inv.isEmpty(), "invoice=" + inv.size());
                    kit.check("6095", "mukerrer: 'sistemde mevcut' uyarisi", allFold.contains("mevcut"), toastAll);
                    break;
                case "kapali":
                case "tedarikcisiz-kapali":
                    kit.check("6095", kind + ": onay paketi OLUSMADI", pk.isEmpty(), "paket=" + pk.size());
                    kit.check("6095", kind + ": " + valid.size() + " fatura dogrudan invoice'a yazildi", inv.stream().filter(r -> valid.contains(r.get("invoiceno"))).count() == valid.size(), "invoice=" + inv.size());
                    kit.check("6095", kind + ": preinvoice yazilmadi", pre.isEmpty(), "preinvoice=" + pre.size());
                    kit.dumpRows(kind + " invoice imzaci/ETTN", kit.db("SELECT id,invoiceno,invoiceettn,signatoryid,signatoryname,signdate,invoicefiledataid,suppliername FROM invoice WHERE id>? AND invoiceno IN (" + ph(valid.size()) + ")", concat(invBase, valid)));
                    break;
                default:
                    break;
            }
            for (int k = 0; k < 2 && !overlayText().isEmpty(); k++) {
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                ReproKit.sleep(800);
                dismissOverlays();
            }
        });
    }

    private void openUploadRequests() {
        for (int k = 0; k < 2 && !overlayText().isEmpty(); k++) {
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            ReproKit.sleep(800);
        }
        String old = "vaadin-button,vaadin-tab,vaadin-side-nav-item,a,vaadin-menu-bar-item,vaadin-context-menu-item";
        boolean ok = clickPrefix(old, "fatura yukleme talepleri");
        for (String g : new String[] {"faturalar", "fatura islemleri", "islemler", "fatura"}) {
            if (ok) {
                break;
            }
            if (clickPrefix(old, g)) {
                ReproKit.sleep(1200);
                ok = clickPrefix(old, "fatura yukleme talepleri");
            }
        }
        if (!ok) {
            kit.note("Gorunur butonlar: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,a')).filter(vis).map(function(e){return fold(e.textContent).replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length&&x.length<40;}).join(' ; ');"));
        }
        Assert.assertTrue(ok, "'Fatura Yukleme Talepleri' menusu bulunamadi");
        ReproKit.sleep(2500);
        waitIdle(20);
    }

    private String visibleButtons() {
        return String.valueOf(kit.js(OV + "var root=o||document;return Array.from(root.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return fold(b.textContent).replace(/\\s+/g,' ').trim()+(b.disabled?'(pasif)':'');}).filter(function(x){return x.length&&x.length<30;}).join(' ; ');"));
    }

    private static Object[] concat(Object first, List<String> rest) {
        Object[] o = new Object[rest.size() + 1];
        o[0] = first;
        for (int i = 0; i < rest.size(); i++) {
            o[i + 1] = rest.get(i);
        }
        return o;
    }

    @When("[v2m] 6095 onceki kosumun {string} paketi {string} anahtariyla tanimlanir")
    public void x6095PaketTanimla(String pkgNo, String key) throws Exception {
        step("6095 onceki kosum paketi " + pkgNo + " -> " + key, false, () -> {
            List<Map<String, String>> pk = kit.db("SELECT p.id,p.packageno,p.status,p.createduserid FROM package p WHERE p.packageno=?", pkgNo);
            kit.dumpRows("onceki paket", pk);
            List<String> invs = new ArrayList<>();
            for (Map<String, String> r : kit.db("SELECT invoiceno FROM preinvoice WHERE currentpackageid=?", Long.parseLong(pk.get(0).get("id")))) {
                invs.add(r.get("invoiceno"));
            }
            X_PKG.put(key, pkgNo);
            X_INV.put(key, invs);
            kit.note(key + " faturalari: " + invs);
        });
    }

    @When("[v2m] 6095 {string} paketi {string} ile islenir")
    public void x6095Karar(String key, String action) throws Exception {
        step("6095 paket " + key + " -> " + action + " (kullanici " + currentUser + ")", true, () -> {
            String pkgNo = X_PKG.get(key);
            Assert.assertNotNull(pkgNo, key + " paketi yok (yukleme adimi paket uretmedi)");
            openUploadRequests();
            kit.note("Liste grid: " + kit.js(JS_GRID));
            kit.shot("x6095_talepler_" + currentUser);
            Object r = kit.js("var no=arguments[0];var cs=Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(function(c){return (c.textContent||'').trim()===no;});"
                    + "if(!cs.length)return 'SATIR_YOK';var c=cs[0];var slot=c.assignedSlot;var tr=slot?slot.closest('tr'):null;if(!tr)return 'TR_YOK';"
                    + "var cells=Array.from(tr.querySelectorAll('slot')).map(function(s){return s.assignedElements()[0];}).filter(Boolean);"
                    + "var txt=cells.map(function(x){return (x.textContent||'').replace(/\\s+/g,' ').trim();}).join(' | ');"
                    + "for(var x of cells){var b=x.querySelector('vaadin-button');if(b){b.scrollIntoView({block:'center'});b.click();return 'TIKLANDI: '+txt+' | buton='+(b.textContent||'').trim()+(b.disabled?'(pasif)':'');}}return 'BUTON_YOK: '+txt;", pkgNo);
            kit.evidence("Liste satiri " + pkgNo + ": " + r);
            kit.check("6095", key + ": paket " + pkgNo + " listede ve GOZAT tiklandi", String.valueOf(r).startsWith("TIKLANDI"), String.valueOf(r));
            Assert.assertTrue(String.valueOf(r).startsWith("TIKLANDI"), "GOZAT tiklanamadi: " + r);
            ReproKit.sleep(3000);
            waitIdle(15);
            String detail = overlayText();
            if (detail.isEmpty()) {
                detail = String.valueOf(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').trim().substring(0,1500);"));
            }
            String btns = visibleButtons();
            kit.evidence("Detay: " + ReproKit.abbreviate(detail, 1200));
            kit.evidence("Detay butonlari: " + btns);
            kit.shot("x6095_detay_" + key + "_" + currentUser);
            Set<String> b = new HashSet<>(Arrays.asList(btns.split(" ; ")));
            boolean hasOnay = b.contains("onayla");
            boolean hasRed = b.contains("reddet");
            boolean hasKontrol = b.contains("kontrol");
            switch (action) {
                case "kendi-gorur":
                    kit.check("6095", key + ": yukleyen kendi paketinde Onayla/Reddet/Kontrol GORMEZ", !hasOnay && !hasRed && !hasKontrol, btns);
                    return;
                case "kontrol-gorur":
                    kit.check("6093", key + ": limit < paket toplami -> 'Kontrol' var, 'Onayla' yok", hasKontrol && !hasOnay, btns);
                    return;
                case "onayla-gorur":
                    kit.check("6093", key + ": limit >= paket toplami -> 'Onayla' var, 'Kontrol' yok", hasOnay && !hasKontrol, btns);
                    return;
                default:
                    break;
            }
            String btn = action.equals("onayla") ? "onayla" : "reddet";
            kit.check("6095", key + ": '" + btn + "' butonu gorunur", b.contains(btn), btns);
            Assert.assertTrue(clickButton(btn), "'" + btn + "' tiklanamadi");
            ReproKit.sleep(1200);
            kit.evidence("Onay dialogu: " + confirmClick("evet"));
            String toast = kit.pollToast(action.equals("onayla") ? "basari" : "redd", 20);
            kit.evidence("Karar bildirimi: " + toast);
            ReproKit.sleep(2500);
            kit.shot("x6095_karar_" + key + "_" + action);
            List<Map<String, String>> pk = kit.db("SELECT id,packageno,status,statuschangeduserid,invoicecount FROM package WHERE packageno=?", pkgNo);
            kit.dumpRows("paket sonrasi " + pkgNo, pk);
            kit.dumpRows("packageapprovers " + pkgNo, kit.db("SELECT a.id,a.createduserid,a.authoritytype,a.createdon FROM packageapprovers a JOIN package p ON p.id=a.packageid WHERE p.packageno=? ORDER BY a.id", pkgNo));
            List<String> invs = X_INV.get(key);
            List<Map<String, String>> inv = kit.db("SELECT i.id,i.invoiceno,i.state,i.companyid,i.invoiceettn,i.signatoryname,i.invoicefiledataid,i.suppliername,i.signdate,i.existduedateonfile,p.invoiceettn AS pre_ettn,p.signatoryname AS pre_imzaci "
                    + "FROM invoice i LEFT JOIN preinvoice p ON p.invoiceno=i.invoiceno AND p.companyid=i.companyid WHERE i.invoiceno IN (" + ph(invs.size()) + ") ORDER BY i.id", invs.toArray());
            kit.dumpRows("invoice " + key, inv);
            String st = pk.isEmpty() ? "" : pk.get(0).get("status");
            if (action.equals("onayla")) {
                kit.check("6095", key + ": paket APPROVED", "APPROVED".equals(st), st);
                kit.check("6095", key + ": " + invs.size() + " fatura invoice'a yazildi", inv.size() == invs.size(), "invoice=" + inv.size());
                kit.check("6095", key + ": XML alanlari faturaya tasindi (ETTN=preinvoice, dosya, imza tarihi, tedarikci adi)",
                        !inv.isEmpty() && inv.stream().allMatch(x -> x.get("invoiceettn") != null && x.get("invoiceettn").equals(x.get("pre_ettn")) && x.get("invoicefiledataid") != null && x.get("signdate") != null && x.get("suppliername") != null), "");
                kit.check("6095", key + ": basari bildirimi", ReproKit.fold(toast).contains("basari"), toast);
            } else {
                kit.check("6095", key + ": paket REJECTED", "REJECTED".equals(st), st);
                kit.check("6095", key + ": fatura olusmadi", inv.isEmpty(), "invoice=" + inv.size());
            }
        });
    }

    // ---------------------------------------------------------------- #6093 Kullanici fatura onay limiti (Alici > Yonetim Paneli > Kullanicilar > DUZENLE)
    // ALBC (buyer 2). Giris 155 (rol 12: 4134 var). Maker-checker acik (596 rol 12'de 4221) -> duzenleme onaya duser,
    // limit/para birimi dogrudan yazilir (PM karari A, 20.11). Her basarili kayittan sonra testin urettigi PENDING
    // appusercheck satiri silinir (yoksa satirda DUZENLE gizlenir). Parola/kimlik kanita yazilmaz.

    static long x93Ua;
    static long x93Uc = -1;
    static String x93Target;

    private Map<String, String> u93(String id) throws Exception {
        return kit.db("SELECT u.id,pgp_sym_decrypt(u.name::bytea,?) AS name,u.approleid,u.invoiceapprovallimit,u.currency,u.mission,u.updatedon "
                + "FROM appuser u WHERE u.id=?", secret(), Long.parseLong(id)).get(0);
    }

    private int dbWrite93(String sql, Object... params) throws Exception {
        try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    static final String JS93 = "function fx(L){var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-combo-box')).filter(vis);"
            + "for(var f of fs){if(fold(dl(f)||'').replace(/\\*$/,'').trim()===L)return f;}return null;}"
            + "function inf(L){var f=fx(L);if(!f)return 'YOK';return 'deger='+(f.inputElement?f.inputElement.value:f.value)+(f.disabled?' (PASIF)':'')+(f.readonly?' (SALT-OKUNUR)':'');}";

    private String fields93() {
        return String.valueOf(kit.js(JS93 + "return 'Fatura Onay Limiti: '+inf('fatura onay limiti')+' | Para Birimi: '+inf('para birimi');"));
    }

    private void closeToasts93() {
        kit.js("Array.from(document.querySelectorAll('vaadin-notification')).forEach(function(n){try{n.opened=false;}catch(e){}});return 1;");
        ReproKit.sleep(400);
    }

    @When("[v2m] 6093 baslangic durumu kaydedilir")
    public void x6093Baslangic() throws Exception {
        step("6093 baslangic durumu (DB salt-okunur)", true, () -> {
            List<Map<String, String>> b = kit.db("SELECT id,invoiceuploadapprovalprocesscontrol AS surec,invoiceuploadapprovalnumber AS onaysayisi FROM buyer WHERE id=2");
            kit.dumpRows("buyer 2 (ALBC)", b);
            kit.check("6093", "ALBC fatura yukleme onay sureci ACIK", truthy(b.get(0).get("surec")), b.get(0).get("surec"));
            kit.dumpRows("rol yetkileri (4131 onay, 4134 limit duzenleme, 4221 maker-checker)", kit.db(
                    "SELECT r.id,r.name,(SELECT string_agg(privilege::text,',' ORDER BY privilege) FROM approleprivilege p WHERE p.approleid=r.id AND p.privilege IN (4131,4134,4221)) AS yetki FROM approle r WHERE r.id IN (12,13,15) ORDER BY r.id"));
            kit.dumpRows("ALBC aktif kullanicilar", kit.db("SELECT id,approleid,invoiceapprovallimit,currency,mission FROM appuser WHERE buyerid=2 AND state='ACTIVE' ORDER BY id"));
            List<Map<String, String>> pend = kit.db("SELECT id,checkstate,actiontype FROM appusercheck WHERE buyerid=2 AND checkstate='PENDING'");
            kit.dumpRows("ALBC bekleyen kullanici onay kayitlari", pend);
            x93Uc = maxId("appusercheck");
            kit.note("appusercheck max id (baslangic) = " + x93Uc);
        });
    }

    @When("[v2m] 6093 kullanicilar ekraninda {string} DUZENLE acilir, limit alanlari {string}")
    public void x6093Duzenle(String target, String expect) throws Exception {
        step("6093 DUZENLE " + target + " (giris " + currentUser + "), alanlar beklenen: " + expect, true, () -> {
            openMenu("yonetim paneli", "kullanicilar");
            Map<String, String> u = u93(target);
            x93Target = target;
            String name = u.get("name");
            kit.note("Hedef kullanici " + target + " rol=" + u.get("approleid") + " limit=" + u.get("invoiceapprovallimit") + " " + u.get("currency"));
            Object r = kit.js("var nm=arguments[0];var cs=Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(function(c){return (c.textContent||'').replace(/\\s+/g,' ').trim()===nm;});"
                    + "if(!cs.length)return 'SATIR_YOK';var slot=cs[0].assignedSlot;var tr=slot?slot.closest('tr'):null;if(!tr)return 'TR_YOK';"
                    + "var cells=Array.from(tr.querySelectorAll('slot')).map(function(s){return s.assignedElements()[0];}).filter(Boolean);"
                    + "var bs=[];cells.forEach(function(x){Array.from(x.querySelectorAll('vaadin-button')).forEach(function(b){bs.push(b);});});"
                    + "var lab=bs.map(function(b){return fold(b.textContent).trim();}).join(',');"
                    + "for(var b of bs){if(fold(b.textContent).trim()==='duzenle'){b.scrollIntoView({block:'center'});b.click();return 'TIKLANDI butonlar='+lab;}}return 'DUZENLE_YOK butonlar='+lab;", name);
            kit.evidence("Kullanicilar satiri " + target + ": " + r);
            kit.check("6093", target + ": satirda DUZENLE tiklandi", String.valueOf(r).startsWith("TIKLANDI"), String.valueOf(r));
            Assert.assertTrue(String.valueOf(r).startsWith("TIKLANDI"), "DUZENLE tiklanamadi: " + r);
            ReproKit.sleep(2500);
            waitIdle(15);
            String f = fields93();
            kit.evidence("Duzenleme dialogu alanlari: " + f);
            kit.shot("x6093_duzenle_" + target + "_giris" + currentUser);
            if (expect.equals("yok")) {
                kit.check("6093", target + ": 'Fatura Onay Limiti' ve 'Para Birimi' alanlari YOK", f.contains("Fatura Onay Limiti: YOK") && f.contains("Para Birimi: YOK"), f);
                for (int k = 0; k < 2 && !overlayText().isEmpty(); k++) {
                    if (confirmClick("iptal").isEmpty()) {
                        new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                    }
                    ReproKit.sleep(1000);
                }
                return;
            }
            boolean active = !f.contains("YOK") && !f.contains("PASIF");
            kit.check("6093", target + ": 'Fatura Onay Limiti' + 'Para Birimi' alanlari gorunur ve aktif", active, f);
            String lim = u.get("invoiceapprovallimit");
            if (lim != null) {
                kit.check("6093", target + ": mevcut limit alanda dolu gelir (" + lim + ")", f.contains("deger=" + new java.math.BigDecimal(lim).toPlainString()), f);
            }
        });
    }

    @When("[v2m] 6093 limit {string} para birimi {string} gorev {string} ile kaydedilir, beklenen {string}")
    public void x6093Kaydet(String limit, String cur, String mission, String expect) throws Exception {
        step("6093 kaydet limit='" + limit + "' para=" + cur + " gorev=" + mission + " -> " + expect, false, () -> {
            String target = x93Target;
            Map<String, String> before = u93(target);
            x93Ua = maxId("useractions");
            long ucBase = maxId("appusercheck");
            Assert.assertFalse(overlayText().isEmpty(), "Duzenleme dialogu acik degil");
            fillExact("fatura onay limiti", limit);
            if (cur.equals("-")) {
                Object c = kit.js(JS93 + "var f=fx('para birimi');if(!f)return 'YOK';f.selectedItem=null;f.value='';f.dispatchEvent(new CustomEvent('change',{bubbles:true}));return 'temizlendi deger='+f.value;");
                kit.note("Para birimi temizleme: " + c);
            } else if (!cur.equals("=")) {
                Object in = kit.js(JS93 + "var f=fx('para birimi');return f?(f.inputElement||f.querySelector('input')):null;");
                Assert.assertTrue(in instanceof WebElement, "Para birimi alani yok");
                WebElement e = (WebElement) in;
                kit.js("arguments[0].scrollIntoView({block:'center'});", e);
                e.click();
                e.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
                e.sendKeys(cur);
                ReproKit.sleep(1200);
                e.sendKeys(org.openqa.selenium.Keys.ENTER);
                ReproKit.sleep(800);
            }
            if (!mission.equals("=")) {
                fillExact("firmadaki gorevi", mission);
            }
            ReproKit.sleep(600);
            String f = fields93();
            kit.evidence("Kaydet oncesi alanlar: " + f);
            closeToasts93();
            kit.shot("x6093_kaydet_oncesi_" + expect + "_" + limit.replaceAll("[^0-9a-zA-Z]+", "_"));
            Assert.assertTrue(clickButton("kaydet") || clickButton("guncelle"), "Kaydet butonu yok: " + visibleButtons());
            ReproKit.sleep(1500);
            String conf = "";
            if (true) { // Kaydet once onay sorar (AddEditUserDialog.55), dogrulama Evet sonrasi calisir
                conf = confirmClick("evet");
                kit.evidence("Onay dialogu: " + conf);
            }
            String toast = kit.pollToast(expect.equals("hata-sayi") ? "negatif olmayan" : expect.equals("hata-para") ? "para birimi secilmelidir" : "talebiniz", 12);
            kit.evidence("Bildirim: " + toast);
            ReproKit.sleep(1500);
            kit.shot("x6093_kaydet_sonrasi_" + expect + "_" + limit.replaceAll("[^0-9a-zA-Z]+", "_"));
            Map<String, String> after = u93(target);
            kit.evidence("appuser " + target + " once: limit=" + before.get("invoiceapprovallimit") + " " + before.get("currency") + " gorev=" + before.get("mission")
                    + " | sonra: limit=" + after.get("invoiceapprovallimit") + " " + after.get("currency") + " gorev=" + after.get("mission"));
            List<Map<String, String>> ua = kit.db("SELECT id,userid,action,actionstatus,errormessage AS detay FROM useractions WHERE id>? AND (action ILIKE 'Kullan%' OR errormessage ILIKE '%onay limiti%') ORDER BY id", x93Ua);
            kit.dumpRows("useractions (yeni)", ua);
            List<Map<String, String>> uc = kit.db("SELECT id,checkstate,actiontype,mission,approleid,createduserid FROM appusercheck WHERE id>? ORDER BY id", ucBase);
            kit.dumpRows("appusercheck (yeni)", uc);
            String uaAll = ua.toString();
            switch (expect) {
                case "hata-sayi":
                case "hata-para":
                    String want = expect.equals("hata-sayi") ? "negatif olmayan bir sayi olmalidir" : "para birimi secilmelidir";
                    kit.check("6093", "'" + limit + "'/" + cur + ": uyari '" + want + "'", ReproKit.fold(toast).contains(want), toast);
                    kit.check("6093", "'" + limit + "'/" + cur + ": DB limit/para birimi DEGISMEDI",
                            String.valueOf(before.get("invoiceapprovallimit")).equals(String.valueOf(after.get("invoiceapprovallimit")))
                                    && String.valueOf(before.get("currency")).equals(String.valueOf(after.get("currency"))), "");
                    kit.check("6093", "'" + limit + "'/" + cur + ": kayit/onay talebi olusmadi", uc.isEmpty() && !ReproKit.fold(uaAll).contains("onay limiti"), "uc=" + uc.size());
                    kit.check("6093", "'" + limit + "'/" + cur + ": dialog acik kaldi", !overlayText().isEmpty(), "");
                    return;
                default:
                    break;
            }
            String wantLimit = limit.trim().isEmpty() ? null : new java.math.BigDecimal(limit.trim()).toPlainString();
            String gotLimit = after.get("invoiceapprovallimit") == null ? null : new java.math.BigDecimal(after.get("invoiceapprovallimit")).toPlainString();
            kit.check("6093", "onay talebi bildirimi ('guncelleme talebiniz alinmistir')", ReproKit.fold(toast).contains("talebiniz"), toast);
            kit.check("6093", "maker-checker: yeni PENDING EDIT onay kaydi", uc.size() == 1 && "PENDING".equals(uc.get(0).get("checkstate")) && "EDIT".equals(uc.get(0).get("actiontype")), uc.toString());
            if (expect.startsWith("kaydedildi")) {
                kit.check("6093", "DB appuser limit dogrudan yazildi (" + wantLimit + ")", String.valueOf(wantLimit).equals(String.valueOf(gotLimit)), "db=" + gotLimit);
                if (wantLimit != null) {
                    kit.check("6093", "DB appuser para birimi = " + cur, cur.equals(after.get("currency")), "db=" + after.get("currency"));
                }
                String oldTxt = before.get("invoiceapprovallimit") == null ? "-" : new java.math.BigDecimal(before.get("invoiceapprovallimit")).toPlainString();
                String det = ReproKit.fold(uaAll);
                kit.check("6093", "useractions: 'Fatura onay limiti degisti. Eski: " + oldTxt + " ... Yeni: " + (wantLimit == null ? "-" : wantLimit) + "' + kullanici adi",
                        det.contains("fatura onay limiti degisti") && det.contains("eski: " + oldTxt) && det.contains("yeni: " + (wantLimit == null ? "-" : wantLimit))
                                && det.contains(ReproKit.fold(after.get("name"))), "");
                if (!mission.equals("=")) {
                    kit.check("6093", "maker-checker: gorev degisikligi appuser'a YAZILMADI (onaya dustu)", String.valueOf(before.get("mission")).equals(String.valueOf(after.get("mission"))), "db gorev=" + after.get("mission"));
                    kit.check("6093", "maker-checker: gorev degisikligi onay kaydinda (" + mission + ")", !uc.isEmpty() && mission.equals(uc.get(0).get("mission")), uc.toString());
                }
            } else if (expect.equals("para-degismedi")) {
                kit.evidence("GOZLEM yalniz para birimi degisikligi: DB para birimi " + before.get("currency") + " -> " + after.get("currency") + ", limit " + before.get("invoiceapprovallimit") + " -> " + after.get("invoiceapprovallimit"));
                kit.warn("6093", "yalniz para birimi degisikligi (" + before.get("currency") + "->" + cur + ") DB'ye yazildi mi", "db=" + after.get("currency") + " useractions limit kaydi=" + ReproKit.fold(uaAll).contains("onay limiti"));
            }
            // temizlik: testin urettigi PENDING onay kaydi (DUZENLE'yi gizler)
            int del = dbWrite93("DELETE FROM appusercheck WHERE id>? AND checkstate='PENDING' AND buyerid=2", ucBase);
            kit.evidence("Temizlik: test PENDING appusercheck silindi = " + del);
        });
    }

    @When("[v2m] 6093 limit {string} {string} DB'den geri yazilir")
    public void x6093GeriYaz(String limit, String cur) throws Exception {
        step("6093 596 limit geri yazma " + limit + " " + cur, false, () -> {
            int n = dbWrite93("UPDATE appuser SET invoiceapprovallimit=?, currency=? WHERE id=596", new java.math.BigDecimal(limit), cur);
            kit.evidence("appuser 596 geri yazildi n=" + n + " -> " + kit.db("SELECT invoiceapprovallimit,currency FROM appuser WHERE id=596"));
            if (x93Uc >= 0) {
                kit.evidence("Kalan test appusercheck: " + kit.db("SELECT count(*) AS c FROM appusercheck WHERE id>?", x93Uc));
            }
        });
    }
}
