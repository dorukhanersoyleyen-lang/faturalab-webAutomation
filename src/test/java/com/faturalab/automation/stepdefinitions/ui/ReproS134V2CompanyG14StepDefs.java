package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import com.faturalab.automation.pages.AdminPanelPage;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Sprint 134 QA Grup 14: DTS dialoglari. #6299 CompanyCalculateBatchDetailDialogV2 (Toplu Islem Hesaplama Bilgileri) ve
 * #6315 CompanyBatchDetailDialogV2 (Toplu Islem Bilgileri). Tek seferlik, commit edilmez.
 * GLOBAL ayar yazar (NEW_SHELL_USER_TYPES gecici COMPANY) ve firma 998'de taze bir DRAFT DTS (3 faturali) uretir;
 * Devam Et akisi dts satirini degistirir, satir anlik goruntuden geri yuklenir. Hepsi @After ile geri alinir.
 */
public class ReproS134V2CompanyG14StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup14");
    private static final String NL = System.lineSeparator();
    private static final long COMPANY_ID = 998L;
    private static final String[] FIRM = {"998", "Test Otomasyon Sa", "test otomasyon sadece tedarikci"};
    private static final String SIDEBAR_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).filter(function(e){return e.children.length===0||/item$/.test((e.className||'').split(' ')[0]);})"
            + ".map(function(e){return (e.className||'').split(' ')[0].replace('dasein-sidebar-menu-','')+':'+T(e).substring(0,40);}).join(' | ');";
    private static final String ITEMS_JS = "return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');";
    private static final String PICK_JS = "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){var t=fold(e.textContent);return t==='company'||t==='tedarikci'||t==='ticari isletme';});";
    private static final String ROWS_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return '[]';"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "return JSON.stringify(rows.map(function(r,i){var cs=Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?T(c):'';});"
            + "var git=Array.from(r.querySelectorAll('td')).some(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c&&Array.from(c.querySelectorAll('vaadin-button')).some(function(b){return T(b).toUpperCase().replace('İ','I')==='GIT';});});"
            + "return {i:i,git:git,cells:cs};}));";
    private static final String CLICK_GIT_JS = "var idx=arguments[0];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});var r=rows[idx];if(!r)return null;"
            + "var tds=Array.from(r.querySelectorAll('td'));for(var k=0;k<tds.length;k++){var s=tds[k].querySelector('slot');var c=s?s.assignedElements()[0]:null;if(!c)continue;"
            + "var b=Array.from(c.querySelectorAll('vaadin-button')).filter(function(x){return (x.textContent||'').trim().toUpperCase().replace('İ','I')==='GIT';})[0];"
            + "if(b){b.scrollIntoView({block:'center'});return b;}}return null;";
    private static final String LEGACY_FIND_JS = "var t=arguments[0];var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.innerText||e.textContent)===t;});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c[0];";

    private boolean rolledBack;
    private String prevShellVal = "";
    private String lib;
    private String curFirm = "";
    private String menuCur = "";

    // ------------------------------------------------------------------ yasam dongusu

    @Before(value = "@repro-s134-v2-company-g14", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g14.md"));
        kit.prepare("s134-v2-company-g14 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
        try (InputStream in = ReproS134V2CompanyG14StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g14", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack) {
                kit.progress("@After: kabuk ayari geri aliniyor");
                doRollback();
            }
            restoreFresh();
        } catch (Throwable t) {
            kit.progress("@After GERI ALMA HATASI: " + t);
        }
    }
    private void st(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = String.valueOf(++seq);
        kit.noFinalShot = true;
        kit.progress("ADIM " + sid + " basladi: " + title);
        kit.runStep(sid, title, critical, body);
        kit.progress("ADIM " + sid + " bitti (" + kit.failures().size() + " FAIL)");
    }

    private void sub(StringBuilder sb, String name, ReproKit.Body b) {
        try {
            b.run();
        } catch (Throwable t) {
            sb.append("!! ALT ADIM HATASI [").append(name).append("]: ").append(t).append(NL);
            kit.warn("g7", name, ReproKit.abbreviate(String.valueOf(t), 300));
            kit.progress("ALT ADIM HATASI " + name + ": " + ReproKit.abbreviate(String.valueOf(t), 200));
        }
    }

    private void snap(String name) throws IOException {
        File src = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
    }

    private Object L(String body, Object... args) {
        return kit.js(lib + body, args);
    }

    private String Ls(String body, Object... args) {
        return String.valueOf(L(body, args));
    }

    private String dbn(String sql, Object... params) {
        try {
            List<Map<String, String>> r = kit.db(sql, params);
            if (r.isEmpty()) {
                return "(bos)";
            }
            return String.valueOf(r.get(0).values().iterator().next());
        } catch (Throwable t) {
            return "SQL HATA: " + ReproKit.abbreviate(String.valueOf(t.getMessage()), 140);
        }
    }

    private void fn(StringBuilder sb, String code, String title, String expected, String actual, String db, String result) {
        sb.append(code).append(" | ").append(title).append(" | BEKLENEN: ").append(expected)
                .append(" | GERCEKLESEN: ").append(actual).append(" | DB: ").append(db)
                .append(" | SONUC: ").append(result).append(NL);
    }
    // ------------------------------------------------------------------ kabuk ayari (G3 ile ayni)

    private void doRollback() throws Exception {
        d().manage().window().setSize(new Dimension(1920, 1080));
        kit.note("Rollback oncesi DB degeri='" + shellDb() + "'");
        if (shellDb().equals(prevShellVal)) {
            rolledBack = true;
            return;
        }
        setShellCompany(false);
        rolledBack = shellDb().equals(prevShellVal);
    }

    @When("[S134G14] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shell() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + tedarikci (COMPANY)", true, () -> {
            rolledBack = false;
            setShellCompany(true);
        });
    }

    private void setShellCompany(boolean on) throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        if (isNewShell()) {
            Assert.assertTrue(clickSidebar("yonetim paneli"), "Yonetim Paneli yok");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickSidebar("uygulama ayarlari"), "Uygulama Ayarlari yok");
        } else {
            Assert.assertTrue(clickText("yonetim paneli"), "Yonetim Paneli yok");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickText("uygulama ayarlari"), "Uygulama Ayarlari yok");
        }
        ReproKit.sleep(1500);
        clickText("web uygulama");
        ReproKit.sleep(1000);
        Object box = kit.js("return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box')).filter(function(x){return fold(x.label)==='" + SHELL_LABEL + "';})[0]||null;");
        Assert.assertTrue(box instanceof WebElement, "Kullanici Tipleri alani yok");
        String chipsJs = "var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();";
        kit.note("Alan onceki durum: " + kit.js(chipsJs, box));
        kit.js("arguments[0].scrollIntoView({block:'center'});", box);
        Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
        ReproKit.sleep(900);
        kit.note("Secenekler: " + kit.js(ITEMS_JS));
        Object cur = kit.js(PICK_JS + "return it.length?(it[0].hasAttribute('selected')||it[0].getAttribute('aria-selected')==='true'):null;");
        Assert.assertNotNull(cur, "COMPANY/Tedarikci secenegi listede yok");
        if (Boolean.TRUE.equals(cur) != on) {
            Assert.assertTrue(kit.clickElementFromPolled(10, PICK_JS + "return it.length?it[0]:null;"), "COMPANY secenegi tiklanamadi");
            ReproKit.sleep(700);
        }
        kit.js("arguments[0].opened=false;", box);
        ReproKit.sleep(500);
        kit.note("Alan sonraki durum: " + kit.js(chipsJs, box));
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' yok");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && (on == shellDb().isEmpty())) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES (on=" + on + ")", on != shellDb().isEmpty(), "deger='" + shellDb() + "'");
    }

    // ------------------------------------------------------------------ firma gecisi (G3 ile ayni akis)

    @When("[S134G14] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (Test Otomasyon Sadece Tedarikci)", true, () -> switchFirmRetry(true));
    }

    private void switchFirm(String[] f) throws Exception {
        switchFirm(f, true);
    }

    private void switchFirm(String[] f, boolean requireNewShell) throws Exception {
        menuCur = "";
        {
            d().manage().window().setSize(new Dimension(1920, 1080));
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2000);
            RoleSessionManager.clearSession(RoleSessionManager.Role.COMPANY);
            new AdminPanelPage(d()).clickSidebarItem("Kullanıcılar");
            waitIdle(20);
            kit.js("var kw='ticari isletme';var b=Array.from(document.querySelectorAll('vaadin-button')).filter(function(e){return fold(e.textContent)===kw;})[0];if(b)b.click();return !!b;");
            ReproKit.sleep(1500);
            waitIdle(20);
            waitFor("return Array.from(document.querySelectorAll('vaadin-grid-cell-content .filter-header-cell')).length>0;", 25);
            Object hit = kit.js("var hs=document.querySelectorAll('vaadin-grid-cell-content .filter-header-cell');for(var h of hs){var te=h.querySelector('span.filter-text');var t=fold((te?te.textContent:h.textContent)||'');if(t==='ticari isletme'){(h.querySelector('span.filter-icon')||h).click();return t;}}return null;");
            Assert.assertNotNull(hit, "Ticari Isletme filtre basligi yok");
            Assert.assertTrue(waitFor("return !!document.querySelector('vaadin-dialog-overlay.table-filter-dialog');", 10), "Filtre dialogu acilmadi");
            kit.js("var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var cells=Array.from(dlg.querySelectorAll('vaadin-grid.check-table vaadin-grid-cell-content'));"
                    + "var idx=cells.findIndex(function(c){return (c.textContent||'').indexOf('münü seç')>=0;});if(idx<1)return 'yok';var cb=cells[idx-1].querySelector('vaadin-checkbox,input[type=checkbox]');if(cb&&cb.checked===true){cb.click();return 'temizlendi';}return 'bos';");
            waitIdle(10);
            kit.js("var s=arguments[0];var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var inp=dlg.querySelector('vaadin-text-field[label=\"Ara\"] input');"
                    + "if(!inp){var is=Array.from(dlg.querySelectorAll('input[type=\"text\"], input:not([type])'));inp=is.length?is[is.length-1]:null;if(!inp)return false;}inp.focus();inp.value=s;inp.dispatchEvent(new Event('input',{bubbles:true}));inp.dispatchEvent(new Event('change',{bubbles:true}));return true;", f[1]);
            waitIdle(10);
            ReproKit.sleep(1500);
            final String CHK = "var target=arguments[0];var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var cells=Array.from(dlg.querySelectorAll('vaadin-grid.check-table vaadin-grid-cell-content'));"
                    + "var texts=cells.map(function(c){return (c.textContent||'').trim();}).filter(function(x){return x;}).slice(0,15).join(' ; ');"
                    + "var idx=cells.findIndex(function(c){var r=(c.textContent||'');if(r.indexOf('münü seç')>=0)return false;var t=fold(r);return t.length>0&&t.indexOf(target)>=0;});"
                    + "if(idx<1)return 'YOK: '+texts;var cb=cells[idx-1].querySelector('vaadin-checkbox,input[type=checkbox]');if(!cb)return 'cb yok';if(cb.checked!==true){cb.click();}return 'OK: '+(cells[idx].textContent||'').trim();";
            Object chk = null;
            for (int tr = 0; tr < 8; tr++) {
                chk = kit.js(CHK, f[2]);
                if (String.valueOf(chk).startsWith("OK")) {
                    break;
                }
                kit.note("Filtre deneme " + tr + ": " + chk);
                ReproKit.sleep(1500);
            }
            kit.note("Firma filtre secimi: " + chk);
            Assert.assertTrue(String.valueOf(chk).startsWith("OK"), "Firma filtrede bulunamadi: " + chk);
            waitIdle(10);
            kit.js("var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var b=Array.from(dlg.querySelectorAll('vaadin-button,button')).filter(function(x){return (x.textContent||'').trim()==='Tamam';})[0];if(b)b.click();return !!b;");
            waitIdle(15);
            ReproKit.sleep(2000);
            String rows = String.valueOf(kit.js(ROWS_JS));
            kit.note("Kullanicilar satirlari (filtre sonrasi): " + ReproKit.abbreviate(rows, 600));
            Object pick = kit.js("var rs=JSON.parse(arguments[0]);var best=-1;for(var i=0;i<rs.length;i++){if(!rs[i].git)continue;var t=fold(rs[i].cells.join(' | '));"
                    + "if((t.indexOf('aktif')>=0||t.indexOf('active')>=0)&&t.indexOf('pasif')<0&&t.indexOf('passive')<0&&t.indexOf('inactive')<0){best=i;break;}}"
                    + "if(best<0){for(var j=0;j<rs.length;j++){if(rs[j].git){best=j;break;}}}return best;", rows);
            int pi = pick instanceof Number ? ((Number) pick).intValue() : -1;
            kit.note("Secilen satir indeksi=" + pi);
            Assert.assertTrue(pi >= 0, "GIT'li satir yok");
            Assert.assertTrue(kit.clickElementFromPolled(10, CLICK_GIT_JS, pi), "GIT tiklanamadi");
            ReproKit.sleep(1000);
            kit.note("GIT onay dialogu: " + confirmClick("evet"));
            ReproKit.sleep(2500);
            waitIdle(30);
            curFirm = f[0];
            if (!requireNewShell) {
                ReproKit.sleep(4000);
                waitIdle(30);
                kit.note("Firma=" + f[0] + " ESKI KABUK bekleniyor; isNewShell=" + isNewShell());
                Assert.assertFalse(isNewShell(), "Eski kabuk bekleniyordu ama yeni kabuk geldi");
                return;
            }
            boolean nw = waitFor("return !!document.querySelector('.dasein-sidebar')||!!document.querySelector('.dsn-navbar');", 30);
            kit.note("Firma=" + f[0] + " isNewShell=" + isNewShell());
            Assert.assertTrue(nw && isNewShell(), "Yeni kabuk gelmedi");
        }
    }
    // ------------------------------------------------------------------ menu / sekme / bekleme

    private boolean sidebarHas(String fold) {
        return Boolean.TRUE.equals(kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).some(function(e){return fold(e.innerText||e.textContent)===t;});", fold));
    }

    private boolean openMenu(String menu) {
        if (!sidebarHas(menu)) {
            String heads = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar [class*=\"heading\"],[class*=\"dasein-sidebar-menu\"] [class*=\"heading\"]')).filter(vis).map(function(e){return fold(e.textContent);}).filter(function(x,i,a){return x&&a.indexOf(x)===i;}).join('|');"));
            kit.note("Sidebar ust gruplar: " + heads);
            for (String top : heads.split("[|]")) {
                if (!top.isEmpty() && !sidebarHas(menu)) {
                    clickSidebar(top);
                    ReproKit.sleep(900);
                }
            }
        }
        kit.note("Sidebar (acik): " + kit.js(SIDEBAR_JS));
        return sidebarHas(menu) && clickSidebar(menu);
    }

    private void waitGridData(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            Object ok = kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return false;"
                    + "var c=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(x){return (x.innerText||'').trim();}).filter(function(x){return x.length;});"
                    + "var b=fold(document.body.innerText);return c.length>12||b.indexOf('kayit bulunamadi')>=0||b.indexOf('kayit yok')>=0||b.indexOf('veri bulunamadi')>=0;");
            if (Boolean.TRUE.equals(ok)) {
                return;
            }
            ReproKit.sleep(700);
        }
        kit.note("waitGridData zaman asimi (bos/yavas olabilir)");
    }

    private void openScreen(String menu) {
        d().manage().window().setSize(new Dimension(1920, 1080));
        if (!menu.equals(menuCur)) {
            Assert.assertTrue(openMenu(menu), "Menu bulunamadi/tiklanamadi: " + menu);
            menuCur = menu;
            ReproKit.sleep(2500);
            waitIdle(40);
        }
    }

    // ------------------------------------------------------------------ G14 yardimcilari

    private static final String OVC_JS = "return Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis).length;";
    private static final String OV_BTN_EXACT = OV + "if(!o)return null;var w=arguments[0];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===w&&!e.disabled;});return bs.length?bs[bs.length-1]:null;";
    private static final String OV_X = OV + "if(!o)return null;var b=o.querySelector('.dsn-dialog__close-icon button')||o.querySelector('.dsn-dialog__close-icon vaadin-button')||o.querySelector('.dsn-dialog__close-icon');return b;";
    private static final String OV_TITLE = OV + "if(!o)return '';var t=o.querySelector('.dsn-dialog__title');return t?(t.textContent||'').trim():(o.textContent||'').replace(/\\s+/g,' ').trim().substring(0,70);";
    private static final String OV_TEXT = OV + "return o?(o.innerText||o.textContent||'').replace(/\\s+/g,' ').trim():'';";
    private static final String ROW_BTN_JS = "var ref=arguments[0];var g=G();if(!g)return null;var rs=rowEls(g);for(var i=0;i<rs.length;i++){var cs=cellsOf(rs[i]);var txt=cs.map(function(c){return c?T(c):'';}).join(' | ');"
            + "if(txt.indexOf(ref)<0)continue;for(var k=0;k<cs.length;k++){var c=cs[k];if(!c)continue;var b=c.querySelector('vaadin-button,button');if(b&&/^(gozat|devam et)$/.test(fold(T(b)))){b.scrollIntoView({block:'center'});return b;}}}return null;";
    private static final String ROW_TXT_JS = "var ref=arguments[0];var g=G();if(!g)return 'GRID YOK';var rs=rowEls(g);var all=rs.map(function(r){return cellsOf(r).map(function(c){return c?T(c):'';}).join(' | ');});"
            + "var hit=all.filter(function(t){return t.indexOf(ref)>=0;});return hit.length?hit[0]:('YOK; ilk satirlar: '+all.slice(0,4).join(' || '));";
    /** Dialogdaki gi. grid: satir metinleri (JSON). lib ile birlikte calistirilir (T). */
    private static final String OV_ROWS = OV + "if(!o)return '[]';var gi=arguments[0];var g=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis)[gi];if(!g)return '[]';"
            + "var rs=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});rs.sort(function(a,b){return a.getBoundingClientRect().top-b.getBoundingClientRect().top;});"
            + "return JSON.stringify(rs.map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?T(c):'';});}));";
    private static final String OV_HEADS = OV + "if(!o)return '[]';var gi=arguments[0];var g=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis)[gi];if(!g)return '[]';"
            + "var th=Array.from(g.shadowRoot.querySelectorAll('thead tr th'));return JSON.stringify(th.map(function(h){var s=h.querySelector('slot');var c=s?s.assignedElements()[0]:null;var so=c?c.querySelector('vaadin-grid-sorter'):null;return {t:c?T(c):'',sorter:!!so,dir:so?(so.direction||''):''};}));";
    private static final String OV_GRIDS = OV + "if(!o)return 0;return Array.from(o.querySelectorAll('vaadin-grid')).filter(vis).length;";
    private static final String OV_SORT = OV + "if(!o)return 'OVERLAY YOK';var gi=arguments[0],ci=arguments[1];var g=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis)[gi];if(!g)return 'GRID YOK';"
            + "var th=Array.from(g.shadowRoot.querySelectorAll('thead tr th'))[ci];if(!th)return 'SUTUN YOK';var s=th.querySelector('slot');var c=s?s.assignedElements()[0]:null;var so=c?c.querySelector('vaadin-grid-sorter'):null;if(!so)return 'SIRALAYICI YOK';so.click();return 'OK';";
    private static final String OV_GRID_BTN = OV + "if(!o)return null;var hdr=arguments[0],idx=arguments[1];var gs=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis);"
            + "for(var gi=0;gi<gs.length;gi++){var g=gs[gi];var heads=Array.from(g.shadowRoot.querySelectorAll('thead tr th')).map(function(th){var s=th.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?fold(c.innerText||c.textContent):'';}).join('|');"
            + "if(hdr&&heads.indexOf(hdr)<0)continue;var bs=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).filter(function(b){return fold(b.textContent)==='gozat';});"
            + "if(bs.length>idx){bs[idx].scrollIntoView({block:'center'});return bs[idx];}}return null;";
    private static final String OV_ACC = OV + "if(!o)return 'OVERLAY YOK';var i=arguments[0],doClick=arguments[1];var a=Array.from(o.querySelectorAll('.dsn-accordion'))[i];if(!a)return 'ACC YOK';"
            + "if(doClick){var h=a.querySelector('.dsn-accordion__header');if(h)h.click();}return a.classList.contains('dsn-accordion--open')?'ACIK':'KAPALI';";

    private final StringBuilder ay = new StringBuilder();
    private long freshId = -1;
    private String freshRef = "";
    private Map<String, Object> freshSnap;
    private final List<String[]> freshInv = new ArrayList<>();
    private long batchId6315 = -1;
    private Map<String, Object> doneDtsSnap;
    private Map<String, Object> doneBatchSnap;
    private static final long DONE_DTS = 407L;
    private static final String DONE_REF = "DTS_AUTOTEST_1796274234";
    private static final com.fasterxml.jackson.databind.ObjectMapper OM = new com.fasterxml.jackson.databind.ObjectMapper();

    private static String res(String name) throws IOException {
        try (InputStream in = ReproS134V2CompanyG14StepDefs.class.getResourceAsStream("/js/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Map<String, Object> snapRow(String table, long id) throws Exception {
        try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement("SELECT * FROM " + table + " WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                java.sql.ResultSetMetaData md = rs.getMetaData();
                Map<String, Object> m = new java.util.LinkedHashMap<>();
                if (rs.next()) {
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        m.put(md.getColumnName(i), rs.getObject(i));
                    }
                }
                return m;
            }
        }
    }

    private String diffRow(String table, long id, Map<String, Object> snap) throws Exception {
        Map<String, Object> now = snapRow(table, id);
        StringBuilder dd = new StringBuilder();
        for (Map.Entry<String, Object> e : snap.entrySet()) {
            Object a = e.getValue();
            Object b = now.get(e.getKey());
            boolean same = (a == null && b == null) || (a != null && b != null && (a.equals(b)
                    || (a instanceof java.math.BigDecimal && b instanceof java.math.BigDecimal && ((java.math.BigDecimal) a).compareTo((java.math.BigDecimal) b) == 0)));
            if (!same) {
                dd.append(e.getKey()).append(": ").append(a).append(" -> ").append(b).append("; ");
            }
        }
        return dd.length() == 0 ? "fark yok" : dd.toString();
    }

    private void restoreRow(String table, long id, Map<String, Object> snap) throws Exception {
        List<String> cols = new ArrayList<>();
        for (String k : snap.keySet()) {
            if (!k.equals("id")) {
                cols.add(k);
            }
        }
        String sql = "UPDATE " + table + " SET " + cols.stream().map(c -> c + "=?").collect(Collectors.joining(",")) + " WHERE id=?";
        try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            for (String col : cols) {
                ps.setObject(i++, snap.get(col));
            }
            ps.setLong(i, id);
            ps.executeUpdate();
        }
    }

    private void restoreFresh() {
        try {
            if (freshId > 0 && freshSnap != null) {
                String df = diffRow("dts", freshId, freshSnap);
                if (!"fark yok".equals(df)) {
                    restoreRow("dts", freshId, freshSnap);
                    kit.progress("dts " + freshId + " geri yuklendi (fark: " + df + ")");
                }
            }
        } catch (Throwable t) {
            kit.progress("restoreFresh HATASI: " + t);
        }
    }

    private int ovCount() {
        Object o = kit.js(OVC_JS);
        return o instanceof Number ? ((Number) o).intValue() : -1;
    }

    private boolean waitOv(int atLeast, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (ovCount() >= atLeast) {
                ReproKit.sleep(1500);
                waitIdle(15);
                return true;
            }
            ReproKit.sleep(400);
        }
        return false;
    }

    private boolean waitOvBelow(int n, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (ovCount() < n) {
                ReproKit.sleep(800);
                return true;
            }
            ReproKit.sleep(300);
        }
        return false;
    }

    private String closeTop(String how) {
        int before = ovCount();
        switch (how) {
            case "esc":
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                break;
            case "x":
                kit.clickElementFrom(OV_X);
                break;
            default:
                if (!kit.clickElementFrom(OV_BTN_EXACT, "kapat")) {
                    new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                }
        }
        boolean ok = waitOvBelow(before, 10);
        return how + (ok ? ": kapandi (" + before + "->" + ovCount() + ")" : ": KAPANMADI (acik=" + ovCount() + ")");
    }

    private void closeAll() {
        for (int i = 0; i < 5 && ovCount() > 0; i++) {
            closeTop("kapat");
        }
    }

    private String title() {
        return String.valueOf(kit.js(OV_TITLE));
    }

    private String ovText() {
        return String.valueOf(kit.js(OV_TEXT));
    }

    private String dlgDump() throws IOException {
        return String.valueOf(kit.js(res("s134g9_dlg.js")));
    }

    private void evid(String name, String text) {
        kit.writeText(OUT.resolve(name), text);
    }

    private void fn(String code, String title, String expected, String actual, String db, String result) {
        ay.append(code).append(" | ").append(title).append(" | BEKLENEN: ").append(expected)
                .append(" | GERCEKLESEN: ").append(actual).append(" | DB: ").append(db)
                .append(" | SONUC: ").append(result).append(NL);
    }

    private static String money(String v) {
        try {
            return String.format(java.util.Locale.US, "%,.2f", new java.math.BigDecimal(v));
        } catch (Exception e) {
            return String.valueOf(v);
        }
    }

    private static String foldTr(String s) {
        return java.text.Normalizer.normalize(String.valueOf(s).toLowerCase(java.util.Locale.ROOT).replace('ı', 'i'), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private boolean has(String hay, String needle) {
        return foldTr(hay.replace(' ', ' ')).contains(foldTr(needle));
    }

    // ------------------------------------------------------------------ veri hazirligi

    @When("[S134G14] on durum okunur ve veri hazirlanir")
    public void veriHazirla() throws Exception {
        st("On durum + taze 3 faturali DRAFT DTS uretimi (API)", true, () -> {
            prevShellVal = shellDb();
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
            doneDtsSnap = snapRow("dts", DONE_DTS);
            List<Map<String, String>> bs = kit.db("SELECT id FROM batch WHERE dtsid=?", DONE_DTS);
            doneBatchSnap = snapRow("batch", Long.parseLong(bs.get(0).get("id")));
            kit.dumpRows("DTS 407 (COMPLETED) + batch", kit.db("SELECT d.id,d.referenceno,d.status,d.startedon,d.endedon,d.valordate,d.dtsamount,d.batchcount,d.invoicecount,b.id bid,b.batchno,b.batchamount,b.batchparticipationamount,b.invoicecount binv,b.paymentdoccount bdoc,b.averagedueday,b.batchstatustype FROM dts d JOIN batch b ON b.dtsid=d.id WHERE d.id=?", DONE_DTS));
            kit.dumpRows("DTS 407 dbsdocs", kit.db("SELECT id,batchid,docno,duedate,dbsamount,paymentdocid,invoiceid,partnumber,status FROM dbsdocs WHERE dtsid=?", DONE_DTS));
            kit.dumpRows("DTS 407 dtsinvoicematch", kit.db("SELECT id,batchid,paymentdocid,invoiceid,matchedamount,invoiceamount,invoiceduedate,partnumber FROM dtsinvoicematch WHERE dtsid=?", DONE_DTS));

            com.faturalab.automation.api.CompanyBatchApi api = new com.faturalab.automation.api.CompanyBatchApi();
            io.restassured.response.Response r = api.authenticate();
            Assert.assertTrue(r.getStatusCode() == 200 && api.isSuccess(r), "DTS API authenticate basarisiz: " + r.getBody().asString());
            freshRef = com.faturalab.automation.api.CompanyBatchApi.generateUniqueDtsReferenceNo();
            io.restassured.response.Response st = api.startBatch(freshRef, 1, 3, 0);
            Assert.assertTrue(api.isSuccess(st), "batch/start basarisiz: " + st.getBody().asString());
            String batchNo = com.faturalab.automation.api.CompanyBatchApi.generateUniqueBatchNo();
            double[] amounts = {1000.0, 2500.0, 1750.0};
            int[] due = {30, 45, 60};
            int[] ago = {0, 3, 6};
            List<com.faturalab.automation.api.CompanyBatchApi.BatchInvoiceItem> items = new ArrayList<>();
            double total = 0;
            for (int i = 0; i < 3; i++) {
                String no = com.faturalab.automation.api.CompanyBatchApi.generateUniqueInvoiceNo();
                java.time.LocalDate dueDate = com.faturalab.automation.api.CompanyBatchApi.getFutureBusinessDate(due[i]);
                items.add(new com.faturalab.automation.api.CompanyBatchApi.BatchInvoiceItem(no, "E_ARSIV", java.time.LocalDate.now().minusDays(ago[i]),
                        dueDate, amounts[i], amounts[i], amounts[i], amounts[i] / 1.20, "TL", api.getDealerTaxNo()));
                freshInv.add(new String[]{no, String.valueOf(amounts[i])});
                total += amounts[i];
                ReproKit.sleep(1100);
            }
            java.time.LocalDate bd = com.faturalab.automation.api.CompanyBatchApi.getFutureBusinessDate(30);
            io.restassured.response.Response up = api.uploadBatch(freshRef, batchNo, total, bd, bd, items);
            Assert.assertTrue(api.isSuccess(up), "batch/upload basarisiz: " + up.getBody().asString());
            io.restassured.response.Response en = api.endBatch(freshRef, 1, 3, 0);
            Assert.assertTrue(api.isSuccess(en), "batch/end basarisiz: " + en.getBody().asString());
            ReproKit.sleep(3000);
            List<Map<String, String>> f = kit.db("SELECT id FROM dts WHERE referenceno=?", freshRef);
            Assert.assertFalse(f.isEmpty(), "Taze DTS DB'de yok: " + freshRef);
            freshId = Long.parseLong(f.get(0).get("id"));
            freshSnap = snapRow("dts", freshId);
            batchId6315 = Long.parseLong(kit.db("SELECT id FROM batch WHERE dtsid=?", freshId).get(0).get("id"));
            kit.dumpRows("Taze DTS", kit.db("SELECT d.id,d.referenceno,d.status,d.startedon,d.dtsamount,d.batchcount,d.invoicecount,b.id bid,b.batchno,b.batchamount,b.invoicecount binv,b.paymentdoccount bdoc,b.averagedueday,b.batchstatustype FROM dts d JOIN batch b ON b.dtsid=d.id WHERE d.id=?", freshId));
            kit.note("Taze DTS: id=" + freshId + " ref=" + freshRef + " batchNo=" + batchNo + " faturalar=" + freshInv.stream().map(x -> x[0] + "=" + x[1]).collect(Collectors.joining(", ")));
        });
    }

    // ------------------------------------------------------------------ ESKI dialoglar (ayar degismeden)

    @When("[S134G14] firma 998 gecilir eski kabuk")
    public void firmaGecEski() throws Exception {
        st("Firma gecisi: 998 (ESKI KABUK, ayar degismez)", true, () -> switchFirmRetry(false));
    }

    private void switchFirmRetry(boolean requireNewShell) throws Exception {
        try {
            switchFirm(FIRM, requireNewShell);
        } catch (Throwable t) {
            kit.note("Firma gecisi 1. deneme basarisiz: " + ReproKit.abbreviate(String.valueOf(t), 200) + " -> yeniden deneniyor");
            ReproKit.sleep(5000);
            freshLoginPage();
            ReproKit.sleep(3000);
            switchFirm(FIRM, requireNewShell);
        }
    }

    private boolean legacyMenuClick(String fold) {
        for (int pass = 0; pass < 4; pass++) {
            Object el = kit.js(LEGACY_FIND_JS, fold);
            if (el != null) {
                return kit.clickElementFrom(LEGACY_FIND_JS, fold);
            }
            kit.js("Array.from(document.querySelectorAll('[aria-expanded=\"false\"]')).filter(vis).forEach(function(e){try{e.click();}catch(x){}});return 1;");
            ReproKit.sleep(1200);
        }
        return false;
    }

    private void openDtsList(boolean legacy) {
        d().manage().window().setSize(new Dimension(1920, 1080));
        if (legacy) {
            Assert.assertTrue(legacyMenuClick("dogrudan tahsilat sistemi"), "Eski kabukta DTS menusu yok");
        } else {
            menuCur = "";
            Assert.assertTrue(openMenu("dogrudan tahsilat sistemi"), "Yeni kabukta DTS menusu yok");
        }
        ReproKit.sleep(2500);
        waitIdle(40);
        waitGridData(30);
        ReproKit.sleep(1000);
    }

    private boolean clickRow(String ref) {
        kit.note("Liste satiri: " + L(ROW_TXT_JS, ref));
        return kit.clickElementFromPolled(10, lib + ROW_BTN_JS, ref);
    }

    @When("[S134G14] eski dialoglar yakalanir")
    public void eskiDialoglar() throws Exception {
        st("ESKI ekran: #6299 dagitim + toplu islem hesaplama dialogu", false, () -> {
            openDtsList(true);
            Assert.assertTrue(clickRow(DONE_REF), "Eski liste: 407 satiri/buton yok");
            Assert.assertTrue(waitOv(1, 20), "Eski dagitim dialogu acilmadi");
            snap("6299_eski_dts_dagitim");
            evid("6299_eski_dts_dagitim_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            boolean hit = kit.clickElementFromPolled(10, OV_GRID_BTN, "bordro no", 0) || kit.clickElementFromPolled(10, OV_GRID_BTN, "", 0);
            Assert.assertTrue(hit, "Eski dagitim dialogunda bordro GOZAT butonu yok");
            Assert.assertTrue(waitOv(2, 20), "Eski toplu islem hesaplama dialogu acilmadi");
            snap("6299_eski");
            evid("6299_eski_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            kit.note("6299 eski dialog baslik: " + title());
            closeAll();
        });
        st("ESKI ekran: #6315 ayar > detay > toplu islem bilgileri dialogu", false, () -> {
            openDtsList(true);
            Assert.assertTrue(clickRow(freshRef), "Eski liste: taze DTS satiri/buton yok");
            Assert.assertTrue(waitOv(1, 20), "Eski ayar dialogu acilmadi");
            snap("6315_eski_ayar");
            evid("6315_eski_ayar_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            Assert.assertTrue(kit.clickElementFromPolled(10, OV_BTN_EXACT, "devam et"), "Eski ayar dialogunda Devam Et yok");
            kit.note("Eski onay: " + confirmClick("evet"));
            ReproKit.sleep(2500);
            waitIdle(20);
            kit.note("Eski detay dialog baslik: " + title() + " acik=" + ovCount());
            snap("6315_eski_detay");
            evid("6315_eski_detay_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            int n = ovCount();
            Assert.assertTrue(kit.clickElementFromPolled(10, OV_GRID_BTN, "", 0), "Eski detay dialogunda GOZAT yok");
            Assert.assertTrue(waitOv(n + 1, 20), "Eski toplu islem bilgileri dialogu acilmadi");
            snap("6315_eski");
            evid("6315_eski_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            closeAll();
            kit.note("Eski akis DB farki (taze DTS): " + diffRow("dts", freshId, freshSnap));
            restoreFresh();
        });
    }

    // ------------------------------------------------------------------ YENI

    private void sortSweep(String code, int gi, StringBuilder sb) throws Exception {
        String heads = String.valueOf(L(OV_HEADS, gi));
        sb.append("GRID").append(gi).append(" basliklar=").append(heads).append(NL);
        List<Map<String, Object>> hs = OM.readValue(heads, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() { });
        for (int ci = 0; ci < hs.size(); ci++) {
            if (!Boolean.TRUE.equals(hs.get(ci).get("sorter"))) {
                continue;
            }
            String col = String.valueOf(hs.get(ci).get("t"));
            for (String phase : new String[]{"artan", "azalan", "kaldir"}) {
                String clk = String.valueOf(kit.js(OV_SORT, gi, ci));
                ReproKit.sleep(900);
                List<List<String>> rows = OM.readValue(String.valueOf(L(OV_ROWS, gi)), new com.fasterxml.jackson.core.type.TypeReference<List<List<String>>>() { });
                List<Map<String, Object>> hs2 = OM.readValue(String.valueOf(L(OV_HEADS, gi)), new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() { });
                String dirNow = String.valueOf(hs2.get(ci).get("dir"));
                List<String> vals = new ArrayList<>();
                for (List<String> r : rows) {
                    vals.add(ci < r.size() ? r.get(ci) : "");
                }
                boolean asc = true;
                boolean desc = true;
                for (int i = 1; i < vals.size(); i++) {
                    int c = vals.get(i - 1).compareToIgnoreCase(vals.get(i));
                    if (c > 0) {
                        asc = false;
                    }
                    if (c < 0) {
                        desc = false;
                    }
                }
                String exp = phase.equals("artan") ? "asc" : phase.equals("azalan") ? "desc" : "";
                boolean dirOk = foldTr(dirNow).equals(exp) || (exp.isEmpty() && (dirNow.isEmpty() || dirNow.equals("null")));
                boolean orderOk = phase.equals("artan") ? asc : phase.equals("azalan") ? desc : true;
                sb.append("  SIRALA ").append(col).append(" -> ").append(phase).append(" tik=").append(clk).append(" yon=").append(dirNow)
                        .append(" satir=").append(vals.size()).append(" degerler=").append(vals).append(" siraDogru=").append(orderOk).append(" yonDogru=").append(dirOk).append(NL);
                fn(code, "Siralama: " + col + " " + phase, "yon=" + (exp.isEmpty() ? "yok" : exp) + ", satirlar sirali", "yon=" + dirNow + ", satir=" + vals.size() + (vals.size() < 2 ? " (tek satir, sira dogrulanamaz)" : ", degerler=" + vals), "-", dirOk && orderOk ? (vals.size() < 2 ? "OK (yon)" : "OK") : "FARK");
                if (!(dirOk && orderOk)) {
                    kit.check(code, "Siralama " + col + " " + phase, false, "yon=" + dirNow + " sira=" + orderOk + " degerler=" + vals);
                }
            }
        }
    }

    private void accordionSweep(String code, String task) {
        for (int ai = 0; ai < 3; ai++) {
            String s0 = String.valueOf(kit.js(OV_ACC, ai, false));
            if (s0.equals("ACC YOK")) {
                break;
            }
            String s1 = String.valueOf(kit.js(OV_ACC, ai, true));
            ReproKit.sleep(500);
            String s2 = String.valueOf(kit.js(OV_ACC, ai, true));
            boolean ok = s0.equals("ACIK") && s1.equals("KAPALI") && s2.equals("ACIK");
            fn(code, "Bolum " + ai + " daralt/ac", "ACIK -> KAPALI -> ACIK", s0 + " -> " + s1 + " -> " + s2, "-", ok ? "OK" : "FARK");
            if (!ok) {
                kit.check(task, "Bolum " + ai + " daralt/ac", false, s0 + " -> " + s1 + " -> " + s2);
            }
        }
    }

    private void closeBehaviors(String code, String reopenHdr, String label) throws Exception {
        String[] modes = {"esc", "x", "kapat"};
        for (int i = 0; i < modes.length; i++) {
            if (i > 0) {
                int n = ovCount();
                Assert.assertTrue(kit.clickElementFromPolled(10, OV_GRID_BTN, reopenHdr, 0), label + ": yeniden acma butonu yok");
                Assert.assertTrue(waitOv(n + 1, 20), label + ": dialog yeniden acilmadi");
            }
            String r = closeTop(modes[i]);
            kit.note(label + " kapatma -> " + r);
            fn(code, label + " kapatma: " + modes[i], "dialog kapanir, ust dialog acik kalir", r, "-", r.contains("KAPANMADI") ? "FARK" : "OK");
            if (r.contains("KAPANMADI")) {
                kit.check(code, label + " " + modes[i] + " ile kapanmali", false, r);
                closeTop("kapat");
            }
        }
    }

    @When("[S134G14] 6299 yeni dialog islevleri")
    public void yeni6299() throws Exception {
        st("#6299 YENI: DTS Gozat > dagitim > Toplu Islem Hesaplama Bilgileri", false, () -> {
            ay.setLength(0);
            openDtsList(false);
            Map<String, String> b = kit.db("SELECT b.id,b.batchno,b.batchamount,b.batchparticipationamount,b.invoicecount,b.paymentdoccount,b.averagedueday FROM batch b WHERE b.dtsid=?", DONE_DTS).get(0);
            long bid = Long.parseLong(b.get("id"));
            Assert.assertTrue(clickRow(DONE_REF), "Yeni liste: 407 satiri/Gozat yok");
            Assert.assertTrue(waitOv(1, 20), "Dagitim dialogu acilmadi");
            snap("6299_yeni_dts_dagitim");
            evid("6299_yeni_dts_dagitim_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            kit.note("Dagitim dialog baslik: " + title());
            boolean hit = kit.clickElementFromPolled(10, OV_GRID_BTN, "bordro no", 0) || kit.clickElementFromPolled(10, OV_GRID_BTN, "", 0);
            Assert.assertTrue(hit, "Dagitim dialogunda bordro GOZAT butonu yok");
            Assert.assertTrue(waitOv(2, 20), "Toplu Islem Hesaplama Bilgileri dialogu acilmadi");
            snap("6299_yeni");
            evid("6299_yeni_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            String t = title();
            String tx = ovText();
            kit.note("6299 yeni baslik='" + t + "' metin=" + ReproKit.abbreviate(tx, 700));
            kit.check("6299", "Dialog basligi 'Bordro Bilgileri'", has(t, "bordro bilgileri"), "baslik=" + t);
            fn("A1", "Gozat > bordro GOZAT ile dialog acilir", "Yeni tasarimli 'Bordro Bilgileri' dialogu", "baslik=" + t, "batch " + bid, has(t, "bordro bilgileri") ? "OK" : "FARK");
            String[][] exp = {
                {"Bordro No", b.get("batchno")}, {"Bordro Tutari", money(b.get("batchamount"))}, {"Bordro Temlik Tutari", money(b.get("batchparticipationamount"))},
                {"Cek Sayisi", b.get("paymentdoccount")}, {"Fatura Sayisi", b.get("invoicecount")}, {"Ortalama Vade", b.get("averagedueday")}};
            for (String[] e : exp) {
                boolean ok = has(tx, e[0]) && has(tx, e[1]);
                fn("A2", "Ozet alani: " + e[0], e[1], ok ? "ekranda var" : "ekranda yok/farkli", "batch " + bid, ok ? "OK" : "FARK");
                kit.check("6299", "Ozet " + e[0] + "=" + e[1], ok, ReproKit.abbreviate(tx, 300));
            }
            boolean secOk = has(tx, "eslesen fatura listesi") && has(tx, "cek listesi");
            fn("A2", "Bolum basliklari", "Bordro Bilgileri / Eslesen Fatura Listesi / Cek Listesi", "fatura=" + has(tx, "eslesen fatura listesi") + " cek=" + has(tx, "cek listesi"), "-", secOk ? "OK" : "FARK");
            int ng = ((Number) kit.js(OV_GRIDS)).intValue();
            StringBuilder sb = new StringBuilder("# #6299 tablolar (grid sayisi=" + ng + ")" + NL);
            for (int gi = 0; gi < ng; gi++) {
                sb.append("GRID").append(gi).append(" satirlar=").append(L(OV_ROWS, gi)).append(NL);
            }
            fn("A3", "Tablo satirlari", "fatura/cek satirlari DB ile uyumlu", "grid sayisi=" + ng + " (ayrinti dosyada)", "dbsdocs=" + dbn("SELECT count(*) FROM dbsdocs WHERE batchid=?", bid) + " match=" + dbn("SELECT count(*) FROM dtsinvoicematch WHERE batchid=?", bid), ng >= 2 ? "bkz. dosya" : "FARK");
            for (int gi = 0; gi < ng; gi++) {
                sortSweep("A4", gi, sb);
            }
            accordionSweep("A5", "6299");
            snap("6299_yeni_daraltma_sonrasi");
            for (String[] g : new String[][]{{"fatura no", "fatura"}, {"cek no", "cek"}}) {
                int n = ovCount();
                boolean click = kit.clickElementFromPolled(8, OV_GRID_BTN, g[0], 0);
                if (!click) {
                    fn("A6", g[1] + " GOZAT", "ilgili detay dialogu acilir", "GOZAT butonu yok (satir/buton yok)", "-", "bkz. not");
                    continue;
                }
                boolean opened = waitOv(n + 1, 12);
                String nt = opened ? title() : "(dialog acilmadi; toast/uyari olabilir)";
                if (opened) {
                    snap("6299_yeni_" + g[1] + "_gozat");
                    evid("6299_yeni_" + g[1] + "_gozat_dom.txt", dlgDump());
                    closeTop("esc");
                }
                fn("A6", g[1] + " GOZAT", "ilgili detay dialogu acilir, kapaninca bordro dialogu acik kalir", "acildi=" + opened + " baslik=" + nt + " acik=" + ovCount(), "-", opened ? "OK" : "FARK");
            }
            evid("g14_6299_yeni_tablo_dialog.txt", sb.toString());
            closeBehaviors("A7", "bordro no", "Toplu Islem Hesaplama");
            String d1 = diffRow("dts", DONE_DTS, doneDtsSnap);
            String d2 = diffRow("batch", bid, doneBatchSnap);
            kit.check("6299", "DB degismedi (dts 407)", "fark yok".equals(d1), d1);
            kit.check("6299", "DB degismedi (batch)", "fark yok".equals(d2), d2);
            fn("A8", "Dialog acma/kapama veri yazmaz", "dts 407 ve batch degismez", d1 + " | " + d2, "dts/batch", "fark yok".equals(d1) && "fark yok".equals(d2) ? "OK" : "FARK");
            closeAll();
            evid("g14_6299_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G14] 6315 yeni dialog islevleri")
    public void yeni6315() throws Exception {
        st("#6315 YENI: DTS Devam Et > ayar > detay > Toplu Islem Bilgileri", false, () -> {
            ay.setLength(0);
            openDtsList(false);
            Assert.assertTrue(clickRow(freshRef), "Yeni liste: taze DTS satiri/Devam Et yok");
            Assert.assertTrue(waitOv(1, 20), "Ayar dialogu acilmadi");
            snap("6315_yeni_ayar");
            evid("6315_yeni_ayar_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            kit.note("Ayar dialog baslik: " + title());
            Assert.assertTrue(kit.clickElementFromPolled(10, OV_BTN_EXACT, "devam et"), "Ayar dialogunda Devam Et yok");
            ReproKit.sleep(1000);
            kit.note("Onay penceresi (Hayir): " + confirmClick("hayir"));
            ReproKit.sleep(1500);
            String hayirDiff = diffRow("dts", freshId, freshSnap);
            fn("B0", "Ayar > Devam Et > Hayir", "hicbir sey olmaz, DB degismez", "acik dialog=" + ovCount() + " baslik=" + title(), "dts " + freshId + ": " + hayirDiff, "fark yok".equals(hayirDiff) && ovCount() == 1 ? "OK" : "FARK");
            kit.check("6315", "Hayir ile DB degismedi", "fark yok".equals(hayirDiff), hayirDiff);
            Assert.assertTrue(kit.clickElementFromPolled(10, OV_BTN_EXACT, "devam et"), "Ayar dialogunda Devam Et (2) yok");
            ReproKit.sleep(1000);
            kit.note("Onay penceresi (Evet): " + confirmClick("evet"));
            ReproKit.sleep(3000);
            waitIdle(20);
            String dt = title();
            kit.note("Detay dialog baslik: " + dt + " acik=" + ovCount());
            snap("6315_yeni_detay");
            evid("6315_yeni_detay_dom.txt", "BASLIK=" + dt + NL + dlgDump());
            String evetDiff = diffRow("dts", freshId, freshSnap);
            kit.note("Evet sonrasi dts degisimi: " + evetDiff);
            fn("B1", "Ayar > Devam Et > Evet", "DTS kaydi guncellenir, detay dialogu acilir", "baslik=" + dt, "dts " + freshId + ": " + evetDiff, has(dt, "dogrudan tahsilat bilgileri") ? "OK" : "FARK");
            kit.note("Detay metin: " + ReproKit.abbreviate(ovText(), 600));
            int n = ovCount();
            Assert.assertTrue(kit.clickElementFromPolled(10, OV_GRID_BTN, "", 0), "Detay dialogunda bordro GOZAT yok");
            Assert.assertTrue(waitOv(n + 1, 20), "Toplu Islem Bilgileri dialogu acilmadi");
            snap("6315_yeni");
            evid("6315_yeni_dom.txt", "BASLIK=" + title() + NL + dlgDump());
            String t = title();
            String tx = ovText();
            kit.note("6315 yeni baslik='" + t + "' metin=" + ReproKit.abbreviate(tx, 900));
            Map<String, String> b = kit.db("SELECT b.batchno,b.batchamount,b.invoicecount,b.paymentdoccount,b.averagedueday FROM batch b WHERE b.id=?", batchId6315).get(0);
            kit.check("6315", "Dialog basligi 'Bordro Bilgileri'", has(t, "bordro bilgileri"), "baslik=" + t);
            fn("B2", "Detay > bordro GOZAT ile dialog acilir", "Yeni tasarimli 'Bordro Bilgileri' dialogu", "baslik=" + t, "batch " + batchId6315, has(t, "bordro bilgileri") ? "OK" : "FARK");
            String[][] exp = {{"DTS No", freshRef}, {"Bordro No", b.get("batchno")}, {"Bordro Tutari", money(b.get("batchamount"))},
                {"Cek Sayisi", b.get("paymentdoccount")}, {"Fatura Sayisi", b.get("invoicecount")}, {"Ortalama Vade", b.get("averagedueday")}};
            for (String[] e : exp) {
                boolean ok = has(tx, e[0]) && has(tx, e[1]);
                fn("B3", "Ozet alani: " + e[0], e[1], ok ? "ekranda var" : "ekranda yok/farkli", "batch " + batchId6315, ok ? "OK" : "FARK");
                kit.check("6315", "Ozet " + e[0] + "=" + e[1], ok, ReproKit.abbreviate(tx, 400));
            }
            int ng = ((Number) kit.js(OV_GRIDS)).intValue();
            StringBuilder sb = new StringBuilder("# #6315 tablolar (grid sayisi=" + ng + ")" + NL);
            for (int gi = 0; gi < ng; gi++) {
                sb.append("GRID").append(gi).append(" satirlar=").append(L(OV_ROWS, gi)).append(NL);
            }
            String rows0 = String.valueOf(L(OV_ROWS, 0));
            boolean allInv = freshInv.stream().allMatch(x -> rows0.contains(x[0]));
            fn("B4", "Fatura Listesi satirlari", "3 fatura: " + freshInv.stream().map(x -> x[0]).collect(Collectors.joining(", ")), "grid0=" + rows0, "batch " + batchId6315 + " invoicecount=" + b.get("invoicecount"), allInv ? "OK" : "FARK");
            kit.check("6315", "Fatura listesinde 3 fatura", allInv, rows0);
            for (int gi = 0; gi < ng; gi++) {
                sortSweep("B5", gi, sb);
            }
            accordionSweep("B6", "6315");
            snap("6315_yeni_daraltma_sonrasi");
            int n2 = ovCount();
            if (kit.clickElementFromPolled(8, OV_GRID_BTN, "fatura no", 0)) {
                boolean opened = waitOv(n2 + 1, 12);
                String nt = opened ? title() : "(dialog acilmadi)";
                if (opened) {
                    snap("6315_yeni_fatura_gozat");
                    evid("6315_yeni_fatura_gozat_dom.txt", dlgDump());
                    closeTop("esc");
                }
                fn("B7", "Fatura GOZAT", "fatura detay dialogu acilir, kapaninca bordro dialogu acik kalir", "acildi=" + opened + " baslik=" + nt + " acik=" + ovCount(), "-", opened ? "OK" : "FARK");
            } else {
                fn("B7", "Fatura GOZAT", "fatura detay dialogu acilir", "buton yok", "-", "FARK");
            }
            evid("g14_6315_yeni_tablo_dialog.txt", sb.toString());
            closeBehaviors("B8", "", "Toplu Islem Bilgileri");
            String st = dbn("SELECT status FROM dts WHERE id=?", freshId);
            fn("B9", "Detay dialogu: Baslat'a basilmaz", "durum DRAFT kalir", "acik=" + ovCount(), "status=" + st, "DRAFT".equals(st) ? "OK" : "FARK");
            kit.check("6315", "Baslat'a basilmadan durum DRAFT", "DRAFT".equals(st), st);
            closeAll();
            evid("g14_6315_yeni_fonksiyonlari.txt", ay.toString());
            restoreFresh();
            String after = diffRow("dts", freshId, freshSnap);
            kit.note("Geri yukleme sonrasi dts farki: " + after);
            kit.check("6315", "dts satiri anlik goruntuye geri yuklendi", "fark yok".equals(after), after);
        });
    }

    @When("[S134G14] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' onceki='" + prevShellVal + "'");
        });
    }

    @Then("[S134G14] DB read-back ve degerlendirme")
    public void degerlendir() {
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "'");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
        Assert.assertTrue(failed.isEmpty(), "FAIL kontroller:\n - " + String.join("\n - ", failed));
    }
}
