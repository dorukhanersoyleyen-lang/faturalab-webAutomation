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
 * Sprint 134 QA Grup 7: Tedarikci (company 998) Bayiler / Finansal Kurumlar / Cari Hesap / Entegrasyon Ayarlari
 * yeni kabuk kaniti + tablo islevleri. Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile geri alinir.
 * Gecici test verisi (companyfactoring, staticipaddresses, company.integrator, filterrecord) de @After ile geri alinir.
 */
public class ReproS134V2CompanyG7StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup7");
    private static final Path DL_OUT = OUT.resolve("_indirilen");
    private static final Path DOWNLOADS = Paths.get(System.getProperty("user.home"), "Downloads");
    private static final String NL = System.lineSeparator();
    private static final long COMPANY_ID = 998L;
    private static final long USER_ID = 1634L;
    private static final String TAX = "4050604050";
    private static final String QA_FILTER = "QA-S134G7";
    private static final String QA_ALIAS = "QA-S134G7-ALIAS";
    private static final String[][] FIRMS = {{"998", "Test Otomasyon Sa", "test otomasyon sadece tedarikci"}};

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
    private boolean dataReverted = true;
    private String prevShellVal = "";
    private String lib;
    private String curFirm = "";
    private String menuCur = "";
    private final List<Long> addedFactoringIds = new ArrayList<>();
    private int addedStaticIps;
    private String prevIntegrator;
    private String prevAlias;
    private long maxCfBefore;

    // ------------------------------------------------------------------ yasam dongusu

    @Before(value = "@repro-s134-v2-company-g7", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g7.md"));
        kit.prepare("s134-v2-company-g7 " + sc.getName(), false);
        Files.createDirectories(OUT);
        Files.createDirectories(DL_OUT);
        seq = 0;
        rolledBack = false;
        dataReverted = true;
        addedFactoringIds.clear();
        addedStaticIps = 0;
        try (InputStream in = ReproS134V2CompanyG7StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g7", order = 50000)
    public void rollbackFinally() {
        try {
            if (!dataReverted) {
                kit.progress("@After: gecici veri geri aliniyor");
                revertData();
            }
        } catch (Throwable t) {
            kit.progress("@After VERI GERI ALMA HATASI: " + t);
        }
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

    @When("[S134G7] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G7] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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

    // ------------------------------------------------------------------ gecici test verisi

    @When("[S134G7] gecici test verisi hazirlanir")
    public void veriHazirla() throws Exception {
        st("Gecici test verisi: +7 companyfactoring (pasif), 3 statik IP, firma 998 entegrator/alias", true, () -> {
            dataReverted = false;
            maxCfBefore = Long.parseLong(dbn("SELECT coalesce(max(id),0) FROM companyfactoring"));
            kit.note("companyfactoring max(id) once=" + maxCfBefore);
            kit.dumpRows("ON DURUM companyfactoring 998", kit.db("SELECT count(*) AS n, sum(active::int) AS aktif FROM companyfactoring WHERE companyid=?", COMPANY_ID));
            kit.dumpRows("ON DURUM staticipaddresses " + TAX, kit.db("SELECT count(*) AS n FROM staticipaddresses WHERE taxnumber=?", TAX));
            List<Map<String, String>> comp = kit.db("SELECT currentintegrator, integratoralias FROM company WHERE id=?", COMPANY_ID);
            prevIntegrator = comp.get(0).get("currentintegrator");
            prevAlias = comp.get(0).get("integratoralias");
            kit.note("company 998 onceki integrator='" + prevIntegrator + "' alias='" + prevAlias + "'");
            kit.progress("VERI: oncesi companyfactoring max=" + maxCfBefore + " integrator=" + prevIntegrator + " alias=" + prevAlias);
            List<Map<String, String>> fids = kit.db("SELECT id FROM factoring WHERE id NOT IN (SELECT factoringid FROM companyfactoring WHERE companyid=?) ORDER BY id LIMIT 7", COMPANY_ID);
            try (Connection c = wconn()) {
                c.setAutoCommit(true);
                int i = 0;
                for (Map<String, String> f : fids) {
                    i++;
                    long fid = Long.parseLong(f.get("id"));
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO companyfactoring (companyid,factoringid,bidrate,creditusagefee,active,createduserid,updatedon,updateduserid,limitamount,remaininglimitamount,limitcurrency,scaledrates,allowoverlimit,discountfactoringid,isdiscountdifferentfactoring,priority,dbssendtype,workingmodeltype,dbscost,firstloss,autobidformulatype,additionalduedaytype,minduedaylimit,maxduedaylimit,invoiceduedaylimit,minparticipationamountlimit,costfrombuyer) "
                                    + "SELECT companyid,?,bidrate,creditusagefee,false,createduserid,now(),createduserid,limitamount,remaininglimitamount,limitcurrency,scaledrates,allowoverlimit,discountfactoringid,isdiscountdifferentfactoring,priority,dbssendtype,workingmodeltype,dbscost,firstloss,autobidformulatype,additionalduedaytype,minduedaylimit,maxduedaylimit,invoiceduedaylimit,minparticipationamountlimit,costfrombuyer FROM companyfactoring WHERE id=19 RETURNING id")) {
                        ps.setLong(1, fid);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            long nid = rs.getLong(1);
                            addedFactoringIds.add(nid);
                            try (PreparedStatement up = c.prepareStatement("UPDATE companyfactoring SET dbscost=?, firstloss=?, workingmodeltype=?, allowoverlimit=? WHERE id=?")) {
                                up.setBigDecimal(1, new java.math.BigDecimal(i * 1.5).setScale(2, java.math.RoundingMode.HALF_UP));
                                up.setBigDecimal(2, new java.math.BigDecimal(i).setScale(2));
                                up.setString(3, i % 2 == 0 ? "DBS_PLUS_DISCOUNT" : "DBS");
                                up.setBoolean(4, i % 3 == 0);
                                up.setLong(5, nid);
                                up.executeUpdate();
                            }
                        }
                    }
                }
                String[] ips = {"198.51.100.21", "198.51.100.5", "203.0.113.77"};
                int[] daysAgo = {3, 1, 0};
                for (int k = 0; k < ips.length; k++) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO staticipaddresses (ipaddress,taxnumber,createduserid,createdon) VALUES (?,?,?, now() - (? * interval '1 day'))")) {
                        ps.setString(1, ips[k]);
                        ps.setString(2, TAX);
                        ps.setLong(3, USER_ID);
                        ps.setInt(4, daysAgo[k]);
                        ps.executeUpdate();
                        addedStaticIps++;
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE company SET currentintegrator='INTEGRATION', integratoralias=? WHERE id=?")) {
                    ps.setString(1, QA_ALIAS);
                    ps.setLong(2, COMPANY_ID);
                    ps.executeUpdate();
                }
            }
            kit.note("Eklenen companyfactoring id'leri=" + addedFactoringIds + " | statik IP=" + addedStaticIps + " | alias=" + QA_ALIAS);
            kit.progress("VERI: eklendi companyfactoring=" + addedFactoringIds + " staticip=" + addedStaticIps);
            kit.dumpRows("SONRASI companyfactoring 998", kit.db("SELECT count(*) AS n, sum(active::int) AS aktif, sum((NOT active)::int) AS pasif FROM companyfactoring WHERE companyid=?", COMPANY_ID));
        });
    }

    @When("[S134G7] gecici test verisi geri alinir")
    public void veriGeriAl() throws Exception {
        st("GERI AL: gecici test verisi", true, this::revertData);
    }

    private void revertData() throws Exception {
        StringBuilder sb = new StringBuilder();
        try (Connection c = wconn()) {
            c.setAutoCommit(true);
            if (!addedFactoringIds.isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM companyfactoring WHERE companyid=? AND id = ANY (?)")) {
                    ps.setLong(1, COMPANY_ID);
                    ps.setArray(2, c.createArrayOf("bigint", addedFactoringIds.toArray()));
                    sb.append("companyfactoring silinen=").append(ps.executeUpdate()).append(' ');
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM staticipaddresses WHERE taxnumber=? AND ipaddress IN ('198.51.100.21','198.51.100.5','203.0.113.77')")) {
                ps.setString(1, TAX);
                sb.append("staticip silinen=").append(ps.executeUpdate()).append(' ');
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE company SET currentintegrator=?, integratoralias=? WHERE id=?")) {
                ps.setString(1, prevIntegrator);
                ps.setString(2, prevAlias);
                ps.setLong(3, COMPANY_ID);
                sb.append("company geri=").append(ps.executeUpdate()).append(' ');
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM filterrecord WHERE userid=? AND filtername LIKE ?")) {
                ps.setLong(1, USER_ID);
                ps.setString(2, QA_FILTER + "%");
                sb.append("filterrecord silinen(UI Sil sonrasi artik)=").append(ps.executeUpdate());
            }
        }
        kit.note("Veri geri alma: " + sb);
        kit.progress("VERI GERI ALINDI: " + sb);
        String cf = dbn("SELECT count(*) FROM companyfactoring WHERE companyid=?", COMPANY_ID);
        String ip = dbn("SELECT count(*) FROM staticipaddresses WHERE taxnumber=?", TAX);
        List<Map<String, String>> comp = kit.db("SELECT currentintegrator, integratoralias FROM company WHERE id=?", COMPANY_ID);
        String fr = dbn("SELECT count(*) FROM filterrecord WHERE userid=? AND filtername LIKE ?", USER_ID, QA_FILTER + "%");
        String mx = dbn("SELECT count(*) FROM companyfactoring WHERE id > ? AND companyid=?", maxCfBefore, COMPANY_ID);
        kit.note("READ-BACK companyfactoring(998)=" + cf + " (beklenen 5) | eklenen id>" + maxCfBefore + " kalan=" + mx + " | staticip=" + ip + " (beklenen 0) | integrator='"
                + comp.get(0).get("currentintegrator") + "' alias='" + comp.get(0).get("integratoralias") + "' (onceki '" + prevIntegrator + "'/'" + prevAlias + "') | filterrecord QA=" + fr);
        kit.check("veri", "companyfactoring 998 eski sayiya dondu", "5".equals(cf) && "0".equals(mx), "n=" + cf + " kalanEklenen=" + mx);
        kit.check("veri", "staticipaddresses 998 vergi no bos", "0".equals(ip), "n=" + ip);
        kit.check("veri", "company 998 integrator/alias onceki degerde",
                String.valueOf(prevIntegrator).equals(String.valueOf(comp.get(0).get("currentintegrator")))
                        && String.valueOf(prevAlias).equals(String.valueOf(comp.get(0).get("integratoralias"))),
                comp.get(0).toString());
        kit.check("veri", "QA filterrecord kalmadi", "0".equals(fr), "n=" + fr);
        dataReverted = true;
    }

    // ------------------------------------------------------------------ firma gecisi (G3 ile ayni akis)

    @When("[S134G7] firma 998 gecilir")
    public void firmaGec() throws Exception {
        st("Firma gecisi: 998 (Test Otomasyon Sadece Tedarikci)", true, () -> {
            String[] f = FIRMS[0];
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
            boolean nw = waitFor("return !!document.querySelector('.dasein-sidebar')||!!document.querySelector('.dsn-navbar');", 30);
            curFirm = f[0];
            kit.note("Firma=" + f[0] + " isNewShell=" + isNewShell());
            Assert.assertTrue(nw && isNewShell(), "Yeni kabuk gelmedi");
        });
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
        return "dosya=" + got.getFileName() + " | " + info + " | Downloads'tan grup7/_indirilen'e tasindi";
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

    // ================================================================== BAYILER (#6341)

    @When("[S134G7] bayiler ekrani kaniti")
    public void bayiler() throws Exception {
        st("#6341 Bayiler: ekran + tablo islevleri", false, () -> {
            openScreen("bayiler");
            capture("bayiler", "-", "6341_bayiler", true);
            StringBuilder sb = new StringBuilder("# #6341 Bayiler TABLO FONKSIYONLARI (firma 998)" + NL);
            try {
                String total = dbn("SELECT count(*) FROM dealer WHERE companyid=?", COMPANY_ID);
                int base = totalRows();
                fn(sb, "F0", "Baslangic toplam satir", "DB dealer sayisi (varsayilan kayitli filtre yok)", base + " (" + pageInfo() + ") ilk satir ad='" + cell(0, colIdx("bayi unvani")) + "'", "dealer(998)=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                java.util.Map<String, String> dist = new java.util.LinkedHashMap<>();
                dist.put("bayi unvani", "SELECT count(DISTINCT name) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("bayi kodu", "SELECT count(DISTINCT dealercode) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("vergi kimlik no", "SELECT count(DISTINCT taxnumber) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("durumu", "SELECT count(DISTINCT active) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("teminat limiti", "SELECT count(DISTINCT coalesce(guaranteelimitamount::text,'')||'|'||coalesce(guaranteelimitcurrency,'')) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("islem tipi", "SELECT count(DISTINCT processtype) FROM dealer WHERE companyid=" + COMPANY_ID);
                dist.put("guncelleme tarihi", "SELECT count(DISTINCT to_char(updatedon AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI')) FROM dealer WHERE companyid=" + COMPANY_ID);
                enumerateFilters(sb, dist);
                // F2/F3/F4: Teminat Limiti degeri (DB'den secilir, 1<n)
                List<Map<String, String>> grp = kit.db("SELECT guaranteelimitamount AS a, guaranteelimitcurrency AS c, count(*) AS n FROM dealer WHERE companyid=? AND guaranteelimitamount IS NOT NULL GROUP BY 1,2 HAVING count(*)>1 ORDER BY 3 ASC LIMIT 1", COMPANY_ID);
                if (grp.isEmpty()) {
                    fn(sb, "F2", "Filtre uygula (Teminat Limiti)", "DB'de tekrar eden deger", "yok", "-", "N/A");
                } else {
                    String amt = new java.math.BigDecimal(grp.get(0).get("a")).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace(".", "");
                    sub(sb, "F2 teminat", () -> filterFlow(sb, "teminat limiti", null, amt,
                            "SELECT count(*) FROM dealer WHERE companyid=" + COMPANY_ID + " AND guaranteelimitamount=" + grp.get(0).get("a") + " AND guaranteelimitcurrency='" + grp.get(0).get("c") + "'",
                            grp.get(0).get("a") + " " + grp.get(0).get("c")));
                }
                // Siralama: metin, tarih, tutar
                sub(sb, "S1", () -> sortColumn(sb, "F3s", "bayi unvani", "text",
                        "SELECT name FROM dealer WHERE companyid=" + COMPANY_ID + " ORDER BY name ASC LIMIT 1", "SELECT name FROM dealer WHERE companyid=" + COMPANY_ID + " ORDER BY name DESC LIMIT 1"));
                sub(sb, "S2", () -> sortColumn(sb, "F3s", "guncelleme tarihi", "text",
                        "SELECT to_char(min(updatedon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') FROM dealer WHERE companyid=" + COMPANY_ID,
                        "SELECT to_char(max(updatedon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') FROM dealer WHERE companyid=" + COMPANY_ID));
                sub(sb, "S3", () -> sortColumn(sb, "F3s", "teminat limiti", "amount",
                        "SELECT min(guaranteelimitamount) FROM dealer WHERE companyid=" + COMPANY_ID, "SELECT max(guaranteelimitamount) FROM dealer WHERE companyid=" + COMPANY_ID));
                // Ust Filtrele (Durumu=Pasif -> 0 satir) + kayitli filtre
                topFilterFlow(sb, "dealer", base, "SELECT count(*) FROM dealer WHERE companyid=" + COMPANY_ID + " AND active=false", "Durumu=Pasif");
                // Sayfalama + filtre
                sub(sb, "F6", () -> {
                    int[] p0 = pg();
                    String b0 = pageInfo();
                    boolean n2 = navTo("next");
                    String b1 = pageInfo();
                    String row2 = cell(0, colIdx("bayi unvani"));
                    navTo("first");
                    fn(sb, "F6", "Sayfalama gezinme (sonraki sayfa)", "sayfa 2'ye gecilir, ilk satir degisir", "once " + b0 + " -> sonraki tiklandi=" + n2 + " -> " + b1 + " ilk satir='" + row2 + "'",
                            "toplam sayfa beklenen=" + (int) Math.ceil(Double.parseDouble(total) / 10.0), p0 != null && p0[0] == (int) Math.ceil(Double.parseDouble(total) / 10.0) ? "OK" : "GOZLEM");
                });
                // Indirme: filtresiz + kolon filtreli
                sub(sb, "F7", () -> {
                    String r1 = downloadFlow("6341", "indir");
                    fn(sb, "F7", "Bayileri Indir (filtresiz)", "dosya iner; satir = " + total + " + baslik", r1, "dealer(998)=" + total, "GOZLEM (satir sayisini DB ile karsilastir)");
                    if (!grpEmptyAmt(grp)) {
                        String amt = new java.math.BigDecimal(grp.get(0).get("a")).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace(".", "");
                        applyColFilter(colIdx("teminat limiti"), null, amt);
                        int f = totalRows();
                        String r2 = downloadFlow("6341_filtreli", "indir");
                        fn(sb, "F7", "Bayileri Indir (kolon filtresi uygulu, satir=" + f + ")", "indirilen dosya filtreli veriyle uyumlu mu", r2, "filtreli beklenen=" + f, "GOZLEM");
                        removeColFilter(colIdx("teminat limiti"));
                    }
                });
            } finally {
                kit.writeText(OUT.resolve("6341_tablo_fonksiyonlari.txt"), sb.toString());
                kit.progress("6341 tablo fonksiyonlari yazildi");
            }
        });
    }

    private static boolean grpEmptyAmt(List<Map<String, String>> grp) {
        return grp.isEmpty();
    }

    // ================================================================== FINANSAL KURUMLAR (#6343)

    @When("[S134G7] finansal kurumlar ekrani kaniti")
    public void finansalKurumlar() throws Exception {
        st("#6343 Finansal Kurumlar: ekran + tablo islevleri", false, () -> {
            openScreen("finansal kurumlar");
            capture("finansal kurumlar", "-", "6343_finansal_kurumlar", true);
            StringBuilder sb = new StringBuilder("# #6343 Finansal Kurumlar TABLO FONKSIYONLARI (firma 998; +7 pasif gecici satir eklendi)" + NL);
            String q = "FROM companyfactoring cf WHERE cf.companyid=" + COMPANY_ID;
            try {
                String total = dbn("SELECT count(*) " + q);
                int base = totalRows();
                fn(sb, "F0", "Baslangic toplam satir", "DB companyfactoring sayisi", base + " (" + pageInfo() + ")", "companyfactoring(998)=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                java.util.Map<String, String> dist = new java.util.LinkedHashMap<>();
                dist.put("finansal kurum", "SELECT count(DISTINCT cf.factoringid) " + q);
                dist.put("para birimi", "SELECT count(DISTINCT coalesce(cf.limitcurrency,'-')) " + q);
                dist.put("calisma modeli", "SELECT count(DISTINCT cf.workingmodeltype) " + q);
                dist.put("durum", "SELECT count(DISTINCT cf.active) " + q);
                dist.put("iskonto finansal kurum", "SELECT count(DISTINCT coalesce(cf.discountfactoringid::text,'-')) " + q);
                dist.put("dbs maliyet (%)", "SELECT count(DISTINCT cf.dbscost) " + q);
                dist.put("first loss (%)", "SELECT count(DISTINCT cf.firstloss) " + q);
                dist.put("fiyat (%)", "SELECT count(DISTINCT cf.bidrate) " + q);
                dist.put("limit ustu gonderim", "SELECT count(DISTINCT cf.allowoverlimit) " + q);
                dist.put("guncelleme tarihi", "SELECT count(DISTINCT to_char(cf.updatedon AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI')) " + q);
                dist.put("guncelleyen kullanici", "SELECT count(DISTINCT cf.updateduserid) " + q);
                enumerateFilters(sb, dist);
                sub(sb, "F2 durum", () -> filterFlow(sb, "durum", "pasif", null, "SELECT count(*) " + q + " AND cf.active=false", "Pasif"));
                sub(sb, "S1", () -> sortColumn(sb, "F3s", "finansal kurum", "text",
                        "SELECT f.name FROM companyfactoring cf JOIN factoring f ON f.id=cf.factoringid WHERE cf.companyid=" + COMPANY_ID + " ORDER BY f.name ASC LIMIT 1",
                        "SELECT f.name FROM companyfactoring cf JOIN factoring f ON f.id=cf.factoringid WHERE cf.companyid=" + COMPANY_ID + " ORDER BY f.name DESC LIMIT 1"));
                sub(sb, "S2", () -> sortColumn(sb, "F3s", "guncelleme tarihi", "text",
                        "SELECT to_char(min(updatedon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') " + q,
                        "SELECT to_char(max(updatedon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') " + q));
                sub(sb, "S3", () -> sortColumn(sb, "F3s", "dbs maliyet (%)", "amount", "SELECT min(dbscost) " + q, "SELECT max(dbscost) " + q));
                sub(sb, "S4", () -> sortColumn(sb, "F3s", "fiyat (%)", "amount", "SELECT min(bidrate) " + q, "SELECT max(bidrate) " + q));
                fn(sb, "F5", "Ust Filtrele / kayitli filtre", "(varsa)", "ekranda Filtrele butonu yok: navbar=" + Ls("return JSON.stringify(navbarBtns().map(function(b){return b.text;}));"), "-", "N/A (ekranda ust Filtrele yok; kodda da yok)");
                sub(sb, "F6", () -> {
                    String b0 = pageInfo();
                    boolean n2 = navTo("next");
                    String b1 = pageInfo();
                    int onP2 = rowsOnPage();
                    navTo("first");
                    fn(sb, "F6", "Sayfalama gezinme (sonraki sayfa)", "12 satir -> 2 sayfa; sayfa 2'de 2 satir", "once " + b0 + " -> sonraki tiklandi=" + n2 + " -> " + b1 + " sayfa2 satir=" + onP2, "toplam=" + total, onP2 == Integer.parseInt(total) - 10 ? "OK" : "GOZLEM");
                    int idx = colIdx("durum");
                    applyColFilter(idx, "pasif", null);
                    fn(sb, "F6", "Sayfalama + filtre (Durum=Pasif)", "7 pasif satir -> tek sayfa", "satir=" + totalRows() + " " + pageInfo(), "pasif=" + dbn("SELECT count(*) " + q + " AND cf.active=false"), "GOZLEM");
                    removeColFilter(idx);
                });
                fn(sb, "F7", "Indir / Excel butonu", "(varsa)", "navbar butonlari: " + Ls("return JSON.stringify(navbarBtns().map(function(b){return b.text;}));"), "-", "N/A (ekranda indirme butonu yok)");
            } finally {
                kit.writeText(OUT.resolve("6343_tablo_fonksiyonlari.txt"), sb.toString());
                kit.progress("6343 tablo fonksiyonlari yazildi");
            }
        });
    }

    // ================================================================== CARI HESAP (#6350)

    @When("[S134G7] cari hesap ekrani kaniti")
    public void cariHesap() throws Exception {
        st("#6350 Cari Hesap: ekran + tablo islevleri", false, () -> {
            openScreen("cari hesap");
            capture("cari hesap", "-", "6350_cari_hesap", true);
            StringBuilder sb = new StringBuilder("# #6350 Cari Hesap TABLO FONKSIYONLARI (firma 998)" + NL);
            String q = "FROM currentaccount ca WHERE ca.companyid=" + COMPANY_ID;
            try {
                String total = dbn("SELECT count(*) " + q);
                int base = totalRows();
                fn(sb, "F0", "Baslangic toplam satir", "DB currentaccount sayisi (varsayilan kayitli filtre yok)", base + " (" + pageInfo() + ")", "currentaccount(998)=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                java.util.Map<String, String> dist = new java.util.LinkedHashMap<>();
                dist.put("islem no", "SELECT count(DISTINCT coalesce(t.referenceno,a.referenceno,'')) FROM currentaccount ca LEFT JOIN auction a ON a.id=ca.auctionid LEFT JOIN tender t ON t.id=ca.tenderid WHERE ca.companyid=" + COMPANY_ID);
                dist.put("odeme yontemi", "SELECT count(DISTINCT ca.currentaccountmethod) " + q);
                dist.put("islem tipi", "SELECT count(DISTINCT ca.currentaccounttype) " + q);
                dist.put("islem durumu", "SELECT count(DISTINCT ca.currentaccountstate) " + q);
                dist.put("provizyon tutari", "SELECT count(DISTINCT ca.provisionamount) " + q);
                dist.put("borc", "SELECT count(DISTINCT ca.debitamount) " + q);
                dist.put("alacak", "SELECT count(DISTINCT ca.creditamount) " + q);
                dist.put("kalan bakiye", "SELECT count(DISTINCT ca.balanceamount) " + q);
                dist.put("aciklama", "SELECT count(DISTINCT ca.description) " + q);
                dist.put("islem baslama tarihi", "SELECT count(DISTINCT to_char(ca.createdon,'DD.MM.YYYY HH24:MI')) " + q);
                dist.put("islem bitis tarihi", "SELECT count(DISTINCT to_char(ca.updatedon,'DD.MM.YYYY HH24:MI')) " + q);
                dist.put("odeme tarihi", "SELECT count(DISTINCT to_char(ca.paymentdate AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI')) " + q);
                enumerateFilters(sb, dist);
                sub(sb, "F2 durum", () -> filterFlow(sb, "islem durumu", "provizyonda", null, "SELECT count(*) " + q + " AND ca.currentaccountstate='PENDING'", "Provizyonda"));
                sub(sb, "S1", () -> sortColumn(sb, "F3s", "odeme yontemi", "text",
                        "SELECT CASE min(ca.currentaccountmethod) WHEN 'EFT' THEN 'Havale/EFT' WHEN 'KK' THEN 'Kredi Kartı' ELSE min(ca.currentaccountmethod) END " + q,
                        "SELECT CASE max(ca.currentaccountmethod) WHEN 'EFT' THEN 'Havale/EFT' WHEN 'KK' THEN 'Kredi Kartı' ELSE max(ca.currentaccountmethod) END " + q));
                sub(sb, "S2", () -> sortColumn(sb, "F3s", "islem baslama tarihi", "text",
                        "SELECT to_char(min(ca.createdon),'DD.MM.YYYY HH24:MI') " + q, "SELECT to_char(max(ca.createdon),'DD.MM.YYYY HH24:MI') " + q));
                sub(sb, "S3", () -> sortColumn(sb, "F3s", "borc", "amount", "SELECT min(ca.debitamount) " + q, "SELECT max(ca.debitamount) " + q));
                sub(sb, "S4", () -> sortColumn(sb, "F3s", "kalan bakiye", "amount", "SELECT min(ca.balanceamount) " + q, "SELECT max(ca.balanceamount) " + q));
                topFilterFlow(sb, "cari", base, "SELECT count(*) " + q + " AND ca.completedpayment=true AND ca.remainingdebitamount IS NOT NULL", "Odendi");
                sub(sb, "F6", () -> {
                    String b0 = pageInfo();
                    boolean n2 = navTo("next");
                    String b1 = pageInfo();
                    String row2 = cell(0, 1);
                    navTo("first");
                    fn(sb, "F6", "Sayfalama gezinme (sonraki sayfa)", "sayfa 2'ye gecilir", "once " + b0 + " -> sonraki tiklandi=" + n2 + " -> " + b1 + " ilk satir islem no='" + row2 + "'", "toplam=" + total + " beklenen sayfa=" + (int) Math.ceil(Double.parseDouble(total) / 15.0), "GOZLEM");
                    int idx = colIdx("islem durumu");
                    applyColFilter(idx, "provizyonda", null);
                    fn(sb, "F6", "Sayfalama + filtre (Islem Durumu=Provizyonda)", "6 satir -> tek sayfa", "satir=" + totalRows() + " " + pageInfo(), "PENDING=" + dbn("SELECT count(*) " + q + " AND ca.currentaccountstate='PENDING'"), "GOZLEM");
                    removeColFilter(idx);
                });
                sub(sb, "F7", () -> {
                    String r1 = downloadFlow("6350", "indir");
                    fn(sb, "F7", "Cari Hesaplari Indir (filtresiz)", "dosya iner; satir = " + total + " + baslik", r1, "currentaccount(998)=" + total, "GOZLEM (satir sayisini DB ile karsilastir)");
                    int idx = colIdx("islem durumu");
                    applyColFilter(idx, "provizyonda", null);
                    int f = totalRows();
                    String r2 = downloadFlow("6350_filtreli", "indir");
                    fn(sb, "F7", "Cari Hesaplari Indir (kolon filtresi uygulu, satir=" + f + ")", "indirilen dosya filtreli veriyle uyumlu mu", r2, "filtreli beklenen=" + f, "GOZLEM");
                    removeColFilter(idx);
                });
            } finally {
                kit.writeText(OUT.resolve("6350_tablo_fonksiyonlari.txt"), sb.toString());
                kit.progress("6350 tablo fonksiyonlari yazildi");
            }
        });
    }

    // ------------------------------------------------------------------ CARI HESAP: Son 1 yil + sayfalama + toplamlar

    private static double amt(String s) {
        if (s == null) {
            return 0;
        }
        String t = s.replace("TL", "").replace(",", "").replace(' ', ' ').trim();
        if (t.isEmpty() || "—".equals(t) || "-".equals(t)) {
            return 0;
        }
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String[] colVals(int idx) {
        String s = Ls("var i=arguments[0];return rowTexts().map(function(x){return x[i];}).join('|');", idx);
        return s.isEmpty() ? new String[0] : s.split("[|]", -1);
    }

    @When("[S134G7] cari hesap sayfalama kaniti")
    public void cariSayfalama() throws Exception {
        st("#6350 Cari Hesap: Periyot=Son 1 yil, sayfalama, son sayfa, toplamlar, siralama", false, () -> {
            openScreen("cari hesap");
            waitGridData(30);
            StringBuilder sb = new StringBuilder("# #6350 Cari Hesap SAYFALAMA + TOPLAMLAR (firma 998, Periyot=Son 1 yil)" + NL);
            String q = "FROM currentaccount ca WHERE ca.companyid=" + COMPANY_ID;
            try {
                String total = dbn("SELECT count(*) " + q);
                fn(sb, "P0", "Varsayilan gorunum", "Bitis Tarihi Son 7 gun", totalRows() + " satir (" + pageInfo() + ")", "currentaccount(998)=" + total, "GOZLEM");
                sub(sb, "periyot", () -> {
                    if (!openTopFilter(sb, "P1")) {
                        return;
                    }
                    Object cur = L("return Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis).map(function(e){return (e.label||'?')+'='+(e.inputElement?e.inputElement.value:e.value);}).slice(0,8).join(' ; ');");
                    Object opened = L("var cs=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis);if(cs.length<2)return 'combo yok ('+cs.length+')';cs[1].opened=true;return 'acildi';");
                    ReproKit.sleep(900);
                    Object items = L("return Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent);}).join(' ; ');");
                    boolean picked = kit.clickElementFromPolled(6, lib + "return Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).filter(function(e){return fold(e.textContent)==='son 1 yil';})[0]||null;");
                    ReproKit.sleep(700);
                    boolean applied = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
                    ReproKit.sleep(1500);
                    waitIdle(30);
                    ReproKit.sleep(1500);
                    fn(sb, "P1", "Bitis Tarihi periyodu = Son 1 yil secilir ve uygulanir", "navbar etiketi Bitis Tarihi Son 1 yil", "combolar once: " + cur + " | combo#2=" + opened + " secenekler=" + items + " | secim=" + picked + " uygula=" + applied
                            + " | navbar=" + Ls("return JSON.stringify(navTags());"), "-", picked && applied ? "OK" : "FARK");
                });
                int rows = totalRows();
                int[] p = pg();
                fn(sb, "P2", "Sayfalama toplam satir ve sayfa sayisi (Bitis Tarihi Son 1 yil)", "satir=" + total + ", sayfa=" + (int) Math.ceil(Double.parseDouble(total) / 15.0),
                        rows + " satir (" + pageInfo() + ")", "currentaccount(998)=" + total, String.valueOf(rows).equals(total) ? "OK" : "FARK");
                snapFull("6350_son1yil_sayfalama");
                int iBorc = colIdx("borc");
                int iAlacak = colIdx("alacak");
                int iProv = colIdx("provizyon tutari");
                int iKalanOdeme = colIdx("kalan odeme");
                int iNo = colIdx("islem no");
                navTo("first");
                double sBorc = 0;
                double sAlacak = 0;
                double sProv = 0;
                double sKalan = 0;
                int n = 0;
                int pagesWalked = 0;
                java.util.Set<String> ids = new java.util.HashSet<>();
                StringBuilder perPage = new StringBuilder();
                for (int guard = 0; guard < 12; guard++) {
                    java.util.TreeMap<Integer, String[]> pr = pageRows();
                    pagesWalked++;
                    n += pr.size();
                    String firstNo = "-";
                    String lastNo = "-";
                    for (java.util.Map.Entry<Integer, String[]> e : pr.entrySet()) {
                        String[] c = e.getValue();
                        if ("-".equals(firstNo)) {
                            firstNo = c[iNo];
                        }
                        lastNo = c[iNo];
                        ids.add(c[iNo]);
                        sBorc += amt(c[iBorc]);
                        sAlacak += amt(c[iAlacak]);
                        sProv += amt(c[iProv]);
                        sKalan += amt(c[iKalanOdeme]);
                    }
                    perPage.append("sayfa").append(pagesWalked).append("=").append(pr.size()).append(" satir (g.size=").append(rowsOnPage()).append(", ilk ").append(firstNo).append(", son ")
                            .append(lastNo).append(") ").append(pageInfo()).append("; ");
                    if (!navTo("next")) {
                        break;
                    }
                }
                fn(sb, "P3", "Tum sayfalar gezilir, satirlar sayilir", "6 sayfa, toplam " + total + " satir (15*5 + 4)", pagesWalked + " sayfa gezildi, " + n + " satir, benzersiz islem no=" + ids.size() + " | " + perPage,
                        "currentaccount(998)=" + total, (pagesWalked == 6 && String.valueOf(n).equals(total)) ? "OK" : "FARK");
                String dBorc = dbn("SELECT coalesce(sum(ca.debitamount),0) " + q);
                String dAlacak = dbn("SELECT coalesce(sum(ca.creditamount),0) " + q);
                String dProv = dbn("SELECT coalesce(sum(ca.provisionamount),0) " + q);
                String dKalan = dbn("SELECT coalesce(sum(ca.remainingdebitamount),0) " + q);
                fn(sb, "P4", "Borc kolonu toplami (79 satir)", "= DB sum(debitamount)", String.format(java.util.Locale.ROOT, "%.2f", sBorc), "sum=" + dBorc, Math.abs(sBorc - Double.parseDouble(dBorc)) < 0.01 ? "OK" : "FARK");
                fn(sb, "P4", "Alacak kolonu toplami", "= DB sum(creditamount)", String.format(java.util.Locale.ROOT, "%.2f", sAlacak), "sum=" + dAlacak, Math.abs(sAlacak - Double.parseDouble(dAlacak)) < 0.01 ? "OK" : "FARK");
                fn(sb, "P4", "Provizyon Tutari kolonu toplami", "= DB sum(provisionamount)", String.format(java.util.Locale.ROOT, "%.2f", sProv), "sum=" + dProv, Math.abs(sProv - Double.parseDouble(dProv)) < 0.01 ? "OK" : "FARK");
                fn(sb, "P4", "Kalan Odeme kolonu toplami", "= DB sum(remainingdebitamount)", String.format(java.util.Locale.ROOT, "%.2f", sKalan), "sum=" + dKalan, Math.abs(sKalan - Double.parseDouble(dKalan)) < 0.01 ? "OK" : "FARK");
                navTo("last");
                fn(sb, "P5", "Son sayfa gercekten acilir", "aktif sayfa=6, 4 satir", pageInfo() + " satir=" + rowsOnPage() + " ilk islem no='" + cell(0, iNo) + "'", "79 - 75 = 4", (p != null && rowsOnPage() == 4) ? "OK" : "FARK");
                navTo("first");
                fn(sb, "P6", "Bakiye karti", "= DB en yeni kaydin balanceamount (-903.51)", Ls("return (document.querySelector('.dsn-navbar')||{innerText:''}).innerText.replace(/\\s+/g,' ').slice(0,120);"),
                        dbn("SELECT balanceamount FROM currentaccount WHERE companyid=" + COMPANY_ID + " ORDER BY createdon DESC LIMIT 1"), "GOZLEM");
                sub(sb, "S3", () -> sortColumn(sb, "F3s", "borc", "amount", "SELECT min(coalesce(ca.debitamount,0)) " + q, "SELECT max(coalesce(ca.debitamount,0)) " + q));
                sub(sb, "S4", () -> sortColumn(sb, "F3s", "alacak", "amount", "SELECT min(coalesce(ca.creditamount,0)) " + q, "SELECT max(coalesce(ca.creditamount,0)) " + q));
                sub(sb, "S5", () -> sortColumn(sb, "F3s", "kalan bakiye", "amount", "SELECT min(ca.balanceamount) " + q, "SELECT max(ca.balanceamount) " + q));
                sub(sb, "S6", () -> sortColumn(sb, "F3s", "provizyon tutari", "amount", "SELECT min(coalesce(ca.provisionamount,0)) " + q, "SELECT max(coalesce(ca.provisionamount,0)) " + q));
                sub(sb, "S7", () -> sortColumn(sb, "F3s", "islem baslama tarihi", "text",
                        "SELECT to_char(min(ca.createdon),'DD.MM.YYYY HH24:MI') " + q, "SELECT to_char(max(ca.createdon),'DD.MM.YYYY HH24:MI') " + q));
                sub(sb, "F6f", () -> {
                    int idx = colIdx("islem durumu");
                    applyColFilter(idx, "provizyonda", null);
                    fn(sb, "F6", "Sayfalama + filtre (Islem Durumu=Provizyonda, 79 satirlik gorunum)", "6 satir, 1 sayfa", "satir=" + totalRows() + " " + pageInfo(),
                            "PENDING=" + dbn("SELECT count(*) " + q + " AND ca.currentaccountstate='PENDING'"), "GOZLEM");
                    removeColFilter(idx);
                    fn(sb, "F6", "Filtre kalkinca", "79 satir, 6 sayfa", "satir=" + totalRows() + " " + pageInfo(), "toplam=" + total, "GOZLEM");
                });
            } finally {
                kit.writeText(OUT.resolve("6350_sayfalama_toplamlar.txt"), sb.toString());
                kit.progress("6350 sayfalama/toplamlar yazildi");
            }
        });
    }

    // ================================================================== ENTEGRASYON AYARLARI (#6352)

    @When("[S134G7] entegrasyon ayarlari ekrani kaniti")
    public void entegrasyon() throws Exception {
        st("#6352 Entegrasyon Ayarlari: 2 sekme ekran + tablo islevleri", false, () -> {
            menuCur = "";
            openScreen("entegrasyon ayarlari");
            String tabs = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dsn-tabbar__item')).filter(vis).map(function(e){return e.textContent.trim()+(e.classList.contains('dsn-tabbar__item--selected')?'(SECILI)':'');}).join(' | ');"));
            kit.note("Entegrasyon sekmeleri: " + tabs);
            kit.progress("6352 sekmeler: " + tabs);
            gotoTab("entegrasyon bilgileri");
            capture("entegrasyon ayarlari", "entegrasyon bilgileri", "6352_entegrasyon_entegrasyon_bilgileri", false);
            StringBuilder s1 = new StringBuilder("# #6352 Entegrasyon Bilgileri sekmesi TABLO FONKSIYONLARI (firma 998)" + NL);
            String integ = dbn("SELECT currentintegrator||' / '||integratoralias FROM company WHERE id=" + COMPANY_ID);
            String vals = String.valueOf(kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).map(function(e){return e.value;}).join(' | ');"));
            fn(s1, "F0", "Alan degerleri (Entegrator / Entegrasyon Alias)", "DB degerleri ile ayni", "input degerleri='" + vals + "'", "company 998 = " + integ, vals.contains(QA_ALIAS) ? "OK" : "FARK (veya DB dogrudan yazimi UI'a yansimadi)");
            for (String f : new String[] {"F1", "F2", "F3", "F4", "F5", "F6", "F7"}) {
                fn(s1, f, "Tablo islevi", "-", "Bu sekmede tablo yok: iki salt-okunur metin alani (Entegrator, Entegrasyon Aliasi) ve 'Entegrasyon Kodunu yeniden yarat' butonu; grid sayisi=" + kit.js("return Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"), "-", "N/A");
            }
            fn(s1, "F8", "'Entegrasyon Kodunu yeniden yarat' butonu", "yeni kod uretir (yikici)", "tiklanmadi: entegrasyon kodunu degistirir (dev'de kullanilan hesap); yalniz DOM'u kaydedildi", "-", "N/A (bilincli atlandi)");
            kit.writeText(OUT.resolve("6352_entegrasyon_bilgileri_tablo_fonksiyonlari.txt"), s1.toString());

            gotoTab("statik ip adresleri");
            capture("entegrasyon ayarlari", "statik ip adresleri", "6352_entegrasyon_statik_ip", true);
            StringBuilder sb = new StringBuilder("# #6352 Statik IP Adresleri sekmesi TABLO FONKSIYONLARI (firma 998; 3 gecici IP eklendi)" + NL);
            String q = "FROM staticipaddresses s WHERE s.taxnumber='" + TAX + "'";
            try {
                String total = dbn("SELECT count(*) " + q);
                int base = totalRows();
                fn(sb, "F0", "Baslangic toplam satir", "DB statik IP sayisi", base + " (" + pageInfo() + ")", "staticipaddresses(" + TAX + ")=" + total, String.valueOf(base).equals(total) ? "OK" : "FARK");
                java.util.Map<String, String> dist = new java.util.LinkedHashMap<>();
                dist.put("ip adresi", "SELECT count(DISTINCT s.ipaddress) " + q);
                dist.put("eklenme tarihi", "SELECT count(DISTINCT to_char(s.createdon AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI')) " + q);
                dist.put("ekleyen kullanici", "SELECT count(DISTINCT s.createduserid) " + q);
                enumerateFilters(sb, dist);
                fn(sb, "F2", "Filtre uygulama / Tumunu sec / Filtreyi kaldir", "(kolon filtresi varsa)", "kodda TableFilterManager yok; basliklar siralayici; bkz. F1 satirlari (dialog acilip acilmadigi)", "-", "N/A (kolon filtresi yok)");
                fn(sb, "F4", "Tumunu sec testi", "-", "filtre dialogu yok", "-", "N/A");
                sub(sb, "S1", () -> sortColumn(sb, "F3s", "ip adresi", "text",
                        "SELECT min(s.ipaddress) " + q, "SELECT max(s.ipaddress) " + q));
                sub(sb, "S2", () -> sortColumn(sb, "F3s", "eklenme tarihi", "text",
                        "SELECT to_char(min(s.createdon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') " + q,
                        "SELECT to_char(max(s.createdon) AT TIME ZONE 'Europe/Istanbul','DD.MM.YYYY HH24:MI') " + q));
                fn(sb, "F3s", "Siralama tutar kolonu", "-", "bu tabloda tutar kolonu yok (IP Adresi, Eklenme Tarihi, Ekleyen Kullanici)", "-", "N/A");
                sub(sb, "S3", () -> sortColumn(sb, "F3s", "ekleyen kullanici", "text", null, null));
                fn(sb, "F5", "Ust Filtrele / kayitli filtre", "(varsa)", "ekranda Filtrele butonu yok: navbar=" + Ls("return JSON.stringify(navbarBtns().map(function(b){return b.text;}));"), "-", "N/A");
                fn(sb, "F6", "Sayfalama + filtre", "kodda setPaginationEnabled(false)", "sayfalama: " + Ls("return JSON.stringify(pag());") + " satir=" + rowsOnPage(), "-", "N/A (sayfalama kapali; 3 satir)");
                fn(sb, "F7", "Indir / Excel butonu", "(varsa)", "yok", "-", "N/A");
                sub(sb, "IPEKLE", () -> {
                    boolean b = kit.clickElementFromPolled(6, lib + "return navPill('ip ekle');");
                    boolean open = b && waitFor(OV + "return !!o;", 12);
                    ReproKit.sleep(1500);
                    String t = overlayText();
                    String f = String.valueOf(kit.js(OV_FIELDS));
                    String bt = String.valueOf(kit.js(OV_STATE));
                    closeDlg();
                    fn(sb, "F8", "IP Ekle penceresi acilir/kapanir (kaydedilmez)", "pencere acilir", "tiklandi=" + b + " acildi=" + open + " metin=" + ReproKit.abbreviate(t, 400) + " alanlar=" + f + " butonlar=" + bt + " kapandi=" + !overlayOpen(), "staticip sayisi degismedi=" + dbn("SELECT count(*) " + q), "GOZLEM");
                });
                sub(sb, "SIL", () -> {
                    boolean b = kit.clickElementFromPolled(6, "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis)[0];if(b)b.scrollIntoView({block:'center'});return b||null;");
                    boolean open = b && waitFor(OV + "return !!o;", 12);
                    ReproKit.sleep(1200);
                    String t = overlayText();
                    String clicked = open ? confirmClick("hayir") : "";
                    ReproKit.sleep(1200);
                    fn(sb, "F8", "Satir sil (cop kutusu) onay penceresi -> Hayir", "onay penceresi; Hayir ile satir silinmez", "tiklandi=" + b + " acildi=" + open + " metin=" + ReproKit.abbreviate(t, 300) + " satir sonrasi=" + rowsOnPage(), "staticip sayisi=" + dbn("SELECT count(*) " + q), "GOZLEM");
                    if (overlayOpen()) {
                        closeDlg();
                    }
                });
            } finally {
                kit.writeText(OUT.resolve("6352_statik_ip_tablo_fonksiyonlari.txt"), sb.toString());
                kit.progress("6352 tablo fonksiyonlari yazildi");
            }
        });
    }

    // ------------------------------------------------------------------ geri alma + degerlendirme

    // ------------------------------------------------------------------ #6352 aksiyonlar (IP Ekle/Kaydet/Sil + kod yeniden yarat), tek seferlik

    private static final String ENT_IP = "192.0.2.77";
    private static final String OV_CONFIRM_BTN = OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){var t=fold(e.textContent);return t&&t.indexOf('vazgec')<0&&t.indexOf('iptal')<0&&t.indexOf('kapat')<0&&!e.disabled;});return bs.length?bs[bs.length-1]:null;";
    private static final String OV_BTN_PROBE = OV + "if(!o)return '';return JSON.stringify(Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){var s=getComputedStyle(b);return {text:(b.innerText||b.textContent||'').trim(),theme:b.getAttribute('theme')||'',bg:s.backgroundColor,color:s.color,border:s.border,radius:s.borderRadius};}));";
    private static final String YENIDEN_YARAT_BTN = "var bs=Array.from(document.querySelectorAll('vaadin-button')).filter(vis).filter(function(e){return fold(e.textContent).indexOf('yeniden yarat')>=0;});return bs.length?bs[0]:null;";
    private static final String OV_IP_FIELD = OV + "if(!o)return null;var tf=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis)[0];return tf?(tf.inputElement||tf.querySelector('input')):null;";

    private String entPwd() {
        List<Map<String, String>> r = kit.db("SELECT integratorpassword AS p FROM company WHERE id=?", COMPANY_ID);
        return r.isEmpty() ? null : r.get(0).get("p");
    }

    @When("[S134G7] entegrasyon aksiyon kaniti")
    public void entegrasyonAksiyon() throws Exception {
        st("#6352 aksiyonlar: IP Ekle (gecersiz/gecerli) + Sil + Entegrasyon kodu yeniden yarat (hepsi geri alinir)", false, () -> {
            final StringBuilder sb = new StringBuilder("# #6352 AKSIYON KANITI (firma 998; dev; tum degisiklikler geri alindi)" + NL);
            final String q = "FROM staticipaddresses s WHERE s.taxnumber='" + TAX + "'";
            List<Map<String, String>> comp = kit.db("SELECT currentintegrator, integratoralias FROM company WHERE id=?", COMPANY_ID);
            prevIntegrator = comp.get(0).get("currentintegrator");
            prevAlias = comp.get(0).get("integratoralias");
            final String prevPwd = entPwd();
            dataReverted = false;
            kit.note("ONCE: integrator='" + prevIntegrator + "' alias='" + prevAlias + "' pwd(null?)=" + (prevPwd == null) + " staticip=" + dbn("SELECT count(*) " + q));
            try (Connection c = wconn()) {
                c.setAutoCommit(true);
                try (PreparedStatement ps = c.prepareStatement("UPDATE company SET currentintegrator='INTEGRATION', integratoralias=? WHERE id=?")) {
                    ps.setString(1, QA_ALIAS);
                    ps.setLong(2, COMPANY_ID);
                    ps.executeUpdate();
                }
            }
            try {
                menuCur = "";
                openScreen("entegrasyon ayarlari");
                gotoTab("statik ip adresleri");
                ReproKit.sleep(1500);
                int base = totalRows();
                fn(sb, "A0", "Statik IP baslangic (bos tablo)", "0 satir", base + " satir; grid metni='" + ReproKit.abbreviate(Ls("var g=G();return g?T(g):'GRID YOK';"), 160) + "'", "staticip=" + dbn("SELECT count(*) " + q), base == 0 ? "OK" : "FARK");
                snap("6352_aks_bos_tablo");
                // 1) IP Ekle dialogu
                boolean b = kit.clickElementFromPolled(6, lib + "return navPill('ip ekle');");
                boolean open = b && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(1500);
                snap("6352_aks_ip_ekle_dialog");
                fn(sb, "A1", "IP Ekle dialogu (V2 gorunum)", "baslik 'IP Ekle', alan 'IP Adresi', Iptal / Kaydet", "tiklandi=" + b + " acildi=" + open + " metin=" + ReproKit.abbreviate(overlayText(), 200) + " butonlar=" + String.valueOf(kit.js(OV_BTN_PROBE)), "-", open ? "GOZLEM" : "FARK");
                Object fld = kit.js(OV_IP_FIELD);
                if (!(fld instanceof WebElement)) {
                    fn(sb, "A2", "IP alani", "bulunur", "bulunamadi", "-", "FARK");
                    closeDlg();
                    return;
                }
                // 2) gecersiz IP
                setValue((WebElement) fld, "abc");
                ReproKit.sleep(400);
                boolean kb = kit.clickElementFrom(OV_BTN_EXACT, "kaydet");
                String toast1 = kit.pollToast("ip", 6);
                ReproKit.sleep(800);
                fn(sb, "A2", "Gecersiz IP ('abc') + Kaydet", "'Gecerli bir IP adresi giriniz.' uyarisi; kayit olusmaz", "kaydet=" + kb + " toast='" + toast1 + "' dialog acik=" + overlayOpen() + " alan invalid=" + kit.js(OV + "if(!o)return null;var tf=Array.from(o.querySelectorAll('vaadin-text-field')).filter(vis)[0];return tf?tf.invalid:null;"), "staticip=" + dbn("SELECT count(*) " + q), "GOZLEM");
                // 3) gecerli IP
                fld = kit.js(OV_IP_FIELD);
                setValue((WebElement) fld, ENT_IP);
                ReproKit.sleep(400);
                kb = kit.clickElementFrom(OV_BTN_EXACT, "kaydet");
                String toast2 = kit.pollToast("kaydedildi", 8);
                ReproKit.sleep(1500);
                String dbIp = dbn("SELECT s.ipaddress||' | user='||s.createduserid " + q + " AND s.ipaddress='" + ENT_IP + "'");
                int afterAdd = totalRows();
                fn(sb, "A3", "Gecerli IP (" + ENT_IP + ") + Kaydet", "toast 'Degisiklikler kaydedildi.', dialog kapanir, tablo 1 satir, DB'de kayit", "kaydet=" + kb + " toast='" + toast2 + "' dialog kapandi=" + !overlayOpen() + " tablo satir=" + afterAdd + " ilk satir='" + ReproKit.abbreviate(Ls("var r=rowTexts();return r.length?r[0].join(' | '):'';"), 120) + "'", "DB: " + dbIp, afterAdd == 1 && !dbIp.startsWith("(bos)") ? "OK" : "FARK");
                snap("6352_aks_ip_eklendi");
                // 4) sil
                boolean sb2 = kit.clickElementFromPolled(6, "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis)[0];if(b)b.scrollIntoView({block:'center'});return b||null;");
                boolean so = sb2 && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(1200);
                String conf = overlayText();
                snap("6352_aks_sil_onay");
                String clicked = so ? confirmClick("evet") : "";
                String toast3 = kit.pollToast("kaydedildi", 8);
                ReproKit.sleep(1800);
                int afterDel = totalRows();
                fn(sb, "A4", "Satir sil (cop kutusu) -> Evet", "onay penceresi; Evet ile satir silinir, tablo bosalir", "tiklandi=" + sb2 + " onay='" + ReproKit.abbreviate(conf, 160) + "' evet=" + clicked + " toast='" + toast3 + "' tablo satir=" + afterDel, "staticip=" + dbn("SELECT count(*) " + q), afterDel == 0 ? "OK" : "FARK");
                snap("6352_aks_silindi_bos");
                // 5) kod yeniden yarat
                gotoTab("entegrasyon bilgileri");
                ReproKit.sleep(1500);
                String pwd0 = entPwd();
                boolean rb = kit.clickElementFromPolled(6, YENIDEN_YARAT_BTN);
                boolean ro = rb && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(1500);
                String codeTxt = overlayText();
                snap("6352_aks_kod_dialog");
                fn(sb, "A5", "Entegrasyon Kodunu yeniden yarat: dialog", "onay dialogu + yeni kod gosterilir (destek kullanicisi ise uyari)", "tiklandi=" + rb + " acildi=" + ro + " metin='" + ReproKit.abbreviate(codeTxt, 400) + "' butonlar=" + String.valueOf(kit.js(OV_BTN_PROBE)) + " toast='" + kit.pollToast("uyar", 2) + "'", "pwd degisti=" + !String.valueOf(pwd0).equals(String.valueOf(entPwd())), ro ? "GOZLEM" : "FARK");
                if (ro) {
                    kit.clickElementFrom(OV_BTN, "vazgec");
                    ReproKit.sleep(1200);
                    fn(sb, "A6", "Kod dialogu Vazgec", "dialog kapanir, DB degismez", "kapandi=" + !overlayOpen(), "pwd ayni=" + String.valueOf(pwd0).equals(String.valueOf(entPwd())), !overlayOpen() && String.valueOf(pwd0).equals(String.valueOf(entPwd())) ? "OK" : "FARK");
                    kit.clickElementFromPolled(6, YENIDEN_YARAT_BTN);
                    waitFor(OV + "return !!o;", 12);
                    ReproKit.sleep(1200);
                    String shown = overlayText();
                    boolean cb = kit.clickElementFromPolled(6, OV_CONFIRM_BTN);
                    String toast4 = kit.pollToast("", 6);
                    ReproKit.sleep(1800);
                    snap("6352_aks_kod_onay_sonrasi");
                    String pwd1 = entPwd();
                    fn(sb, "A7", "Kod dialogu onay (yeni kod uret)", "yeni kod uretilir; DB integratorpassword degisir", "onay tiklandi=" + cb + " gosterilen='" + ReproKit.abbreviate(shown, 300) + "' toast='" + toast4 + "' dialog acik=" + overlayOpen(), "pwd degisti=" + !String.valueOf(pwd0).equals(String.valueOf(pwd1)) + " (once uzunluk=" + (pwd0 == null ? "null" : pwd0.length()) + ", sonra uzunluk=" + (pwd1 == null ? "null" : pwd1.length()) + ")", "GOZLEM");
                    if (overlayOpen()) {
                        closeDlg();
                    }
                }
            } finally {
                String restore = "";
                try (Connection c = wconn()) {
                    c.setAutoCommit(true);
                    try (PreparedStatement ps = c.prepareStatement("UPDATE company SET currentintegrator=?, integratoralias=?, integratorpassword=? WHERE id=?")) {
                        ps.setString(1, prevIntegrator);
                        ps.setString(2, prevAlias);
                        ps.setString(3, prevPwd);
                        ps.setLong(4, COMPANY_ID);
                        restore += "company geri=" + ps.executeUpdate() + " ";
                    }
                    try (PreparedStatement ps = c.prepareStatement("DELETE FROM staticipaddresses WHERE taxnumber=? AND ipaddress=?")) {
                        ps.setString(1, TAX);
                        ps.setString(2, ENT_IP);
                        restore += "staticip silinen=" + ps.executeUpdate();
                    }
                } catch (Throwable t) {
                    restore += "GERI ALMA HATASI " + t;
                }
                List<Map<String, String>> after = kit.db("SELECT currentintegrator, integratoralias, (integratorpassword IS NOT DISTINCT FROM ?) AS pwdsame FROM company WHERE id=?", prevPwd, COMPANY_ID);
                String ipn = dbn("SELECT count(*) " + q);
                fn(sb, "A8", "GERI ALMA", "integrator/alias/parola onceki deger; statik IP 0", restore, "company=" + after + " staticip=" + ipn, "0".equals(ipn) ? "OK" : "FARK");
                kit.check("veri", "6352 aksiyon sonrasi staticip 0", "0".equals(ipn), "n=" + ipn);
                dataReverted = true;
                kit.writeText(OUT.resolve("6352_aksiyon_kaniti.txt"), sb.toString());
                kit.progress("6352 aksiyon kaniti yazildi");
            }
        });
    }

    // ------------------------------------------------------------------ #6344 Dogrudan Tahsilat Ayarlari

    private static final String[] DTS_COLS = {"dtsmodeltype", "dtsdefaultalgorithmtype", "dtsoverlimitalgorithmtype", "dtsalgorithmdocumenttype", "dtsautodiscountstarttype"};
    // enum siralari = ekrandaki secenek sirasi (kod: Arrays.asList(Enum.values()))
    private static final String[][] DTS_ENUMS = {
        {"ONLY_DBS", "DBS_AND_DISCOUNT", "DBS_AND_DISCOUNT_OPTIONAL"},
        {"LOWEST_COST", "LOWEST_RISK"},
        {"LOWEST_COST_LOW_SUPPLIER_RISK", "LOWEST_COST_LOW_FI_RISK", "LOWEST_RISK_SUPPLIER", "LOWEST_RISK_FI"},
        {"INVOICE", "CHECK_AND_INVOICE"},
        {"OPEN", "CLOSED"}};
    private static final String[] DTS_LABELS = {"DTS Modeli", "DTS Varsayılan Algoritma", "DTS Algoritma (Limit Üstü)", "DTS Algoritma Belge Tipi", "Otomatik İskonto Başlatma"};
    private static final String[][] DTS_TEXTS = {
        {"Sadece DBS", "DBS ve İskonto", "DBS ve İskonto (İsteğe Bağlı)"},
        {"En Düşük Maliyet ( Maliyet / First Loss Oranı / Kalan Limit )", "En Düşük Risk ( First Loss Oranı / Maliyet / Kalan Limit )"},
        {"En Düşük Maliyet (Satıcı Riski Düşük) ( Maliyet / First Loss Oranı / Kalan Limit )", "En Düşük Maliyet (FK Riski Düşük) ( Maliyet / Kalan Limit / First Loss Oranı )",
            "En Düşük Risk (Satıcı) ( First Loss Oranı / Kalan Limit / Maliyet)", "En Düşük Risk (FK) (Kalan Limit / First Loss Oranı / Maliyet )"},
        {"Fatura", "Çek + Fatura"},
        {"Açık", "Kapalı"}};

    private static final String DTS_FIELD_INPUT = "var i=arguments[0];var fs=Array.from(document.querySelectorAll('.dsn-form-grid > .dsn-field'));var f=fs[i];if(!f)return null;var c=f.querySelector('vaadin-combo-box');if(!c)return null;"
            + "c.scrollIntoView({block:'center'});return c.inputElement||c.querySelector('input')||c;";
    private static final String DTS_ITEM = "var i=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis);return it[i]||null;";
    private static final String DTS_ITEMS_TXT = "return Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).join(' ; ');";
    private static final String DTS_FIELD_VAL = "var i=arguments[0];var fs=Array.from(document.querySelectorAll('.dsn-form-grid > .dsn-field'));var c=fs[i]&&fs[i].querySelector('vaadin-combo-box');return c?String((c.inputElement?c.inputElement.value:c.value)||''):'(yok)';";
    private static final String DTS_FIELDS_STATE = "return JSON.stringify(Array.from(document.querySelectorAll('.dsn-form-grid > .dsn-field')).map(function(f){var c=f.querySelector('vaadin-combo-box');"
            + "return {label:String(f.label||f.getAttribute('label')||'').trim(),value:c?String((c.inputElement?c.inputElement.value:c.value)||''):'(combo yok)'};}));";
    private static final String DTS_PAGE_BTN = "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar,vaadin-dialog-overlay');})"
            + ".filter(function(e){return fold(e.textContent)===t;});if(!all.length)return null;all[all.length-1].scrollIntoView({block:'center'});return all[all.length-1];";
    private static final String DTS_PAGE_BTN_STATE = "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===t;});return all.length?(all[all.length-1].disabled?'PASIF':'AKTIF'):'YOK';";
    private static final String DTS_LAYOUT_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var o={};var g=document.querySelector('.dsn-form-grid');var cs=g?getComputedStyle(g):null;"
            + "o.formGrid=g?{cls:g.className,cols:cs.gridTemplateColumns,gap:cs.gap,w:Math.round(g.getBoundingClientRect().width),x:Math.round(g.getBoundingClientRect().x),y:Math.round(g.getBoundingClientRect().y)}:null;"
            + "o.fields=Array.from(document.querySelectorAll('.dsn-form-grid > .dsn-field')).map(function(f){var r=f.getBoundingClientRect();var c=f.querySelector('vaadin-combo-box');var l=f.querySelector('label,[class*=\"label\"]');var ls=l?getComputedStyle(l):null;"
            + "return {label:String(f.label||'').trim(),display:c?String((c.inputElement?c.inputElement.value:c.value)||''):'',x:Math.round(r.x),y:Math.round(r.y),w:Math.round(r.width),h:Math.round(r.height),theme:c?c.getAttribute('theme'):'',labelFont:ls?ls.fontSize+'/'+ls.fontWeight:'',labelColor:ls?ls.color:''};});"
            + "var ab=document.querySelector('.dsn-actions');o.actions=ab?{cls:ab.className,justify:getComputedStyle(ab).justifyContent,gap:getComputedStyle(ab).gap,y:Math.round(ab.getBoundingClientRect().y)}:null;"
            + "o.buttons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).map(function(b){var s=getComputedStyle(b);var r=b.getBoundingClientRect();"
            + "return {text:T(b),theme:b.getAttribute('theme')||'',cls:(b.getAttribute('class')||'').substring(0,80),bg:s.backgroundColor,color:s.color,border:s.border,radius:s.borderRadius,w:Math.round(r.width),h:Math.round(r.height),x:Math.round(r.x),y:Math.round(r.y),disabled:b.hasAttribute('disabled')};});"
            + "var n=document.querySelector('.dsn-navbar');o.navbarTitle=n&&n.querySelector('.dsn-navbar__title')?T(n.querySelector('.dsn-navbar__title')):'';o.navbarButtons=n?Array.from(n.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn')).filter(vis).map(T):[];"
            + "o.gridCount=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"
            + "o.bodyText=(document.body.innerText||'').replace(/\\s+/g,' ').substring(0,1500);return JSON.stringify(o,null,1);";

    private List<String> dtsRow() {
        List<Map<String, String>> r = kit.db("SELECT dtsmodeltype,dtsdefaultalgorithmtype,dtsoverlimitalgorithmtype,dtsalgorithmdocumenttype,dtsautodiscountstarttype,updateduserid,updatedon::text AS uo FROM companydtssettings WHERE companyid=?", COMPANY_ID);
        List<String> out = new ArrayList<>();
        if (r.isEmpty()) {
            return out;
        }
        for (String c : DTS_COLS) {
            out.add(String.valueOf(r.get(0).get(c)));
        }
        out.add(String.valueOf(r.get(0).get("updateduserid")));
        out.add(String.valueOf(r.get(0).get("uo")));
        return out;
    }

    private String dtsSideEffects() {
        return "dts(998) n=" + dbn("SELECT count(*)||' max_id='||coalesce(max(id),0) FROM dts WHERE companyid=?", COMPANY_ID)
                + " | dbsdocs toplam=" + dbn("SELECT count(*) FROM dbsdocs")
                + " | dtsauction toplam=" + dbn("SELECT count(*)||' max_id='||coalesce(max(id),0) FROM dtsauction");
    }

    /** field'inci alanin degerini seceneklerden idx'e ayarlar; secenek listesini ve sonucu dondurur. */
    private String dtsPick(int field, int idx, String snapName) throws Exception {
        boolean opened = kit.clickElementFromPolled(8, DTS_FIELD_INPUT, field);
        ReproKit.sleep(900);
        String items = String.valueOf(kit.js(DTS_ITEMS_TXT));
        if (snapName != null) {
            snap(snapName);
        }
        boolean picked = opened && kit.clickElementFromPolled(8, DTS_ITEM, idx);
        ReproKit.sleep(900);
        waitIdle(10);
        Object v = kit.js(DTS_FIELD_VAL, field);
        kit.js("var i=arguments[0];var fs=Array.from(document.querySelectorAll('.dsn-form-grid > .dsn-field'));var c=fs[i]&&fs[i].querySelector('vaadin-combo-box');if(c&&c.opened)c.opened=false;return true;", field);
        return "alan=" + DTS_LABELS[field] + " acildi=" + opened + " secenekler=[" + items + "] tiklandi=" + picked + " ekran degeri='" + v + "'";
    }

    private boolean dtsPageClick(String foldText) {
        return kit.clickElementFromPolled(8, DTS_PAGE_BTN, foldText);
    }

    @When("[S134G7] dogrudan tahsilat ayarlari kaniti")
    public void dogrudanTahsilat() throws Exception {
        st("#6344 Dogrudan Tahsilat Ayarlari: ekran kaniti + alan degistir/Kaydet/Manuel tetikle + geri al (company 998)", false, () -> {
            final StringBuilder sb = new StringBuilder("# #6344 DOGRUDAN TAHSILAT AYARLARI KANITI (firma 998; dev; tum degisiklikler geri alinir)" + NL);
            final List<String> orig = dtsRow();
            Assert.assertFalse(orig.isEmpty(), "companydtssettings 998 kaydi yok");
            kit.note("DTS ONCE: " + orig);
            sb.append("ONCE (DB companydtssettings 998): ").append(orig).append(NL);
            // hedef = her alan icin sonraki secenek (model/baslatma degisince otomatik iskonto uygun olmaz => Manuel tetikle etkisiz)
            final int[] origIdx = new int[5];
            final int[] newIdx = new int[5];
            final List<String> target = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                origIdx[i] = java.util.Arrays.asList(DTS_ENUMS[i]).indexOf(orig.get(i));
                Assert.assertTrue(origIdx[i] >= 0, "Bilinmeyen enum degeri: " + orig.get(i));
                newIdx[i] = (origIdx[i] + 1) % DTS_ENUMS[i].length;
                target.add(DTS_ENUMS[i][newIdx[i]]);
            }
            sb.append("HEDEF (UI ile ayarlanacak): ").append(target).append(NL);
            try {
                // ---- 1) ekran
                menuCur = "";
                openScreen("dogrudan tahsilat ayarlari");
                waitBody("dts modeli", 30);
                waitIdle(20);
                ReproKit.sleep(1500);
                snapFull("6344_dogrudan_tahsilat");
                String layout = String.valueOf(kit.js(DTS_LAYOUT_JS));
                kit.writeText(OUT.resolve("6344_dogrudan_tahsilat_dom.txt"), "FIRMA=" + curFirm + " (company 998)" + NL + "URL=" + d().getCurrentUrl() + NL + "SIDEBAR=" + kit.js(SIDEBAR_JS) + NL + "=== DOM ===" + NL + layout + NL
                        + "=== JS_DOM (genel) ===" + NL + kit.js(JS_DOM));
                String state = String.valueOf(kit.js(DTS_FIELDS_STATE));
                kit.note("DTS alan durumu: " + state);
                fn(sb, "A0", "Ekran + alan degerleri = DB", "5 alan; ekran degerleri DB enum karsiliklari", state, "DB=" + orig.subList(0, 5), "GOZLEM");
                for (int i = 0; i < 5; i++) {
                    String exp = DTS_TEXTS[i][origIdx[i]];
                    String got = String.valueOf(kit.js(DTS_FIELD_VAL, i));
                    boolean ok = ReproKit.fold(exp).equals(ReproKit.fold(got));
                    fn(sb, "A0." + (i + 1), "Alan '" + DTS_LABELS[i] + "' ekran degeri = DB", "'" + exp + "'", "'" + got + "'", orig.get(i), ok ? "OK" : "FARK");
                    kit.check("6344", "Alan ekranda DB ile ayni: " + DTS_LABELS[i], ok, "ekran='" + got + "' beklenen='" + exp + "'");
                }
                sb.append("BUTON/YERLESIM: ").append(layout.replace("\n", " ")).append(NL);
                sb.append("Kaydet durumu=").append(kit.js(DTS_PAGE_BTN_STATE, "kaydet")).append(" Manuel durumu=").append(kit.js(DTS_PAGE_BTN_STATE, "manuel otomatik iskonto tetikle")).append(NL);

                // ---- 2) alanlari degistir (bir acilir liste goruntusu)
                for (int i = 0; i < 5; i++) {
                    String r = dtsPick(i, newIdx[i], i == 0 ? "6344_aks_acilir_liste" : null);
                    sb.append("A1.").append(i + 1).append(" ").append(r).append(NL);
                    boolean ok = ReproKit.fold(DTS_TEXTS[i][newIdx[i]]).equals(ReproKit.fold(String.valueOf(kit.js(DTS_FIELD_VAL, i))));
                    kit.check("6344", "Alan degistirildi: " + DTS_LABELS[i], ok, r);
                }
                snap("6344_aks_degistirildi");
                sb.append("DB (kaydetmeden): ").append(dtsRow()).append(" (degismemeli: ").append(orig).append(")").append(NL);

                // ---- 3) Kaydet -> Hayir
                boolean kb = dtsPageClick("kaydet");
                boolean ko = kb && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(1200);
                String confText = overlayText();
                snap("6344_aks_kaydet_onay");
                String btns = String.valueOf(kit.js(OV_BTN_PROBE));
                fn(sb, "A2", "Kaydet -> onay penceresi", "'Onay' + 'Dogrudan tahsilat ayarlarini kaydetmek istediginize emin misiniz?', Evet / Hayir", "tiklandi=" + kb + " acildi=" + ko + " metin='" + ReproKit.abbreviate(confText, 220) + "' butonlar=" + btns + " Kaydet durumu=" + kit.js(DTS_PAGE_BTN_STATE, "kaydet"), "-", ko ? "GOZLEM" : "FARK");
                String no = ko ? confirmClick("hayir") : "";
                ReproKit.sleep(1500);
                List<String> afterNo = dtsRow();
                boolean noOk = afterNo.subList(0, 5).equals(orig.subList(0, 5)) && !overlayOpen();
                fn(sb, "A3", "Kaydet -> Hayir", "pencere kapanir; DB degismez; Kaydet butonu tekrar aktif", "hayir tiklandi (pencere metni='" + ReproKit.abbreviate(no, 60) + "') pencere kapandi=" + !overlayOpen() + " Kaydet durumu=" + kit.js(DTS_PAGE_BTN_STATE, "kaydet"), "DB=" + afterNo, noOk ? "OK" : "FARK");
                kit.check("6344", "Kaydet->Hayir DB degismedi", noOk, String.valueOf(afterNo));

                // ---- 4) Kaydet -> Evet
                kb = dtsPageClick("kaydet");
                ko = kb && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(900);
                String yes = ko ? confirmClick("evet") : "";
                String toast = kit.pollToast("kaydedildi", 10);
                ReproKit.sleep(1500);
                waitIdle(15);
                List<String> afterYes = dtsRow();
                boolean yesOk = afterYes.subList(0, 5).equals(target);
                snap("6344_aks_kaydedildi");
                fn(sb, "A4", "Kaydet -> Evet", "toast 'Dogrudan tahsilat ayarlari kaydedildi.'; DB 5 alan yeni degerde; updateduserid=1634", "tiklandi=" + kb + " evet=" + (yes.isEmpty() ? "yok" : "tiklandi") + " toast='" + toast + "' Kaydet durumu=" + kit.js(DTS_PAGE_BTN_STATE, "kaydet"), "DB=" + afterYes + " (hedef " + target + ")", yesOk ? "OK" : "FARK");
                kit.check("6344", "Kaydet->Evet DB yeni deger", yesOk, String.valueOf(afterYes));
                kit.check("6344", "Kaydet toast", toast != null && ReproKit.fold(toast).contains("kaydedildi"), String.valueOf(toast));

                // ---- 5) ekrani yenile: kalici mi
                // F5 oturumu dusuruyor (1. kosum): baska menuye gidip geri don
                menuCur = "";
                openScreen("entegrasyon ayarlari");
                ReproKit.sleep(1500);
                menuCur = "";
                openScreen("dogrudan tahsilat ayarlari");
                waitBody("dts modeli", 40);
                waitIdle(20);
                ReproKit.sleep(2000);
                String st2 = String.valueOf(kit.js(DTS_FIELDS_STATE));
                boolean persist = true;
                for (int i = 0; i < 5; i++) {
                    persist &= ReproKit.fold(DTS_TEXTS[i][newIdx[i]]).equals(ReproKit.fold(String.valueOf(kit.js(DTS_FIELD_VAL, i))));
                }
                fn(sb, "A5", "Yenileme (F5) sonrasi kalicilik", "ekran yeni degerleri gosterir", st2, "DB=" + dtsRow().subList(0, 5), persist ? "OK" : "FARK");
                kit.check("6344", "Yenileme sonrasi yeni degerler ekranda", persist, st2);

                // ---- 6) Manuel Otomatik Iskonto Tetikle
                String se0 = dtsSideEffects();
                List<String> cur = dtsRow();
                boolean eligible = "DBS_AND_DISCOUNT".equals(cur.get(0)) && "OPEN".equals(cur.get(4));
                sb.append("Yan etki oncesi: ").append(se0).append(" | otomatik iskonto uygun mu (DBS_AND_DISCOUNT+OPEN)=").append(eligible).append(NL);
                boolean mb = dtsPageClick("manuel otomatik iskonto tetikle");
                boolean mo = mb && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(1200);
                String mText = overlayText();
                snap("6344_aks_tetikle_onay");
                fn(sb, "A6", "Manuel Otomatik Iskonto Tetikle -> onay penceresi", "'Otomatik iskonto surecini simdi baslatmak istiyor musunuz?' + 'Ilgili firma icin algoritma anlik olarak calistirilacaktir.' Evet / Hayir", "tiklandi=" + mb + " acildi=" + mo + " metin='" + ReproKit.abbreviate(mText, 260) + "' butonlar=" + kit.js(OV_BTN_PROBE), "-", mo ? "GOZLEM" : "FARK");
                if (mo) {
                    confirmClick("hayir");
                    ReproKit.sleep(1500);
                    fn(sb, "A7", "Manuel tetikle -> Hayir", "pencere kapanir; yan etki yok; buton tekrar aktif", "pencere kapandi=" + !overlayOpen() + " buton durumu=" + kit.js(DTS_PAGE_BTN_STATE, "manuel otomatik iskonto tetikle"), dtsSideEffects(), !overlayOpen() && se0.equals(dtsSideEffects()) ? "OK" : "FARK");
                }
                if (!eligible) {
                    boolean mb2 = dtsPageClick("manuel otomatik iskonto tetikle");
                    boolean mo2 = mb2 && waitFor(OV + "return !!o;", 12);
                    ReproKit.sleep(900);
                    String my = mo2 ? confirmClick("evet") : "";
                    String mt = kit.pollToast("iskonto", 12);
                    ReproKit.sleep(2500);
                    waitIdle(15);
                    String se1 = dtsSideEffects();
                    snap("6344_aks_tetikle_sonrasi");
                    fn(sb, "A8", "Manuel tetikle -> Evet (firma otomatik iskonto icin uygun DEGIL: model/baslatma degistirildi => etkisiz)", "toast 'Manuel otomatik iskonto tetikleme baslatildi.'; dts/dtsauction/dbsdocs degismez", "tiklandi=" + mb2 + " evet=" + (my.isEmpty() ? "yok" : "tiklandi") + " toast='" + mt + "' buton durumu=" + kit.js(DTS_PAGE_BTN_STATE, "manuel otomatik iskonto tetikle"), "once: " + se0 + " | sonra: " + se1, se0.equals(se1) ? "OK" : "FARK");
                    kit.check("6344", "Manuel tetikle yan etkisiz", se0.equals(se1), se0 + " -> " + se1);
                } else {
                    sb.append("A8 ATLANDI: firma otomatik iskonto icin uygun (gercek iskonto baslatabilir)").append(NL);
                }

                // ---- 7) UI ile geri al
                for (int i = 0; i < 5; i++) {
                    sb.append("A9.").append(i + 1).append(" ").append(dtsPick(i, origIdx[i], null)).append(NL);
                }
                kb = dtsPageClick("kaydet");
                ko = kb && waitFor(OV + "return !!o;", 12);
                ReproKit.sleep(900);
                if (ko) {
                    confirmClick("evet");
                }
                String toastRb = kit.pollToast("kaydedildi", 10);
                ReproKit.sleep(1800);
                List<String> afterRb = dtsRow();
                boolean rbOk = afterRb.subList(0, 5).equals(orig.subList(0, 5));
                snap("6344_aks_geri_alindi");
                fn(sb, "A9", "Alanlari eski degere cevir + Kaydet -> Evet (UI ile geri alma)", "DB 5 alan baslangic degerinde", "toast='" + toastRb + "' kaydet tiklandi=" + kb, "DB=" + afterRb, rbOk ? "OK" : "FARK");
                kit.check("6344", "UI ile geri alma DB baslangic", rbOk, String.valueOf(afterRb));
            } finally {
                String restore = "";
                try (Connection c = wconn()) {
                    c.setAutoCommit(true);
                    try (PreparedStatement ps = c.prepareStatement("UPDATE companydtssettings SET dtsmodeltype=?, dtsdefaultalgorithmtype=?, dtsoverlimitalgorithmtype=?, dtsalgorithmdocumenttype=?, dtsautodiscountstarttype=?, updateduserid=?::bigint, updatedon=?::timestamptz WHERE companyid=?")) {
                        for (int i = 0; i < 5; i++) {
                            ps.setString(i + 1, orig.get(i));
                        }
                        ps.setString(6, orig.get(5));
                        ps.setString(7, orig.get(6));
                        ps.setLong(8, COMPANY_ID);
                        restore = "SQL denetim alanlari + degerler geri=" + ps.executeUpdate();
                    }
                } catch (Throwable t) {
                    restore = "GERI ALMA HATASI " + t;
                }
                List<String> fin = dtsRow();
                boolean finOk = fin.equals(orig);
                fn(sb, "A10", "GERI ALMA (denetim alanlari dahil)", "companydtssettings 998 tum alanlar baslangic degerinde", restore, "DB=" + fin + " (baslangic " + orig + ")", finOk ? "OK" : "FARK");
                kit.check("veri", "6344 companydtssettings 998 baslangicta", finOk, String.valueOf(fin));
                sb.append("YAN ETKI SONRASI: ").append(dtsSideEffects()).append(NL);
                kit.writeText(OUT.resolve("6344_aksiyon_kaniti.txt"), sb.toString());
                kit.progress("6344 aksiyon kaniti yazildi");
            }
        });
    }

    @When("[S134G7] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' onceki='" + prevShellVal + "'");
        });
    }

    @Then("[S134G7] DB read-back ve degerlendirme")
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
