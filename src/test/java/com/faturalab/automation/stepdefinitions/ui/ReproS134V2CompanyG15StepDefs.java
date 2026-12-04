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

public class ReproS134V2CompanyG15StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup15");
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
        while (System.currentTimeMillis() < end && (on != hasCompany(shellDb()))) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES (on=" + on + ")", on == hasCompany(shellDb()), "deger='" + shellDb() + "'");
    }

    // ------------------------------------------------------------------ firma gecisi (G3 ile ayni akis)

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

    private static String res(String name) throws IOException {
        try (InputStream in = ReproS134V2CompanyG15StepDefs.class.getResourceAsStream("/js/" + name)) {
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

    // ------------------------------------------------------------------ G15 durum
    private final StringBuilder ay = new StringBuilder();
    private static final com.fasterxml.jackson.databind.ObjectMapper OM = new com.fasterxml.jackson.databind.ObjectMapper();
    private boolean prevHasCompany;
    private String caCount0 = "";
    private String caMax0 = "";
    private String caBal0 = "";
    private static final String CA_SQL = "SELECT count(*)||'|'||coalesce(max(id),0)||'|'||(sum(coalesce(creditamount,0))-sum(coalesce(debitamount,0))) FROM currentaccount WHERE companyid=998";
    /** Ekrandaki (overlay disindaki) metni tam esit buton. */
    private static final String PAGE_BTN = "var w=arguments[0];var bs=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')&&fold(e.textContent)===w&&!e.disabled;});return bs.length?bs[0]:null;";
    /** Ust overlay'deki buton metinleri. */
    private static final String OV_BTNS = OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-button,button,input[type=submit],a.paynet-button,[class*=paynet]')).filter(vis).map(function(e){return (e.tagName+':'+((e.textContent||e.value||'').replace(/\\s+/g,' ').trim())).substring(0,50);}).join(' ; ');";
    /** Ust overlay'deki alanlar: etiket=deger (kilitli/hata). */
    private static final String OV_FIELDS = OV + "if(!o)return '';function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var fs=Array.from(o.querySelectorAll('.dsn-field,vaadin-text-field,vaadin-combo-box,vaadin-select,vaadin-big-decimal-field,vaadin-number-field')).filter(vis);"
            + "return fs.map(function(f){var l=f.querySelector('.dsn-form-field-label__main');var lab=l?T(l):(f.label||'');var i=f.querySelector('input');var v=i?i.value:(f.value||'');"
            + "var sv=f.querySelector('[class*=selected-value],[class*=value-text],vaadin-select-value-button');if(!v&&sv)v=T(sv);"
            + "var dis=(i&&(i.disabled||i.readOnly))||f.hasAttribute('disabled')||f.hasAttribute('readonly');var err=f.querySelector('.dsn-field__helper-text,[part=error-message],[slot=error-message]');"
            + "return lab+'='+v+(dis?' [kilitli]':'')+(err&&T(err)?' [hata:'+T(err)+']':'');}).join(' ; ');";
    private static final String OV_FIELD_HOST = OV + "if(!o)return null;var L=arguments[0];var lab=Array.from(o.querySelectorAll('.dsn-form-field-label__main,label')).filter(vis)"
            + ".filter(function(e){var f=fold(e.textContent).replace(/\\s*\\*$/,'');return f===L||f.indexOf(L)===0;})[0];if(!lab)return null;var host=lab.closest('.dsn-field')||lab.closest('vaadin-combo-box,vaadin-select')||lab.parentElement;"
            + "return host.querySelector('.dsn-field__input-wrap,input,vaadin-select-value-button')||host;";
    private static final String LEGACY_RE_JS = "var re=new RegExp('^'+arguments[0]+'( ?[0-9]+)?$');var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay')&&re.test(fold(e.innerText||e.textContent||''));});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c[0];";
    private static final String LEAF_JS = "return Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return e.children.length===0;}).map(function(e){return fold(e.textContent);})"
            + ".filter(function(x,i,a){return x&&x.length<40&&a.indexOf(x)===i;}).slice(0,150).join(' | ');";
    /** Bordro secim penceresi (ust overlay): metni arguments[0] olan satirin onay kutusu. */
    private static final String PAYROLL_CB = OV + "if(!o)return null;var t=arguments[0];var g=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var cs=Array.from(g.querySelectorAll('vaadin-grid-cell-content'));for(var i=0;i<cs.length;i++){if(fold(cs[i].textContent)===t){var r=cs[i].assignedSlot?cs[i].assignedSlot.closest('tr'):null;"
            + "var cb=null;if(r){var td=r.querySelector('td');var s=td?td.querySelector('slot'):null;var c0=s?s.assignedElements()[0]:null;cb=c0?(c0.querySelector('vaadin-checkbox,input[type=checkbox]')||c0):null;}"
            + "if(!cb&&i>0)cb=cs[i-1].querySelector('vaadin-checkbox,input[type=checkbox]');if(cb){cb.scrollIntoView({block:'center'});return cb;}}}return null;";
    private static final String PAYROLL_STATE = OV + "if(!o)return '';var g=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return '';"
            + "return Array.from(g.querySelectorAll('vaadin-checkbox')).filter(function(c){return c.checked;}).map(function(c){var r=c.closest('vaadin-grid-cell-content');var n=r?r.nextElementSibling:null;return n?(n.textContent||'').trim():'?';}).join(',');";
    private static final String BAL_JS = "var t=(document.body.innerText||'');var m=t.match(/Bakiye\\s*\\n?\\s*(-?[0-9.,]+)\\s*TL/);return m?m[1]:'';";
    private static final String OPTS_JS ="return Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' ; ');";

    // ------------------------------------------------------------------ yasam dongusu

    @Before(value = "@repro-s134-v2-company-g15", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g15.md"));
        kit.prepare("s134-v2-company-g15 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = true;
        try (InputStream in = ReproS134V2CompanyG15StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g15", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack || hasCompany(shellDb()) != prevHasCompany) {
                kit.progress("@After: kabuk ayari baslangic degerine aliniyor");
                restoreShell();
            }
        } catch (Throwable t) {
            kit.progress("@After GERI ALMA HATASI: " + t);
        }
    }

    private static boolean hasCompany(String v) {
        return v != null && v.toUpperCase(java.util.Locale.ROOT).contains("COMPANY");
    }

    private void restoreShell() throws Exception {
        d().manage().window().setSize(new Dimension(1920, 1080));
        kit.note("Geri alma oncesi DB='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        if (hasCompany(shellDb()) != prevHasCompany) {
            setShellCompany(prevHasCompany);
        }
        rolledBack = shellDb().equals(prevShellVal);
    }

    private String caState() {
        return dbn(CA_SQL);
    }

    private boolean clickPageBtn(String w) {
        return kit.clickElementFromPolled(10, PAGE_BTN, w);
    }

    private String fields() {
        return String.valueOf(kit.js(OV_FIELDS));
    }

    private String btns() {
        return String.valueOf(kit.js(OV_BTNS));
    }

    private void tab() {
        new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.TAB).perform();
    }

    /** Overlay icindeki secim alanini acip gorunen secenekleri dondurur, sonra kapatir. */
    private String optionsOf(String labelFold) {
        if (!kit.clickElementFromPolled(6, OV_FIELD_HOST, labelFold)) {
            return "ALAN ACILAMADI";
        }
        ReproKit.sleep(900);
        String opts = String.valueOf(kit.js(OPTS_JS));
        tab();
        ReproKit.sleep(500);
        return opts;
    }

    private boolean pickInOv(String labelFold, String optionFold) {
        if (!kit.clickElementFromPolled(6, OV_FIELD_HOST, labelFold)) {
            kit.note("pickInOv: alan acilamadi " + labelFold);
            return false;
        }
        ReproKit.sleep(800);
        boolean picked = kit.clickElementFromPolled(6, "var t=arguments[0];var its=Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option'))"
                + ".filter(vis).filter(function(e){var f=fold(e.textContent);return f===t||f.indexOf(t)===0;});return its.length?its[0]:null;", optionFold);
        if (!picked) {
            kit.note("pickInOv: secenek yok " + labelFold + "/" + optionFold + " gorunen=" + kit.js(OPTS_JS));
            tab();
        }
        ReproKit.sleep(1500);
        waitIdle(10);
        return picked;
    }

    private static String digits(String s) {
        return String.valueOf(s).replaceAll("[^0-9A-Za-z]", "").toUpperCase(java.util.Locale.ROOT);
    }

    private int gridRows() {
        try {
            return OM.readValue(String.valueOf(kit.js(ROWS_JS)), List.class).size();
        } catch (Exception e) {
            return -1;
        }
    }

    private void openCariHesap(boolean legacy) {
        d().manage().window().setSize(new Dimension(1920, 1080));
        if (legacy) {
            // Eski kabuk: ust bardaki "Yonetim Paneli" dugmesi COMPANY_ACCOUNT grubunu acar (MainView.java:1031-1038), sonra sol menude "Cari Hesap"
            boolean yp = kit.clickElementFromPolled(10, LEGACY_RE_JS, "yonetim paneli");
            kit.note("Eski kabuk 'Yonetim Paneli' tik=" + yp);
            ReproKit.sleep(3000);
            waitIdle(20);
            boolean ch = false;
            for (int i = 0; i < 4 && !ch; i++) {
                ch = kit.clickElementFromPolled(4, LEGACY_RE_JS, "cari hesap");
                if (!ch) {
                    kit.note("Eski menu 'cari hesap' yok (deneme " + i + "): " + ReproKit.abbreviate(String.valueOf(kit.js(LEAF_JS)), 1500));
                    ReproKit.sleep(1500);
                }
            }
            Assert.assertTrue(ch, "Eski kabukta Cari Hesap menusu yok");
        } else {
            menuCur = "";
            Assert.assertTrue(openMenu("cari hesap"), "Yeni kabukta Cari Hesap menusu yok");
        }
        ReproKit.sleep(2500);
        waitIdle(40);
        waitGridData(30);
        ReproKit.sleep(1000);
    }

    private boolean openPaymentDialog() {
        int n = ovCount();
        if (!clickPageBtn("odeme yap")) {
            kit.note("Sayfada 'Odeme Yap' butonu yok");
            return false;
        }
        return waitOv(n + 1, 20);
    }

    // ------------------------------------------------------------------ adimlar

    @When("[S134G15] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: kabuk ayari + firma 998 cari hesap + finansal kurumlar", true, () -> {
            prevShellVal = shellDb();
            prevHasCompany = hasCompany(prevShellVal);
            kit.note("NEW_SHELL_USER_TYPES baslangic='" + prevShellVal + "' COMPANY=" + prevHasCompany);
            kit.dumpRows("appsettings kabuk", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            String[] s = caState().split("[|]");
            caCount0 = s[0];
            caMax0 = s.length > 1 ? s[1] : "";
            caBal0 = s.length > 2 ? s[2] : "";
            kit.note("currentaccount 998: adet=" + caCount0 + " maxId=" + caMax0 + " bakiye=" + caBal0);
            kit.dumpRows("Finansal kurumlar (IBAN dolu)", kit.db("SELECT id,name,currentaccountname,iban FROM factoring WHERE iban IS NOT NULL ORDER BY id"));
            kit.dumpRows("Firma 998 kalan borclu satirlar", kit.db("SELECT id,auctionid,debitamount,remainingdebitamount,currentaccountstate,currentaccounttype,completedpayment,createdon FROM currentaccount WHERE companyid=998 AND coalesce(remainingdebitamount,0)>0 ORDER BY id DESC LIMIT 80"));
        });
    }

    @When("[S134G15] eski kabuk hazirlanir")
    public void eskiKabuk() throws Exception {
        st("Eski kabuk: COMPANY gecici cikarilir (baslangicta varsa) + firma 998", false, () -> {
            if (prevHasCompany) {
                rolledBack = false;
                setShellCompany(false);
            }
            switchFirmRetry(false);
        });
    }

    @When("[S134G15] eski Odeme Ekle dialogu yakalanir")
    public void eskiDialog() throws Exception {
        st("ESKI: Cari Hesap > Odeme Yap > Odeme Bilgileri Girisi (EFT + KK)", false, () -> {
            openCariHesap(true);
            snap("6302_eski_cari_hesap");
            Assert.assertTrue(openPaymentDialog(), "Eski Odeme Yap dialogu acilmadi");
            snap("6302_eski");
            evid("6302_eski_dom.txt", "BASLIK=" + title() + NL + "ALANLAR=" + fields() + NL + "BUTONLAR=" + btns() + NL + "METIN=" + ovText() + NL + dlgDump());
            kit.note("Eski dialog: baslik=" + title() + " alanlar=" + fields());
            if (pickInOv("odeme yontemi", "kredi karti")) {
                ReproKit.sleep(2500);
                snap("6302_eski_kk");
                evid("6302_eski_kk_dom.txt", "ALANLAR=" + fields() + NL + "BUTONLAR=" + btns() + NL + "METIN=" + ovText());
            }
            closeTop("esc");
            closeAll();
            kit.note("Eski akis sonrasi currentaccount: " + caState());
        });
    }

    @When("[S134G15] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shellOn() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + COMPANY", true, () -> {
            if (!hasCompany(shellDb())) {
                rolledBack = false;
                setShellCompany(true);
            }
            kit.check("kurulum", "COMPANY yeni kabukta", hasCompany(shellDb()), shellDb());
        });
    }

    @When("[S134G15] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (YENI KABUK)", true, () -> switchFirmRetry(true));
    }

    @When("[S134G15] 6302 yeni dialog islevleri")
    public void yeni6302() throws Exception {
        st("#6302 YENI: Cari Hesap > Odeme Yap > Odeme Bilgileri Girisi", false, () -> {
            ay.setLength(0);
            openCariHesap(false);
            int rows0 = gridRows();
            kit.note("Cari Hesap ekran satir=" + rows0);
            snap("6302_yeni_cari_hesap");
            Assert.assertTrue(openPaymentDialog(), "Odeme Yap ile dialog acilmadi");
            String t = title();
            snap("6302_yeni");
            String f0 = fields();
            String b0 = btns();
            String tx0 = ovText();
            evid("6302_yeni_dom.txt", "BASLIK=" + t + NL + "ALANLAR=" + f0 + NL + "BUTONLAR=" + b0 + NL + "METIN=" + tx0 + NL + dlgDump());
            boolean dsn = Boolean.TRUE.equals(kit.js(OV + "return !!(o&&o.querySelector('.dsn-dialog__title,.dsn-dialog'));"));
            boolean c1 = dsn && has(t, "odeme bilgileri girisi");
            fn("C1", "Odeme Yap ile yeni dialog acilir", "DsnDialog, baslik 'Odeme Bilgileri Girisi'", "baslik=" + t + " dsnDialog=" + dsn, "-", c1 ? "OK" : "FARK");
            kit.check("6302", "Yeni (Dasein) dialog + baslik", c1, "baslik=" + t + " dsn=" + dsn);
            String balScr = String.valueOf(kit.js(BAL_JS));
            fn("C1b", "Acilis varsayilani", "ilk secenek secili gelir", "alanlar=" + f0 + " | butonlar=" + b0, "ekran Bakiye=" + balScr, "GOZLEM");
            boolean eftPick = pickInOv("odeme yontemi", "havale");
            ReproKit.sleep(2500);
            snap("6302_yeni_eft");
            String fe = fields();
            String be = btns();
            evid("6302_yeni_eft_dom.txt", "ALANLAR=" + fe + NL + "BUTONLAR=" + be + NL + "METIN=" + ovText() + NL + dlgDump());
            fn("C2", "Havale/EFT secilince alanlar", "Odeme Yontemi + Finansal Kurum + EFT bilgi metni (Bordro No / tutar yok)", "secildi=" + eftPick + " " + fe, "-", eftPick && has(fe, "finansal kurum") && !has(fe, "bordro no") ? "OK" : "FARK");
            fn("C2b", "Havale/EFT butonlari", "yalniz Iptal (Devam Et / Odeme Yap yok: Cari Hesap odemesi)", be, "-", has(be, "iptal") && !has(be, "devam et") && !has(be, "odeme yap") ? "OK" : "FARK");
            String methods = optionsOf("odeme yontemi");
            fn("C3", "Odeme Yontemi secenekleri", "Havale/EFT + Kredi Karti (yetkiye gore)", methods, "-", methods.isEmpty() || methods.startsWith("ALAN") ? "FARK" : "OK");
            String facOpts = optionsOf("finansal kurum");
            String facDb = dbn("SELECT count(*) FROM factoring WHERE iban IS NOT NULL");
            int facUi = facOpts.isEmpty() || facOpts.startsWith("ALAN") ? 0 : facOpts.split(" ; ").length;
            fn("C4", "Finansal Kurum secenekleri", "IBAN'i dolu kurumlar (DB " + facDb + ")", facUi + " secenek: " + ReproKit.abbreviate(facOpts, 500), "factoring iban dolu=" + facDb, String.valueOf(facUi).equals(facDb) ? "OK" : "FARK");
            String sel = String.valueOf(kit.js(OV + "if(!o)return '';var l=Array.from(o.querySelectorAll('.dsn-form-field-label__main')).filter(function(e){return fold(e.textContent).indexOf('finansal kurum')===0;})[0];var f=l?l.closest('.dsn-field'):null;if(!f)return '';var i=f.querySelector('input');return i&&i.value?i.value:(f.querySelector('.dsn-field__input-wrap')||f).innerText.replace(/\\s+/g,' ').trim();")).trim();
            List<Map<String, String>> fr = kit.db("SELECT name,currentaccountname,iban FROM factoring WHERE iban IS NOT NULL AND name=?", sel);
            String eft = ovText();
            boolean ibanOk = !fr.isEmpty() && digits(eft).contains(digits(fr.get(0).get("iban")));
            fn("C5", "EFT bilgi metni (secili kurum)", "Hesap Sahibi + IBAN DB ile ayni", "secili=" + sel + " metin=" + ReproKit.abbreviate(eft, 400), fr.isEmpty() ? "kurum DB'de bulunamadi" : "iban=" + fr.get(0).get("iban") + " hesap=" + fr.get(0).get("currentaccountname"), ibanOk ? "OK" : "FARK");
            List<Map<String, String>> others = kit.db("SELECT name,iban FROM factoring WHERE iban IS NOT NULL AND name<>? ORDER BY id LIMIT 1", sel);
            if (!others.isEmpty()) {
                String on = others.get(0).get("name");
                boolean p = pickInOv("finansal kurum", foldTr(on));
                String eft2 = ovText();
                boolean ok2 = p && digits(eft2).contains(digits(others.get(0).get("iban")));
                snap("6302_yeni_eft_kurum2");
                fn("C6", "Finansal Kurum degisince EFT metni", on + " IBAN'i gorunur", "secildi=" + p + " metin=" + ReproKit.abbreviate(eft2, 400), "iban=" + others.get(0).get("iban"), ok2 ? "OK" : "FARK");
            }
            boolean kk = pickInOv("odeme yontemi", "kredi karti");
            ReproKit.sleep(3000);
            String fk = fields();
            String bk = btns();
            String tk = ovText();
            snap("6302_yeni_kk");
            evid("6302_yeni_kk_dom.txt", "ALANLAR=" + fk + NL + "BUTONLAR=" + bk + NL + "METIN=" + tk + NL + dlgDump());
            String links = String.valueOf(kit.js(OV + "if(!o)return '';return Array.from(o.querySelectorAll('a')).filter(vis).map(function(x){return (x.textContent||'').trim()+'->'+x.getAttribute('href');}).join(' ; ');"));
            String balAbs = balScr.replace("-", "");
            fn("C7", "Kredi Karti secilince", "Hizmet Bedeli = ekrandaki borc " + balAbs + " (kilitli) + Bordro No 'Tum cari borc' + KK bilgi metni + Paynet 'Odeme Yap'", "secildi=" + kk + " alanlar=" + fk + " | butonlar=" + bk, "ekran Bakiye=" + balScr, kk && has(fk, "bordro no") && has(fk, "hizmet bedeli") && !balAbs.isEmpty() && fk.contains(balAbs) && has(bk, "odeme yap") ? "OK" : "FARK");
            fn("C8", "Test kartlari baglantisi", "PAYNET_DOC_URL", links, dbn("SELECT value FROM appsettings WHERE key='PAYNET_DOC_URL'"), links.contains("paynet") ? "OK" : "FARK");
            int n = ovCount();
            boolean bo = kit.clickElementFromPolled(6, OV + "if(!o)return null;var l=Array.from(o.querySelectorAll('.dsn-form-field-label__main')).filter(function(e){return fold(e.textContent).indexOf('bordro no')===0;})[0];var f=l?l.closest('.dsn-field'):null;return f?(f.querySelector('input')||f):null;");
            boolean bOpen = bo && waitOv(n + 1, 15);
            if (bOpen) {
                snap("6302_yeni_bordro_secim");
                StringBuilder sb = new StringBuilder("# Bordro secim penceresi" + NL + "BASLIK=" + title() + NL + "METIN=" + ovText() + NL);
                String rows = String.valueOf(L(OV_ROWS, 0));
                int rc = OM.readValue(rows, List.class).size();
                sb.append("GRID0 satirlar=").append(rows).append(NL);
                fn("C9", "Bordro No > secim penceresi", "acilir, odenmemis bordrolar listelenir", "baslik=" + title() + " gorunen satir=" + rc, "remainingdebitamount>0 satir=" + dbn("SELECT count(*) FROM currentaccount WHERE companyid=998 AND coalesce(remainingdebitamount,0)>0"), rc > 0 ? "OK" : "FARK");
                List<List<String>> pr = OM.readValue(rows, new com.fasterxml.jackson.core.type.TypeReference<List<List<String>>>() { });
                String ref = "";
                String amt = "";
                for (List<String> r : pr) {
                    if (r.size() > 2 && r.get(1).startsWith("A20")) {
                        ref = r.get(1);
                        amt = r.get(2).replace(" TL", "").trim();
                        break;
                    }
                }
                final String fRef = ref;
                final String fAmt = amt;
                sub(sb, "tek bordro sec", () -> {
                    boolean c1x = kit.clickElementFromPolled(6, PAYROLL_CB, foldTr(fRef));
                    ReproKit.sleep(900);
                    String stt = String.valueOf(kit.js(PAYROLL_STATE));
                    if (has(stt, "tum cari borc")) {
                        kit.clickElementFromPolled(4, PAYROLL_CB, "tum cari borc");
                        ReproKit.sleep(900);
                        stt = String.valueOf(kit.js(PAYROLL_STATE));
                    }
                    sb.append("Tek bordro secimi: tik=").append(c1x).append(" isaretli=").append(stt).append(NL);
                    kit.clickElementFromPolled(6, OV_BTN_EXACT, "tamam");
                    waitOvBelow(n + 1, 10);
                    ReproKit.sleep(1500);
                    String fs = fields();
                    snap("6302_yeni_bordro_tek");
                    boolean ok = fs.contains(fRef) && fs.contains(fAmt);
                    fn("C10a", "Tek bordro secimi (" + fRef + ")", "Bordro No=" + fRef + ", Hizmet Bedeli=" + fAmt, "isaretli=" + stt + " | alanlar=" + fs + " | butonlar=" + btns(), "pencere satiri " + fRef + " " + fAmt, ok ? "OK" : "FARK");
                });
                sub(sb, "bos bordro", () -> {
                    int n2 = ovCount();
                    kit.clickElementFromPolled(6, OV + "if(!o)return null;var l=Array.from(o.querySelectorAll('.dsn-form-field-label__main')).filter(function(e){return fold(e.textContent).indexOf('bordro no')===0;})[0];var f=l?l.closest('.dsn-field'):null;return f?(f.querySelector('input')||f):null;");
                    waitOv(n2 + 1, 12);
                    kit.clickElementFromPolled(6, PAYROLL_CB, foldTr(fRef));
                    ReproKit.sleep(900);
                    String stt = String.valueOf(kit.js(PAYROLL_STATE));
                    sb.append("Bos secim: isaretli=").append(stt).append(NL);
                    kit.clickElementFromPolled(6, OV_BTN_EXACT, "tamam");
                    waitOvBelow(n2 + 1, 10);
                    ReproKit.sleep(1500);
                    String fs = fields();
                    String bs = btns();
                    snap("6302_yeni_bordro_bos");
                    fn("C10b", "Hic bordro secilmeden Tamam", "tutar 0/bos, Paynet 'Odeme Yap' gizlenir veya alan uyarisi", "isaretli=" + stt + " | alanlar=" + fs + " | butonlar=" + bs, "-", !has(bs, "odeme yap") || fs.contains("hata:") ? "OK" : "FARK");
                });
                sub(sb, "bordro ESC", () -> {
                    int n3 = ovCount();
                    kit.clickElementFromPolled(6, OV + "if(!o)return null;var l=Array.from(o.querySelectorAll('.dsn-form-field-label__main')).filter(function(e){return fold(e.textContent).indexOf('bordro no')===0;})[0];var f=l?l.closest('.dsn-field'):null;return f?(f.querySelector('input')||f):null;");
                    boolean op = waitOv(n3 + 1, 12);
                    closeTop("esc");
                    fn("C11", "Bordro penceresi ESC", "kapanir, ana dialog acik kalir", "acildi=" + op + " acik=" + ovCount(), "-", op && ovCount() == n3 ? "OK" : "FARK");
                });
                evid("g15_6302_bordro_secim.txt", sb.toString());
            } else {
                fn("C9", "Bordro No > secim penceresi", "acilir", "acilmadi (tik=" + bo + ")", "-", "FARK");
            }
            String base = caCount0 + "|" + caMax0 + "|" + caBal0;
            String mid = caState();
            fn("C12", "Dialog acik iken DB", "currentaccount degismez", mid, "baslangic=" + base, mid.equals(base) ? "OK" : "FARK");
            String[] modes = {"esc", "x", "iptal"};
            for (int i = 0; i < modes.length; i++) {
                if (i > 0) {
                    closeAll();
                    Assert.assertTrue(openPaymentDialog(), "Dialog yeniden acilmadi");
                }
                String r;
                if (modes[i].equals("iptal")) {
                    int b4 = ovCount();
                    kit.clickElementFromPolled(8, OV_BTN_EXACT, "iptal");
                    r = "iptal" + (waitOvBelow(b4, 10) ? ": kapandi (" + b4 + "->" + ovCount() + ")" : ": KAPANMADI");
                } else {
                    r = closeTop(modes[i]);
                }
                ReproKit.sleep(1500);
                String after = caState();
                fn("C13", "Kapatma: " + modes[i], "dialog kapanir, DB degismez", r + " acik=" + ovCount(), after, !r.contains("KAPANMADI") && after.equals(base) ? "OK" : "FARK");
            }
            closeAll();
            int rows1 = gridRows();
            fn("C14", "Kapatma sonrasi Cari Hesap tablosu", "satir sayisi ve bakiye ayni", "satir " + rows0 + " -> " + rows1, caState(), rows0 == rows1 ? "OK" : "FARK");
            evid("g15_6302_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G15] NEW_SHELL_USER_TYPES baslangic degerine geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES baslangic degerine", true, () -> {
            restoreShell();
            kit.check("kurulum", "Geri alma DB = baslangic", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        });
    }

    @Then("[S134G15] DB read-back ve degerlendirme")
    public void degerlendir() {
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "' baslangic='" + prevShellVal + "' ca=" + caState());
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
    }
}
