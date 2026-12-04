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

public class ReproS134V2CompanyG18StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup18");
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
        try (InputStream in = ReproS134V2CompanyG18StepDefs.class.getResourceAsStream("/js/" + name)) {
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

    @Before(value = "@repro-s134-v2-company-g18", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g18.md"));
        kit.prepare("s134-v2-company-g18 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = true;
        try (InputStream in = ReproS134V2CompanyG18StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g18", order = 50000)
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

    // ------------------------------------------------------------------ G16 durum
    private static final long EDIT_ROW_ID = 19L;          // companyfactoring 19: MNO Bank, DBS, aktif (firma 998)
    private static final String EDIT_ROW_NAME = "MNO Bank";
    private long cfCount0 = -1;
    private long cfMax0 = -1;
    private long newFacId = -1;
    private Map<String, Object> row19Snap;
    private String pwPrev = null;
    private boolean pwTouched = false;
    private static final String CF_SQL = "SELECT count(*)||'|'||coalesce(max(id),0) FROM companyfactoring WHERE companyid=998";
    private static final String ROW_EDIT_JS = "var ref=arguments[0];var g=G();if(!g)return null;var rs=rowEls(g);for(var i=0;i<rs.length;i++){var cs=cellsOf(rs[i]);var txt=cs.map(function(c){return c?T(c):'';}).join(' | ');"
            + "if(txt.indexOf(ref)<0)continue;for(var k=0;k<cs.length;k++){var c=cs[k];if(!c)continue;var b=c.querySelector('vaadin-button,button');if(b&&/^duzenle$/.test(fold(T(b)))){b.scrollIntoView({block:'center'});return b;}}}return null;";
    private static final String OV_INPUT = OV + "if(!o)return null;var L=arguments[0];var lab=Array.from(o.querySelectorAll('.dsn-form-field-label__main,label')).filter(vis)"
            + ".filter(function(e){var f=fold(e.textContent).replace(/\\s*\\*$/,'');return f===L||f.indexOf(L)===0;})[0];if(!lab)return null;var host=lab.closest('.dsn-field')||lab.parentElement;return host.querySelector('input');";
    private static final String OV_LEAF = OV + "if(!o)return null;var t=arguments[0];var c=Array.from(o.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.textContent)===t&&e.children.length===0;});return c.length?c[0]:null;";
    private static final String OV_INPUTS = OV + "if(!o)return '';return Array.from(o.querySelectorAll('input,textarea')).filter(vis).map(function(i){return i.value;}).filter(function(v){return v;}).join(' ; ');";
    private static final String OV_X2 = OV + "if(!o)return null;return o.querySelector('.dsn-dialog__close-icon button')||o.querySelector('.dsn-dialog__close-icon')||o.querySelector('[class*=close-icon] button,[class*=close-icon],[class*=__close] button,[class*=__close],[aria-label*=lose],[aria-label*=apat]');";
    private static final String TOAST_VIS = "return Array.from(document.querySelectorAll('vaadin-notification-card')).filter(vis).length;";

    private String cfState() {
        return dbn(CF_SQL);
    }

    private void waitNoToast(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            Object n = kit.js(TOAST_VIS);
            if (!(n instanceof Number) || ((Number) n).intValue() == 0) {
                return;
            }
            ReproKit.sleep(500);
        }
        kit.note("waitNoToast: bildirim karti hala gorunur");
    }

    private boolean clickOvBtn(String w) {
        return kit.clickElementFromPolled(8, OV_BTN_EXACT, w);
    }

    /** Sayisal alani temizleyip (bos ise) yazar; 0 yazilmaz (tuzak). */
    private String typeNumber(String labelFold, String value) {
        Object in = kit.js(OV_INPUT, labelFold);
        if (!(in instanceof WebElement)) {
            return "ALAN YOK";
        }
        WebElement e = (WebElement) in;
        kit.js("arguments[0].scrollIntoView({block:'center'});arguments[0].focus();", e);
        e.click();
        e.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"));
        e.sendKeys(org.openqa.selenium.Keys.DELETE);
        if (!value.isEmpty()) {
            e.sendKeys(value);
        }
        tab();
        ReproKit.sleep(900);
        return String.valueOf(kit.js("return arguments[0].value;", e));
    }

    private String inputsText() {
        return String.valueOf(kit.js(OV_INPUTS));
    }

    private String dlgEvid(String file) throws IOException {
        String s = "BASLIK=" + title() + NL + "ALANLAR=" + fields() + NL + "BUTONLAR=" + btns() + NL + "INPUTLAR=" + inputsText() + NL + "METIN=" + ovText() + NL + dlgDump();
        evid(file, s);
        return s;
    }

    private static boolean pbkdf2Ok(String code, String stored) {
        try {
            String[] p = stored.split(":");
            int it = Integer.parseInt(p[0]);
            byte[] salt = hex(p[1]);
            byte[] hash = hex(p[2]);
            javax.crypto.SecretKeyFactory f = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] got = f.generateSecret(new javax.crypto.spec.PBEKeySpec(code.toCharArray(), salt, it, hash.length * 8)).getEncoded();
            return java.util.Arrays.equals(got, hash);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] hex(String h) {
        byte[] b = new byte[h.length() / 2];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte) Integer.parseInt(h.substring(2 * i, 2 * i + 2), 16);
        }
        return b;
    }

    private String codeInDialog() {
        String all = ovText() + " ; " + inputsText();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("kodunuz:?\\s*([A-Za-z0-9]{12})\\b").matcher(all);
        if (m.find()) {
            return m.group(1);
        }
        m = java.util.regex.Pattern.compile("\\b([A-Za-z0-9]{12})\\b").matcher(inputsText());
        return m.find() ? m.group(1) : "";
    }

    private String pwDb() {
        try {
            List<Map<String, String>> r = kit.db("SELECT coalesce(integratorpassword,'<NULL>') AS p FROM company WHERE id=998");
            return r.isEmpty() ? "(bos)" : String.valueOf(r.get(0).get("p"));
        } catch (Throwable t) {
            return "SQL HATA";
        }
    }

    private void dbExec(String sql, Object... params) throws Exception {
        try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            int n = ps.executeUpdate();
            kit.note("DB yazma (" + n + " satir): " + sql + " params=" + java.util.Arrays.toString(params));
        }
    }

    /** Uretilen veriyi geri alir; idempotent (@After da cagirir). */
    private String dataRollback() {
        StringBuilder r = new StringBuilder();
        try {
            if (newFacId > 0) {
                dbExec("DELETE FROM companyfactoring WHERE id=? AND companyid=998", newFacId);
                r.append("yeni companyfactoring ").append(newFacId).append(" silindi; ");
                newFacId = -1;
            }
            if (row19Snap != null && !row19Snap.isEmpty() && !"fark yok".equals(diffRow("companyfactoring", EDIT_ROW_ID, row19Snap))) {
                restoreRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                r.append("companyfactoring 19 geri yazildi; ");
            }
            if (pwTouched) {
                if (pwPrev == null) { dbExec("UPDATE company SET integratorpassword=NULL WHERE id=998"); } else { dbExec("UPDATE company SET integratorpassword=? WHERE id=998", pwPrev); }
                r.append("company 998 integratorpassword baslangica (").append(pwPrev == null ? "NULL" : "onceki") .append(") alindi; ");
                pwTouched = false;
            }
        } catch (Throwable t) {
            r.append("GERI ALMA HATASI: ").append(t);
        }
        return r.length() == 0 ? "geri alinacak veri yok" : r.toString();
    }


    private void openLegacyMenu(String[] tops, String leaf) {
        d().manage().window().setSize(new Dimension(1920, 1080));
        boolean ok = kit.clickElementFromPolled(4, LEGACY_RE_JS, leaf);
        for (int i = 0; i < tops.length && !ok; i++) {
            boolean t = kit.clickElementFromPolled(6, LEGACY_RE_JS, tops[i]);
            kit.note("Eski kabuk ust '" + tops[i] + "' tik=" + t);
            ReproKit.sleep(2500);
            waitIdle(20);
            ok = kit.clickElementFromPolled(5, LEGACY_RE_JS, leaf);
        }
        if (!ok) {
            kit.note("Eski menu '" + leaf + "' yok: " + ReproKit.abbreviate(String.valueOf(kit.js(LEAF_JS)), 1500));
        }
        Assert.assertTrue(ok, "Eski kabukta menu yok: " + leaf);
        ReproKit.sleep(2500);
        waitIdle(40);
    }

    private boolean openRowEdit(String ref) {
        int n = ovCount();
        if (!kit.clickElementFromPolled(10, lib + ROW_EDIT_JS, ref)) {
            kit.note("Satir Duzenle butonu yok: " + Ls(ROW_TXT_JS, ref));
            return false;
        }
        return waitOv(n + 1, 20);
    }

    private boolean openPageDialog(String btnFold) {
        int n = ovCount();
        if (!clickPageBtn(btnFold)) {
            kit.note("Sayfa butonu yok: " + btnFold + " | yapraklar: " + ReproKit.abbreviate(String.valueOf(kit.js(LEAF_JS)), 800));
            return false;
        }
        return waitOv(n + 1, 20);
    }

    /** Kaydet/Guncelle -> onay dialogu metni -> Evet. */
    private String saveConfirm(String saveFold) {
        int n = ovCount();
        if (!clickOvBtn(saveFold)) {
            return "KAYDET BUTONU YOK";
        }
        if (!waitOv(n + 1, 10)) {
            return "ONAY DIALOGU ACILMADI";
        }
        String txt = ovText();
        String r = confirmClick("evet");
        ReproKit.sleep(2000);
        waitIdle(15);
        return "onay='" + ReproKit.abbreviate(txt, 160) + "' evet=" + (!r.isEmpty());
    }

    private static final String FIELD_EL = OV + "if(!o)return null;var L=arguments[0];var lab=Array.from(o.querySelectorAll('.dsn-form-field-label__main,label')).filter(vis)"
            + ".filter(function(e){var f=fold(e.textContent).replace(/\\s*\\*$/,'');return f===L||f.indexOf(L)===0;})[0];if(!lab)return null;"
            + "var host=lab.closest('.dsn-field')||lab.closest('vaadin-text-field,vaadin-text-area')||lab.parentElement;var i=host.querySelector('textarea,input');"
            + "if(!i&&host.parentElement)i=host.parentElement.querySelector('textarea,input');return i;";
    private static final String OV_ERRS = OV + "if(!o)return '';var t=(o.innerText||'').split('\\n').map(function(x){return x.trim();}).filter(function(x){var f=fold(x);return f.indexOf('zorunlu')>=0||f.indexOf('gecersiz')>=0||f.indexOf('hatali')>=0;});return t.join(' ; ');";
    private static final String OV_LABELS = OV + "if(!o)return '';return Array.from(o.querySelectorAll('.dsn-form-field-label__main,label')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' ; ');";
    private static final String OV_STYLE = OV + "if(!o)return '';var c=o.querySelector('[class*=popup-dialog],[class*=dsn-dialog]');var r=c?c.getBoundingClientRect():null;"
            + "var cls=Array.from(o.querySelectorAll('[class*=dsn-popup-dialog],[class*=dsn-dialog]')).map(function(e){return (e.getAttribute('class')||'').split(' ')[0];}).filter(function(x,i,a){return a.indexOf(x)===i;}).slice(0,14).join(',');"
            + "var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){var s=getComputedStyle(b);return (b.textContent||'').trim()+'['+(b.getAttribute('class')||'').replace(/\\s+/g,'.')+' bg='+s.backgroundColor+' border='+s.borderColor+']';}).join(' ; ');"
            + "return 'genislik='+(r?Math.round(r.width):'-')+' | siniflar='+cls+' | butonlar='+bs;";

    private String body() {
        return String.valueOf(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').trim();"));
    }

    private String setField(String labelFold, String value) {
        Object in = kit.js(FIELD_EL, labelFold);
        if (!(in instanceof WebElement)) {
            return "ALAN YOK";
        }
        WebElement e = (WebElement) in;
        kit.js("arguments[0].scrollIntoView({block:'center'});arguments[0].focus();", e);
        e.click();
        e.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"));
        e.sendKeys(org.openqa.selenium.Keys.DELETE);
        if (!value.isEmpty()) {
            e.sendKeys(value);
        }
        tab();
        ReproKit.sleep(900);
        return String.valueOf(kit.js("return arguments[0].value;", e));
    }

    private String getField(String labelFold) {
        Object in = kit.js(FIELD_EL, labelFold);
        return in instanceof WebElement ? String.valueOf(kit.js("return arguments[0].value;", in)) : "ALAN YOK";
    }
    // ------------------------------------------------------------------ G18 durum
    private static final Path DOWNLOADS = Paths.get(System.getProperty("user.home"), "Downloads");
    private static final Path DL_OUT = OUT.resolve("_indirilen");
    private static final long CC_SUP = 1731L;          // companycontract: SUPPLIER_AGREEMENT (ALBC, dosya 47633)
    private static final long CC_DTF = 1806L;          // companycontract: DTF_AGREEMENT (dosya 47831)
    private static final long SUPPLIER_ID = 1095L;     // supplier: firma 998 <-> ALBC (alici 2)
    private static final long AUCTION_ID = 79821L;     // taslak Teklif Talebi A2026_79821 (alici 145)
    private static final String AUCTION_REF = "A2026_79821";
    private Map<String, Object> ccSupSnap;
    private Map<String, Object> ccDtfSnap;
    private Map<String, Object> supSnap;
    private Map<String, Object> aucSnap;
    private List<Map<String, String>> contractRows0 = new ArrayList<>();
    private String contracts0 = "";
    private boolean ccTouched;
    private boolean supTouched;
    private boolean conTouched;
    private final StringBuilder g18 = new StringBuilder();
    private long ua0 = 0;
    private String legacyFeeText = "";

    private static final String CON_SQL = "SELECT coalesce(string_agg(id||':'||factoringid,',' ORDER BY id),'') FROM contract WHERE companyid=998";
    private static final String CC_SQL = "SELECT string_agg(id||' signed='||coalesce(signed::text,'-')||' shown='||coalesce(shown::text,'-')||' signedon='||coalesce(signedon::text,'NULL')||' user='||coalesce(signeduserid::text,'NULL')||' pt='||coalesce(processtype,'-'), ' ; ' ORDER BY id) FROM companycontract WHERE id IN (1731,1806)";
    private static final String SUP_SQL = "SELECT 'grup='||coalesce(suppliergroupid::text,'NULL')||' buyerDetermines='||coalesce(buyerdeterminessubsupplier::text,'NULL') FROM supplier WHERE id=1095";
    private static final String SUBSUP_SQL = "SELECT count(*) FROM subsupplier WHERE suppliergroupid IN (SELECT id FROM suppliergroup WHERE buyerid=2)";
    private static final String OV_DSN = OV + "return !!(o&&o.querySelector('.dsn-dialog__title'));";
    private static final String OV_CB = OV + "if(!o)return null;var i=arguments[0];var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis);if(!cs.length)cs=Array.from(o.querySelectorAll('input[type=checkbox]')).filter(vis);var c=cs[i]||null;if(c)c.scrollIntoView({block:'center'});return c;";
    private static final String OV_CB_STATE = OV + "if(!o)return '';var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis);if(!cs.length)cs=Array.from(o.querySelectorAll('input[type=checkbox]')).filter(vis);"
            + "return cs.map(function(c){return 'secili='+!!c.checked+' aktif='+!(c.disabled||c.hasAttribute('disabled'))+' etiket='+((c.getAttribute('aria-label')||c.label||c.textContent||'').replace(/\\s+/g,' ').trim().substring(0,90));}).join(' ; ');";
    private static final String OV_ACC_INFO = OV + "if(!o)return '';function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}var as=Array.from(o.querySelectorAll('.dsn-accordion'));"
            + "return as.length+' accordion: '+as.map(function(a){var h=a.querySelector('.dsn-accordion__header');return (h?T(h):'?')+(a.classList.contains('dsn-accordion--open')?' [ACIK]':' [KAPALI]');}).join(' | ');";
    private static final String OV_DL = OV + "if(!o)return null;var a=Array.from(o.querySelectorAll('a')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('indir')>=0;})[0];if(a)a.scrollIntoView({block:'center'});return a||null;";
    private static final String OV_DL_INFO = OV + "if(!o)return 'OVERLAY YOK';var a=Array.from(o.querySelectorAll('a')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('indir')>=0;})[0];return a?('href='+a.getAttribute('href')+' download='+a.hasAttribute('download')+' metin='+(a.textContent||'').trim()):'INDIR YOK';";
    private static final String OV_TITLE_EL = OV + "if(!o)return null;return o.querySelector('.dsn-dialog__title')||o.querySelector('h1,h2,h3,[class*=title],[class*=header]')||o;";
    private static final String OV_TABLE_ROWS = OV + "if(!o)return 0;return o.querySelectorAll('table tr').length;";
    private static final String FAC_BTN = OV + "if(!o)return null;var t=arguments[0];var gs=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis);"
            + "for(var gi=0;gi<gs.length;gi++){var rs=Array.from(gs[gi].shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "for(var i=0;i<rs.length;i++){var cs=Array.from(rs[i].querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;});"
            + "var txt=fold(cs.map(function(c){return c?(c.innerText||c.textContent||''):'';}).join(' | '));if(txt.indexOf(t)<0)continue;"
            + "for(var k=0;k<cs.length;k++){var c=cs[k];if(!c)continue;var bs=Array.from(c.querySelectorAll('vaadin-button,button'));"
            + "for(var j=0;j<bs.length;j++){var f=fold(bs[j].textContent);if(f==='var'||f==='yok'){bs[j].scrollIntoView({block:'center'});return bs[j];}}}}}return null;";
    private static final String FAC_ROWS = OV + "if(!o)return '';var gs=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis);var out=[];"
            + "gs.forEach(function(g,gi){var rs=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});rs.forEach(function(r){var cs=Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?(c.innerText||c.textContent||'').replace(/\\s+/g,' ').trim():'';});"
            + "var t=cs.join(' | ');if(fold(t).indexOf('yatirim')>=0||fold(t).indexOf('akbank')>=0)out.push('G'+gi+': '+t.substring(0,200));});});return out.join(' || ');";
    private static final String MENU_ITEM = "var t=arguments[0];var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay')&&fold(e.textContent)===t;});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c[0];";

    private String ccState() {
        return dbn(CC_SQL);
    }

    private String supState() {
        return dbn(SUP_SQL);
    }

    private String conState() {
        return dbn(CON_SQL);
    }

    private String uaSince() {
        try {
            return String.valueOf(kit.db("SELECT id,userid,actiondate,actionstatus,left(coalesce(action,''),170) a,left(coalesce(errormessage,''),120) e FROM useractions WHERE id>" + ua0
                    + " AND (userid IN (1634,1412) OR firmid=998) ORDER BY id LIMIT 60"));
        } catch (Throwable t) {
            return "UA SQL HATA: " + t.getMessage();
        }
    }

    private Set<String> downloadsNow() throws IOException {
        if (!Files.isDirectory(DOWNLOADS)) {
            return new HashSet<>();
        }
        try (Stream<Path> s = Files.list(DOWNLOADS)) {
            return s.map(p -> p.getFileName().toString()).collect(Collectors.toSet());
        }
    }

    private String downloadFromOverlay(String prefix) throws Exception {
        Files.createDirectories(DL_OUT);
        Set<String> before = downloadsNow();
        String info = Ls(OV_DL_INFO);
        if (!kit.clickElementFromPolled(6, OV_DL)) {
            return "INDIR TIKLANAMADI | " + info;
        }
        Path got = null;
        long end = System.currentTimeMillis() + 40000;
        while (System.currentTimeMillis() < end && got == null) {
            ReproKit.sleep(1000);
            for (String n : downloadsNow()) {
                if (!before.contains(n) && !n.endsWith(".crdownload") && !n.endsWith(".tmp")) {
                    got = DOWNLOADS.resolve(n);
                }
            }
        }
        if (got == null) {
            return "dosya inmedi (40 sn) | " + info + " | toast=" + kit.toasts();
        }
        ReproKit.sleep(1500);
        long size = Files.size(got);
        byte[] head = new byte[5];
        try (InputStream in = Files.newInputStream(got)) {
            int r = in.read(head);
            if (r < 5) {
                head = java.util.Arrays.copyOf(head, Math.max(r, 0));
            }
        }
        Path dest = DL_OUT.resolve(prefix + "_" + got.getFileName());
        Files.move(got, dest, StandardCopyOption.REPLACE_EXISTING);
        return "dosya=" + got.getFileName() + " boyut=" + size + " bayt basi='" + new String(head, StandardCharsets.ISO_8859_1) + "' | " + info + " | -> grup18/_indirilen/" + dest.getFileName();
    }

    private void focusDialog() {
        Object t = kit.js(OV_TITLE_EL);
        if (t instanceof WebElement) {
            try {
                ((WebElement) t).click();
            } catch (Throwable ignore) {
                kit.js("arguments[0].focus&&arguments[0].focus();", t);
            }
        }
        ReproKit.sleep(400);
    }

    private void key(org.openqa.selenium.Keys k) {
        new org.openqa.selenium.interactions.Actions(d()).sendKeys(k).perform();
    }

    private String ccDtfOrSup() {
        String acc = Ls(OV_ACC_INFO);
        return has(acc, "dtf") ? "DTF" : "SUP";
    }

    private boolean openSignFromPage() {
        waitNoToast(8);
        int n = ovCount();
        if (!clickPageBtn("okudum ve kabul ediyorum")) {
            kit.note("Sayfada 'Okudum ve Kabul Ediyorum' butonu yok | " + ReproKit.abbreviate(body(), 600));
            return false;
        }
        return waitOv(n + 1, 20);
    }

    // Sayfadaki (dialog disi) gridleri sona kaydirir: taslak A2026_79821 sanal kaydirmada render edilmemis olabilir (run1 eski kabuk)
    private static final String GRID_END = "var gs=Array.from(document.querySelectorAll('vaadin-grid')).filter(function(g){return !g.closest('vaadin-dialog-overlay')&&g.offsetHeight>0;});"
            + "gs.forEach(function(g){try{g.scrollToIndex(Math.max(0,(g.size||2000)-1));}catch(e){}});return gs.length;";

    private boolean openDraftAuction() {
        waitGridData(30);
        int n = ovCount();
        boolean hit = kit.clickElementFromPolled(6, lib + ROW_BTN_JS, AUCTION_REF);
        if (!hit) {
            kit.note("Taslak satiri gorunmuyor, grid sona kaydiriliyor: " + kit.js(GRID_END));
            ReproKit.sleep(2500);
            hit = kit.clickElementFromPolled(10, lib + ROW_BTN_JS, AUCTION_REF);
        }
        if (!hit) {
            kit.note("Taslak satiri/DEVAM ET yok: " + Ls(ROW_TXT_JS, AUCTION_REF));
            return false;
        }
        return waitOv(n + 1, 30);
    }

    private boolean openFacContract(String rowFold) {
        int n = ovCount();
        if (!kit.clickElementFromPolled(10, FAC_BTN, rowFold)) {
            kit.note("Faktoring satiri sozlesme butonu yok (" + rowFold + "): " + Ls(FAC_ROWS));
            return false;
        }
        return waitOv(n + 1, 15);
    }

    private String facBtnText(String rowFold) {
        Object b = kit.js(FAC_BTN, rowFold);
        return b instanceof WebElement ? String.valueOf(kit.js("return (arguments[0].textContent||'').trim();", b)) : "BUTON YOK";
    }

    private boolean openServiceFee(boolean legacy) {
        int n = ovCount();
        boolean d1 = legacy ? kit.clickElementFromPolled(10, LEGACY_RE_JS, "destek") : clickPageBtn("destek");
        kit.note("Destek tik (" + (legacy ? "eski" : "yeni") + ")=" + d1);
        ReproKit.sleep(1200);
        boolean d2 = kit.clickElementFromPolled(8, MENU_ITEM, "hizmet bedeli");
        kit.note("Hizmet Bedeli tik=" + d2);
        return d1 && d2 && waitOv(n + 1, 15);
    }

    private String closeAuctionDialog() {
        int before = ovCount();
        String r = closeTop("x");
        if (ovCount() >= before) {
            String c = confirmClick("evet");
            r += " | onay=" + c;
            waitOvBelow(before, 10);
        }
        if (ovCount() >= before) {
            r += " | " + closeTop("kapat");
        }
        return r;
    }

    private List<Map<String, String>> contractRows() {
        try {
            return kit.db("SELECT id::text id,companyid::text companyid,factoringid::text factoringid,coalesce(buyerid::text,'') buyerid FROM contract WHERE companyid=998 ORDER BY id");
        } catch (Throwable t) {
            return new ArrayList<>();
        }
    }

    /** Uretilen/degisen veriyi baslangica alir; idempotent (@After da cagirir). */
    private String g18DataRollback() {
        StringBuilder r = new StringBuilder();
        try {
            if (ccTouched) {
                if (ccSupSnap != null && !ccSupSnap.isEmpty() && !"fark yok".equals(diffRow("companycontract", CC_SUP, ccSupSnap))) {
                    restoreRow("companycontract", CC_SUP, ccSupSnap);
                    r.append("companycontract 1731 geri yazildi; ");
                }
                if (ccDtfSnap != null && !ccDtfSnap.isEmpty() && !"fark yok".equals(diffRow("companycontract", CC_DTF, ccDtfSnap))) {
                    restoreRow("companycontract", CC_DTF, ccDtfSnap);
                    r.append("companycontract 1806 geri yazildi; ");
                }
                ccTouched = false;
            }
            if (supTouched && supSnap != null && !supSnap.isEmpty() && !"fark yok".equals(diffRow("supplier", SUPPLIER_ID, supSnap))) {
                restoreRow("supplier", SUPPLIER_ID, supSnap);
                r.append("supplier 1095 geri yazildi; ");
            }
            supTouched = false;
            if (conTouched) {
                Set<String> keep = new HashSet<>();
                for (Map<String, String> m : contractRows0) {
                    keep.add(m.get("id"));
                }
                for (Map<String, String> m : contractRows()) {
                    if (!keep.contains(m.get("id"))) {
                        dbExec("DELETE FROM contract WHERE id=? AND companyid=998", Long.parseLong(m.get("id")));
                        r.append("contract ").append(m.get("id")).append(" silindi; ");
                    }
                }
                Set<String> now = new HashSet<>();
                for (Map<String, String> m : contractRows()) {
                    now.add(m.get("id"));
                }
                for (Map<String, String> m : contractRows0) {
                    if (!now.contains(m.get("id"))) {
                        dbExec("INSERT INTO contract(id,companyid,factoringid,buyerid) VALUES (?,?,?,?)", Long.parseLong(m.get("id")), Long.parseLong(m.get("companyid")),
                                Long.parseLong(m.get("factoringid")), m.get("buyerid").isEmpty() ? null : Long.parseLong(m.get("buyerid")));
                        r.append("contract ").append(m.get("id")).append(" yeniden eklendi; ");
                    }
                }
                conTouched = false;
            }
        } catch (Throwable t) {
            r.append("GERI ALMA HATASI: ").append(t);
        }
        return r.length() == 0 ? "geri alinacak veri yok" : r.toString();
    }

    @After(value = "@repro-s134-v2-company-g18", order = 45000)
    public void g18RollbackFinally() {
        kit.progress("@After G18 veri: " + g18DataRollback());
    }

    // ------------------------------------------------------------------ adimlar

    @When("[S134G18] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: kabuk ayari + sozlesme/tedarikci/sozlesme durumu/taslak teklif talebi", true, () -> {
            prevShellVal = shellDb();
            prevHasCompany = hasCompany(prevShellVal);
            ccSupSnap = snapRow("companycontract", CC_SUP);
            ccDtfSnap = snapRow("companycontract", CC_DTF);
            supSnap = snapRow("supplier", SUPPLIER_ID);
            aucSnap = snapRow("auction", AUCTION_ID);
            Assert.assertFalse(ccSupSnap.isEmpty() || ccDtfSnap.isEmpty() || supSnap.isEmpty() || aucSnap.isEmpty(), "Baslangic kayitlarindan biri yok");
            contractRows0 = contractRows();
            contracts0 = conState();
            ua0 = Long.parseLong(dbn("SELECT coalesce(max(id),0) FROM useractions").trim());
            g18.append("ON DURUM ").append(ReproKit.now()).append(NL).append("NEW_SHELL_USER_TYPES=").append(prevShellVal).append(NL)
                    .append("companycontract: ").append(ccState()).append(NL)
                    .append("supplier 1095 (ALBC): ").append(supState()).append(" | ALBC gruplari: ").append(dbn("SELECT string_agg(id||':'||name,', ' ORDER BY id) FROM suppliergroup WHERE buyerid=2")).append(" | alt tedarikci (ALBC gruplari)=").append(dbn(SUBSUP_SQL)).append(NL)
                    .append("contract (998): ").append(contracts0).append(" | alici 145 faktoringleri: ").append(dbn("SELECT string_agg(bf.factoringid||':'||f.name,', ' ORDER BY bf.factoringid) FROM buyerfactoring bf JOIN factoring f ON f.id=bf.factoringid WHERE bf.buyerid=145")).append(NL)
                    .append("auction 79821: ").append(dbn("SELECT referenceno||' '||status||' alici='||buyerid FROM auction WHERE id=79821")).append(NL)
                    .append("whitelabel 1 yardim butonu: ").append(dbn("SELECT ishelpbuttonvisible::text FROM whitelabelconfigs WHERE id=1")).append(NL)
                    .append("useractions max id=").append(ua0).append(NL);
            evid("g18_on_durum.txt", g18.toString());
        });
    }

    @When("[S134G18] iki sozlesme gecici imzasiz yapilir")
    public void unsign() throws Exception {
        st("Veri: companycontract 1731 + 1806 gecici imzasiz (signed=false, signedon/signeduserid NULL; shown=true kalir -> giris penceresi tetiklenmez)", true, () -> {
            ccTouched = true;
            dbExec("UPDATE companycontract SET signed=false, signedon=NULL, signeduserid=NULL WHERE id IN (1731,1806) AND companyid=998");
            g18.append("Imzasiz yapildi: ").append(ccState()).append(NL);
            evid("g18_on_durum.txt", g18.toString());
        });
    }

    @When("[S134G18] eski kabuk hazirlanir")
    public void eskiKabuk() throws Exception {
        st("Eski kabuk: COMPANY gecici cikarilir + firma 998", true, () -> {
            if (prevHasCompany) {
                rolledBack = false;
                setShellCompany(false);
            }
            switchFirmRetry(false);
        });
    }

    @When("[S134G18] eski dialoglar yakalanir")
    public void eskiDialoglar() throws Exception {
        st("ESKI: Lisans Sozlesmesi, Alici Duzenle, Hizmet Bedeli, Sozlesme Durumu", false, () -> {
            String cc0 = ccState();
            String sup0 = supState();
            String con0 = conState();
            StringBuilder sb = new StringBuilder("ESKI KABUK ").append(ReproKit.now()).append(NL);
            sub(sb, "eski sozlesmeler", () -> {
                openLegacyMenu(new String[]{"yonetim paneli", "hesap ayarlari"}, "sozlesmeler");
                waitGridData(20);
                snap("6312_eski_ekran");
                sb.append("Eski Sozlesmeler metni: ").append(ReproKit.abbreviate(body(), 900)).append(NL);
                if (openSignFromPage()) {
                    snap("6312_eski");
                    dlgEvid("6312_eski_dom.txt");
                    sb.append("Eski Lisans Sozlesmesi: baslik=").append(title()).append(" | butonlar=").append(btns()).append(" | onay kutulari=").append(Ls(OV_CB_STATE)).append(" | indir=").append(Ls(OV_DL_INFO)).append(" | stil=").append(Ls(OV_STYLE)).append(NL);
                    focusDialog();
                    key(org.openqa.selenium.Keys.ENTER);
                    String toast = kit.pollToast("sozlesme secimi", 8);
                    sb.append("Eski: secimsiz ENTER -> toast=").append(toast).append(" acik=").append(ovCount()).append(NL);
                    waitNoToast(8);
                    int n = ovCount();
                    focusDialog();
                    key(org.openqa.selenium.Keys.ESCAPE);
                    boolean cl = waitOvBelow(n, 8);
                    sb.append("Eski: ESC -> kapandi=").append(cl).append(" DB=").append(ccState()).append(NL);
                    if (!cl) {
                        if (!clickOvBtn("daha sonra hatirlat")) {
                            closeAll();
                        }
                    }
                } else {
                    sb.append("Eski Lisans Sozlesmesi ACILMADI").append(NL);
                }
                closeAll();
            });
            sub(sb, "eski alicilar", () -> {
                openLegacyMenu(new String[]{"yonetim paneli", "hesap ayarlari"}, "alicilar");
                waitGridData(20);
                snap("6331_eski_ekran");
                sb.append("Eski Alicilar metni: ").append(ReproKit.abbreviate(body(), 700)).append(NL);
                if (openRowEdit("ALBC")) {
                    snap("6331_eski");
                    dlgEvid("6331_eski_dom.txt");
                    sb.append("Eski Alici Duzenle: baslik=").append(title()).append(" | etiketler=").append(Ls(OV_LABELS)).append(" | alanlar=").append(fields()).append(" | butonlar=").append(btns()).append(" | stil=").append(Ls(OV_STYLE)).append(NL);
                    if (!clickOvBtn("kapat")) {
                        closeAll();
                    }
                    waitOvBelow(1, 8);
                } else {
                    sb.append("Eski Alici Duzenle ACILMADI").append(NL);
                }
                closeAll();
            });
            sub(sb, "eski hizmet bedeli", () -> {
                if (openServiceFee(true)) {
                    snap("6330_eski");
                    dlgEvid("6330_eski_dom.txt");
                    legacyFeeText = ovText();
                    sb.append("Eski Hizmet Bedeli: baslik=").append(title()).append(" | tablo satiri=").append(kit.js(OV_TABLE_ROWS)).append(" | butonlar=").append(btns()).append(" | stil=").append(Ls(OV_STYLE)).append(" | metin=").append(ReproKit.abbreviate(legacyFeeText, 600)).append(NL);
                    if (!clickOvBtn("kapat")) {
                        closeAll();
                    }
                } else {
                    sb.append("Eski Hizmet Bedeli ACILMADI | yapraklar: ").append(ReproKit.abbreviate(String.valueOf(kit.js(LEAF_JS)), 800)).append(NL);
                }
                closeAll();
            });
            sub(sb, "eski taslak teklif talebi", () -> {
                openLegacyMenu(new String[]{"teklif talepleri", "ana sayfa", "islemler"}, "taslak teklif talepleri");
                snap("6332_eski_ekran");
                if (openDraftAuction()) {
                    snap("6332_eski_teklif_talebi");
                    sb.append("Eski Teklif Talebi dialogu: baslik=").append(title()).append(" | faktoring satirlari=").append(Ls(FAC_ROWS)).append(NL);
                    if (openFacContract("yatirim")) {
                        snap("6332_eski");
                        dlgEvid("6332_eski_dom.txt");
                        sb.append("Eski Sozlesme Durumu: baslik=").append(title()).append(" | alanlar=").append(fields()).append(" | etiketler=").append(Ls(OV_LABELS)).append(" | butonlar=").append(btns()).append(" | stil=").append(Ls(OV_STYLE)).append(NL);
                        if (!clickOvBtn("kapat")) {
                            closeTop("esc");
                        }
                        waitOvBelow(2, 8);
                    } else {
                        sb.append("Eski Sozlesme Durumu ACILMADI").append(NL);
                    }
                    sb.append("Eski Teklif Talebi kapatma: ").append(closeAuctionDialog()).append(NL);
                } else {
                    sb.append("Eski Teklif Talebi ACILMADI").append(NL);
                }
                closeAll();
            });
            sb.append("DB once: cc=").append(cc0).append(" | sup=").append(sup0).append(" | contract=").append(con0).append(NL)
                    .append("DB sonra: cc=").append(ccState()).append(" | sup=").append(supState()).append(" | contract=").append(conState()).append(NL);
            evid("g18_eski_ozet.txt", sb.toString());
            kit.check("eski", "Eski akis DB'yi degistirmedi", cc0.equals(ccState()) && sup0.equals(supState()) && con0.equals(conState()), sb.toString());
        });
    }

    @When("[S134G18] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shellOn() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + COMPANY", true, () -> {
            if (!hasCompany(shellDb())) {
                rolledBack = false;
                setShellCompany(true);
            }
            kit.check("kurulum", "COMPANY yeni kabukta", hasCompany(shellDb()), shellDb());
        });
    }

    @When("[S134G18] firma 998 gecilir yeni kabuk")
    public void firmaYeni() throws Exception {
        st("Firma 998 gecis (YENI KABUK)", true, () -> {
            switchFirmRetry(true);
            ReproKit.sleep(2000);
            closeAll();
        });
    }

    @When("[S134G18] 6312 lisans sozlesmesi dialogu")
    public void yeni6312() throws Exception {
        st("#6312 YENI: Sozlesmeler > Okudum ve Kabul Ediyorum (CompanyLicenceAgreementDialogV2)", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("sozlesmeler"), "Yeni kabukta Sozlesmeler menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            waitGridData(20);
            snap("6312_yeni_ekran");
            String cc0 = ccState();
            ay.append("Sozlesmeler ekrani: ").append(ReproKit.abbreviate(body(), 900)).append(NL);
            final String[] first = {""};
            sub(ay, "L1 acilis", () -> {
                Assert.assertTrue(openSignFromPage(), "Lisans Sozlesmesi dialogu acilmadi");
                first[0] = ccDtfOrSup();
                snap("6312_yeni");
                dlgEvid("6312_yeni_dom.txt");
                String t = title();
                String b = btns();
                fn("L1", "Acilis (satir 'Okudum ve Kabul Ediyorum')", "DsnDialog; baslik 'Sozlesmeler (1 adet)'; bilgi + yonerge metni; 1 accordion '1. <tur> [- <alici>]' acik; sozlesme metni, ayirici, onay kutusu, INDIR; butonlar Daha Sonra Hatirlat + Okudum ve Kabul Ediyorum (Kapat gizli, imza yetkisi var)",
                        "baslik=" + t + " | dsn=" + kit.js(OV_DSN) + " | " + Ls(OV_ACC_INFO) + " | kutular=" + Ls(OV_CB_STATE) + " | indir=" + Ls(OV_DL_INFO) + " | butonlar=" + b + " | stil=" + Ls(OV_STYLE) + " | metin=" + ReproKit.abbreviate(ovText(), 500),
                        cc0, has(t, "sozlesmeler (1 adet)") && Boolean.TRUE.equals(kit.js(OV_DSN)) && has(b, "daha sonra hatirlat") && has(b, "okudum ve kabul ediyorum") && !has(b, "kapat") ? "OK" : "FARK");
                String pageDis = String.valueOf(kit.js("var bs=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay')&&fold(e.textContent)==='okudum ve kabul ediyorum';});return bs.map(function(b){return b.disabled||b.hasAttribute('disabled');}).join(',');"));
                fn("L1b", "Acikken satir butonu", "tiklanan satir butonu pasif (cift acilmaz)", "satir butonlari pasif mi=" + pageDis, "-", pageDis.contains("true") ? "OK" : "GOZLEM");
            });
            sub(ay, "L2 accordion", () -> {
                String a1 = Ls(OV_ACC, 0, true);
                ReproKit.sleep(900);
                String a1r = Ls(OV_ACC, 0, false);
                String a2 = Ls(OV_ACC, 0, true);
                ReproKit.sleep(900);
                String a2r = Ls(OV_ACC, 0, false);
                fn("L2", "Accordion ac/kapa", "1. tik kapanir, 2. tik acilir", "1.tik=" + a1 + "/" + a1r + " 2.tik=" + a2 + "/" + a2r, "-", "KAPALI".equals(a1r) && "ACIK".equals(a2r) ? "OK" : "GOZLEM");
            });
            sub(ay, "L3 indir", () -> {
                String fname = dbn("SELECT ct.filename FROM companycontract cc JOIN contracttext ct ON ct.id=cc.contractid WHERE cc.id=?", "DTF".equals(first[0]) ? CC_DTF : CC_SUP);
                String r = downloadFromOverlay("6312_yeni");
                String ua = uaSince();
                fn("L3", "INDIR", "sozlesme dosyasi iner (contracttext.filename=" + fname + "), dialog acik kalir", r + " | acik=" + ovCount(), "ua=" + ReproKit.abbreviate(ua, 300), r.startsWith("dosya=") && r.contains(fname) && ovCount() > 0 ? "OK" : "FARK");
            });
            sub(ay, "L4 secimsiz kabul", () -> {
                waitNoToast(6);
                int n = ovCount();
                clickOvBtn("okudum ve kabul ediyorum");
                String toast = kit.pollToast("sozlesme secimi", 8);
                snap("6312_yeni_secimsiz_kabul");
                fn("L4", "Kutu isaretsiz 'Okudum ve Kabul Ediyorum'", "uyari 'Lutfen sozlesme secimi yapiniz.'; dialog acik; DB degismez", "toast=" + toast + " | acik=" + ovCount() + " (once " + n + ")", ccState(), has(toast, "sozlesme secimi") && ovCount() == n && cc0.equals(ccState()) ? "OK" : "FARK");
            });
            sub(ay, "L4b secimsiz enter", () -> {
                waitNoToast(8);
                int n = ovCount();
                focusDialog();
                key(org.openqa.selenium.Keys.ENTER);
                String toast = kit.pollToast("sozlesme secimi", 8);
                fn("L4b", "Kutu isaretsiz ENTER", "Enter kisayolu 'Okudum ve Kabul Ediyorum'u tetikler -> ayni uyari; dialog acik", "toast=" + toast + " | acik=" + ovCount(), ccState(), has(toast, "sozlesme secimi") && ovCount() == n ? "OK" : "FARK");
            });
            sub(ay, "L5 kutu isaretle-kaldir", () -> {
                waitNoToast(8);
                kit.clickElementFromPolled(5, OV_CB, 0);
                ReproKit.sleep(700);
                String s1 = Ls(OV_CB_STATE);
                kit.clickElementFromPolled(5, OV_CB, 0);
                ReproKit.sleep(700);
                String s2 = Ls(OV_CB_STATE);
                clickOvBtn("okudum ve kabul ediyorum");
                String toast = kit.pollToast("sozlesme secimi", 8);
                fn("L5", "Kutu isaretle sonra kaldir + Kabul", "secim listeden cikar -> yine uyari; DB degismez", "isaretli=" + s1 + " | kaldirildi=" + s2 + " | toast=" + toast, ccState(), has(s1, "secili=true") && has(s2, "secili=false") && has(toast, "sozlesme secimi") && cc0.equals(ccState()) ? "OK" : "FARK");
            });
            sub(ay, "L6 x", () -> {
                waitNoToast(8);
                String r = closeTop("x");
                ReproKit.sleep(1200);
                String pageEn = String.valueOf(kit.js("var bs=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay')&&fold(e.textContent)==='okudum ve kabul ediyorum';});return bs.map(function(b){return !(b.disabled||b.hasAttribute('disabled'));}).join(',');"));
                fn("L6", "Baslik X (kapat)", "dialog kapanir; imza yok; satir butonu yeniden aktif", r + " | satir butonlari aktif=" + pageEn, ccState(), r.contains("kapandi") && cc0.equals(ccState()) && !pageEn.contains("false") ? "OK" : "FARK");
            });
            sub(ay, "L7 esc", () -> {
                Assert.assertTrue(openSignFromPage(), "dialog acilmadi (esc)");
                focusDialog();
                String r = closeTop("esc");
                fn("L7", "ESC", "imza yetkili kullanicida 'Daha Sonra Hatirlat' tetiklenir -> kapanir; imza yok (shown zaten true)", r, ccState(), r.contains("kapandi") && cc0.equals(ccState()) ? "OK" : "FARK");
            });
            sub(ay, "L8 hatirlat", () -> {
                Assert.assertTrue(openSignFromPage(), "dialog acilmadi (hatirlat)");
                int n = ovCount();
                clickOvBtn("daha sonra hatirlat");
                boolean cl = waitOvBelow(n, 10);
                String ua = uaSince();
                fn("L8", "Daha Sonra Hatirlat", "kapanir; sozlesme imzasiz kalir (TZF/DTF icin shown=true + hatirlatma islem kaydi)", "kapandi=" + cl, ccState() + " | ua=" + ReproKit.abbreviate(ua, 400), cl && cc0.equals(ccState()) ? "OK" : "FARK");
            });
            sub(ay, "L9 kabul", () -> {
                Assert.assertTrue(openSignFromPage(), "dialog acilmadi (kabul)");
                String which = ccDtfOrSup();
                long id = "DTF".equals(which) ? CC_DTF : CC_SUP;
                kit.clickElementFromPolled(5, OV_CB, 0);
                ReproKit.sleep(700);
                snap("6312_yeni_kutu_isaretli");
                int n = ovCount();
                clickOvBtn("okudum ve kabul ediyorum");
                boolean cl = waitOvBelow(n, 12);
                ReproKit.sleep(2500);
                waitIdle(15);
                String row = dbn("SELECT 'signed='||signed||' signedon='||coalesce(signedon::text,'NULL')||' user='||coalesce(signeduserid::text,'NULL')||' pt='||coalesce(processtype,'-')||' shown='||shown FROM companycontract WHERE id=?", id);
                String ua = uaSince();
                snap("6312_yeni_kabul_sonrasi");
                fn("L9", "Kutu isaretli + 'Okudum ve Kabul Ediyorum' (" + which + ", cc " + id + ")", "kapanir; companycontract signed=true, signedon dolu, signeduserid=oturum kullanicisi, processtype=WEB; islem kaydi 'Sozlesme basariyla onaylandi. Sozlesme ID: " + id + "'; tablo yenilenir (satirda 'Okudum ve kabul ettim')",
                        "kapandi=" + cl + " | ekran=" + ReproKit.abbreviate(body(), 400), row + " | ua=" + ReproKit.abbreviate(ua, 500), cl && row.startsWith("signed=true") && !row.contains("signedon=NULL") && has(ua, "Sözleşme ID: " + id) ? "OK" : "FARK");
            });
            sub(ay, "L10 enter ile kabul", () -> {
                Assert.assertTrue(openSignFromPage(), "ikinci sozlesme dialogu acilmadi");
                String which = ccDtfOrSup();
                long id = "DTF".equals(which) ? CC_DTF : CC_SUP;
                String acc = Ls(OV_ACC_INFO);
                kit.clickElementFromPolled(5, OV_CB, 0);
                ReproKit.sleep(700);
                int n = ovCount();
                focusDialog();
                key(org.openqa.selenium.Keys.ENTER);
                boolean cl = waitOvBelow(n, 12);
                ReproKit.sleep(2500);
                waitIdle(15);
                String row = dbn("SELECT 'signed='||signed||' signedon='||coalesce(signedon::text,'NULL')||' user='||coalesce(signeduserid::text,'NULL')||' pt='||coalesce(processtype,'-') FROM companycontract WHERE id=?", id);
                snap("6312_yeni_enter_sonrasi");
                fn("L10", "Kutu isaretli + ENTER (" + which + ", cc " + id + ")", "Enter kisayolu kabul eder; kapanir; signed=true", "accordion=" + acc + " | kapandi=" + cl + " | ekran=" + ReproKit.abbreviate(body(), 300), row, cl && row.startsWith("signed=true") ? "OK" : "FARK");
            });
            sub(ay, "L11 geri alma", () -> {
                String rb = g18DataRollback();
                ccTouched = true;
                dbExec("UPDATE companycontract SET signed=false, signedon=NULL, signeduserid=NULL WHERE id IN (1731,1806) AND companyid=998");
                fn("L11", "Ara geri alma", "1731/1806 tekrar imzasiz (adim sonu tam geri alma DB read-back'te)", rb, ccState(), "OK");
            });
            evid("g18_6312_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G18] 6331 alici duzenle dialogu")
    public void yeni6331() throws Exception {
        st("#6331 YENI: Alicilar > DUZENLE (CompanyEditBuyerDialogV2)", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("alicilar"), "Yeni kabukta Alicilar menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            waitGridData(20);
            snap("6331_yeni_ekran");
            String s0 = supState();
            ay.append("Alicilar ekrani: ").append(ReproKit.abbreviate(body(), 700)).append(NL);
            sub(ay, "A1 acilis", () -> {
                Assert.assertTrue(openRowEdit("ALBC"), "Alici Duzenle acilmadi");
                snap("6331_yeni");
                dlgEvid("6331_yeni_dom.txt");
                String t = title();
                String b = btns();
                String f = fields();
                fn("A1", "Acilis (ALBC satiri DUZENLE)", "DsnDialog 'Alici Duzenle'; 'Tedarikci Grubu' secim alani (bos, DB grup NULL); Kapat (cerceveli) + Kaydet (dolu); X", "baslik=" + t + " | dsn=" + kit.js(OV_DSN) + " | alanlar=" + f + " | butonlar=" + b + " | stil=" + Ls(OV_STYLE),
                        s0, has(t, "alici duzenle") && Boolean.TRUE.equals(kit.js(OV_DSN)) && has(b, "kaydet") && has(b, "kapat") ? "OK" : "FARK");
            });
            sub(ay, "A2 secenekler", () -> {
                String o = optionsOf("tedarikci grubu");
                String dbg = dbn("SELECT string_agg(name,' ; ' ORDER BY id) FROM suppliergroup WHERE buyerid=2");
                fn("A2", "Tedarikci Grubu secenekleri", "alicinin (ALBC) tedarikci gruplari: " + dbg, o, dbg, has(o, "tarim") && has(o, "segment 1") ? "OK" : "FARK");
            });
            sub(ay, "A3 kapat", () -> {
                String r = closeTop("kapat");
                fn("A3", "Kapat", "kapanir, DB degismez", r, supState(), r.contains("kapandi") && s0.equals(supState()) ? "OK" : "FARK");
            });
            sub(ay, "A4 esc", () -> {
                Assert.assertTrue(openRowEdit("ALBC"), "acilmadi (esc)");
                String r = closeTop("esc");
                fn("A4", "ESC", "kapanir, DB degismez", r, supState(), r.contains("kapandi") && s0.equals(supState()) ? "OK" : "FARK");
            });
            sub(ay, "A5 x", () -> {
                Assert.assertTrue(openRowEdit("ALBC"), "acilmadi (x)");
                pickInOv("tedarikci grubu", "tarim");
                String r = closeTop("x");
                fn("A5", "Secim yapip X", "kapanir, kaydedilmez", r, supState(), r.contains("kapandi") && s0.equals(supState()) ? "OK" : "FARK");
            });
            sub(ay, "A6 kaydet", () -> {
                Assert.assertTrue(openRowEdit("ALBC"), "acilmadi (kaydet)");
                supTouched = true;
                boolean p = pickInOv("tedarikci grubu", "tarim");
                String f = fields();
                snap("6331_yeni_secili");
                int n = ovCount();
                waitNoToast(6);
                clickOvBtn("kaydet");
                String toast = kit.pollToast("basariyla", 10);
                boolean cl = waitOvBelow(n, 10);
                ReproKit.sleep(2000);
                String s1 = supState();
                String ua = uaSince();
                snap("6331_yeni_kaydet_sonrasi");
                fn("A6", "TARIM sec + Kaydet", "basari bildirimi 'Tedarikci grubu kaydetme islemi basariyla gerceklesti.'; kapanir; supplier.suppliergroupid=49; islem kaydi", "secildi=" + p + " alan=" + f + " | toast=" + toast + " | kapandi=" + cl + " | ekran=" + ReproKit.abbreviate(body(), 300),
                        s1 + " | ua=" + ReproKit.abbreviate(ua, 300), cl && s1.startsWith("grup=49") && has(toast, "basariyla") ? "OK" : "FARK");
            });
            sub(ay, "A7 temizle + kaydet", () -> {
                Assert.assertTrue(openRowEdit("ALBC"), "acilmadi (temizle)");
                String f0 = fields();
                Object clr = kit.js(OV + "if(!o)return null;var c=Array.from(o.querySelectorAll('[part~=\"clear-button\"]')).filter(vis)[0];if(c)return c;var hs=Array.from(o.querySelectorAll('*')).filter(function(e){return e.shadowRoot;});"
                        + "for(var i=0;i<hs.length;i++){var x=hs[i].shadowRoot.querySelector('[part~=\"clear-button\"]');if(x&&vis(x))return x;}return null;");
                String how;
                if (clr instanceof WebElement) {
                    kit.js("arguments[0].click();", clr);
                    how = "temizle butonu";
                } else {
                    Object in = kit.js(OV + "if(!o)return null;return Array.from(o.querySelectorAll('input')).filter(vis)[0]||null;");
                    if (in instanceof WebElement) {
                        ((WebElement) in).sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"));
                        ((WebElement) in).sendKeys(org.openqa.selenium.Keys.DELETE);
                    }
                    how = "TEMIZLE BUTONU YOK -> input silindi";
                }
                ReproKit.sleep(900);
                String f1 = fields();
                snap("6331_yeni_temizlendi");
                int n = ovCount();
                waitNoToast(6);
                clickOvBtn("kaydet");
                String toast = kit.pollToast("basariyla", 10);
                boolean cl = waitOvBelow(n, 10);
                ReproKit.sleep(1500);
                String s2 = supState();
                fn("A7", "Yeniden ac (TARIM gelir) + temizle + Kaydet", "acilista TARIM secili; temizleyince bos; Kaydet -> suppliergroupid NULL (geri alma); ALBC alt tedarikci sayisi 0 kalir", "acilis alan=" + f0 + " | " + how + " -> " + f1 + " | toast=" + toast + " | kapandi=" + cl,
                        s2 + " | alt tedarikci=" + dbn(SUBSUP_SQL), cl && has(f0, "tarim") && s2.startsWith("grup=NULL") ? "OK" : "FARK");
            });
            evid("g18_6331_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G18] 6332 sozlesme durumu dialogu")
    public void yeni6332() throws Exception {
        st("#6332 YENI: Taslak Teklif Talepleri > DEVAM ET > Faktoring tablosu Sozlesme (CompanyEditContractDialogV2)", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("taslak teklif talepleri"), "Yeni kabukta Taslak Teklif Talepleri menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            String c0 = conState();
            Assert.assertTrue(openDraftAuction(), "Teklif Talebi (DEVAM ET) acilmadi");
            snap("6332_yeni_teklif_talebi");
            ay.append("Teklif Talebi dialogu: baslik=").append(title()).append(" | faktoring satirlari=").append(Ls(FAC_ROWS)).append(NL);
            sub(ay, "C0 butonlar", () -> {
                String y = facBtnText("yatirim");
                String a = facBtnText("akbank");
                fn("C0", "Faktoring tablosu Sozlesme kolonu", "D YATIRIM (sozlesme yok) 'YOK', Akbank (contract 1302) 'VAR'", "yatirim=" + y + " akbank=" + a, c0, has(y, "yok") && has(a, "var") ? "OK" : "FARK");
            });
            sub(ay, "C1 acilis", () -> {
                Assert.assertTrue(openFacContract("yatirim"), "Sozlesme Durumu acilmadi");
                snap("6332_yeni");
                dlgEvid("6332_yeni_dom.txt");
                String t = title();
                String b = btns();
                String f = fields();
                fn("C1", "Acilis (D YATIRIM 'YOK')", "DsnDialog 'Sozlesme Durumu'; zorunlu 'Sozlesme Durumu' secimi = Yok; Kapat (cerceveli) + Kaydet (dolu); X", "baslik=" + t + " | dsn=" + kit.js(OV_DSN) + " | alanlar=" + f + " | etiketler=" + Ls(OV_LABELS) + " | butonlar=" + b + " | stil=" + Ls(OV_STYLE),
                        c0, has(t, "sozlesme durumu") && Boolean.TRUE.equals(kit.js(OV_DSN)) && has(f, "yok") && has(b, "kaydet") && has(b, "kapat") ? "OK" : "FARK");
            });
            sub(ay, "C2 secenekler", () -> {
                String o = optionsOf("sozlesme durumu");
                fn("C2", "Secenekler", "Var ; Yok", o, "-", has(o, "var") && has(o, "yok") ? "OK" : "FARK");
            });
            sub(ay, "C3 kapat", () -> {
                String r = closeTop("kapat");
                fn("C3", "Kapat", "kapanir; DB degismez; buton YOK kalir", r + " | buton=" + facBtnText("yatirim"), conState(), r.contains("kapandi") && c0.equals(conState()) ? "OK" : "FARK");
            });
            sub(ay, "C4 esc", () -> {
                Assert.assertTrue(openFacContract("yatirim"), "acilmadi (esc)");
                String r = closeTop("esc");
                fn("C4", "ESC", "ust dialog (Sozlesme Durumu) kapanir; Teklif Talebi acik kalir; DB degismez", r + " | acik overlay=" + ovCount(), conState(), r.contains("kapandi") && ovCount() >= 1 && c0.equals(conState()) ? "OK" : "FARK");
            });
            sub(ay, "C5 x", () -> {
                if (ovCount() == 0) {
                    Assert.assertTrue(openDraftAuction(), "Teklif Talebi yeniden acilamadi");
                }
                Assert.assertTrue(openFacContract("yatirim"), "acilmadi (x)");
                pickInOv("sozlesme durumu", "var");
                String r = closeTop("x");
                fn("C5", "Var secip X", "kapanir, kaydedilmez", r + " | buton=" + facBtnText("yatirim"), conState(), r.contains("kapandi") && c0.equals(conState()) ? "OK" : "FARK");
            });
            sub(ay, "C6 var kaydet", () -> {
                Assert.assertTrue(openFacContract("yatirim"), "acilmadi (var)");
                conTouched = true;
                boolean p = pickInOv("sozlesme durumu", "var");
                String f = fields();
                int n = ovCount();
                clickOvBtn("kaydet");
                boolean cl = waitOvBelow(n, 10);
                ReproKit.sleep(2000);
                String c1 = conState();
                String ua = uaSince();
                String btn = facBtnText("yatirim");
                snap("6332_yeni_var_sonrasi");
                fn("C6", "Var + Kaydet", "kapanir; contract (998, 63) eklenir; buton 'VAR' (tik ikonu); islem kaydi 'Sozlesme Durumu kaydetme islemi basariyla gerceklesti.'", "secildi=" + p + " alan=" + f + " | kapandi=" + cl + " | buton=" + btn,
                        c1 + " | ua=" + ReproKit.abbreviate(ua, 300), cl && c1.matches(".*:63(,|$).*") && has(btn, "var") ? "OK" : "FARK");
            });
            sub(ay, "C7 yok kaydet", () -> {
                Assert.assertTrue(openFacContract("yatirim"), "acilmadi (yok)");
                String f0 = fields();
                pickInOv("sozlesme durumu", "yok");
                int n = ovCount();
                clickOvBtn("kaydet");
                boolean cl = waitOvBelow(n, 10);
                ReproKit.sleep(2000);
                String c2 = conState();
                String btn = facBtnText("yatirim");
                snap("6332_yeni_yok_sonrasi");
                fn("C7", "Yeniden ac (Var gelir) + Yok + Kaydet", "acilista Var; Kaydet -> contract satiri silinir (geri alma); buton 'YOK'", "acilis alan=" + f0 + " | kapandi=" + cl + " | buton=" + btn, c2, cl && has(f0, "var") && c0.equals(c2) && has(btn, "yok") ? "OK" : "FARK");
            });
            ay.append("Teklif Talebi kapatma: ").append(closeAuctionDialog()).append(NL)
                    .append("auction 79821 fark: ").append(diffRow("auction", AUCTION_ID, aucSnap)).append(NL);
            closeAll();
            evid("g18_6332_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G18] 6330 hizmet bedeli dialogu")
    public void yeni6330() throws Exception {
        st("#6330 YENI: Navbar Destek > Hizmet Bedeli (DisplayServiceFeeDialogV2)", false, () -> {
            ay.setLength(0);
            closeAll();
            sub(ay, "H1 acilis", () -> {
                Assert.assertTrue(openServiceFee(false), "Hizmet Bedeli acilmadi");
                snap("6330_yeni");
                dlgEvid("6330_yeni_dom.txt");
                String t = title();
                String b = btns();
                String tx = ovText();
                fn("H1", "Acilis (Destek > Hizmet Bedeli)", "DsnDialog 'Hizmet Bedeli'; whitelabel servicefeehtml tablosu; tek buton Kapat (cerceveli); X", "baslik=" + t + " | dsn=" + kit.js(OV_DSN) + " | tablo satiri=" + kit.js(OV_TABLE_ROWS) + " | butonlar=" + b + " | stil=" + Ls(OV_STYLE) + " | metin=" + ReproKit.abbreviate(tx, 600),
                        "servicefeehtml uzunluk=" + dbn("SELECT length(servicefeehtml)::text FROM whitelabelconfigs WHERE id=1"), has(t, "hizmet bedeli") && Boolean.TRUE.equals(kit.js(OV_DSN)) && has(b, "kapat") ? "OK" : "FARK");
                String a = foldTr(tx).replaceAll("[^a-z0-9%]", "").replaceAll("^hizmetbedeli", "").replaceAll("kapat$", "");
                String l = foldTr(legacyFeeText).replaceAll("[^a-z0-9%]", "").replaceAll("^hizmetbedeli", "").replaceAll("kapat$", "");
                fn("H2", "Icerik eskiyle ayni", "tablo metni eski dialogla ayni", "yeni uzunluk=" + a.length() + " eski uzunluk=" + l.length() + " esit=" + a.equals(l) + (a.equals(l) ? "" : " | yeni=" + ReproKit.abbreviate(a, 200) + " | eski=" + ReproKit.abbreviate(l, 200)), "-", !l.isEmpty() && (a.equals(l) || a.contains(l) || l.contains(a)) ? "OK" : "GOZLEM");
            });
            sub(ay, "H3 kapat", () -> {
                if (ovCount() == 0) {
                    openServiceFee(false);
                }
                String r = closeTop("kapat");
                fn("H3", "Kapat", "kapanir", r, "-", r.contains("kapandi") ? "OK" : "FARK");
            });
            sub(ay, "H4 esc", () -> {
                Assert.assertTrue(openServiceFee(false), "acilmadi (esc)");
                String r = closeTop("esc");
                fn("H4", "ESC", "kapanir", r, "-", r.contains("kapandi") ? "OK" : "FARK");
            });
            sub(ay, "H5 x", () -> {
                Assert.assertTrue(openServiceFee(false), "acilmadi (x)");
                String r = closeTop("x");
                fn("H5", "Baslik X", "kapanir; yeniden acilabilir (H3-H5 ardisik acilis)", r, "-", r.contains("kapandi") ? "OK" : "FARK");
            });
            evid("g18_6330_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G18] eski sozlesme durumu dialogu")
    public void eski6332() throws Exception {
        st("ESKI (run2): Taslak Teklif Talepleri > DEVAM ET > Faktoring Sozlesme (CompanyEditContractDialog) + Destek menusu var mi", false, () -> {
            StringBuilder sb = new StringBuilder("ESKI KABUK run2 ").append(ReproKit.now()).append(NL);
            String c0 = conState();
            openLegacyMenu(new String[]{"ana sayfa"}, "taslak teklif talepleri");
            waitGridData(20);
            sb.append("Eski Taslak ekrani Destek menusu: ").append(kit.js(MENU_ITEM, "destek") != null ? "VAR" : "YOK").append(NL);
            if (openDraftAuction()) {
                snap("6332_eski_teklif_talebi");
                sb.append("Eski Teklif Talebi dialogu: baslik=").append(title()).append(" | faktoring satirlari=").append(Ls(FAC_ROWS)).append(NL)
                        .append("Eski Sozlesme butonlari: yatirim=").append(facBtnText("yatirim")).append(" akbank=").append(facBtnText("akbank")).append(NL);
                if (openFacContract("yatirim")) {
                    snap("6332_eski");
                    dlgEvid("6332_eski_dom.txt");
                    sb.append("Eski Sozlesme Durumu: baslik=").append(title()).append(" | alanlar=").append(fields()).append(" | etiketler=").append(Ls(OV_LABELS)).append(" | butonlar=").append(btns()).append(" | stil=").append(Ls(OV_STYLE)).append(NL);
                    int n = ovCount();
                    if (!clickOvBtn("kapat")) {
                        closeTop("esc");
                    }
                    sb.append("Eski Sozlesme Durumu Kapat -> kapandi=").append(waitOvBelow(n, 8)).append(" contract=").append(conState()).append(NL);
                } else {
                    sb.append("Eski Sozlesme Durumu ACILMADI").append(NL);
                }
                sb.append("Eski Teklif Talebi kapatma: ").append(closeAuctionDialog()).append(NL);
            } else {
                sb.append("Eski Teklif Talebi ACILMADI").append(NL);
            }
            closeAll();
            sb.append("contract once=").append(c0).append(" sonra=").append(conState()).append(" | auction 79821 fark=").append(diffRow("auction", AUCTION_ID, aucSnap)).append(NL);
            evid("g18_run2_eski_6332.txt", sb.toString());
            kit.check("eski", "Eski 6332 akisi contract tablosunu degistirmedi", c0.equals(conState()), sb.toString());
        });
    }

    @When("[S134G18] 6330 destek erisim kaniti")
    public void destekErisim() throws Exception {
        st("#6330 YENI: Destek (Navbar) menusu erisim kaniti — white label oturumu yoksa gorunmez", false, () -> {
            StringBuilder sb = new StringBuilder("6330 ERISIM run2 ").append(ReproKit.now()).append(NL);
            closeAll();
            for (String m : new String[]{"taslak teklif talepleri", "aktif teklif talepleri"}) {
                boolean o = openMenu(m);
                ReproKit.sleep(2500);
                waitIdle(20);
                Object d = kit.js(MENU_ITEM, "destek");
                sb.append(m).append(": menu acildi=").append(o).append(" | Destek=").append(d != null ? "VAR" : "YOK")
                        .append(" | navbar butonlari=").append(kit.js("return Array.from(document.querySelectorAll('.dsn-navbar vaadin-button,.dsn-navbar button,[class*=navbar] vaadin-button')).filter(vis).map(function(b){return (b.textContent||'').trim();}).filter(function(t){return t;}).join(' ; ');".replace("filter(vis)", "filter(function(e){return e.offsetHeight>0;})"))).append(NL);
            }
            snap("6330_yeni_destek_yok");
            sb.append("url=").append(d().getCurrentUrl()).append(" | whitelabelconfigs domainurl: ").append(dbn("SELECT string_agg(id||':'||coalesce(domainurl,'NULL')||' yardim='||ishelpbuttonvisible,' ; ' ORDER BY id) FROM whitelabelconfigs")).append(NL);
            evid("g18_run2_6330_erisim.txt", sb.toString());
        });
    }

    // ------------------------------------------------------------------ run3 (kullanici onayli tek ek kosum, 04.12.2026)

    private static final String WL_URL = "http://faturalab.globit.com.tr:8080/FaturaLab";
    private boolean wlBroken;

    private String uaAfter(long id) {
        return dbn("SELECT coalesce(string_agg(id||' '||actionstatus||' '||left(coalesce(action,''),90),' ; ' ORDER BY id),'(yok)') FROM useractions WHERE id>" + id + " AND (userid IN (1634,1412) OR firmid=998)");
    }

    private long uaMax() {
        return Long.parseLong(dbn("SELECT coalesce(max(id),0)::text FROM useractions").trim());
    }

    /** Akbank satiri "VAR" butonundan Sozlesme Durumu dialogunu dener (eski/yeni ortak). p = dosya oneki. */
    private void contractFlow(String p, StringBuilder sb) throws Exception {
        String c0 = conState();
        sb.append("contract basta=").append(c0).append(" | faktoring satirlari=").append(Ls(FAC_ROWS)).append(NL);
        sub(sb, p + " S0 buton", () -> {
            String a = facBtnText("akbank");
            fn(sb, "S0", "Faktoring tablosu Sozlesme kolonu", "Akbank (contract 1302) 'VAR'", "akbank=" + a, c0, has(a, "var") ? "OK" : "FARK");
        });
        sub(sb, p + " S1 acilis", () -> {
            Assert.assertTrue(openFacContract("akbank"), "Sozlesme Durumu acilmadi");
            snap("run3_" + p);
            dlgEvid("run3_" + p + "_dom.txt");
            String f = fields();
            fn(sb, "S1", "Acilis (Akbank 'VAR')", "baslik 'Sozlesme Durumu'; zorunlu 'Sozlesme Durumu' secimi = Var; Kapat + Kaydet",
                    "baslik=" + title() + " | dsn=" + kit.js(OV_DSN) + " | alanlar=" + f + " | etiketler=" + Ls(OV_LABELS) + " | butonlar=" + btns() + " | stil=" + Ls(OV_STYLE),
                    c0, has(title(), "sozlesme durumu") && has(f, "var") ? "OK" : "FARK");
        });
        sub(sb, p + " S2 secenekler", () -> {
            if (!kit.clickElementFromPolled(6, OV_FIELD_HOST, "sozlesme durumu")) {
                fn(sb, "S2", "Secenekler", "Var ; Yok", "ALAN ACILAMADI", "-", "FARK");
                return;
            }
            ReproKit.sleep(900);
            String o = String.valueOf(kit.js(OPTS_JS));
            snap("run3_" + p + "_secenekler");
            tab();
            ReproKit.sleep(500);
            fn(sb, "S2", "Secenekler", "Var ; Yok", o, "-", has(o, "var") && has(o, "yok") ? "OK" : "FARK");
        });
        sub(sb, p + " S3 kapat", () -> {
            String r = closeTop("kapat");
            fn(sb, "S3", "Kapat", "kapanir; DB degismez; buton VAR kalir", r + " | buton=" + facBtnText("akbank"), conState(), r.contains("kapandi") && c0.equals(conState()) ? "OK" : "FARK");
        });
        sub(sb, p + " S4 esc", () -> {
            Assert.assertTrue(openFacContract("akbank"), "acilmadi (esc)");
            String r = closeTop("esc");
            if (!r.contains("kapandi")) {
                r += " | sonra kapat: " + closeTop("kapat");
            }
            fn(sb, "S4", "ESC", "ust dialog (Sozlesme Durumu) kapanir; Teklif Talebi acik kalir; DB degismez", r + " | acik overlay=" + ovCount(), conState(), r.startsWith("esc: kapandi") && ovCount() >= 1 && c0.equals(conState()) ? "OK" : "FARK");
        });
        sub(sb, p + " S5 x", () -> {
            Assert.assertTrue(openFacContract("akbank"), "acilmadi (x)");
            boolean pk = pickInOv("sozlesme durumu", "yok");
            int before = ovCount();
            boolean xc = kit.clickElementFrom(OV_X2);
            boolean cl = waitOvBelow(before, 10);
            String r = "yok secildi=" + pk + " | X bulundu=" + xc + " | kapandi=" + cl;
            if (!cl) {
                r += " | sonra kapat: " + closeTop("kapat");
            }
            fn(sb, "S5", "Yok secip X", "kapanir, kaydedilmez; buton VAR kalir", r + " | buton=" + facBtnText("akbank"), conState(), cl && c0.equals(conState()) ? "OK" : "FARK");
        });
        sub(sb, p + " S6 yok kaydet", () -> {
            Assert.assertTrue(openFacContract("akbank"), "acilmadi (yok)");
            conTouched = true;
            long u = uaMax();
            boolean pk = pickInOv("sozlesme durumu", "yok");
            String f = fields();
            int n = ovCount();
            clickOvBtn("kaydet");
            boolean cl = waitOvBelow(n, 10);
            ReproKit.sleep(2000);
            String c1 = conState();
            String btn = facBtnText("akbank");
            snap("run3_" + p + "_yok_sonrasi");
            fn(sb, "S6", "Yok + Kaydet", "kapanir; contract 1302 silinir; buton 'YOK'; islem kaydi basarili", "secildi=" + pk + " alan=" + f + " | kapandi=" + cl + " | buton=" + btn,
                    c1 + " | ua=" + uaAfter(u), cl && !c1.contains(":57") && has(btn, "yok") ? "OK" : "FARK");
        });
        sub(sb, p + " S7 var kaydet", () -> {
            Assert.assertTrue(openFacContract("akbank"), "acilmadi (var)");
            conTouched = true;
            long u = uaMax();
            String f0 = fields();
            boolean pk = pickInOv("sozlesme durumu", "var");
            int n = ovCount();
            clickOvBtn("kaydet");
            boolean cl = waitOvBelow(n, 10);
            ReproKit.sleep(2000);
            String c2 = conState();
            String btn = facBtnText("akbank");
            snap("run3_" + p + "_var_sonrasi");
            fn(sb, "S7", "Yeniden ac (Yok gelir) + Var + Kaydet", "acilista Yok; Kaydet -> contract (998, 57) yeni satirla eklenir; buton 'VAR'", "acilis alan=" + f0 + " | secildi=" + pk + " | kapandi=" + cl + " | buton=" + btn,
                    c2 + " | ua=" + uaAfter(u), cl && has(f0, "yok") && c2.contains(":57") && has(btn, "var") ? "OK" : "FARK");
        });
        String rb = g18DataRollback();
        sb.append("Veri geri alma: ").append(rb).append(" | contract simdi=").append(conState()).append(NL);
        sb.append("Teklif Talebi kapatma: ").append(closeAuctionDialog()).append(NL)
                .append("auction 79821 fark: ").append(diffRow("auction", AUCTION_ID, aucSnap)).append(NL);
        closeAll();
        kit.check(p, "contract (998) baslangica dondu (1302:57)", contracts0.equals(conState()), "simdi=" + conState() + " baslangic=" + contracts0);
    }

    @When("[S134G18] run3 eski sozlesme durumu akbank")
    public void run3Eski6332() throws Exception {
        st("run3 ESKI: Taslak Teklif Talepleri > A2026_79821 DEVAM ET > Akbank VAR (CompanyEditContractDialog)", false, () -> {
            StringBuilder sb = new StringBuilder("RUN3 ESKI 6332 ").append(ReproKit.now()).append(NL);
            openLegacyMenu(new String[]{"ana sayfa"}, "taslak teklif talepleri");
            waitGridData(20);
            if (openDraftAuction()) {
                sb.append("Eski Teklif Talebi: baslik=").append(title()).append(NL);
                contractFlow("6332_eski", sb);
            } else {
                sb.append("Eski Teklif Talebi ACILMADI").append(NL);
            }
            evid("run3_6332_eski_fonksiyonlari.txt", sb.toString());
        });
    }

    @When("[S134G18] run3 yeni sozlesme durumu akbank")
    public void run3Yeni6332() throws Exception {
        st("run3 YENI: Taslak Teklif Talepleri > A2026_79821 DEVAM ET > Akbank VAR (CompanyEditContractDialogV2)", false, () -> {
            StringBuilder sb = new StringBuilder("RUN3 YENI 6332 ").append(ReproKit.now()).append(NL);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("taslak teklif talepleri"), "Yeni kabukta Taslak Teklif Talepleri menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            if (openDraftAuction()) {
                sb.append("Yeni Teklif Talebi: baslik=").append(title()).append(NL);
                contractFlow("6332_yeni", sb);
            } else {
                sb.append("Yeni Teklif Talebi ACILMADI").append(NL);
            }
            evid("run3_6332_yeni_fonksiyonlari.txt", sb.toString());
        });
    }

    private String cookieInfo() {
        StringBuilder c = new StringBuilder();
        try {
            for (org.openqa.selenium.Cookie k : d().manage().getCookies()) {
                c.append(k.getName()).append("[domain=").append(k.getDomain()).append(" secure=").append(k.isSecure()).append(" httpOnly=").append(k.isHttpOnly()).append("] ");
            }
        } catch (Throwable t) {
            c.append("cerez okunamadi: ").append(t.getMessage());
        }
        return c.length() == 0 ? "(cerez yok)" : c.toString();
    }

    /** WL 1 alan adindan (host-resolver-rules ile 97.10'a eslenir) firma 998 oturumu; base.url gecici degisir, sonda geri alinir. */
    private void wlFlow(boolean legacy, StringBuilder sb) throws Exception {
        String orig = ConfigReader.getProperty("base.url");
        String p = legacy ? "6330_eski" : "6330_yeni";
        try {
            sb.append("chrome.extra.args=").append(System.getProperty("chrome.extra.args", "(yok)")).append(" | base.url once=").append(orig).append(NL);
            d().get(WL_URL);
            ReproKit.sleep(5000);
            sb.append("WL acilis url=").append(d().getCurrentUrl()).append(" | baslik=").append(d().getTitle()).append(" | cerezler=").append(cookieInfo())
                    .append(" | govde=").append(ReproKit.abbreviate(body(), 300)).append(NL);
            snap("run3_" + p + "_wl_acilis");
            System.setProperty("base.url", WL_URL);
            try {
                switchFirm(FIRM, !legacy);
            } catch (Throwable t) {
                wlBroken = true;
                sb.append("WL OTURUM/FIRMA GECISI BASARISIZ: ").append(ReproKit.abbreviate(String.valueOf(t), 400)).append(NL)
                        .append("url=").append(d().getCurrentUrl()).append(" | cerezler=").append(cookieInfo()).append(" | govde=").append(ReproKit.abbreviate(body(), 400)).append(NL);
                snap("run3_" + p + "_wl_hata");
                return;
            }
            sb.append("WL firma 998 oturumu: url=").append(d().getCurrentUrl()).append(" | cerezler=").append(cookieInfo()).append(" | yeniKabuk=").append(isNewShell()).append(NL);
            if (legacy) {
                openLegacyMenu(new String[]{"ana sayfa"}, "taslak teklif talepleri");
            } else {
                menuCur = "";
                closeAll();
                Assert.assertTrue(openMenu("taslak teklif talepleri"), "WL yeni kabukta Taslak Teklif Talepleri yok");
                ReproKit.sleep(2500);
                waitIdle(30);
            }
            boolean destek = legacy ? kit.js(LEGACY_RE_JS, "destek") != null : kit.js(MENU_ITEM, "destek") != null;
            sb.append("Taslak Teklif Talepleri: Destek=").append(destek ? "VAR" : "YOK").append(NL);
            snap("run3_" + p + "_wl_taslak");
            if (!destek) {
                return;
            }
            sub(sb, p + " H1 acilis", () -> {
                Assert.assertTrue(openServiceFee(legacy), "Hizmet Bedeli acilmadi");
                snap("run3_" + p);
                dlgEvid("run3_" + p + "_dom.txt");
                String tx = ovText();
                if (legacy) {
                    legacyFeeText = tx;
                }
                fn(sb, "H1", "Acilis (Destek > Hizmet Bedeli)", "baslik 'Hizmet Bedeli'; whitelabel 1 servicefeehtml icerigi; Kapat",
                        "baslik=" + title() + " | dsn=" + kit.js(OV_DSN) + " | tablo satiri=" + kit.js(OV_TABLE_ROWS) + " | butonlar=" + btns() + " | stil=" + Ls(OV_STYLE) + " | metin=" + ReproKit.abbreviate(tx, 800),
                        "servicefeehtml uzunluk=" + dbn("SELECT length(servicefeehtml)::text FROM whitelabelconfigs WHERE id=1"), has(title(), "hizmet bedeli") ? "OK" : "FARK");
                if (!legacy) {
                    String a = foldTr(tx).replaceAll("[^a-z0-9%]", "").replaceAll("^hizmetbedeli", "").replaceAll("kapat$", "");
                    String l = foldTr(legacyFeeText).replaceAll("[^a-z0-9%]", "").replaceAll("^hizmetbedeli", "").replaceAll("kapat$", "");
                    fn(sb, "H2", "Icerik eskiyle ayni", "metin eski dialogla ayni", "yeni=" + a.length() + " eski=" + l.length() + " esit=" + a.equals(l) + (a.equals(l) ? "" : " | yeni=" + ReproKit.abbreviate(a, 200) + " | eski=" + ReproKit.abbreviate(l, 200)), "-",
                            !l.isEmpty() && (a.equals(l) || a.contains(l) || l.contains(a)) ? "OK" : "GOZLEM");
                }
            });
            sub(sb, p + " H3 kapat", () -> {
                if (ovCount() == 0) {
                    openServiceFee(legacy);
                }
                String r = closeTop("kapat");
                fn(sb, "H3", "Kapat", "kapanir", r, "-", r.contains("kapandi") ? "OK" : "FARK");
            });
            sub(sb, p + " H4 esc", () -> {
                Assert.assertTrue(openServiceFee(legacy), "acilmadi (esc)");
                String r = closeTop("esc");
                if (!r.contains("kapandi")) {
                    r += " | sonra kapat: " + closeTop("kapat");
                }
                fn(sb, "H4", "ESC", "kapanir", r, "-", r.startsWith("esc: kapandi") ? "OK" : "FARK");
            });
            sub(sb, p + " H5 x", () -> {
                Assert.assertTrue(openServiceFee(legacy), "acilmadi (x)");
                int before = ovCount();
                boolean xc = kit.clickElementFrom(OV_X2);
                boolean cl = waitOvBelow(before, 10);
                String r = "X bulundu=" + xc + " | kapandi=" + cl;
                if (!cl) {
                    r += " | sonra kapat: " + closeTop("kapat");
                }
                fn(sb, "H5", "Baslik X", "kapanir", r, "-", cl ? "OK" : "FARK");
            });
            closeAll();
        } finally {
            if (orig == null) {
                System.clearProperty("base.url");
            } else {
                System.setProperty("base.url", orig);
            }
            sb.append("base.url geri alindi=").append(ConfigReader.getProperty("base.url")).append(NL);
        }
    }

    @When("[S134G18] run3 6330 eski white label")
    public void run3Eski6330() throws Exception {
        st("run3 #6330 ESKI: WL 1 alan adi (faturalab.globit.com.tr -> 97.10) > Destek > Hizmet Bedeli (DisplayServiceFeeDialog)", false, () -> {
            StringBuilder sb = new StringBuilder("RUN3 ESKI 6330 ").append(ReproKit.now()).append(NL);
            wlFlow(true, sb);
            evid("run3_6330_eski_fonksiyonlari.txt", sb.toString());
        });
    }

    @When("[S134G18] run3 6330 yeni white label")
    public void run3Yeni6330() throws Exception {
        st("run3 #6330 YENI: WL 1 alan adi > Navbar Destek > Hizmet Bedeli (DisplayServiceFeeDialogV2)", false, () -> {
            StringBuilder sb = new StringBuilder("RUN3 YENI 6330 ").append(ReproKit.now()).append(NL);
            if (wlBroken) {
                sb.append("Eski adimda WL oturumu acilamadi; yeni adim yine bir kez deneniyor").append(NL);
            }
            wlFlow(false, sb);
            evid("run3_6330_yeni_fonksiyonlari.txt", sb.toString());
        });
    }

    @When("[S134G18] NEW_SHELL_USER_TYPES baslangic degerine geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES baslangic degerine", true, () -> {
            restoreShell();
            kit.check("kurulum", "Geri alma DB = baslangic", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        });
    }

    @Then("[S134G18] DB read-back ve degerlendirme")
    public void degerlendir() throws Exception {
        String rb = g18DataRollback();
        g18.append("SON ").append(ReproKit.now()).append(": veri geri alma=").append(rb).append(NL)
                .append("NEW_SHELL=").append(shellDb()).append(" (baslangic ").append(prevShellVal).append(")").append(NL)
                .append("companycontract 1731 fark=").append(diffRow("companycontract", CC_SUP, ccSupSnap)).append(" | 1806 fark=").append(diffRow("companycontract", CC_DTF, ccDtfSnap)).append(NL)
                .append("companycontract son: ").append(ccState()).append(NL)
                .append("supplier 1095 fark=").append(diffRow("supplier", SUPPLIER_ID, supSnap)).append(" | ").append(supState()).append(" | alt tedarikci=").append(dbn(SUBSUP_SQL)).append(NL)
                .append("contract (998) son=").append(conState()).append(" baslangic=").append(contracts0).append(NL)
                .append("auction 79821 fark=").append(diffRow("auction", AUCTION_ID, aucSnap)).append(NL)
                .append("useractions (kosum): ").append(uaSince()).append(NL);
        evid("g18_on_durum.txt", g18.toString());
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
    }
}
