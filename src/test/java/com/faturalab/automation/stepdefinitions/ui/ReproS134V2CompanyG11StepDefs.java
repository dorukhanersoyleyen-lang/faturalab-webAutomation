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
 * Sprint 134 QA Grup 11 (filtre dialoglari): Yuklenmisler (#6333) / Arsivdekiler (#6337) / Dogrudan Tahsilat (#6339) / Bayi Limitleri (#6342)
 * yeni kabuk kaniti + tablo islevleri. Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile geri alinir.
 * DB'ye veri yazilmaz; yalniz global kabuk ayari gecici degisir.
 */
public class ReproS134V2CompanyG11StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup11");
    private static final Path DL_OUT = OUT.resolve("_indirilen");
    private static final Path DOWNLOADS = Paths.get(System.getProperty("user.home"), "Downloads");
    private static final String NL = System.lineSeparator();
    private static final long COMPANY_ID = 998L;
    private static final long USER_ID = 1634L;
    private static final String TAX = "4050604050";
    private static final String QA_FILTER = "QA-S134G7";
    private static final String QA_ALIAS = "QA-S134G7-ALIAS";
    private static final String[][] FIRMS = {{"56", "CDE Constr", "cde construction"}, {"403", "VESTEL T", "vestel ticaret a.s. istanbul sube"}};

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

    @Before(value = "@repro-s134-v2-company-g11", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g11.md"));
        kit.prepare("s134-v2-company-g10 " + sc.getName(), false);
        Files.createDirectories(OUT);
        Files.createDirectories(DL_OUT);
        seq = 0;
        rolledBack = false;
        try (InputStream in = ReproS134V2CompanyG11StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g11", order = 50000)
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

    @When("[S134G11] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G11] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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

    @When("[S134G11] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (Test Otomasyon Sadece Tedarikci)", true, () -> switchFirm(FIRMS[0]));
    }

    @When("[S134G11] firma vestel gecilir")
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
        return "dosya=" + got.getFileName() + " | " + info + " | Downloads'tan grup11/_indirilen'e tasindi";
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

    private static final String LEAF_JS = "return Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return e.children.length===0;}).map(function(e){return fold(e.textContent);})"
            + ".filter(function(x,i,a){return x&&x.length<40&&a.indexOf(x)===i;}).slice(0,150).join(' | ');";

    private boolean legacyMenuClick(String fold) {
        String[] groups = {"yonetim paneli", "dogrudan tahsilat", "hesap ayarlari", "yonetim paneli"};
        for (int pass = 0; pass < 6; pass++) {
            Object el = kit.js(LEGACY_FIND_JS, fold);
            if (el != null) {
                kit.note("Eski menu ogesi bulundu: " + fold + " (deneme " + pass + ")");
                return kit.clickElementFrom(LEGACY_FIND_JS, fold);
            }
            String g = groups[pass % groups.length];
            boolean gc = kit.js(LEGACY_FIND_JS, g) != null && kit.clickElementFrom(LEGACY_FIND_JS, g);
            Object opened = kit.js("var n=0;Array.from(document.querySelectorAll('[aria-expanded=\"false\"]')).filter(vis).forEach(function(e){try{e.click();n++;}catch(x){}});return n;");
            kit.note("Menu ogesi yok (" + fold + "); ust grup '" + g + "' tiklandi=" + gc + " genisletilen=" + opened + " / gorunur metinler: " + kit.js(LEAF_JS));
            ReproKit.sleep(1500);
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

    // ================================================================== G11: FILTRE DIALOGU YARDIMCILARI

    /** Checkbox bolumleri: allCb("tum x") = "Tum X" kutusu, secItems(lf,nf) = iki "Tum" kutusu arasindaki deger kutulari. */
    private static final String CB_LIB = "var IDX={'tum alicilar':0,'tum bayiler':0,'tum finansal kurumlar':1,'tum islem tipleri':1,'tum para birimleri':2,'tum fk durumu':2};"
            + "function alls(){return Array.from(o.querySelectorAll('vaadin-checkbox')).filter(function(c){return !c.closest('.dsn-checkbox-group')&&!(c.textContent||'').trim();});}"
            + "function grp(i){var g=Array.from(o.querySelectorAll('.dsn-checkbox-group'))[i];return g?Array.from(g.querySelectorAll('vaadin-checkbox')):[];}"
            + "function allCb(lf){return alls()[IDX[lf]]||null;}"
            + "function secItems(lf,nf){return grp(IDX[lf]);}";

    private static final String AMT_JS = "var tfs=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis).filter(function(e){var p=fold(e.placeholder||'');return p!=='filtre adi giriniz'&&p!=='ara';});";

    private static final String DLG_STATE_JS = OV + "if(!o)return 'OVERLAY YOK';var r={};"
            + "r.metinAlanlari=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis).map(function(e){return '['+(e.placeholder||'')+'='+(e.value||'')+']';}).join('');"
            + "r.combolar=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis).map(function(e){return '['+(e.placeholder||'')+'='+((e.inputElement?e.inputElement.value:e.value)||'')+']';}).join('');"
            + "r.tarihler=Array.from(o.querySelectorAll('vaadin-date-picker')).filter(vis).map(function(e){return '['+((e.inputElement?e.inputElement.value:'')||e.value||'')+']';}).join('');"
            + "r.radyolar=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(vis).map(function(e){return fold(e.textContent)+(e.checked?'(X)':'');}).join('; ');"
            + "r.kutular=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).map(function(e){return (fold(e.textContent)||'_')+(e.checked?'(X)':'(-)');}).join('; ');"
            + "r.butonlar=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return '['+(b.textContent||'').replace(/\\s+/g,' ').trim()+(b.disabled?',PASIF':'')+(b.getAttribute('aria-pressed')?',pressed='+b.getAttribute('aria-pressed'):'')+']';}).join('');"
            + "return JSON.stringify(r);";

    private static final String BLOCK_WL2 = "(SELECT b.taxnumber FROM buyer b JOIN whitelabelbuyer w ON w.buyerid=b.id)";
    private static final String QA11 = "QA-S134G11";
    private static final String QA11D = "QA-S134G11-D";
    private static final String AR56 = "FROM invoice i LEFT JOIN auction a ON a.id=i.currentauctionid LEFT JOIN auctionoffer o ON o.id=a.acceptedofferid WHERE i.companyid=56 AND i.active AND (i.completed OR i.expired)"
            + " AND i.customerid NOT IN " + BLOCK_WL2;
    private static final String AR56_1M = AR56 + " AND i.uploadedon > now() - interval '1 month'";
    private static final String DL403 = "FROM dealerlimit dl JOIN dealer d ON d.id=dl.dealerid LEFT JOIN companyfactoring cf ON cf.id=dl.companyfactoringid LEFT JOIN factoring f ON f.id=cf.factoringid WHERE d.companyid=403";
    private static final String NAME_FIELD_JS = OV + "var tf=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis).filter(function(e){return fold(e.placeholder||'')==='filtre adi giriniz';})[0];return tf?(tf.inputElement||tf.querySelector('input')):null;";

    private void flush(StringBuilder sb, String file) {
        kit.writeText(OUT.resolve(file), sb.toString());
        kit.progress(file + " yazildi");
    }

    private boolean ovClick(String js, Object... a) {
        return kit.clickElementFromPolled(5, OV + CB_LIB + js, a);
    }

    private Object ovEl(String js, Object... a) {
        return kit.js(OV + CB_LIB + js, a);
    }

    private String dlgState() {
        return String.valueOf(kit.js(DLG_STATE_JS));
    }

    private int gridCount() {
        waitIdle(30);
        ReproKit.sleep(900);
        return totalRows();
    }

    private String tagsNow() {
        return Ls("return JSON.stringify(navTags())+' temizleVar='+!!clearAllBtn();");
    }

    /** Dialogu ac; acilmadiysa false. */
    private boolean openDlg(StringBuilder sb, String code) {
        if (overlayOpen()) {
            return true;
        }
        pageTop();
        return openTopFilter(sb, code);
    }

    private boolean clickApply() {
        boolean ok = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
        boolean closed = waitFor(OV + "return !o;", 15);
        if (!closed) {
            kit.note("Uygula sonrasi dialog kapanmadi; toast=" + kit.toasts() + " durum=" + dlgState());
        }
        waitIdle(30);
        ReproKit.sleep(1200);
        return ok && closed;
    }

    /** Dialogun kendi "Temizle" dugmesi (1. = kayitli filtre secimini ve alanlari temizler). */
    private boolean clickDlgClear() {
        return kit.clickElementFrom(OV_BTN_EXACT, "temizle");
    }

    /** Aksiyon sonrasi varsayilan duruma don: dialogu ac, Temizle, Uygula. */
    private int resetDefault(StringBuilder sb) {
        if (!openDlg(sb, "R")) {
            return -1;
        }
        clickDlgClear();
        ReproKit.sleep(700);
        clickApply();
        return gridCount();
    }

    private boolean setAmount(int idx, String val) {
        Object el = ovEl(AMT_JS + "var t=tfs[arguments[0]];return t?(t.inputElement||t.querySelector('input')):null;", idx);
        if (!(el instanceof WebElement)) {
            return false;
        }
        setValue((WebElement) el, val);
        ReproKit.sleep(350);
        return true;
    }

    private boolean pickRadio(String labelFold) {
        return ovClick("var t=arguments[0];var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(vis).filter(function(e){return fold(e.textContent)===t;})[0];if(r)r.scrollIntoView({block:'center'});return r||null;", labelFold);
    }

    private Boolean allState(String lf) {
        Object s = ovEl("var c=allCb(arguments[0]);return c?!!c.checked:null;", lf);
        return s instanceof Boolean ? (Boolean) s : null;
    }

    /** Bolum deger kutulari: etiket ve isaret durumu. */
    private List<String[]> secList(String lf, String nf) {
        String s = String.valueOf(ovEl("return secItems(arguments[0],arguments[1]).map(function(c){return fold(c.textContent)+'§'+(c.checked?1:0);}).join('\\n');", lf, nf == null ? "" : nf));
        List<String[]> out = new ArrayList<>();
        for (String line : s.split("\n")) {
            String[] a = line.split("§", 2);
            if (a.length == 2 && !a[0].isEmpty()) {
                out.add(a);
            }
        }
        return out;
    }

    private boolean tickAll(String lf, boolean want) {
        Boolean cur = allState(lf);
        if (cur == null) {
            kit.note("tickAll: 'Tum' kutusu bulunamadi: " + lf);
            return false;
        }
        for (int attempt = 0; attempt < 3 && cur != want; attempt++) {
            if (attempt == 0) {
                ovClick("var c=allCb(arguments[0]);if(c)c.scrollIntoView({block:'center'});return c;", lf);
            } else if (attempt == 1) {
                ovEl("var c=allCb(arguments[0]);if(c)c.click();return !!c;", lf);
            } else {
                ovEl("var c=allCb(arguments[0]);if(c){c.checked=arguments[1];c.dispatchEvent(new CustomEvent('checked-changed',{detail:{value:arguments[1]}}));}return !!c;", lf, want);
            }
            ReproKit.sleep(1000);
            cur = allState(lf);
        }
        int groups = Integer.parseInt(String.valueOf(ovEl("return o.querySelectorAll('.dsn-checkbox-group').length;")));
        kit.note("tickAll " + lf + " -> istenen=" + want + " durum=" + cur + " grupSayisi=" + groups + " liste=" + secList(lf, null).size());
        return cur == want;
    }

    /** Liste kutusunu istenen duruma getir (dogrulamali). */
    private void setItem(String lf, int i, boolean want) {
        for (int attempt = 0; attempt < 3; attempt++) {
            List<String[]> items = secList(lf, null);
            if (i >= items.size() || "1".equals(items.get(i)[1]) == want) {
                return;
            }
            if (attempt == 0) {
                ovClick("var c=secItems(arguments[0])[arguments[1]];if(c)c.scrollIntoView({block:'center'});return c||null;", lf, i);
            } else {
                ovEl("var c=secItems(arguments[0])[arguments[1]];if(c)c.click();return !!c;", lf, i);
            }
            ReproKit.sleep(450);
        }
    }

    /** Bolumde yalniz `contains` iceren degeri isaretli birak. Donus: isaretli kalan etiketler. */
    private String onlyItem(String lf, String nf, String containsFold) {
        tickAll(lf, false);
        ReproKit.sleep(700);
        List<String[]> items = secList(lf, nf);
        for (int i = 0; i < items.size(); i++) {
            setItem(lf, i, items.get(i)[0].contains(containsFold));
        }
        StringBuilder res = new StringBuilder();
        for (String[] it : secList(lf, nf)) {
            if ("1".equals(it[1])) {
                res.append(it[0]).append(" ; ");
            }
        }
        return res.toString();
    }

    private String secSummary(String lf, String nf) {
        List<String[]> items = secList(lf, nf);
        long chk = items.stream().filter(x -> "1".equals(x[1])).count();
        return "tum=" + allState(lf) + " deger=" + items.size() + " secili=" + chk + " ilk6=" + items.stream().limit(6).map(x -> x[0]).collect(Collectors.joining("/"));
    }

    /** Donem combolari (kayitli filtre combosu haric) secenekleri. */
    private String comboOptions(int idx) {
        kit.js(OV + "var cs=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis);var c=cs[arguments[0]+1];if(c){c.scrollIntoView({block:'center'});c.opened=true;}return !!c;", idx);
        ReproKit.sleep(900);
        String s = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).map(function(e){return (e.textContent||'').trim();}).join(' ; ');"));
        kit.js(OV + "var cs=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis);var c=cs[arguments[0]+1];if(c)c.opened=false;return 1;", idx);
        ReproKit.sleep(400);
        return s;
    }

    private boolean pickPeriod(int idx, String itemFold) {
        kit.js(OV + "var cs=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis);var c=cs[arguments[0]+1];if(c){c.scrollIntoView({block:'center'});c.opened=true;}return !!c;", idx);
        ReproKit.sleep(900);
        boolean ok = kit.clickElementFromPolled(4, "var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).filter(function(e){return fold(e.textContent)===t;})[0];return it||null;", itemFold);
        ReproKit.sleep(900);
        return ok;
    }

    /** Kayitli filtre combosundan (1. combo) ad ile sec. */
    private boolean pickSaved(String nameFold) {
        kit.js(OV + "var c=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis)[0];if(c){c.opened=true;}return !!c;");
        ReproKit.sleep(900);
        boolean ok = kit.clickElementFromPolled(4, "var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).filter(function(e){return fold(e.textContent).indexOf(t)>=0;})[0];return it||null;", nameFold);
        ReproKit.sleep(1200);
        return ok;
    }

    private String savedComboItems() {
        kit.js(OV + "var c=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis)[0];if(c){c.opened=true;}return !!c;");
        ReproKit.sleep(800);
        String s = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).map(function(e){return (e.textContent||'').trim();}).join(' ; ');"));
        kit.js(OV + "var c=Array.from(o.querySelectorAll('vaadin-combo-box')).filter(vis)[0];if(c)c.opened=false;return 1;");
        ReproKit.sleep(300);
        return s;
    }

    private void dlgShot(String name, StringBuilder sb) throws IOException {
        ReproKit.sleep(600);
        snap(name);
        String dom = dlgState();
        kit.writeText(OUT.resolve(name + "_dom.txt"), "URL=" + d().getCurrentUrl() + NL + "FIRMA=" + curFirm + NL + "DIALOG METNI=" + overlayText() + NL + "DURUM=" + dom + NL
                + "OLCUM=" + kit.js(OV + "if(!o)return '';var p=o.querySelector('[class*=\"dsn-dialog__card\"]')||o.querySelector('[part=\"overlay\"]')||o;var r=p.getBoundingClientRect();var cs=getComputedStyle(p);return 'kart '+Math.round(r.width)+'x'+Math.round(r.height)+' sol='+Math.round(r.left)+' radius='+cs.borderRadius+' bg='+cs.backgroundColor+' | pencere '+window.innerWidth+'x'+window.innerHeight+' sayfaYatayKaydirma='+(document.documentElement.scrollWidth>document.documentElement.clientWidth)+' kartSinif='+(p.className||'');") + NL);
        sb.append("EKRAN: ").append(name).append(".png (dialog durumu: ").append(ReproKit.abbreviate(dom, 900)).append(')').append(NL);
    }

    private static final String X_JS = OV + "if(!o)return null;var x=o.querySelector('[aria-label=\"Kapat\"],[aria-label=\"Close\"],[class*=\"close\"],[class*=\"Close\"]');return x||null;";

    private void closeViaX(StringBuilder sb, String code, String label) {
        Object info = kit.js(OV + "if(!o)return 'OVERLAY YOK';var x=o.querySelector('[aria-label=\"Kapat\"],[aria-label=\"Close\"],[class*=\"close\"],[class*=\"Close\"]');"
                + "return x?(x.localName+'.'+(x.className||'')+' aria='+(x.getAttribute('aria-label')||'')):'X yok';");
        boolean clicked = kit.clickElementFrom(X_JS);
        ReproKit.sleep(900);
        fn(sb, code, label, "X ile dialog kapanir", "X bulundu=" + info + " tiklandi=" + clicked + " dialogAcik=" + overlayOpen(), "-", !overlayOpen() ? "OK" : "FARK");
        if (overlayOpen()) {
            closeDlg();
        }
    }

    private String dbSaved(String name) {
        try {
            List<Map<String, String>> r = kit.db("SELECT filtertype, isdefault, left(filterjsonobject,160) AS js FROM filterrecord WHERE filtername=?", name);
            if (r.isEmpty()) {
                return "0 kayit";
            }
            return r.size() + " kayit: " + r.get(0);
        } catch (Throwable t) {
            return "SQL HATA " + t.getMessage();
        }
    }

    private void deleteSaved(StringBuilder sb, String code, String name) {
        if (!openDlg(sb, code)) {
            return;
        }
        boolean sel = pickSaved(ReproKit.fold(name));
        boolean del = kit.clickElementFrom(OV_BTN_EXACT, "filtreyi sil");
        String toast = kit.pollToast("silindi", 8);
        ReproKit.sleep(1000);
        String after = dbSaved(name);
        fn(sb, code, "Kayitli filtre sil (" + name + ")", "filtre secilir, 'Filtreyi Sil' ile silinir (DB 0)", "secildi=" + sel + " sil tiklandi=" + del + " toast='" + toast + "'", after,
                after.startsWith("0") ? "OK" : "FARK");
        if (overlayOpen()) {
            closeDlg();
        }
    }

    /** Uygula + sayim + DB karsilastirmasi. */
    private int applyAndCompare(StringBuilder sb, String code, String title, String expectedSql, String note) {
        boolean applied = clickApply();
        int n = gridCount();
        String tags = tagsNow();
        String exp = expectedSql == null ? "-" : dbn(expectedSql);
        String res = expectedSql == null ? "GOZLEM" : (String.valueOf(n).equals(exp) ? "OK" : "FARK");
        fn(sb, code, title, expectedSql == null ? "(DB karsiligi yok)" : "satir sayisi DB ile ayni (" + exp + ")",
                "uygula=" + applied + " satir=" + n + " (" + pageInfo() + ") navbar=" + tags + (note.isEmpty() ? "" : " | " + note), "DB=" + exp, res);
        return n;
    }

    /** Kayitli filtre adi alanina yaz + Kaydet. Donus: DB satiri ozeti. */
    private String saveNamed(StringBuilder sb, String code, String name, boolean makeDefault, String what) {
        Object nameField = kit.js(NAME_FIELD_JS);
        if (!(nameField instanceof WebElement)) {
            fn(sb, code, "Kayitli filtre adi alani", "Filtre Adi alani var", "yok", "-", "FARK");
            return "";
        }
        String before = dbSaved(name);
        setValue((WebElement) nameField, name);
        String pressed = "";
        boolean def = false;
        if (makeDefault) {
            def = kit.clickElementFrom(OV_BTN_EXACT, "varsayilan yap");
            ReproKit.sleep(500);
            pressed = String.valueOf(kit.js(OV + "var b=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)==='varsayilan yap';})[0];return b?(b.getAttribute('aria-pressed')+' theme='+(b.getAttribute('theme')||'')):'yok';"));
        }
        boolean saved = kit.clickElementFrom(OV_BTN_EXACT, "kaydet");
        String toast = kit.pollToast("kaydedildi", 8);
        ReproKit.sleep(1000);
        String after = dbSaved(name);
        fn(sb, code, "Kayitli filtre kaydet (" + what + (makeDefault ? ", Varsayilan Yap" : "") + ")", "filtre kaydedilir (DB'de 1 satir" + (makeDefault ? ", isdefault=true" : "") + ")",
                "kaydet=" + saved + (makeDefault ? " varsayilan tiklandi=" + def + " durum=" + pressed : "") + " toast='" + toast + "' kayit listesi=" + savedComboItems(), "once=" + before + " sonra=" + after,
                after.startsWith("1") && (!makeDefault || after.contains("True")) ? "OK" : "FARK");
        return after;
    }

    // ------------------------------------------------------------------ firma gecisleri

    @When("[S134G11] firma cde gecilir")
    public void firmaCde() throws Exception {
        st("Firma gecisi: 56 (CDE Construction)", true, () -> switchFirm(FIRMS[0]));
    }

    @When("[S134G11] firma cde gecilir eski kabuk")
    public void firmaCdeEski() throws Exception {
        st("Firma gecisi: 56 (ESKI KABUK, ayar degismez)", true, () -> switchFirm(FIRMS[0], false));
    }

    @When("[S134G11] firma vestel gecilir eski kabuk")
    public void firmaVestelEski() throws Exception {
        st("Firma gecisi: 403 Vestel (ESKI KABUK, ayar degismez)", true, () -> switchFirm(FIRMS[1], false));
    }

    // ------------------------------------------------------------------ ESKI dialog kanitlari

    @When("[S134G11] eski filtre dialogu {string} {string}")
    public void eskiFiltre(String menu, String file) throws Exception {
        st("ESKI filtre dialogu: " + menu, false, () -> {
            StringBuilder sb = new StringBuilder("# ESKI (Legacy) filtre dialogu: " + menu + " (firma " + curFirm + ")" + NL);
            try {
                Assert.assertTrue(legacyMenuClick(menu), "Eski kabukta menu bulunamadi: " + menu);
                ReproKit.sleep(2500);
                waitIdle(40);
                waitGridData(25);
                d().manage().window().setSize(new Dimension(1920, 1080));
                ReproKit.sleep(800);
                sb.append("EKRAN URL=").append(d().getCurrentUrl()).append(NL);
                boolean clicked = kit.clickElementFromPolled(8, LEGACY_FIND_JS, "filtrele");
                if (!clicked) {
                    clicked = kit.clickElementFromPolled(5, "var c=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('filtre')>=0;});return c.length?c[0]:null;");
                }
                ReproKit.sleep(1800);
                waitIdle(20);
                boolean open = overlayOpen();
                sb.append("Filtrele tiklandi=").append(clicked).append(" dialogAcik=").append(open).append(NL);
                if (open) {
                    snap(file);
                    sb.append("DIALOG METNI=").append(overlayText()).append(NL);
                    sb.append("ALANLAR=").append(kit.js(OV_FIELDS)).append(NL).append("BUTONLAR=").append(kit.js(OV_STATE)).append(NL);
                    Object card = kit.js(OV + "if(!o)return '';var p=o.querySelector('[class*=\"dsn-dialog__card\"]')||o.querySelector('[part=\"overlay\"]')||o;var r=p.getBoundingClientRect();var cs=getComputedStyle(p);return 'kart '+Math.round(r.width)+'x'+Math.round(r.height)+' sol='+Math.round(r.left)+' radius='+cs.borderRadius+' bg='+cs.backgroundColor+' | pencere '+window.innerWidth+'x'+window.innerHeight+' sayfaYatayKaydirma='+(document.documentElement.scrollWidth>document.documentElement.clientWidth)+' kartSinif='+(p.className||'');");
                    sb.append("OLCUM=").append(card).append(NL);
                    closeDlg();
                } else {
                    snap(file + "_dialogsuz");
                    sb.append("Dialog acilmadi; sayfa metni=").append(ReproKit.abbreviate(String.valueOf(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').substring(0,500);")), 500)).append(NL);
                }
            } finally {
                kit.writeText(OUT.resolve(file + "_dom.txt"), sb.toString());
                kit.progress("ESKI DIALOG KANITI: " + file);
            }
        });
    }

    // ------------------------------------------------------------------ #6289 ARSIVDEKILER

    @When("[S134G11] arsivdekiler filtre dialogu")
    public void arsivdekilerFiltre() throws Exception {
        st("#6289 Arsivdekiler filtre dialogu (CompanyFilterDialogV2)", false, () -> {
            openScreen("arsivdekiler");
            waitGridData(30);
            StringBuilder sb = new StringBuilder("# #6289 Arsivdekiler filtre dialogu FONKSIYONLARI (firma 56 CDE Construction)" + NL);
            try {
                snap("6289_yeni_arsivdekiler_ekran");
                final int base = gridCount();
                String total = dbn("SELECT count(*) " + AR56_1M);
                fn(sb, "A0", "Taban (varsayilan Fatura Yukleme Tarihi=Son 1 ay)", "satir=DB", base + " (" + pageInfo() + ") navbar=" + tagsNow(), "DB=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                sub(sb, "A1", () -> {
                    boolean open = openDlg(sb, "A1");
                    fn(sb, "A1", "Filtrele butonu dialogu acar", "V2 dialog acilir (Kayitli filtre paneli + Filtrele Ayarlari)", "acik=" + open + " | metin=" + ReproKit.abbreviate(overlayText(), 500), "-", open ? "OK" : "FARK");
                    if (!open) {
                        return;
                    }
                    dlgShot("6289_yeni_arsivdekiler", sb);
                    fn(sb, "A1", "Alan durumu", "varsayilan: Tutar bos, Fatura Turu=Tumu, Tum* isaretli, Yukleme tarihi Son 1 ay", dlgState(), "-", "GOZLEM");
                    fn(sb, "A1", "Donem combo secenekleri (Fatura Tarihi / Vade / Yukleme)", "her donem combosunun secenek listesi dolu",
                            "Fatura=" + comboOptions(0) + " || Vade=" + comboOptions(1) + " || Yukleme=" + comboOptions(2), "-", "GOZLEM");
                    fn(sb, "A1", "Deger listeleri (Alicilar / Finansal Kurumlar / Para Birimleri)", "ilk acilista 'Tum' secili", "Alicilar: " + secSummary("tum alicilar", "tum finansal kurumlar")
                            + " || FK: " + secSummary("tum finansal kurumlar", "tum para birimleri") + " || PB: " + secSummary("tum para birimleri", null), "-", "GOZLEM");
                    for (String[] sec : new String[][] {{"tum alicilar", "tum finansal kurumlar"}, {"tum finansal kurumlar", "tum para birimleri"}, {"tum para birimleri", ""}}) {
                        Boolean was = allState(sec[0]);
                        tickAll(sec[0], false);
                        List<String[]> items = secList(sec[0], sec[1].isEmpty() ? null : sec[1]);
                        fn(sb, "A1", "Deger listesi icerigi: " + sec[0], "'Tum' kapaninca liste dolu gelir; DB ile uyumlu", "n=" + items.size() + " " + items.stream().limit(12).map(x -> x[0] + ("1".equals(x[1]) ? "(X)" : "")).collect(Collectors.joining(" / ")),
                                "supplier=" + dbn("SELECT count(*) FROM supplier s JOIN buyer b ON b.id=s.buyerid WHERE s.companyid=56") + " factoring=" + dbn("SELECT count(*) FROM companyfactoring WHERE companyid=56") + " para=" + dbn("SELECT count(DISTINCT currency) FROM invoice i WHERE i.companyid=56"),
                                items.isEmpty() ? "FARK" : "GOZLEM");
                        if (Boolean.TRUE.equals(was)) {
                            tickAll(sec[0], true);
                        }
                    }
                    snap("6289_yeni_arsivdekiler_listeler");
                    closeDlg();
                });
                sub(sb, "A2", () -> {
                    openDlg(sb, "A2");
                    boolean s = setAmount(0, "10000");
                    applyAndCompare(sb, "A2", "Fatura Tutari min=10000 (alan ayarlandi=" + s + ")", "SELECT count(*) " + AR56_1M + " AND i.payableamount>=10000", "");
                    String chips = tagsNow();
                    Object ca = L("return clearAllBtn();");
                    boolean cleared = ca instanceof WebElement && kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
                    int a2 = gridCount();
                    fn(sb, "A2", "Filtre cipi + Tumunu Temizle", "cip gorunur; Tumunu Temizle varsayilan filtreye doner (satir=" + base + ")", "cipler=" + chips + " temizle tiklandi=" + cleared + " satir=" + a2 + " navbar=" + tagsNow(), "baslangic=" + base, a2 == base ? "OK" : "FARK");
                    if (!cleared) {
                        resetDefault(sb);
                    }
                    openDlg(sb, "A2");
                    boolean s1 = setAmount(0, "1000");
                    boolean s2 = setAmount(1, "10000");
                    applyAndCompare(sb, "A2", "Fatura Tutari min=1000 max=10000 (ayarlandi=" + s1 + "/" + s2 + ")", "SELECT count(*) " + AR56_1M + " AND i.payableamount BETWEEN 1000 AND 10000", "");
                    resetDefault(sb);
                });
                sub(sb, "A3", () -> {
                    openDlg(sb, "A3");
                    boolean p = pickRadio("e-arsiv");
                    applyAndCompare(sb, "A3", "Fatura Turu=E-Arsiv (secildi=" + p + ")", "SELECT count(*) " + AR56_1M + " AND i.type='E_ARSIV'", "bos sonuc beklenir");
                    openDlg(sb, "A3");
                    boolean p2 = pickRadio("e-fatura");
                    applyAndCompare(sb, "A3", "Fatura Turu=E-Fatura (secildi=" + p2 + ")", "SELECT count(*) " + AR56_1M + " AND i.type='E_FATURA'", "");
                    resetDefault(sb);
                });
                sub(sb, "A4", () -> {
                    openDlg(sb, "A4");
                    String sel = onlyItem("tum alicilar", "tum finansal kurumlar", "alhi");
                    applyAndCompare(sb, "A4", "Alicilar=yalniz ALHI Otomotiv (isaretli: " + sel + ")",
                            "SELECT count(*) " + AR56_1M + " AND i.customerid IN (SELECT taxnumber FROM buyer WHERE name ILIKE 'ALHI Otomotiv%')", "");
                    int[] p = pg();
                    if (p != null && p[0] > 1) {
                        navTo("last");
                        fn(sb, "A4", "Filtre + sayfalama (son sayfa)", "toplam/sayfa filtreye gore guncel; son sayfada kalan satirlar",
                                pageInfo() + " son sayfa satir=" + rowsOnPage(), "-", "GOZLEM");
                        navTo("first");
                    }
                    openDlg(sb, "A4");
                    String pb = onlyItem("tum para birimleri", null, "eur");
                    applyAndCompare(sb, "A4", "Para Birimleri=yalniz EUR (isaretli: " + pb + ")", "SELECT count(*) " + AR56_1M + " AND i.currency='EUR'", "");
                    openDlg(sb, "A4");
                    String sel2 = onlyItem("tum alicilar", "tum finansal kurumlar", "alhi");
                    String pb2 = onlyItem("tum para birimleri", null, "tl");
                    applyAndCompare(sb, "A4", "Birlesik: Alici=ALHI + Para=TL (isaretli: " + sel2 + " / " + pb2 + ")",
                            "SELECT count(*) " + AR56_1M + " AND i.currency='TL' AND i.customerid IN (SELECT taxnumber FROM buyer WHERE name ILIKE 'ALHI Otomotiv%')", "");
                    resetDefault(sb);
                });
                sub(sb, "A5", () -> {
                    openDlg(sb, "A5");
                    boolean p = pickPeriod(2, "son 3 ay");
                    if (!p) {
                        p = pickPeriod(2, "son 1 yil");
                    }
                    String after = dlgState();
                    applyAndCompare(sb, "A5", "Fatura Yukleme Tarihi donemi degistir (secildi=" + p + ")", null, "dialog=" + ReproKit.abbreviate(after, 300)
                            + " | DB 3 ay=" + dbn("SELECT count(*) " + AR56 + " AND i.uploadedon > now() - interval '3 months'") + " 1 yil=" + dbn("SELECT count(*) " + AR56 + " AND i.uploadedon > now() - interval '1 year'"));
                    resetDefault(sb);
                });
                sub(sb, "A6", () -> {
                    openDlg(sb, "A6");
                    setAmount(0, "5555");
                    pickRadio("e-fatura");
                    String dirty = dlgState();
                    boolean c = clickDlgClear();
                    ReproKit.sleep(800);
                    String clean = dlgState();
                    fn(sb, "A6", "Dialog Temizle (alanlar varsayilana doner)", "Tutar bos, Fatura Turu=Tumu", "temizle tiklandi=" + c + " | once=" + ReproKit.abbreviate(dirty, 260) + " | sonra=" + ReproKit.abbreviate(clean, 260), "-",
                            !clean.contains("5555") ? "OK" : "FARK");
                    applyAndCompare(sb, "A6", "Temizle sonrasi Uygula", "SELECT count(*) " + AR56_1M, "");
                });
                sub(sb, "A7", () -> {
                    openDlg(sb, "A7");
                    setAmount(0, "7777");
                    new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                    ReproKit.sleep(900);
                    int n = gridCount();
                    fn(sb, "A7", "ESC ile kapat: filtre uygulanmaz", "dialog kapanir, tablo degismez=" + base, "dialogAcik=" + overlayOpen() + " satir=" + n + " navbar=" + tagsNow(), "baslangic=" + base, !overlayOpen() && n == base ? "OK" : "FARK");
                    openDlg(sb, "A7");
                    fn(sb, "A7", "Yeniden acilista iptal edilen deger", "iptal edilen 7777 alanda kalir mi (gozlem)", dlgState(), "-", "GOZLEM");
                    closeViaX(sb, "A7", "Sag ust X ile kapat");
                });
                sub(sb, "A8", () -> {
                    openDlg(sb, "A8");
                    setAmount(0, "10000");
                    String after = saveNamed(sb, "A8", QA11, false, "Tutar min=10000");
                    clickDlgClear();
                    ReproKit.sleep(700);
                    boolean sel = pickSaved(ReproKit.fold(QA11));
                    String loaded = dlgState();
                    fn(sb, "A8", "Kayitli filtre yukle (combo'dan sec)", "alanlar kayitli degerle dolar (Tutar min=10000)", "secildi=" + sel + " dialog=" + ReproKit.abbreviate(loaded, 320), "-", loaded.contains("10000") || loaded.contains("10.000") ? "OK" : "FARK");
                    applyAndCompare(sb, "A8", "Kayitli filtreyi uygula", "SELECT count(*) " + AR56_1M + " AND i.payableamount>=10000", "");
                    resetDefault(sb);
                    deleteSaved(sb, "A8", QA11);
                });
            } finally {
                if (overlayOpen()) {
                    closeDlg();
                }
                flush(sb, "6289_filtre_fonksiyonlari.txt");
            }
        });
    }

    // ------------------------------------------------------------------ #6289 ISKONTO EDILENLER + CARI HESAP (diger acilis yerleri)

    private void genericOpener(String menu, String code, String shot, String file) throws Exception {
        openScreen(menu);
        waitGridData(30);
        ReproKit.sleep(4000);
        StringBuilder sb = new StringBuilder("# #6289 " + menu + " filtre dialogu (firma " + curFirm + ")" + NL);
        try {
            snap(shot + "_ekran");
            int base = gridCount();
            fn(sb, code, "Taban satir", "tablo yuklenir", base + " (" + pageInfo() + ") navbar=" + tagsNow(), "-", "GOZLEM");
            boolean open = openDlg(sb, code);
            fn(sb, code, "Filtrele dialogu acilir", "V2 dialog acilir", "acik=" + open, "-", open ? "OK" : "FARK");
            if (!open) {
                return;
            }
            dlgShot(shot, sb);
            fn(sb, code, "Alan durumu", "alanlar dolu", dlgState(), "-", "GOZLEM");
            int n1 = applyAndCompare(sb, code, "Degisiklik yapmadan Uygula", null, "baslangic=" + base);
            fn(sb, code, "Degisiklik yapmadan Uygula: satir sayisi ayni", "satir=" + base, String.valueOf(n1), "-", n1 == base ? "OK" : "FARK");
            openDlg(sb, code);
            clickDlgClear();
            ReproKit.sleep(700);
            applyAndCompare(sb, code, "Dialog Temizle + Uygula", null, "baslangic=" + base);
        } finally {
            if (overlayOpen()) {
                closeDlg();
            }
            flush(sb, file);
        }
    }

    @When("[S134G11] iskonto edilenler filtre dialogu")
    public void iskontoFiltre() throws Exception {
        st("#6289 Iskonto Edilenler filtre dialogu", false, () -> genericOpener("iskonto edilenler", "I", "6289_yeni_iskonto", "6289_iskonto_fonksiyonlari.txt"));
    }

    @When("[S134G11] cari hesap filtre dialogu")
    public void cariFiltre() throws Exception {
        st("#6289 Cari Hesap filtre dialogu", false, () -> genericOpener("cari hesap", "C", "6289_yeni_cari", "6289_cari_fonksiyonlari.txt"));
    }

    // ------------------------------------------------------------------ #6290 BAYILER

    @When("[S134G11] bayiler filtre dialogu")
    public void bayilerFiltre() throws Exception {
        st("#6290 Bayiler filtre dialogu (CompanyDealersFilterDialogV2, Vestel)", false, () -> {
            openScreen("bayiler");
            waitGridData(30);
            StringBuilder sb = new StringBuilder("# #6290 Bayiler filtre dialogu FONKSIYONLARI (firma 403 VESTEL)" + NL);
            try {
                snap("6290_yeni_bayiler_ekran");
                final int base = gridCount();
                String total = dbn("SELECT count(*) FROM dealer WHERE companyid=403");
                fn(sb, "B0", "Taban (filtre yok)", "satir=DB", base + " (" + pageInfo() + ") navbar=" + tagsNow(), "DB=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                sub(sb, "B1", () -> {
                    boolean open = openDlg(sb, "B1");
                    fn(sb, "B1", "Filtrele butonu dialogu acar", "V2 dialog acilir", "acik=" + open + " | metin=" + ReproKit.abbreviate(overlayText(), 400), "-", open ? "OK" : "FARK");
                    if (!open) {
                        return;
                    }
                    dlgShot("6290_yeni_bayiler", sb);
                    fn(sb, "B1", "Deger listeleri", "'Tum' secili", "Bayiler: " + secSummary("tum bayiler", "tum islem tipleri") + " || Islem Tipleri: " + secSummary("tum islem tipleri", null), "-", "GOZLEM");
                    for (String[] sec : new String[][] {{"tum bayiler", "tum islem tipleri"}, {"tum islem tipleri", ""}}) {
                        Boolean was = allState(sec[0]);
                        tickAll(sec[0], false);
                        List<String[]> items = secList(sec[0], sec[1].isEmpty() ? null : sec[1]);
                        fn(sb, "B1", "Deger listesi icerigi: " + sec[0], "'Tum' kapaninca liste dolu; DB ile uyumlu", "n=" + items.size() + " " + items.stream().limit(14).map(x -> x[0] + ("1".equals(x[1]) ? "(X)" : "")).collect(Collectors.joining(" / ")),
                                "dealer=" + dbn("SELECT count(*) FROM dealer WHERE companyid=403") + " processtype=" + dbn("SELECT string_agg(DISTINCT processtype, ',') FROM dealer WHERE companyid=403"), items.isEmpty() ? "FARK" : "GOZLEM");
                        if (Boolean.TRUE.equals(was)) {
                            tickAll(sec[0], true);
                        }
                    }
                    closeDlg();
                });
                sub(sb, "B2", () -> {
                    openDlg(sb, "B2");
                    boolean p = pickRadio("aktif");
                    applyAndCompare(sb, "B2", "Durumu=Aktif (secildi=" + p + ")", "SELECT count(*) FROM dealer WHERE companyid=403 AND active", "");
                    openDlg(sb, "B2");
                    boolean p2 = pickRadio("pasif");
                    applyAndCompare(sb, "B2", "Durumu=Pasif (secildi=" + p2 + ")", "SELECT count(*) FROM dealer WHERE companyid=403 AND NOT active", "pasif bayi yok => bos tablo beklenir");
                    resetDefault(sb);
                });
                sub(sb, "B3", () -> {
                    openDlg(sb, "B3");
                    String sel = onlyItem("tum bayiler", "tum islem tipleri", "adalilar");
                    applyAndCompare(sb, "B3", "Bayiler=yalniz ADALILAR (isaretli: " + sel + ")", "SELECT count(*) FROM dealer WHERE companyid=403 AND name ILIKE 'ADALILAR%'", "");
                    String chips = tagsNow();
                    Object ca = L("return clearAllBtn();");
                    boolean cleared = ca instanceof WebElement && kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
                    int a2 = gridCount();
                    fn(sb, "B3", "Filtre cipi + Tumunu Temizle", "cip gorunur; Tumunu Temizle filtreyi kaldirir (satir=" + base + ")", "cipler=" + chips + " temizle tiklandi=" + cleared + " satir=" + a2, "baslangic=" + base, a2 == base ? "OK" : "FARK");
                    if (!cleared) {
                        resetDefault(sb);
                    }
                });
                sub(sb, "B4", () -> {
                    openDlg(sb, "B4");
                    pickRadio("aktif");
                    onlyItem("tum bayiler", "tum islem tipleri", "aksoylar");
                    String c = dlgState();
                    clickDlgClear();
                    ReproKit.sleep(800);
                    String clean = dlgState();
                    fn(sb, "B4", "Dialog Temizle (alanlar varsayilana doner)", "Durumu=Tumu, Tum* isaretli", "once=" + ReproKit.abbreviate(c, 260) + " | sonra=" + ReproKit.abbreviate(clean, 260), "-", clean.contains("tumu(X)") ? "OK" : "FARK");
                    applyAndCompare(sb, "B4", "Temizle sonrasi Uygula", "SELECT count(*) FROM dealer WHERE companyid=403", "");
                });
                sub(sb, "B5", () -> {
                    openDlg(sb, "B5");
                    pickRadio("aktif");
                    saveNamed(sb, "B5", QA11, false, "Durumu=Aktif");
                    clickDlgClear();
                    ReproKit.sleep(700);
                    boolean sel = pickSaved(ReproKit.fold(QA11));
                    String loaded = dlgState();
                    fn(sb, "B5", "Kayitli filtre yukle", "Durumu=Aktif yuklenir", "secildi=" + sel + " dialog=" + ReproKit.abbreviate(loaded, 260), "-", loaded.contains("aktif(X)") ? "OK" : "FARK");
                    applyAndCompare(sb, "B5", "Kayitli filtreyi uygula", "SELECT count(*) FROM dealer WHERE companyid=403 AND active", "");
                    resetDefault(sb);
                    deleteSaved(sb, "B5", QA11);
                });
                sub(sb, "B6", () -> {
                    openDlg(sb, "B6");
                    closeViaX(sb, "B6", "Sag ust X ile kapat (Bayiler)");
                });
            } finally {
                if (overlayOpen()) {
                    closeDlg();
                }
                flush(sb, "6290_bayiler_fonksiyonlari.txt");
            }
        });
    }

    // ------------------------------------------------------------------ #6290 BAYI LIMITLERI

    @When("[S134G11] bayi limitleri filtre dialogu")
    public void bayiLimitleriFiltre() throws Exception {
        st("#6290 Bayi Limitleri filtre dialogu (CompanyDealersFilterDialogV2, Vestel)", false, () -> {
            openScreen("bayi limitleri");
            waitGridData(30);
            StringBuilder sb = new StringBuilder("# #6290 Bayi Limitleri filtre dialogu FONKSIYONLARI (firma 403 VESTEL)" + NL);
            try {
                snap("6290_yeni_bayi_limitleri_ekran");
                final int base = gridCount();
                String total = dbn("SELECT count(*) " + DL403);
                fn(sb, "L0", "Taban (filtre yok)", "satir=DB", base + " (" + pageInfo() + ") navbar=" + tagsNow(), "DB=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                sub(sb, "L1", () -> {
                    boolean open = openDlg(sb, "L1");
                    fn(sb, "L1", "Filtrele butonu dialogu acar", "V2 dialog acilir", "acik=" + open + " | metin=" + ReproKit.abbreviate(overlayText(), 400), "-", open ? "OK" : "FARK");
                    if (!open) {
                        return;
                    }
                    dlgShot("6290_yeni_bayi_limitleri", sb);
                    fn(sb, "L1", "Alan durumu", "Limit Tutari min/max bos; Tum* isaretli", dlgState(), "-", "GOZLEM");
                    fn(sb, "L1", "Deger listeleri", "'Tum' secili", "Bayiler: " + secSummary("tum bayiler", "tum finansal kurumlar") + " || FK: " + secSummary("tum finansal kurumlar", "tum fk durumu") + " || FK Durumu: " + secSummary("tum fk durumu", null), "-", "GOZLEM");
                    for (String[] sec : new String[][] {{"tum bayiler", "tum finansal kurumlar"}, {"tum finansal kurumlar", "tum fk durumu"}, {"tum fk durumu", ""}}) {
                        Boolean was = allState(sec[0]);
                        tickAll(sec[0], false);
                        List<String[]> items = secList(sec[0], sec[1].isEmpty() ? null : sec[1]);
                        fn(sb, "L1", "Deger listesi icerigi: " + sec[0], "'Tum' kapaninca liste dolu; DB ile uyumlu", "n=" + items.size() + " " + items.stream().limit(14).map(x -> x[0] + ("1".equals(x[1]) ? "(X)" : "")).collect(Collectors.joining(" / ")),
                                "dealer=" + dbn("SELECT count(*) FROM dealer WHERE companyid=403") + " fk=" + dbn("SELECT count(DISTINCT f.name) " + DL403) + " fkdurum=" + dbn("SELECT string_agg(DISTINCT coalesce(dl.factoringstatus,'(bos)'), ',') " + DL403), items.isEmpty() ? "FARK" : "GOZLEM");
                        if (Boolean.TRUE.equals(was)) {
                            tickAll(sec[0], true);
                        }
                    }
                    closeDlg();
                });
                sub(sb, "L2", () -> {
                    openDlg(sb, "L2");
                    boolean s = setAmount(0, "1000000");
                    applyAndCompare(sb, "L2", "Limit Tutari min=1.000.000 (ayarlandi=" + s + ")", "SELECT count(*) " + DL403 + " AND dl.dbslimitamount>=1000000", "");
                    String chips = tagsNow();
                    Object ca = L("return clearAllBtn();");
                    boolean cleared = ca instanceof WebElement && kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
                    int a2 = gridCount();
                    fn(sb, "L2", "Filtre cipi + Tumunu Temizle", "cip gorunur; Tumunu Temizle filtreyi kaldirir (satir=" + base + ")", "cipler=" + chips + " temizle tiklandi=" + cleared + " satir=" + a2, "baslangic=" + base, a2 == base ? "OK" : "FARK");
                    if (!cleared) {
                        resetDefault(sb);
                    }
                    openDlg(sb, "L2");
                    boolean s1 = setAmount(0, "300000");
                    boolean s2 = setAmount(1, "5000000");
                    applyAndCompare(sb, "L2", "Limit Tutari min=300.000 max=5.000.000 (ayarlandi=" + s1 + "/" + s2 + ")", "SELECT count(*) " + DL403 + " AND dl.dbslimitamount BETWEEN 300000 AND 5000000", "");
                    resetDefault(sb);
                });
                sub(sb, "L3", () -> {
                    openDlg(sb, "L3");
                    String sel = onlyItem("tum finansal kurumlar", "tum fk durumu", "akbank");
                    applyAndCompare(sb, "L3", "Finansal Kurumlar=yalniz Akbank (isaretli: " + sel + ")", "SELECT count(*) " + DL403 + " AND f.name ILIKE 'Akbank%'", "");
                    openDlg(sb, "L3");
                    String sel2 = onlyItem("tum finansal kurumlar", "tum fk durumu", "garanti");
                    applyAndCompare(sb, "L3", "Finansal Kurumlar=yalniz Garanti (isaretli: " + sel2 + ")", "SELECT count(*) " + DL403 + " AND f.name ILIKE '%GARANT%'", "");
                    fn(sb, "L3", "Filtre + sayfalama", "toplam/sayfa filtreye gore guncel", pageInfo(), "10 satir tek sayfa beklenir", "GOZLEM");
                    openDlg(sb, "L3");
                    String sel3 = onlyItem("tum bayiler", "tum finansal kurumlar", "adalilar");
                    applyAndCompare(sb, "L3", "Bayiler=yalniz ADALILAR (isaretli: " + sel3 + ")", "SELECT count(*) " + DL403 + " AND d.name ILIKE 'ADALILAR%'", "");
                    resetDefault(sb);
                });
                sub(sb, "L4", () -> {
                    openDlg(sb, "L4");
                    String sel = onlyItem("tum fk durumu", null, "aktif");
                    applyAndCompare(sb, "L4", "FK Durumu=Aktif (isaretli: " + sel + " | liste " + secSummary("tum fk durumu", null) + ")", "SELECT count(*) " + DL403 + " AND dl.factoringstatus='ACTIVE'", "");
                    resetDefault(sb);
                });
                sub(sb, "L5", () -> {
                    openDlg(sb, "L5");
                    setAmount(0, "123456");
                    onlyItem("tum finansal kurumlar", "tum fk durumu", "akbank");
                    String c = dlgState();
                    clickDlgClear();
                    ReproKit.sleep(800);
                    String clean = dlgState();
                    fn(sb, "L5", "Dialog Temizle (alanlar varsayilana doner)", "Tutar bos, Tum* isaretli", "once=" + ReproKit.abbreviate(c, 240) + " | sonra=" + ReproKit.abbreviate(clean, 240), "-", !clean.contains("123456") ? "OK" : "FARK");
                    applyAndCompare(sb, "L5", "Temizle sonrasi Uygula", "SELECT count(*) " + DL403, "");
                });
                sub(sb, "L6", () -> {
                    openDlg(sb, "L6");
                    setAmount(0, "250000");
                    saveNamed(sb, "L6", QA11D, true, "Limit min=250000");
                    clickDlgClear();
                    ReproKit.sleep(700);
                    boolean sel = pickSaved(ReproKit.fold(QA11D));
                    String loaded = dlgState();
                    fn(sb, "L6", "Kayitli filtre yukle (combo'dan sec)", "Limit min=250000 yuklenir", "secildi=" + sel + " dialog=" + ReproKit.abbreviate(loaded, 300), "-", loaded.contains("250000") || loaded.contains("250.000") ? "OK" : "FARK");
                    applyAndCompare(sb, "L6", "Kayitli filtreyi uygula", "SELECT count(*) " + DL403 + " AND dl.dbslimitamount>=250000", "");
                    resetDefault(sb);
                    deleteSaved(sb, "L6", QA11D);
                });
                sub(sb, "L7", () -> {
                    openDlg(sb, "L7");
                    setAmount(0, "9");
                    new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                    ReproKit.sleep(800);
                    int n = gridCount();
                    fn(sb, "L7", "ESC ile kapat: filtre uygulanmaz", "dialog kapanir, tablo degismez=" + base, "dialogAcik=" + overlayOpen() + " satir=" + n, "baslangic=" + base, !overlayOpen() && n == base ? "OK" : "FARK");
                    openDlg(sb, "L7");
                    closeViaX(sb, "L7", "Sag ust X ile kapat (Bayi Limitleri)");
                });
            } finally {
                if (overlayOpen()) {
                    closeDlg();
                }
                flush(sb, "6290_bayi_limitleri_fonksiyonlari.txt");
            }
        });
    }

    // ------------------------------------------------------------------ geri alma + degerlendirme

    @When("[S134G11] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' onceki='" + prevShellVal + "'");
            kit.dumpRows("appsettings (geri alma sonrasi)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            kit.dumpRows("QA filtre artiklari", kit.db("SELECT id,userid,filtername FROM filterrecord WHERE filtername LIKE 'QA-S134G11%'"));
        });
    }

    @Then("[S134G11] DB read-back ve degerlendirme")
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
