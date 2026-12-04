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

/**
 * Sprint 134 QA Grup 2: Tedarikci (company 998) Ana Sayfa ekranlari yeni kabuk kaniti.
 * Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile MUTLAKA bosa dondurulur.
 */
public class ReproS134V2CompanyG2StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup2");
    private static final String[][] TABS = {
        {"yuklenmisler", "6333_yuklenmisler"},
        {"odeme yukumlulukleri", "6334_odeme_yukumlulukleri"},
        {"islemdekiler", "6335_islemdekiler"},
        {"iskonto edilenler", "6336_iskonto_edilenler"},
        {"arsivdekiler", "6337_arsivdekiler"},
        {"ihaleler", "6338_ihaleler"},
        {"dogrudan tahsilat sistemi", "6339_dogrudan_tahsilat"}};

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

    @Before(value = "@repro-s134-v2-company-g2", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g2.md"));
        kit.prepare("s134-v2-company-g2 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
    }

    @After(value = "@repro-s134-v2-company-g2", order = 50000)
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

    @When("[S134G2] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G2] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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

    @When("[S134G2] admin giris yapar, tedarikciye gecilir ve yeni kabuk dogrulanir")
    public void giris() throws Exception {
        st("Admin giris + tedarikci impersonation + yeni kabuk", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2000);
            RoleSessionManager.clearSession(RoleSessionManager.Role.COMPANY);
            // -Ds134g2.company=<firma adi> ile baska tedarikci (dolu veri) secilebilir; varsayilan firma 998
            String company = System.getProperty("s134g2.company", ConfigReader.getProperty("dts.supplier.impersonate.identifier"));
            kit.note("Impersonation firma='" + company + "'");
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.COMPANY, company, ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2500);
            waitIdle(20);
            boolean nw = isNewShell();
            kit.note("isNewShell(tedarikci)=" + nw);
            kit.note("Sidebar: " + kit.js("return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim().substring(0,40);}).join(' | ');"));
            Assert.assertTrue(nw, "Yeni kabuk (Dasein sidebar+navbar) gelmedi");
        });
    }

    private boolean openMenu(String menu) {
        if (clickSidebar(menu)) {
            return true;
        }
        clickSidebar("ana sayfa");
        ReproKit.sleep(1200);
        return clickSidebar(menu);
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

    @When("[S134G2] tedarikci Ana Sayfa ekranlari icin ekran goruntusu ve DOM kaniti alinir")
    public void ekranlar() throws Exception {
        // -Ds134g2.only=<gorsel on eki, orn. 6334> yalniz o ekrani koşar; -Ds134g2.suffix=<ek> dosya adina eklenir
        String only = System.getProperty("s134g2.only", "");
        String suffix = System.getProperty("s134g2.suffix", "");
        for (String[] t0 : TABS) {
            if (!only.isEmpty() && !t0[1].startsWith(only)) {
                continue;
            }
            final String[] t = {t0[0], t0[1] + suffix};
            st("Ekran: " + t[0], false, () -> {
                d().manage().window().setSize(new Dimension(1920, 1080));
                Assert.assertTrue(openMenu(t[0]), "Menu tiklanamadi: " + t[0]);
                ReproKit.sleep(2500);
                waitIdle(40);
                waitGridData(30);
                ReproKit.sleep(1000);
                if (!Boolean.getBoolean("s134g2.dtsExtra")) {
                    snap(t[1]);
                }
                String dom = String.valueOf(kit.js(JS_DOM));
                kit.writeText(OUT.resolve(t[1] + "_dom.txt"), "MENU=" + t[0] + System.lineSeparator() + "URL=" + d().getCurrentUrl() + System.lineSeparator() + dom);
                kit.note("DOM[" + t[0] + "] yazildi");
                if (t[1].startsWith("6339") && Boolean.getBoolean("s134g2.dtsExtra")) {
                    dtsExtra(t[1]);
                }
                if (t[1].startsWith("6333")) {
                    kit.js("window.scrollTo(0,document.body.scrollHeight);Array.from(document.querySelectorAll('*')).forEach(function(e){if(e.scrollHeight>e.clientHeight+20){var s=getComputedStyle(e).overflowY;if(s==='auto'||s==='scroll'){e.scrollTop=e.scrollHeight;}}});return 1;");
                    ReproKit.sleep(1500);
                    snap("6333_yuklenmisler_alt");
                }
            });
        }
    }

    /** #6339 ek kanit: yalniz grid eleman goruntusu (tam ekran degil), durum rozetleri, DTS No kirpilma olcumu, sayfa 2. */
    private void dtsExtra(String base) throws Exception {
        Object g = kit.js("return Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0]||null;");
        Assert.assertTrue(g instanceof WebElement, "DTS grid yok");
        WebElement grid = (WebElement) g;
        kit.js("arguments[0].scrollIntoView({block:'start'});", grid);
        ReproKit.sleep(800);
        Files.copy(grid.getScreenshotAs(OutputType.FILE).toPath(), OUT.resolve(base + "_durumlar_grid.png"), StandardCopyOption.REPLACE_EXISTING);
        String rowsJs = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
                + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
                + "return JSON.stringify(rows.map(function(r){return Array.from(r.querySelectorAll('slot')).map(function(s){var c=s.assignedElements()[0];if(!c)return '';"
                + "var t=(c.innerText||'').replace(/\\s+/g,' ').trim();var b=c.querySelector('vaadin-button');var bd=c.querySelector('[class*=badge],[class*=status],[class*=chip]');"
                + "var x=b?' [btn theme='+b.getAttribute('theme')+' bg='+getComputedStyle(b).backgroundColor+']':'';"
                + "if(bd){var cs=getComputedStyle(bd);x+=' [rozet class='+bd.className+' bg='+cs.backgroundColor+' renk='+cs.color+']';}"
                + "var inner=c.firstElementChild||c;x+=' [w='+c.clientWidth+' sw='+inner.scrollWidth+' cw='+inner.clientWidth+' ov='+getComputedStyle(inner).textOverflow+' title='+(inner.getAttribute&&inner.getAttribute('title')||'')+']';"
                + "return t+x;});}),null,1);";
        String rows1 = String.valueOf(kit.js(rowsJs));
        String pager = String.valueOf(kit.js("var p=Array.from(document.querySelectorAll('.dsn-pagination')).filter(vis)[0];return p?(p.innerText||'').replace(/\\s+/g,' ').trim():'yok';"));
        Object pg = kit.js("return Array.from(document.querySelectorAll('.dsn-pagination')).filter(vis)[0]||null;");
        if (pg instanceof WebElement) {
            kit.js("arguments[0].scrollIntoView({block:'center'});", pg);
            ReproKit.sleep(600);
            Files.copy(((WebElement) pg).getScreenshotAs(OutputType.FILE).toPath(), OUT.resolve(base + "_sayfalama.png"), StandardCopyOption.REPLACE_EXISTING);
        }
        boolean p2 = kit.clickElementFromPolled(5, "var p=Array.from(document.querySelectorAll('.dsn-pagination')).filter(vis)[0];if(!p)return null;"
                + "return Array.from(p.querySelectorAll('*')).filter(vis).filter(function(e){return e.children.length===0&&(e.innerText||'').trim()==='2';})[0]||null;");
        ReproKit.sleep(1500);
        String rows2 = p2 ? String.valueOf(kit.js(rowsJs)) : "sayfa 2 tiklanamadi";
        String pager2 = String.valueOf(kit.js("var p=Array.from(document.querySelectorAll('.dsn-pagination')).filter(vis)[0];return p?(p.innerText||'').replace(/\\s+/g,' ').trim():'yok';"));
        kit.writeText(OUT.resolve(base + "_durumlar.txt"), "SAYFA1 pager=" + pager + System.lineSeparator() + rows1
                + System.lineSeparator() + "SAYFA2 tik=" + p2 + " pager=" + pager2 + System.lineSeparator() + rows2);
        kit.note("DTS ek kanit yazildi (p2=" + p2 + ")");
    }

    @When("[S134G2] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "'");
        });
    }

    @Then("[S134G2] DB read-back ve degerlendirme")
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
