package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import com.faturalab.automation.pages.AdminPanelPage;

/**
 * Sprint 134 QA Grup 4: Tedarikci (company 55) Ana Sayfa ekranlari yeni kabuk kaniti.
 * Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile MUTLAKA bosa dondurulur.
 */
public class ReproS134V2CompanyG4StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup4");
    private static final String JS_DOM = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "function A(e){return '<'+e.localName+' theme=\"'+(e.getAttribute('theme')||'')+'\" class=\"'+(e.getAttribute('class')||'')+'\">'+T(e).substring(0,60);}"
            + "var o={};var n=document.querySelector('.dsn-navbar');"
            + "o.navbarTitle=n&&n.querySelector('.dsn-navbar__title')?T(n.querySelector('.dsn-navbar__title')):'';"
            + "o.navbarText=n?T(n).substring(0,600):'';"
            + "o.tabs=n?Array.from(n.querySelectorAll('.dsn-tabbar__item')).filter(vis).map(function(e){return T(e)+(e.classList.contains('dsn-tabbar__item--selected')?'(SECILI)':'');}):[];"
            + "var cr=n?n.querySelector('.dsn-navbar__cards-row'):null;"
            + "o.summaryCards=cr?Array.from(cr.children).filter(vis).map(function(e){return T(e);}):[];"
            + "o.navbarButtons=n?Array.from(n.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn')).filter(vis).map(A):[];"
            + "o.searchRowButtons=n?Array.from(n.querySelectorAll('.dsn-navbar__search-row *')).filter(vis).filter(function(e){return /button|btn/i.test(e.localName+e.className);}).map(A):[];"
            + "o.fields=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-combo-box,vaadin-select,vaadin-date-picker,vaadin-multi-select-combo-box,vaadin-big-decimal-field,vaadin-number-field')).filter(vis).filter(function(e){return !e.closest('vaadin-grid');})"
            + ".map(function(e){return e.localName+' label=\"'+(e.label||'')+'\" placeholder=\"'+(e.placeholder||'')+'\"';});"
            + "o.h1h2=Array.from(document.querySelectorAll('h1,h2,h3')).filter(vis).slice(0,8).map(function(e){return e.localName+': '+T(e).substring(0,80);});"
            + "o.filterChips=Array.from(document.querySelectorAll('vaadin-chip,[class*=\"chip\"],[class*=\"filter-tag\"],[class*=\"badge\"]')).filter(vis).slice(0,15).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,60);});"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "o.gridCount=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"
            + "if(g){"
            + "o.gridHeaders=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,20).map(T).filter(function(x){return x.length;});"
            + "o.gridSize=g.size!==undefined?g.size:null;o.gridPageSize=g.pageSize;"
            + "o.gridButtons=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).slice(0,8).map(A);"
            + "var rb=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return Array.from(c.querySelectorAll('vaadin-button,button,vaadin-icon-button,a')).filter(vis);}).filter(function(a){return a.length;});"
            + "o.rowActionCells=rb.length;o.rowActionButtonTotal=rb.reduce(function(s,a){return s+a.length;},0);o.rowActionFirstCell=rb.length?rb[0].map(A):[];"
            + "o.firstRowsText=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,50).map(T).filter(function(x){return x.length;}).join(' | ').substring(0,800);}"
            + "o.pagination=Array.from(document.querySelectorAll('[class*=\"paginat\"],[class*=\"pager\"],[class*=\"paging\"],vaadin-pagination')).filter(vis).slice(0,6).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,150);});"
            + "var pt=document.body.innerText.match(/(Sayfa[^\\n]{0,40})|(Toplam[^\\n]{0,40})|(\\d+\\s*-\\s*\\d+\\s*\\/\\s*\\d+[^\\n]{0,30})/gi);o.paginationTextMatches=pt?pt.slice(0,6):[];"
            + "o.allVisibleButtons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).slice(0,40).map(A);"
            + "o.bodyText=(document.body.innerText||'').replace(/\\s+/g,' ').substring(0,3000);"
            + "return JSON.stringify(o,null,1);";

    private static final String ITEMS_JS = "return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');";
    private static final String PICK_JS = "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){var t=fold(e.textContent);return t==='company'||t==='tedarikci'||t==='ticari isletme';});";

    private boolean rolledBack;
    private String prevShellVal = "";

    @Before(value = "@repro-s134-v2-company-g4", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g4.md"));
        kit.prepare("s134-v2-company-g4 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
    }

    @After(value = "@repro-s134-v2-company-g4", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack) {
                kit.progress("@After: geri alma calisiyor");
                doRollback();
            }
        } catch (Throwable t) {
            kit.progress("@After GERI ALMA HATASI: " + t);
        }
    }

    private void st(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = String.valueOf(++seq);
        kit.noFinalShot = true;
        kit.progress("ADIM " + sid + " basladi: " + title);
        kit.runStep(sid, title, critical, body);
        kit.progress("ADIM " + sid + " bitti");
    }

    private void snap(String name) throws IOException {
        File src = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
    }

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

    @When("[S134G4] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G4] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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
        kit.note("Koşum/okunan DB degeri (on=" + on + ")='" + shellDb() + "'");
    }

    private static final String COL_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return JSON.stringify({grid:null});"
            + "var sr=g.shadowRoot;function cellsOf(tr){return Array.from(tr.querySelectorAll('td,th')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return {td:td,c:c};});}"
            + "var heads=Array.from(sr.querySelectorAll('thead tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;}).map(cellsOf);"
            + "var rows=Array.from(sr.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;}).map(cellsOf);"
            + "var n=Math.max.apply(null,[0].concat(heads.map(function(h){return h.length;})).concat(rows.map(function(r){return r.length;})));"
            + "var out={rowCount:rows.length,gridSize:g.size,columns:[],rowButtons:[]};"
            + "for(var j=0;j<n;j++){var ht=heads.map(function(h){return h[j]&&h[j].c?T(h[j].c):'';}).filter(function(x){return x.length;}).join(' / ');"
            + "var w=0;var tdw=null;for(var k=0;k<heads.length&&!tdw;k++){if(heads[k][j])tdw=heads[k][j].td;}if(!tdw&&rows[0]&&rows[0][j])tdw=rows[0][j].td;if(tdw)w=Math.round(tdw.getBoundingClientRect().width*10)/10;"
            + "var col={idx:j,header:ht,widthPx:w,cells:[],clippedCount:0};"
            + "rows.slice(0,10).forEach(function(r,i){var c=r[j]&&r[j].c;if(!c)return;var els=[c].concat(Array.from(c.querySelectorAll('*')));"
            + "var clipped=els.some(function(e){return e.clientWidth>0&&e.scrollWidth>e.clientWidth+1;});"
            + "var inner=c.firstElementChild||c;var cs=getComputedStyle(inner);var tt=els.map(function(e){return e.getAttribute&&e.getAttribute('title');}).filter(function(x){return x;})[0]||'';"
            + "if(clipped)col.clippedCount++;"
            + "col.cells.push({row:i,text:T(c).substring(0,40),cellSW:c.scrollWidth,cellCW:c.clientWidth,innerSW:inner.scrollWidth,innerCW:inner.clientWidth,clipped:clipped,textOverflow:cs.textOverflow,whiteSpace:cs.whiteSpace,title:tt});"
            + "var bs=Array.from(c.querySelectorAll('vaadin-button,button,a,vaadin-icon-button,[class*=\"btn\"],[class*=\"button\"]')).filter(vis);"
            + "bs.forEach(function(b){var s=getComputedStyle(b);out.rowButtons.push({row:i,col:j,tag:b.localName,text:T(b).substring(0,30),theme:b.getAttribute('theme')||'',cls:(b.getAttribute('class')||'').substring(0,80),bg:s.backgroundColor,color:s.color,border:s.border,radius:s.borderRadius,w:Math.round(b.getBoundingClientRect().width),h:Math.round(b.getBoundingClientRect().height)});});});"
            + "out.columns.push(col);}"
            + "return JSON.stringify(out,null,1);";

    private static final String SIDEBAR_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).filter(function(e){return e.children.length===0||/item$/.test((e.className||'').split(' ')[0]);})"
            + ".map(function(e){return (e.className||'').split(' ')[0].replace('dasein-sidebar-menu-','')+':'+T(e).substring(0,40);}).join(' | ');";


    private static final String[][] FIRMS = {
        {"bcd", "BCD Log", "bcd logistics"},
        {"cde", "CDE Con", "cde construction"}};
    /** Kullanicilar grid'inde satir (kolon metinleri + GIT) dokumu. */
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

    private String curFirm = "";

    @When("[S134G4] {string} firmasina gecilir")
    public void firmaGec(String key) throws Exception {
        st("Firma gecisi: " + key, true, () -> {
            String[] f = null;
            for (String[] x : FIRMS) {
                if (x[0].equals(key)) {
                    f = x;
                }
            }
            Assert.assertNotNull(f, "Bilinmeyen firma anahtari: " + key);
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
            // kolon filtre ikonu (Ticari Isletme)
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
                kit.note("Filtre deneme " + tr + ": " + chk + " | inputValue=" + kit.js("var i=document.querySelector('vaadin-dialog-overlay.table-filter-dialog input[type=text], vaadin-dialog-overlay.table-filter-dialog input:not([type])');return i?i.value:null;"));
                ReproKit.sleep(1500);
            }
            kit.note("Firma filtre secimi: " + chk);
            Assert.assertTrue(String.valueOf(chk).startsWith("OK"), "Firma filtrede bulunamadi: " + chk);
            waitIdle(10);
            kit.js("var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var b=Array.from(dlg.querySelectorAll('vaadin-button,button')).filter(function(x){return (x.textContent||'').trim()==='Tamam';})[0];if(b)b.click();return !!b;");
            waitIdle(15);
            ReproKit.sleep(2000);
            String rows = String.valueOf(kit.js(ROWS_JS));
            kit.note("Kullanicilar satirlari (filtre sonrasi): " + rows);
            // ACTIVE satir: AKTIF/ACTIVE iceren, PASIF/PASSIVE icermeyen; yoksa ilk GIT'li satir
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
            boolean nw = waitFor("return !!document.querySelector('.dasein-sidebar')||!!document.querySelector('.dsn-navbar');", 30);
            curFirm = key;
            kit.note("Firma=" + key + " isNewShell=" + isNewShell());
            kit.note("Sidebar kullanici/kok: " + kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').match(/Kullanıcı[^|]{0,140}/)+'';"));
            Assert.assertTrue(nw && isNewShell(), "Yeni kabuk gelmedi");
        });
    }

    private boolean sidebarHas(String fold) {
        return Boolean.TRUE.equals(kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).some(function(e){return fold(e.innerText||e.textContent)===t;});", fold));
    }

    /** Menuyu bul: gorunur degilse ust seviye ogeleri sirayla acarak ara. */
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

    private void snapFull(String name) throws IOException {
        Object extra = kit.js("var m=0;Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.clientHeight>200&&e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){m=Math.max(m,e.scrollHeight-e.clientHeight);}}});"
                + "m=Math.max(m,document.documentElement.scrollHeight-document.documentElement.clientHeight);return m;");
        int add = extra instanceof Number ? Math.min(((Number) extra).intValue(), 2600) : 0;
        kit.note("snapFull " + name + " ek yukseklik=" + add);
        if (add > 20) {
            d().manage().window().setSize(new Dimension(1920, 1080 + add + 40));
            ReproKit.sleep(1800);
            waitIdle(10);
        }
        snap(name);
        if (add > 20) {
            d().manage().window().setSize(new Dimension(1920, 1080));
            ReproKit.sleep(800);
        }
    }

    private static final Path K_OUT = Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_6346_kanit_20261202");

    private static final String TAB_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var n=document.querySelector('.dsn-navbar');var o={};var bar=n?n.querySelector('.dsn-tabbar'):document.querySelector('.dsn-tabbar');"
            + "if(!bar)bar=document.querySelector('.dsn-tabbar');"
            + "o.tabbarFound=!!bar;var items=Array.from(document.querySelectorAll('.dsn-tabbar__item')).filter(vis);"
            + "o.tabs=items.map(function(e){var s=getComputedStyle(e);var r=e.getBoundingClientRect();return {text:T(e),selected:e.classList.contains('dsn-tabbar__item--selected'),cls:e.getAttribute('class'),bg:s.backgroundColor,color:s.color,radius:s.borderRadius,border:s.border,rect:[Math.round(r.left),Math.round(r.top),Math.round(r.width),Math.round(r.height)]};});"
            + "if(bar){var br=bar.getBoundingClientRect();var bs=getComputedStyle(bar);o.tabbar={cls:bar.getAttribute('class'),rect:[Math.round(br.left),Math.round(br.top),Math.round(br.width),Math.round(br.height)],bg:bs.backgroundColor,radius:bs.borderRadius,parentCls:bar.parentElement?bar.parentElement.getAttribute('class'):'',insideNavbar:!!(n&&n.contains(bar))};}"
            + "var t=n?n.querySelector('.dsn-navbar__title'):null;o.title=t?T(t):'';if(t){var tr=t.getBoundingClientRect();o.titleRect=[Math.round(tr.left),Math.round(tr.top),Math.round(tr.width),Math.round(tr.height)];}"
            + "if(n){var nr=n.getBoundingClientRect();o.navbarRect=[Math.round(nr.left),Math.round(nr.top),Math.round(nr.width),Math.round(nr.height)];o.navbarCls=n.getAttribute('class');}"
            + "if(bar&&t){o.tabbarBelowTitle=bar.getBoundingClientRect().top>=t.getBoundingClientRect().bottom-1;}"
            + "return JSON.stringify(o,null,1);";

    private static final String BTN_JS = "var rb=[];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return JSON.stringify(rb);"
            + "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var bs=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button,vaadin-grid-cell-content vaadin-icon-button')).filter(vis);"
            + "bs.forEach(function(b){var s=getComputedStyle(b);rb.push({text:T(b),tag:b.localName,cls:b.getAttribute('class')||'',theme:b.getAttribute('theme')||'',bg:s.backgroundColor,color:s.color,border:s.border,radius:s.borderRadius,hasIcon:!!b.querySelector('vaadin-icon,svg,iron-icon,[slot=\"prefix\"],[slot=\"suffix\"]'),disabled:b.hasAttribute('disabled'),w:Math.round(b.getBoundingClientRect().width),h:Math.round(b.getBoundingClientRect().height)});});"
            + "return JSON.stringify(rb,null,1);";

    private static final String HDR_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var o={};if(!g)return JSON.stringify({grid:null});"
            + "o.sorters=Array.from(g.querySelectorAll('vaadin-grid-sorter')).filter(vis).map(function(s){return T(s)+'('+(s.direction||'yok')+')';});"
            + "o.filterHeaders=Array.from(g.querySelectorAll('.filter-header-cell')).filter(vis).map(function(h){var te=h.querySelector('span.filter-text');return (te?T(te):T(h))+' filterIcon='+!!h.querySelector('span.filter-icon')+' sortIcon='+!!h.querySelector('vaadin-grid-sorter,[class*=\"sort\"]');});"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});o.rowCount=rows.length;o.gridSize=g.size;"
            + "o.rows=rows.slice(0,10).map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;if(!c)return '';var bs=Array.from(c.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return '['+T(b)+']';}).join('');return T(c)+(bs?' '+bs:'');}).join(' | ');});"
            + "o.pagination=Array.from(document.querySelectorAll('div.dsn-pagination,[class*=\"paginat\"],vaadin-pagination')).filter(vis).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,150);});"
            + "o.onayBekliyor=rows.map(function(r,i){return /onay bekliyor/i.test(T(r))?i+': '+T(r).substring(0,200):null;}).filter(function(x){return x;});"
            + "o.beklenmeyenHata=/beklenmeyen hata/i.test(document.body.innerText||'')||Array.from(document.querySelectorAll('vaadin-notification-card')).map(T).join(' ');"
            + "return JSON.stringify(o,null,1);";

    private static final String CLICK_TAB_JS = "var t=arguments[0];var it=Array.from(document.querySelectorAll('.dsn-tabbar__item')).filter(vis).filter(function(e){return fold(e.textContent)===t;});return it.length?it[0]:null;";
    private static final String GRIDBTN_JS = "var t=arguments[0];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).filter(function(e){return fold(e.textContent)===t;})[0];if(!b)return null;b.scrollIntoView({block:'center'});return b;";
    private static final String HDR_CLICK_JS = "var t=arguments[0];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var s=Array.from(g.querySelectorAll('vaadin-grid-sorter')).filter(vis).filter(function(e){return fold(e.textContent)===t;})[0];if(s)return s;"
            + "var h=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(e){return fold(e.textContent)===t;})[0];return h||null;";
    private static final String CLOSER_JS = OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button,[class*=\"close\"]')).filter(vis);"
            + "for(var b of bs){var t=fold(b.textContent);var l=fold(b.getAttribute('aria-label')||'');if(t==='iptal'||t==='vazgec'||t==='kapat'||t==='hayir'||l.indexOf('kapat')>=0||l.indexOf('close')>=0||String(b.className).indexOf('close')>=0)return b;}return null;";

    private void closeDialog() {
        boolean closed = kit.clickElementFrom(CLOSER_JS);
        if (!closed) {
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
        }
        ReproKit.sleep(1500);
    }

    private boolean overlayOpen() {
        return Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
    }

    private void gotoTab(String tabFold) {
        if (tabFold.isEmpty()) {
            return;
        }
        Object sel = kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('.dsn-tabbar__item--selected')).filter(vis).some(function(e){return fold(e.textContent)===t;});", tabFold);
        if (Boolean.TRUE.equals(sel)) {
            kit.note("Sekme zaten secili: " + tabFold);
            ReproKit.sleep(1000);
            return;
        }
        String selJs = "var t=arguments[0];return Array.from(document.querySelectorAll('.dsn-tabbar__item--selected')).some(function(e){return fold(e.textContent)===t;});";
        boolean ok = false;
        for (int a = 0; a < 4 && !ok; a++) {
            Object info = kit.js("var t=arguments[0];var it=Array.from(document.querySelectorAll('.dsn-tabbar__item')).filter(function(e){return fold(e.textContent)===t;})[0];if(!it)return 'YOK: '+Array.from(document.querySelectorAll('.dsn-tabbar__item')).map(function(e){return e.textContent;}).join('|');it.scrollIntoView({block:'center'});it.click();return 'tiklandi';", tabFold);
            kit.note("Sekme tik denemesi " + a + " (" + tabFold + "): " + info);
            long end = System.currentTimeMillis() + 6000;
            while (System.currentTimeMillis() < end && !ok) {
                ReproKit.sleep(500);
                ok = Boolean.TRUE.equals(kit.js(selJs, tabFold));
            }
        }
        Assert.assertTrue(ok, "Sekme secilemedi: " + tabFold);
        ReproKit.sleep(2000);
        waitIdle(30);
        waitGridData(20);
        ReproKit.sleep(1000);
    }

    private String menuCur = "";

    @When("[S134G4] ekran alinir {string} sekme {string} {string}")
    public void ekran(String menu, String tab, String file) throws Exception {
        st("Ekran: " + menu + " / " + tab + " -> " + file, false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            if (!menu.equals(menuCur)) {
                Assert.assertTrue(openMenu(menu), "Menu bulunamadi/tiklanamadi: " + menu);
                menuCur = menu;
                ReproKit.sleep(2500);
                waitIdle(40);
                waitGridData(30);
                ReproKit.sleep(1000);
            }
            gotoTab(tab);
            snapFull(file);
            String dom = String.valueOf(kit.js(JS_DOM));
            String cols = String.valueOf(kit.js(COL_JS));
            String nl = System.lineSeparator();
            kit.writeText(OUT.resolve(file + "_dom.txt"), "MENU=" + menu + " SEKME=" + tab + nl + "URL=" + d().getCurrentUrl()
                    + nl + "FIRMA=" + curFirm + nl
                    + "=== SEKME CUBUGU OLCUMLERI ===" + nl + kit.js(TAB_JS)
                    + nl + "=== SATIR BUTONLARI ===" + nl + kit.js(BTN_JS)
                    + nl + "=== BASLIK / SATIR / SAYFALAMA ===" + nl + kit.js(HDR_JS)
                    + nl + "=== DOM ===" + nl + dom
                    + nl + "=== KOLON OLCUMLERI ===" + nl + cols);
            kit.note("DOM[" + menu + "/" + tab + "] yazildi");
        });
    }

    private String hdrState() {
        return String.valueOf(kit.js(HDR_JS));
    }

    private static String rowsOf(String json) {
        int i = json.indexOf("\"rows\"");
        int j = json.indexOf("\"pagination\"");
        return i >= 0 && j > i ? json.substring(i, j) : json;
    }

    private void snap0(String name) throws IOException {
        File src = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), K_OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
    }

    private void confirmFlow(StringBuilder o, String btn, String shot) throws IOException {
        Object b = kit.js(GRIDBTN_JS, btn);
        o.append(btn).append(" butonu var mi=").append(b instanceof WebElement).append('\n');
        if (!(b instanceof WebElement)) {
            o.append("satir butonlari: ").append(kit.js(BTN_JS)).append('\n');
            return;
        }
        kit.clickElementFromPolled(10, GRIDBTN_JS, btn);
        boolean dlg = waitFor(OV + "return !!o;", 15);
        ReproKit.sleep(1500);
        snap0(shot);
        o.append("onay acildi=").append(dlg).append('\n').append("onay metni=").append(overlayText()).append('\n');
        o.append("hayir tiklandi: ").append(confirmClick("hayir")).append('\n');
        ReproKit.sleep(1500);
        if (overlayOpen()) {
            closeDialog();
        }
        waitIdle(15);
        o.append("onay kapandi mi=").append(!overlayOpen()).append('\n');
    }

    @When("[S134G4] kullanicilar ayrinti kaniti")
    public void kullanicilarAyrinti() throws Exception {
        st("Kullanicilar #6346 ayrinti: K1..K6", false, () -> {
            Files.createDirectories(K_OUT);
            d().manage().window().setSize(new Dimension(1920, 1080));
            if (!"kullanicilar".equals(menuCur)) {
                Assert.assertTrue(openMenu("kullanicilar"), "Kullanicilar menusu yok");
                menuCur = "kullanicilar";
                ReproKit.sleep(2500);
                waitIdle(40);
                waitGridData(30);
            }
            gotoTab("aktif");
            StringBuilder o = new StringBuilder();
            o.append("=== K1 SIRALAMA ===\nacilis: ").append(hdrState()).append('\n');
            boolean c1 = kit.clickElementFromPolled(10, HDR_CLICK_JS, "adi soyadi");
            ReproKit.sleep(1800);
            waitIdle(15);
            o.append("Adi Soyadi baslik tiklandi=").append(c1).append(" -> 1. tik: ").append(hdrState()).append('\n');
            boolean c2 = kit.clickElementFromPolled(10, HDR_CLICK_JS, "adi soyadi");
            ReproKit.sleep(1800);
            waitIdle(15);
            snap0("6346_k1_ad_azalan");
            o.append("2. tik=").append(c2).append(": ").append(hdrState()).append('\n');
            kit.clickElementFromPolled(10, HDR_CLICK_JS, "adi soyadi");
            ReproKit.sleep(1500);
            waitIdle(15);
            o.append("3. tik (eski hal?): ").append(hdrState()).append('\n');
            for (String col : new String[]{"e-posta", "olusturma tarihi"}) {
                Object s = kit.js(HDR_CLICK_JS, col);
                Object sorter = kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('vaadin-grid-sorter')).filter(vis).some(function(e){return fold(e.textContent)===t;});", col);
                o.append("kolon '").append(col).append("' baslik var mi=").append(s instanceof WebElement).append(" | vaadin-grid-sorter var mi=").append(sorter).append('\n');
            }
            o.append("=== K2 DUZENLE ===\n");
            Object eb = kit.js(GRIDBTN_JS, "duzenle");
            o.append("Duzenle butonu var mi=").append(eb instanceof WebElement).append('\n');
            if (eb instanceof WebElement) {
                kit.clickElementFromPolled(10, GRIDBTN_JS, "duzenle");
                boolean dlg = waitFor(OV + "return !!o;", 15);
                ReproKit.sleep(2000);
                waitIdle(15);
                snap0("6346_k2_duzenle_pencere");
                o.append("pencere acildi=").append(dlg).append("\npencere metni=").append(overlayText()).append('\n');
                o.append("alanlar=").append(kit.js(OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-text-field,vaadin-email-field,vaadin-combo-box,vaadin-select,vaadin-multi-select-combo-box,vaadin-checkbox,vaadin-radio-group,vaadin-password-field')).filter(vis).map(function(e){return e.localName+' label=\"'+(e.label||'')+'\" value=\"'+(e.value||'')+'\"';}).join(' ; ');")).append('\n');
                o.append("butonlar=").append(kit.js(OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return '['+(b.textContent||'').trim()+'] theme='+(b.getAttribute('theme')||'')+' bg='+getComputedStyle(b).backgroundColor;}).join(' ; ');")).append('\n');
                closeDialog();
                if (overlayOpen()) {
                    new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                    ReproKit.sleep(1000);
                }
                o.append("kaydetmeden kapatildi, pencere acik mi=").append(overlayOpen()).append('\n');
            }
            o.append("=== K3 SIL ===\n");
            confirmFlow(o, "sil", "6346_k3_sil_onay");
            o.append("=== K5 ONAY BEKLIYOR (Aktif) ===\n").append(hdrState()).append('\n');
            gotoTab("pasif");
            String before = hdrState();
            o.append("=== K4 PASIF EKLE ===\nPasif acilis: ").append(before).append('\n');
            confirmFlow(o, "ekle", "6346_k4_ekle_onay");
            String after = hdrState();
            o.append("kapattiktan sonra secili sekme: ").append(kit.js(TAB_JS)).append("\nkapattiktan sonra: ").append(after)
                    .append("\nsatirlar ayni mi=").append(rowsOf(before).equals(rowsOf(after))).append('\n');
            o.append("=== K5 ONAY BEKLIYOR (Pasif) ===\n").append(after).append('\n');
            o.append("=== K6 SEKME GECISI ===\n");
            for (String t : new String[]{"pasif", "roller", "aktif"}) {
                gotoTab(t);
                o.append("-> ").append(t).append(": sekmeler=").append(kit.js(TAB_JS)).append('\n').append(hdrState()).append('\n');
            }
            o.append("=== UYARI ===\nbildirim kartlari: ").append(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(e){return e.textContent;}).join(' || ');")).append('\n');
            kit.writeText(K_OUT.resolve("6346_ayrinti_dom.txt"), o.toString());
            kit.note("6346 ayrinti yazildi");
        });
    }

    private static final Path S_OUT = Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_6351_kanit_20261202");
    private static final String SCROLL_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return 'grid yok';"
            + "var t=g.shadowRoot.querySelector('#table');var r=g.getBoundingClientRect();"
            + "return JSON.stringify({gridW:Math.round(r.width),gridH:Math.round(r.height),tableScrollW:t?t.scrollWidth:null,tableClientW:t?t.clientWidth:null,tableScrollH:t?t.scrollHeight:null,tableClientH:t?t.clientHeight:null,"
            + "viewport:[window.innerWidth,window.innerHeight],dpr:window.devicePixelRatio});";
    private static final String DL_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return 'grid yok';"
            + "var a=g.querySelector('vaadin-grid-cell-content a[download]');if(!a)return 'a[download] yok';"
            + "var x=new XMLHttpRequest();x.open('GET',a.href,false);x.send();"
            + "return JSON.stringify({href:a.getAttribute('href'),downloadAttr:a.getAttribute('download'),status:x.status,contentType:x.getResponseHeader('Content-Type'),contentDisposition:x.getResponseHeader('Content-Disposition'),bodyLen:(x.responseText||'').length});";
    private static final String SIGN_BTN_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('okudum')>=0;})[0];if(!b)return null;b.scrollIntoView({block:'center'});return b;";
    private static final String OV_BTNS_JS = OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){var s=getComputedStyle(b);return '['+(b.textContent||'').trim()+'] theme='+(b.getAttribute('theme')||'')+' class='+(b.getAttribute('class')||'')+' bg='+s.backgroundColor+' color='+s.color+' radius='+s.borderRadius;}).join(' ; ');";
    private static final String OV_SIZE_JS = OV + "if(!o)return '';var c=o.querySelector('[part=\"overlay\"]')||o;var cr=c.getBoundingClientRect();return JSON.stringify({w:Math.round(cr.width),h:Math.round(cr.height),cls:o.getAttribute('class'),theme:o.getAttribute('theme')});";
    private static final String SCROLL_RIGHT_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var t=g.shadowRoot.querySelector('#table');t.scrollLeft=arguments[0]?t.scrollWidth:0;return t.scrollLeft;";

    private void snap0s(String name) throws IOException {
        File src = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), S_OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
    }

    private void escapeClose() {
        new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
        ReproKit.sleep(1500);
        if (overlayOpen()) {
            closeDialog();
        }
    }

    @When("[S134G4] sozlesmeler ayrinti kaniti")
    public void sozlesmelerAyrinti() throws Exception {
        st("Sozlesmeler #6351 ayrinti: S1..S5", false, () -> {
            Files.createDirectories(S_OUT);
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu("sozlesmeler"), "Sozlesmeler menusu yok");
            menuCur = "sozlesmeler";
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            gotoTab("sozlesmeler");
            StringBuilder o = new StringBuilder();
            o.append("=== S1 IMZASIZ SATIR (Sozlesmeler sekmesi) ===\n").append(hdrState()).append('\n');
            o.append("satir butonlari: ").append(kit.js(BTN_JS)).append('\n');
            o.append("kaydirma/olcu: ").append(kit.js(SCROLL_JS)).append('\n');
            snap0s("6351_s1_imzasiz_sozlesmeler");
            kit.js(SCROLL_RIGHT_JS, true);
            ReproKit.sleep(1000);
            snap0s("6351_s1b_sagakaydirilmis");
            kit.js(SCROLL_RIGHT_JS, false);
            ReproKit.sleep(800);

            o.append("=== S2 GOZAT ===\n");
            Object gb = kit.js(GRIDBTN_JS, "gozat");
            o.append("Gozat butonu var mi=").append(gb instanceof WebElement).append('\n');
            if (gb instanceof WebElement) {
                kit.clickElementFromPolled(10, GRIDBTN_JS, "gozat");
                boolean dlg = waitFor(OV + "return !!o;", 20);
                ReproKit.sleep(2500);
                waitIdle(15);
                snap0s("6351_s2_gozat_pencere");
                o.append("pencere acildi=").append(dlg).append("\npencere metni=").append(overlayText()).append('\n');
                o.append("butonlar=").append(kit.js(OV_BTNS_JS)).append('\n');
                o.append("pencere olcu=").append(kit.js(OV_SIZE_JS)).append('\n');
                escapeClose();
                o.append("kapatildi, pencere acik mi=").append(overlayOpen()).append('\n');
            }

            o.append("=== S3 INDIR (indirme baglantisi okuma) ===\n").append(kit.js(DL_JS)).append('\n');

            o.append("=== S4 OKUDUM VE KABUL EDIYORUM (imzasiz satir) ===\n");
            Object sb = kit.js(SIGN_BTN_JS);
            o.append("kabul butonu var mi=").append(sb instanceof WebElement).append('\n');
            if (sb instanceof WebElement) {
                kit.clickElementFromPolled(10, SIGN_BTN_JS);
                boolean dlg = waitFor(OV + "return !!o;", 20);
                ReproKit.sleep(2500);
                waitIdle(15);
                snap0s("6351_s4_kabul_pencere");
                o.append("pencere acildi=").append(dlg).append("\npencere metni=").append(overlayText()).append('\n');
                o.append("butonlar=").append(kit.js(OV_BTNS_JS)).append('\n');
                o.append("pencere olcu=").append(kit.js(OV_SIZE_JS)).append('\n');
                escapeClose();
                waitIdle(15);
                o.append("imzalamadan kapatildi, pencere acik mi=").append(overlayOpen()).append('\n');
                o.append("kapatma sonrasi: ").append(rowsOf(hdrState())).append('\n');
            }

            o.append("=== S5 SOZLESME GECMISI ===\n");
            gotoTab("sozlesme gecmisi");
            o.append(hdrState()).append('\n').append("kaydirma/olcu: ").append(kit.js(SCROLL_JS)).append('\n');
            snap0s("6351_s5_gecmis");
            gotoTab("sozlesmeler");
            o.append("=== UYARI ===\nbildirim kartlari: ").append(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(e){return e.textContent;}).join(' || ');")).append('\n');
            kit.writeText(S_OUT.resolve("6351_ayrinti_dom.txt"), o.toString());
            kit.note("6351 ayrinti yazildi");
        });
    }

    @When("[S134G4] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "'");
        });
    }

    @Then("[S134G4] DB read-back ve degerlendirme")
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
