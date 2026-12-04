package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * OP#6074 Admin Raporlar: cok filtrede Filtrele/Indir gorunurlugu. Tek seferlik test; Repro6107Base yardimcilarini
 * (setShell, openRaporlarNew, waitIdle, OV) kullanir. Konfigurasyondaki admin ile giris (parola kanita yazilmaz).
 */
public class Repro6074StepDefs extends Repro6107Base {

    private static final String RUN = "20261126";
    private static final int[][] SIZES = {{1920, 1080}, {1366, 768}};
    private static final String[] TABS = {"cari hesap", "teklif talepleri"};
    private static String prevShell6074;

    /** args[0]=true yeni kabuk. Buton/etiket olcumu: viewport icinde mi, merkez noktasinda gercekten o eleman mi. */
    private static final String JS_MEASURE = "var nw=arguments[0];var o={iw:window.innerWidth,ih:window.innerHeight,"
            + "docSW:document.documentElement.scrollWidth,bodySW:document.body.scrollWidth};"
            + "function inOv(e){return !!e.closest('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay');}"
            + "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "function hit(e){var r=e.getBoundingClientRect();var x=r.left+r.width/2,y=r.top+r.height/2;"
            + "if(x<0||y<0||x>window.innerWidth||y>window.innerHeight)return false;var h=document.elementFromPoint(x,y);"
            + "return !!h&&(h===e||e.contains(h)||h.contains(e));}"
            + "function M(e){var r=e.getBoundingClientRect();return {txt:T(e).substring(0,40),l:Math.round(r.left),r:Math.round(r.right),"
            + "t:Math.round(r.top),inVp:r.left>=0&&r.right<=window.innerWidth+1,hit:hit(e)};}"
            + "var btns,tags;if(nw){var n=document.querySelector('.dsn-navbar');"
            + "btns=n?Array.from(n.querySelectorAll('.dsn-navbar__search-row .dsn-navbar-pill-btn')).filter(vis):[];"
            + "tags=n?Array.from(n.querySelectorAll('.dsn-navbar-tag')).filter(vis):[];"
            + "o.navSW=n?n.scrollWidth:0;o.navCW=n?n.clientWidth:0;"
            + "var sel=n?Array.from(n.querySelectorAll('.dsn-navbar__action-row vaadin-select,.dsn-navbar__action-row [class*=static-select]')).filter(vis):[];o.combo=sel.map(M);}"
            + "else{btns=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(b){if(inOv(b))return false;var t=fold(b.textContent);"
            + "return t==='filtrele'||t.indexOf('indir')>=0;});tags=Array.from(document.querySelectorAll('.filter-item-box')).filter(vis).filter(function(e){return !inOv(e);});"
            + "var fl=document.querySelector('.filter-layout');if(fl){var cs=getComputedStyle(fl);o.flWrap=cs.flexWrap;o.flWS=cs.whiteSpace;o.flRight=Math.round(fl.getBoundingClientRect().right);"
            + "var p=fl.parentElement;var cb=p?Array.from(p.querySelectorAll('vaadin-select,vaadin-combo-box')).filter(vis):[];o.combo=cb.map(M);}}"
            + "o.btns=btns.map(M);var tops={};tags.forEach(function(e){tops[Math.round(e.getBoundingClientRect().top/4)]=1;});"
            + "o.tagCount=tags.length;o.tagRows=Object.keys(tops).length;o.tagMaxRight=tags.reduce(function(m,e){return Math.max(m,Math.round(e.getBoundingClientRect().right));},0);"
            + "o.tagsOut=tags.filter(function(e){return !hit(e);}).length;return o;";

    private boolean newShellExpected;

    @Before(value = "@repro-6074", order = 0)
    public void prepare6074(Scenario sc) throws IOException {
        kit = new ReproKit("R6074",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_6074_" + RUN),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_6074.md"));
        kit.prepare("6074 " + sc.getName(), false);
        seq = nextSeq();
    }

    @When("[6074] on durum DB'den okunur")
    public void onDurum() throws Exception {
        step("On durum: appsettings okunur", true, () -> {
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key"));
            if (prevShell6074 == null) {
                prevShell6074 = shellDb();
            }
            newShellExpected = shellDb().toUpperCase().contains("ADMIN");
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShell6074 + "' su an='" + shellDb() + "' -> yeni kabuk bekleniyor=" + newShellExpected);
        });
    }

    @When("[6074] NEW_SHELL_USER_TYPES {string} yapilir")
    public void shell(String want) throws Exception {
        step("Admin Web Ayarlari: NEW_SHELL_USER_TYPES='" + want + "'", true, () -> {
            setShell(want);
            newShellExpected = want.toUpperCase().contains("ADMIN");
        });
    }

    @When("[6074] admin giris yapar")
    public void giris() throws Exception {
        step("Admin giris + kabuk tipi dogrulama", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2500);
            waitIdle(20);
            kit.check("kurulum", "Kabuk tipi beklenen (" + (newShellExpected ? "yeni" : "eski") + ")", newShellExpected == isNewShell(), "isNewShell=" + isNewShell());
        });
    }

    @When("[6074] Raporlar sekmelerinde cok filtre uygulanir ve butonlar 1920 ve 1366 genislikte olculur")
    public void raporlar() throws Exception {
        String k = newShellExpected ? "yeni" : "eski";
        step("[" + k + "] Raporlar acilir", true, () -> Assert.assertTrue(openRaporlar(), "Raporlar acilamadi"));
        for (String tab : TABS) {
            step("[" + k + "] Raporlar > " + tab + ": sekme + Filtrele + cok filtre + Uygula (1920x1080)", true, () -> {
                resize(1920, 1080);
                Assert.assertTrue(clickTab(tab), "Sekme tiklanamadi: " + tab);
                ReproKit.sleep(2000);
                waitIdle(40);
                applyManyFilters("Raporlar>" + tab);
            });
            for (int[] s : SIZES) {
                step("[" + k + "] Raporlar > " + tab + ": olcum " + s[0] + "x" + s[1], false, () -> measure("Raporlar>" + tab, s[0], s[1], true));
            }
            step("[" + k + "] Raporlar > " + tab + ": 1366'da etiket (x) silme", false, () -> deleteTag("Raporlar>" + tab));
        }
        resize(1920, 1080);
    }

    @When("[6074] Firma Listesi ekraninda cok filtre uygulanir ve butonlar olculur")
    public void firmaListesi() throws Exception {
        step("[eski] Firma Listesi acilir + cok filtre", false, () -> {
            resize(1920, 1080);
            boolean ok = clickText("firma listesi");
            if (!ok) {
                ok = clickText("yonetim paneli") && clickText("firma listesi");
            }
            Assert.assertTrue(ok, "Firma Listesi bulunamadi");
            ReproKit.sleep(2500);
            waitIdle(40);
            applyManyFilters("Firma Listesi");
        });
        for (int[] s : SIZES) {
            step("[eski] Firma Listesi olcum " + s[0] + "x" + s[1], false, () -> measure("Firma Listesi", s[0], s[1], false));
        }
        resize(1920, 1080);
    }

    @Then("[6074] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_6074_checks_" + LocalDateTime.now().format(STAMP) + ".json"),
                " \"newShell\": \"" + newShellExpected + "\",\n");
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + kit.checks.size() + " kontrol, " + failed.size() + " FAIL");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        // Gozlem senaryosu: bulgular FAIL olarak raporda; senaryo yalnizca kurulum/temizlik hatasinda kirilir
        List<String> hard = new ArrayList<>();
        for (String f : failed) {
            if (f.contains("kurulum")) {
                hard.add(f);
            }
        }
        Assert.assertTrue(hard.isEmpty(), "Kurulum/temizlik kontrolleri basarisiz:\n - " + String.join("\n - ", hard));
    }

    // ---- yardimcilar ----

    private void resize(int w, int h) {
        d().manage().window().setSize(new Dimension(w, h));
        ReproKit.sleep(1500);
    }

    private boolean openRaporlar() {
        if (newShellExpected) {
            return openRaporlarNew();
        }
        boolean ok = kit.clickElementFromPolled(15, "var a=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent)==='raporlar'&&e.getBoundingClientRect().left<320;});return a.length?a[0]:null;");
        ReproKit.sleep(2500);
        waitIdle(40);
        return ok;
    }

    private boolean clickTab(String tab) {
        return kit.clickElementFromPolled(15, "var t=arguments[0];var all=Array.from(document.querySelectorAll('.dsn-tabbar__item,vaadin-button,vaadin-tab')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&e.getBoundingClientRect().left>=320;});return all.length?all[0]:null;", tab);
    }

    private boolean openFilterDialog() {
        boolean ok = newShellExpected
                ? kit.clickElementFromPolled(10, "var b=Array.from(document.querySelectorAll('.dsn-navbar-pill-btn')).filter(vis).filter(function(e){return fold(e.textContent)==='filtrele';});return b.length?b[0]:null;")
                : clickButton("filtrele");
        return ok && waitFor(OV + "return !!o;", 20);
    }

    private int tagCount() {
        Object n = kit.js(newShellExpected
                ? "return Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-tag')).filter(vis).length;"
                : "return Array.from(document.querySelectorAll('.filter-item-box')).filter(vis).length;");
        return n == null ? 0 : ((Number) n).intValue();
    }

    @SuppressWarnings("unchecked")
    private void applyManyFilters(String label) {
        int before = tagCount();
        Assert.assertTrue(openFilterDialog(), label + ": Filtre dialogu acilmadi");
        ReproKit.sleep(1200);
        kit.shot(label.replaceAll("[^A-Za-z]", "_") + "_dialog_bos");
        kit.note(label + " dialog alanlari: " + kit.js(OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-checkbox,vaadin-radio-group,vaadin-multi-select-combo-box,vaadin-combo-box,vaadin-select,vaadin-text-field,vaadin-big-decimal-field,vaadin-number-field,vaadin-date-picker'))"
                + ".filter(vis).map(function(e){return e.localName.replace('vaadin-','')+':'+fold(dl(e)||e.textContent||'').substring(0,30);}).join(' | ');"));
        int clicks = 0;
        // 1) isaretlenmemis tum checkbox'lar
        List<Object> cbs = (List<Object>) kit.js(OV + "if(!o)return [];return Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(c){return !c.checked&&!c.disabled&&fold(c.textContent).indexOf('tumu')<0;});");
        for (Object c : cbs) {
            clicks += safeClick((WebElement) c) ? 1 : 0;
        }
        // 2) her radyo grubunda 'e-fatura' varsa o, yoksa ilk isaretsiz ve 'tumu' olmayan
        List<Object> rgs = (List<Object>) kit.js(OV + "if(!o)return [];return Array.from(o.querySelectorAll('vaadin-radio-group')).filter(vis).map(function(g){var rs=Array.from(g.querySelectorAll('vaadin-radio-button')).filter(vis);"
                + "var e=rs.filter(function(r){return fold(r.textContent)==='e-fatura';})[0]||rs.filter(function(r){return !r.checked&&fold(r.textContent).indexOf('tum')<0;})[0];return e||null;}).filter(function(x){return x;});");
        for (Object r : rgs) {
            clicks += safeClick((WebElement) r) ? 1 : 0;
        }
        // 3) coklu secim kutulari: ac, gorunen tum ogeleri sec
        List<Object> ms = (List<Object>) kit.js(OV + "if(!o)return [];return Array.from(o.querySelectorAll('vaadin-multi-select-combo-box')).filter(vis);");
        for (Object m : ms) {
            try {
                kit.js("arguments[0].scrollIntoView({block:'center'});arguments[0].opened=true;", m);
                ReproKit.sleep(900);
                List<Object> items = (List<Object>) kit.js("return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(i){return !i.hasAttribute('selected');}).slice(0,8);");
                for (Object it : items) {
                    clicks += safeClick((WebElement) it) ? 1 : 0;
                    ReproKit.sleep(250);
                }
                kit.js("arguments[0].opened=false;", m);
                ReproKit.sleep(400);
            } catch (RuntimeException e) {
                kit.note("multi-select hata: " + e.getMessage());
            }
        }
        // 4) 'min' iceren tutar alanlarina 1
        List<Object> mins = (List<Object>) kit.js(OV + "if(!o)return [];return Array.from(o.querySelectorAll('vaadin-text-field,vaadin-big-decimal-field,vaadin-number-field')).filter(vis)"
                + ".filter(function(f){var l=fold(dl(f)||f.placeholder||'');return (l==='min'||l.indexOf('en az')>=0)&&!(f.value);}).slice(0,8).map(function(f){return f.inputElement||f.querySelector('input');});");
        for (Object in : mins) {
            try {
                setValue((WebElement) in, "1");
                clicks++;
            } catch (RuntimeException e) {
                kit.note("min alani hata: " + e.getMessage());
            }
        }
        kit.note(label + ": dialogda " + clicks + " secim yapildi");
        kit.shot(label.replaceAll("[^A-Za-z]", "_") + "_dialog_dolu");
        Assert.assertTrue(kit.clickElementFromPolled(10, OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return !e.disabled;});var b=bs.filter(function(e){return fold(e.textContent)==='uygula';});if(!b.length)b=bs.filter(function(e){var t=fold(e.textContent);return t==='filtrele'||t==='ara';});return b.length?b[b.length-1]:null;"),
                label + ": Uygula tiklanamadi");
        boolean closed = waitFor(OV + "return !o;", 30);
        kit.note(label + ": dialog kapandi=" + closed + " toast=" + kit.toasts());
        if (!closed) {
            kit.note(label + ": acik overlay metni: " + ReproKit.abbreviate(overlayText(), 400));
            confirmClick("kapat");
            ReproKit.sleep(1000);
        }
        ReproKit.sleep(2000);
        waitIdle(40);
        int after = tagCount();
        kit.check("veri", label + ": 10+ filtre etiketi olustu", after >= 10, "oncesi=" + before + " sonrasi=" + after);
    }

    private boolean safeClick(WebElement e) {
        try {
            kit.js("arguments[0].scrollIntoView({block:'center'});", e);
            e.click();
            ReproKit.sleep(200);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private void measure(String label, int w, int h, boolean expectDownload) {
        resize(w, h);
        kit.js("window.scrollTo(0,0);");
        ReproKit.sleep(800);
        Map<String, Object> m = (Map<String, Object>) kit.js(JS_MEASURE, newShellExpected);
        kit.evidence("OLCUM[" + label + " " + w + "x" + h + "] " + m);
        String sfx = " [" + label + " " + w + "px]";
        List<Map<String, Object>> btns = (List<Map<String, Object>>) m.get("btns");
        boolean hasFilter = false;
        boolean hasIndir = false;
        for (Map<String, Object> b : btns) {
            String t = ReproKit.fold(String.valueOf(b.get("txt")));
            boolean ok = Boolean.TRUE.equals(b.get("inVp")) && Boolean.TRUE.equals(b.get("hit"));
            if (t.equals("filtrele")) {
                hasFilter = true;
                kit.check("AC1", "'Filtrele' gorunur ve tiklanabilir" + sfx, ok, String.valueOf(b));
            } else if (t.contains("indir")) {
                hasIndir = true;
                kit.check("AC1", "'" + b.get("txt") + "' gorunur ve tiklanabilir" + sfx, ok, String.valueOf(b));
            }
        }
        kit.check("AC1", "'Filtrele' butonu DOM'da" + sfx, hasFilter, "btns=" + btns);
        if (expectDownload) {
            kit.check("AC1", "Indir butonu DOM'da" + sfx, hasIndir, "btns=" + btns);
        }
        Object combo = m.get("combo");
        if (combo instanceof List) {
            for (Map<String, Object> c : (List<Map<String, Object>>) combo) {
                kit.check("AC1", "Filtre secim kutusu gorunur" + sfx, Boolean.TRUE.equals(c.get("inVp")) && Boolean.TRUE.equals(c.get("hit")), String.valueOf(c));
            }
        }
        long iw = ((Number) m.get("iw")).longValue();
        long docSW = ((Number) m.get("docSW")).longValue();
        long tagRows = ((Number) m.get("tagRows")).longValue();
        long tagCount = ((Number) m.get("tagCount")).longValue();
        long tagsOut = ((Number) m.get("tagsOut")).longValue();
        kit.check("AC2", "Sayfada yatay tasma yok (scrollWidth<=innerWidth)" + sfx, docSW <= iw + 1, "docSW=" + docSW + " iw=" + iw);
        kit.check("AC2", "Etiketlerin hepsi ekranda (alt satira gecti / sigdi)" + sfx, tagCount > 0 && tagsOut == 0,
                "etiket=" + tagCount + " satir=" + tagRows + " ekranDisi=" + tagsOut + " enSag=" + m.get("tagMaxRight") + " flexWrap=" + m.get("flWrap"));
        kit.shot(label.replaceAll("[^A-Za-z]", "_") + "_" + w);
    }

    private void deleteTag(String label) {
        resize(1366, 768);
        int before = tagCount();
        Object x = kit.js(newShellExpected
                ? "var t=Array.from(document.querySelectorAll('.dsn-navbar .dsn-navbar-tag')).filter(vis);var e=t[t.length-1];if(!e)return null;return e.querySelector('vaadin-button,button,img,[class*=close],[class*=remove]')||e;"
                : "var t=Array.from(document.querySelectorAll('.filter-item-box')).filter(vis);var e=t[t.length-1];if(!e)return null;return e.querySelector('vaadin-button')||null;");
        boolean clicked = false;
        String err = "";
        if (x instanceof WebElement) {
            try {
                ((WebElement) x).click(); // gercek kullanici tiklamasi: ekran disindaysa/ortuluyse hata verir
                clicked = true;
            } catch (RuntimeException ex) {
                err = ex.getClass().getSimpleName() + ": " + ReproKit.abbreviate(String.valueOf(ex.getMessage()), 160);
            }
        }
        ReproKit.sleep(2000);
        waitIdle(30);
        int after = tagCount();
        kit.check("AC3", "Son etiketin (x) butonu tiklanabilir ve etiket silinir [" + label + " 1366px]", clicked && after < before,
                "oncesi=" + before + " sonrasi=" + after + " tiklandi=" + clicked + " " + err);
        kit.shot(label.replaceAll("[^A-Za-z]", "_") + "_x_sil");
    }
}
