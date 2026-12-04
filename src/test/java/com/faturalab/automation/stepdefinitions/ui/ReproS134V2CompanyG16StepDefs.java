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

public class ReproS134V2CompanyG16StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup16");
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
        try (InputStream in = ReproS134V2CompanyG16StepDefs.class.getResourceAsStream("/js/" + name)) {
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

    @Before(value = "@repro-s134-v2-company-g16", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g16.md"));
        kit.prepare("s134-v2-company-g16 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = true;
        try (InputStream in = ReproS134V2CompanyG16StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g16", order = 50000)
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

    @After(value = "@repro-s134-v2-company-g16", order = 40000)
    public void dataRollbackFinally() {
        kit.progress("@After veri geri alma: " + dataRollback());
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

    // ------------------------------------------------------------------ adimlar

    @When("[S134G16] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: kabuk ayari + firma 998 companyfactoring + integratorpassword", true, () -> {
            prevShellVal = shellDb();
            prevHasCompany = hasCompany(prevShellVal);
            kit.note("NEW_SHELL_USER_TYPES baslangic='" + prevShellVal + "' COMPANY=" + prevHasCompany);
            kit.dumpRows("appsettings kabuk", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            String[] s = cfState().split("[|]");
            cfCount0 = Long.parseLong(s[0]);
            cfMax0 = Long.parseLong(s[1]);
            kit.note("companyfactoring 998: adet=" + cfCount0 + " maxId=" + cfMax0);
            kit.dumpRows("companyfactoring 998", kit.db("SELECT cf.id,f.name,cf.limitcurrency,cf.active,cf.workingmodeltype,cf.dbscost,cf.firstloss,cf.bidrate,cf.allowoverlimit,cf.priority,cf.updatedon,cf.updateduserid FROM companyfactoring cf JOIN factoring f ON f.id=cf.factoringid WHERE cf.companyid=998 ORDER BY cf.id"));
            row19Snap = snapRow("companyfactoring", EDIT_ROW_ID);
            kit.note("companyfactoring 19 snapshot: " + row19Snap);
            Assert.assertFalse(row19Snap.isEmpty(), "companyfactoring 19 yok");
            String pw = pwDb();
            pwPrev = "<NULL>".equals(pw) ? null : pw;
            kit.note("company 998 integratorpassword baslangic=" + (pwPrev == null ? "NULL" : "dolu(" + pwPrev.length() + ")"));
            kit.dumpRows("Eklenebilir TL kurum sayisi", kit.db("SELECT count(*) AS n FROM factoring WHERE id NOT IN (SELECT factoringid FROM companyfactoring WHERE companyid=998 AND limitcurrency='TL')"));
        });
    }

    @When("[S134G16] eski kabuk hazirlanir")
    public void eskiKabuk() throws Exception {
        st("Eski kabuk: COMPANY gecici cikarilir (baslangicta varsa) + firma 998", false, () -> {
            if (prevHasCompany) {
                rolledBack = false;
                setShellCompany(false);
            }
            switchFirmRetry(false);
        });
    }

    @When("[S134G16] eski dialoglar yakalanir")
    public void eskiDialoglar() throws Exception {
        st("ESKI: Finansal Kurumlar ekle/duzenle + Entegrasyon kodu dialogu", false, () -> {
            String cf0 = cfState();
            String pw0 = pwDb();
            StringBuilder sb = new StringBuilder();
            sub(sb, "eski finansal kurumlar", () -> {
                openLegacyMenu(new String[]{"dogrudan tahsilat", "bayi yonetimi", "bayiler"}, "finansal kurumlar");
                waitGridData(30);
                snap("6307_eski_liste");
                if (openPageDialog("anlasmali finansal kurum ekle")) {
                    snap("6307_eski_ekle");
                    dlgEvid("6307_eski_ekle_dom.txt");
                    sb.append("eski ekle: ").append(title()).append(" | ").append(fields()).append(" | ").append(btns()).append(NL);
                    closeAll();
                }
                if (openRowEdit(EDIT_ROW_NAME)) {
                    snap("6307_eski_duzenle");
                    dlgEvid("6307_eski_duzenle_dom.txt");
                    sb.append("eski duzenle: ").append(title()).append(" | ").append(fields()).append(" | ").append(btns()).append(NL);
                    closeAll();
                }
            });
            sub(sb, "eski entegrasyon kodu", () -> {
                openLegacyMenu(new String[]{"yonetim paneli"}, "entegrasyon ayarlari");
                snap("6329_eski_ekran");
                if (openPageDialog("entegrasyon kodunu yeniden yarat")) {
                    snap("6329_eski");
                    dlgEvid("6329_eski_dom.txt");
                    sb.append("eski entegrasyon: ").append(title()).append(" | kod=").append(codeInDialog()).append(" | ").append(btns()).append(NL);
                    if (!clickOvBtn("vazgec")) {
                        closeAll();
                    }
                    waitOvBelow(1, 10);
                }
                closeAll();
            });
            sb.append("DB: companyfactoring ").append(cf0).append(" -> ").append(cfState()).append(" ; integratorpassword degisti=").append(!pw0.equals(pwDb())).append(NL);
            evid("g16_eski_ozet.txt", sb.toString());
            kit.check("eski", "Eski akis DB'yi degistirmedi", cf0.equals(cfState()) && pw0.equals(pwDb()), sb.toString());
        });
    }

    @When("[S134G16] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shellOn() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + COMPANY", true, () -> {
            if (!hasCompany(shellDb())) {
                rolledBack = false;
                setShellCompany(true);
            }
            kit.check("kurulum", "COMPANY yeni kabukta", hasCompany(shellDb()), shellDb());
        });
    }

    @When("[S134G16] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (YENI KABUK)", true, () -> switchFirmRetry(true));
    }

    @When("[S134G16] 6307 yeni dialog islevleri")
    public void yeni6307() throws Exception {
        st("#6307 YENI: Finansal Kurumlar > Ekle / Duzenle (CompanyAddEditFactoringDialogV2)", false, () -> {
            ay.setLength(0);
            menuCur = "";
            Assert.assertTrue(openMenu("finansal kurumlar"), "Yeni kabukta Finansal Kurumlar menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            int rows0 = gridRows();
            snap("6307_yeni_liste");
            fn("F0", "Finansal Kurumlar tablo satiri", "DB adedi " + cfCount0, "ekran satir=" + rows0, cfState(), rows0 == cfCount0 ? "OK" : "FARK");

            // ---- EKLE: acilis
            sub(ay, "A1 ekle acilis", () -> {
                Assert.assertTrue(openPageDialog("anlasmali finansal kurum ekle"), "Ekle dialogu acilmadi");
                boolean dsn = Boolean.TRUE.equals(kit.js(OV + "return !!(o&&o.querySelector('.dsn-dialog__title,.dsn-dialog'));"));
                String t = title();
                snap("6307_yeni_ekle");
                dlgEvid("6307_yeni_ekle_dom.txt");
                String f = fields();
                String b = btns();
                fn("A1", "Ekle butonu V2 dialogu acar", "DsnDialog, baslik 'Yeni Anlasmali Finansal Kurum Ekle', alanlar Para Birimi=TL + Finansal Kurum, butonlar Iptal/Kaydet", "dsn=" + dsn + " baslik=" + t + " | " + f + " | " + b, "-",
                        dsn && has(t, "yeni anlasmali finansal kurum ekle") && has(f, "para birimi=tl") && has(b, "kaydet") && has(b, "iptal") ? "OK" : "FARK");
                String cur = optionsOf("para birimi");
                fn("A2", "Para Birimi secenekleri", "CurrencyType degerleri (TL, USD, EUR...)", cur, "-", has(cur, "tl") ? "OK" : "FARK");
                String opts = optionsOf("finansal kurum");
                String exp = dbn("SELECT count(*) FROM factoring WHERE id NOT IN (SELECT factoringid FROM companyfactoring WHERE companyid=998 AND limitcurrency='TL')");
                int n = opts.isEmpty() || opts.startsWith("ALAN") ? 0 : opts.split(" ; ").length;
                boolean noLinked = !has(opts, "MNO Bank") && !has(opts, "Denizbank A.S.");
                fn("A3", "Finansal Kurum secenekleri: bagli kurumlar listede yok", "TL'de bagli 5 kurum (MNO Bank, Denizbank...) yok; DB eklenebilir=" + exp, n + " gorunen secenek (sanal kaydirma olabilir): " + ReproKit.abbreviate(opts, 600), "eklenebilir=" + exp, noLinked && n > 0 ? "OK" : "FARK");
                evid("g16_6307_kurum_secenekleri.txt", opts);
            });
            // ---- EKLE: zorunlu alan
            sub(ay, "A4 zorunlu", () -> {
                if (ovCount() == 0) {
                    Assert.assertTrue(openPageDialog("anlasmali finansal kurum ekle"), "Ekle dialogu acilmadi");
                }
                String before = cfState();
                String r = saveConfirm("kaydet");
                ReproKit.sleep(1200);
                String f = fields();
                snap("6307_yeni_zorunlu");
                evid("6307_yeni_zorunlu_dom.txt", r + NL + "ALANLAR=" + f + NL + "METIN=" + ovText());
                boolean err = f.contains("[hata:");
                fn("A4", "Finansal Kurum secmeden Kaydet > Evet", "kayit olmaz, Finansal Kurum alaninda uyari, dialog acik kalir", r + " | acik=" + ovCount() + " | " + f, before + " -> " + cfState(),
                        err && ovCount() > 0 && before.equals(cfState()) ? "OK" : "FARK");
            });
            // ---- EKLE: iptal
            sub(ay, "A5 iptal", () -> {
                waitNoToast(10);
                String before = cfState();
                int b4 = ovCount();
                clickOvBtn("iptal");
                boolean closed = waitOvBelow(b4, 10);
                fn("A5", "Ekle dialogunda Iptal", "dialog kapanir, kayit olmaz", "kapandi=" + closed + " acik=" + ovCount(), before + " -> " + cfState(), closed && before.equals(cfState()) ? "OK" : "FARK");
                closeAll();
            });
            // ---- EKLE: kaydet -> DB -> tablo
            sub(ay, "A6 ekle kaydet", () -> {
                waitNoToast(10);
                Assert.assertTrue(openPageDialog("anlasmali finansal kurum ekle"), "Ekle dialogu acilmadi (2)");
                String opts = optionsOf("finansal kurum");
                String first = opts.split(" ; ")[0].trim();
                boolean picked = pickInOv("finansal kurum", foldTr(first));
                String fsel = fields();
                snap("6307_yeni_ekle_secili");
                String r = saveConfirm("kaydet");
                String toast = kit.pollToast("kaydedildi", 12);
                boolean closed = waitOvBelow(1, 10);
                List<Map<String, String>> nr = kit.db("SELECT cf.id,f.name,cf.limitcurrency,cf.active,cf.workingmodeltype,cf.dbscost,cf.firstloss,cf.bidrate,cf.allowoverlimit,cf.priority,cf.createduserid FROM companyfactoring cf JOIN factoring f ON f.id=cf.factoringid WHERE cf.companyid=998 AND cf.id>? ORDER BY cf.id", cfMax0);
                if (!nr.isEmpty()) {
                    newFacId = Long.parseLong(nr.get(0).get("id"));
                }
                kit.dumpRows("Yeni companyfactoring", nr);
                boolean dbOk = nr.size() == 1 && foldTr(nr.get(0).get("name")).equals(foldTr(first)) && "TL".equals(nr.get(0).get("limitcurrency"))
                        && "true".equalsIgnoreCase(nr.get(0).get("active")) && "DBS".equals(nr.get(0).get("workingmodeltype")) && String.valueOf(cfCount0 + 1).equals(nr.get(0).get("priority"));
                fn("A6", "Kurum sec (" + first + ") > Kaydet > Evet", "toast 'kaydedildi', dialog kapanir, DB'de yeni satir (TL, aktif, DBS, oncelik=" + (cfCount0 + 1) + ")",
                        "secildi=" + picked + " " + fsel + " | " + r + " | toast=" + toast + " | kapandi=" + closed, nr.toString(), picked && dbOk && closed ? "OK" : "FARK");
                ReproKit.sleep(2000);
                waitGridData(20);
                int rows1 = gridRows();
                String rowTxt = Ls(ROW_TXT_JS, first);
                snap("6307_yeni_ekle_sonrasi");
                fn("A7", "Kayit sonrasi tablo yenilenir", "satir " + rows0 + " -> " + (rows0 + 1) + ", yeni kurum satiri gorunur", "satir=" + rows1 + " | satir metni=" + ReproKit.abbreviate(rowTxt, 300), cfState(),
                        rows1 == rows0 + 1 && !rowTxt.startsWith("YOK") ? "OK" : "FARK");
                fn("A8", "Islem kaydi", "useractions'ta 'kaydedildi' islemi", dbn("SELECT coalesce(max(id)::text,'-') FROM useractions WHERE userid=1634 AND createdon>now()-interval '5 minutes'"), "-", "GOZLEM");
            });
            // ---- DUZENLE: acilis + mevcut degerler
            sub(ay, "E1 duzenle acilis", () -> {
                waitNoToast(12);
                Assert.assertTrue(openRowEdit(EDIT_ROW_NAME), "Duzenle dialogu acilmadi");
                String t = title();
                snap("6307_yeni_duzenle");
                dlgEvid("6307_yeni_duzenle_dom.txt");
                String f = fields();
                String tx = ovText();
                boolean ok = has(t, "duzenle") && has(f, "MNO Bank") && f.contains("[kilitli]") && has(tx, "limit ustu gonderim") && !has(f, "fiyat");
                fn("E1", "Duzenle: mevcut degerler (companyfactoring 19)", "baslik 'Duzenle'; Para Birimi/Finansal Kurum kilitli (TL / MNO Bank); Calisma Modeli DBS, Durumu Aktif, DBS 0, First Loss 0; Fiyat ve iskonto alanlari gizli",
                        "baslik=" + t + " | " + f + " | butonlar=" + btns(), "DB: " + row19Snap.get("workingmodeltype") + " active=" + row19Snap.get("active") + " dbscost=" + row19Snap.get("dbscost") + " firstloss=" + row19Snap.get("firstloss"), ok ? "OK" : "FARK");
            });
            // ---- DUZENLE: calisma modeli gorunurlugu + iskonto FK zorunlulugu
            sub(ay, "E2 model gorunurluk", () -> {
                String models = optionsOf("calisma modeli");
                String other = "";
                for (String o : models.split(" ; ")) {
                    if (!foldTr(o.trim()).equals("dbs") && !o.trim().isEmpty()) {
                        other = o.trim();
                    }
                }
                boolean p = !other.isEmpty() && pickInOv("calisma modeli", foldTr(other));
                ReproKit.sleep(1200);
                String f = fields();
                String tx = ovText();
                snap("6307_yeni_duzenle_iskonto");
                evid("6307_yeni_duzenle_iskonto_dom.txt", "ALANLAR=" + f + NL + "METIN=" + tx + NL + dlgDump());
                boolean vis = has(f, "fiyat") && has(f, "otomatik teklif formulu") && has(f, "ek vade tipi") && has(tx, "fatura vade limiti uygula") && has(tx, "iskonto farkli kurumdan mi");
                fn("E2", "Calisma Modeli secenekleri ve '" + other + "' secilince alanlar", "Fiyat (%), Otomatik Teklif Formulu, Ek Vade Tipi, Fatura Vade Limiti Uygula, Maliyet Alicidan, Iskonto farkli kurumdan mi? gorunur",
                        "secenekler=" + models + " | secildi=" + p + " | " + f, "-", vis ? "OK" : "FARK");
                boolean cb = kit.clickElementFromPolled(5, OV_LEAF, "iskonto farkli kurumdan mi?");
                ReproKit.sleep(1200);
                String f2 = fields();
                boolean fkVis = has(f2, "iskonto finansal kurum");
                String before = diffRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                String r = saveConfirm("guncelle");
                ReproKit.sleep(1500);
                String f3 = fields();
                String tx3 = ovText();
                snap("6307_yeni_iskonto_fk_zorunlu");
                String after = diffRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                boolean errOk = (has(tx3, "iskonto finansal kurum secimi zorunludur") || f3.contains("[hata:")) && ovCount() > 0 && "fark yok".equals(after);
                fn("E3", "Iskonto farkli kurumdan mi? isaretle > kurum secmeden Guncelle > Evet", "Iskonto Finansal Kurum alani gorunur; 'Iskonto finansal kurum secimi zorunludur.' uyarisi; kayit olmaz",
                        "cb=" + cb + " alanGorundu=" + fkVis + " | " + r + " | " + f3, "once=" + before + " sonra=" + after, fkVis && errOk ? "OK" : "FARK");
                waitNoToast(12);
                int b4 = ovCount();
                clickOvBtn("iptal");
                fn("E4", "Duzenle Iptal (degisiklikler kaydedilmez)", "dialog kapanir, DB degismez", "kapandi=" + waitOvBelow(b4, 10), diffRow("companyfactoring", EDIT_ROW_ID, row19Snap), "fark yok".equals(diffRow("companyfactoring", EDIT_ROW_ID, row19Snap)) ? "OK" : "FARK");
                closeAll();
            });
            // ---- DUZENLE: zorunlu sayisal alan + kaydet -> DB -> tablo
            sub(ay, "E5 guncelle", () -> {
                waitNoToast(12);
                Assert.assertTrue(openRowEdit(EDIT_ROW_NAME), "Duzenle dialogu acilmadi (2)");
                String v0 = typeNumber("dbs maliyet", "");
                String r0 = saveConfirm("guncelle");
                ReproKit.sleep(1200);
                String f0 = fields();
                snap("6307_yeni_dbs_bos");
                String d0 = diffRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                fn("E5", "DBS Maliyet (%) bos > Guncelle > Evet", "kayit olmaz, alan adiyla uyari (BigDecimalValidator 'gecersiz.')", "deger='" + v0 + "' | " + r0 + " | " + f0 + " | acik=" + ovCount(), d0,
                        f0.contains("[hata:") && "fark yok".equals(d0) ? "OK" : (("fark yok".equals(d0)) ? "GOZLEM" : "FARK"));
                waitNoToast(12);
                String v1 = typeNumber("dbs maliyet", "3");
                String v2 = typeNumber("first loss", "2");
                boolean pas = kit.clickElementFromPolled(5, OV_LEAF, "pasif");
                ReproKit.sleep(800);
                String fs = fields();
                String r = saveConfirm("guncelle");
                String toast = kit.pollToast("guncellendi", 12);
                boolean closed = waitOvBelow(1, 10);
                Map<String, Object> now = snapRow("companyfactoring", EDIT_ROW_ID);
                String diff = diffRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                boolean dbOk = new java.math.BigDecimal("3").compareTo((java.math.BigDecimal) now.get("dbscost")) == 0
                        && new java.math.BigDecimal("2").compareTo((java.math.BigDecimal) now.get("firstloss")) == 0
                        && Boolean.FALSE.equals(now.get("active")) && now.get("updatedon") != null && String.valueOf(now.get("updateduserid")).equals("1634");
                fn("E6", "DBS=3, First Loss=2, Durumu=Pasif > Guncelle > Evet", "toast 'guncellendi', dialog kapanir; DB dbscost=3, firstloss=2, active=false, updatedon/updateduserid dolar",
                        "dbs='" + v1 + "' fl='" + v2 + "' pasif=" + pas + " | " + fs + " | " + r + " | toast=" + toast + " | kapandi=" + closed, diff, dbOk && closed ? "OK" : "FARK");
                ReproKit.sleep(2000);
                waitGridData(20);
                String rowTxt = Ls(ROW_TXT_JS, EDIT_ROW_NAME);
                snap("6307_yeni_duzenle_sonrasi");
                boolean rowOk = has(rowTxt, "pasif") && (rowTxt.contains("3.00") || rowTxt.contains("3,00") || rowTxt.matches(".*\\b3\\b.*"));
                fn("E7", "Guncelleme sonrasi tablo satiri", "MNO Bank satiri: Durum Pasif, DBS 3, First Loss 2, Guncelleme Tarihi/Kullanici dolu", ReproKit.abbreviate(rowTxt, 400), "-", rowOk ? "OK" : "FARK");
            });
            // ---- kapatma yollari
            sub(ay, "E8 kapatma", () -> {
                waitNoToast(12);
                for (String how : new String[]{"esc", "x"}) {
                    if (!openRowEdit(EDIT_ROW_NAME)) {
                        fn("E8", "Kapatma: " + how, "dialog kapanir", "DIALOG ACILMADI", "-", "FARK");
                        continue;
                    }
                    String before = cfState() + " " + dbn("SELECT active::text||'/'||dbscost FROM companyfactoring WHERE id=19");
                    String r;
                    if (how.equals("x")) {
                        int b4 = ovCount();
                        kit.clickElementFrom(OV_X2);
                        r = "x" + (waitOvBelow(b4, 10) ? ": kapandi" : ": KAPANMADI");
                    } else {
                        r = closeTop("esc");
                    }
                    String after = cfState() + " " + dbn("SELECT active::text||'/'||dbscost FROM companyfactoring WHERE id=19");
                    fn("E8", "Kapatma: " + how, "dialog kapanir, DB degismez", r, before + " -> " + after, !r.contains("KAPANMADI") && before.equals(after) ? "OK" : "FARK");
                    closeAll();
                }
            });
            // ---- geri alma (DB) + tablo teyidi
            sub(ay, "R geri alma", () -> {
                String rb = dataRollback();
                String cf = cfState();
                String d19 = diffRow("companyfactoring", EDIT_ROW_ID, row19Snap);
                menuCur = "";
                openMenu("finansal kurumlar");
                ReproKit.sleep(2500);
                waitIdle(30);
                waitGridData(20);
                int rows2 = gridRows();
                String rowTxt = Ls(ROW_TXT_JS, EDIT_ROW_NAME);
                fn("R1", "Geri alma (DB) + tablo", "companyfactoring 998 = " + cfCount0 + " satir, max id " + cfMax0 + "; satir 19 baslangicla ayni; tablo " + rows0 + " satir, MNO Bank Aktif",
                        rb + " | tablo satir=" + rows2 + " | MNO=" + ReproKit.abbreviate(rowTxt, 200), cf + " ; 19: " + d19, cf.equals(cfCount0 + "|" + cfMax0) && "fark yok".equals(d19) && rows2 == rows0 ? "OK" : "FARK");
            });
            evid("g16_6307_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G16] 6329 yeni dialog islevleri")
    public void yeni6329() throws Exception {
        st("#6329 YENI: Entegrasyon Ayarlari > Entegrasyon Kodunu yeniden yarat (CompanyIntegrationCodeDialogV2)", false, () -> {
            StringBuilder sb = new StringBuilder();
            menuCur = "";
            waitNoToast(12);
            Assert.assertTrue(openMenu("entegrasyon ayarlari"), "Yeni kabukta Entegrasyon Ayarlari menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            snap("6329_yeni_ekran");
            String pw0 = pwDb();
            final String[] code1 = {""};
            sub(sb, "I1 acilis", () -> {
                Assert.assertTrue(openPageDialog("entegrasyon kodunu yeniden yarat"), "Entegrasyon kodu dialogu acilmadi");
                snap("6329_yeni");
                dlgEvid("6329_yeni_dom.txt");
                String t = title();
                String tx = ovText();
                code1[0] = codeInDialog();
                String b = btns();
                fn(sb, "I1", "Buton V2 dialogu acar", "baslik 'Yeni Entegrasyon Sifresi'; '<firma> ticari isletmesinin Entegrasyon Kodunu degistirmek istiyorsunuz.'; 12 karakter kod + kopyala; butonlar Vazgec / Entegrasyon Kodunu guncelle",
                        "baslik=" + t + " | kod=" + code1[0] + " | butonlar=" + b + " | metin=" + ReproKit.abbreviate(tx, 400), "pw=" + (pw0.equals("<NULL>") ? "NULL" : "dolu"),
                        has(tx, "yeni entegrasyon sifresi") && has(tx, "test otomasyon sadece tedarikci") && code1[0].length() == 12 && has(b, "vazgec") && has(b, "entegrasyon kodunu guncelle") ? "OK" : "FARK");
                Object copy = kit.js(OV + "if(!o)return 'yok';var c=o.querySelector('[class*=copy] button,[class*=copy],[aria-label*=opy],[title*=opy],[title*=opyala]');if(!c)return 'kopyala ikonu bulunamadi';c.click();return 'tiklandi:'+(c.className||c.tagName);");
                ReproKit.sleep(1200);
                fn(sb, "I2", "Kopyala ikonu", "ikon gorunur ve tiklanabilir (pano icerigi Selenium'da okunmaz)", copy + " | toast=" + kit.pollToast("kopya", 3), "-", String.valueOf(copy).startsWith("tiklandi") ? "OK" : "GOZLEM");
            });
            sub(sb, "I3 vazgec/esc/x", () -> {
                for (String how : new String[]{"vazgec", "esc", "x"}) {
                    waitNoToast(8);
                    if (ovCount() == 0 && !openPageDialog("entegrasyon kodunu yeniden yarat")) {
                        fn(sb, "I3", "Kapatma: " + how, "dialog kapanir", "DIALOG ACILMADI", "-", "FARK");
                        continue;
                    }
                    String c = codeInDialog();
                    int b4 = ovCount();
                    String r;
                    if (how.equals("vazgec")) {
                        clickOvBtn("vazgec");
                        r = "vazgec" + (waitOvBelow(b4, 10) ? ": kapandi" : ": KAPANMADI");
                    } else if (how.equals("x")) {
                        kit.clickElementFrom(OV_X2);
                        r = "x" + (waitOvBelow(b4, 10) ? ": kapandi" : ": KAPANMADI");
                    } else {
                        r = closeTop("esc");
                    }
                    String pw = pwDb();
                    fn(sb, "I3", "Kapatma: " + how + " (kod " + c + ")", "dialog kapanir, integratorpassword degismez", r + " acik=" + ovCount(), "pw " + (pw.equals(pw0) ? "ayni" : "DEGISTI"), !r.contains("KAPANMADI") && pw.equals(pw0) ? "OK" : "FARK");
                    closeAll();
                }
            });
            sub(sb, "I4 guncelle", () -> {
                waitNoToast(8);
                Assert.assertTrue(openPageDialog("entegrasyon kodunu yeniden yarat"), "Dialog acilmadi (guncelle)");
                String c = codeInDialog();
                fn(sb, "I4a", "Her acilista yeni kod uretilir", "kod onceki acilistan farkli", "ilk=" + code1[0] + " simdi=" + c, "-", c.length() == 12 && !c.equals(code1[0]) ? "OK" : "FARK");
                snap("6329_yeni_guncelle_oncesi");
                pwTouched = true;
                int b4 = ovCount();
                clickOvBtn("entegrasyon kodunu guncelle");
                boolean closed = waitOvBelow(b4, 10);
                ReproKit.sleep(1500);
                String pw = pwDb();
                boolean fmt = pw.matches("1000:[0-9a-f]{48}:[0-9a-f]{48}");
                boolean match = fmt && pbkdf2Ok(c, pw);
                String ua = dbn("SELECT coalesce(max(id)::text,'-') FROM useractions WHERE userid=1634 AND createdon>now()-interval '3 minutes'");
                snap("6329_yeni_guncelle_sonrasi");
                fn(sb, "I4", "Entegrasyon Kodunu guncelle", "dialog kapanir; company.integratorpassword = PBKDF2(ekrandaki kod) '1000:<salt>:<hash>'", "kapandi=" + closed,
                        "pw bicim=" + fmt + " ekrandaki kodla eslesme=" + match + " useractions son id=" + ua, closed && match ? "OK" : "FARK");
                fn(sb, "I5", "Guncelle sonrasi ekran", "Entegrasyon Bilgileri alanlari yeniden doldurulur (Entegrator/Alias bos: DB NULL)", ReproKit.abbreviate(String.valueOf(kit.js("return fold(document.body.innerText).substring(0,600);")), 400), "-", "GOZLEM");
            });
            sub(sb, "I6 geri alma", () -> {
                String rb = dataRollback();
                String pw = pwDb();
                fn(sb, "I6", "Geri alma", "integratorpassword baslangic degerine (" + (pwPrev == null ? "NULL" : "onceki") + ")", rb, "pw=" + (pw.equals("<NULL>") ? "NULL" : "dolu"), (pwPrev == null ? pw.equals("<NULL>") : pw.equals(pwPrev)) ? "OK" : "FARK");
            });
            evid("g16_6329_yeni_fonksiyonlari.txt", sb.toString());
        });
    }

    @When("[S134G16] NEW_SHELL_USER_TYPES baslangic degerine geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES baslangic degerine", true, () -> {
            restoreShell();
            kit.check("kurulum", "Geri alma DB = baslangic", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        });
    }

    @Then("[S134G16] DB read-back ve degerlendirme")
    public void degerlendir() {
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "' baslangic='" + prevShellVal + "' cf=" + cfState() + " pw=" + (pwDb().equals("<NULL>") ? "NULL" : "dolu"));
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
    }
}
