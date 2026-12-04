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
 * Sprint 134 QA Grup 10 (yeniden test): Yuklenmisler (#6333) / Arsivdekiler (#6337) / Dogrudan Tahsilat (#6339) / Bayi Limitleri (#6342)
 * yeni kabuk kaniti + tablo islevleri. Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile geri alinir.
 * DB'ye veri yazilmaz; yalniz global kabuk ayari gecici degisir.
 */
public class ReproS134V2CompanyG10StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup10");
    private static final Path DL_OUT = OUT.resolve("_indirilen");
    private static final Path DOWNLOADS = Paths.get(System.getProperty("user.home"), "Downloads");
    private static final String NL = System.lineSeparator();
    private static final long COMPANY_ID = 998L;
    private static final long USER_ID = 1634L;
    private static final String TAX = "4050604050";
    private static final String QA_FILTER = "QA-S134G7";
    private static final String QA_ALIAS = "QA-S134G7-ALIAS";
    private static final String[][] FIRMS = {{"998", "Test Otomasyon Sa", "test otomasyon sadece tedarikci"}, {"403", "VESTEL T", "vestel ticaret a.s. istanbul sube"}};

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
            + ".map(function(e){return e.localName+' label=\"'+(e.label||'')+'\" placeholder=\"'+(e.placeholder||'')+'\" value=\"'+(e.value||'')+'\" readonly='+(!!e.readonly);});"
            + "o.inputs=Array.from(document.querySelectorAll('input,textarea')).filter(vis).filter(function(e){return !e.closest('vaadin-grid');}).map(function(e){return 'type='+e.type+' value=\"'+(e.value||'')+'\" readOnly='+e.readOnly+' placeholder=\"'+(e.placeholder||'')+'\"';});"
            + "o.h1h2=Array.from(document.querySelectorAll('h1,h2,h3')).filter(vis).slice(0,8).map(function(e){return e.localName+': '+T(e).substring(0,80);});"
            + "o.filterChips=Array.from(document.querySelectorAll('vaadin-chip,[class*=\"chip\"],[class*=\"filter-tag\"],[class*=\"badge\"]')).filter(vis).slice(0,15).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,60);});"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "o.gridCount=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"
            + "if(g){"
            + "o.gridHeaders=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,24).map(T).filter(function(x){return x.length;});"
            + "o.gridSize=g.size!==undefined?g.size:null;o.gridPageSize=g.pageSize;"
            + "o.gridButtons=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).slice(0,8).map(A);"
            + "o.firstRowsText=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,60).map(T).filter(function(x){return x.length;}).join(' | ').substring(0,1000);}"
            + "o.pagination=Array.from(document.querySelectorAll('[class*=\"paginat\"],[class*=\"pager\"],[class*=\"paging\"],vaadin-pagination')).filter(vis).slice(0,6).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,150);});"
            + "var pt=document.body.innerText.match(/(Sayfa[^\\n]{0,40})|(Toplam[^\\n]{0,40})|(\\d+\\s*-\\s*\\d+\\s*\\/\\s*\\d+[^\\n]{0,30})/gi);o.paginationTextMatches=pt?pt.slice(0,6):[];"
            + "o.allVisibleButtons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).slice(0,40).map(A);"
            + "o.bodyText=(document.body.innerText||'').replace(/\\s+/g,' ').substring(0,3000);"
            + "return JSON.stringify(o,null,1);";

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

    private static final String OV_BTN = OV + "if(!o)return null;var w=arguments[0];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent).indexOf(w)>=0;});return bs.length?bs[0]:null;";
    private static final String OV_BTN_EXACT = OV + "if(!o)return null;var w=arguments[0];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===w&&!e.disabled;});return bs.length?bs[0]:null;";
    private static final String OV_SELALL = OV + "if(!o)return null;var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('tumunu sec')>=0;});return cs.length?cs[0]:null;";
    private static final String OV_PICK = OV + "if(!o)return null;var pt=arguments[0],pd=arguments[1];var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('tumunu sec')<0;});"
            + "var hit=null;cs.forEach(function(e){if(hit)return;var f=fold(e.textContent);var d=(e.textContent||'').replace(/\\D/g,'');if((pt&&pt.length&&f===pt)||(pd&&pd.length&&d===pd))hit=e;});"
            + "if(!hit&&pt&&pt.length){cs.forEach(function(e){if(!hit&&fold(e.textContent).indexOf(pt)>=0)hit=e;});}"
            + "if(hit)hit.scrollIntoView({block:'center'});return hit;";
    private static final String OV_STATE = OV + "if(!o)return 'OVERLAY YOK';var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis);"
            + "var all=cs.filter(function(e){return fold(e.textContent).indexOf('tumunu sec')>=0;})[0];var vals=cs.filter(function(e){return fold(e.textContent).indexOf('tumunu sec')<0;});"
            + "return 'tumunuSec='+(all?(all.checked?'secili':(all.indeterminate?'kismi':'bos')):'yok')+' deger='+vals.length+' secili='+vals.filter(function(e){return e.checked;}).length"
            + "+' | butonlar='+Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return '['+(b.textContent||'').replace(/\\s+/g,' ').trim()+(b.disabled?',PASIF':'')+']';}).join('')"
            + "+' | ilk8='+vals.slice(0,8).map(function(e){return (e.textContent||'').trim();}).join('; ');";
    private static final String OV_FIELDS = OV + "if(!o)return '';return Array.from(o.querySelectorAll('vaadin-text-field,vaadin-combo-box,vaadin-select,vaadin-radio-group,vaadin-checkbox,vaadin-date-picker,vaadin-big-decimal-field,vaadin-number-field,vaadin-multi-select-combo-box')).filter(vis).slice(0,60)"
            + ".map(function(e){return e.localName+'['+(e.label||'')+'|'+(e.placeholder||'')+'|'+((e.textContent||'').replace(/\\s+/g,' ').trim().substring(0,30))+(e.checked?'|X':'')+']';}).join(' ');";
    private static final String BTN_JS = "var rb=[];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return JSON.stringify(rb);"
            + "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var bs=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button,vaadin-grid-cell-content vaadin-icon-button')).filter(vis).slice(0,6);"
            + "bs.forEach(function(b){var s=getComputedStyle(b);rb.push({text:T(b),aria:b.getAttribute('aria-label')||'',tag:b.localName,cls:b.getAttribute('class')||'',theme:b.getAttribute('theme')||'',bg:s.backgroundColor,color:s.color,border:s.border,radius:s.borderRadius,hasIcon:!!b.querySelector('vaadin-icon,svg,iron-icon,[slot=\"prefix\"],[slot=\"suffix\"]'),disabled:b.hasAttribute('disabled'),w:Math.round(b.getBoundingClientRect().width),h:Math.round(b.getBoundingClientRect().height)});});"
            + "return JSON.stringify(rb,null,1);";

    private boolean rolledBack;
    private String prevShellVal = "";
    private String lib;
    private String curFirm = "";
    private String menuCur = "";
    private String prevIntegrator;
    private String prevAlias;
    private long maxCfBefore;

    // ------------------------------------------------------------------ yasam dongusu

    @Before(value = "@repro-s134-v2-company-g10", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g10.md"));
        kit.prepare("s134-v2-company-g10 " + sc.getName(), false);
        Files.createDirectories(OUT);
        Files.createDirectories(DL_OUT);
        seq = 0;
        rolledBack = false;
        try (InputStream in = ReproS134V2CompanyG10StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g10", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack) {
                kit.progress("@After: kabuk ayari geri aliniyor");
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

    @When("[S134G10] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G10] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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

    @When("[S134G10] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (Test Otomasyon Sadece Tedarikci)", true, () -> switchFirm(FIRMS[0]));
    }

    @When("[S134G10] firma vestel gecilir")
    public void firmaVestel() throws Exception {
        st("Firma gecisi: 403 (VESTEL TICARET A.S. ISTANBUL SUBE)", true, () -> switchFirm(FIRMS[1]));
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

    private void snapFull(String name) throws IOException {
        Object extra = kit.js("var m=0;Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.clientHeight>200&&e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){m=Math.max(m,e.scrollHeight-e.clientHeight);}}});"
                + "m=Math.max(m,document.documentElement.scrollHeight-document.documentElement.clientHeight);return m;");
        int add = extra instanceof Number ? Math.min(((Number) extra).intValue(), 2600) : 0;
        kit.note("snapFull " + name + " ek yukseklik=" + add + " (grid ici kaydirma enlarged pencereyi tetikler)");
        // Tam pencere: kaydirma kabi buyutulmez; pencere 1920x1080 sabit kalir (kesik gorunum kanit konusudur)
        snap(name);
    }

    private void gotoTab(String tabFold) {
        if (tabFold.isEmpty()) {
            return;
        }
        Object sel = kit.js("var t=arguments[0];return Array.from(document.querySelectorAll('.dsn-tabbar__item--selected')).filter(vis).some(function(e){return fold(e.textContent)===t;});", tabFold);
        if (Boolean.TRUE.equals(sel)) {
            kit.note("Sekme zaten secili: " + tabFold);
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

    /** Ekran goruntusu (bir kez) + DOM/olcum dosyasi. */
    private void capture(String menu, String tab, String file, boolean hasGrid) throws Exception {
        if (hasGrid) {
            waitGridData(30);
        } else {
            ReproKit.sleep(1500);
        }
        ReproKit.sleep(1000);
        snapFull(file);
        String nl = NL;
        StringBuilder sb = new StringBuilder();
        sb.append("MENU=").append(menu).append(" SEKME=").append(tab).append(nl).append("URL=").append(d().getCurrentUrl()).append(nl)
                .append("FIRMA=").append(curFirm).append(" (company 998)").append(nl)
                .append("SIDEBAR_ROZETLER=").append(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item--has-badge,[class*=\"has-badge\"]')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');")).append(nl);
        sb.append("=== DOM ===").append(nl).append(kit.js(JS_DOM)).append(nl);
        sb.append("=== NAVBAR DUGME/ETIKET/KART OLCUMLERI (theme,bg,color,radius,rect) ===").append(nl).append(Ls("return JSON.stringify(navbarBtns(),null,1);")).append(nl);
        sb.append("=== SATIR BUTONLARI (ilk 6) ===").append(nl).append(kit.js(BTN_JS)).append(nl);
        sb.append("=== SAYFALAMA ===").append(nl).append(Ls("return JSON.stringify(pag());")).append(nl);
        sb.append("=== FILTRE IKONU / BASLIK TANILARI (kelime ortasi bolunme, genislik, siralayici, filtre ikonu) ===").append(nl).append(Ls("return JSON.stringify(hdrDiag(),null,1);")).append(nl);
        sb.append("=== SUTUN ISTATISTIKLERI (bos hucre, kesik hucre, ornek) ===").append(nl).append(Ls("return JSON.stringify(colStats(),null,1);")).append(nl);
        sb.append("=== TABLO SONU / DIKEY KAYDIRMA / SON SATIR KESIGI ===").append(nl).append(Ls("return JSON.stringify(tail(),null,1);")).append(nl);
        sb.append("=== KOLON OLCUMLERI ===").append(nl).append(kit.js(COL_JS));
        kit.writeText(OUT.resolve(file + "_dom.txt"), sb.toString());
        kit.note("DOM[" + file + "] yazildi");
        kit.progress("EKRAN KANITI: " + file);
    }

    // ------------------------------------------------------------------ tablo yardimcilari

    private boolean overlayOpen() {
        return Boolean.TRUE.equals(kit.js(OV + "return !!o;"));
    }

    private void closeDlg() {
        if (!overlayOpen()) {
            return;
        }
        boolean ok = kit.clickElementFrom(OV_BTN, "vazgec") || kit.clickElementFrom(OV_BTN, "kapat") || kit.clickElementFrom(OV_BTN, "iptal");
        if (!ok) {
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
        }
        ReproKit.sleep(900);
        if (overlayOpen()) {
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            ReproKit.sleep(900);
        }
    }

    private void scrollGridEnd() {
        L("var g=G();if(g&&g.size)g.scrollToIndex(g.size-1);");
        ReproKit.sleep(600);
    }

    private void scrollGridTop() {
        L("var g=G();if(g)g.scrollToIndex(0);");
        ReproKit.sleep(400);
    }

    /** Sayfadaki TUM satirlar (sanal kaydirma: grid kaydirilarak toplanir): satir indeksi -> hucre metinleri. */
    private java.util.TreeMap<Integer, String[]> pageRows() {
        java.util.TreeMap<Integer, String[]> m = new java.util.TreeMap<>();
        int size = rowsOnPage();
        scrollGridTop();
        for (int k = 0; k < 60 && m.size() < size; k++) {
            String s = Ls("var g=G();return rowEls(g).map(function(r){return r.index+'\u00a7'+cellsOf(r).map(function(c){return c?T(c):'';}).join('\u00a6');}).join('\\n');");
            int before = m.size();
            for (String line : s.split("\n")) {
                String[] a = line.split("\u00a7", 2);
                if (a.length == 2 && a[0].matches("\\d+")) {
                    m.put(Integer.parseInt(a[0]), a[1].split("\u00a6", -1));
                }
            }
            if (m.size() >= size) {
                break;
            }
            int next = m.isEmpty() ? 0 : m.lastKey();
            if (m.size() == before) {
                next = Math.min(size - 1, next + 3);
            }
            L("var g=G();if(g)g.scrollToIndex(arguments[0]);", next);
            ReproKit.sleep(450);
        }
        scrollGridTop();
        return m;
    }

    private int[] pg() {
        String s = Ls("var p=pag();return p?(p.total+'|'+p.cur+'|'+p.size):'';");
        if (s.isEmpty() || "null".equals(s)) {
            return null;
        }
        String[] a = s.split("[|]");
        return new int[] {Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2])};
    }

    private int rowsOnPage() {
        Object n = L("var g=G();if(g&&g.size!==undefined&&g.size!==null)return g.size;return rowTexts().length;");
        return n instanceof Number ? ((Number) n).intValue() : -1;
    }

    private String cell(int pos, int col) {
        Object o = L("var r=rowTexts();if(!r.length)return null;var x=arguments[0]<0?r[r.length-1]:r[arguments[0]];return x?x[arguments[1]]:null;", pos, col);
        return o == null ? "(bos)" : String.valueOf(o);
    }

    private boolean navTo(String type) {
        boolean ok = kit.clickElementFromPolled(4, lib + "return navBtn(arguments[0]);", type);
        if (ok) {
            ReproKit.sleep(900);
            waitIdle(20);
            ReproKit.sleep(500);
        }
        return ok;
    }

    /** Sayfalamadan toplam satir: son sayfaya gidip sayar, basa doner. */
    private int totalRows() {
        waitIdle(15);
        int[] p = pg();
        if (p == null || p[0] <= 1) {
            return rowsOnPage();
        }
        if (p[1] > 1) {
            navTo("first");
        }
        navTo("last");
        int last = rowsOnPage();
        navTo("first");
        return (p[0] - 1) * p[2] + last;
    }

    private String pageInfo() {
        return Ls("var p=pag();return p?(p.total+' sayfa, sayfa boyutu '+p.size+', aktif '+p.cur):'sayfalama yok';");
    }

    private List<String[]> headers() {
        String s = Ls("return headerList().map(function(h){return h.idx+'\\t'+h.text;}).join('\\n');");
        List<String[]> out = new ArrayList<>();
        for (String line : s.split("\n")) {
            String[] a = line.split("\t", 2);
            if (a.length == 2) {
                out.add(a);
            }
        }
        return out;
    }

    private static String hfold(String t) {
        return ReproKit.fold(t.replace("▲", "").replace("▼", ""));
    }

    private int colIdx(String headerFold) {
        for (String[] h : headers()) {
            if (hfold(h[1]).equals(headerFold)) {
                return Integer.parseInt(h[0]);
            }
        }
        return -1;
    }

    private boolean openHeader(int idx) {
        for (int a = 0; a < 3; a++) {
            if (overlayOpen()) {
                closeDlg();
            }
            boolean c = kit.clickElementFromPolled(8, lib + "return hdrTarget(arguments[0]);", idx);
            if (c && waitFor(OV + "return !!o&&fold(o.textContent).indexOf('artan')>=0;", 5)) {
                waitIdle(10);
                return true;
            }
            ReproKit.sleep(800);
        }
        return false;
    }

    private int dlgValueCount() {
        Object n = kit.js(OV + "if(!o)return -1;return Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('tumunu sec')<0;}).length;");
        return n instanceof Number ? ((Number) n).intValue() : -1;
    }

    private void clickOv(String exactFold) {
        kit.clickElementFrom(OV_BTN_EXACT, exactFold);
        ReproKit.sleep(1200);
        waitIdle(20);
    }

    /** Kolon filtresi uygular: Tumunu sec kaldirilir, hedef deger isaretlenir, Tamam. Doner: secilen etiket veya hata. */
    private String applyColFilter(int idx, String pickText, String pickDigits) {
        if (!openHeader(idx)) {
            return "HATA: filtre dialogu acilmadi";
        }
        Object all = kit.js(OV_SELALL);
        if (all instanceof WebElement && Boolean.TRUE.equals(kit.js("return arguments[0].checked;", all))) {
            kit.clickElementFrom(OV_SELALL);
            ReproKit.sleep(600);
        }
        Object hit = kit.js(OV_PICK, pickText == null ? "" : pickText, pickDigits == null ? "" : pickDigits);
        if (!(hit instanceof WebElement)) {
            closeDlg();
            return "HATA: deger listede yok (aranan=" + pickText + "/" + pickDigits + ")";
        }
        String label = String.valueOf(kit.js("return (arguments[0].textContent||'').trim();", hit));
        kit.clickElementFrom(OV_PICK, pickText == null ? "" : pickText, pickDigits == null ? "" : pickDigits);
        ReproKit.sleep(600);
        String st = String.valueOf(kit.js(OV_STATE));
        clickOv("tamam");
        if (overlayOpen()) {
            closeDlg();
        }
        return "OK:" + label + " | dialog durumu: " + st;
    }

    private void removeColFilter(int idx) {
        if (openHeader(idx)) {
            clickOv("filtreyi kaldir");
            if (overlayOpen()) {
                clickOv("tamam");
            }
            if (overlayOpen()) {
                closeDlg();
            }
        }
    }

    private static String norm(String s, String kind) {
        if (s == null) {
            return "";
        }
        if ("amount".equals(kind)) {
            return s.replaceAll("[^0-9]", "");
        }
        return ReproKit.fold(s);
    }

    private String sorterDir(int idx) {
        return Ls("var s=sorterOf(arguments[0]);return s?(s.direction||'yok'):'sorter-yok';", idx);
    }

    /** Sirala (dialog modu: Artan/Azalan, sorter modu: tikla). */
    private String sortOnce(int idx, String dir) {
        if (openHeader(idx)) {
            boolean ok = kit.clickElementFrom(OV_BTN_EXACT, dir);
            ReproKit.sleep(1400);
            waitIdle(20);
            if (overlayOpen()) {
                closeDlg();
            }
            return "dialog:" + dir + " tiklandi=" + ok;
        }
        String want = "artan".equals(dir) ? "asc" : ("azalan".equals(dir) ? "desc" : "yok");
        String cur = sorterDir(idx);
        if ("sorter-yok".equals(cur)) {
            return "dialog acilmadi ve vaadin-grid-sorter yok";
        }
        for (int a = 0; a < 3 && !want.equals(cur); a++) {
            kit.clickElementFromPolled(6, lib + "return sorterOf(arguments[0]);", idx);
            ReproKit.sleep(1300);
            waitIdle(15);
            cur = sorterDir(idx);
        }
        return "sorter:" + cur;
    }

    private void sortColumn(StringBuilder sb, String code, String headerFold, String kind, String minSql, String maxSql) {
        int idx = colIdx(headerFold);
        if (idx < 0) {
            fn(sb, code, "Siralama " + headerFold, "kolon var", "kolon bulunamadi", "-", "N/A (kolon yok)");
            return;
        }
        String dbMin = minSql == null ? "-" : dbn(minSql);
        String dbMax = maxSql == null ? "-" : dbn(maxSql);
        for (String dir : new String[] {"artan", "azalan"}) {
            String how = sortOnce(idx, dir);
            String first = cell(0, idx);
            scrollGridEnd();
            String lastP1 = cell(-1, idx);
            scrollGridTop();
            int[] p = pg();
            String lastPageLast = lastP1;
            if (p != null && p[0] > 1) {
                navTo("last");
                scrollGridEnd();
                lastPageLast = cell(-1, idx);
                scrollGridTop();
                navTo("first");
            }
            String hdr = Ls("var h=headerList()[arguments[0]];return h?h.text:'';", idx);
            String expFirst = "artan".equals(dir) ? dbMin : dbMax;
            String expLast = "artan".equals(dir) ? dbMax : dbMin;
            boolean okFirst = !"-".equals(expFirst) && norm(first, kind).equals(norm(expFirst, kind));
            boolean okLast = !"-".equals(expLast) && norm(lastPageLast, kind).equals(norm(expLast, kind));
            fn(sb, code, "Siralama " + headerFold + " " + dir + " (" + how + ")",
                    "ilk=" + expFirst + " son(son sayfa)=" + expLast,
                    "baslik='" + hdr + "' sayfa1 ilk='" + first + "' sayfa1 son='" + lastP1 + "' son sayfa son='" + lastPageLast + "'",
                    "min=" + dbMin + " max=" + dbMax,
                    (okFirst && okLast) ? "OK" : (("-".equals(expFirst)) ? "GOZLEM (DB karsilastirma yok)" : "FARK (kolasyon/format olabilir; ham degerlere bak)"));
        }
        // Siralamayi kaldir: sorter modunda 3. tik; dialog modunda secenek yok
        String rm;
        if (openHeader(idx)) {
            String st = String.valueOf(kit.js(OV_STATE));
            closeDlg();
            rm = "N/A: dialogda siralamayi kaldiran secenek yok (yalniz Artan/Azalan; 'Filtreyi kaldir' yalniz filtre). dialog=" + st;
        } else {
            String r = sortOnce(idx, "kaldir");
            rm = "sorter modu kaldir -> " + r + " | ilk=" + cell(0, idx);
        }
        fn(sb, code, "Siralama kaldir " + headerFold, "siralama temizlenir", rm, "-", rm.startsWith("N/A") ? "N/A" : "GOZLEM");
    }

    /** Tum filtre ikonlu kolonlarda deger listesi (F1). */
    private void enumerateFilters(StringBuilder sb, java.util.Map<String, String> distinctSql) {
        for (String[] h : headers()) {
            int idx = Integer.parseInt(h[0]);
            String text = h[1].replace("▲", "").replace("▼", "").trim();
            if (text.isEmpty()) {
                continue;
            }
            final int fidx = idx;
            sub(sb, "F1 " + text, () -> {
                boolean open = openHeader(fidx);
                if (!open) {
                    fn(sb, "F1", "Kolon filtresi listesi - " + text, "filtre dialogu acilir", "dialog ACILMADI (filtre ikonu/tik islemedi veya kolon filtresiz)", "-", "FARK");
                    return;
                }
                int n = dlgValueCount();
                String st = String.valueOf(kit.js(OV_STATE));
                String key = ReproKit.fold(text);
                String sql = distinctSql.get(key);
                String db = sql == null ? "eslestirme yapilmadi (hesaplanan/join kolon)" : dbn(sql);
                String res = n <= 0 ? "FARK (liste bos)" : (sql == null ? "GOZLEM" : (String.valueOf(n).equals(db) ? "OK" : "FARK/ONEMLI: sayi esit degil (bos/'—' degeri, bicimleme farki olabilir)"));
                fn(sb, "F1", "Kolon filtresi listesi - " + text, "liste dolu; DB benzersiz sayisina esit", n + " deger | " + st, "benzersiz=" + db, res);
                closeDlg();
            });
        }
    }

    /** F2 + F4: filtre uygula -> satir sayisi; Tumunu sec geri alma; Filtreyi kaldir geri alma. */
    private void filterFlow(StringBuilder sb, String headerFold, String pickText, String pickDigits, String expectedSql, String titleVal) {
        int idx = colIdx(headerFold);
        if (idx < 0) {
            fn(sb, "F2", "Filtre uygula " + headerFold, "kolon var", "kolon yok", "-", "N/A");
            return;
        }
        int base = totalRows();
        String bpi = pageInfo();
        String r = applyColFilter(idx, pickText, pickDigits);
        int after = totalRows();
        String exp = dbn(expectedSql);
        String tags = Ls("return JSON.stringify(navTags());");
        String hdrAfter = Ls("var h=hdrDiag()[arguments[0]];return h?(h.text+' | '+h.childCls+' | '+h.html):'';", idx);
        fn(sb, "F2", "Filtre uygula " + headerFold + "=" + titleVal, "yalniz eslesen satirlar; baslangic=" + base,
                "uygula sonucu=" + r + " | filtre sonrasi satir=" + after + " (" + pageInfo() + ") | baslangic " + bpi + " | navbar cipleri=" + tags + " | baslik gostergesi=" + hdrAfter,
                "beklenen satir=" + exp, String.valueOf(after).equals(exp) ? "OK" : "FARK");
        // F4: Tumunu sec ile geri alma
        if (openHeader(idx)) {
            String before = String.valueOf(kit.js(OV_STATE));
            kit.clickElementFrom(OV_SELALL);
            ReproKit.sleep(700);
            String mid = String.valueOf(kit.js(OV_STATE));
            clickOv("tamam");
            if (overlayOpen()) {
                closeDlg();
            }
            int n2 = totalRows();
            fn(sb, "F4", "Tumunu sec ile geri alma (" + headerFold + ")", "tum satirlar geri gelir=" + base,
                    "satir=" + n2 + " | once: " + before + " | sonra: " + mid, "baslangic=" + base,
                    n2 == base ? "OK" : (n2 == 0 ? "FARK: 0 satir kaldi (#6165 hatasi tekrarlandi)" : "FARK"));
            if (n2 != base) {
                removeColFilter(idx);
            }
        } else {
            fn(sb, "F4", "Tumunu sec ile geri alma (" + headerFold + ")", "dialog acilir", "dialog acilmadi", "-", "FARK");
        }
        // F2b: filtre tekrar -> Filtreyi kaldir
        String r2 = applyColFilter(idx, pickText, pickDigits);
        int a2 = totalRows();
        removeColFilter(idx);
        int a3 = totalRows();
        fn(sb, "F3", "Filtreyi kaldir (" + headerFold + ")", "baslangic satir sayisina doner=" + base,
                "tekrar filtre=" + a2 + " (" + ReproKit.abbreviate(r2, 40) + ") -> Filtreyi kaldir sonrasi satir=" + a3, "baslangic=" + base, a3 == base ? "OK" : "FARK");
    }

    // ------------------------------------------------------------------ ust Filtrele / kayitli filtre

    private void expandAccordion(String titleFold) {
        kit.js(OV + "if(!o)return 0;var h=Array.from(o.querySelectorAll('*')).filter(function(e){return vis(e)&&e.children.length<=2&&fold(e.textContent)===arguments[0];})[0];if(h)h.click();return h?1:0;", titleFold);
        ReproKit.sleep(700);
    }

    private boolean openTopFilter(StringBuilder sb, String code) {
        Object b = L("return navPill('filtrele');");
        if (!(b instanceof WebElement)) {
            fn(sb, code, "Ust Filtrele butonu", "navbar'da Filtrele var", "yok", "-", "FARK");
            return false;
        }
        kit.clickElementFromPolled(6, lib + "return navPill('filtrele');");
        boolean open = waitFor(OV + "return !!o;", 15);
        ReproKit.sleep(1800);
        waitIdle(15);
        return open;
    }

    /** kind: dealer | cari */
    private void topFilterFlow(StringBuilder sb, String kind, int base, String expSql, String expLabel) {
        sub(sb, "ust filtre", () -> {
            boolean open = openTopFilter(sb, "F5");
            if (!open) {
                fn(sb, "F5", "Ust Filtrele penceresi", "acilir", "acilmadi", "-", "FARK");
                return;
            }
            String text = overlayText();
            fn(sb, "F5", "Ust Filtrele penceresi acilir", "pencere + alanlar", ReproKit.abbreviate(text, 700) + " | alanlar=" + kit.js(OV_FIELDS)
                    + " | butonlar=" + kit.js(OV_STATE), "-", "OK");
            boolean picked;
            if ("dealer".equals(kind)) {
                String pickJs = OV + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(vis).filter(function(e){return fold(e.textContent)==='pasif';})[0];if(r)r.scrollIntoView({block:'center'});return r||null;";
                picked = kit.clickElementFromPolled(4, pickJs);
                if (!picked) {
                    expandAccordion("filtrele ayarlari");
                    picked = kit.clickElementFromPolled(6, pickJs);
                }
            } else {
                String pickJs = OV + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){return fold(e.textContent)==='odendi';})[0];if(r)r.scrollIntoView({block:'center'});return r||null;";
                picked = kit.clickElementFromPolled(4, pickJs);
                if (!picked) {
                    expandAccordion("filtrele ayarlari");
                    picked = kit.clickElementFromPolled(6, pickJs);
                }
            }
            ReproKit.sleep(500);
            boolean applied = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
            ReproKit.sleep(1500);
            waitIdle(30);
            ReproKit.sleep(1000);
            int after = totalRows();
            String exp = dbn(expSql);
            String tags = Ls("return JSON.stringify(navTags())+' temizleVar='+!!clearAllBtn();");
            fn(sb, "F5", "Ust Filtrele uygula (" + expLabel + ")", "yalniz eslesen satirlar", "secim tiklandi=" + picked + " uygula tiklandi=" + applied + " satir=" + after
                    + " (" + pageInfo() + ") | navbar=" + tags, "beklenen=" + exp, String.valueOf(after).equals(exp) ? "OK" : "FARK");
            Object ca = L("return clearAllBtn();");
            boolean cleared = ca instanceof WebElement && kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
            ReproKit.sleep(1500);
            waitIdle(30);
            int a2 = totalRows();
            fn(sb, "F5", "Ust Filtrele temizle (Tumunu Temizle)", "baslangic satir sayisina doner=" + base, "temizle tiklandi=" + cleared + " satir=" + a2 + " (" + pageInfo() + ")",
                    "baslangic=" + base, a2 == base ? "OK" : "FARK");
        });
        // kayitli filtre: uret -> sec/uygula -> sil
        sub(sb, "kayitli filtre", () -> {
            if (!openTopFilter(sb, "F5k")) {
                fn(sb, "F5k", "Kayitli filtre", "pencere acilir", "acilmadi", "-", "FARK");
                return;
            }
            String before = dbn("SELECT count(*) FROM filterrecord WHERE userid=? AND filtername=?", USER_ID, QA_FILTER);
            Object nameField = kit.js(OV + "if(!o)return null;var tf=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis).filter(function(e){return !e.label&&!e.placeholder;})[0];return tf?(tf.inputElement||tf.querySelector('input')):null;");
            if (!(nameField instanceof WebElement)) {
                fn(sb, "F5k", "Kayitli filtre adi alani", "Filtre Adi alani var", "bulunamadi | alanlar=" + kit.js(OV_FIELDS), "-", "FARK");
                closeDlg();
                return;
            }
            setValue((WebElement) nameField, QA_FILTER);
            ReproKit.sleep(500);
            boolean saved = kit.clickElementFrom(OV_BTN_EXACT, "kaydet");
            String toast = kit.pollToast("kaydedildi", 8);
            ReproKit.sleep(1000);
            String after = dbn("SELECT count(*) FROM filterrecord WHERE userid=? AND filtername=?", USER_ID, QA_FILTER);
            String comboVal = String.valueOf(kit.js(OV + "if(!o)return '';var c=o.querySelector('vaadin-combo-box');return c?(c.inputElement?c.inputElement.value:c.value):'';"));
            fn(sb, "F5k", "Kayitli filtre olustur (Kaydet)", "filtre kaydedilir (DB'de 1 satir), combo'da secili", "kaydet tiklandi=" + saved + " toast='" + toast + "' combo='" + comboVal + "'",
                    "filterrecord " + QA_FILTER + ": once=" + before + " sonra=" + after, "1".equals(after) ? "OK" : "FARK");
            // sec/uygula
            boolean applied = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
            ReproKit.sleep(1500);
            waitIdle(30);
            int n = totalRows();
            String tags = Ls("return JSON.stringify(navTags())+' temizleVar='+!!clearAllBtn();");
            fn(sb, "F5k", "Kayitli filtreyi uygula (Uygula)", "pencere kapanir, tablo filtre ile gelir", "uygula tiklandi=" + applied + " satir=" + n + " (" + pageInfo() + ") navbar=" + tags,
                    "baslangic=" + base, "GOZLEM");
            Object ca = L("return clearAllBtn();");
            if (ca instanceof WebElement) {
                kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
                ReproKit.sleep(1500);
                waitIdle(30);
            }
            // sil
            if (openTopFilter(sb, "F5k")) {
                String selVal = String.valueOf(kit.js(OV + "if(!o)return '';var c=o.querySelector('vaadin-combo-box');return c?(c.inputElement?c.inputElement.value:c.value):'';"));
                boolean del = kit.clickElementFrom(OV_BTN_EXACT, "sil");
                String t2 = kit.pollToast("silindi", 8);
                ReproKit.sleep(1000);
                String afterDel = dbn("SELECT count(*) FROM filterrecord WHERE userid=? AND filtername=?", USER_ID, QA_FILTER);
                fn(sb, "F5k", "Kayitli filtre sil (Sil)", "filtre silinir (DB 0)", "combo (yeniden acilista)='" + selVal + "' sil tiklandi=" + del + " toast='" + t2 + "'", "filterrecord sonra=" + afterDel,
                        "0".equals(afterDel) ? "OK" : "FARK (secili filtre combo'da yoktu; yedek DB temizligi @After'da)");
                closeDlg();
            }
            if (overlayOpen()) {
                closeDlg();
            }
        });
    }

    // ------------------------------------------------------------------ indirme

    private Set<String> downloadsNow() throws IOException {
        if (!Files.isDirectory(DOWNLOADS)) {
            return new HashSet<>();
        }
        try (Stream<Path> s = Files.list(DOWNLOADS)) {
            return s.map(p -> p.getFileName().toString()).collect(Collectors.toSet());
        }
    }

    private String downloadFlow(String id, String pillFold) throws Exception {
        Set<String> before = downloadsNow();
        Object b = L("return navPill(arguments[0]);", pillFold);
        if (!(b instanceof WebElement)) {
            return "buton yok (navbar pill '" + pillFold + "')";
        }
        kit.clickElementFromPolled(6, lib + "return navPill(arguments[0]);", pillFold);
        Path got = null;
        long end = System.currentTimeMillis() + 45000;
        while (System.currentTimeMillis() < end && got == null) {
            ReproKit.sleep(1000);
            for (String n : downloadsNow()) {
                if (!before.contains(n) && !n.endsWith(".crdownload") && !n.endsWith(".tmp")) {
                    got = DOWNLOADS.resolve(n);
                }
            }
        }
        if (got == null) {
            return "dosya inmedi (45 sn) | toast=" + kit.toasts();
        }
        ReproKit.sleep(1500);
        String info = analyzeDownload(got);
        Path dest = DL_OUT.resolve(id + "_" + got.getFileName());
        Files.move(got, dest, StandardCopyOption.REPLACE_EXISTING);
        return "dosya=" + got.getFileName() + " | " + info + " | Downloads'tan grup10/_indirilen'e tasindi";
    }

    private String analyzeDownload(Path f) {
        String n = f.getFileName().toString().toLowerCase();
        try {
            if (n.endsWith(".xlsx") || n.endsWith(".xls")) {
                try (org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(f.toFile())) {
                    org.apache.poi.ss.usermodel.Sheet s = wb.getSheetAt(0);
                    int nonEmpty = 0;
                    StringBuilder first = new StringBuilder();
                    for (org.apache.poi.ss.usermodel.Row r : s) {
                        boolean has = false;
                        for (org.apache.poi.ss.usermodel.Cell c : r) {
                            if (!c.toString().trim().isEmpty()) {
                                has = true;
                            }
                        }
                        if (has) {
                            nonEmpty++;
                            if (nonEmpty <= 2) {
                                first.append("[satir").append(r.getRowNum()).append(": ");
                                int k = 0;
                                for (org.apache.poi.ss.usermodel.Cell c : r) {
                                    if (k++ < 8) {
                                        first.append(c.toString()).append(" ; ");
                                    }
                                }
                                first.append("] ");
                            }
                        }
                    }
                    return "excel sayfa=" + wb.getNumberOfSheets() + " bosolmayan satir(baslik dahil)=" + nonEmpty + " son satir idx=" + s.getLastRowNum() + " ilk satirlar=" + first;
                }
            }
            List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8);
            return "metin satir=" + lines.size() + " ilk=" + (lines.isEmpty() ? "" : ReproKit.abbreviate(lines.get(0), 160));
        } catch (Exception e) {
            return "icerik okunamadi: " + e;
        }
    }

    // ================================================================== G10 ortak tablo seti

    private static final String BLOCK_WL = "(SELECT b.taxnumber FROM buyer b JOIN whitelabelbuyer w ON w.buyerid=b.id)";
    private static final String DATE_1M = " AND i.uploadedon > now() - interval '1 month'";
    private static final String DATE_1M_ALT = " AND (i.uploadedon AT TIME ZONE 'Europe/Istanbul')::date >= ((now() AT TIME ZONE 'Europe/Istanbul')::date - interval '1 month')";
    /** Yuklenmisler (InvoiceModel.getFilteredUploadedInvoicesCountByCompanyId) kod sorgusunun SQL karsiligi. */
    private static final String UP_FROM = "FROM invoice i LEFT JOIN auction a ON a.id=i.currentauctionid LEFT JOIN auctionoffer o ON o.id=a.acceptedofferid WHERE i.companyid=998 AND i.active AND NOT i.expired AND NOT i.locked AND NOT i.completed"
            + " AND (i.state='EXTERNAL' OR i.customerid NOT IN " + BLOCK_WL + ")"
            + " AND (i.currentauctionid IS NULL OR (a.status NOT IN ('WAITING','PENDINGBUYER') AND (a.status<>'ACCEPTED' OR o.offerstate<>'WONAUCTION')))";
    /** Arsivdekiler (getFilteredArchivedInvoicesByCompanyIdCount) SQL karsiligi. */
    private static final String AR_FROM = "FROM invoice i LEFT JOIN auction a ON a.id=i.currentauctionid LEFT JOIN auctionoffer o ON o.id=a.acceptedofferid WHERE i.companyid=998 AND i.active AND (i.completed OR i.expired)"
            + " AND i.customerid NOT IN " + BLOCK_WL;
    private static final String TR_DATE = "to_char(%s AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY')";
    private static final String TR_DT = "to_char(%s AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI')";

    private void flush(StringBuilder sb, String file) {
        kit.writeText(OUT.resolve(file), sb.toString());
        kit.progress(file + " yazildi");
    }

    private static String q(String s) {
        return s.replace("'", "''");
    }

    /** Ortak tablo fonksiyonlari: F0 taban, F1 kolon filtresi listeleri, F2/F3/F4 filtre, sirala, F7 indir, F5 ust Filtrele, F6 sayfalama, F8 Tumunu Temizle. */
    private void tableSuite(StringBuilder sb, String id, String baseCnt, String altCnt, String clearedCnt, Map<String, String> distSql,
            String fHeader, String fText, String fDigits, String fExpCnt, String fTitle, String[][] sorts, String dlPill, String pageCol) {
        String total = dbn(baseCnt);
        int base = totalRows();
        fn(sb, "F0", "Baslangic toplam satir (varsayilan filtre)", "DB sayisi=" + total,
                base + " (" + pageInfo() + ") navbar cipleri=" + Ls("return JSON.stringify(navTags());"),
                "DB=" + total + (altCnt == null ? "" : " | alternatif(now-1 ay)=" + dbn(altCnt)), String.valueOf(base).equals(total) ? "OK" : "FARK");
        sub(sb, "F1", () -> enumerateFilters(sb, distSql));
        if (fHeader != null) {
            sub(sb, "F2", () -> filterFlow(sb, fHeader, fText, fDigits, fExpCnt, fTitle));
        }
        for (String[] s : sorts) {
            final String[] ss = s;
            sub(sb, "S " + s[0], () -> {
                if (overlayOpen()) {
                    closeDlg();
                }
                pageTop();
                gridToTop();
                sortColumn(sb, "F3s", ss[0], ss[1], ss[2], ss[3]);
            });
        }
        if (dlPill != null) {
            sub(sb, "F7", () -> {
                pageTop();
                String r1 = downloadFlow(id, dlPill);
                fn(sb, "F7", "Indir (varsayilan filtre / mevcut durum)", "dosya iner; satir = " + total + " + baslik", r1, "DB=" + total, "GOZLEM (satir sayisini DB ile karsilastir)");
            });
        } else {
            fn(sb, "F7", "Indir / Excel butonu", "(varsa)", "navbar butonlari: " + Ls("return JSON.stringify(navbarBtns().map(function(b){return b.text;}));"), "-", "N/A (ekranda indirme butonu yok)");
        }
        sub(sb, "F5", () -> {
            pageTop();
            if (!openTopFilter(sb, "F5")) {
                fn(sb, "F5", "Ust Filtrele penceresi", "acilir", "acilmadi", "-", "FARK");
                return;
            }
            fn(sb, "F5", "Ust Filtrele penceresi acilir", "pencere + alanlar", ReproKit.abbreviate(overlayText(), 700) + " | alanlar=" + kit.js(OV_FIELDS) + " | butonlar=" + kit.js(OV_STATE), "-", "OK");
            boolean applied = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
            ReproKit.sleep(1500);
            waitIdle(30);
            ReproKit.sleep(800);
            int n = totalRows();
            fn(sb, "F5", "Ust Filtrele 'Uygula' (degisiklik yapmadan)", "tablo degismez=" + base, "uygula tiklandi=" + applied + " satir=" + n + " (" + pageInfo() + ") navbar=" + Ls("return JSON.stringify(navTags());"),
                    "baslangic=" + base, n == base ? "OK" : "FARK");
            if (overlayOpen()) {
                closeDlg();
            }
        });
        sub(sb, "F6", () -> {
            int[] p0 = pg();
            String b0 = pageInfo();
            if (p0 == null || p0[0] <= 1) {
                fn(sb, "F6", "Sayfalama gezinme", "birden fazla sayfa", "tek sayfa/sayfalama yok: " + b0, "toplam=" + total, "N/A (tek sayfa)");
            } else {
                int ci = colIdx(pageCol);
                boolean n2 = navTo("next");
                String b1 = pageInfo();
                String row2 = cell(0, Math.max(ci, 0));
                navTo("first");
                int expPages = (int) Math.ceil(Double.parseDouble(total) / p0[2]);
                fn(sb, "F6", "Sayfalama gezinme (sonraki sayfa)", "sayfa 2'ye gecilir, ilk satir degisir; toplam sayfa=" + expPages,
                        "once " + b0 + " -> sonraki tiklandi=" + n2 + " -> " + b1 + " ilk satir='" + row2 + "'", "toplam=" + total + " sayfa boyutu=" + p0[2],
                        (p0[0] == expPages && n2) ? "OK" : "FARK");
            }
            if (fHeader != null) {
                int idx = colIdx(fHeader);
                if (idx >= 0) {
                    String r = applyColFilter(idx, fText, fDigits);
                    int cnt = totalRows();
                    int[] pf = pg();
                    String exp = dbn(fExpCnt);
                    int ps = p0 != null ? p0[2] : 10;
                    int expP = (int) Math.max(1, Math.ceil(Double.parseDouble(exp) / ps));
                    fn(sb, "F6", "Sayfalama + filtre (" + fHeader + "=" + fTitle + ")", "filtre sonrasi toplam=" + exp + " sayfa=" + expP,
                            "uygula=" + ReproKit.abbreviate(r, 60) + " satir=" + cnt + " " + pageInfo(), "beklenen=" + exp + " sayfa=" + expP,
                            (String.valueOf(cnt).equals(exp) && (pf == null ? expP == 1 : pf[0] == expP)) ? "OK" : "FARK");
                    removeColFilter(idx);
                }
            }
        });
        sub(sb, "F8", () -> {
            pageTop();
            Object ca = L("return clearAllBtn();");
            if (!(ca instanceof WebElement)) {
                fn(sb, "F8", "Tumunu Temizle", "(varsa)", "buton yok (aktif filtre cipi yok): navbar=" + Ls("return JSON.stringify(navTags());"), "-", "N/A");
                return;
            }
            boolean cleared = kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
            ReproKit.sleep(1500);
            waitIdle(30);
            ReproKit.sleep(800);
            int n = totalRows();
            String exp = clearedCnt == null ? "-" : dbn(clearedCnt);
            fn(sb, "F8", "Tumunu Temizle (varsayilan filtre kalkar)", "filtresiz tum kayitlar", "temizle tiklandi=" + cleared + " satir=" + n + " (" + pageInfo() + ") navbar=" + Ls("return JSON.stringify(navTags());"),
                    "DB filtresiz=" + exp, "-".equals(exp) ? "GOZLEM" : (String.valueOf(n).equals(exp) ? "OK" : "FARK"));
        });
    }

    // ------------------------------------------------------------------ #6333 duzeltme olcumleri

    private static final String FATURA_NO_JS = "var g=G();if(!g)return JSON.stringify({grid:null});"
            + "var hs=headerList();var idx=-1;hs.forEach(function(h){if(idx<0&&fold(h.text).indexOf('fatura no')===0)idx=h.idx;});"
            + "var hc=headCells(g)[idx];var out={idx:idx,headerText:hc?T(hc):'',headerCellWidthPx:hc?Math.round(hc.getBoundingClientRect().width):0,cells:[]};"
            + "rowEls(g).slice(0,10).forEach(function(r,i){var c=cellsOf(r)[idx];if(!c)return;var rc=c.getBoundingClientRect();"
            + "var tw=document.createTreeWalker(c,NodeFilter.SHOW_TEXT);var lines={};var nd;while((nd=tw.nextNode())){if(!nd.textContent.trim())continue;var rg=document.createRange();rg.selectNodeContents(nd);"
            + "Array.from(rg.getClientRects()).forEach(function(qq){if(qq.width>1)lines[Math.round(qq.top/4)]=1;});}"
            + "var icons=Array.from(c.querySelectorAll('vaadin-icon,iron-icon,svg,img')).filter(vis).map(function(e){var qq=e.getBoundingClientRect();"
            + "return {tag:e.localName,leftInCell:Math.round(qq.left-rc.left),rightInCell:Math.round(qq.right-rc.left),w:Math.round(qq.width),fullyInsideCell:(qq.left>=rc.left-1&&qq.right<=rc.right+1)};});"
            + "var clipped=[c].concat(Array.from(c.querySelectorAll('*'))).some(function(e){return e.clientWidth>0&&e.scrollWidth>e.clientWidth+1;});"
            + "out.cells.push({row:i,text:T(c),cellW:Math.round(rc.width),cellH:Math.round(rc.height),textLineCount:Object.keys(lines).length,clipped:clipped,icons:icons});});"
            + "return JSON.stringify(out,null,1);";

    /** Grafik panelini (ya da kapsayicisini) bulur; JSON ve eleman ayri cagrilarda donuyor. */
    private static final String CHART_FIND = "var heads=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return e.children.length<=3&&fold(T(e))==='grafik';});"
            + "var h=heads.length?heads[heads.length-1]:null;var p=h;"
            + "for(var k=0;k<10&&p;k++){if(p.querySelector&&p.querySelector('.highcharts-container,vaadin-chart,svg.highcharts-root,canvas')&&p.getBoundingClientRect().height>120)break;p=p.parentElement;}";
    private static final String CHART_PANEL_JS = CHART_FIND + "return p||null;";
    private static final String CHART_INFO_JS = CHART_FIND
            + "if(!h)return JSON.stringify({heading:null});var hr=h.getBoundingClientRect();var row=h.parentElement;"
            + "function R(e){var x=e.getBoundingClientRect();return [Math.round(x.left),Math.round(x.top),Math.round(x.width),Math.round(x.height)];}"
            + "var out={headingTag:h.localName,headingClass:h.className,headingRect:R(h),headerRowHtml:(row?row.outerHTML:'').replace(/\\s+/g,' ').substring(0,900)};"
            + "var icons=Array.from((p||document).querySelectorAll('vaadin-icon,iron-icon,svg,[class*=\"chevron\"],[class*=\"toggle\"],[class*=\"arrow\"]')).filter(vis).filter(function(e){var x=e.getBoundingClientRect();"
            + "return x.top<hr.bottom+8&&x.bottom>hr.top-8&&!e.closest('.highcharts-container');}).map(function(e){return e.localName+'.'+(e.getAttribute('class')||'')+'@'+R(e).join(',');});"
            + "out.headerIcons=icons;"
            + "if(p){out.panelRect=R(p);var lg=p.querySelector('.highcharts-legend');"
            + "if(lg){var lr=lg.getBoundingClientRect();out.legendRect=R(lg);out.legendText=T(lg);"
            + "out.legendVsHeading={dxFromHeadingRight:Math.round(lr.left-hr.right),dyFromHeadingTop:Math.round(lr.top-hr.top),sameRowAsHeading:Math.abs((lr.top+lr.height/2)-(hr.top+hr.height/2))<hr.height};}"
            + "var pts=Array.from(p.querySelectorAll('.highcharts-point')).filter(vis);var fills={};pts.forEach(function(e){var s=getComputedStyle(e);var kk=(e.getAttribute('fill')||'')+' | computed='+s.fill;fills[kk]=(fills[kk]||0)+1;});out.pointFills=fills;"
            + "out.legendItems=Array.from(p.querySelectorAll('.highcharts-legend-item')).map(function(e){var rr=e.querySelector('rect,path');return T(e)+' fill='+(rr?(rr.getAttribute('fill')||getComputedStyle(rr).fill):'');});"
            + "out.patternCount=p.querySelectorAll('pattern').length;out.urlFillCount=p.querySelectorAll('[fill^=\"url(\"]').length;"
            + "out.chartKind=p.querySelector('vaadin-chart')?'vaadin-chart':(p.querySelector('canvas')?'canvas':'svg');}"
            + "return JSON.stringify(out,null,1);";

    private void elementShot(String name, Object el) throws IOException {
        if (el instanceof WebElement) {
            Files.copy(((WebElement) el).getScreenshotAs(OutputType.FILE).toPath(), OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void gridToTop() {
        L("var g=G();if(g){g.scrollIntoView({block:'start'});g.scrollToIndex(0);var t=g.shadowRoot.querySelector('#table');if(t)t.scrollLeft=0;}");
        ReproKit.sleep(700);
    }

    /** Sayfa ve tum kaydirilabilir kapsayicilar en uste: navbar butonlari tiklanabilir olsun. */
    private void pageTop() {
        kit.js("window.scrollTo(0,0);Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollTop>0&&e.localName!=='vaadin-grid'&&!e.closest('vaadin-grid')){e.scrollTop=0;}});return 1;");
        ReproKit.sleep(700);
    }

    /** Grafik/Ozet kaniti: alta kaydir, tam ekran + panel goruntusu + olcum JSON. */
    private void chartProof(StringBuilder sb, String prefix) throws Exception {
        kit.js("window.scrollTo(0,document.body.scrollHeight);Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){e.scrollTop=e.scrollHeight;}}});return 1;");
        ReproKit.sleep(1800);
        snap(prefix + "_alt");
        Object panel = L(CHART_PANEL_JS);
        if (panel instanceof WebElement) {
            kit.js("arguments[0].scrollIntoView({block:'center'});", panel);
            ReproKit.sleep(900);
            elementShot(prefix + "_grafik", panel);
        }
        String info = Ls(CHART_INFO_JS);
        kit.writeText(OUT.resolve(prefix + "_grafik_olcum.txt"), info);
        sb.append("GRAFIK OLCUMU (").append(prefix).append("_grafik_olcum.txt): ").append(ReproKit.abbreviate(info.replace("\n", " "), 1800)).append(NL);
        kit.note("Grafik olcumu: " + ReproKit.abbreviate(info.replace("\n", " "), 600));
    }

    // ================================================================== #6333 YUKLENMISLER

    @When("[S134G10] yuklenmisler ekrani kaniti")
    public void yuklenmisler() throws Exception {
        st("#6333 Yuklenmisler: duzeltme kaniti + tablo islevleri", false, () -> {
            openScreen("yuklenmisler");
            capture("yuklenmisler", "-", "6333_yuklenmisler", true);
            StringBuilder sb = new StringBuilder("# #6333 Yuklenmisler DUZELTME + TABLO FONKSIYONLARI (firma 998)" + NL);
            try {
                sub(sb, "fatura no", () -> {
                    gridToTop();
                    String m = Ls(FATURA_NO_JS);
                    kit.writeText(OUT.resolve("6333_fatura_no_olcum.txt"), m);
                    sb.append("FATURA NO OLCUMU: ").append(ReproKit.abbreviate(m.replace("\n", " "), 2200)).append(NL);
                    elementShot("6333_fatura_no_yakin", L("return G();"));
                });
                sub(sb, "grafik", () -> chartProof(sb, "6333_yuklenmisler"));
                gridToTop();
                Map<String, String> d = new java.util.LinkedHashMap<>();
                final String w = UP_FROM + DATE_1M;
                d.put("fatura no", "SELECT count(DISTINCT i.invoiceno) " + w);
                d.put("fatura tarihi", "SELECT count(DISTINCT " + String.format(TR_DATE, "i.invoicedate") + ") " + w);
                d.put("vade tarihi", "SELECT count(DISTINCT i.duedate) " + w);
                d.put("fatura tutari", "SELECT count(DISTINCT i.payableamount) " + w);
                d.put("iskonto edilebilir kalan tutar", "SELECT count(DISTINCT i.remainingamount) " + w);
                d.put("teklif talebi sayisi", "SELECT count(DISTINCT i.auctioncount) " + w);
                d.put("lehtar", "SELECT count(DISTINCT i.customername) " + w);
                d.put("il", "SELECT count(DISTINCT coalesce(i.customercityname,'')) " + w);
                d.put("yukleme tarihi", "SELECT count(DISTINCT " + String.format(TR_DT, "i.uploadedon") + ") " + w);
                String[][] sorts = {
                    {"fatura no", "text", "SELECT min(i.invoiceno) " + w, "SELECT max(i.invoiceno) " + w},
                    {"yukleme tarihi", "text", "SELECT " + String.format(TR_DT, "min(i.uploadedon)") + " " + w, "SELECT " + String.format(TR_DT, "max(i.uploadedon)") + " " + w},
                    {"fatura tutari", "amount", "SELECT min(i.payableamount) " + w, "SELECT max(i.payableamount) " + w}};
                tableSuite(sb, "6333", "SELECT count(*) " + w, "SELECT count(*) " + UP_FROM + DATE_1M_ALT, "SELECT count(*) " + UP_FROM, d,
                        "teklif talebi sayisi", "0", "0", "SELECT count(*) " + w + " AND i.auctioncount=0", "0", sorts, "indir", "fatura no");
            } finally {
                flush(sb, "6333_tablo_fonksiyonlari.txt");
            }
        });
    }

    // ================================================================== #6337 ARSIVDEKILER

    @When("[S134G10] arsivdekiler ekrani kaniti")
    public void arsivdekiler() throws Exception {
        st("#6337 Arsivdekiler: ekran + tablo islevleri", false, () -> {
            openScreen("arsivdekiler");
            capture("arsivdekiler", "-", "6337_arsivdekiler", true);
            StringBuilder sb = new StringBuilder("# #6337 Arsivdekiler TABLO FONKSIYONLARI (firma 998)" + NL);
            try {
                sub(sb, "grafik", () -> chartProof(sb, "6337_arsivdekiler"));
                gridToTop();
                final String w = AR_FROM + DATE_1M;
                Map<String, String> d = new java.util.LinkedHashMap<>();
                d.put("fatura no", "SELECT count(DISTINCT i.invoiceno) " + w);
                d.put("fatura tarihi", "SELECT count(DISTINCT " + String.format(TR_DATE, "i.invoicedate") + ") " + w);
                d.put("vade tarihi", "SELECT count(DISTINCT i.duedate) " + w);
                d.put("fatura tutari", "SELECT count(DISTINCT i.payableamount) " + w);
                d.put("lehtar", "SELECT count(DISTINCT i.customername) " + w);
                d.put("bordro no", "SELECT count(DISTINCT a.referenceno) " + w);
                String lehtar = "";
                try {
                    List<Map<String, String>> g = kit.db("SELECT i.customername AS nm, count(*) AS n " + w + " GROUP BY 1 HAVING count(*)>1 ORDER BY 2 ASC LIMIT 1");
                    if (!g.isEmpty()) {
                        lehtar = g.get(0).get("nm");
                    }
                } catch (Throwable t) {
                    kit.note("lehtar secimi SQL hata: " + t);
                }
                String[][] sorts = {
                    {"fatura no", "text", "SELECT min(i.invoiceno) " + w, "SELECT max(i.invoiceno) " + w},
                    {"fatura tarihi", "text", "SELECT " + String.format(TR_DATE, "min(i.invoicedate)") + " " + w, "SELECT " + String.format(TR_DATE, "max(i.invoicedate)") + " " + w},
                    {"fatura tutari", "amount", "SELECT min(i.payableamount) " + w, "SELECT max(i.payableamount) " + w}};
                tableSuite(sb, "6337", "SELECT count(*) " + w, "SELECT count(*) " + AR_FROM + DATE_1M_ALT, "SELECT count(*) " + AR_FROM, d,
                        lehtar.isEmpty() ? null : "lehtar", lehtar.isEmpty() ? null : ReproKit.fold(lehtar), null,
                        "SELECT count(*) " + w + " AND i.customername='" + q(lehtar) + "'", lehtar, sorts, "indir", "fatura no");
            } finally {
                flush(sb, "6337_tablo_fonksiyonlari.txt");
            }
        });
    }

    // ================================================================== #6339 DOGRUDAN TAHSILAT SISTEMI

    @When("[S134G10] dogrudan tahsilat ekrani kaniti")
    public void dogrudanTahsilatSistemi() throws Exception {
        st("#6339 Dogrudan Tahsilat Sistemi: ekran + tablo islevleri", false, () -> {
            openScreen("dogrudan tahsilat sistemi");
            capture("dogrudan tahsilat sistemi", "-", "6339_dogrudan_tahsilat", true);
            StringBuilder sb = new StringBuilder("# #6339 Dogrudan Tahsilat Sistemi TABLO FONKSIYONLARI (firma 998)" + NL);
            try {
                int base0 = totalRows();
                String from = "FROM dts t WHERE t.companyid=998";
                String[][] variants = {
                    {"createdon", " AND t.createdon >= date_trunc('day', now()) - interval '7 days'"},
                    {"startedon", " AND t.startedon >= now() - interval '7 days'"},
                    {"valordate", " AND t.valordate >= now() - interval '7 days'"}};
                String win = variants[0][1];
                StringBuilder vs = new StringBuilder();
                boolean found = false;
                for (String[] v : variants) {
                    String c = dbn("SELECT count(*) " + from + v[1]);
                    vs.append(v[0]).append('=').append(c).append(' ');
                    if (!found && String.valueOf(base0).equals(c)) {
                        win = v[1];
                        found = true;
                        vs.append("(ESLESTI) ");
                    }
                }
                fn(sb, "F0a", "Baslama Tarihi son 7 gun: DB tarih kolonu eslemesi", "grid satir=" + base0, "DB adaylari: " + vs, "-", found ? "OK" : "GOZLEM (hicbir aday esit degil)");
                final String w = from + win;
                Map<String, String> d = new java.util.LinkedHashMap<>();
                d.put("dts no", "SELECT count(DISTINCT t.referenceno) " + w);
                d.put("islem durumu", "SELECT count(DISTINCT t.status) " + w);
                d.put("toplam tutar", "SELECT count(DISTINCT t.dtsamount) " + w);
                String amt = "";
                try {
                    List<Map<String, String>> g = kit.db("SELECT t.dtsamount AS a, count(*) AS n " + w + " GROUP BY 1 HAVING count(*)>1 ORDER BY 2 ASC LIMIT 1");
                    if (!g.isEmpty()) {
                        amt = g.get(0).get("a");
                    }
                } catch (Throwable t) {
                    kit.note("tutar secimi SQL hata: " + t);
                }
                String amtDigits = amt.isEmpty() ? "" : new java.math.BigDecimal(amt).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace(".", "");
                String[][] sorts = {
                    {"dts no", "text", "SELECT min(t.referenceno) " + w, "SELECT max(t.referenceno) " + w},
                    {"toplam tutar", "amount", "SELECT min(t.dtsamount) " + w, "SELECT max(t.dtsamount) " + w},
                    {"donem", "text", null, null}};
                tableSuite(sb, "6339", "SELECT count(*) " + w, null, "SELECT count(*) " + from, d,
                        amt.isEmpty() ? null : "toplam tutar", null, amtDigits,
                        "SELECT count(*) " + w + " AND t.dtsamount=" + (amt.isEmpty() ? "0" : amt), amt, sorts, null, "dts no");
            } finally {
                flush(sb, "6339_tablo_fonksiyonlari.txt");
            }
        });
    }

    // ================================================================== #6342 BAYI LIMITLERI (VESTEL, company 403)

    @When("[S134G10] bayi limitleri ekrani kaniti")
    public void bayiLimitleri() throws Exception {
        st("#6342 Bayi Limitleri: ekran + tablo islevleri (Vestel)", false, () -> {
            openScreen("bayi limitleri");
            capture("bayi limitleri", "-", "6342_bayi_limitleri", true);
            StringBuilder sb = new StringBuilder("# #6342 Bayi Limitleri TABLO FONKSIYONLARI (firma 403 VESTEL)" + NL);
            try {
                final String w = "FROM dealerlimit dl JOIN dealer d ON d.id=dl.dealerid LEFT JOIN companyfactoring cf ON cf.id=dl.companyfactoringid LEFT JOIN factoring f ON f.id=cf.factoringid WHERE d.companyid=403";
                Map<String, String> dd = new java.util.LinkedHashMap<>();
                dd.put("bayi unvani", "SELECT count(DISTINCT d.name) " + w);
                dd.put("finansal kurum", "SELECT count(DISTINCT f.name) " + w);
                dd.put("sozlesme tarihi", "SELECT count(DISTINCT dl.contractdate) " + w);
                dd.put("guncelleme tarihi", "SELECT count(DISTINCT " + String.format(TR_DT, "dl.updatedon") + ") " + w);
                dd.put("etkin", "SELECT count(DISTINCT dl.active) " + w);
                dd.put("fk durumu", "SELECT count(DISTINCT coalesce(dl.factoringstatus,'')) " + w);
                dd.put("dbs limit tutari", "SELECT count(DISTINCT dl.dbslimitamount) " + w);
                String[][] sorts = {
                    {"bayi unvani", "text", "SELECT min(d.name) " + w, "SELECT max(d.name) " + w},
                    {"sozlesme tarihi", "text", "SELECT to_char(min(dl.contractdate),'DD.MM.YYYY') " + w, "SELECT to_char(max(dl.contractdate),'DD.MM.YYYY') " + w},
                    {"dbs limit tutari", "amount", "SELECT min(dl.dbslimitamount) " + w, "SELECT max(dl.dbslimitamount) " + w}};
                tableSuite(sb, "6342", "SELECT count(*) " + w, null, "SELECT count(*) " + w, dd,
                        "finansal kurum", "akbank", null, "SELECT count(*) " + w + " AND f.name ILIKE 'Akbank%'", "Akbank", sorts, "indir", "bayi unvani");
            } finally {
                flush(sb, "6342_tablo_fonksiyonlari.txt");
            }
        });
    }


    // ================================================================== ESKI (Legacy) KABUK KANITI — ayar DEGISTIRILMEZ

    private static final String LEGACY_DUMP_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var o={};o.url=location.href;o.title=document.title;"
            + "o.bodyText=T(document.body).substring(0,2500);"
            + "o.buttons=Array.from(document.querySelectorAll('vaadin-button,button,a[download],vaadin-menu-bar-button')).filter(vis).map(function(e){var r=e.getBoundingClientRect();var cs=getComputedStyle(e);"
            + "return {tag:e.localName,text:T(e).substring(0,60),theme:e.getAttribute('theme')||'',cls:(e.getAttribute('class')||'').substring(0,80),bg:cs.backgroundColor,color:cs.color,border:cs.border,radius:cs.borderRadius,rect:[Math.round(r.left),Math.round(r.top),Math.round(r.width),Math.round(r.height)]};});"
            + "o.fields=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-combo-box,vaadin-select,vaadin-date-picker,vaadin-multi-select-combo-box,vaadin-checkbox,vaadin-number-field,vaadin-big-decimal-field')).filter(vis).map(function(e){var r=e.getBoundingClientRect();return e.localName+'[label='+(e.getAttribute('label')||e.label||'')+'|ph='+(e.getAttribute('placeholder')||'')+'|val='+String(e.value||'').substring(0,30)+']@'+Math.round(r.left)+','+Math.round(r.top);});"
            + "o.menuTexts=Array.from(document.querySelectorAll('vaadin-side-nav-item,vaadin-tab,vaadin-menu-bar-item,[class*=\"menu\"] a,[class*=\"menu\"] button,[role=\"menuitem\"],[role=\"tab\"]')).filter(vis).map(function(e){return T(e).substring(0,40);}).filter(function(x,i,a){return x&&a.indexOf(x)===i;}).slice(0,60);"
            + "var gs=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis);o.gridCount=gs.length;"
            + "o.grids=gs.map(function(g){var cells=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){var r=c.getBoundingClientRect();return {t:T(c).substring(0,60),l:Math.round(r.left),top:Math.round(r.top),w:Math.round(r.width),sw:c.scrollWidth,cw:c.clientWidth};}).filter(function(c){return c.t.length>0||c.w>0;});"
            + "var tops=cells.map(function(c){return c.top;}).filter(function(x,i,a){return a.indexOf(x)===i;}).sort(function(a,b){return a-b;});"
            + "var headerTop=tops.length?tops[0]:0;var gr=g.getBoundingClientRect();"
            + "return {rect:[Math.round(gr.left),Math.round(gr.top),Math.round(gr.width),Math.round(gr.height)],pageSize:g.pageSize,size:g.size,headers:cells.filter(function(c){return c.top===headerTop;}),firstRows:cells.filter(function(c){return c.top!==headerTop;}).slice(0,40),clippedCells:cells.filter(function(c){return c.sw>c.cw+1;}).length};});"
            + "o.download=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return e.children.length<=3&&(fold(T(e)).indexOf('indir')>=0||fold(T(e)).indexOf('excel')>=0);}).map(function(e){return e.localName+':'+T(e).substring(0,50);}).slice(0,10);"
            + "o.paging=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){var t=fold(T(e));return e.children.length<=6&&t.length<60&&t.indexOf('sayfa')>=0;}).map(function(e){return e.localName+':'+T(e).substring(0,60);}).slice(0,8);"
            + "return JSON.stringify(o,null,1);";

    private static final String LEGACY_FIND_JS = "var t=arguments[0];var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.innerText||e.textContent)===t;});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c[0];";

    @When("[S134G10] firma 998 gecilir eski kabuk")
    public void firmaGecEski() throws Exception {
        st("Firma gecisi: 998 (ESKI KABUK, ayar degismez)", true, () -> switchFirm(FIRMS[0], false));
    }

    @When("[S134G10] firma vestel gecilir eski kabuk")
    public void firmaVestelEski() throws Exception {
        st("Firma gecisi: 403 Vestel (ESKI KABUK, ayar degismez)", true, () -> switchFirm(FIRMS[1], false));
    }

    private boolean legacyMenuClick(String fold) {
        for (int pass = 0; pass < 4; pass++) {
            Object el = kit.js(LEGACY_FIND_JS, fold);
            if (el != null) {
                kit.note("Eski menu ogesi bulundu: " + fold + " (deneme " + pass + ")");
                return kit.clickElementFrom(LEGACY_FIND_JS, fold);
            }
            Object opened = kit.js("var n=0;Array.from(document.querySelectorAll('[aria-expanded=\"false\"]')).filter(vis).forEach(function(e){try{e.click();n++;}catch(x){}});return n;");
            kit.note("Menu ogesi yok (" + fold + "); kapali grup acildi: " + opened + " / gorunur menu: "
                    + kit.js("return Array.from(document.querySelectorAll('vaadin-side-nav-item,vaadin-tab,[role=\"menuitem\"],[role=\"tab\"],[class*=\"menu\"] a,[class*=\"menu\"] span')).filter(vis).map(function(e){return (e.innerText||e.textContent||'').trim().substring(0,30);}).filter(function(x,i,a){return x&&a.indexOf(x)===i;}).join(' | ');"));
            ReproKit.sleep(1200);
        }
        return false;
    }

    private void captureLegacy(String menu, String file) throws Exception {
        Assert.assertTrue(legacyMenuClick(menu), "Eski kabukta menu bulunamadi: " + menu);
        ReproKit.sleep(2500);
        waitIdle(40);
        waitGridData(30);
        ReproKit.sleep(1500);
        d().manage().window().setSize(new Dimension(1920, 1080));
        ReproKit.sleep(800);
        snap(file);
        StringBuilder sb = new StringBuilder();
        sb.append("MENU=").append(menu).append(" KABUK=ESKI (Legacy)").append(NL).append("FIRMA=").append(curFirm).append(NL)
                .append("isNewShell=").append(isNewShell()).append(NL).append("NEW_SHELL_USER_TYPES(DB)=").append(shellDb()).append(NL)
                .append("=== ESKI EKRAN DOM/OLCUM ===").append(NL).append(kit.js(LEGACY_DUMP_JS)).append(NL);
        kit.writeText(OUT.resolve(file + "_dom.txt"), sb.toString());
        kit.progress("ESKI EKRAN KANITI: " + file);
    }

    @When("[S134G10] eski dogrudan tahsilat ekrani kaniti")
    public void eskiDts() throws Exception {
        st("#6339 ESKI Dogrudan Tahsilat Sistemi (Legacy) ekran kaniti", true, () -> captureLegacy("dogrudan tahsilat sistemi", "6339_eski"));
    }

    @When("[S134G10] eski bayi limitleri ekrani kaniti")
    public void eskiBayi() throws Exception {
        st("#6342 ESKI Bayi Limitleri (Legacy) ekran kaniti", true, () -> captureLegacy("bayi limitleri", "6342_eski"));
    }

    @When("[S134G10] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' onceki='" + prevShellVal + "'");
        });
    }

    @Then("[S134G10] DB read-back ve degerlendirme")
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
