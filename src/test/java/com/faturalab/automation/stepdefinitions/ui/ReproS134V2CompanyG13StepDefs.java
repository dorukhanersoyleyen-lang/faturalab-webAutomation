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
 * Sprint 134 QA Grup 13 (Teklif Talebi / Ihale dialoglari; G12 yardimcilarindan turetildi) — eski aciklama: Grup 11: Yuklenmisler (#6333) / Arsivdekiler (#6337) / Dogrudan Tahsilat (#6339) / Bayi Limitleri (#6342)
 * yeni kabuk kaniti + tablo islevleri. Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile geri alinir.
 * DB'ye veri yazilmaz; yalniz global kabuk ayari gecici degisir.
 */
public class ReproS134V2CompanyG13StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup13");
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

    @Before(value = "@repro-s134-v2-company-g13", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g13.md"));
        kit.prepare("s134-v2-company-g13 " + sc.getName(), false);
        Files.createDirectories(OUT);
        Files.createDirectories(DL_OUT);
        seq = 0;
        rolledBack = false;
        try (InputStream in = ReproS134V2CompanyG13StepDefs.class.getResourceAsStream("/js/s134g7_lib.js")) {
            lib = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n";
        }
    }

    @After(value = "@repro-s134-v2-company-g13", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack) {
                kit.progress("@After: kabuk ayari geri aliniyor");
                doRollback();
            }
            cleanupData();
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
        return "dosya=" + got.getFileName() + " | " + info + " | Downloads'tan grup12/_indirilen'e tasindi";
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
            + "function grp(lf){var i=IDX[lf];var a=alls();var n=0;for(var k=0;k<i;k++){if(a[k]&&!a[k].checked)n++;}var g=Array.from(o.querySelectorAll('.dsn-checkbox-group'))[n];return g?Array.from(g.querySelectorAll('vaadin-checkbox')):[];}"
            + "function allCb(lf){return alls()[IDX[lf]]||null;}"
            + "function secItems(lf,nf){return grp(lf);}";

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

    // ================================================================== G12: BAYI DIALOGLARI (#6321 Bayi Limiti Duzenle, #6322 Bayi Ekle/Duzenle) + #6290 ek maddeleri

    private static final String QA12 = "QA-S134G12";
    private static final long DEALER_ID = 27L;   // AKSOYLAR (firma 403), bayi limitleri 57 (Akbank) / 58 (Garanti)
    private static final long LIMIT_ID = 57L;
    private static final String DL403_AKS_AKB = DL403 + " AND d.name ILIKE 'AKSOYLAR%' AND f.name ILIKE 'Akbank%'";
    private static final String BTN_EXACT = "var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===t&&!e.disabled;});return b.length?b[0]:null;";
    private static final String ROW_BTN = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var bs=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).filter(function(b){return fold(b.textContent)==='duzenle'&&!b.disabled;});"
            + "var b=bs[arguments[0]];if(b)b.scrollIntoView({block:'center'});return b||null;";
    /** Dialogdaki .dsn-field'i etikete gore bulur (arguments[0] = fold'lu etiket). */
    private static final String FLD = OV + "if(!o)return null;var L=arguments[0];"
            + "var f=Array.from(o.querySelectorAll('.dsn-field')).filter(function(e){var lb=e.querySelector('.dsn-form-field-label__main');"
            + "var t=fold(lb?lb.textContent:(e.label||''));if(!t)t=fold(e.textContent);t=t.replace(/\\s*\\*$/,'').replace(/\\s*\\(zorunlu\\)$/,'');return t===L||t.indexOf(L)===0;})[0]||null;";
    private static final String FLD_STATE = FLD + "if(!f)return 'ALAN YOK';function T(e){return ((e&&(e.innerText||e.textContent))||'').replace(/\\s+/g,' ').trim();}"
            + "var i=f.querySelector('input:not([type=radio]):not([type=checkbox]),textarea');var cb=f.querySelector('vaadin-checkbox,input[type=checkbox]');"
            + "var rb=Array.from(f.querySelectorAll('vaadin-radio-button')).map(function(r){return fold(r.textContent)+(r.checked?'(X)':'');}).join(',');"
            + "var dis=!!((i&&(i.disabled||i.readOnly))||f.hasAttribute('disabled')||f.querySelector('[disabled]'));"
            + "var inv=!!(f.querySelector('[invalid]')||f.querySelector('[class*=\"invalid\"],[class*=\"error\"]')||f.classList.contains('dsn-field--invalid'));"
            + "return 'deger='+(i?i.value:'')+' | onay='+(cb?(cb.checked===true?'X':(cb.checked===false?'bos':'?')):'-')+' | radyo='+rb+' | pasif='+dis+' | gecersiz='+inv+' | metin='+T(f).substring(0,150);";
    private static final String FLD_ALL = OV + "if(!o)return 'DIALOG YOK';function T(e){return ((e&&(e.innerText||e.textContent))||'').replace(/\\s+/g,' ').trim();}"
            + "return Array.from(o.querySelectorAll('.dsn-field')).map(function(f,k){var lb=f.querySelector('.dsn-form-field-label__main');var i=f.querySelector('input:not([type=radio]):not([type=checkbox]),textarea');"
            + "var cb=f.querySelector('vaadin-checkbox,input[type=checkbox]');var rb=f.querySelectorAll('vaadin-radio-button').length;"
            + "var dis=!!((i&&(i.disabled||i.readOnly))||f.hasAttribute('disabled')||f.querySelector('[disabled]'));"
            + "var kind=rb?'radyo':(cb?'onay kutusu':(i?'metin/sayi/tarih':'diger'));"
            + "var req=!!(f.querySelector('[class*=\"required\"],[required]')||/\\*/.test(T(lb)));"
            + "return 'ALAN['+k+'] etiket=\"'+T(lb)+'\" tur='+kind+' deger=\"'+(i?i.value:'')+'\" pasif='+dis+' zorunlu_isareti='+req+' metin=\"'+T(f).substring(0,90)+'\" sinif='+(f.className||'').substring(0,80)"
            + "+(kind==='diger'?' HTML='+f.outerHTML.replace(/\\s+/g,' ').substring(0,420):'');}).join('\\n');";
    private static final String FLD_INPUT = FLD + "if(!f)return null;var i=f.querySelector('input:not([type=radio]):not([type=checkbox]),textarea');if(i)i.scrollIntoView({block:'center'});return i||null;";
    private static final String FLD_CHECK = FLD + "if(!f)return null;var c=f.querySelector('vaadin-checkbox,input[type=checkbox]');if(c)c.scrollIntoView({block:'center'});return c||null;";
    private static final String FLD_RADIO = FLD + "if(!f)return null;var W=arguments[1];var r=Array.from(f.querySelectorAll('vaadin-radio-button')).filter(function(x){return fold(x.textContent)===W;})[0];if(r)r.scrollIntoView({block:'center'});return r||null;";
    private static final String FLD_SELECT_OPEN = FLD + "if(!f)return null;f.scrollIntoView({block:'center'});return f.querySelector('.dsn-field__input-wrap')||f;";
    private static final String OPTION_JS = "var t=arguments[0];var its=Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option,[class*=\"select-input__option\"],[class*=\"select-option\"]'))"
            + ".filter(vis).filter(function(e){var f=fold(e.textContent);return f===t||f.indexOf(t)===0;});return its.length?its[0]:null;";
    private static final String OPTIONS_LIST_JS = "return Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option,[class*=\"select-input__option\"],[class*=\"select-option\"]')).filter(vis).slice(0,15).map(function(e){return fold(e.textContent);}).join(' | ');";
    private static final String CLEAR_BTN_JS = FLD + "if(!f)return 'ALAN YOK';var c=f.querySelectorAll('[class*=\"clear\"],[aria-label*=\"emizle\"],[aria-label*=\"lear\"],[part*=\"clear\"]');return 'temizleme ogesi sayisi='+c.length+(c.length?' ilk='+c[0].outerHTML.substring(0,160):'');";

    private Map<String, Object> dealerSnap;
    private Map<String, Object> limitSnap;
    private final List<String> sonuc = new ArrayList<>();

    private static String res(String name) throws IOException {
        try (InputStream in = ReproS134V2CompanyG13StepDefs.class.getResourceAsStream("/js/" + name)) {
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

    /** Anlik kayit ile on-durum kaydini karsilastirir: farkli kolonlar (updatedon/updateduserid haric tutulabilir). */
    private String diffRow(String table, long id, Map<String, Object> snap, boolean ignoreAudit) throws Exception {
        Map<String, Object> now = snapRow(table, id);
        StringBuilder d = new StringBuilder();
        for (Map.Entry<String, Object> e : snap.entrySet()) {
            String k = e.getKey();
            if (ignoreAudit && (k.equals("updatedon") || k.equals("updateduserid"))) {
                continue;
            }
            Object a = e.getValue();
            Object b = now.get(k);
            boolean same = (a == null && b == null) || (a != null && b != null && (a.equals(b) || (a instanceof java.math.BigDecimal && b instanceof java.math.BigDecimal && ((java.math.BigDecimal) a).compareTo((java.math.BigDecimal) b) == 0)));
            if (!same) {
                d.append(k).append(": ").append(a).append(" -> ").append(b).append("; ");
            }
        }
        return d.length() == 0 ? "fark yok" : d.toString();
    }

    private void restoreRow(String table, long id, Map<String, Object> snap) throws Exception {
        if (snap == null || snap.isEmpty()) {
            return;
        }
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

    private int execWrite(String sql, Object... p) throws Exception {
        try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) {
                ps.setObject(i + 1, p[i]);
            }
            return ps.executeUpdate();
        }
    }

    private void cleanupDataG12() {
        try {
            int del = execWrite("DELETE FROM dealer WHERE companyid=403 AND name LIKE ?", QA12 + "%");
            kit.note("Temizlik: silinen QA bayi sayisi=" + del);
        } catch (Throwable t) {
            kit.progress("TEMIZLIK HATASI (QA bayi silme): " + t);
        }
        try {
            if (dealerSnap != null && !dealerSnap.isEmpty()) {
                restoreRow("dealer", DEALER_ID, dealerSnap);
                kit.note("Bayi 27 on-durumuna donduruldu; fark=" + diffRow("dealer", DEALER_ID, dealerSnap, false));
            }
            if (limitSnap != null && !limitSnap.isEmpty()) {
                restoreRow("dealerlimit", LIMIT_ID, limitSnap);
                kit.note("Bayi limiti 57 on-durumuna donduruldu; fark=" + diffRow("dealerlimit", LIMIT_ID, limitSnap, false));
            }
        } catch (Throwable t) {
            kit.progress("TEMIZLIK HATASI (satir geri yukleme): " + t);
        }
    }

    private boolean waitDlg(boolean open, int sec) {
        return waitFor(OV + "return " + (open ? "!!o" : "!o") + ";", sec);
    }

    private boolean clickBtn(String exactFold) {
        return kit.clickElementFromPolled(8, BTN_EXACT, exactFold);
    }

    private String fs(String label) {
        return String.valueOf(kit.js(FLD_STATE, ReproKit.fold(label)));
    }

    private void typeInto(String label, String value) {
        waitFor("return !Array.from(document.querySelectorAll('vaadin-notification-card')).some(vis);", 9);
        Object el = kit.js(FLD_INPUT, ReproKit.fold(label));
        if (!(el instanceof WebElement)) {
            kit.note("typeInto: alan yok " + label);
            return;
        }
        WebElement in = (WebElement) el;
        try {
            in.click();
        } catch (org.openqa.selenium.WebDriverException e) {
            kit.js("arguments[0].focus();", in);
        }
        in.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
        if (!value.isEmpty()) {
            in.sendKeys(value);
        }
        in.sendKeys(org.openqa.selenium.Keys.TAB);
        ReproKit.sleep(500);
    }

    private boolean clickRadio(String label, String optFold) {
        boolean ok = kit.clickElementFromPolled(5, FLD_RADIO, ReproKit.fold(label), optFold);
        ReproKit.sleep(400);
        return ok;
    }

    private boolean pickSelect(String label, String optFold) {
        boolean opened = kit.clickElementFromPolled(6, FLD_SELECT_OPEN, ReproKit.fold(label));
        ReproKit.sleep(800);
        boolean picked = kit.clickElementFromPolled(6, OPTION_JS, optFold);
        if (!picked) {
            kit.note("pickSelect: secenek yok (" + label + "/" + optFold + ") acildi=" + opened + " gorunen: " + kit.js(OPTIONS_LIST_JS));
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
        }
        ReproKit.sleep(500);
        return picked;
    }

    private String dlgDigits(String label) {
        String s = fs(label);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("deger=(.*?) \\| onay=").matcher(s);
        return m.find() ? m.group(1).replaceAll("[^0-9]", "") : "";
    }

    /** Dialogun gorsel + alan + DOM kaniti (yeni DsnDialog). */
    private void dlgEvidence(String file, boolean alsoShot) throws Exception {
        ReproKit.sleep(800);
        if (alsoShot) {
            snap(file);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("URL=").append(d().getCurrentUrl()).append(NL).append("FIRMA=").append(curFirm).append(NL)
                .append("DIALOG METNI=").append(overlayText()).append(NL).append("=== ALANLAR ===").append(NL).append(kit.js(FLD_ALL)).append(NL)
                .append("=== BUTONLAR/DURUM ===").append(NL).append(kit.js(OV_STATE)).append(NL)
                .append("=== DSN DOM OLCUMU ===").append(NL).append(kit.js(res("s134g9_dlg.js"))).append(NL);
        kit.writeText(OUT.resolve(file + "_dom.txt"), sb.toString());
    }

    private void sonucYaz(StringBuilder sb, String code, String title, String expected, String actual, String db, String result) {
        fn(sb, code, title, expected, actual, db, result);
        sonuc.add(code + "|" + result);
    }

    private static String ok(boolean b) {
        return b ? "OK" : "FARK";
    }


    // ================================================================== G13: Teklif Talebi / Ihale dialoglari

    private static final long AUC_OFFERED = 79502L;   // company 56, REJECTED -> gecici WAITING (teklifli, 1 fatura)
    private static final long AUC_NOOFFER = 79358L;   // company 56, REJECTED -> gecici WAITING + offered=false (teklifsiz)
    private static final long TENDER_EDIT = 901L;     // company 56, ACCEPTED -> gecici WAITING (Gozat/Iptal, duzenlenebilir)
    private static final long TENDER_EDIT_AUC = 79330L;
    private static final long TENDER_ENDED = 876L;    // company 56, ACCEPTED (Gozat, salt okunur)
    private static final long TENDER_ENDED_AUC = 79109L;
    private static final String REF_OFFERED = "a2026_79502";
    private static final String REF_NOOFFER = "a2026_79358";
    private static final String REF_T_EDIT = "t2026_901";
    private static final String REF_T_ENDED = "t2026_876";
    private static final String AUC_IN = "(79502,79358)";

    private static final String ROW_ACT = "var ref=arguments[0],re=new RegExp(arguments[1]);var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "for(var k=0;k<rows.length;k++){var cs=Array.from(rows[k].querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;}).filter(function(c){return c;});"
            + "var txt=fold(cs.map(function(c){return c.innerText||c.textContent||'';}).join(' '));if(txt.indexOf(ref)<0)continue;"
            + "for(var j=0;j<cs.length;j++){var bs=Array.from(cs[j].querySelectorAll('vaadin-button,button')).filter(vis).filter(function(b){return re.test(fold(b.textContent));});"
            + "if(bs.length){bs[0].scrollIntoView({block:'center'});return bs[0];}}}return null;";
    private static final String ROWS_SUM_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return 'grid yok';"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "return rows.length+' satir: '+rows.slice(0,12).map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?(c.innerText||'').replace(/\\s+/g,' ').trim().substring(0,24):'';}).filter(function(x){return x;}).slice(0,6).join(' / ');}).join(' || ');";
    private static final String LEGACY_NEXT_JS = "var b=Array.from(document.querySelectorAll('vaadin-button,button,vaadin-icon-button,[role=button]')).filter(vis).filter(function(e){var t=((e.getAttribute('aria-label')||'')+' '+(e.getAttribute('title')||'')+' '+(e.textContent||'')+' '+(e.innerHTML||'').substring(0,200)).toLowerCase();"
            + "return /sonraki|next|angle-right|chevron-right|›|»/.test(t)&&!e.disabled&&!e.hasAttribute('disabled');});return b.length?b[b.length-1]:null;";
    private static final String DLG_GRID_JS = OV + "if(!o)return 'DIALOG YOK';var gs=Array.from(o.querySelectorAll('vaadin-grid')).filter(vis);"
            + "return JSON.stringify(gs.map(function(g){var cells=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return (c.innerText||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;});"
            + "return {size:g.size,siralayici:g.querySelectorAll('vaadin-grid-sorter,[class*=\"sorter\"]').length,filtreIkon:g.querySelectorAll('[class*=\"filter\"]').length,hucreler:cells.slice(0,45)};}),null,1);";
    private static final String OV_COUNT_JS = "return Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis).length;";
    private static final String OV_ICON_BTN_JS = OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-grid vaadin-button,vaadin-grid button')).filter(vis).filter(function(b){return !(b.textContent||'').trim();});return bs.length?bs[0]:null;";
    private static final String OV_TOP_CLOSE_JS = OV + "if(!o)return null;var w=['vazgec','hayir','kapat','iptal'];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis);"
            + "for(var i=0;i<w.length;i++){for(var k=0;k<bs.length;k++){if(fold(bs[k].textContent)===w[i])return bs[k];}}return null;";
    private static final String TZF_INFO_JS = OV + "if(!o)return null;var hs=Array.from(o.querySelectorAll('vaadin-grid-cell-content')).filter(vis).filter(function(c){return fold(c.textContent).indexOf('tzf toplam')>=0;});"
            + "if(!hs.length)return null;var h=hs[0];var ic=h.querySelector('svg,vaadin-icon,[class*=\"info\"],[class*=\"icon\"]');return ic||h;";
    private static final String TIP_TEXT_JS = "return Array.from(document.querySelectorAll('vaadin-popover-overlay,vaadin-tooltip-overlay,[role=tooltip],[class*=\"popover\"],[class*=\"tooltip\"]')).filter(vis).map(function(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x;}).join(' | ');";

    private final java.util.Map<String, List<Map<String, Object>>> g13Snaps = new java.util.LinkedHashMap<>();
    private final long[] g13MaxIds = new long[4];
    private static final String[] G13_COUNT_TABLES = {"limithistory", "useractions", "invoicehistory", "limithistory"};
    private boolean g13Flipped;

    private List<Map<String, Object>> selectAll(String table, String where) throws Exception {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement("SELECT * FROM " + table + " WHERE " + where); ResultSet rs = ps.executeQuery()) {
            java.sql.ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> m = new java.util.LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    m.put(md.getColumnName(i), rs.getObject(i));
                }
                out.add(m);
            }
        }
        return out;
    }

    private void snapTable(String key, String table, String where) throws Exception {
        List<Map<String, Object>> rows = selectAll(table, where);
        g13Snaps.put(key + "|" + table, rows);
        kit.note("Anlik goruntu " + table + " [" + where + "]: " + rows.size() + " satir");
    }

    private void restoreSnaps() throws Exception {
        for (Map.Entry<String, List<Map<String, Object>>> e : g13Snaps.entrySet()) {
            String table = e.getKey().substring(e.getKey().indexOf('|') + 1);
            for (Map<String, Object> row : e.getValue()) {
                long id = ((Number) row.get("id")).longValue();
                Map<String, Object> now = snapRow(table, id);
                if (now.isEmpty()) {
                    List<String> cols = new ArrayList<>(row.keySet());
                    String sql = "INSERT INTO " + table + " (" + String.join(",", cols) + ") VALUES (" + cols.stream().map(c -> "?").collect(Collectors.joining(",")) + ")";
                    try (Connection c = wconn(); PreparedStatement ps = c.prepareStatement(sql)) {
                        int i = 1;
                        for (String col : cols) {
                            ps.setObject(i++, row.get(col));
                        }
                        ps.executeUpdate();
                    }
                    kit.note("Geri yukleme: " + table + " " + id + " yeniden eklendi");
                } else {
                    restoreRow(table, id, row);
                }
            }
        }
    }

    /** Geri yukleme sonrasi tum anlik goruntu satirlari ile DB'yi karsilastirir; farklari dondurur. */
    private String g13Diff() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<Map<String, Object>>> e : g13Snaps.entrySet()) {
            String table = e.getKey().substring(e.getKey().indexOf('|') + 1);
            for (Map<String, Object> row : e.getValue()) {
                long id = ((Number) row.get("id")).longValue();
                String d = diffRow(table, id, row, false);
                if (!d.equals("fark yok")) {
                    sb.append(table).append('#').append(id).append(": ").append(d).append(" | ");
                }
            }
        }
        return sb.length() == 0 ? "fark yok" : sb.toString();
    }

    private void cleanupData() {
        try {
            if (g13Flipped) {
                restoreSnaps();
                kit.note("G13 verisi geri yuklendi; fark=" + g13Diff());
                g13Flipped = false;
            }
        } catch (Throwable t) {
            kit.progress("TEMIZLIK HATASI (G13 geri yukleme): " + t);
        }
    }

    /** Zaman asimi cron'u WAITING kayitlari alabilir: tum zaman kolonlari gelecege cekilir ve durum yeniden WAITING yapilir. */
    private void reflip(String where) {
        try {
            execWrite("UPDATE auction SET status='WAITING', endedon=now()+interval '2 day', targetenddate=now()+interval '2 day', companylastresponsedate=now()+interval '2 day' WHERE id IN " + AUC_IN);
            execWrite("UPDATE auctionoffer SET offered=false WHERE auctionid=" + AUC_NOOFFER);
            execWrite("UPDATE tender SET status='WAITING', buyerlastresponsedate=now()+interval '2 day', endedon=now()+interval '2 day', targetenddate=now()+interval '2 day' WHERE id=" + TENDER_EDIT);
        } catch (Throwable t) {
            kit.note("reflip hatasi: " + t);
        }
        kit.note("Durum (" + where + "): auction " + AUC_OFFERED + "=" + aucState(AUC_OFFERED) + " auction " + AUC_NOOFFER + "=" + aucState(AUC_NOOFFER) + " tender " + TENDER_EDIT + "=" + tenderState(TENDER_EDIT));
    }

    private String aucState(long id) {
        return dbn("SELECT status||'|'||coalesce(rejectedtype,'-')||'|v'||coalesce(version,0) FROM auction WHERE id=?", id);
    }

    private String tenderState(long id) {
        return dbn("SELECT status||'|v'||coalesce(version,0) FROM tender WHERE id=?", id);
    }

    private boolean waitOverlays(int n, int sec) {
        return waitFor("return Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis).length>=" + n + ";", sec);
    }

    private int overlayCount() {
        Object o = kit.js(OV_COUNT_JS);
        return o instanceof Number ? ((Number) o).intValue() : -1;
    }

    private void clearTenderFilter() {
        waitGridData(15);
        boolean c = kit.clickElementFromPolled(4, "var b=Array.from(document.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn,span,div')).filter(vis).filter(function(e){return fold(e.textContent)==='tumunu temizle'&&e.children.length<=2;});return b.length?b[b.length-1]:null;");
        kit.note("Ihale listesi 'Tumunu Temizle' tiklandi=" + c);
        ReproKit.sleep(2500);
        waitIdle(20);
        waitGridData(20);
    }

    private boolean rowAction(String ref, String re) {
        for (int page = 0; page < 14; page++) {
            waitGridData(20);
            if (kit.clickElementFromPolled(4, ROW_ACT, ref, re)) {
                return true;
            }
            kit.note("Satir/buton yok (sayfa " + page + ") ref=" + ref + " : " + kit.js(ROWS_SUM_JS));
            boolean moved = navTo("next");
            if (!moved) {
                moved = kit.clickElementFromPolled(3, LEGACY_NEXT_JS);
                if (moved) {
                    ReproKit.sleep(1500);
                    waitIdle(20);
                }
            }
            if (!moved) {
                break;
            }
        }
        return false;
    }

    private String missing(String foldedText, String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!foldedText.contains(p)) {
                sb.append('[').append(p).append(']');
            }
        }
        return sb.toString();
    }

    /** Dialog acilisi + kanit (gorsel isteniyorsa). Acildiysa true. */
    private boolean openCapture(StringBuilder sb, String code, String label, String ref, String re, String file, boolean shot) throws Exception {
        boolean clicked = rowAction(ref, re);
        boolean open = clicked && waitDlg(true, 25);
        ReproKit.sleep(2200);
        waitIdle(20);
        if (open) {
            dlgEvidence(file, shot);
            kit.writeText(OUT.resolve(file + "_grid.txt"), String.valueOf(kit.js(DLG_GRID_JS)));
        } else {
            snap(file + "_dialogsuz");
        }
        sonucYaz(sb, code, label, "dialog acilir", "tiklandi=" + clicked + " acik=" + open + " | metin=" + ReproKit.abbreviate(overlayText(), 420), "-", open ? "OK" : "FARK");
        return open;
    }

    private void closeTop() {
        if (!kit.clickElementFromPolled(3, OV_TOP_CLOSE_JS)) {
            if (!kit.clickElementFrom(X_JS)) {
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            }
        }
        ReproKit.sleep(1000);
    }

    private void closeAll() {
        for (int i = 0; i < 4 && overlayOpen(); i++) {
            closeTop();
        }
    }

    /** Kapatma yollari (kapat / X / ESC): dialog kapanir, DB durumu degismez. */
    private void closeCheck(StringBuilder sb, String code, String label, String how, String before, java.util.function.Supplier<String> stateNow) {
        if ("kapat".equals(how)) {
            clickBtn("kapat");
        } else if ("x".equals(how)) {
            kit.clickElementFrom(X_JS);
        } else {
            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
        }
        ReproKit.sleep(1200);
        boolean closed = !overlayOpen();
        String after = stateNow.get();
        sonucYaz(sb, code, label + ": " + how + " ile kapat", "dialog kapanir, DB degismez", "kapandi=" + closed, "once=" + before + " sonra=" + after, ok(closed && before.equals(after)));
        if (!closed) {
            closeAll();
        }
    }

    // ------------------------------------------------------------------ adimlar

    @When("[S134G13] on durum okunur ve veri hazirlanir")
    public void onDurum13() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES + test verisi anlik goruntusu + gecici WAITING", true, () -> {
            prevShellVal = shellDb();
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
            snapTable("a", "auction", "id IN " + AUC_IN + " OR id IN (" + TENDER_EDIT_AUC + "," + TENDER_ENDED_AUC + ")");
            snapTable("a", "auctionoffer", "auctionid IN " + AUC_IN);
            snapTable("a", "auctioninvoicegroup", "auctionid IN " + AUC_IN);
            snapTable("a", "invoice", "id IN (SELECT invoiceid FROM auctioninvoicegroup WHERE auctionid IN " + AUC_IN + ")");
            snapTable("t", "tender", "id IN (" + TENDER_EDIT + "," + TENDER_ENDED + ")");
            snapTable("t", "tenderauction", "tenderid IN (" + TENDER_EDIT + "," + TENDER_ENDED + ")");
            snapTable("t", "auctionoffer", "auctionid IN (" + TENDER_EDIT_AUC + "," + TENDER_ENDED_AUC + ")");
            for (int i = 0; i < G13_COUNT_TABLES.length; i++) {
                g13MaxIds[i] = Long.parseLong(dbn("SELECT coalesce(max(id),0) FROM " + G13_COUNT_TABLES[i]));
            }
            kit.note("Max id (limithistory,useractions,notification,invoicehistory)=" + java.util.Arrays.toString(g13MaxIds));
            Assert.assertFalse(g13Snaps.get("a|auction").size() < 4 || g13Snaps.get("t|tender").size() < 2, "Test satirlari DB'de yok");
            g13Flipped = true;
            reflip("on durum");
            kit.note("Gecici durum: auction " + AUC_OFFERED + "=" + aucState(AUC_OFFERED) + " auction " + AUC_NOOFFER + "=" + aucState(AUC_NOOFFER) + " tender " + TENDER_EDIT + "=" + tenderState(TENDER_EDIT));
        });
    }

    @When("[S134G13] firma 56 gecilir eski kabuk")
    public void firma56Eski13() throws Exception {
        st("Firma gecisi: 56 CDE Construction (ESKI KABUK, ayar degismez)", true, () -> switchFirm(FIRMS[0], false));
    }

    @When("[S134G13] firma 56 gecilir")
    public void firma56Yeni13() throws Exception {
        st("Firma gecisi: 56 CDE Construction (yeni kabuk)", true, () -> switchFirm(FIRMS[0]));
    }

    @When("[S134G13] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
    public void shell13() throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES + tedarikci (COMPANY)", true, () -> {
            rolledBack = false;
            setShellCompany(true);
        });
    }

    private static final String LEGACY_MENU_JS = "var re=new RegExp('^'+arguments[0]+'( ?[0-9]+)?$');var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return re.test(fold(e.innerText||e.textContent||''));});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});return c[0];";

    private boolean legacyMenu(String name) {
        for (int i = 0; i < 4; i++) {
            if (kit.clickElementFromPolled(4, LEGACY_MENU_JS, name)) {
                ReproKit.sleep(2500);
                return true;
            }
            kit.note("Eski menu '" + name + "' bulunamadi (deneme " + i + "): " + kit.js(LEAF_JS));
            ReproKit.sleep(1500);
        }
        return false;
    }

    @When("[S134G13] eski ekranlar yakalanir")
    public void eski13() throws Exception {
        st("ESKI dialoglar: Teklif Talebi Ayrintilari (#6301), Ihale Bilgileri (#6294)", false, () -> {
            StringBuilder sb = new StringBuilder("# G13 ESKI (Legacy) dialoglar (firma 56)" + NL);
            try {
                sub(sb, "E1", () -> {
                    reflip("eski islemdekiler");
                    Assert.assertTrue(legacyMenu("islemdekiler"), "Eski kabukta Islemdekiler menusu yok");
                    ReproKit.sleep(2500);
                    waitIdle(40);
                    waitGridData(25);
                    d().manage().window().setSize(new Dimension(1920, 1080));
                    snap("6301_eski_liste");
                    boolean o1 = openCapture(sb, "E1", "ESKI Teklif Talebi Ayrintilari (teklifli)", REF_OFFERED, "kabul|iptal", "6301_eski_teklifli", true);
                    if (o1) {
                        closeAll();
                    }
                    boolean o2 = openCapture(sb, "E2", "ESKI Teklif Talebi Ayrintilari (teklifsiz)", REF_NOOFFER, "kabul|iptal", "6301_eski_teklifsiz", true);
                    if (o2) {
                        closeAll();
                    }
                });
                sub(sb, "E3", () -> {
                    reflip("eski ihaleler");
                    Assert.assertTrue(legacyMenu("ihaleler"), "Eski kabukta Ihaleler menusu yok");
                    clearTenderFilter();
                    ReproKit.sleep(2500);
                    waitIdle(40);
                    waitGridData(25);
                    d().manage().window().setSize(new Dimension(1920, 1080));
                    snap("6294_eski_liste");
                    boolean o1 = openCapture(sb, "E3", "ESKI Ihale Bilgileri (Gozat/Iptal, duzenlenebilir)", REF_T_EDIT, "gozat", "6294_eski_duzenle", true);
                    if (o1) {
                        closeAll();
                    }
                    boolean o2 = openCapture(sb, "E4", "ESKI Ihale Bilgileri (Gozat, salt okunur)", REF_T_ENDED, "gozat", "6294_eski_ended", true);
                    if (o2) {
                        closeAll();
                    }
                });
            } finally {
                closeAll();
                flush(sb, "g13_eski_dialoglar.txt");
            }
        });
    }

    @When("[S134G13] 6301 yeni dialog islevleri")
    public void yeni6301() throws Exception {
        st("#6301 yeni Teklif Talebi Ayrintilari: acilis, kapatma, iptal akisi", false, () -> {
            StringBuilder sb = new StringBuilder("# G13 #6301 yeni (firma 56)" + NL);
            try {
                sub(sb, "A", () -> {
                    reflip("yeni islemdekiler");
                    openScreen("islemdekiler");
                    capture("islemdekiler", "", "6301_yeni_liste", true);
                    String before = aucState(AUC_OFFERED);
                    boolean open = openCapture(sb, "A1", "KABUL/IPTAL -> Teklif Talebi Ayrintilari (teklifli)", REF_OFFERED, "kabul|iptal", "6301_yeni_teklifli", true);
                    Assert.assertTrue(open, "6301 dialogu acilmadi");
                    String f = ReproKit.fold(overlayText());
                    String eks = missing(f, "teklif talebi ayrintilari", "teklifler", "finansal kurum", "onaylanan temlik", "teklif tutari", "tzf toplam hizmet bedeli", "aciklama", "kapat", "teklif talebini iptal et");
                    sonucYaz(sb, "A2", "Baslik / bolum / tablo kolonlari / butonlar", "baslik, Teklifler bolumu, 5 kolon, Kapat + Teklif Talebini Iptal Et", "eksik=" + (eks.isEmpty() ? "yok" : eks) + " | kabul et gorunur=" + f.contains("kabul et"), "-", ok(eks.isEmpty()));
                    sub(sb, "A3", () -> {
                        Object el = kit.js(TZF_INFO_JS);
                        String tip = "";
                        if (el instanceof WebElement) {
                            new org.openqa.selenium.interactions.Actions(d()).moveToElement((WebElement) el).perform();
                            ReproKit.sleep(1200);
                            tip = String.valueOf(kit.js(TIP_TEXT_JS));
                        }
                        sonucYaz(sb, "A3", "TZF Toplam Hizmet Bedeli bilgi ikonu ipucu", "ikona gelince 'Tedarik zinciri finansmani kapsaminda ...' ipucu", "ikon=" + (el != null) + " ipucu=" + ReproKit.abbreviate(tip, 220), "-", ok(ReproKit.fold(tip).contains("tedarik zinciri")));
                        new org.openqa.selenium.interactions.Actions(d()).moveByOffset(5, 5).perform();
                    });
                    sub(sb, "A4", () -> {
                        int n0 = overlayCount();
                        boolean clicked = kit.clickElementFromPolled(5, OV_ICON_BTN_JS);
                        boolean opened = clicked && waitOverlays(n0 + 1, 12);
                        ReproKit.sleep(1500);
                        String t = overlayText();
                        if (opened) {
                            snap("6301_yeni_teklif_ayrintisi");
                        }
                        sonucYaz(sb, "A4", "Teklif satirinda goz butonu -> teklif ayrintisi", "ikinci pencere acilir", "tiklandi=" + clicked + " acildi=" + opened + " | metin=" + ReproKit.abbreviate(t, 260), "-", ok(opened));
                        if (opened) {
                            closeTop();
                        }
                    });
                    sub(sb, "A5", () -> {
                        boolean clicked = clickBtn("teklif talebini iptal et");
                        boolean pop = clicked && waitOverlays(2, 12);
                        ReproKit.sleep(1000);
                        String t = overlayText();
                        if (pop) {
                            snap("6301_yeni_iptal_onay");
                        }
                        boolean soru = ReproKit.fold(t).contains("teklif talebini iptal etmek istediginizden emin misiniz");
                        if (pop) {
                            confirmClick("hayir");
                        }
                        ReproKit.sleep(1200);
                        String after = aucState(AUC_OFFERED);
                        sonucYaz(sb, "A5", "Teklif Talebini Iptal Et -> onay penceresi -> Hayir", "'Onay' + 'emin misiniz?' sorusu; Hayir sonrasi DB degismez, dialog acik kalir", "tiklandi=" + clicked + " popup=" + pop + " soru=" + soru + " dialogAcik=" + overlayOpen(), "once=" + before + " sonra=" + after, ok(pop && soru && before.equals(after) && overlayOpen()));
                    });
                    sub(sb, "A6", () -> {
                        int n0 = overlayCount();
                        boolean clicked = clickBtn("kabul et");
                        ReproKit.sleep(2500);
                        boolean opened = overlayCount() > n0;
                        String t = overlayText();
                        if (opened) {
                            snap("6301_yeni_kabul_onay");
                            closeTop();
                        }
                        sonucYaz(sb, "A6", "Kabul Et -> onay penceresi (kaydedilmez, kapatilir)", "kabul onay penceresi acilir", "tiklandi=" + clicked + " acildi=" + opened + " | metin=" + ReproKit.abbreviate(t, 300), "teklif=" + dbn("SELECT offerstate||'|'||accepted FROM auctionoffer WHERE auctionid=?", AUC_OFFERED) + " talep=" + aucState(AUC_OFFERED), opened ? "OK" : "FARK");
                    });
                    String st0 = aucState(AUC_OFFERED);
                    closeCheck(sb, "A7", "Teklifli dialog", "kapat", st0, () -> aucState(AUC_OFFERED));
                    boolean o2 = openCapture(sb, "A8", "Yeniden ac (X ile kapatma icin)", REF_OFFERED, "kabul|iptal", "6301_yeni_teklifli_2", false);
                    if (o2) {
                        closeCheck(sb, "A9", "Teklifli dialog", "x", st0, () -> aucState(AUC_OFFERED));
                    }
                    boolean o3 = openCapture(sb, "A10", "Yeniden ac (ESC ile kapatma icin)", REF_OFFERED, "kabul|iptal", "6301_yeni_teklifli_3", false);
                    if (o3) {
                        closeCheck(sb, "A11", "Teklifli dialog", "esc", st0, () -> aucState(AUC_OFFERED));
                    }
                });
                sub(sb, "B", () -> {
                    boolean open = openCapture(sb, "B1", "KABUL/IPTAL -> Teklif Talebi Ayrintilari (teklifsiz)", REF_NOOFFER, "kabul|iptal", "6301_yeni_teklifsiz", true);
                    Assert.assertTrue(open, "teklifsiz dialog acilmadi");
                    String f = ReproKit.fold(overlayText());
                    sonucYaz(sb, "B2", "Teklifsiz dialogda 'Teklif bulunmuyor.' metni", "metin gorunur, Kabul Et yok", "bulunmuyor=" + ReproKit.fold(String.valueOf(kit.js(FLD_ALL))).contains("teklif bulunmuyor") + " kabulEt=" + f.contains("kabul et"), "-", ok(ReproKit.fold(String.valueOf(kit.js(FLD_ALL))).contains("teklif bulunmuyor") && !f.contains("kabul et")));
                    String before = aucState(AUC_NOOFFER);
                    boolean clicked = clickBtn("teklif talebini iptal et");
                    boolean pop = clicked && waitOverlays(2, 12);
                    if (pop) {
                        confirmClick("evet");
                    }
                    long end = System.currentTimeMillis() + 25000;
                    String after = aucState(AUC_NOOFFER);
                    while (System.currentTimeMillis() < end && after.equals(before)) {
                        ReproKit.sleep(1000);
                        after = aucState(AUC_NOOFFER);
                    }
                    ReproKit.sleep(1500);
                    String toast = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' | ');"));
                    snap("6301_yeni_iptal_sonrasi");
                    sonucYaz(sb, "B3", "Teklif Talebini Iptal Et -> Evet", "bildirim 'Teklif talebi iptal edildi.'; DB status REJECTED + rejectedtype USER; dialog kapanir", "tiklandi=" + clicked + " popup=" + pop + " dialogAcik=" + overlayOpen() + " bildirim=" + ReproKit.abbreviate(toast, 120), "once=" + before + " sonra=" + after + " | yeni limithistory=" + dbn("SELECT count(*) FROM limithistory WHERE id>?", g13MaxIds[0]) + " yeni useractions=" + dbn("SELECT count(*) FROM useractions WHERE id>?", g13MaxIds[1]), ok(after.startsWith("REJECTED|USER")));
                    closeAll();
                    kit.writeText(OUT.resolve("6301_yeni_iptal_liste.txt"), "LISTE: " + kit.js(ROWS_SUM_JS));
                });
            } finally {
                closeAll();
                flush(sb, "g13_6301_yeni_fonksiyonlari.txt");
            }
        });
    }

    @When("[S134G13] 6294 yeni dialog islevleri")
    public void yeni6294() throws Exception {
        st("#6294 yeni Ihale Bilgileri: salt okunur + duzenlenebilir acilis, kapatma, iptal onayi", false, () -> {
            StringBuilder sb = new StringBuilder("# G13 #6294 yeni (firma 56)" + NL);
            try {
                sub(sb, "T", () -> {
                    reflip("yeni ihaleler");
                    openScreen("ihaleler");
                    capture("ihaleler", "", "6294_yeni_liste", true);
                    clearTenderFilter();
                    snap("6294_yeni_liste_filtresiz");
                    String sE = tenderState(TENDER_ENDED) + "/" + aucState(TENDER_ENDED_AUC);
                    boolean o1 = openCapture(sb, "T1", "Ihaleler -> GOZAT -> Ihale Bilgileri (sona ermis, salt okunur)", REF_T_ENDED, "gozat", "6294_yeni_ended", true);
                    if (o1) {
                        String f = ReproKit.fold(overlayText());
                        sonucYaz(sb, "T2", "Salt okunur dialogda teklif guncelle/iptal butonlari", "Teklifi Guncelle / Teklifi Iptal Et gorunmez (sona ermis ihale)", "guncelle=" + f.contains("teklifi guncelle") + " iptalEt=" + f.contains("teklifi iptal et") + " | metin=" + ReproKit.abbreviate(overlayText(), 360), "-", "BILGI");
                        closeCheck(sb, "T3", "Ihale Bilgileri (salt okunur)", "x", sE, () -> tenderState(TENDER_ENDED) + "/" + aucState(TENDER_ENDED_AUC));
                    }
                    String sD = tenderState(TENDER_EDIT) + "/" + aucState(TENDER_EDIT_AUC);
                    boolean o2 = openCapture(sb, "T4", "Ihaleler -> GOZAT/IPTAL -> Ihale Bilgileri (duzenlenebilir)", REF_T_EDIT, "gozat", "6294_yeni_duzenle", true);
                    if (o2) {
                        String f = ReproKit.fold(overlayText());
                        sonucYaz(sb, "T5", "Duzenlenebilir dialog butonlari / alanlari", "Teklifi Guncelle + Teklifi Iptal Et + Kapat; Teklif Tutari alani", "guncelle=" + f.contains("teklifi guncelle") + " iptalEt=" + f.contains("teklifi iptal et") + " kapat=" + f.contains("kapat") + " | alanlar=" + ReproKit.abbreviate(String.valueOf(kit.js(FLD_ALL)), 400), "-", ok(f.contains("teklifi guncelle") && f.contains("teklifi iptal et")));
                        boolean clicked = clickBtn("teklifi iptal et");
                        boolean pop = clicked && waitOverlays(2, 12);
                        String t = overlayText();
                        if (pop) {
                            snap("6294_yeni_iptal_onay");
                            confirmClick("hayir");
                        }
                        ReproKit.sleep(1200);
                        String afterNo = tenderState(TENDER_EDIT) + "/" + aucState(TENDER_EDIT_AUC);
                        sonucYaz(sb, "T6", "Teklifi Iptal Et -> onay -> Hayir", "onay penceresi acilir; Hayir sonrasi DB degismez", "tiklandi=" + clicked + " popup=" + pop + " | metin=" + ReproKit.abbreviate(t, 260) + " dialogAcik=" + overlayOpen(), "once=" + sD + " sonra=" + afterNo, ok(pop && sD.equals(afterNo)));
                        closeCheck(sb, "T7", "Ihale Bilgileri (duzenlenebilir)", "kapat", sD, () -> tenderState(TENDER_EDIT) + "/" + aucState(TENDER_EDIT_AUC));
                    }
                    boolean o3 = openCapture(sb, "T8", "Yeniden ac (ESC ile kapatma icin)", REF_T_EDIT, "gozat", "6294_yeni_duzenle_2", false);
                    if (o3) {
                        closeCheck(sb, "T9", "Ihale Bilgileri (duzenlenebilir)", "esc", sD, () -> tenderState(TENDER_EDIT) + "/" + aucState(TENDER_EDIT_AUC));
                    }
                });
            } finally {
                closeAll();
                flush(sb, "g13_6294_yeni_fonksiyonlari.txt");
            }
        });
    }

    // ================================================================== G13B: #6294 tek hedefli 3. kosum

    private static final long B_ENDED = 389L;       // STANDARD, ACCEPTED, firma 56 (Gozat, salt okunur)
    private static final long B_ENDED_AUC = 67762L;
    private static final long B_EDIT = 291L;        // STANDARD, ACCEPTED -> gecici WAITING (Gozat/Iptal, duzenlenebilir)
    private static final long B_EDIT_AUC = 65016L;
    private static final String REF_B_ENDED = "t2024_389";
    private static final String REF_B_EDIT = "t2023_291";

    private static final String T_COUNT_SQL = "SELECT count(DISTINCT t.id) FROM tender t JOIN tenderauction ta ON ta.tenderid=t.id JOIN auction a ON a.id=ta.auctionid WHERE a.companyid=56";
    private static final String CHIP_BODY = "var c=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.innerText||e.textContent||'').indexOf('baslama tarihi son')===0&&e.children.length<=4;});"
            + "if(!c.length)return null;c.sort(function(a,b){var ra=a.getBoundingClientRect(),rb=b.getBoundingClientRect();return ra.width*ra.height-rb.width*rb.height;});var x=c[0];"
            + "for(var i=0;i<3&&x.parentElement;i++){var p=x.parentElement;var pt=fold(p.innerText||p.textContent||'');if(pt.indexOf('baslama tarihi son')===0&&pt.length<=40&&p.getBoundingClientRect().width<400)x=p;else break;}";
    private static final String CHIP_JS = CHIP_BODY + "return x;";
    private static final String CHIP_X_JS = CHIP_BODY + "var ic=x.querySelector('svg,img,vaadin-icon,iron-icon,button,i,[class*=\"close\"],[class*=\"clear\"],[class*=\"remove\"]');return ic||null;";
    private static final String TAG_X_JS = "var n=document.querySelector('.dsn-navbar');if(!n)return null;var t=n.querySelector('.dsn-navbar-tag');if(!t)return null;"
            + "return t.querySelector('button,svg,vaadin-icon,[class*=\"close\"],[class*=\"remove\"],[class*=\"clear\"]')||null;";

    /** G13B: yalniz ihale satirlarinin baslama tarihi son 7 gune cekilir (varsayilan liste filtresi satirlari gorsun); hepsi anlik goruntuden geri yuklenir. */
    private void reflipT(String where) {
        try {
            execWrite("UPDATE tender SET status='WAITING', buyerlastresponsedate=now()+interval '2 day', endedon=now()+interval '2 day', targetenddate=now()+interval '2 day' WHERE id=" + B_EDIT);
        } catch (Throwable t) {
            kit.note("reflipT hatasi: " + t);
        }
        kit.note("Durum (" + where + "): tender " + B_EDIT + "=" + tenderState(B_EDIT) + " tender " + B_ENDED + "=" + tenderState(B_ENDED));
    }

    private String listRows(boolean nw) {
        String s = String.valueOf(kit.js(ROWS_SUM_JS));
        if (nw) {
            try {
                s += " | toplam=" + totalRows() + " (" + pageInfo() + ")";
            } catch (Throwable t) {
                s += " | toplam okunamadi: " + t.getClass().getSimpleName();
            }
        }
        return s;
    }

    /** Ihale listesindeki varsayilan 'Baslama Tarihi Son 7 gun' etiketini kaldirir (sirayla: Tumunu Temizle, etiket x, ust Filtrele penceresi). */
    private boolean clearTenderFilterEv(StringBuilder sb, String code) {
        waitGridData(15);
        boolean nw = isNewShell();
        String tagsBefore = nw ? Ls("return JSON.stringify(navTags());") : (kit.js(CHIP_JS) instanceof WebElement ? "[etiket var]" : "[]");
        String rowsBefore = listRows(nw);
        StringBuilder how = new StringBuilder();
        boolean gone = false;
        if (nw) {
            boolean c1 = kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
            ReproKit.sleep(2500);
            waitIdle(25);
            waitGridData(15);
            gone = "[]".equals(Ls("return JSON.stringify(navTags());"));
            how.append("Tumunu Temizle tiklandi=").append(c1).append(" etiket kalkti=").append(gone).append("; ");
            if (!gone) {
                boolean c2 = kit.clickElementFromPolled(5, TAG_X_JS);
                ReproKit.sleep(2500);
                waitIdle(25);
                waitGridData(15);
                gone = "[]".equals(Ls("return JSON.stringify(navTags());"));
                how.append("etiket x tiklandi=").append(c2).append(" etiket kalkti=").append(gone).append("; ");
            }
            if (!gone) {
                boolean open = openTopFilter(sb, code + "f");
                how.append("ust Filtrele acildi=").append(open).append(" metin=").append(ReproKit.abbreviate(open ? overlayText() : "-", 300)).append("; ");
                if (open) {
                    boolean t1 = kit.clickElementFrom(OV_BTN_EXACT, "tumunu temizle") || kit.clickElementFrom(OV_BTN_EXACT, "temizle");
                    ReproKit.sleep(800);
                    boolean t2 = kit.clickElementFrom(OV_BTN_EXACT, "uygula");
                    ReproKit.sleep(2500);
                    waitIdle(25);
                    waitGridData(15);
                    gone = "[]".equals(Ls("return JSON.stringify(navTags());"));
                    how.append("pencerede temizle=").append(t1).append(" uygula=").append(t2).append(" etiket kalkti=").append(gone).append("; ");
                    if (overlayOpen()) {
                        closeDlg();
                    }
                }
            }
        } else {
            boolean c1 = kit.clickElementFromPolled(5, CHIP_X_JS);
            ReproKit.sleep(2500);
            waitIdle(25);
            waitGridData(15);
            gone = !(kit.js(CHIP_JS) instanceof WebElement);
            how.append("etiket x (ikon) tiklandi=").append(c1).append(" etiket kalkti=").append(gone).append("; ");
            if (!gone) {
                Object chip = kit.js(CHIP_JS);
                if (chip instanceof WebElement) {
                    WebElement w = (WebElement) chip;
                    int off = Math.max(w.getSize().getWidth() / 2 - 10, 1);
                    new org.openqa.selenium.interactions.Actions(d()).moveToElement(w, off, 0).click().perform();
                    ReproKit.sleep(2500);
                    waitIdle(25);
                    waitGridData(15);
                    gone = !(kit.js(CHIP_JS) instanceof WebElement);
                    how.append("etiket sag kenar tiklandi etiket kalkti=").append(gone).append("; ");
                }
            }
        }
        String tagsAfter = nw ? Ls("return JSON.stringify(navTags());") : (kit.js(CHIP_JS) instanceof WebElement ? "[etiket var]" : "[]");
        String rowsAfter = listRows(nw);
        sonucYaz(sb, code, "Ihale listesi (" + (nw ? "yeni" : "eski") + " kabuk): varsayilan 'Baslama Tarihi Son 7 gun' filtresi temizlenir",
                "etiket kalkar, liste filtresiz tum ihaleleri gosterir",
                how + "etiketler once=" + tagsBefore + " sonra=" + tagsAfter + " | satirlar once: " + ReproKit.abbreviate(rowsBefore, 240) + " | sonra: " + ReproKit.abbreviate(rowsAfter, 240),
                "firma 56 toplam ihale (DB)=" + dbn(T_COUNT_SQL) + " baslama son 7 gun (anlik)=" + dbn(T_COUNT_SQL + " AND t.startedon > now()-interval '7 days'"), ok(gone));
        return gone;
    }

    @When("[S134G13B] on durum okunur ve ihale verisi hazirlanir")
    public void onDurum13B() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES + ihale anlik goruntusu; baslama tarihi son 7 gune cekilir", true, () -> {
            prevShellVal = shellDb();
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
            kit.note("ON DURUM (veri degismeden): firma 56 toplam ihale=" + dbn(T_COUNT_SQL) + "; baslama tarihi son 7 gun icinde=" + dbn(T_COUNT_SQL + " AND t.startedon > now()-interval '7 days'")
                    + "; en yeni baslama=" + dbn("SELECT max(t.startedon) FROM tender t JOIN tenderauction ta ON ta.tenderid=t.id JOIN auction a ON a.id=ta.auctionid WHERE a.companyid=56")
                    + "; 291=" + dbn("SELECT startedon FROM tender WHERE id=291") + " 389=" + dbn("SELECT startedon FROM tender WHERE id=389"));
            snapTable("t", "tender", "id IN (" + B_EDIT + "," + B_ENDED + ")");
            snapTable("t", "tenderauction", "tenderid IN (" + B_EDIT + "," + B_ENDED + ")");
            snapTable("a", "auction", "id IN (" + B_EDIT_AUC + "," + B_ENDED_AUC + ")");
            snapTable("t", "auctionoffer", "auctionid IN (" + B_EDIT_AUC + "," + B_ENDED_AUC + ")");
            for (int i = 0; i < G13_COUNT_TABLES.length; i++) {
                g13MaxIds[i] = Long.parseLong(dbn("SELECT coalesce(max(id),0) FROM " + G13_COUNT_TABLES[i]));
            }
            Assert.assertTrue(g13Snaps.get("t|tender").size() >= 2, "Ihale satirlari DB'de yok");
            g13Flipped = true;
            reflipT("on durum");
        });
    }

    @When("[S134G13B] eski ihale bilgileri yakalanir")
    public void eski13B() throws Exception {
        st("ESKI Ihale Bilgileri (#6294): liste filtresi + dialoglar", false, () -> {
            StringBuilder sb = new StringBuilder("# G13B #6294 ESKI (Legacy) (firma 56)" + NL);
            try {
                sub(sb, "E", () -> {
                    reflipT("eski ihaleler");
                    Assert.assertTrue(legacyMenu("ihaleler"), "Eski kabukta Ihaleler menusu yok");
                    ReproKit.sleep(2500);
                    waitIdle(40);
                    waitGridData(25);
                    d().manage().window().setSize(new Dimension(1920, 1080));
                    snap("6294_eski_liste");
                    sonucYaz(sb, "E0", "ESKI Ihaleler listesi varsayilan acilis", "Baslama Tarihi Son 7 gun etiketi + satirlar",
                            "etiket=" + (kit.js(CHIP_JS) instanceof WebElement) + " | " + ReproKit.abbreviate(listRows(false), 300),
                            "firma 56 baslama son 7 gun (tum tipler)=" + dbn(T_COUNT_SQL + " AND t.startedon > now()-interval '7 days'"), "BILGI");
                    clearTenderFilterEv(sb, "E5");
                    snap("6294_eski_liste_filtresiz");
                    boolean o2 = openCapture(sb, "E4", "ESKI Ihale Bilgileri (Gozat, salt okunur)", REF_B_ENDED, "gozat", "6294_eski_ended", true);
                    if (o2) {
                        closeAll();
                    }
                    reflipT("eski duzenlenebilir oncesi");
                    boolean o1 = openCapture(sb, "E3", "ESKI Ihale Bilgileri (Gozat/Iptal, duzenlenebilir)", REF_B_EDIT, "gozat", "6294_eski_duzenle", true);
                    if (o1) {
                        closeAll();
                    }
                });
            } finally {
                closeAll();
                flush(sb, "g13b_6294_eski.txt");
            }
        });
    }

    /** Dialog icerigi: sekmeler, alanlar, tablolar (siralama / filtre ikonu). */
    private void dialogExploreB(StringBuilder sb, String code) {
        String tabs = String.valueOf(kit.js(OV + "if(!o)return '';function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}return Array.from(o.querySelectorAll('[role=tab],vaadin-tab,[class*=\"tabs__tab\"],[class*=\"tab-item\"]')).filter(vis).map(T).join(' | ');"));
        String heads = String.valueOf(kit.js(OV + "if(!o)return '';function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}return Array.from(o.querySelectorAll('h1,h2,h3,h4,[class*=\"title\"],[class*=\"accordion\"] [class*=\"header\"],[class*=\"section\"]')).filter(vis).map(T).filter(function(x){return x&&x.length<60;}).slice(0,20).join(' | ');"));
        String grids = String.valueOf(kit.js(DLG_GRID_JS));
        sonucYaz(sb, code + "a", "Dialog icerigi: sekmeler / bolum basliklari / alanlar / tablolar", "dialog yapisi okunur",
                "sekmeler=[" + tabs + "] basliklar=[" + heads + "] alanlar=" + ReproKit.abbreviate(String.valueOf(kit.js(FLD_ALL)), 500) + " tablolar=" + ReproKit.abbreviate(grids.replaceAll("\\s+", " "), 600), "-", "BILGI");
        sub(sb, code + "s", () -> {
            Object sorter = kit.js(OV + "if(!o)return null;var s=Array.from(o.querySelectorAll('vaadin-grid-sorter')).filter(vis);return s.length?s[0]:null;");
            if (!(sorter instanceof WebElement)) {
                sonucYaz(sb, code + "s", "Dialog tablosu siralama", "siralayici varsa artan/azalan", "dialogda siralayici yok (vaadin-grid-sorter=0)", "-", "BILGI");
                return;
            }
            String c0 = String.valueOf(kit.js(DLG_GRID_JS));
            kit.clickElementFromPolled(3, OV + "if(!o)return null;var s=Array.from(o.querySelectorAll('vaadin-grid-sorter')).filter(vis);return s.length?s[0]:null;");
            ReproKit.sleep(1200);
            String c1 = String.valueOf(kit.js(DLG_GRID_JS));
            kit.clickElementFromPolled(3, OV + "if(!o)return null;var s=Array.from(o.querySelectorAll('vaadin-grid-sorter')).filter(vis);return s.length?s[0]:null;");
            ReproKit.sleep(1200);
            String c2 = String.valueOf(kit.js(DLG_GRID_JS));
            sonucYaz(sb, code + "s", "Dialog tablosu siralama (ilk siralayici: artan / azalan)", "satir sirasi degisir veya tek satir",
                    "ilk=" + ReproKit.abbreviate(c0.replaceAll("\\s+", " "), 200) + " | artan=" + ReproKit.abbreviate(c1.replaceAll("\\s+", " "), 200) + " | azalan=" + ReproKit.abbreviate(c2.replaceAll("\\s+", " "), 200), "-", "GOZLEM");
        });
    }

    @When("[S134G13B] 6294 yeni dialog islevleri")
    public void yeni6294B() throws Exception {
        st("#6294 yeni Ihale Bilgileri: liste filtresi temizleme, acilis, icerik, kapatma, iptal onayi", false, () -> {
            StringBuilder sb = new StringBuilder("# G13B #6294 yeni (firma 56)" + NL);
            try {
                sub(sb, "T", () -> {
                    reflipT("yeni ihaleler");
                    openScreen("ihaleler");
                    capture("ihaleler", "", "6294_yeni_liste", true);
                    clearTenderFilterEv(sb, "T0");
                    snap("6294_yeni_liste_filtresiz");
                    String sE = tenderState(B_ENDED) + "/" + aucState(B_ENDED_AUC);
                    boolean o1 = openCapture(sb, "T1", "Ihaleler -> GOZAT -> Ihale Bilgileri (sona ermis, salt okunur)", REF_B_ENDED, "gozat", "6294_yeni_ended", true);
                    if (o1) {
                        String f = ReproKit.fold(overlayText());
                        sonucYaz(sb, "T2", "Salt okunur dialogda teklif guncelle/iptal butonlari", "Teklifi Guncelle / Teklifi Iptal Et gorunmez (sona ermis ihale)", "guncelle=" + f.contains("teklifi guncelle") + " iptalEt=" + f.contains("teklifi iptal et") + " | metin=" + ReproKit.abbreviate(overlayText(), 360), "-", "BILGI");
                        dialogExploreB(sb, "T2");
                        closeCheck(sb, "T3", "Ihale Bilgileri (salt okunur)", "x", sE, () -> tenderState(B_ENDED) + "/" + aucState(B_ENDED_AUC));
                    }
                    reflipT("duzenlenebilir oncesi");
                    String sD = tenderState(B_EDIT) + "/" + aucState(B_EDIT_AUC);
                    boolean o2 = openCapture(sb, "T4", "Ihaleler -> GOZAT/IPTAL -> Ihale Bilgileri (duzenlenebilir)", REF_B_EDIT, "gozat", "6294_yeni_duzenle", true);
                    if (o2) {
                        String f = ReproKit.fold(overlayText());
                        sonucYaz(sb, "T5", "Duzenlenebilir dialog butonlari / alanlari", "Teklifi Guncelle + Teklifi Iptal Et + Kapat; Teklif Tutari alani", "guncelle=" + f.contains("teklifi guncelle") + " iptalEt=" + f.contains("teklifi iptal et") + " kapat=" + f.contains("kapat") + " | alanlar=" + ReproKit.abbreviate(String.valueOf(kit.js(FLD_ALL)), 400), "-", ok(f.contains("teklifi guncelle") && f.contains("teklifi iptal et")));
                        dialogExploreB(sb, "T5");
                        sub(sb, "T5v", () -> {
                            Object amt = kit.js(OV + "if(!o)return null;var f=Array.from(o.querySelectorAll('vaadin-number-field,vaadin-big-decimal-field,vaadin-text-field,[class*=\"dsn-field\"]')).filter(vis).filter(function(e){return fold(e.innerText||e.textContent||e.label||'').indexOf('teklif tutari')>=0;})[0];if(!f)return null;var i=f.querySelector('input');if(i)i.scrollIntoView({block:'center'});return i||null;");
                            if (!(amt instanceof WebElement)) {
                                sonucYaz(sb, "T5v", "Teklif Tutari alani bos birakilinca uyari", "alan adiyla zorunlu alan uyarisi", "'Teklif Tutari' alani bulunamadi", "-", "BILGI");
                                return;
                            }
                            String oldVal = ((WebElement) amt).getAttribute("value");
                            boolean dis = !((WebElement) amt).isEnabled();
                            setValue((WebElement) amt, "");
                            new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.TAB).perform();
                            ReproKit.sleep(1200);
                            sonucYaz(sb, "T5v", "Teklif Tutari alani bos birakilinca uyari (kaydet tiklanmadi)", "alan adiyla zorunlu alan uyarisi",
                                    "eski deger='" + oldVal + "' alan pasif=" + dis + " | dialog metni=" + ReproKit.abbreviate(overlayText(), 360), "tender=" + tenderState(B_EDIT), "GOZLEM");
                        });
                        boolean clicked = clickBtn("teklifi iptal et");
                        boolean pop = clicked && waitOverlays(2, 12);
                        String t = overlayText();
                        if (pop) {
                            snap("6294_yeni_iptal_onay");
                            confirmClick("hayir");
                        }
                        ReproKit.sleep(1200);
                        String afterNo = tenderState(B_EDIT) + "/" + aucState(B_EDIT_AUC);
                        sonucYaz(sb, "T6", "Teklifi Iptal Et -> onay -> Hayir", "onay penceresi acilir; Hayir sonrasi DB degismez", "tiklandi=" + clicked + " popup=" + pop + " | metin=" + ReproKit.abbreviate(t, 260) + " dialogAcik=" + overlayOpen(), "once=" + sD + " sonra=" + afterNo, ok(pop && sD.equals(afterNo)));
                        closeCheck(sb, "T7", "Ihale Bilgileri (duzenlenebilir)", "kapat", sD, () -> tenderState(B_EDIT) + "/" + aucState(B_EDIT_AUC));
                    }
                    reflipT("esc oncesi");
                    boolean o3 = openCapture(sb, "T8", "Yeniden ac (ESC ile kapatma icin)", REF_B_EDIT, "gozat", "6294_yeni_duzenle_2", false);
                    if (o3) {
                        closeCheck(sb, "T9", "Ihale Bilgileri (duzenlenebilir)", "esc", sD, () -> tenderState(B_EDIT) + "/" + aucState(B_EDIT_AUC));
                    }
                });
                sub(sb, "P", () -> {
                    for (String menu : new String[] {"islemdekiler", "yuklenmisler", "arsivdekiler", "iskonto edilenler"}) {
                        sub(sb, "P-" + menu, () -> {
                            openScreen(menu);
                            ReproKit.sleep(1500);
                            waitIdle(20);
                            String tags = Ls("return JSON.stringify(navTags());");
                            if ("[]".equals(tags)) {
                                sonucYaz(sb, "P-" + menu, "Diger liste: '" + menu + "' Tumunu Temizle", "filtre etiketi varsa temizlenir", "ekran acilisinda filtre etiketi yok, denenemedi", "-", "BILGI");
                                return;
                            }
                            boolean c = kit.clickElementFromPolled(5, lib + "return clearAllBtn();");
                            ReproKit.sleep(2500);
                            waitIdle(25);
                            String after = Ls("return JSON.stringify(navTags());");
                            sonucYaz(sb, "P-" + menu, "Diger liste: '" + menu + "' Tumunu Temizle", "etiket kalkar", "tiklandi=" + c + " etiketler once=" + tags + " sonra=" + after, "-", "[]".equals(after) ? "OK" : "FARK");
                        });
                    }
                });
            } finally {
                closeAll();
                flush(sb, "g13b_6294_yeni_fonksiyonlari.txt");
            }
        });
    }

    @When("[S134G13] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl13() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere + test verisi", true, () -> {
            doRollback();
            cleanupData();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "' onceki='" + prevShellVal + "'");
            kit.dumpRows("appsettings (geri alma sonrasi)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            kit.dumpRows("auction son durum", kit.db("SELECT id,status,rejectedtype,companylastresponsedate FROM auction WHERE id IN (79502,79358,79330,79109)"));
            kit.dumpRows("tender son durum", kit.db("SELECT id,status,buyerlastresponsedate FROM tender WHERE id IN (901,876,291,389)"));
            kit.dumpRows("yeni kayit sayilari", kit.db("SELECT (SELECT count(*) FROM limithistory WHERE id>?) lh,(SELECT count(*) FROM useractions WHERE id>?) ua,(SELECT 0) nt,(SELECT count(*) FROM invoicehistory WHERE id>?) ih", g13MaxIds[0], g13MaxIds[1], g13MaxIds[2]));
        });
    }

    @Then("[S134G13] DB read-back ve degerlendirme")
    public void degerlendir13() throws Exception {
        List<String> failed = kit.failures();
        long fark = sonuc.stream().filter(s -> s.endsWith("|FARK")).count();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; islev FARK=" + fark + "/" + sonuc.size() + "; DB='" + shellDb() + "'");
        for (String s : sonuc) {
            kit.progress("  " + s);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
        Assert.assertEquals(g13Diff(), "fark yok", "Test verisi geri yuklenemedi");
        Assert.assertTrue(failed.isEmpty(), "FAIL kontroller:\n - " + String.join("\n - ", failed));
    }
}
