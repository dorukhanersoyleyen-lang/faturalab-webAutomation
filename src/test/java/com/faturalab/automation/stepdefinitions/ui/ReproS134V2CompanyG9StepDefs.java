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
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

/**
 * Sprint 134 QA Grup 9: Tedarikci (company 57 DEF) #6319 Bildirim Duzenle dialog V2 ve #6320 S.S.S. dialog V2 kaniti.
 * Tek seferlik. Gecici yazilanlar (@After ile MUTLAKA geri alinir): NEW_SHELL_USER_TYPES, whitelabelconfigs(id=1).domainurl,
 * notificationuser (company 57, qa.g9.*).
 */
public class ReproS134V2CompanyG9StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", "grup9");
    private static final long COMPANY = 57L;
    private static final String NAME1 = "QA G9 Test";
    private static final String MAIL1 = "qa.g9.test@faturalab.com";
    private static final String NAME2 = "QA G9 Sirala";
    private static final String MAIL2 = "qa.g9.sort@faturalab.com";
    /** Tomcat'in dev.faturalab.com trafiginde gordugu alan adi (Citrix Host'u yeniden yaziyor; init yanitindaki requestURL ile dogrulandi). */
    private static final String WL_DOMAIN_SEEN_BY_TOMCAT = "http://192.168.97.10:8080";
    private static final long WL_TTL_MS = 62_000L;

    private static final String ITEMS_JS = "return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).map(function(e){return fold(e.textContent)+(e.hasAttribute('selected')||e.getAttribute('aria-selected')==='true'?'(SECILI)':'');}).join(' ; ');";
    private static final String PICK_JS = "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){var t=fold(e.textContent);return t==='company'||t==='tedarikci'||t==='ticari isletme';});";
    private static final String DSN = "var __a=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).filter(function(x){return x.querySelector('.dsn-dialog__card');});var o=__a.length?__a[__a.length-1]:null;";
    private static final String ANY_DLG = "return Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis).length;";
    private static final String GRID_ROWS_JS = DSN + "if(!o)return '';var g=o.querySelector('vaadin-grid');if(!g)return '(grid yok)';"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "return rows.map(function(r){return Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?(c.innerText||c.textContent||'').replace(/\\s+/g,' ').trim():'';}).join(' | ');}).join(' ## ');";
    private static final String EDIT_BTN_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).filter(function(x){return fold(x.textContent)==='duzenle'&&!x.hasAttribute('disabled');})[0];"
            + "if(!b)return null;b.scrollIntoView({block:'center'});return b;";
    private static final String EDIT_STATE_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return 'GRID YOK';"
            + "var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(function(x){return fold(x.textContent)==='duzenle';})[0];"
            + "return b?((b.hasAttribute('disabled')||b.disabled)?'PASIF':'AKTIF'):'YOK';";
    private static final String SIDEBAR_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "return Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis).filter(function(e){return e.children.length===0||/item$/.test((e.className||'').split(' ')[0]);})"
            + ".map(function(e){return (e.className||'').split(' ')[0].replace('dasein-sidebar-menu-','')+':'+T(e).substring(0,40);}).join(' | ');";
    private static final String TITLE_JS = DSN + "var t=o?o.querySelector('.dsn-dialog__title'):null;return t?(t.textContent||'').trim():'';";
    private static final String ACC_STATE_JS = DSN + "if(!o)return 'dialog yok';var acs=Array.from(o.querySelectorAll('.dsn-accordion'));var c=o.querySelector('.dsn-dialog__card');"
            + "return 'acik='+acs.filter(function(a){return a.classList.contains('dsn-accordion--open');}).length+'/'+acs.length+' durum=['+acs.map(function(a,i){var h=a.querySelector('.dsn-accordion__header');var b=a.querySelector('.dsn-accordion__body');"
            + "return i+':'+(a.classList.contains('dsn-accordion--open')?'ACIK':'KAPALI')+'/'+fold(h?h.textContent:'').substring(0,22)+'/govdeGorunur='+(b?vis(b):'-');}).join(' ; ')+'] kart='+(c?Math.round(c.getBoundingClientRect().width)+'x'+Math.round(c.getBoundingClientRect().height):'-');";
    private static final String NAVBAR_BTN_JS = "var all=Array.from(document.querySelectorAll('.dsn-navbar button,.dsn-navbar vaadin-button')).filter(vis).filter(function(b){return fold(b.textContent)==='destek';});return all.length?all[0]:null;";
    private static final String SSS_ITEM_JS = "var all=Array.from(document.querySelectorAll('.dsn-navbar-menu__item')).filter(vis).filter(function(b){return fold(b.textContent)==='s.s.s.';});return all.length?all[0]:null;";
    private static final String MENU_DOM_JS = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}function R(e){var r=e.getBoundingClientRect();return Math.round(r.width)+'x'+Math.round(r.height)+'@'+Math.round(r.left)+','+Math.round(r.top);}"
            + "function CS(e){var s=getComputedStyle(e);return 'bg='+s.backgroundColor+'; color='+s.color+'; radius='+s.borderRadius+'; border='+s.borderTopWidth+' '+s.borderTopStyle+' '+s.borderTopColor+'; font='+s.fontSize+'/'+s.fontWeight;}"
            + "var L=[];L.push('baslik: '+(document.querySelector('.dsn-navbar__title')?T(document.querySelector('.dsn-navbar__title')):'yok')+' | document.title='+document.title);"
            + "var g=document.querySelector('.dsn-navbar__title-btn-group');L.push('baslik buton grubu: '+(g?R(g)+' html='+g.innerHTML.replace(/\\s+/g,' ').substring(0,300):'YOK'));"
            + "Array.from(document.querySelectorAll('.dsn-navbar button,.dsn-navbar vaadin-button')).filter(vis).forEach(function(b){L.push('navbar butonu: class=\"'+(b.getAttribute('class')||'')+'\" \"'+T(b)+'\" '+R(b)+' | '+CS(b));});"
            + "var ms=Array.from(document.querySelectorAll('.dsn-navbar-menu__item')).filter(vis);L.push('acilan menu ogeleri ('+ms.length+'): '+ms.map(function(m){return T(m)+' '+R(m)+' class='+m.className;}).join(' ; '));"
            + "var pop=Array.from(document.querySelectorAll('vaadin-popover-overlay,vaadin-popover')).filter(vis);L.push('popover sayisi='+pop.length+(pop[0]?' '+R(pop[0])+' bg='+getComputedStyle(pop[0]).backgroundColor:''));"
            + "return L.join('\\n');";

    private boolean rolledBack;
    private String prevShellVal = "";
    private String curFirm = "";
    private boolean supportBlocked;
    private String editTitle = "";
    private String editKey = "";
    private boolean wlFlipped;
    private boolean wlRestored;
    private String wlOriginalDomain = "";
    private long wlFlippedAt;
    private final StringBuilder wlEvidence = new StringBuilder();
    private final StringBuilder dbBaseline = new StringBuilder();

    @Before(value = "@repro-s134-v2-company-g9", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134G9", OUT.resolve("_log"), Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_company_g9.md"));
        kit.prepare("s134-v2-company-g9 " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
        wlFlipped = false;
        wlRestored = false;
        supportBlocked = false;
    }

    @After(value = "@repro-s134-v2-company-g9", order = 50000)
    public void rollbackFinally() {
        try {
            cleanupRecipients();
        } catch (Throwable t) {
            kit.progress("@After alici temizligi HATASI: " + t);
        }
        try {
            if (wlFlipped && !wlRestored) {
                kit.progress("@After: WL domain geri aliniyor");
                restoreWl();
            }
        } catch (Throwable t) {
            kit.progress("@After WL GERI ALMA HATASI: " + t);
        }
        try {
            if (!rolledBack) {
                kit.progress("@After: NEW_SHELL geri alma calisiyor");
                doRollback();
            }
        } catch (Throwable t) {
            kit.progress("@After SHELL GERI ALMA HATASI: " + t);
        }
    }

    // ---------------------------------------------------------------- ortak

    private void st(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = String.valueOf(++seq);
        kit.noFinalShot = true;
        kit.progress("ADIM " + sid + " basladi: " + title);
        kit.runStep(sid, title, critical, body);
        kit.progress("ADIM " + sid + " bitti (" + kit.failures().size() + " FAIL)");
    }

    private void snap(String name) throws IOException {
        ReproKit.sleep(600);
        File src = ((TakesScreenshot) d()).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), OUT.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
        kit.note("Goruntu: " + name + ".png");
    }

    private static String res(String name) {
        try (InputStream in = ReproS134V2CompanyG9StepDefs.class.getResourceAsStream("/js/" + name)) {
            Assert.assertNotNull(in, "JS kaynagi yok: " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private String dump() {
        return String.valueOf(kit.js(res("s134g9_dlg.js")));
    }

    private void dom(String name, String text) {
        kit.writeText(OUT.resolve(name), text);
        kit.note("DOM metni: " + name);
    }

    private boolean dsnOpen() {
        return Boolean.TRUE.equals(kit.js(DSN + "return !!o;"));
    }

    private boolean waitDsn(boolean open, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (dsnOpen() == open) {
                return true;
            }
            ReproKit.sleep(400);
        }
        return dsnOpen() == open;
    }

    private int anyDialogs() {
        Object n = kit.js(ANY_DLG);
        return n instanceof Number ? ((Number) n).intValue() : 0;
    }

    private static java.util.Set<String> shellTokens(String v) {
        java.util.Set<String> r = new java.util.TreeSet<>();
        for (String t : (v == null ? "" : v).split(",")) {
            if (!t.trim().isEmpty()) {
                r.add(t.trim().toLowerCase(java.util.Locale.ROOT));
            }
        }
        return r;
    }

    private Object itemState(String opt) {
        return kit.js("var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){return fold(e.textContent)===t;});if(!it.length)return null;return it[0].hasAttribute('selected')||it[0].getAttribute('aria-selected')==='true';", opt);
    }

    private void doRollback() throws Exception {
        d().manage().window().setSize(new Dimension(1920, 1080));
        kit.note("Rollback oncesi DB degeri='" + shellDb() + "'");
        if (shellDb().equals(prevShellVal)) {
            rolledBack = true;
            return;
        }
        try {
            setShellCompany(false);
        } catch (Throwable t) {
            kit.progress("UI ile geri alma hatasi: " + t);
        }
        if (!shellDb().equals(prevShellVal)) {
            try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement("UPDATE appsettings SET value=? WHERE key='NEW_SHELL_USER_TYPES'")) {
                ps.setString(1, prevShellVal);
                kit.progress("UI sonrasi DB hala '" + shellDb() + "'; dogrudan DB yazimi ile '" + prevShellVal + "' geri yazildi (" + ps.executeUpdate() + " satir)");
            }
        }
        rolledBack = shellDb().equals(prevShellVal);
    }

    private boolean btn(String fold) {
        return kit.clickElementFromPolled(10, DSN + "if(!o)return null;var t=arguments[0];var b=Array.from(o.querySelectorAll('button,vaadin-button')).filter(vis).filter(function(x){return fold(x.textContent)===t&&!x.disabled&&!x.hasAttribute('disabled');})[0];return b||null;", fold);
    }

    private Object inputOf(int fieldIdx) {
        return kit.js(DSN + "if(!o)return null;var f=o.querySelectorAll('.dsn-field')[arguments[0]];if(!f)return null;var i=f.querySelector('input,textarea');if(i)i.scrollIntoView({block:'center'});return i||null;", fieldIdx);
    }

    private void fill(int fieldIdx, String value) {
        Object in = inputOf(fieldIdx);
        Assert.assertTrue(in instanceof WebElement, "Alan " + fieldIdx + " bulunamadi");
        setValue((WebElement) in, value);
    }

    private void pickTo() {
        Assert.assertTrue(kit.clickElementFromPolled(8, DSN + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(function(x){return fold(x.textContent)==='to';})[0];if(r)r.scrollIntoView({block:'center'});return r||null;"), "TO radyosu tiklanamadi");
        ReproKit.sleep(400);
    }

    private void clearForm() {
        fill(0, "");
        fill(1, "");
    }

    // ---------------------------------------------------------------- DB

    private List<Map<String, String>> recips(String like) {
        return kit.db("SELECT id,notificationkey,externalusername,externalemail,mailrecipienttype,mailstatus,pushstatus,webpushstatus,companyid,userid,externaluser FROM notificationuser WHERE companyid=" + COMPANY + " AND externaluser=true AND externalemail LIKE ? ORDER BY id", like);
    }

    private long extCount() {
        List<Map<String, String>> r = kit.db("SELECT count(*) AS c FROM notificationuser WHERE companyid=" + COMPANY + " AND externaluser=true");
        return Long.parseLong(r.get(0).get("c"));
    }

    private String allExt() {
        return String.valueOf(kit.db("SELECT id,notificationkey,externalusername,externalemail,mailrecipienttype FROM notificationuser WHERE companyid=" + COMPANY + " AND externaluser=true ORDER BY id"));
    }

    private String dbBlock(String title) {
        StringBuilder sb = new StringBuilder("=== " + title + " (" + ReproKit.now() + ") ===\n");
        sb.append("company ").append(COMPANY).append(" harici (externaluser=true) alici sayisi toplam=").append(extCount()).append('\n');
        sb.append("tum harici alicilar: ").append(allExt()).append('\n');
        sb.append("QA G9 kayitlari (externalemail LIKE 'qa.g9.%'): ").append(recips("qa.g9.%")).append('\n');
        if (!editKey.isEmpty()) {
            sb.append("secili bildirim anahtari=").append(editKey).append(" -> bu anahtardaki harici alicilar: ")
                    .append(kit.db("SELECT id,externalusername,externalemail,mailrecipienttype FROM notificationuser WHERE companyid=" + COMPANY + " AND externaluser=true AND notificationkey=? ORDER BY id", editKey)).append('\n');
        }
        return sb.toString();
    }

    private boolean pollRows(String email, int expected, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (recips(email).size() == expected) {
                return true;
            }
            ReproKit.sleep(1000);
        }
        return recips(email).size() == expected;
    }

    private void cleanupRecipients() throws Exception {
        try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement(
                "DELETE FROM notificationuser WHERE companyid=" + COMPANY + " AND externaluser=true AND externalemail LIKE 'qa.g9.%'")) {
            int n = ps.executeUpdate();
            if (n > 0) {
                kit.progress("@After/temizlik: " + n + " QA G9 alicisi DB'den silindi");
            }
        }
    }

    private void dbInsertFallback(String name, String email) throws Exception {
        try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement(
                "INSERT INTO notificationuser (notificationkey,companyid,mailrecipienttype,externalusername,externalemail,mailstatus,pushstatus,externaluser,webpushstatus) VALUES (?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, editKey);
            ps.setLong(2, COMPANY);
            ps.setString(3, "TO");
            ps.setString(4, name);
            ps.setString(5, email);
            ps.setString(6, "ALL");
            ps.setString(7, "NONE");
            ps.setBoolean(8, true);
            ps.setString(9, "NONE");
            kit.note("DB yedek ekleme (destek kullanicisi engeli): " + ps.executeUpdate() + " satir " + email);
        }
    }

    // ---------------------------------------------------------------- shell / firma

    @When("[S134G9] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL + company 57 harici alicilar + WL", true, () -> {
            prevShellVal = shellDb();
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
            cleanupRecipients();
            dbBaseline.append(dbBlock("ON DURUM (senaryo baslangici, QA temizligi sonrasi)"));
            kit.writeText(OUT.resolve("6319_db_onceki.txt"), dbBaseline.toString()
                    + "\nkullanici: " + kit.db("SELECT id,state,verified,companyid FROM appuser WHERE id=800") + "\n"
                    + "COMPANY hedefli bildirim sayisi (notification.targettype=COMPANY): " + kit.db("SELECT count(*) AS c FROM notification WHERE targettype='COMPANY'") + "\n");
            kit.dumpRows("whitelabelconfigs (on durum)", kit.db("SELECT id,domainurl,wlbuyername,ishelpbuttonvisible FROM whitelabelconfigs ORDER BY id"));
        });
    }

    @When("[S134G9] NEW_SHELL_USER_TYPES tedarikci tipi eklenir")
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
        java.util.Set<String> want = shellTokens(prevShellVal);
        if (on) {
            want.add("company");
        }
        kit.note("Hedef secim kumesi (on=" + on + "): " + want + " (DB onceki='" + prevShellVal + "')");
        for (String opt : new String[] {"admin", "company", "factoring", "buyer"}) {
            Object cur = itemState(opt);
            if (cur == null) {
                kit.clickElementFromPolled(6, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box);
                ReproKit.sleep(700);
                cur = itemState(opt);
            }
            if (cur == null) {
                continue;
            }
            if (Boolean.TRUE.equals(cur) != want.contains(opt)) {
                Assert.assertTrue(kit.clickElementFromPolled(10, "var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis).filter(function(e){return fold(e.textContent)===t;});return it.length?it[0]:null;", opt), opt + " secenegi tiklanamadi");
                ReproKit.sleep(700);
            }
        }
        kit.js("arguments[0].opened=false;", box);
        ReproKit.sleep(500);
        kit.note("Alan sonraki durum: " + kit.js(chipsJs, box));
        Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' yok");
        kit.note("Kaydet onay dialogu: " + confirmClick("evet"));
        kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        long end = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < end && !shellTokens(shellDb()).equals(want)) {
            ReproKit.sleep(1000);
        }
        kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
        kit.check("kurulum", "DB read-back NEW_SHELL_USER_TYPES (on=" + on + ")", shellTokens(shellDb()).equals(want), "deger='" + shellDb() + "' hedef=" + want);
    }

    private static final String[][] FIRMS = {{"def", "DEF Sa", "def saglik hizmetleri a.s."}};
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

    @When("[S134G9] {string} firmasina gecilir")
    public void firmaGec(String key) throws Exception {
        st("Firma gecisi: " + key, true, () -> switchFirm(key));
    }

    private void switchFirm(String key) throws Exception {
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
        final String chkJs = "var target=arguments[0];var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var cells=Array.from(dlg.querySelectorAll('vaadin-grid.check-table vaadin-grid-cell-content'));"
                + "var texts=cells.map(function(c){return (c.textContent||'').trim();}).filter(function(x){return x;}).slice(0,15).join(' ; ');"
                + "var idx=cells.findIndex(function(c){var r=(c.textContent||'');if(r.indexOf('münü seç')>=0)return false;var t=fold(r);return t.length>0&&t.indexOf(target)>=0;});"
                + "if(idx<1)return 'YOK: '+texts;var cb=cells[idx-1].querySelector('vaadin-checkbox,input[type=checkbox]');if(!cb)return 'cb yok';if(cb.checked!==true){cb.click();}return 'OK: '+(cells[idx].textContent||'').trim();";
        Object chk = null;
        for (int tr = 0; tr < 8; tr++) {
            chk = kit.js(chkJs, f[2]);
            if (String.valueOf(chk).startsWith("OK")) {
                break;
            }
            ReproKit.sleep(1500);
        }
        kit.note("Firma filtre secimi: " + chk);
        Assert.assertTrue(String.valueOf(chk).startsWith("OK"), "Firma filtrede bulunamadi: " + chk);
        waitIdle(10);
        kit.js("var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var b=Array.from(dlg.querySelectorAll('vaadin-button,button')).filter(function(x){return (x.textContent||'').trim()==='Tamam';})[0];if(b)b.click();return !!b;");
        waitIdle(15);
        ReproKit.sleep(2000);
        String rows = String.valueOf(kit.js(ROWS_JS));
        Object pick = kit.js("var rs=JSON.parse(arguments[0]);var best=-1;for(var i=0;i<rs.length;i++){if(!rs[i].git)continue;var t=fold(rs[i].cells.join(' | '));"
                + "if((t.indexOf('aktif')>=0||t.indexOf('active')>=0)&&t.indexOf('pasif')<0&&t.indexOf('passive')<0&&t.indexOf('inactive')<0){best=i;break;}}"
                + "if(best<0){for(var j=0;j<rs.length;j++){if(rs[j].git){best=j;break;}}}return best;", rows);
        int pi = pick instanceof Number ? ((Number) pick).intValue() : -1;
        kit.note("Kullanicilar satirlari: " + rows + " | secilen=" + pi);
        Assert.assertTrue(pi >= 0, "GIT'li satir yok");
        Assert.assertTrue(kit.clickElementFromPolled(10, CLICK_GIT_JS, pi), "GIT tiklanamadi");
        ReproKit.sleep(1000);
        kit.note("GIT onay dialogu: " + confirmClick("evet"));
        ReproKit.sleep(2500);
        waitIdle(30);
        boolean nw = waitFor("return !!document.querySelector('.dasein-sidebar')||!!document.querySelector('.dsn-navbar');", 30);
        curFirm = key;
        kit.note("Firma=" + key + " isNewShell=" + isNewShell());
        Assert.assertTrue(nw && isNewShell(), "Yeni kabuk gelmedi");
    }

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
                    + "return c.length>6;");
            if (Boolean.TRUE.equals(ok)) {
                return;
            }
            ReproKit.sleep(700);
        }
    }

    // ---------------------------------------------------------------- #6319 admin Dasein yolu

    private boolean jsClick(String selectors, String foldText) {
        return Boolean.TRUE.equals(kit.js("var t=arguments[1];var all=Array.from(document.querySelectorAll(arguments[0])).filter(function(e){return fold(e.textContent)===t;});if(!all.length)return false;"
                + "all.sort(function(a,b){return a.querySelectorAll('*').length-b.querySelectorAll('*').length;});all[0].click();return true;", selectors, foldText));
    }

    private void closeAnyDialogViaKapat() {
        for (int i = 0; i < 3 && anyDialogs() > 0; i++) {
            if (!kit.clickElementFrom("var ov=Array.from(document.querySelectorAll('vaadin-dialog-overlay,vaadin-confirm-dialog-overlay')).filter(vis);var o=ov.length?ov[ov.length-1]:null;if(!o)return null;"
                    + "return Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(b){var t=fold(b.textContent);return t==='kapat'||t==='iptal'||t==='vazgec'||t==='hayir';})[0]||null;")) {
                new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            }
            ReproKit.sleep(1200);
        }
    }

    @When("[S134G9] admin Dasein Task-6319 yolu denenir")
    public void adminDasein() throws Exception {
        st("Admin > Dasein UI > Task Test Kismi > Task-6319 (V2 ve Orijinal)", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            kit.note("Admin kabuk yeni mi=" + isNewShell() + " URL=" + d().getCurrentUrl());
            boolean a = jsClick("vaadin-button,button,a,vaadin-side-nav-item,span", "dasein ui");
            kit.note("'Dasein UI' tiklandi=" + a);
            if (!a) {
                snap("6319_01_admin_dasein_ui_yok");
                dom("6319_01_admin_dasein_ui_yok_dom.txt", "Admin oturumu (eski kabuk, isNewShell=false) gorunur butonlar/sekmeler: "
                        + kit.js("return Array.from(document.querySelectorAll('vaadin-button,button,a,vaadin-tab')).filter(vis).map(function(e){return (e.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x;}).join(' | ');")
                        + "\n'Dasein UI' metinli herhangi bir oge DOM'da yok (gizli olanlar dahil arandi).\n"
                        + "Kaynak: MainView.java:153 `private static final boolean DASEIN_UI_ENABLED = false;` (origin/vaadin-24); Dasein UI dugmesi yalniz true iken olusur (MainView.java:979-991), 'Task Test Kismi' menusu AdminDaseinUIMenuView'dadir.\n");
                kit.warn("6319", "Admin Dasein UI > Task Test Kismi yolu bu build'de yok (DASEIN_UI_ENABLED=false)", "DOM'da 'Dasein UI' dugmesi yok");
                return;
            }
            waitIdle(15);
            ReproKit.sleep(1500);
            boolean g = jsClick("span,div", "task test kismi");
            kit.note("'Task Test Kismi' grup basligi tiklandi=" + g);
            ReproKit.sleep(800);
            boolean t = jsClick("vaadin-button,button", "task-6319");
            kit.note("'Task-6319' tiklandi=" + t);
            Assert.assertTrue(t, "Task-6319 dugmesi yok");
            waitIdle(15);
            ReproKit.sleep(1500);
            String page = String.valueOf(kit.js("return (document.body.innerText||'').replace(/\\s+/g,' ').substring(0,1400);"));
            kit.note("Task-6319 sayfa metni: " + page);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(x){return fold(x.textContent)==='v2';})[0];return b||null;"), "V2 dugmesi tiklanamadi");
            boolean open = waitDsn(true, 15);
            ReproKit.sleep(1800);
            waitIdle(10);
            snap("6319_01_admin_task_v2");
            dom("6319_01_admin_task_v2_dom.txt", "YOL: Admin > Dasein UI > Task Test Kismi > Task-6319 > satir 'Alici bildirimi' > V2 (admin firmasiz oturum)\nsayfa metni: " + page + "\ndsn-dialog acildi=" + open + "\n\n" + dump());
            closeAnyDialogViaKapat();
            Assert.assertTrue(kit.clickElementFromPolled(10, "var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(x){return fold(x.textContent)==='orijinal';})[0];return b||null;"), "Orijinal dugmesi tiklanamadi");
            ReproKit.sleep(3000);
            waitIdle(10);
            snap("6319_01_admin_task_orijinal");
            dom("6319_01_admin_task_orijinal_dom.txt", "YOL: ayni sayfa > Orijinal\n\n" + dump());
            closeAnyDialogViaKapat();
        });
    }

    // ---------------------------------------------------------------- #6319 bildirimler / dialog

    private String openEdit() {
        if (!Boolean.TRUE.equals(kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];return !!g&&!!g.querySelector('vaadin-grid-cell-content vaadin-button');"))) {
            Assert.assertTrue(openMenu("bildirimler"), "Bildirimler menusu yok");
            ReproKit.sleep(2500);
            waitIdle(40);
            waitGridData(30);
        }
        Assert.assertTrue(kit.clickElementFromPolled(15, EDIT_BTN_JS), "DUZENLE butonu bulunamadi/tiklanamadi (pasif olabilir)");
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && anyDialogs() == 0) {
            ReproKit.sleep(400);
        }
        ReproKit.sleep(1800);
        waitIdle(10);
        return dsnOpen() ? "DSN" : (anyDialogs() > 0 ? "ESKI" : "YOK");
    }

    private void ensureEdit() {
        if (!dsnOpen()) {
            String r = openEdit();
            Assert.assertEquals(r, "DSN", "Bildirim penceresi Dasein (dsn-dialog) olarak acilmadi: " + r);
        }
    }

    @When("[S134G9] bildirimler ekranindan duzenle penceresi acilir")
    public void bildirimDuzenle() throws Exception {
        st("Yonetim Paneli > Bildirimler > DUZENLE (satir 0): pencere kabugu", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            String r = openEdit();
            editTitle = String.valueOf(kit.js(TITLE_JS));
            List<Map<String, String>> nk = kit.db("SELECT key,name FROM notification WHERE targettype='COMPANY' AND name=?", editTitle);
            editKey = nk.isEmpty() ? "" : nk.get(0).get("key");
            kit.note("DUZENLE sonucu=" + r + " baslik='" + editTitle + "' DB anahtar=" + editKey + " (eslesen=" + nk.size() + ")");
            kit.check("6319", "DUZENLE Dasein (dsn-dialog) pencere acti [yol: Bildirimler > DUZENLE]", "DSN".equals(r), "sonuc=" + r);
            Assert.assertFalse(editKey.isEmpty(), "Baslik DB'de bildirimle eslesmedi: " + editTitle);
            String state = String.valueOf(kit.js(EDIT_STATE_JS));
            snap("6319_02_bildirimler_duzenle_penceresi");
            dom("6319_02_bildirimler_duzenle_penceresi_dom.txt", "YOL: Yonetim Paneli > Bildirimler > ilk satir DUZENLE\nSonuc=" + r + " baslik='" + editTitle + "' bildirim anahtari=" + editKey
                    + "\nDialog acikken satirdaki DUZENLE durumu=" + state + "\nSupport kullanicisi: bu oturumda ekle/sil engellenirse asagidaki adimlarda yazilir\n\n" + dump());
            kit.writeText(OUT.resolve("6319_db_onceki.txt"), dbBaseline + "\n" + dbBlock("DIALOG ACILDIKTAN SONRA (bildirim anahtari belli)"));
        });
    }

    @When("[S134G9] bildirim accordion davranisi")
    public void accordion() throws Exception {
        st("Bildirim penceresi: iki accordion kapat/ac", false, () -> {
            ensureEdit();
            StringBuilder sb = new StringBuilder();
            sb.append("BASLANGIC: ").append(kit.js(ACC_STATE_JS)).append('\n');
            for (int idx = 0; idx < 2; idx++) {
                String ad = idx == 0 ? "tablo" : "form";
                Assert.assertTrue(kit.clickElementFromPolled(10, DSN + "if(!o)return null;var a=o.querySelectorAll('.dsn-accordion')[arguments[0]];var h=a?a.querySelector('.dsn-accordion__header'):null;if(h)h.scrollIntoView({block:'center'});return h||null;", idx), "Accordion " + idx + " basligi tiklanamadi");
                ReproKit.sleep(900);
                sb.append("ACC[").append(idx).append("] basliga tiklandi -> ").append(kit.js(ACC_STATE_JS)).append('\n');
                snap("6319_03_accordion_" + ad + "_kapali");
                Assert.assertTrue(kit.clickElementFromPolled(10, DSN + "if(!o)return null;var a=o.querySelectorAll('.dsn-accordion')[arguments[0]];var h=a?a.querySelector('.dsn-accordion__header'):null;return h||null;", idx), "Accordion " + idx + " yeniden tiklanamadi");
                ReproKit.sleep(900);
                sb.append("ACC[").append(idx).append("] tekrar tiklandi -> ").append(kit.js(ACC_STATE_JS)).append('\n');
            }
            dom("6319_03_accordion_dom.txt", sb.toString());
        });
    }

    @When("[S134G9] bildirim zorunlu alan ve gecersiz eposta uyarilari")
    public void uyarilar() throws Exception {
        st("Bildirim penceresi: bos Ekle + gecersiz e-posta uyarilari", false, () -> {
            ensureEdit();
            long before = extCount();
            StringBuilder sb = new StringBuilder("DB harici alici sayisi (onceki)=" + before + "\n\n");
            Assert.assertTrue(btn("ekle"), "Ekle butonu yok");
            ReproKit.sleep(1200);
            String t1 = kit.toasts();
            waitToastGone(10);
            snap("6319_04_bos_ekle");
            sb.append("=== 1) BOS ALANLARLA EKLE === toast='").append(t1).append("'\n").append(dump()).append("\n\n");
            fill(0, NAME1);
            fill(1, "gecersiz-eposta");
            pickTo();
            Assert.assertTrue(btn("ekle"), "Ekle butonu yok (2)");
            ReproKit.sleep(1200);
            String t2 = kit.toasts();
            waitToastGone(10);
            snap("6319_04_gecersiz_eposta");
            sb.append("=== 2) GECERSIZ E-POSTA ('gecersiz-eposta') + TO === toast='").append(t2).append("'\n").append(dump()).append("\n\n");
            long after = extCount();
            sb.append("DB harici alici sayisi (sonraki)=").append(after).append(" degismedi=").append(before == after).append('\n');
            kit.check("6319", "Gecersiz/bos Ekle DB'ye kayit yazmadi", before == after, before + " -> " + after);
            dom("6319_04_uyarilar_dom.txt", sb.toString());
            clearForm();
        });
    }

    private void waitToastGone(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end && !kit.toasts().isEmpty()) {
            ReproKit.sleep(400);
        }
        kit.note("Toast kayboldu (goruntu temiz durum)=" + kit.toasts().isEmpty());
    }

    private void addRecipient(String name, String mail) {
        fill(0, name);
        fill(1, mail);
        Object cur = kit.js(DSN + "if(!o)return null;var r=Array.from(o.querySelectorAll('vaadin-radio-button')).filter(function(x){return fold(x.textContent)==='to';})[0];return r?r.checked===true:null;");
        if (!Boolean.TRUE.equals(cur)) {
            pickTo();
        }
        Assert.assertTrue(btn("ekle"), "Ekle butonu yok");
    }

    @When("[S134G9] bildirim alicisi eklenir ve DB dogrulanir")
    public void ekle() throws Exception {
        st("Bildirim penceresi: 'QA G9 Test' ekle + DB dogrulama (+ ayni kaydi tekrar ekleme)", false, () -> {
            ensureEdit();
            long before = extCount();
            String dbOnce = dbBlock("EKLE ONCESI");
            addRecipient(NAME1, MAIL1);
            String toast = kit.pollToast("eklendi", 10);
            snap("6319_06_ekle_sonrasi");
            kit.note("Ekle toast: '" + toast + "'");
            boolean ok = pollRows(MAIL1, 1, 15);
            if (!ok && ReproKit.fold(toast + kit.toasts()).contains("destek")) {
                supportBlocked = true;
                kit.warn("6319", "Destek kullanicisi engeli: UI Ekle DB'ye yazmadi", toast);
                dbInsertFallback(NAME1, MAIL1);
                ok = pollRows(MAIL1, 1, 5);
            }
            String gridAfter = String.valueOf(kit.js(GRID_ROWS_JS));
            dom("6319_06_ekle_sonrasi_dom.txt", "toast='" + toast + "'\nsupportBlocked=" + supportBlocked + "\ntablo satirlari: " + gridAfter + "\n\n" + dump());
            String dbSonra = dbBlock("EKLE SONRASI");
            kit.writeText(OUT.resolve("6319_db_ekle_sonrasi.txt"), dbOnce + "\n" + dbSonra + "\nharici alici sayisi: " + before + " -> " + extCount() + "\nsatir kaniti: " + recips(MAIL1) + "\n");
            kit.check("6319", "DB'de yeni alici var (UI Ekle ile)", ok && !supportBlocked, "satir=" + recips(MAIL1));
            kit.check("6319", "Tabloda yeni alici gorundu", gridAfter.toLowerCase().contains(MAIL1), gridAfter);
            // ayni kaydi ikinci kez
            addRecipient(NAME1, MAIL1);
            ReproKit.sleep(1200);
            kit.note("Ayni kayit tekrar Ekle toast: '" + kit.toasts() + "' | DB satir sayisi=" + recips(MAIL1).size());
            kit.check("6319", "Mukerrer Ekle ikinci satir yazmadi", recips(MAIL1).size() == 1, "satir=" + recips(MAIL1).size());
            // ikinci (siralama icin) alici
            clearForm();
            addRecipient(NAME2, MAIL2);
            kit.pollToast("eklendi", 10);
            boolean ok2 = pollRows(MAIL2, 1, 15);
            if (!ok2 && supportBlocked) {
                dbInsertFallback(NAME2, MAIL2);
                ok2 = pollRows(MAIL2, 1, 5);
            }
            kit.note("Siralama yardimci alicisi DB'de=" + ok2);
        });
    }

    @When("[S134G9] bildirim tablo siralama")
    public void siralama() throws Exception {
        st("Bildirim penceresi: Adi kolon siralamasi (artan/azalan)", false, () -> {
            if (dsnOpen()) {
                closeAnyDialogViaKapat();
                waitDsn(false, 8);
            }
            ensureEdit();
            StringBuilder sb = new StringBuilder();
            String init = String.valueOf(kit.js(GRID_ROWS_JS));
            sb.append("BASLANGIC satirlar: ").append(init).append('\n');
            final String sorterJs = DSN + "if(!o)return null;var s=Array.from(o.querySelectorAll('vaadin-grid-sorter')).filter(vis).filter(function(x){return fold(x.textContent).indexOf('adi')===0;})[0];if(s)s.scrollIntoView({block:'center'});return s||null;";
            final String dirJs = DSN + "if(!o)return '';var s=Array.from(o.querySelectorAll('vaadin-grid-sorter')).filter(vis).filter(function(x){return fold(x.textContent).indexOf('adi')===0;})[0];return s?(s.direction||'yok'):'siralayici yok';";
            Assert.assertTrue(kit.clickElementFromPolled(10, sorterJs), "Adi siralayicisi yok/tiklanamadi");
            ReproKit.sleep(1500);
            String asc = String.valueOf(kit.js(GRID_ROWS_JS));
            sb.append("1. TIK yon=").append(kit.js(dirJs)).append(" satirlar: ").append(asc).append('\n');
            snap("6319_05_siralama_artan");
            Assert.assertTrue(kit.clickElementFromPolled(10, sorterJs), "Adi siralayicisi (2) tiklanamadi");
            ReproKit.sleep(1500);
            String desc = String.valueOf(kit.js(GRID_ROWS_JS));
            sb.append("2. TIK yon=").append(kit.js(dirJs)).append(" satirlar: ").append(desc).append('\n');
            snap("6319_05_siralama_azalan");
            kit.clickElementFromPolled(10, sorterJs);
            ReproKit.sleep(1200);
            sb.append("3. TIK yon=").append(kit.js(dirJs)).append(" satirlar: ").append(kit.js(GRID_ROWS_JS)).append('\n');
            dom("6319_05_siralama_dom.txt", sb.toString());
            int iS = asc.indexOf(NAME2);
            int iT = asc.indexOf(NAME1);
            kit.check("6319", "Artan siralamada '" + NAME2 + "' '" + NAME1 + "' oncesinde", iS >= 0 && iT >= 0 && iS < iT, asc);
            int dS = desc.indexOf(NAME2);
            int dT = desc.indexOf(NAME1);
            kit.check("6319", "Azalan siralamada '" + NAME1 + "' '" + NAME2 + "' oncesinde", dS >= 0 && dT >= 0 && dT < dS, desc);
        });
    }

    private void deleteViaUi(String name, String mail, boolean shotConfirm) throws Exception {
        final String delJs = DSN + "if(!o)return null;var g=o.querySelector('vaadin-grid');if(!g)return null;var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
                + "for(var r of rows){var cs=Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;});var txt=cs.map(function(c){return c?(c.textContent||''):'';}).join(' ');"
                + "if(txt.indexOf(arguments[0])>=0&&cs[0]){var b=cs[0].querySelector('button,vaadin-button');if(b){b.scrollIntoView({block:'center'});return b;}}}return null;";
        Assert.assertTrue(kit.clickElementFromPolled(10, delJs, mail), "Sil ikonu bulunamadi: " + mail);
        long end = System.currentTimeMillis() + 10000;
        String ct = "";
        while (System.currentTimeMillis() < end && !ReproKit.fold(ct).contains("emin")) {
            ct = overlayText();
            ReproKit.sleep(400);
        }
        kit.note("Silme onay metni: '" + ct + "'");
        if (shotConfirm) {
            snap("6319_06_silme_onayi");
            dom("6319_06_silme_onayi_dom.txt", "Silme onay penceresi metni: " + ct + "\nbutonlar: " + kit.js(OV + "return o?Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).map(function(b){return '['+b.textContent.trim()+'] class='+b.className+' bg='+getComputedStyle(b).backgroundColor;}).join(' '):'';"));
        }
        kit.note("Onay 'Evet' tiklandi: " + confirmClick("evet").length());
        String toast = kit.pollToast("silindi", 10);
        kit.note("Sil toast: '" + toast + "'");
        boolean gone = pollRows(mail, 0, 12);
        if (!gone) {
            if (ReproKit.fold(toast + kit.toasts()).contains("destek")) {
                supportBlocked = true;
                kit.warn("6319", "Destek kullanicisi engeli: UI Sil DB'den silmedi", toast);
            }
        }
    }

    @When("[S134G9] bildirim alicilari silinir ve DB dogrulanir")
    public void sil() throws Exception {
        st("Bildirim penceresi: kirmizi cop kutusu ile sil + DB dogrulama", false, () -> {
            ensureEdit();
            String before = dbBlock("SIL ONCESI");
            deleteViaUi(NAME2, MAIL2, true);
            ReproKit.sleep(600);
            String mid = String.valueOf(kit.js(GRID_ROWS_JS));
            kit.note("1. silme sonrasi tablo: " + mid);
            deleteViaUi(NAME1, MAIL1, false);
            ReproKit.sleep(800);
            snap("6319_06_silme_sonrasi");
            String after = String.valueOf(kit.js(GRID_ROWS_JS));
            dom("6319_06_silme_sonrasi_dom.txt", "1. silme sonrasi tablo: " + mid + "\n2. silme sonrasi tablo: " + after + "\nsupportBlocked=" + supportBlocked + "\n\n" + dump());
            long left = recips("qa.g9.%").size();
            kit.writeText(OUT.resolve("6319_db_sil_sonrasi.txt"), before + "\n" + dbBlock("SIL SONRASI") + "\nQA G9 kalan satir=" + left + " (beklenen 0)\n");
            if (left > 0) {
                cleanupRecipients();
                kit.warn("6319", "UI silme tum QA kayitlarini silmedi; DB temizligi yapildi", "kalan=" + left);
            }
            kit.check("6319", "UI silme ile QA alicilari DB'den kalkti", left == 0 && !supportBlocked, "kalan=" + left + " support=" + supportBlocked);
        });
    }

    private void halfFill(String suffix) {
        fill(0, "QA G9 Yarim " + suffix);
        fill(1, "qa.g9.yarim." + suffix.toLowerCase() + "@faturalab.com");
    }

    @When("[S134G9] bildirim vazgec kapat X ESC davranisi")
    public void vazgec() throws Exception {
        st("Bildirim penceresi: yarim form + Kapat / X / ESC (kayit olusmamali) ve DUZENLE aktiflik", false, () -> {
            flipWl();
            StringBuilder sb = new StringBuilder();
            String[] modes = {"kapat", "x", "esc"};
            for (int m = 0; m < modes.length; m++) {
                String mode = modes[m];
                ensureEdit();
                halfFill(mode.toUpperCase());
                String stOpen = String.valueOf(kit.js(EDIT_STATE_JS));
                String vals = String.valueOf(kit.js(DSN + "return o?Array.from(o.querySelectorAll('.dsn-field input')).filter(function(i){return i.type!=='radio';}).map(function(i){return i.value;}).join(' | '):'';"));
                if (m == 0) {
                    snap("6319_07_yarim_form");
                }
                boolean acted;
                if ("kapat".equals(mode)) {
                    acted = btn("kapat");
                } else if ("x".equals(mode)) {
                    acted = kit.clickElementFromPolled(8, DSN + "if(!o)return null;var c=o.querySelector('.dsn-dialog__close-icon');if(!c)return null;return c.querySelector('button,vaadin-button')||c;");
                } else {
                    new Actions(d()).sendKeys(Keys.ESCAPE).perform();
                    acted = true;
                }
                boolean closed = waitDsn(false, 8);
                ReproKit.sleep(900);
                String stAfter = String.valueOf(kit.js(EDIT_STATE_JS));
                boolean noRow = recips("qa.g9.yarim.%").isEmpty();
                sb.append("--- ").append(mode.toUpperCase()).append(" ---\nacik dialogta DUZENLE=").append(stOpen).append(" | form degerleri='").append(vals).append("' | eylem yapildi=").append(acted)
                        .append(" | dialog kapandi=").append(closed).append(" | kapaninca DUZENLE=").append(stAfter).append(" | DB'de qa.g9.yarim.* yok=").append(noRow).append('\n');
                if (m == 0) {
                    snap("6319_07_kapat_sonrasi");
                }
                if (!closed) {
                    closeAnyDialogViaKapat();
                    waitDsn(false, 8);
                }
                kit.check("6319", "Vazgec (" + mode + ") kayit olusturmadi", noRow, "DB yarim=" + recips("qa.g9.yarim.%").size());
            }
            dom("6319_07_vazgec_dom.txt", sb.toString());
            kit.writeText(OUT.resolve("6319_db_vazgec.txt"), dbBlock("VAZGEC / KAPAT / X / ESC SONRASI") + "\nqa.g9.yarim.% satir sayisi=" + recips("qa.g9.yarim.%").size() + " (beklenen 0)\n\n" + sb);
        });
    }

    // ---------------------------------------------------------------- white label

    private String wlRow() {
        return String.valueOf(kit.db("SELECT id,domainurl,wlbuyername,ishelpbuttonvisible FROM whitelabelconfigs WHERE id=1"));
    }

    private void flipWl() throws Exception {
        if (wlFlipped) {
            return;
        }
        List<Map<String, String>> r = kit.db("SELECT domainurl FROM whitelabelconfigs WHERE id=1");
        wlOriginalDomain = r.get(0).get("domainurl");
        wlEvidence.append("ONCE: ").append(wlRow()).append('\n');
        try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement("UPDATE whitelabelconfigs SET domainurl=? WHERE id=1 AND domainurl=?")) {
            ps.setString(1, WL_DOMAIN_SEEN_BY_TOMCAT);
            ps.setString(2, wlOriginalDomain);
            int n = ps.executeUpdate();
            wlFlipped = n == 1;
            wlFlippedAt = System.currentTimeMillis();
            kit.note("WL domainurl gecici degistirildi (" + n + " satir): '" + wlOriginalDomain + "' -> '" + WL_DOMAIN_SEEN_BY_TOMCAT + "'");
        }
        wlEvidence.append("GECICI: ").append(wlRow()).append(" (neden: dev.faturalab.com trafigini Tomcat '").append(WL_DOMAIN_SEEN_BY_TOMCAT).append("' gorur; WL esleme domainurl ile birebir, ~60 sn onbellek)\n");
        kit.writeText(OUT.resolve("6320_wl_domain_db.txt"), wlEvidence.toString());
    }

    private void restoreWl() throws Exception {
        try (java.sql.Connection c = wconn(); java.sql.PreparedStatement ps = c.prepareStatement("UPDATE whitelabelconfigs SET domainurl=? WHERE id=1")) {
            ps.setString(1, wlOriginalDomain);
            int n = ps.executeUpdate();
            wlRestored = n == 1 && wlOriginalDomain.equals(kit.db("SELECT domainurl FROM whitelabelconfigs WHERE id=1").get(0).get("domainurl"));
            wlEvidence.append("GERI ALINDI (").append(ReproKit.now()).append("): ").append(wlRow()).append(" geri alma tamam=").append(wlRestored).append('\n');
            kit.writeText(OUT.resolve("6320_wl_domain_db.txt"), wlEvidence.toString());
        }
    }

    private boolean hasDestek() {
        return kit.js(NAVBAR_BTN_JS) instanceof WebElement;
    }

    private boolean openFaq(boolean firstTime) throws Exception {
        Assert.assertTrue(kit.clickElementFromPolled(15, NAVBAR_BTN_JS), "Navbar 'Destek' dugmesi tiklanamadi");
        ReproKit.sleep(1200);
        if (firstTime) {
            snap("6320_01_destek_menusu");
            dom("6320_01_destek_menusu_dom.txt", String.valueOf(kit.js(MENU_DOM_JS)));
        }
        Assert.assertTrue(kit.clickElementFromPolled(10, SSS_ITEM_JS), "'S.S.S.' ogesi tiklanamadi");
        boolean open = waitDsn(true, 15);
        ReproKit.sleep(1800);
        waitIdle(10);
        return open;
    }

    @When("[S134G9] white label destek menusu acilir")
    public void wlDestek() throws Exception {
        st("White label: islemdekiler > Destek > S.S.S.", false, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            Assert.assertTrue(wlFlipped, "WL domain gecici degistirilemedi (vazgec adimi flip yapmamis)");
            long wait = wlFlippedAt + WL_TTL_MS - System.currentTimeMillis();
            if (wait > 0) {
                kit.note("WL onbellegi icin bekleniyor ms=" + wait);
                ReproKit.sleep(wait);
            }
            if (dsnOpen()) {
                closeAnyDialogViaKapat();
            }
            boolean found = false;
            for (int attempt = 0; attempt < 3 && !found; attempt++) {
                d().navigate().refresh();
                ReproKit.sleep(3500);
                waitIdle(30);
                if (Boolean.TRUE.equals(kit.js("return fold(document.body.innerText).indexOf('beni hatirla')>=0;"))) {
                    kit.note("Yenilemede oturum dustu; firma yeniden secilecek");
                    switchFirm("def");
                }
                Assert.assertTrue(openMenu("islemdekiler"), "Sidebar'da 'islemdekiler' yok");
                ReproKit.sleep(2500);
                waitIdle(40);
                waitGridData(20);
                found = hasDestek();
                kit.note("Deneme " + attempt + ": Destek dugmesi var=" + found + " | document.title='" + kit.js("return document.title;") + "' | baslik=" + kit.js("var t=document.querySelector('.dsn-navbar__title');return t?t.textContent.trim():'';"));
                if (!found) {
                    ReproKit.sleep(30000);
                }
            }
            if (!found) {
                kit.writeText(OUT.resolve("6320_destek_yok_kanit_dom.txt"), "Destek dugmesi gorunmedi.\nWL satiri: " + wlRow() + "\ndocument.title=" + kit.js("return document.title;") + "\n" + kit.js(MENU_DOM_JS));
            }
            Assert.assertTrue(found, "Destek dugmesi WL acikken bile gorunmedi");
            Assert.assertTrue(openFaq(true), "S.S.S. dialogu (dsn-dialog) acilmadi");
        });
    }

    @When("[S134G9] SSS dialog kaniti")
    public void sssKaniti() throws Exception {
        st("S.S.S. dialog: kabuk, 24 panel, kaydirma, accordion, arama", false, () -> {
            if (!dsnOpen()) {
                Assert.assertTrue(openFaq(false), "S.S.S. dialogu acilmadi");
            }
            snap("6320_02_sss_dialog");
            String d0 = dump();
            dom("6320_02_sss_dialog_dom.txt", d0);
            Object n = kit.js(DSN + "return o?o.querySelectorAll('.dsn-accordion').length:-1;");
            Object nOpen = kit.js(DSN + "return o?o.querySelectorAll('.dsn-accordion.dsn-accordion--open').length:-1;");
            kit.note("Panel sayisi=" + n + " baslangicta acik=" + nOpen);
            kit.check("6320", "24 soru-cevap paneli", n instanceof Number && ((Number) n).intValue() == 24, "panel=" + n);
            kit.check("6320", "Paneller baslangicta acik", n instanceof Number && n.equals(nOpen), "acik=" + nOpen + "/" + n);
            // kaydirma
            String sc1 = String.valueOf(kit.js(DSN + "var b=o.querySelector('.dsn-dialog__body');var f=o.querySelector('.dsn-dialog__footer');var c=o.querySelector('.dsn-dialog__card');"
                    + "var before=b.scrollTop;b.scrollTop=b.scrollHeight;var kb=Array.from(o.querySelectorAll('button,vaadin-button')).filter(vis).filter(function(x){return fold(x.textContent)==='kapat';})[0];"
                    + "return 'govde scrollH='+b.scrollHeight+' clientH='+b.clientHeight+' scrollTop(once)='+before+' scrollTop(sonra)='+b.scrollTop+' kart='+Math.round(c.getBoundingClientRect().height)+'px/viewport='+innerHeight+'px kapat butonu gorunur='+(kb?(kb.getBoundingClientRect().bottom<=innerHeight&&kb.getBoundingClientRect().top>=0):false)+' kapat konumu='+(kb?Math.round(kb.getBoundingClientRect().top)+'-'+Math.round(kb.getBoundingClientRect().bottom):'-');"));
            ReproKit.sleep(800);
            snap("6320_03_kaydirma_sonu");
            kit.note("Kaydirma: " + sc1);
            kit.js(DSN + "var b=o.querySelector('.dsn-dialog__body');b.scrollTop=0;return 1;");
            ReproKit.sleep(600);
            // accordion
            StringBuilder sb = new StringBuilder("KAYDIRMA: " + sc1 + "\n");
            sb.append("BASLANGIC: ").append(kit.js(ACC_STATE_JS)).append('\n');
            final String hdr = DSN + "if(!o)return null;var a=o.querySelectorAll('.dsn-accordion')[arguments[0]];var h=a?a.querySelector('.dsn-accordion__header'):null;if(h)h.scrollIntoView({block:'center'});return h||null;";
            Assert.assertTrue(kit.clickElementFromPolled(10, hdr, 0), "Ilk panel basligi tiklanamadi");
            ReproKit.sleep(900);
            sb.append("1. panele tiklandi -> ").append(kit.js(ACC_STATE_JS)).append('\n');
            kit.js(DSN + "o.querySelector('.dsn-dialog__body').scrollTop=0;return 1;");
            snap("6320_04_ilk_panel_kapali");
            Assert.assertTrue(kit.clickElementFromPolled(10, hdr, 0), "Ilk panel yeniden tiklanamadi");
            ReproKit.sleep(900);
            sb.append("1. panele tekrar tiklandi -> ").append(kit.js(ACC_STATE_JS)).append('\n');
            for (int i = 1; i <= 4; i++) {
                Assert.assertTrue(kit.clickElementFromPolled(10, hdr, i), "Panel " + i + " tiklanamadi");
                ReproKit.sleep(500);
            }
            sb.append("2.-5. paneller kapatildi -> ").append(kit.js(ACC_STATE_JS)).append('\n');
            kit.js(DSN + "o.querySelector('.dsn-dialog__body').scrollTop=0;return 1;");
            snap("6320_04_birkac_panel_kapali");
            dom("6320_04_accordion_dom.txt", sb.toString());
            kit.check("6320", "Ilk panel tiklayinca kapandi ve tekrar acildi", sb.toString().contains("acik=23/24") && sb.toString().contains("tekrar tiklandi -> acik=24/24"), sb.toString());
        });
    }

    @When("[S134G9] SSS kapatma yollari")
    public void sssKapat() throws Exception {
        st("S.S.S. dialog: Kapat / X / ESC", false, () -> {
            StringBuilder sb = new StringBuilder();
            String[] modes = {"kapat", "x", "esc"};
            for (int m = 0; m < modes.length; m++) {
                String mode = modes[m];
                if (!dsnOpen()) {
                    Assert.assertTrue(openFaq(false), "S.S.S. dialogu yeniden acilamadi (" + mode + ")");
                }
                boolean acted;
                if ("kapat".equals(mode)) {
                    acted = btn("kapat");
                } else if ("x".equals(mode)) {
                    acted = kit.clickElementFromPolled(8, DSN + "if(!o)return null;var c=o.querySelector('.dsn-dialog__close-icon');if(!c)return null;return c.querySelector('button,vaadin-button')||c;");
                } else {
                    new Actions(d()).sendKeys(Keys.ESCAPE).perform();
                    acted = true;
                }
                boolean closed = waitDsn(false, 8);
                ReproKit.sleep(700);
                sb.append(mode.toUpperCase()).append(": eylem yapildi=").append(acted).append(" | dialog kapandi=").append(closed).append(" | kalan dialog sayisi=").append(anyDialogs()).append('\n');
                if (!closed) {
                    closeAnyDialogViaKapat();
                }
            }
            dom("6320_05_kapatma_dom.txt", sb.toString());
            kit.check("6320", "Kapat/X/ESC ile kapanma", !sb.toString().contains("kapandi=false"), sb.toString());
        });
    }

    @When("[S134G9] white label domain geri alinir")
    public void wlGeriAl() throws Exception {
        st("GERI AL: whitelabelconfigs(id=1).domainurl", true, () -> {
            if (wlFlipped && !wlRestored) {
                restoreWl();
            }
            kit.check("kurulum", "WL domainurl geri alindi", !wlFlipped || wlRestored, wlRow());
        });
    }

    @When("[S134G9] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES onceki degere", true, () -> {
            String beforeRb = shellDb();
            doRollback();
            kit.check("kurulum", "Geri alma DB onceki deger", shellDb().equals(prevShellVal), "deger='" + shellDb() + "'");
            kit.writeText(OUT.resolve("6320_geri_alma_dom.txt"), "NEW_SHELL_USER_TYPES onceki='" + prevShellVal + "' geri alma oncesi='" + beforeRb + "' geri alma sonrasi='" + shellDb() + "'\n"
                    + "WL satiri: " + wlRow() + "\nQA G9 kalan alici=" + recips("qa.g9.%").size() + " harici alici toplam=" + extCount() + "\n");
        });
    }

    @Then("[S134G9] DB read-back ve degerlendirme")
    public void degerlendir() throws Exception {
        cleanupRecipients();
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB='" + shellDb() + "'");
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertEquals(shellDb(), prevShellVal, "NEW_SHELL_USER_TYPES geri alinmadi: " + shellDb());
        Assert.assertTrue(recips("qa.g9.%").isEmpty(), "QA G9 alicilari DB'de kaldi");
        Assert.assertTrue(!wlFlipped || wlRestored, "WL domainurl geri alinmadi");
        Assert.assertTrue(failed.isEmpty(), "FAIL kontroller:\n - " + String.join("\n - ", failed));
    }
}
