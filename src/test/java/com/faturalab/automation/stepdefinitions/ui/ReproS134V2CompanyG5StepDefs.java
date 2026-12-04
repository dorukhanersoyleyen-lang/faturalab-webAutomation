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
 * Sprint 134 QA Grup 5: Tedarikci (company 55) Ana Sayfa ekranlari yeni kabuk kaniti.
 * Tek seferlik; NEW_SHELL_USER_TYPES gecici COMPANY eklenir ve @After ile MUTLAKA bosa dondurulur.
 */
public class ReproS134V2CompanyG5StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup5");
    private static final String ITEMS_JS = "return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');";
    private static final String PICK_JS = "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){var t=fold(e.textContent);return t==='company'||t==='tedarikci'||t==='ticari isletme';});";

    private boolean rolledBack;
    private String prevShellVal = "";

    @Before(value = "@repro-s134-v2-company-g5", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g5.md"));
        kit.prepare("s134-v2-company-g5 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
    }

    @After(value = "@repro-s134-v2-company-g5", order = 50000)
    public void rollbackFinally() {
        try {
            if (!rolledBack) {
                kit.progress("@After: geri alma calisiyor");
                doRollback();
            }
            forceRestoreAddress();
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

    @When("[S134G5] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134G5] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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
        while (System.currentTimeMillis() < end && on != shellDb().contains("COMPANY")) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES (on=" + on + ")", on == shellDb().contains("COMPANY"), "deger='" + shellDb() + "'");
        kit.note("Koşum/okunan DB degeri (on=" + on + ")='" + shellDb() + "'");
    }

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

    @When("[S134G5] {string} firmasina gecilir")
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

    // ===================== G5 / #6345 Sirket Bilgileri =====================

    private static final Path K_OUT = Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_6345_kanit_20261202");
    private static final String SIDEBAR_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).filter(function(e){return e.children.length===0||/item$/.test((e.className||'').split(' ')[0]);})"
            + ".map(function(e){return (e.className||'').split(' ')[0].replace('dasein-sidebar-menu-','')+':'+T(e).substring(0,40);}).join(' | ');";
    /** Sidebar'da 'sirket bilgileri' eslesmeleri (gizli dahil); her biri icin ust grup zinciri. */
    private static final String SB_MATCH_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(function(e){return fold(e.textContent)==='sirket bilgileri';});"
            + "all=all.filter(function(e){return !all.some(function(o){return o!==e&&e.contains(o);});});"
            + "return JSON.stringify(all.map(function(e,i){var ch=[];var p=e.parentElement,k=0;while(p&&k<8){var c=(p.getAttribute('class')||'').split(' ')[0];if(/dasein-sidebar/.test(c)){ch.push(c.replace('dasein-sidebar-menu-','')+'['+T(p).substring(0,25)+']');}p=p.parentElement;k++;}"
            + "return {i:i,visible:vis(e),cls:(e.getAttribute('class')||'').substring(0,80),chain:ch.join(' < ')};}));";
    private static final String SB_CLICK_JS = "var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(function(e){return fold(e.textContent)==='sirket bilgileri';});"
            + "all=all.filter(function(e){return !all.some(function(o){return o!==e&&e.contains(o);});});var e=all[arguments[0]];if(!e||!vis(e))return null;e.scrollIntoView({block:'center'});return e;";
    private static final String SB_EXPAND_JS = "var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(function(e){return fold(e.textContent)==='sirket bilgileri';});"
            + "all=all.filter(function(e){return !all.some(function(o){return o!==e&&e.contains(o);});});var e=all[arguments[0]];if(!e)return null;var g=e.closest('.dasein-sidebar-menu-group');var h=g?g.firstElementChild:null;return h&&vis(h)?h:null;";
    private static final String SB_HEADINGS_JS = "return Array.from(document.querySelectorAll('.dasein-sidebar [class*=\"heading\"],[class*=\"dasein-sidebar-menu\"] [class*=\"heading\"],.dasein-sidebar [class*=\"group\"]')).filter(vis).map(function(e){return (e.className||'').split(' ')[0]+':'+fold(e.textContent).substring(0,30);}).join(' | ');";
    private static final String TITLE_JS = "var n=document.querySelector('.dsn-navbar');var t=n?n.querySelector('.dsn-navbar__title'):null;return (t?(t.textContent||'').trim():'')+' | URL='+location.href;";
    private static final String DLG_OPEN_JS = "return Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay,[class*=\"dsn-dialog\"],[role=\"dialog\"]')).filter(vis).length>0;";
    private static final String PAGE_BTN_JS = "var t=arguments[0];"
            + "var all=Array.from(document.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar,vaadin-dialog-overlay');}).filter(function(e){return fold(e.textContent)===t&&!e.disabled;});"
            + "if(!all.length)return null;all[all.length-1].scrollIntoView({block:'center'});return all[all.length-1];";
    private static final String DLG_BTN_JS = "var names=arguments[0].split('|');var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay,[class*=\"dsn-dialog\"],[role=\"dialog\"]')).filter(vis);var o=ov[ov.length-1];if(!o)return null;"
            + "var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(b){return !b.disabled&&names.indexOf(fold(b.textContent))>=0;});return bs.length?bs[bs.length-1]:null;";
    private static final String SET_FIELD_JS = "var lbl=arguments[0],val=arguments[1];var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,[class*=\"dsn-dialog\"],[role=\"dialog\"]')).filter(vis);var o=ov[ov.length-1];if(!o)return 'dialog yok';"
            + "var f=Array.from(o.querySelectorAll('vaadin-text-field,vaadin-text-area,vaadin-email-field')).filter(vis).filter(function(x){return fold((x.label||'')||dl(x)).indexOf(lbl)===0;})[0];if(!f)return 'alan yok: '+lbl;"
            + "var inp=f.querySelector('textarea,input')||f.inputElement;if(!inp)return 'input yok';f.scrollIntoView({block:'center'});inp.focus();"
            + "var cur=f.value;inp.value=val;inp.dispatchEvent(new Event('input',{bubbles:true}));inp.dispatchEvent(new Event('change',{bubbles:true}));f.value=val;inp.blur();return 'onceki='+cur+' -> simdi='+f.value;";
    private static final String GET_FIELD_JS = "var lbl=arguments[0];var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,[class*=\"dsn-dialog\"],[role=\"dialog\"]')).filter(vis);var o=ov[ov.length-1];if(!o)return null;"
            + "var f=Array.from(o.querySelectorAll('vaadin-text-field,vaadin-text-area,vaadin-email-field')).filter(vis).filter(function(x){return fold((x.label||'')||dl(x)).indexOf(lbl)===0;})[0];return f?String(f.value):null;";

    private final StringBuilder ay = new StringBuilder();
    private String origAddress;
    private String origUpdatedOn = "";
    private String newAddress;
    private String origState = "";

    private static String res(String name) {
        try (java.io.InputStream in = ReproS134V2CompanyG5StepDefs.class.getResourceAsStream("/js/" + name)) {
            Assert.assertNotNull(in, "JS kaynagi yok: " + name);
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void flushAyrinti() throws IOException {
        Files.createDirectories(K_OUT);
        kit.writeText(K_OUT.resolve("6345_ayrinti_dom.txt"), ay.toString());
    }

    private void evidence(String name, String text) throws IOException {
        Files.createDirectories(K_OUT);
        kit.writeText(K_OUT.resolve(name), text);
    }

    private String companyRowText(String title) {
        StringBuilder sb = new StringBuilder("=== " + title + " (" + ReproKit.now() + ") ===\n");
        List<java.util.Map<String, String>> r = kit.db("SELECT c.id,c.name,c.taxnumber,c.phonenumber,c.address,co.name AS country,ci.name AS city,t.name AS town,tx.name AS taxoffice,c.sectorid,c.state,c.updatedon,c.updateduserid "
                + "FROM company c LEFT JOIN country co ON co.id=c.countryid LEFT JOIN city ci ON ci.id=c.cityid LEFT JOIN town t ON t.id=c.townid LEFT JOIN taxoffice tx ON tx.id=c.taxofficeid WHERE c.id=55");
        for (java.util.Map<String, String> m : r) {
            for (java.util.Map.Entry<String, String> e : m.entrySet()) {
                sb.append(e.getKey()).append(" = ").append(e.getValue()).append('\n');
            }
        }
        return sb.toString();
    }

    private String dbVal(String col) {
        List<java.util.Map<String, String>> r = kit.db("SELECT " + col + " AS v FROM company WHERE id=55");
        return r.isEmpty() || r.get(0).get("v") == null ? "" : r.get(0).get("v");
    }

    private boolean dialogOpen() {
        return Boolean.TRUE.equals(kit.js(DLG_OPEN_JS));
    }

    private void closeAnyDialog() {
        for (int i = 0; i < 3 && dialogOpen(); i++) {
            if (!kit.clickElementFrom(DLG_BTN_JS, "hayir|iptal|vazgec|kapat")) {
                new org.openqa.selenium.interactions.Actions(d()).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            }
            ReproKit.sleep(1500);
        }
    }

    @When("[S134G5] firma 55 onceki durumu yedeklenir")
    public void firmaYedek() throws Exception {
        st("Firma 55 DB yedegi (geri alma icin)", true, () -> {
            origAddress = dbVal("address");
            origState = dbVal("state");
            origUpdatedOn = dbVal("updatedon");
            kit.note("Yedek: address='" + origAddress + "' state='" + origState + "' updatedon='" + origUpdatedOn + "'");
            evidence("6345_db_onceki.txt", companyRowText("ON DURUM company 55") + "\nsector satiri:\n" + kit.db("SELECT * FROM sector WHERE id=(SELECT sectorid FROM company WHERE id=55)") + "\n"
                    + "faks: company tablosunda faks kolonu yok (information_schema: faxnumber yalniz buyer/dealer/factoring)\n");
        });
    }

    @When("[S134G5] sirket bilgileri menu yollari acilir")
    public void menuYollari() throws Exception {
        st("Menu: Sirket Bilgileri yollari", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            ay.append("=== MENU YOLLARI ===\nSidebar acilista: ").append(kit.js(SIDEBAR_JS)).append('\n');
            ay.append("Sidebar baslik/gruplar: ").append(kit.js(SB_HEADINGS_JS)).append('\n');
            String m = String.valueOf(kit.js(SB_MATCH_JS));
            ay.append("Eslesmeler (ilk): ").append(m).append('\n');
            if (m.equals("[]")) {
                String heads = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar [class*=\"heading\"],[class*=\"dasein-sidebar-menu\"] [class*=\"heading\"]')).filter(vis).map(function(e){return fold(e.textContent);}).filter(function(x,i,a){return x&&a.indexOf(x)===i;}).join('|');"));
                for (String top : heads.split("[|]")) {
                    if (!top.isEmpty() && "[]".equals(String.valueOf(kit.js(SB_MATCH_JS)))) {
                        clickSidebar(top);
                        ReproKit.sleep(900);
                    }
                }
                m = String.valueOf(kit.js(SB_MATCH_JS));
                ay.append("Eslesmeler (gruplar acildiktan sonra): ").append(m).append('\n');
            }
            int n = m.split("\"i\":", -1).length - 1;
            Assert.assertTrue(n >= 1, "Sidebar'da 'Sirket Bilgileri' bulunamadi: " + m);
            ay.append("Menu yolu sayisi=").append(n).append(" (ana kanit #0 = Yonetim Paneli yolu; #1 = Hesap Ayarlari yolu sonda DOM kaydi)\n");
            Assert.assertTrue(openPath(0), "Yonetim Paneli > Sirket Bilgileri acilamadi");
            Assert.assertTrue(waitBody("unvan", 30), "Sirket Bilgileri ekrani acilmadi");
            ReproKit.sleep(1000);
            flushAyrinti();
        });
    }

    private boolean openPath(int i) {
        Object el = kit.js(SB_CLICK_JS, i);
        if (!(el instanceof WebElement)) {
            ay.append("Yol #").append(i).append(" grup kapali, baslik tiklanir: ").append(kit.clickElementFromPolled(6, SB_EXPAND_JS, i)).append('\n');
            ReproKit.sleep(1200);
            el = kit.js(SB_CLICK_JS, i);
            ay.append("Yol #").append(i).append(" zincir: ").append(kit.js(SB_MATCH_JS)).append('\n');
        }
        ay.append("Yol #").append(i).append(" tiklanabilir=").append(el instanceof WebElement).append('\n');
        if (!(el instanceof WebElement)) {
            return false;
        }
        kit.clickElementFromPolled(10, SB_CLICK_JS, i);
        ReproKit.sleep(2500);
        waitIdle(30);
        ay.append("Yol #").append(i).append(" sonrasi baslik: ").append(kit.js(TITLE_JS)).append('\n');
        return true;
    }

    @When("[S134G5] hesap ayarlari yolu DOM kaydi")
    public void hesapAyarlariYolu() throws Exception {
        st("Hesap Ayarlari > Sirket Bilgileri yolu (yalniz DOM metni)", false, () -> {
            ay.append("\n=== HESAP AYARLARI > SIRKET BILGILERI YOLU (#1) ===\n");
            boolean ok = openPath(1);
            if (ok) {
                waitBody("unvan", 20);
                ay.append("butonlar: ").append(kit.js("return Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).map(function(e){return '['+(e.textContent||'').trim()+'] theme='+(e.getAttribute('theme')||'')+' cls='+(e.getAttribute('class')||'');}).join(' ; ');")).append('\n');
                ay.append("govde: ").append(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').substring(0,900);")).append('\n');
            }
            flushAyrinti();
        });
    }

    @When("[S134G5] sirket bilgileri ekran kaniti {string}")
    public void ekranKaniti(String file) throws Exception {
        st("Ekran kaniti: " + file, false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            waitIdle(20);
            snapFull(file);
            String dom = String.valueOf(kit.js(res("s134g5_dom.js")));
            kit.writeText(OUT.resolve(file + "_dom.txt"), "FIRMA=" + curFirm + "\n" + dom);
            ay.append("\n=== ANA EKRAN DOM (ozet, tam: ").append(file).append("_dom.txt) ===\nbaslik: ").append(kit.js(TITLE_JS)).append('\n');
            String vals = String.valueOf(kit.js(res("s134g5_vals.js")));
            StringBuilder sb = new StringBuilder("EKRAN DEGERLERI vs DB (company 55)\n\n");
            sb.append(companyRowText("DB")).append("\n");
            java.util.Map<String, String> row = kit.db("SELECT c.name,c.taxnumber,c.phonenumber,c.address,co.name AS country,ci.name AS city,t.name AS town,tx.name AS taxoffice FROM company c LEFT JOIN country co ON co.id=c.countryid LEFT JOIN city ci ON ci.id=c.cityid LEFT JOIN town t ON t.id=c.townid LEFT JOIN taxoffice tx ON tx.id=c.taxofficeid WHERE c.id=55").get(0);
            String sectorVals = String.valueOf(kit.db("SELECT * FROM sector WHERE id=(SELECT sectorid FROM company WHERE id=55)"));
            sb.append("sector satiri: ").append(sectorVals).append("\n\n");
            sb.append("etiket | ekran degeri | DB kolonu | DB degeri | sonuc\n");
            java.util.Map<String, String> colOf = new java.util.LinkedHashMap<>();
            colOf.put("unvan", "name");
            colOf.put("vergi dairesi", "taxoffice");
            colOf.put("vergi kimlik no", "taxnumber");
            colOf.put("telefon numarasi", "phonenumber");
            colOf.put("telefon no", "phonenumber");
            colOf.put("ulke", "country");
            colOf.put("sehir", "city");
            colOf.put("il", "city");
            colOf.put("ilce", "town");
            colOf.put("adres", "address");
            colOf.put("sektor", "(sector)");
            colOf.put("faks no", "(yok)");
            colOf.put("faks", "(yok)");
            for (String line : vals.split("\n")) {
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split("\t", 2);
                String label = p[0];
                String screen = p.length > 1 ? p[1] : "";
                String col = colOf.get(ReproKit.fold(label));
                String dbv;
                String res;
                if (col == null) {
                    dbv = "?";
                    res = "esleme yok";
                } else if ("(yok)".equals(col)) {
                    dbv = "company tablosunda faks kolonu yok";
                    res = "DB karsiligi yok (ekran='" + screen + "')";
                } else if ("(sector)".equals(col)) {
                    dbv = sectorVals;
                    res = ReproKit.fold(sectorVals).contains(ReproKit.fold(screen)) && !screen.isEmpty() ? "ESLESTI" : "KONTROL";
                } else {
                    dbv = row.get(col) == null ? "" : row.get(col);
                    boolean ok = ReproKit.fold(dbv).equals(ReproKit.fold(screen)) || (dbv.isEmpty() && (screen.isEmpty() || screen.equals("-")));
                    res = ok ? "ESLESTI" : "FARKLI";
                    kit.check("6345", "Alan DB ile ayni: " + label, ok, "ekran='" + screen + "' db='" + dbv + "'");
                }
                sb.append(label).append(" | '").append(screen).append("' | ").append(col).append(" | '").append(dbv).append("' | ").append(res).append('\n');
            }
            sb.append("\nBos alan notu: ekranda bos alanlar yukaridaki 'ekran degeri' sutununda ('' = bos, '-' = tire) gorunur.\n");
            evidence("6345_db_alanlar.txt", sb.toString());
            flushAyrinti();
        });
    }

    private String dlgDump(String title) {
        String dd = String.valueOf(kit.js(res("s134g5_dlg.js")));
        return "--- " + title + " ---\n" + dd + "\n";
    }

    private boolean clickPageButton(String fold) {
        return kit.clickElementFromPolled(10, PAGE_BTN_JS, fold);
    }

    private boolean waitDialog(boolean open, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (dialogOpen() == open) {
                return true;
            }
            ReproKit.sleep(400);
        }
        return false;
    }

    private void editAddress(String value, boolean firstSnap) throws Exception {
        Assert.assertTrue(clickPageButton("duzenle"), "Duzenle butonu bulunamadi/tiklanamadi (butonlar: " + kit.js("return Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).map(function(e){return (e.textContent||'').trim();}).join(' | ');") + ")");
        Assert.assertTrue(waitDialog(true, 20), "Duzenle penceresi acilmadi");
        ReproKit.sleep(2000);
        waitIdle(15);
        if (firstSnap) {
            snap("6345_s2_duzenle");
            ay.append("\n=== DUZENLE PENCERESI ===\n").append(dlgDump("Duzenle")).append('\n');
        }
        ay.append("alan 'adres' degistirme: ").append(kit.js(SET_FIELD_JS, "adres", value)).append('\n');
        ReproKit.sleep(800);
        Assert.assertEquals(String.valueOf(kit.js(GET_FIELD_JS, "adres")), value, "Adres alani degeri yazilamadi");
        Assert.assertTrue(kit.clickElementFrom(DLG_BTN_JS, "guncelle|kaydet"), "Guncelle/Kaydet butonu yok");
        String toast = kit.pollToast("guncellendi", 15);
        ay.append("toast: ").append(toast).append('\n');
        boolean closed = waitDialog(false, 20);
        ay.append("pencere kapandi=").append(closed).append('\n');
        if (!closed) {
            ay.append("pencere hala acik; metin: ").append(dlgDump("kapanmayan")).append('\n');
            closeAnyDialog();
        }
        waitIdle(15);
        ReproKit.sleep(1500);
    }

    private boolean pollDb(String col, String want, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (want.equals(dbVal(col))) {
                return true;
            }
            ReproKit.sleep(1000);
        }
        return want.equals(dbVal(col));
    }

    private boolean bodyHas(String text) {
        return Boolean.TRUE.equals(kit.js("return fold(document.body.innerText).indexOf(arguments[0])>=0;", ReproKit.fold(text)));
    }

    @When("[S134G5] duzenle ile adres degistirilir ve geri alinir")
    public void duzenle() throws Exception {
        st("Duzenle: Adres degistir (Faks yok) + Guncelle + geri al", false, () -> {
            Assert.assertNotNull(origAddress, "yedek yok");
            newAddress = origAddress + " QA6345";
            ay.append("\n=== 3a/3b DUZENLE ===\nNot: company tablosunda ve eski Duzenle formunda Faks alani yok; zararsiz alan = Adres ('").append(origAddress).append("' -> '").append(newAddress).append("')\n");
            editAddress(newAddress, true);
            boolean db1 = pollDb("address", newAddress, 20);
            boolean scr1 = bodyHas(newAddress);
            String t1 = companyRowText("DB DEGISIKLIK SONRASI");
            evidence("6345_db_degisiklik.txt", t1 + "\nbeklenen address='" + newAddress + "' DB'de=" + db1 + " ekranda=" + scr1 + "\n");
            ay.append("degisiklik: DB=").append(db1).append(" ekran=").append(scr1).append('\n');
            kit.check("6345", "Adres degisikligi DB'de", db1, newAddress);
            kit.check("6345", "Adres degisikligi ekranda", scr1, newAddress);
            ay.append("\n=== 3c GERI AL ===\n");
            editAddress(origAddress, false);
            boolean db2 = pollDb("address", origAddress, 20);
            boolean scr2 = !bodyHas(newAddress);
            evidence("6345_db_geri_alma.txt", companyRowText("DB GERI ALMA SONRASI") + "\nbeklenen address='" + origAddress + "' DB'de eski deger=" + db2 + " ekranda yeni deger yok=" + scr2 + "\nupdatedon (once)=" + origUpdatedOn + "\n");
            ay.append("geri alma: DB=").append(db2).append(" ekranda yeni deger yok=").append(scr2).append('\n');
            kit.check("6345", "Adres geri alindi (DB)", db2, origAddress);
            kit.check("6345", "Adres geri alindi (ekran)", scr2, origAddress);
            flushAyrinti();
        });
    }

    @When("[S134G5] hesabi dondur penceresi hayir ile kapatilir")
    public void dondur() throws Exception {
        st("Hesabi Dondur: pencere metni + iptal/hayir", false, () -> {
            String before = companyRowText("DONDUR ONCESI");
            String st1 = dbVal("state");
            ay.append("\n=== 3d HESABI DONDUR ===\nonce state=").append(st1).append('\n');
            Object b = kit.js(PAGE_BTN_JS, "hesabi dondur");
            ay.append("buton var mi=").append(b instanceof WebElement).append('\n');
            if (b instanceof WebElement) {
                clickPageButton("hesabi dondur");
                boolean open = waitDialog(true, 20);
                ReproKit.sleep(1500);
                ay.append("pencere acildi=").append(open).append('\n').append(dlgDump("Hesabi Dondur"));
                closeAnyDialog();
                ay.append("kapandi (acik degil)=").append(!dialogOpen()).append('\n');
                waitIdle(10);
            }
            String after = companyRowText("DONDUR SONRASI");
            String st2 = dbVal("state");
            evidence("6345_db_dondur.txt", before + "\n" + after + "\nstate once='" + st1 + "' sonra='" + st2 + "' degismedi=" + st1.equals(st2) + "\n");
            kit.check("6345", "Hesabi Dondur sonrasi state degismedi", st1.equals(st2), st1 + " -> " + st2);
            flushAyrinti();
        });
    }

    @When("[S134G5] yeni kullanici penceresi kaydedilmeden kapatilir")
    public void yeniKullanici() throws Exception {
        st("Yeni Kullanici: pencere metni + kapat", false, () -> {
            ay.append("\n=== 3e YENI KULLANICI ===\n");
            Object b = kit.js(PAGE_BTN_JS, "yeni kullanici");
            ay.append("buton var mi=").append(b instanceof WebElement).append('\n');
            if (b instanceof WebElement) {
                clickPageButton("yeni kullanici");
                boolean open = waitDialog(true, 20);
                ReproKit.sleep(2500);
                ay.append("pencere acildi=").append(open).append('\n').append(dlgDump("Yeni Kullanici"));
                closeAnyDialog();
                ay.append("kapandi (acik degil)=").append(!dialogOpen()).append('\n');
                waitIdle(10);
            }
            ay.append("bildirim kartlari: ").append(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(e){return e.textContent;}).join(' || ');")).append('\n');
            flushAyrinti();
        });
    }

    @When("[S134G5] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            String beforeRb = shellDb();
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "'");
            evidence("6345_db_shell.txt", "NEW_SHELL_USER_TYPES onceki='" + prevShellVal + "' geri alma oncesi='" + beforeRb + "' geri alma sonrasi='" + shellDb() + "'\n"
                    + "firma 55 adres simdi='" + dbVal("address") + "' (yedek='" + origAddress + "') state='" + dbVal("state") + "'\n");
        });
    }

    @Then("[S134G5] DB read-back ve degerlendirme")
    public void degerlendir() throws Exception {
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "'");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        if (origAddress != null) {
            Assert.assertEquals(dbVal("address"), origAddress, "company 55 adres geri alinmadi");
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
        Assert.assertTrue(failed.isEmpty(), "FAIL kontroller:\n - " + String.join("\n - ", failed));
    }

    /** @After yedegi: firma adresi eski degere donmediyse zorla geri yazar. */
    private void forceRestoreAddress() {
        try {
            if (origAddress == null) {
                return;
            }
            String cur = dbVal("address");
            if (origAddress.equals(cur)) {
                return;
            }
            try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement("UPDATE company SET address=? WHERE id=55")) {
                ps.setString(1, origAddress);
                int n = ps.executeUpdate();
                kit.progress("@After: company 55 adres zorla geri yazildi (" + n + " satir) '" + cur + "' -> '" + origAddress + "'");
            }
        } catch (Throwable t) {
            kit.progress("@After ADRES GERI ALMA HATASI: " + t);
        }
    }
}
