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

public class ReproS134V2CompanyG17StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup17");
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
        try (InputStream in = ReproS134V2CompanyG17StepDefs.class.getResourceAsStream("/js/" + name)) {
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

    @Before(value = "@repro-s134-v2-company-g17", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g17.md"));
        kit.prepare("s134-v2-company-g17 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = true;
        try (InputStream in = ReproS134V2CompanyG17StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g17", order = 50000)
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

    @After(value = "@repro-s134-v2-company-g17", order = 40000)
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

    // ------------------------------------------------------------------ G17 durum
    private static final long ROLE_ID = 2L;               // approle 2 "Super Kullanici" (COMPANY); kullanici 1634 bu rolde
    private static final int FINBIND_PRIV = 101;          // PrivilegeCompanyType.FINBIND_PANEL
    private Map<String, Object> companySnap;
    private String privs0 = "";
    private boolean privTouched = false;
    private boolean companyTouched = false;
    private final StringBuilder g17 = new StringBuilder();
    private String legacyMembershipHref = "";
    private String legacyKvkkHref = "";
    private String legacyVersion = "";
    private long ua0 = 0;

    private static final String PRIVS_SQL = "SELECT coalesce(string_agg(privilege::text,',' ORDER BY privilege),'') FROM approleprivilege WHERE approleid=2";
    private static final String CO_SQL = "SELECT coalesce(name,'')||' | vkn='||coalesce(taxnumber,'')||' | tel='||coalesce(phonenumber,'<NULL>')||' | adres='||coalesce(address,'<NULL>')||' | ulke='||coalesce(countryid::text,'-')||' | il='||coalesce(cityid::text,'-')||' | ilce='||coalesce(townid::text,'-')||' | sektor='||coalesce(sectorid::text,'-')||' | state='||state FROM company WHERE id=998";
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
    private static final String FOOTER_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var f=document.querySelector('.dsn-user-account-settings-page__footer');var dv=document.querySelector('.dsn-user-account-settings-page__footer-divider');"
            + "if(!f)return 'FOOTER YOK';var bs=Array.from(f.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){var s=getComputedStyle(b);var r=b.getBoundingClientRect();return T(b)+'[x='+Math.round(r.left)+' dis='+(b.disabled||b.hasAttribute('disabled'))+' cls='+(b.getAttribute('class')||'').replace(/\\s+/g,'.')+' bg='+s.backgroundColor+' renk='+s.color+']';});"
            + "var ds=dv?getComputedStyle(dv):null;var vd=Array.from(document.querySelectorAll('[class*=divider]')).filter(vis).filter(function(e){return e!==dv;}).map(function(e){var s=getComputedStyle(e);return (e.getAttribute('class')||'').split(' ')[0]+':'+s.backgroundColor+'/'+s.borderLeftColor+'/'+Math.round(e.getBoundingClientRect().width)+'x'+Math.round(e.getBoundingClientRect().height);}).slice(0,4).join(' ; ');"
            + "return 'ayirici='+(dv?('var bg='+ds.backgroundColor+' borderTop='+ds.borderTopColor+' '+Math.round(dv.getBoundingClientRect().width)+'x'+Math.round(dv.getBoundingClientRect().height)):'YOK')+' | diger ayiricilar='+vd+' | butonlar='+bs.join(' ; ');";
    private static final String FOOTER_BTN = "var w=arguments[0];var f=document.querySelector('.dsn-user-account-settings-page__footer');if(!f)return null;var bs=Array.from(f.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(b){return fold(b.textContent).indexOf(w)>=0;});return bs.length?bs[0]:null;";
    private static final String FOOTER_BTN_DIS = "var w=arguments[0];var f=document.querySelector('.dsn-user-account-settings-page__footer');if(!f)return 'YOK';var bs=Array.from(f.querySelectorAll('vaadin-button,button')).filter(function(b){return fold(b.textContent).indexOf(w)>=0;});return bs.length?String(bs[0].disabled||bs[0].hasAttribute('disabled')):'YOK';";
    private static final String LEGACY_LINKS_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var out=[];Array.from(document.querySelectorAll('a,vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('vaadin-dialog-overlay');}).forEach(function(e){var f=fold(T(e));"
            + "if(f.indexOf('uyelik sozlesmesi')>=0||f.indexOf('kvkk')>=0||f.indexOf('bize ulasin')>=0||f.indexOf('supply chain')>=0||/^v?[0-9]+\\.[0-9]+/.test(f)||f.indexOf('fatura yukle')>=0)"
            + "{out.push(e.tagName+':'+T(e)+(e.href?' href='+e.href:'')+(e.target?' target='+e.target:''));}});"
            + "var fb=Array.from(document.querySelectorAll('img')).filter(vis).filter(function(i){return (i.alt||'').toLowerCase()==='finbind';}).map(function(i){var r=i.getBoundingClientRect();return 'FINBIND img x='+Math.round(r.left)+' y='+Math.round(r.top);});"
            + "return out.concat(fb).join(' ; ');";
    private static final String FINBIND_JS = "var i=Array.from(document.querySelectorAll('img')).filter(function(x){return (x.alt||'').toLowerCase()==='finbind';})[0];if(!i)return 'FINBIND YOK';"
            + "var b=i.closest('vaadin-button,button')||i;var x=b.closest('.dasein-sidebar-header-extra');var lg=document.querySelector('.dasein-sidebar-header');var r=b.getBoundingClientRect();var lr=lg?lg.getBoundingClientRect():null;"
            + "return 'gorunur='+vis(b)+' | headerExtra='+!!x+' | sidebarCollapsed='+!!document.querySelector('.dasein-sidebar--collapsed')+' | buton y='+Math.round(r.top)+' x='+Math.round(r.left)+' | logo alt kenar='+(lr?Math.round(lr.bottom):'-');";
    private static final String FINBIND_EL = "var i=Array.from(document.querySelectorAll('img')).filter(vis).filter(function(x){return (x.alt||'').toLowerCase()==='finbind';})[0];if(!i)return null;return i.closest('vaadin-button,button')||i;";
    private static final String TOGGLE_EL = "var s=document.querySelector('.dasein-sidebar');if(!s)return null;var c=Array.from(s.querySelectorAll('*')).filter(vis).filter(function(e){return /toggle/i.test(e.getAttribute('class')||'');});"
            + "c.sort(function(a,b){return b.getBoundingClientRect().width*b.getBoundingClientRect().height-a.getBoundingClientRect().width*a.getBoundingClientRect().height;});return c.length?(c[0].querySelector('button,vaadin-button')||c[0]):null;";
    private static final String BANNER_EL = "var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('firma bilgileriniz eksik')===0;});"
            + "c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c.length?c[0]:null;";
    private static final String ROLE_BTN = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis);for(var gi=0;gi<g.length;gi++){var cs=Array.from(g[gi].querySelectorAll('vaadin-grid-cell-content'));"
            + "var hit=cs.filter(function(c){return fold(c.textContent).indexOf('super kullanici')===0;})[0];if(!hit)continue;var tr=hit.assignedSlot?hit.assignedSlot.closest('tr'):null;if(!tr)continue;"
            + "var bs=Array.from(tr.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?Array.from(c.querySelectorAll('vaadin-button,button')):[];}).reduce(function(a,b){return a.concat(b);},[]);"
            + "var b=bs.filter(function(x){return fold(x.textContent)==='rol yetkileri';})[0];if(b){b.scrollIntoView({block:'center'});return b;}}return null;";
    private static final String PRIV_ROW_STATE = OV + "if(!o)return 'OVERLAY YOK';var cs=Array.from(o.querySelectorAll('vaadin-grid-cell-content'));var hit=cs.filter(function(c){return fold(c.textContent).indexOf('finbind')>=0;})[0];if(!hit)return 'FINBIND SATIRI YOK (virtual scroll?)';"
            + "var tr=hit.assignedSlot?hit.assignedSlot.closest('tr'):null;var cb=null;if(tr){Array.from(tr.querySelectorAll('td')).forEach(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;if(c&&!cb)cb=c.querySelector('vaadin-checkbox');});}"
            + "return (hit.textContent||'').trim()+' secili='+(cb?cb.checked:'?');";

    private String coState() {
        return dbn(CO_SQL);
    }

    private String privs() {
        return dbn(PRIVS_SQL);
    }

    private String body() {
        return String.valueOf(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').trim();"));
    }

    private String uaSince() {
        return String.valueOf(kit.db("SELECT id,userid,actiondate,actionstatus,left(coalesce(action,''),170) a,left(coalesce(errormessage,''),120) e FROM useractions WHERE id>" + ua0 + " AND userid IN (1634,1412) ORDER BY id"));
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

    private boolean openYonetimSirket() {
        String pick = "var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis);"
                + "var yp=all.filter(function(e){return fold(e.innerText||e.textContent)==='yonetim paneli';})[0];"
                + "var ha=all.filter(function(e){return fold(e.innerText||e.textContent)==='hesap ayarlari';})[0];"
                + "if(!yp)return null;var c=all.filter(function(e){return fold(e.innerText||e.textContent)==='sirket bilgileri'"
                + "&&(yp.compareDocumentPosition(e)&4)&&(!ha||(e.compareDocumentPosition(ha)&4));});"
                + "if(!c.length)return null;c[0].scrollIntoView({block:'center'});return c[0];";
        if (kit.clickElementFrom(pick)) {
            return true;
        }
        clickSidebar("yonetim paneli");
        ReproKit.sleep(1200);
        kit.note("Sidebar (Yonetim acik): " + kit.js(SIDEBAR_JS));
        return kit.clickElementFromPolled(8, pick);
    }

    private boolean openEdit() {
        waitNoToast(8);
        return openPageDialog("duzenle");
    }

    private String clickAndNewTab(String js, Object arg) {
        String main = d().getWindowHandle();
        Set<String> before = new HashSet<>(d().getWindowHandles());
        if (!kit.clickElementFromPolled(6, js, arg)) {
            return "TIKLANAMADI";
        }
        long end = System.currentTimeMillis() + 10000;
        String nw = null;
        while (System.currentTimeMillis() < end && nw == null) {
            for (String h : d().getWindowHandles()) {
                if (!before.contains(h)) {
                    nw = h;
                }
            }
            ReproKit.sleep(400);
        }
        if (nw == null) {
            return "YENI SEKME ACILMADI (url=" + d().getCurrentUrl() + ")";
        }
        d().switchTo().window(nw);
        String url = "";
        long e2 = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < e2 && (url.isEmpty() || url.startsWith("about:"))) {
            url = d().getCurrentUrl();
            ReproKit.sleep(400);
        }
        d().close();
        d().switchTo().window(main);
        return "yeni sekme url=" + url;
    }

    private String freezeOpen() {
        waitNoToast(6);
        closeAll();
        return openPageDialog("hesabi dondur") ? "acildi" : "ACILMADI";
    }

    private String privSaveViaUi(String tag) throws Exception {
        RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
        RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
        ReproKit.sleep(2000);
        d().manage().window().setSize(new Dimension(1920, 1080));
        if (isNewShell()) {
            Assert.assertTrue(clickSidebar("yonetim paneli"), "Yonetim Paneli yok");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickSidebar("roller"), "Roller yok");
        } else {
            Assert.assertTrue(clickText("yonetim paneli"), "Yonetim Paneli yok");
            ReproKit.sleep(1500);
            Assert.assertTrue(clickText("roller"), "Roller yok");
        }
        ReproKit.sleep(2500);
        waitIdle(30);
        int n = ovCount();
        Assert.assertTrue(kit.clickElementFromPolled(15, ROLE_BTN), "Super Kullanici ROL YETKILERI butonu yok");
        Assert.assertTrue(waitOv(n + 1, 20), "Rol yetkileri dialogu acilmadi");
        String st = Ls(PRIV_ROW_STATE);
        kit.note("Rol yetkileri dialogu (" + tag + "): " + st);
        Assert.assertTrue(clickOvBtn("kaydet"), "Kaydet yok");
        String toast = kit.pollToast("belirlendi", 12);
        waitOvBelow(n + 1, 10);
        return "dialog FinBind satiri: " + st + " | toast=" + toast;
    }

    private String privRollback() {
        try {
            if (privTouched) {
                dbExec("DELETE FROM approleprivilege WHERE approleid=? AND privilege=?", (int) ROLE_ID, FINBIND_PRIV);
                String ui = privSaveViaUi("geri alma");
                privTouched = false;
                return "approleprivilege (2,101) silindi + Authorization.init (Roller > Kaydet): " + ui;
            }
            return "yetki dokunulmadi";
        } catch (Throwable t) {
            return "YETKI GERI ALMA HATASI: " + t;
        }
    }

    private String companyRollback() {
        try {
            if (companyTouched && companySnap != null && !companySnap.isEmpty()) {
                String df = diffRow("company", COMPANY_ID, companySnap);
                if (!"fark yok".equals(df)) {
                    restoreRow("company", COMPANY_ID, companySnap);
                }
                companyTouched = false;
                return "company 998 fark=" + df + " -> geri yazildi; simdi fark=" + diffRow("company", COMPANY_ID, companySnap);
            }
            return "company dokunulmadi";
        } catch (Throwable t) {
            return "COMPANY GERI ALMA HATASI: " + t;
        }
    }

    @After(value = "@repro-s134-v2-company-g17", order = 45000)
    public void g17RollbackFinally() {
        kit.progress("@After G17 company: " + companyRollback());
        kit.progress("@After G17 yetki: " + privRollback());
    }

    // ------------------------------------------------------------------ adimlar

    @When("[S134G17] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: kabuk ayari + company 998 + rol 2 yetkileri", true, () -> {
            prevShellVal = shellDb();
            prevHasCompany = hasCompany(prevShellVal);
            kit.note("NEW_SHELL_USER_TYPES baslangic='" + prevShellVal + "' COMPANY=" + prevHasCompany);
            companySnap = snapRow("company", COMPANY_ID);
            Assert.assertFalse(companySnap.isEmpty(), "company 998 yok");
            privs0 = privs();
            String ua = dbn("SELECT coalesce(max(id),0) FROM useractions");
            ua0 = Long.parseLong(ua.trim());
            g17.append("ON DURUM ").append(ReproKit.now()).append(NL).append("NEW_SHELL_USER_TYPES=").append(prevShellVal).append(NL)
                    .append("company 998: ").append(coState()).append(NL).append("approle 2 yetkileri (").append(privs0.split(",").length).append("): ").append(privs0).append(NL)
                    .append("FinBind(101) rol 2'de var mi: ").append(("," + privs0 + ",").contains(",101,")).append(NL)
                    .append("WAITING teklif talebi (dondurmayi engeller): ").append(dbn("SELECT count(*) FROM auction WHERE companyid=998 AND status='WAITING'")).append(NL)
                    .append("FINBIND_LOGO=").append(dbn("SELECT value FROM appsettings WHERE key='FINBIND_LOGO'")).append(" FINBIND_URL=").append(dbn("SELECT value FROM appsettings WHERE key='FINBIND_URL'")).append(NL)
                    .append("useractions max id=").append(ua0).append(NL);
            evid("g17_on_durum.txt", g17.toString());
        });
    }

    @When("[S134G17] FinBind yetkisi gecici eklenir")
    public void finbindOn() throws Exception {
        st("Rol 2 'FinBind Uygulamasina Gecis' (101) gecici + Authorization.init", false, () -> {
            if (!("," + privs0 + ",").contains(",101,")) {
                privTouched = true;
                dbExec("INSERT INTO approleprivilege(approleid,privilege) VALUES (?,?)", (int) ROLE_ID, FINBIND_PRIV);
                String ui = privSaveViaUi("ekleme");
                g17.append("FinBind yetkisi eklendi: ").append(ui).append(" | DB rol2 101 var=").append(("," + privs() + ",").contains(",101,")).append(NL);
            }
            evid("g17_on_durum.txt", g17.toString());
        });
    }

    @When("[S134G17] eski kabuk hazirlanir")
    public void eskiKabuk() throws Exception {
        st("Eski kabuk: COMPANY gecici cikarilir + firma 998", true, () -> {
            if (prevHasCompany) {
                rolledBack = false;
                setShellCompany(false);
            }
            switchFirmRetry(false);
        });
    }

    @When("[S134G17] eski ekranlar yakalanir")
    public void eskiEkranlar() throws Exception {
        st("ESKI: Sirket Bilgileri + Duzenle + Hesabi Dondur + Kullanici Bilgileri + sol menu", false, () -> {
            String co0 = coState();
            StringBuilder sb = new StringBuilder("ESKI KABUK ").append(ReproKit.now()).append(NL);
            sub(sb, "eski sol menu", () -> {
                String l = String.valueOf(kit.js(LEGACY_LINKS_JS));
                sb.append("Sol menu oge/linkleri: ").append(l).append(NL);
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("Üyelik Sözleşmesi href=(\\S+)").matcher(l);
                if (m.find()) {
                    legacyMembershipHref = m.group(1);
                }
                m = java.util.regex.Pattern.compile("KVKK Bilgilendirme Metni href=(\\S+)").matcher(l);
                if (m.find()) {
                    legacyKvkkHref = m.group(1);
                }
                m = java.util.regex.Pattern.compile("BUTTON:(v?[0-9]+\\.[0-9]+[0-9.]*)").matcher(l);
                if (m.find()) {
                    legacyVersion = m.group(1);
                }
                snap("6394_eski_sol_menu");
            });
            sub(sb, "eski finbind", () -> {
                int n = ovCount();
                if (kit.clickElementFromPolled(5, FINBIND_EL)) {
                    boolean op = waitOv(n + 1, 10);
                    String u = d().getCurrentUrl();
                    sb.append("Eski FinBind tik: dialog=").append(op).append(" baslik=").append(op ? title() : "-").append(" metin=").append(op ? ReproKit.abbreviate(ovText(), 300) : "-").append(" butonlar=").append(op ? btns() : "-").append(" url=").append(u).append(NL);
                    if (op) {
                        snap("6394_eski_finbind");
                        if (!clickOvBtn("hayir") && !clickOvBtn("vazgec")) {
                            closeAll();
                        }
                        waitOvBelow(n + 1, 8);
                    }
                } else {
                    sb.append("Eski FinBind butonu YOK").append(NL);
                }
                closeAll();
            });
            sub(sb, "eski sirket bilgileri", () -> {
                openLegacyMenu(new String[]{"yonetim paneli", "hesap ayarlari"}, "sirket bilgileri");
                snap("6291_6310_eski_ekran");
                sb.append("Eski Sirket Bilgileri metni: ").append(ReproKit.abbreviate(body(), 900)).append(NL);
                if (openEdit()) {
                    snap("6310_eski");
                    dlgEvid("6310_eski_dom.txt");
                    sb.append("Eski Duzenle: baslik=").append(title()).append(" | etiketler=").append(Ls(OV_LABELS)).append(" | butonlar=").append(btns()).append(NL);
                    if (!clickOvBtn("iptal")) {
                        closeAll();
                    }
                    waitOvBelow(1, 8);
                } else {
                    sb.append("Eski Duzenle ACILMADI").append(NL);
                }
                closeAll();
                if (openPageDialog("hesabi dondur")) {
                    snap("6291_eski");
                    dlgEvid("6291_eski_dom.txt");
                    sb.append("Eski Hesabi Dondur: baslik=").append(title()).append(" | metin=").append(ReproKit.abbreviate(ovText(), 400)).append(" | butonlar=").append(btns()).append(NL);
                    if (!clickOvBtn("vazgec")) {
                        closeAll();
                    }
                    waitOvBelow(1, 8);
                } else {
                    sb.append("Eski Hesabi Dondur ACILMADI").append(NL);
                }
                closeAll();
            });
            sub(sb, "eski kullanici bilgileri", () -> {
                openLegacyMenu(new String[]{"yonetim paneli", "hesap ayarlari"}, "kullanici bilgileri");
                snap("6394_eski_ekran");
                sb.append("Eski Kullanici Bilgileri metni: ").append(ReproKit.abbreviate(body(), 700)).append(NL);
            });
            sb.append("DB company once=").append(co0).append(NL).append("DB company sonra=").append(coState()).append(NL);
            sb.append("Eski linkler: uyelik=").append(legacyMembershipHref).append(" kvkk=").append(legacyKvkkHref).append(" surum=").append(legacyVersion).append(NL);
            evid("g17_eski_ozet.txt", sb.toString());
            kit.check("eski", "Eski akis DB'yi degistirmedi", co0.equals(coState()), sb.toString());
        });
    }

    @When("[S134G17] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shellOn() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + COMPANY", true, () -> {
            if (!hasCompany(shellDb())) {
                rolledBack = false;
                setShellCompany(true);
            }
            kit.check("kurulum", "COMPANY yeni kabukta", hasCompany(shellDb()), shellDb());
        });
    }

    @When("[S134G17] eksik bilgi ile firma 998 gecilir")
    public void firmaGecEksik() throws Exception {
        st("Firma 998 telefon NULL (eksik bilgi) + gecis (YENI KABUK) + uyari bandi -> V2 dialog", true, () -> {
            ay.setLength(0);
            String tel0 = String.valueOf(companySnap.get("phonenumber"));
            companyTouched = true;
            dbExec("UPDATE company SET phonenumber=NULL WHERE id=998");
            String coA = coState();
            switchFirmRetry(true);
            ReproKit.sleep(2000);
            sub(ay, "B1 bant", () -> {
                Object b = kit.js(BANNER_EL);
                fn("B1", "Eksik bilgi bandi", "telefon NULL iken yeni kabukta 'Firma bilgileriniz eksik, tamamlamak icin tiklayiniz' bandi", b instanceof WebElement ? "bant var: " + kit.js("return (arguments[0].textContent||'').trim();", b) : "BANT YOK", coA, b instanceof WebElement ? "OK" : "FARK");
                snap("6310_yeni_bant");
                int n = ovCount();
                Assert.assertTrue(kit.clickElementFromPolled(8, BANNER_EL), "Banta tiklanamadi");
                boolean op = waitOv(n + 1, 20);
                String t = title();
                snap("6310_yeni_bant_dialog");
                dlgEvid("6310_yeni_bant_dialog_dom.txt");
                fn("B2", "Banda tiklama", "V2 'Sirket Bilgileri Duzenle' (DsnDialog) acilir; Telefon bos", "acildi=" + op + " baslik=" + t + " telefon='" + getField("telefon") + "' dsn=" + kit.js(OV + "return !!(o&&o.querySelector('.dsn-dialog__title'));"), "-", op && has(t, "sirket bilgileri duzenle") ? "OK" : "FARK");
                clickOvBtn("guncelle");
                ReproKit.sleep(2000);
                String errs = Ls(OV_ERRS);
                snap("6310_yeni_bant_zorunlu");
                fn("B3", "Telefon bos + Guncelle", "Telefon altinda 'Bu alan zorunludur.'; kayit yapilmaz", "uyarilar=" + errs + " | acik=" + ovCount(), coState(), has(errs, "zorunlu") && ovCount() > n ? "OK" : "FARK");
                setField("telefon", tel0);
                clickOvBtn("guncelle");
                String toast = kit.pollToast("guncellendi", 12);
                boolean closed = waitOvBelow(n + 1, 12);
                ReproKit.sleep(2500);
                Object b2 = kit.js(BANNER_EL);
                String coB = coState();
                snap("6310_yeni_bant_sonrasi");
                fn("B4", "Telefon dolduruldu + Guncelle", "basari bildirimi, dialog kapanir, bant kalkar, DB telefon dolu", "toast=" + toast + " kapandi=" + closed + " bant=" + (b2 instanceof WebElement ? "HALA VAR" : "kalkti"), coB,
                        closed && !(b2 instanceof WebElement) && coB.contains("tel=" + tel0) ? "OK" : "FARK");
            });
            evid("g17_6310_bant.txt", ay.toString());
        });
    }

    @When("[S134G17] 6394 kullanici bilgileri alt satiri")
    public void yeni6394() throws Exception {
        st("#6394 YENI: Kullanici Bilgileri alt satiri + FinBind sidebar", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("kullanici bilgileri"), "Yeni kabukta Kullanici Bilgileri menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            snap("6394_yeni");
            String ft = String.valueOf(kit.js(FOOTER_JS));
            evid("6394_yeni_footer_dom.txt", ft + NL + "GOVDE=" + body());
            fn("K1", "Alt satir ve ayirici", "yatay ayirici + solda surum, Uyelik Sozlesmesi, KVKK; sagda Bize Ulasin", ft, "-", ft.contains("ayirici=var") && has(ft, "uyelik sozlesmesi") && has(ft, "kvkk") && (has(ft, "bize ulasin") || has(ft, "supply chain")) ? "OK" : "FARK");
            sub(ay, "K2 uyelik", () -> {
                String r = clickAndNewTab(FOOTER_BTN, "uyelik sozlesmesi");
                fn("K2", "Uyelik Sozlesmesi", "eski menudeki adres yeni sekmede: " + legacyMembershipHref, r, "-", !legacyMembershipHref.isEmpty() && r.contains(legacyMembershipHref) ? "OK" : "FARK");
            });
            sub(ay, "K3 kvkk", () -> {
                String r = clickAndNewTab(FOOTER_BTN, "kvkk");
                fn("K3", "KVKK Bilgilendirme Metni", "eski menudeki adres yeni sekmede: " + legacyKvkkHref, r, "-", !legacyKvkkHref.isEmpty() && r.contains(legacyKvkkHref) ? "OK" : "FARK");
            });
            sub(ay, "K4 bize ulasin", () -> {
                int n = ovCount();
                if (!kit.clickElementFromPolled(6, FOOTER_BTN, "bize ulasin")) {
                    fn("K4", "Bize Ulasin", "iletisim formu acilir", "buton yok/tiklanamaz: " + kit.js(FOOTER_BTN_DIS, "supply chain"), "-", "FARK");
                    return;
                }
                boolean op = waitOv(n + 1, 15);
                String dis = String.valueOf(kit.js(FOOTER_BTN_DIS, "bize ulasin"));
                snap("6394_yeni_bize_ulasin");
                dlgEvid("6394_yeni_bize_ulasin_dom.txt");
                fn("K4", "Bize Ulasin", "yeni tasarimli iletisim formu acilir; acikken buton pasif", "acildi=" + op + " baslik=" + title() + " alanlar=" + Ls(OV_LABELS) + " butonlar=" + btns() + " buton pasif=" + dis, "-", op && "true".equals(dis) ? "OK" : "FARK");
                String c = closeTop("x");
                if (ovCount() > n) {
                    c += " / " + closeTop("esc");
                }
                ReproKit.sleep(800);
                fn("K5", "Bize Ulasin kapatma", "form kapanir, buton yeniden tiklanabilir", c + " buton pasif=" + kit.js(FOOTER_BTN_DIS, "bize ulasin"), "-", "false".equals(String.valueOf(kit.js(FOOTER_BTN_DIS, "bize ulasin"))) && ovCount() == n ? "OK" : "FARK");
                closeAll();
            });
            sub(ay, "K6 surum", () -> {
                int n = ovCount();
                String vtxt = String.valueOf(kit.js("var f=document.querySelector('.dsn-user-account-settings-page__footer');var b=f?Array.from(f.querySelectorAll('vaadin-button,button')).filter(vis)[0]:null;return b?(b.textContent||'').trim():'YOK';"));
                boolean clicked = kit.clickElementFromPolled(6, "var f=document.querySelector('.dsn-user-account-settings-page__footer');var b=f?Array.from(f.querySelectorAll('vaadin-button,button')).filter(vis)[0]:null;return b||null;");
                boolean op = clicked && waitOv(n + 1, 15);
                String dis = String.valueOf(kit.js("var f=document.querySelector('.dsn-user-account-settings-page__footer');var b=f?Array.from(f.querySelectorAll('vaadin-button,button'))[0]:null;return b?String(b.disabled||b.hasAttribute('disabled')):'YOK';"));
                snap("6394_yeni_surum");
                dlgEvid("6394_yeni_surum_dom.txt");
                fn("K6", "Surum butonu (" + vtxt + ")", "surum eski menudekiyle ayni (" + legacyVersion + "); tedarikci surum notlari acilir; acikken buton pasif", "acildi=" + op + " baslik=" + title() + " metin=" + ReproKit.abbreviate(ovText(), 300) + " buton pasif=" + dis, "-", op && "true".equals(dis) && (legacyVersion.isEmpty() || vtxt.contains(legacyVersion)) ? "OK" : "FARK");
                String c = closeTop("x");
                if (ovCount() > n) {
                    c += " / " + closeTop("esc");
                }
                ReproKit.sleep(800);
                String dis2 = String.valueOf(kit.js("var f=document.querySelector('.dsn-user-account-settings-page__footer');var b=f?Array.from(f.querySelectorAll('vaadin-button,button'))[0]:null;return b?String(b.disabled||b.hasAttribute('disabled')):'YOK';"));
                fn("K7", "Surum notlari kapatma", "pencere kapanir, buton yeniden tiklanabilir", c + " buton pasif=" + dis2, "-", "false".equals(dis2) && ovCount() == n ? "OK" : "FARK");
                closeAll();
            });
            sub(ay, "K8 finbind sidebar", () -> {
                String s1 = String.valueOf(kit.js(FINBIND_JS));
                snap("6394_yeni_finbind_sidebar");
                fn("K8", "FinBind butonu (yetki gecici verildi)", "sidebar'da logonun altinda (header-extra) gorunur", s1, "rol2 101=" + ("," + privs() + ",").contains(",101,"), s1.contains("gorunur=true") && s1.contains("headerExtra=true") ? "OK" : "FARK");
                String u0 = d().getCurrentUrl();
                int n = ovCount();
                if (kit.clickElementFromPolled(6, FINBIND_EL)) {
                    boolean op = waitOv(n + 1, 12);
                    String u1 = d().getCurrentUrl();
                    snap("6394_yeni_finbind_dialog");
                    dlgEvid("6394_yeni_finbind_dialog_dom.txt");
                    fn("K9", "FinBind tik", "ana sayfaya gitmez; sozlesme yoksa yeni tasarimli onay (Evet/Hayir) acilir", "dialog=" + op + " baslik=" + title() + " metin=" + ReproKit.abbreviate(ovText(), 300) + " butonlar=" + btns() + " | url once=" + u0 + " sonra=" + u1 + " dsn=" + kit.js(OV + "return !!(o&&o.querySelector('[class*=dsn-]'));"), "-", op && u0.equals(u1) ? "OK" : "FARK");
                    if (!clickOvBtn("hayir")) {
                        closeAll();
                    }
                    boolean cl = waitOvBelow(n + 1, 8);
                    fn("K10", "FinBind onay 'Hayir'", "pencere kapanir, yeni sekme acilmaz", "kapandi=" + cl + " sekme sayisi=" + d().getWindowHandles().size(), "-", cl && d().getWindowHandles().size() == 1 ? "OK" : "FARK");
                }
                closeAll();
                boolean tg = kit.clickElementFromPolled(5, TOGGLE_EL);
                ReproKit.sleep(1500);
                String s2 = String.valueOf(kit.js(FINBIND_JS));
                snap("6394_yeni_finbind_daraltilmis");
                kit.clickElementFromPolled(5, TOGGLE_EL);
                ReproKit.sleep(1500);
                String s3 = String.valueOf(kit.js(FINBIND_JS));
                fn("K11", "Sidebar daralt / ac", "daraltilinca FinBind gizlenir, acilinca gorunur", "toggle=" + tg + " | daraltilmis: " + s2 + " | acik: " + s3, "-", s2.contains("gorunur=false") && s2.contains("sidebarCollapsed=true") && s3.contains("gorunur=true") ? "OK" : "FARK");
            });
            evid("g17_6394_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G17] firma 998 gecilir yeni kabuk")
    public void firmaGecYeni() throws Exception {
        st("Firma 998 gecis (YENI KABUK, 2. kosum)", true, () -> {
            companyTouched = true;
            switchFirmRetry(true);
            ReproKit.sleep(2000);
        });
    }

    @When("[S134G17] 6310 duzenle dialogu")
    public void yeni6310() throws Exception {
        st("#6310 YENI: Sirket Bilgileri > Duzenle (CompanyEditAccountSettingsDialogV2)", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            // 2. kosum: Duzenle yalnizca Yonetim Paneli > Sirket Bilgileri'nde (CompanyAccountMenuView -> showEditButton=true).
            // Hesap Ayarlari > Sirket Bilgileri (CompanyUserMenuView) showEditButton=false -> Duzenle yok (eski kabukta da ayni).
            Assert.assertTrue(openYonetimSirket(), "Yonetim Paneli > Sirket Bilgileri acilamadi");
            ReproKit.sleep(2500);
            waitIdle(30);
            snap("6310_yonetim_sirket_bilgileri");
            kit.note("Sayfa butonlari: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(b){return fold(b.textContent);}).join(' ; ');"));
            String co0 = coState();
            sub(ay, "E1 acilis", () -> {
                Assert.assertTrue(openEdit(), "Duzenle dialogu acilmadi");
                snap("6310_yeni");
                dlgEvid("6310_yeni_dom.txt");
                String acc = Ls(OV_ACC, 0, false);
                fn("E1", "Duzenle acilis", "DsnDialog 'Sirket Bilgileri Duzenle'; Accordion 'Sirket Bilgileri' acik; alanlar DB ile dolu; VKN kilitli; Iptal/Guncelle",
                        "baslik=" + title() + " | accordion=" + acc + " | alanlar=" + fields() + " | inputlar=" + inputsText() + " | stil=" + Ls(OV_STYLE), co0, has(title(), "sirket bilgileri duzenle") ? "OK" : "FARK");
                String a1 = Ls(OV_ACC, 0, true);
                ReproKit.sleep(800);
                String a2 = Ls(OV_ACC, 0, true);
                ReproKit.sleep(800);
                fn("E2", "Accordion basligi", "tiklayinca daralir, tekrar tiklayinca acilir", "1.tik=" + a1 + " 2.tik=" + a2, "-", "KAPALI".equals(a1) && "ACIK".equals(a2) ? "OK" : "GOZLEM");
            });
            sub(ay, "E3 zorunlu", () -> {
                if (ovCount() == 0) {
                    Assert.assertTrue(openEdit(), "Duzenle acilmadi");
                }
                String u = setField("unvan", "");
                String t = setField("telefon", "");
                clickOvBtn("guncelle");
                ReproKit.sleep(2000);
                String errs = Ls(OV_ERRS);
                snap("6310_yeni_zorunlu");
                evid("6310_yeni_zorunlu_dom.txt", "UYARILAR=" + errs + NL + "ALANLAR=" + fields() + NL + dlgDump());
                fn("E3", "Unvan + Telefon bos -> Guncelle", "iki alanin altinda 'Bu alan zorunludur.'; kayit yok", "unvan='" + u + "' tel='" + t + "' uyarilar=" + errs, coState(), co0.equals(coState()) && errs.split("zorunlu", -1).length - 1 >= 2 ? "OK" : "FARK");
                setField("telefon", "abc12");
                clickOvBtn("guncelle");
                ReproKit.sleep(1800);
                String e2 = Ls(OV_ERRS);
                snap("6310_yeni_telefon_hatali");
                fn("E4", "Hatali telefon 'abc12'", "alan adiyla birlikte gecersiz uyarisi; kayit yok", "uyarilar=" + e2 + " alan=" + getField("telefon"), coState(), co0.equals(coState()) && has(e2, "gecersiz") ? "OK" : "FARK");
                closeTop("x");
                closeAll();
                fn("E5", "X ile kapatma (hatali alanlar)", "kayit yapilmaz, ekran hata vermez", "acik=" + ovCount() + " govde=" + ReproKit.abbreviate(body(), 120), coState(), co0.equals(coState()) && ovCount() == 0 ? "OK" : "FARK");
            });
            sub(ay, "E6 ulke/il/ilce", () -> {
                Assert.assertTrue(openEdit(), "Duzenle acilmadi");
                String ilOps = optionsOf("il");
                String ilceOps0 = optionsOf("ilce");
                boolean pk = pickInOv("il", "ankara");
                String ilceOps1 = optionsOf("ilce");
                snap("6310_yeni_il_degisti");
                fn("E6", "Il degisimi", "Il degisince Ilce temizlenir, liste yeni ile gore yenilenir", "il secenek sayisi=" + ilOps.split(" ; ").length + " | ankara secildi=" + pk + " | alanlar=" + fields() + " | ilce once=" + ReproKit.abbreviate(ilceOps0, 80) + " | sonra=" + ReproKit.abbreviate(ilceOps1, 80), coState(), pk && !ilceOps0.equals(ilceOps1) ? "OK" : "FARK");
                boolean pu = pickInOv("ulke", "almanya");
                ReproKit.sleep(1200);
                String lb = Ls(OV_LABELS);
                setField("adres", "");
                clickOvBtn("guncelle");
                ReproKit.sleep(1800);
                String e3 = Ls(OV_ERRS);
                snap("6310_yeni_ulke_yabanci");
                fn("E7", "Ulke Almanya", "Il ve Ilce gizlenir; Adres zorunlu olur", "secildi=" + pu + " etiketler=" + lb + " uyarilar=" + e3, coState(), pu && !has(lb, "ilce") && has(e3, "zorunlu") && co0.equals(coState()) ? "OK" : "FARK");
                clickOvBtn("iptal");
                waitOvBelow(1, 8);
                closeAll();
                fn("E8", "Iptal", "kayit yapilmaz", "acik=" + ovCount(), coState(), co0.equals(coState()) ? "OK" : "FARK");
            });
            sub(ay, "E9 esc", () -> {
                Assert.assertTrue(openEdit(), "Duzenle acilmadi");
                setField("adres", "ESC denemesi");
                String r = closeTop("esc");
                closeAll();
                fn("E9", "ESC", "kapanir (ya da acik kalir), kayit yapilmaz", r, coState(), co0.equals(coState()) ? "OK" : "FARK");
            });
            sub(ay, "E10 kaydet", () -> {
                Assert.assertTrue(openEdit(), "Duzenle acilmadi");
                String nv = setField("adres", "QA6310 test adresi");
                int n = ovCount();
                clickOvBtn("guncelle");
                String toast = kit.pollToast("guncellendi", 12);
                boolean closed = waitOvBelow(n, 12);
                ReproKit.sleep(2000);
                String co1 = coState();
                boolean scr = has(body(), "QA6310 test adresi");
                snap("6310_yeni_guncelle_sonrasi");
                fn("E10", "Gecerli bilgi + Guncelle", "basari bildirimi; dialog kapanir; ekran yenilenir; DB adres degisir", "yazilan=" + nv + " toast=" + toast + " kapandi=" + closed + " ekranda yeni adres=" + scr, co1, closed && scr && co1.contains("adres=QA6310 test adresi") ? "OK" : "FARK");
                String ua = uaSince();
                fn("E11", "Islem kaydi", "useractions 'Ticari Isletme Bilgileri basariyla guncellendi'", ReproKit.abbreviate(ua, 900), "-", has(ua, "basariyla guncellendi") ? "OK" : "GOZLEM");
                Assert.assertTrue(openEdit(), "Duzenle acilmadi (geri alma)");
                String orig = companySnap.get("address") == null ? "" : String.valueOf(companySnap.get("address"));
                setField("adres", orig);
                clickOvBtn("guncelle");
                kit.pollToast("guncellendi", 12);
                waitOvBelow(n, 12);
                ReproKit.sleep(1500);
                fn("E12", "Arayuzden geri alma", "adres baslangic degerine ('" + orig + "')", "acik=" + ovCount(), coState(), coState().equals(co0) ? "OK" : "GOZLEM");
                closeAll();
            });
            evid("g17_6310_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    private static final String PAGE_FREEZE_DIS = "var bs=Array.from(document.querySelectorAll('vaadin-button,button')).filter(function(e){return !e.closest('vaadin-dialog-overlay')&&fold(e.textContent)==='hesabi dondur';});return bs.length?String(bs[0].disabled||bs[0].hasAttribute('disabled')):'YOK';";

    private void freezeClose(String how) {
        if (ovCount() == 0) {
            freezeOpen();
        }
        int n = ovCount();
        String r;
        if (how.equals("vazgec")) {
            clickOvBtn("vazgec");
            r = "vazgec" + (waitOvBelow(n, 10) ? ": kapandi" : ": KAPANMADI");
        } else if (how.equals("x")) {
            kit.clickElementFrom(OV_X2);
            r = "x" + (waitOvBelow(n, 10) ? ": kapandi" : ": KAPANMADI");
        } else {
            r = closeTop("esc");
        }
        ReproKit.sleep(800);
        String pageDis = String.valueOf(kit.js(PAGE_FREEZE_DIS));
        String s = dbn("SELECT state FROM company WHERE id=998");
        fn("D3", "Kapatma: " + how, "pencere kapanir; hesap dondurulmaz; sayfa butonu yeniden tiklanabilir", r + " | sayfa butonu pasif=" + pageDis, "state=" + s, !r.contains("KAPANMADI") && "ACTIVE".equals(s) && "false".equals(pageDis) ? "OK" : "FARK");
        closeAll();
    }

    @When("[S134G17] 6291 hesabi dondur dialogu")
    public void yeni6291() throws Exception {
        st("#6291 YENI: Sirket Bilgileri > Hesabi Dondur (CompanyFreezeDialogV2) + dondur + geri al", false, () -> {
            ay.setLength(0);
            menuCur = "";
            closeAll();
            Assert.assertTrue(openMenu("sirket bilgileri"), "Yeni kabukta Sirket Bilgileri menusu yok");
            ReproKit.sleep(2500);
            waitIdle(30);
            String st0 = dbn("SELECT state FROM company WHERE id=998");
            sub(ay, "D1 acilis", () -> {
                Assert.assertEquals(freezeOpen(), "acildi", "Hesabi Dondur dialogu acilmadi");
                snap("6291_yeni");
                dlgEvid("6291_yeni_dom.txt");
                String pd = String.valueOf(kit.js(OV + "if(!o)return '';var p=o.querySelector('[class*=popup-dialog]');return p?Array.from(new Set(Array.from(o.querySelectorAll('[class*=popup-dialog]')).map(function(e){return e.getAttribute('class');}))).slice(0,12).join(' | '):'POPUP SINIFI YOK';"));
                String b = btns();
                String tx = ovText();
                fn("D1", "Hesabi Dondur acilis", "PopupDialog (DANGER): baslik 'Hesabi Dondur'; '<firma> ticari isletmesinin hesabini dondurmak istiyorsunuz.'; aciklama; ortada '<firma> ... istiyor musunuz?'; Vazgec + Hesabi Dondur; 500px",
                        "metin=" + ReproKit.abbreviate(tx, 500) + " | butonlar=" + b + " | stil=" + Ls(OV_STYLE) + " | popup siniflari=" + ReproKit.abbreviate(pd, 400), "state=" + st0,
                        has(tx, "test otomasyon sadece tedarikci ticari isletmesinin hesabini dondurmak istiyorsunuz") && has(tx, "istiyor musunuz") && has(b, "vazgec") && has(b, "hesabi dondur") ? "OK" : "FARK");
                String pageDis = String.valueOf(kit.js(PAGE_FREEZE_DIS));
                fn("D1b", "Acikken sayfa butonu", "Hesabi Dondur sayfa butonu pasif", "pasif=" + pageDis, "-", "true".equals(pageDis) ? "OK" : "GOZLEM");
            });
            sub(ay, "D2 disari tik", () -> {
                if (ovCount() == 0) {
                    freezeOpen();
                }
                int n = ovCount();
                new org.openqa.selenium.interactions.Actions(d()).moveToLocation(15, 540).click().perform();
                ReproKit.sleep(1500);
                fn("D2", "Pencere disina tiklama", "kapanmaz (setCloseOnOutsideClick(false))", "acik=" + ovCount() + " (once " + n + ")", "-", ovCount() == n ? "OK" : "FARK");
            });
            sub(ay, "D3 vazgec", () -> freezeClose("vazgec"));
            sub(ay, "D3 esc", () -> freezeClose("esc"));
            sub(ay, "D3 x", () -> freezeClose("x"));
            sub(ay, "D4 dondur", () -> {
                Assert.assertEquals(freezeOpen(), "acildi", "Dialog acilmadi (dondur)");
                companyTouched = true;
                String u0 = d().getCurrentUrl();
                snap("6291_yeni_dondur_oncesi");
                clickOvBtn("hesabi dondur");
                ReproKit.sleep(6000);
                String u1 = d().getCurrentUrl();
                String s1 = dbn("SELECT state FROM company WHERE id=998");
                snap("6291_yeni_dondur_sonrasi");
                String ua = uaSince();
                evid("6291_yeni_dondur_sonrasi.txt", "URL once=" + u0 + NL + "URL sonra=" + u1 + NL + "state=" + s1 + NL + "useractions=" + ua + NL + "GOVDE=" + ReproKit.abbreviate(body(), 600));
                fn("D4", "Hesabi Dondur (onay)", "company.state=FROZEN; firma kullanici oturumlari kapatilir; uygulama adresine yonlendirir; useractions 'Hesap basariyla donduruldu. Ticari Isletme ID: 998'",
                        "url once=" + u0 + " sonra=" + u1 + " | ekran=" + ReproKit.abbreviate(body(), 160), "state=" + s1 + " | ua=" + ReproKit.abbreviate(ua, 500), "FROZEN".equals(s1) && has(ua, "donduruldu") ? "OK" : "FARK");
            });
            sub(ay, "D5 geri alma", () -> {
                String rb = companyRollback();
                String s2 = dbn("SELECT state FROM company WHERE id=998");
                fn("D5", "Geri alma", "company 998 state baslangic (" + st0 + "); diger kolonlar baslangicla ayni", rb, "state=" + s2 + " | " + coState(), st0.equals(s2) ? "OK" : "FARK");
                switchFirmRetry(true);
                menuCur = "";
                boolean ok = openMenu("sirket bilgileri");
                ReproKit.sleep(2500);
                waitIdle(30);
                snap("6291_yeni_geri_alma_sonrasi");
                fn("D6", "Geri alma sonrasi firma girisi", "firma 998'e yeniden gecilir, Sirket Bilgileri acilir", "menu=" + ok + " ekran=" + ReproKit.abbreviate(body(), 200), "-", ok && has(body(), "test otomasyon sadece tedarikci") ? "OK" : "FARK");
            });
            evid("g17_6291_yeni_fonksiyonlari.txt", ay.toString());
        });
    }

    @When("[S134G17] FinBind yetkisi geri alinir")
    public void finbindOff() throws Exception {
        st("GERI AL: rol 2 yetkileri baslangica", true, () -> {
            String r = privRollback();
            String p = privs();
            g17.append("Yetki geri alma: ").append(r).append(NL).append("rol 2 yetkileri sonra=").append(p).append(" ayni=").append(p.equals(privs0)).append(NL);
            evid("g17_on_durum.txt", g17.toString());
            kit.check("kurulum", "Rol 2 yetkileri baslangicla ayni", p.equals(privs0), p);
        });
    }

    @When("[S134G17] NEW_SHELL_USER_TYPES baslangic degerine geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES baslangic degerine", true, () -> {
            restoreShell();
            kit.check("kurulum", "Geri alma DB = baslangic", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' baslangic='" + prevShellVal + "'");
        });
    }

    @Then("[S134G17] DB read-back ve degerlendirme")
    public void degerlendir() throws Exception {
        String cr = companyRollback();
        String df = companySnap == null ? "-" : diffRow("company", COMPANY_ID, companySnap);
        g17.append("SON: NEW_SHELL=").append(shellDb()).append(" | company fark=").append(df).append(" | ").append(cr).append(" | rol2 ayni=").append(privs().equals(privs0)).append(NL)
                .append("company 998 son: ").append(coState()).append(NL).append("useractions (kosum): ").append(uaSince()).append(NL);
        evid("g17_on_durum.txt", g17.toString());
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "' baslangic='" + prevShellVal + "' company fark=" + df);
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
    }
}
