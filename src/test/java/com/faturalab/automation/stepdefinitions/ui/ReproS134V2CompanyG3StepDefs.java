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
 * Sprint 134 QA Grup 3: Tedarikci (company 998) Ana Sayfa ekranlari yeni kabuk kaniti.
 * Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile MUTLAKA bosa dondurulur.
 */
public class ReproS134V2CompanyG3StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup3");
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

    @Before(value = "@repro-s134-v2-company-g3", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g2.md"));
        kit.prepare("s134-v2-company-g3 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
    }

    @After(value = "@repro-s134-v2-company-g3", order = 50000)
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

    @When("[S134G3] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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
        {"def", "DEF Sa", "def saglik hizmetleri a.s."},
        {"vestel", "VESTEL T", "vestel ticaret a.s. istanbul sube"}};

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

    @When("[S134G3] {string} firmasina gecilir")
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

    @When("[S134G3] ekran alinir {string} {string}")
    public void ekran(String menu, String file) throws Exception {
        st("Ekran: " + menu + " -> " + file, false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu(menu), "Menu bulunamadi/tiklanamadi: " + menu);
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            String note = "";
            if (file.startsWith("6342")) {
                long cnt = ((Number) kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return 0;return Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;}).length;")).longValue();
                kit.note("Bayi Limitleri varsayilan filtre satir sayisi=" + cnt);
                note = "varsayilan filtre satir=" + cnt;
                if (cnt == 0) {
                    snap(file + "_varsayilan_bos");
                    kit.note("Tumunu Temizle tiklandi: " + clickAnyText("tumunu temizle"));
                    ReproKit.sleep(2500);
                    waitIdle(30);
                    waitGridData(30);
                    note += "; TUMUNU TEMIZLE sonrasi dolu hal cekildi";
                }
            }
            snapFull(file);
            String dom = String.valueOf(kit.js(JS_DOM));
            String cols = String.valueOf(kit.js(COL_JS));
            String badges = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item--has-badge,[class*=\"has-badge\"]')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');"));
            kit.writeText(OUT.resolve(file + "_dom.txt"), "MENU=" + menu + System.lineSeparator() + "URL=" + d().getCurrentUrl()
                    + System.lineSeparator() + "FIRMA=" + curFirm + System.lineSeparator() + "NOT=" + note
                    + System.lineSeparator() + "SIDEBAR_ROZETLER=" + badges + System.lineSeparator() + dom
                    + System.lineSeparator() + "=== KOLON OLCUMLERI ===" + System.lineSeparator() + cols);
            kit.note("DOM[" + menu + "] yazildi");
        });
    }

    private static final String NAV_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var n=document.querySelector('.dsn-navbar');var o={};o.navbarText=n?T(n):'';"
            + "o.tags=n?Array.from(n.querySelectorAll('[class*=\"tag\"]')).filter(vis).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,80);}).slice(0,20):[];"
            + "var cb=Array.from(document.querySelectorAll('vaadin-combo-box,vaadin-select')).filter(vis)[0];o.filterSelect=cb?(cb.inputElement?cb.inputElement.value:'')+' | value='+cb.value:null;"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];o.gridSize=g?g.size:null;"
            + "o.pagination=Array.from(document.querySelectorAll('div.dsn-pagination')).filter(vis).map(T);"
            + "o.rows=g?Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;}).map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;if(!c)return '';var x=c.querySelector('vaadin-checkbox');return x?('[cb:'+(x.checked?'X':' ')+']'):T(c);}).join(' | ');}):[];"
            + "return JSON.stringify(o,null,1);";

    /** Satirdaki Etkin onay kutusu (row indeksi). */
    private static final String ROW_CB_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "var r=rows[arguments[0]];if(!r)return null;for(var td of Array.from(r.querySelectorAll('td'))){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;var x=c?c.querySelector('vaadin-checkbox'):null;if(x){x.scrollIntoView({block:'center',inline:'center'});return x;}}return null;";

    @When("[S134G3] bayi limitleri ayrinti kaniti")
    public void bayiAyrinti() throws Exception {
        st("Bayi Limitleri: varsayilan filtre, Tumunu Temizle, Etkin iptal, tutar kolonlari", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu("bayi limitleri"), "Bayi Limitleri menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            String a = String.valueOf(kit.js(NAV_JS));
            snap("6342_b1_varsayilan_filtre");
            kit.writeText(OUT.resolve("6342_b1_varsayilan_filtre_dom.txt"), a);
            kit.note("B1 varsayilan filtre: " + a);

            kit.note("Tumunu Temizle tiklandi: " + clickAnyText("tumunu temizle"));
            ReproKit.sleep(2500);
            waitIdle(30);
            waitGridData(30);
            ReproKit.sleep(1000);
            String b = String.valueOf(kit.js(NAV_JS));
            snap("6342_b2_tumunu_temizle");
            kit.writeText(OUT.resolve("6342_b2_tumunu_temizle_dom.txt"), b);
            kit.note("B2 temizle sonrasi: " + b);

            // Etkin onay penceresi: satir 0 (dl 41) -> Hayir -> deger geri donmeli, kayit yazilmamali
            Object before = kit.js(ROW_CB_JS, 0);
            Assert.assertTrue(before instanceof WebElement, "Satir 0 onay kutusu yok");
            String dbBefore = String.valueOf(kit.db("SELECT id,active,updatedon FROM dealerlimit WHERE id=41"));
            kit.js("arguments[0].click();", before);
            Assert.assertTrue(waitFor(OV + "return !!o;", 10), "Etkin onay penceresi acilmadi");
            ReproKit.sleep(800);
            snap("6342_b3_etkin_onay");
            String ov = overlayText();
            String clicked = confirmClick("hayir");
            ReproKit.sleep(2000);
            waitIdle(15);
            Object after = kit.js("var x=arguments[0];return x?x.checked:null;", kit.js(ROW_CB_JS, 0));
            boolean overlayAcik = Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
            String dbAfter = String.valueOf(kit.db("SELECT id,active,updatedon FROM dealerlimit WHERE id=41"));
            String c = "overlay=" + ov + "\nhayir tiklandi (overlay metni)=" + clicked + "\niptal sonrasi checkbox checked=" + after
                    + "\niptal sonrasi overlay acik mi=" + overlayAcik + "\nDB once=" + dbBefore + "\nDB sonra=" + dbAfter + "\n" + kit.js(NAV_JS);
            kit.writeText(OUT.resolve("6342_b3_etkin_iptal_dom.txt"), c);
            kit.note("B3 Etkin iptal: " + c);
            kit.check("etkin", "Etkin iptal: kutu eski degerinde (checked)", Boolean.TRUE.equals(after), "checked=" + after);
            kit.check("etkin", "Etkin iptal: DB degismedi", dbBefore.equals(dbAfter), dbAfter);

            // Tutar kolonlari: yatay kaydirma sona
            kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var t=g.$?g.$.table:g.shadowRoot.querySelector('#table');t.scrollLeft=t.scrollWidth;return t.scrollLeft;");
            ReproKit.sleep(1500);
            snap("6342_b4_tutar_kolonlari");
            String cols = String.valueOf(kit.js(COL_JS));
            kit.writeText(OUT.resolve("6342_b4_tutar_kolonlari_dom.txt"), String.valueOf(kit.js(NAV_JS)) + System.lineSeparator() + "=== KOLON OLCUMLERI ===" + System.lineSeparator() + cols);
            kit.note("B4 tutar kolonlari yazildi");
        });
    }

    /** Grid satirlarinin ad kolonu metinleri (sirasiyla) + satir ve grid olculeri. */
    private static final String BILDIRIM_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var o={};if(!g)return JSON.stringify(o);"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "o.renderedRows=rows.length;o.gridSize=g.size;o.allRowsVisible=g.allRowsVisible;"
            + "var gr=g.getBoundingClientRect();o.gridRect={top:Math.round(gr.top),bottom:Math.round(gr.bottom),h:Math.round(gr.height)};"
            + "var t=g.$?g.$.table:g.shadowRoot.querySelector('#table');o.gridInnerScroll={scrollH:t.scrollHeight,clientH:t.clientHeight,innerScroll:t.scrollHeight>t.clientHeight+2};"
            + "o.names=rows.map(function(r){var td=r.querySelectorAll('td')[1];var s=td?td.querySelector('slot'):null;var c=s?s.assignedElements()[0]:null;return c?T(c):'';});"
            + "var r0=rows[0];if(r0){var tds=r0.querySelectorAll('td');var c1=tds[1].querySelector('slot').assignedElements()[0];var c2=tds[2].querySelector('slot').assignedElements()[0];"
            + "var sp=c1?Array.from(c1.querySelectorAll('*')).filter(function(e){return e.children.length===0&&T(e).length;})[0]:null;var tx=sp?sp.getBoundingClientRect():null;var ic=c2?(c2.querySelector('svg,vaadin-icon,img,[class*=\"icon\"],[class*=\"info\"]')||c2):null;var ir=ic?ic.getBoundingClientRect():null;"
            + "o.row0={nameTextRight:tx?Math.round(tx.right):null,iconLeft:ir?Math.round(ir.left):null,gapPx:(tx&&ir)?Math.round(ir.left-tx.right):null,iconHtml:c2?c2.innerHTML.substring(0,300):''};}"
            + "var h=Array.from(g.querySelectorAll('vaadin-grid-sorter')).filter(vis).map(function(s){return T(s)+'('+(s.direction||'yok')+')';});o.sorters=h;"
            + "return JSON.stringify(o,null,1);";

    private static final String INFO_ICON_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "var r=rows[arguments[0]];var td=r.querySelectorAll('td')[2];var c=td.querySelector('slot').assignedElements()[0];var ic=c.querySelector('svg,vaadin-icon,img,[class*=\"icon\"],[class*=\"info\"]')||c;ic.scrollIntoView({block:'center'});return ic;";

    private static final String TOOLTIP_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var c=Array.from(document.querySelectorAll('vaadin-tooltip-overlay,vaadin-popover-overlay,[class*=\"tooltip\"],[class*=\"popover\"],[role=\"tooltip\"]')).filter(vis).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,200);});"
            + "return c.join(' || ');";

    private static final String SORTER_JS = "var s=Array.from(document.querySelectorAll('vaadin-grid-sorter')).filter(vis)[0];if(!s)return null;s.scrollIntoView({block:'center'});return s;";

    @When("[S134G3] bildirimler ayrinti kaniti")
    public void bildirimAyrinti() throws Exception {
        st("Bildirimler: tablo sonu, Adi siralama, bilgi balonu, DUZENLE penceresi", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu("bildirimler"), "Bildirimler menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            String a = String.valueOf(kit.js(BILDIRIM_JS));
            kit.note("N1 acilis: " + a);

            // N2: tablonun sonu (kaydirilabilir kaplar sona)
            kit.js("Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){e.scrollTop=e.scrollHeight;}}});window.scrollTo(0,document.body.scrollHeight);return 1;");
            ReproKit.sleep(1500);
            snap("6347_n2_tablo_sonu");
            String b = String.valueOf(kit.js(BILDIRIM_JS));

            // N3: Adi siralama (artan, azalan, kaldir)
            Assert.assertTrue(kit.clickElementFromPolled(10, SORTER_JS), "Adi siralayicisi yok");
            ReproKit.sleep(1800);
            waitIdle(15);
            String asc = String.valueOf(kit.js(BILDIRIM_JS));
            snap("6347_n3_sirala_artan");
            Assert.assertTrue(kit.clickElementFromPolled(10, SORTER_JS), "Adi siralayicisi yok (2)");
            ReproKit.sleep(1800);
            waitIdle(15);
            String desc = String.valueOf(kit.js(BILDIRIM_JS));
            snap("6347_n3_sirala_azalan");
            kit.clickElementFromPolled(10, SORTER_JS);
            ReproKit.sleep(1500);

            // N4: bilgi ikonu uzerine gelinince balon
            Object ic = kit.js(INFO_ICON_JS, 0);
            Assert.assertTrue(ic instanceof WebElement, "Bilgi ikonu yok");
            new org.openqa.selenium.interactions.Actions(d()).moveToElement((WebElement) ic).perform();
            ReproKit.sleep(2000);
            String tip = String.valueOf(kit.js(TOOLTIP_JS));
            snap("6347_n4_bilgi_balonu");
            new org.openqa.selenium.interactions.Actions(d()).moveByOffset(-600, 0).perform();
            ReproKit.sleep(800);

            // N5: DUZENLE -> pencere acilir, kaydetmeden kapatilir
            Assert.assertTrue(kit.clickElementFromPolled(10, "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis)[0];if(!b)return null;b.scrollIntoView({block:'center'});return b;"), "DUZENLE yok");
            boolean dlg = waitFor(OV + "return !!o;", 15);
            ReproKit.sleep(2000);
            waitIdle(15);
            String dlgText = overlayText();
            String dlgClass = String.valueOf(kit.js(OV + "if(!o)return '';var c=o.querySelector('[class*=\"dsn\"]');return (o.getAttribute('class')||'')+' | theme='+(o.getAttribute('theme')||'')+' | ilk dsn='+(c?c.className:'yok');"));
            snap("6347_n5_duzenle_penceresi");
            boolean closed = kit.clickElementFrom(OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button,[class*=\"close\"]')).filter(vis);"
                    + "for(var b of bs){var t=fold(b.textContent);var l=fold(b.getAttribute('aria-label')||'');if(t==='kapat'||t==='vazgec'||t==='iptal'||l.indexOf('kapat')>=0||l.indexOf('close')>=0||String(b.className).indexOf('close')>=0)return b;}return null;");
            if (!closed) {
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            }
            ReproKit.sleep(1500);
            boolean dlgGone = !Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
            String btnEnabled = String.valueOf(kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis)[0];return b?!b.hasAttribute('disabled'):null;"));

            kit.writeText(OUT.resolve("6347_n_ayrinti_dom.txt"),
                    "=== N1 ACILIS ===" + System.lineSeparator() + a + System.lineSeparator()
                    + "=== N2 TABLO SONU (kaydirma sonrasi) ===" + System.lineSeparator() + b + System.lineSeparator()
                    + "=== N3 ADI ARTAN ===" + System.lineSeparator() + asc + System.lineSeparator()
                    + "=== N3 ADI AZALAN ===" + System.lineSeparator() + desc + System.lineSeparator()
                    + "=== N4 BILGI BALONU (satir 0) ===" + System.lineSeparator() + tip + System.lineSeparator()
                    + "=== N5 DUZENLE ===" + System.lineSeparator() + "pencere acildi=" + dlg + System.lineSeparator()
                    + "overlay sinif=" + dlgClass + System.lineSeparator() + "pencere metni=" + dlgText + System.lineSeparator()
                    + "kapat tiklandi=" + closed + " | pencere kapandi=" + dlgGone + " | DUZENLE tekrar aktif=" + btnEnabled + System.lineSeparator());
            kit.check("bildirim", "DUZENLE penceresi acildi", dlg, dlgText.length() > 80 ? dlgText.substring(0, 80) : dlgText);
            kit.check("bildirim", "Pencere kaydetmeden kapandi", dlgGone, "closed=" + closed);
        });
    }

    /** Alicilar: grid olculeri + tum satirlarin hucre metinleri. */
    private static final String ALICI_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var o={};if(!g)return JSON.stringify(o);"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "o.renderedRows=rows.length;o.gridSize=g.size;o.allRowsVisible=g.allRowsVisible;"
            + "var gr=g.getBoundingClientRect();o.gridRect={top:Math.round(gr.top),bottom:Math.round(gr.bottom),h:Math.round(gr.height)};"
            + "var t=g.$?g.$.table:g.shadowRoot.querySelector('#table');o.gridInnerScroll={scrollH:t.scrollHeight,clientH:t.clientHeight,innerScroll:t.scrollHeight>t.clientHeight+2};"
            + "o.page={scrollH:document.documentElement.scrollHeight,clientH:document.documentElement.clientHeight,scrollY:Math.round(window.scrollY)};"
            + "o.rows=rows.map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;if(!c)return '';var b=c.querySelector('vaadin-button');return b?('['+T(b)+(b.hasAttribute('disabled')?',PASIF':'')+']'):T(c);}).join(' | ');});"
            + "o.sorters=Array.from(g.querySelectorAll('vaadin-grid-sorter')).filter(vis).map(function(s){return T(s)+'('+(s.direction||'yok')+')';});"
            + "return JSON.stringify(o,null,1);";

    /** Alici Unvan metni verilen satirin DUZENLE butonu. */
    private static final String ALICI_BTN_JS = "var n=fold(arguments[0]);var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "for(var r of rows){var tds=Array.from(r.querySelectorAll('td'));var cs=tds.map(function(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;});"
            + "if(cs[1]&&fold(cs[1].textContent)===n){var b=cs[0]?cs[0].querySelector('vaadin-button'):null;if(b){b.scrollIntoView({block:'center'});return b;}}}return null;";

    private static final String ALCD = "ALCD Oto Yedek Parça A.Ş.";

    private String supplier65() {
        return String.valueOf(kit.db("SELECT id,suppliergroupid,buyerdeterminessubsupplier,updatedon,updateduserid FROM supplier WHERE id=65"));
    }

    /** Duzenle penceresindeki Tedarikci Grubu secicisinden ogeyi sec (bos metin = bos secim). */
    private String pickSupplierGroup(String itemFold) {
        boolean opened = kit.clickElementFromPolled(10, OV + "if(!o)return null;var s=o.querySelector('vaadin-select');if(!s)return null;return s;");
        ReproKit.sleep(1200);
        String items = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-select-item')).filter(vis).map(function(e){return '['+(e.textContent||'').trim()+']';}).join(' ');"));
        boolean picked = kit.clickElementFromPolled(10, "var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-select-item')).filter(vis).filter(function(e){return fold(e.textContent)===t;});return it.length?it[0]:null;", itemFold);
        ReproKit.sleep(1000);
        String val = String.valueOf(kit.js(OV + "var s=o?o.querySelector('vaadin-select'):null;if(!s)return null;var vb=s.querySelector('vaadin-select-value-button');return 'value='+s.value+' | gorunen='+(vb?(vb.textContent||'').trim():'');"));
        return "acildi=" + opened + " | secenekler=" + items + " | secildi=" + picked + " | " + val;
    }

    private String notificationText() {
        return String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' || ');"));
    }

    private String alcdBtnDisabled() {
        return String.valueOf(kit.js("return arguments[0]?arguments[0].hasAttribute('disabled'):'yok';", kit.js(ALICI_BTN_JS, ALCD)));
    }

    private String openAlcdEdit() {
        Assert.assertTrue(kit.clickElementFromPolled(10, ALICI_BTN_JS, ALCD), "ALCD DUZENLE yok");
        Assert.assertTrue(waitFor(OV + "return !!o;", 15), "Alici Duzenle penceresi acilmadi");
        ReproKit.sleep(1800);
        waitIdle(15);
        return overlayText();
    }

    private String saveAndRead(StringBuilder out, String label, String pickFold, String shot) throws IOException {
        openAlcdEdit();
        String p = pickSupplierGroup(pickFold);
        if (shot != null) {
            snap(shot);
        }
        String s = confirmClick("kaydet");
        ReproKit.sleep(1500);
        String n = notificationText();
        waitIdle(20);
        waitGridData(20);
        ReproKit.sleep(1500);
        boolean gone = !Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
        String grid = String.valueOf(kit.js(ALICI_JS));
        String db = supplier65();
        out.append("=== ").append(label).append(" ===\nsecim=").append(p).append("\nkaydet=").append(s).append("\nbildirim=").append(n)
                .append("\npencere kapandi=").append(gone).append("\nDB=").append(db).append('\n').append(grid).append('\n');
        return grid + "\nDB=" + db;
    }

    @When("[S134G3] alicilar ayrinti kaniti")
    public void aliciAyrinti() throws Exception {
        st("Alicilar: tablo sonu, Alici Unvan siralama, DUZENLE kapat, grup kaydet + geri al", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu("alicilar"), "Alicilar menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            StringBuilder out = new StringBuilder();
            out.append("=== A1 ACILIS ===\n").append(kit.js(ALICI_JS)).append('\n');
            out.append("DB once=").append(supplier65()).append('\n');

            // A2: sayfa sona kaydirilir
            kit.js("Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){e.scrollTop=e.scrollHeight;}}});window.scrollTo(0,document.body.scrollHeight);return 1;");
            ReproKit.sleep(1500);
            snap("6348_a2_tablo_sonu");
            out.append("=== A2 TABLO SONU ===\n").append(kit.js(ALICI_JS)).append('\n');
            kit.js("Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollTop>0)e.scrollTop=0;});window.scrollTo(0,0);return 1;");
            ReproKit.sleep(800);

            // A3: Alici Unvan siralama (artan, azalan, kaldir)
            Assert.assertTrue(kit.clickElementFromPolled(10, SORTER_JS), "Alici Unvan siralayicisi yok");
            ReproKit.sleep(1800);
            waitIdle(15);
            out.append("=== A3 ARTAN ===\n").append(kit.js(ALICI_JS)).append('\n');
            snap("6348_a3_sirala_artan");
            Assert.assertTrue(kit.clickElementFromPolled(10, SORTER_JS), "Alici Unvan siralayicisi yok (2)");
            ReproKit.sleep(1800);
            waitIdle(15);
            out.append("=== A3 AZALAN ===\n").append(kit.js(ALICI_JS)).append('\n');
            snap("6348_a3_sirala_azalan");
            kit.clickElementFromPolled(10, SORTER_JS);
            ReproKit.sleep(1500);
            kit.js("window.scrollTo(0,0);return 1;");

            // A4: DUZENLE -> pencere -> secenekler -> Kapat (kayit yok)
            String dlg1 = openAlcdEdit();
            String whileOpen = alcdBtnDisabled();
            snap("6348_a4_duzenle_penceresi");
            String opts = pickSupplierGroup("___yok___");
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            ReproKit.sleep(800);
            String c1 = Boolean.TRUE.equals(kit.js(OV + "return !!o;")) ? confirmClick("kapat") : "ESC ile kapandi";
            ReproKit.sleep(1500);
            boolean gone1 = !Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
            String afterClose = alcdBtnDisabled();
            out.append("=== A4 DUZENLE / KAPAT ===\npencere metni=").append(dlg1).append("\nacikken buton disabled=").append(whileOpen)
                    .append("\nsecenekler=").append(opts).append("\nkapat=").append(c1).append(" | pencere kapandi=").append(gone1)
                    .append(" | kapanis sonrasi disabled=").append(afterClose).append("\nDB kapat sonrasi=").append(supplier65()).append('\n');
            kit.check("alici", "DUZENLE penceresi kapatildi, buton tekrar aktif", gone1 && "false".equals(afterClose), afterClose);

            // A5: grup "indirim" secilip Kaydet -> tablo yenilenir
            String r5 = saveAndRead(out, "A5 GRUP KAYDET", "indirim", "6348_a5_grup_secildi");
            kit.js("var b=arguments[0];if(b)b.scrollIntoView({block:'center'});return 1;", kit.js(ALICI_BTN_JS, ALCD));
            ReproKit.sleep(600);
            snap("6348_a5_grup_kaydedildi");
            kit.check("alici", "Kaydet sonrasi tabloda ALCD satirinda 'indirim'", r5.contains("ALCD Oto Yedek Parça A.Ş. | — | indirim"), "");
            kit.check("alici", "DB suppliergroupid=48", r5.contains("suppliergroupid=48"), "");

            // A6: geri al -> bos secim + Kaydet
            String r6 = saveAndRead(out, "A6 GERI AL", "", null);
            kit.js("var b=arguments[0];if(b)b.scrollIntoView({block:'center'});return 1;", kit.js(ALICI_BTN_JS, ALCD));
            ReproKit.sleep(600);
            snap("6348_a6_geri_alindi");
            kit.check("alici", "Geri alma: DB suppliergroupid bos", !r6.contains("suppliergroupid=48"), "");
            kit.writeText(OUT.resolve("6348_a_ayrinti_dom.txt"), out.toString());
            kit.note("Alicilar ayrinti yazildi");
        });
    }

    /** Limitler: grid olculeri, satir hucreleri (ikon isareti), siralayicilar, tutar hizasi. */
    private static final String LIMIT_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var o={};if(!g)return JSON.stringify(o);"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "o.renderedRows=rows.length;o.gridSize=g.size;o.allRowsVisible=g.allRowsVisible;"
            + "var gr=g.getBoundingClientRect();o.gridRect={top:Math.round(gr.top),bottom:Math.round(gr.bottom),h:Math.round(gr.height)};"
            + "var t=g.$?g.$.table:g.shadowRoot.querySelector('#table');o.gridInnerScroll={scrollH:t.scrollHeight,clientH:t.clientHeight,scrollTop:Math.round(t.scrollTop),innerScroll:t.scrollHeight>t.clientHeight+2};"
            + "function cc(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;}"
            + "o.rows=rows.map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var c=cc(td);if(!c)return '';var ic=c.querySelector('svg,vaadin-icon,img,[class*=\"info\"]');return T(c)+(ic?' [IKON]':'');}).join(' | ');});"
            + "var r0=rows[0];if(r0){var tds=r0.querySelectorAll('td');o.align=[3,4].map(function(i){var c=cc(tds[i]);var tr=tds[i].getBoundingClientRect();var leaf=c?Array.from(c.querySelectorAll('*')).concat([c]).filter(function(e){return e.children.length===0&&T(e).length;})[0]:null;var lr=leaf?leaf.getBoundingClientRect():null;"
            + "return {col:i,text:c?T(c):'',tdLeft:Math.round(tr.left),tdRight:Math.round(tr.right),textLeft:lr?Math.round(lr.left):null,textRight:lr?Math.round(lr.right):null,justify:c?getComputedStyle(c).justifyContent+'/'+getComputedStyle(c).textAlign:'',html:c?c.outerHTML.substring(0,400):''};});}"
            + "o.sorters=Array.from(g.querySelectorAll('vaadin-grid-sorter')).filter(vis).map(function(s){return T(s)+'('+(s.direction||'yok')+')';});"
            + "return JSON.stringify(o,null,1);";

    /** Basligi verilen siralayici. */
    private static final String SORTER_BY_JS = "var n=fold(arguments[0]);var s=Array.from(document.querySelectorAll('vaadin-grid-sorter')).filter(vis).filter(function(x){return fold(x.textContent)===n;})[0];if(!s)return null;s.scrollIntoView({block:'center'});return s;";

    /** Satir/kolon hucresindeki bilgi ikonu. */
    private static final String CELL_ICON_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden;});"
            + "var r=rows[arguments[0]];if(!r)return null;var td=r.querySelectorAll('td')[arguments[1]];var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;if(!c)return null;"
            + "var ic=c.querySelector('.dsn-datagrid__info-icon')||c.querySelector('svg,vaadin-icon,img');if(!ic)return null;ic.scrollIntoView({block:'center'});return ic;";

    private void limitSort(StringBuilder out, String header, String label, String shot) throws IOException {
        Assert.assertTrue(kit.clickElementFromPolled(10, SORTER_BY_JS, header), "Siralayici yok: " + header);
        ReproKit.sleep(1800);
        waitIdle(15);
        out.append("=== ").append(label).append(" ===\n").append(kit.js(LIMIT_JS)).append('\n');
        snap(shot);
    }

    @When("[S134G3] limitler ayrinti kaniti")
    public void limitAyrinti() throws Exception {
        st("Limitler: bilgi ikonu + balon, siralama, tablo sonu, tutar hizasi", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(openMenu("limitler"), "Limitler menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
            ReproKit.sleep(1000);
            StringBuilder out = new StringBuilder();
            out.append("=== L1 ACILIS ===\n").append(kit.js(LIMIT_JS)).append('\n');

            // L1: Kalan Limit Miktari bilgi ikonu (satir 0, kolon 4) uzerine gelinince balon
            Object ic = kit.js(CELL_ICON_JS, 0, 4);
            out.append("satir0 kalan limit ikonu var mi=").append(ic instanceof WebElement).append('\n');
            kit.check("limit", "Satir 0 Kalan Limit bilgi ikonu", ic instanceof WebElement, "");
            if (ic instanceof WebElement) {
                new org.openqa.selenium.interactions.Actions(d()).moveToElement((WebElement) ic).perform();
                ReproKit.sleep(2000);
                out.append("balon=").append(kit.js(TOOLTIP_JS)).append('\n');
                snap("6349_l1_bilgi_balonu");
                new org.openqa.selenium.interactions.Actions(d()).moveByOffset(-600, 0).perform();
                ReproKit.sleep(800);
            }

            // L2: siralama
            limitSort(out, "finansal kurum", "L2 FINANSAL KURUM ARTAN", "6349_l2_fk_artan");
            limitSort(out, "finansal kurum", "L2 FINANSAL KURUM AZALAN", "6349_l2_fk_azalan");
            kit.clickElementFromPolled(10, SORTER_BY_JS, "finansal kurum");
            ReproKit.sleep(1500);
            limitSort(out, "guncelleme tarihi", "L2 GUNCELLEME TARIHI ARTAN", "6349_l2_tarih_artan");
            kit.clickElementFromPolled(10, SORTER_BY_JS, "guncelleme tarihi");
            ReproKit.sleep(1200);
            kit.clickElementFromPolled(10, SORTER_BY_JS, "guncelleme tarihi");
            ReproKit.sleep(1500);

            // L3: tablo kendi icinde sona kaydirilir
            kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var t=g.$?g.$.table:g.shadowRoot.querySelector('#table');t.scrollTop=t.scrollHeight;return t.scrollTop;");
            ReproKit.sleep(1500);
            snap("6349_l3_tablo_sonu");
            out.append("=== L3 TABLO SONU ===\n").append(kit.js(LIMIT_JS)).append('\n');
            out.append("sayfa scroll=").append(kit.js("return document.documentElement.scrollHeight+'/'+document.documentElement.clientHeight;")).append('\n');
            kit.writeText(OUT.resolve("6349_l_ayrinti_dom.txt"), out.toString());
            kit.note("Limitler ayrinti yazildi");
        });
    }

    @When("[S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "'");
        });
    }

    @Then("[S134G3] DB read-back ve degerlendirme")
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
