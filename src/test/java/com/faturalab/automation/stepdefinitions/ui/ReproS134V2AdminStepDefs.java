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
import org.testng.Assert;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Sprint 134 QA: Admin Raporlar sekmelerinin yeni kabuk (MainViewV2) ekran goruntuleri + DOM kaniti.
 * Tek seferlik; NEW_SHELL_USER_TYPES gecici ADMIN yapilir ve @After ile MUTLAKA bosa dondurulur.
 * Parola kanita yazilmaz.
 */
public class ReproS134V2AdminStepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134_v2", System.getProperty("s134.grup", "grup1"));
    private static final String[][] TABS = {
        {"teklif talepleri", "6166_teklif_talepleri"},
        {"fatura raporlama", "6167_fatura_raporlama"},
        {"fatura gecmisi", "6168_fatura_gecmisi"},
        {"ihaleler", "6181_ihaleler"},
        {"tahsilat islemleri", "6182_tahsilat_islemleri"}};

    private static final String JS_DOM = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "function A(e){return '<'+e.localName+' theme=\"'+(e.getAttribute('theme')||'')+'\" class=\"'+(e.getAttribute('class')||'')+'\">'+T(e).substring(0,60);}"
            + "var o={};var n=document.querySelector('.dsn-navbar');"
            + "o.navbarTitle=n&&n.querySelector('.dsn-navbar__title')?T(n.querySelector('.dsn-navbar__title')):'';"
            + "o.navbarText=n?T(n).substring(0,600):'';"
            + "o.tabs=n?Array.from(n.querySelectorAll('.dsn-tabbar__item')).filter(vis).map(function(e){return T(e)+(e.classList.contains('dsn-tabbar__item--selected')?'(SECILI)':'');}):[];"
            + "var cr=n?n.querySelector('.dsn-navbar__cards-row'):null;"
            + "o.summaryCards=cr?Array.from(cr.children).filter(vis).map(function(e){return T(e);}):[];"
            + "o.summaryCardsClasses=cr?Array.from(cr.querySelectorAll('[class]')).filter(vis).slice(0,12).map(function(e){return e.localName+'.'+e.className+' => '+T(e).substring(0,50);}):[];"
            + "o.navbarButtons=n?Array.from(n.querySelectorAll('vaadin-button,button,.dsn-navbar-pill-btn')).filter(vis).map(A):[];"
            + "o.searchRowButtons=n?Array.from(n.querySelectorAll('.dsn-navbar__search-row *')).filter(vis).filter(function(e){return /button|btn/i.test(e.localName+e.className);}).map(A):[];"
            + "o.fields=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-combo-box,vaadin-select,vaadin-date-picker,vaadin-multi-select-combo-box,vaadin-big-decimal-field,vaadin-number-field')).filter(vis).filter(function(e){return !e.closest('vaadin-grid');})"
            + ".map(function(e){return e.localName+' label=\"'+(e.label||'')+'\" placeholder=\"'+(e.placeholder||'')+'\"';});"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "o.gridCount=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length;"
            + "if(g){"
            + "o.gridHeaders=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,16).map(T).filter(function(x){return x.length;});"
            + "o.gridSize=g.size!==undefined?g.size:null;o.gridPageSize=g.pageSize;"
            + "o.gridButtons=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).slice(0,6).map(A);"
            + "o.firstRowsText=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,40).map(T).filter(function(x){return x.length;}).join(' | ').substring(0,700);}"
            + "o.pagination=Array.from(document.querySelectorAll('[class*=\"paginat\"],[class*=\"pager\"],[class*=\"paging\"],vaadin-pagination')).filter(vis).slice(0,6).map(function(e){return e.localName+'.'+(e.className||'')+' => '+T(e).substring(0,150);});"
            + "var pt=document.body.innerText.match(/(Sayfa[^\\n]{0,40})|(Toplam[^\\n]{0,40})|(\\d+\\s*-\\s*\\d+\\s*\\/\\s*\\d+[^\\n]{0,30})/gi);o.paginationTextMatches=pt?pt.slice(0,6):[];"
            + "o.allVisibleButtons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('.dasein-sidebar');}).slice(0,40).map(A);"
            + "o.bodyText=(document.body.innerText||'').replace(/\\s+/g,' ').substring(0,3000);"
            + "return JSON.stringify(o,null,1);";

    private boolean rolledBack;
    private String prevShellVal = "";

    @Before(value = "@repro-s134-v2-admin", order = 0)
    public void prepareS134(Scenario sc) throws IOException {
        kit = new ReproKit("S134",
                OUT.resolve("_log"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_v2_admin.md"));
        kit.prepare("s134-v2-admin " + sc.getName(), false);
        Files.createDirectories(OUT);
        seq = 0;
        rolledBack = false;
    }

    @After(value = "@repro-s134-v2-admin", order = 50000)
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
        if (!shellDb().toUpperCase().contains("ADMIN")) {
            rolledBack = true;
            return;
        }
        setShell(prevShellVal);
        rolledBack = !shellDb().toUpperCase().contains("ADMIN");
    }

    @When("[S134] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum: NEW_SHELL_USER_TYPES okunur", true, () -> {
            prevShellVal = System.getProperty("s134.prevShell", shellDb());
            kit.dumpRows("appsettings (on durum)", kit.db("SELECT key,value,changedon FROM appsettings WHERE key IN ('NEW_SHELL_USER_TYPES','NEW_UI_ENABLED') ORDER BY key"));
            kit.note("NEW_SHELL_USER_TYPES onceki deger='" + prevShellVal + "'");
        });
    }

    @When("[S134] NEW_SHELL_USER_TYPES {string} yapilir")
    public void shell(String want) throws Exception {
        st("Web Ayarlari: NEW_SHELL_USER_TYPES='" + want + "'", true, () -> {
            rolledBack = false;
            setShell(want);
        });
    }

    @When("[S134] admin giris yapar ve yeni kabuk dogrulanir")
    public void giris() throws Exception {
        st("Admin giris + yeni kabuk dogrulama", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            RoleSessionManager.clearSession(RoleSessionManager.Role.ADMIN);
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2500);
            waitIdle(20);
            boolean nw = isNewShell();
            kit.note("isNewShell=" + nw);
            Assert.assertTrue(nw, "Yeni kabuk (Dasein sidebar+navbar) gelmedi");
        });
    }

    private boolean clickTab(String tab) {
        return kit.clickElementFromPolled(15, "var t=arguments[0];var all=Array.from(document.querySelectorAll('.dsn-tabbar__item,vaadin-button,vaadin-tab')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&!e.closest('.dasein-sidebar');});if(!all.length)return null;all[0].scrollIntoView({block:'nearest',inline:'center'});return all[0];", tab);
    }

    private void waitGridData(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            Object ok = kit.js("var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return false;"
                    + "var c=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(x){return (x.innerText||'').trim();}).filter(function(x){return x.length;});"
                    + "return c.length>12||fold(document.body.innerText).indexOf('kayit bulunamadi')>=0;");
            if (Boolean.TRUE.equals(ok)) {
                return;
            }
            ReproKit.sleep(700);
        }
    }

    @When("[S134] Raporlar acilir ve her sekme icin ekran goruntusu ve DOM kaniti alinir")
    public void raporlar() throws Exception {
        st("Raporlar acilir", true, () -> Assert.assertTrue(openRaporlarNew(), "Raporlar acilamadi (sidebar)"));
        // -Ds134.only=<task_id>: yalniz o sekme; mevcut ekran goruntusu/DOM ezilmez, sadece GOZAT dialogu kontrol edilir
        final String only = System.getProperty("s134.only", "").trim();
        for (String[] t : TABS) {
            if (!only.isEmpty() && !t[1].startsWith(only)) {
                continue;
            }
            st("Sekme: " + t[0], false, () -> {
                d().manage().window().setSize(new Dimension(1920, 1080));
                Assert.assertTrue(clickTab(t[0]), "Sekme tiklanamadi: " + t[0]);
                ReproKit.sleep(2000);
                waitIdle(40);
                waitGridData(30);
                ReproKit.sleep(800);
                String id = t[1].substring(0, 4);
                if (only.isEmpty()) {
                    snap(t[1]);
                    String dom = String.valueOf(kit.js(JS_DOM));
                    kit.writeText(OUT.resolve(id + "_dom.txt"), "SEKME=" + t[0] + System.lineSeparator() + "URL=" + d().getCurrentUrl() + System.lineSeparator() + dom);
                    kit.note("DOM[" + t[0] + "] yazildi: " + id + "_dom.txt");
                }
                if (id.equals("6166") || !only.isEmpty()) {
                    gozatDialog(id);
                }
            });
        }
    }

    /** #6165 GUNLUK ISLEMLER: kolon basliklari (filtre ikonu/aktif gostergesi) + satir butonlari. */
    private static final String JS_HDR = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];var o={};if(!g)return '{}';"
            + "var cs=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis);"
            + "var n=Math.min(cs.length,24);o.headers=[];"
            + "for(var i=0;i<n;i++){var c=cs[i];if(!T(c)&&!c.querySelector('*'))continue;"
            + "o.headers.push({text:T(c),w:Math.round(c.getBoundingClientRect().width),h:Math.round(c.getBoundingClientRect().height),"
            + "icon:!!c.querySelector('svg,vaadin-icon,iron-icon,[class*=filter],[class*=funnel]'),cls:(c.className||'')+'|'+Array.from(c.querySelectorAll('[class]')).slice(0,4).map(function(x){return x.className;}).join(','),"
            + "html:c.innerHTML.substring(0,260)});}"
            + "o.rowButtons=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).map(function(e){var r=e.getBoundingClientRect();"
            + "return e.localName+' theme=\"'+(e.getAttribute('theme')||'')+'\" class=\"'+(e.getAttribute('class')||'')+'\" '+T(e)+' bg='+getComputedStyle(e).backgroundColor+' '+Math.round(r.width)+'x'+Math.round(r.height);});"
            + "o.searchFields=Array.from(document.querySelectorAll('vaadin-text-field')).filter(vis).filter(function(e){return !e.closest('vaadin-grid');}).map(function(e){return (e.placeholder||'')+'|label='+(e.label||'')+'|invalid='+e.invalid+'|w='+Math.round(e.getBoundingClientRect().width);});"
            + "o.searchButtons=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return !e.closest('vaadin-grid')&&!e.closest('.dasein-sidebar');}).map(function(e){return e.localName+' theme=\"'+(e.getAttribute('theme')||'')+'\" '+T(e)+' bg='+getComputedStyle(e).backgroundColor;}).slice(0,15);"
            + "return JSON.stringify(o,null,1);";
    private static final String HDR_CLICK_TARGET = "var t=arguments[0];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
            + "var cs=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,24).filter(function(e){return fold((e.innerText||e.textContent||'').replace(/[\u25B2\u25BC]/g,''))===t;});"
            + "if(!cs.length)return null;var c=cs[0];var ic=c.querySelector('svg,vaadin-icon,iron-icon,[class*=filter],button');return ic||c;";
    private static final String OV_CB = OV + "if(!o)return null;var w=arguments[0];var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){return (fold(e.textContent).indexOf('tumunu sec')>=0)===w;});return cs.length?cs[0]:null;";
    private static final String OV_BTN = OV + "if(!o)return null;var w=arguments[0];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent).indexOf(w)>=0;});return bs.length?bs[0]:null;";

    @When("[S134] Gunluk Islemler icin ekran goruntusu, DOM ve filtre kaniti alinir")
    public void gunluk() throws Exception {
        st("Raporlar acilir", true, () -> Assert.assertTrue(openRaporlarNew(), "Raporlar acilamadi (sidebar)"));
        st("Sekme: gunluk islemler", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            kit.writeText(OUT.resolve("6165_debug_sekme.txt"), String.valueOf(kit.js("var o=[];Array.from(document.querySelectorAll('*')).filter(function(e){return e.children.length<3&&fold(e.textContent).indexOf('gunluk islemler')>=0;}).slice(0,12).forEach(function(e){var r=e.getBoundingClientRect();o.push(e.localName+'.'+(e.className||'')+' vis='+vis(e)+' left='+Math.round(r.left)+' w='+Math.round(r.width)+' sidebar='+!!e.closest('.dasein-sidebar')+' txt='+fold(e.textContent).substring(0,40));});return 'URL='+location.href+String.fromCharCode(10)+o.join(String.fromCharCode(10))+String.fromCharCode(10)+(document.body.innerText||'').replace(/[ ]+/g,' ').substring(0,500);")));
            boolean already = Boolean.TRUE.equals(kit.js("var s=document.querySelector('.dsn-tabbar__item--selected');return !!s&&fold(s.textContent)==='gunluk islemler';"));
            kit.note("Gunluk islemler sekmesi zaten secili=" + already);
            Assert.assertTrue(already || clickTab("gunluk islemler"), "Sekme tiklanamadi: gunluk islemler");
            ReproKit.sleep(2000);
            waitIdle(40);
            waitGridData(40);
            ReproKit.sleep(800);
            snap("6165_gunluk_islemler");
            String dom = String.valueOf(kit.js(JS_DOM));
            String hdr = String.valueOf(kit.js(JS_HDR));
            kit.writeText(OUT.resolve("6165_dom.txt"), "SEKME=gunluk islemler" + System.lineSeparator() + "URL=" + d().getCurrentUrl()
                    + System.lineSeparator() + dom + System.lineSeparator() + "---- BASLIK/SATIR DETAY ----" + System.lineSeparator() + hdr);
        });
        st("Kolon filtresi: Bordro Durumu basligi", false, this::kolonFiltre);
        st("Tablo fonksiyonlari: filtre, siralama, arama", false, this::tabloFonksiyonlari);
        st("Satir GOZAT dialogu", false, () -> gozatDialog("6165"));
    }

    private void kolonFiltre() {
        boolean clicked = kit.clickElementFromPolled(10, HDR_CLICK_TARGET, "bordro durumu");
        kit.note("Baslik/filtre ikonu tiklandi=" + clicked);
        StringBuilder sb = new StringBuilder("baslik tiklandi=" + clicked + System.lineSeparator());
        if (clicked && waitFor(OV + "return !!o;", 8)) {
            ReproKit.sleep(1200);
            sb.append("filtre dialogu acildi=true").append(System.lineSeparator());
            sb.append("dialog metin=").append(overlayText()).append(System.lineSeparator());
            try {
                snap("6165_kolon_filtre_dialog");
            } catch (IOException e) {
                sb.append("screenshot hatasi=").append(e.getMessage()).append(System.lineSeparator());
            }
            // Tumunu sec kaldirilir, ilk deger isaretlenir, Tamam
            kit.clickElementFrom(OV_CB, true);
            ReproKit.sleep(500);
            kit.clickElementFrom(OV_CB, false);
            ReproKit.sleep(500);
            sb.append("secim sonrasi dialog metin=").append(overlayText()).append(System.lineSeparator());
            sb.append("Tamam tiklandi=").append(kit.clickElementFrom(OV_BTN, "tamam")).append(System.lineSeparator());
            ReproKit.sleep(1500);
            waitIdle(20);
            try {
                snap("6165_filtre_aktif");
            } catch (IOException e) {
                sb.append("screenshot hatasi=").append(e.getMessage()).append(System.lineSeparator());
            }
            sb.append("filtre sonrasi detay=").append(kit.js(JS_HDR)).append(System.lineSeparator());
            // geri al: baslik tekrar -> Filtreyi kaldir
            if (kit.clickElementFromPolled(8, HDR_CLICK_TARGET, "bordro durumu") && waitFor(OV + "return !!o;", 8)) {
                ReproKit.sleep(800);
                sb.append("2. acilis metin=").append(overlayText()).append(System.lineSeparator());
                sb.append("Filtreyi kaldir tiklandi=").append(kit.clickElementFrom(OV_BTN, "filtreyi kaldir")).append(System.lineSeparator());
                ReproKit.sleep(800);
                confirmClickAny();
                ReproKit.sleep(1000);
            }
        } else {
            sb.append("filtre dialogu acilmadi").append(System.lineSeparator());
        }
        kit.writeText(OUT.resolve("6165_filtre_dom.txt"), sb.toString());
    }

    /** Grid satirlarini (gorunen hucreler) top koordinatina gore satir matrisi olarak dondurur; ilk satir basliktir. */
    private static final String JS_MATRIX = "function T(e){return (e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();}"
            + "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return '[]';"
            + "var rows={};Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).forEach(function(c){var r=c.getBoundingClientRect();var k=Math.round(r.top/4);(rows[k]=rows[k]||[]).push([Math.round(r.left),T(c)]);});"
            + "var ks=Object.keys(rows).map(Number).sort(function(a,b){return a-b;});"
            + "return JSON.stringify(ks.map(function(k){return rows[k].sort(function(a,b){return a[0]-b[0];}).map(function(x){return x[1];});}));";
    private static final String JS_CHIPS = "var t=[];Array.from(document.querySelectorAll('[class*=chip],[class*=Chip],vaadin-button,a')).filter(vis).forEach(function(e){var x=(e.innerText||e.textContent||'').replace(/\\s+/g,' ').trim();"
            + "if(/temizle|filtre/i.test(fold(x))&&!e.closest('vaadin-grid')&&!e.closest('.dasein-sidebar'))t.push(e.localName+'.'+(e.className||'')+' => '+x.substring(0,80));});return JSON.stringify(t);";
    private static final String JS_HDR_BY_WORD = "var w=arguments[0];var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];"
            + "var h=Array.from(g.querySelectorAll('vaadin-grid-cell-content')).filter(vis).slice(0,24).map(function(e){return fold(e.innerText||e.textContent);}).filter(function(x){return x.indexOf(w)>=0;});return h.length?h[0]:'';";

    private String matrix() {
        return String.valueOf(kit.js(JS_MATRIX));
    }

    private boolean openHeader(String fold) {
        boolean c = kit.clickElementFromPolled(8, HDR_CLICK_TARGET, fold);
        return c && waitFor(OV + "return !!o;", 8);
    }

    private void ovClick(String btnFold) {
        kit.clickElementFrom(OV_BTN, btnFold);
        ReproKit.sleep(1200);
        waitIdle(20);
    }

    private int rowCount() {
        Object n = kit.js("return JSON.parse(arguments[0]).length-1;", matrix());
        return n instanceof Number ? ((Number) n).intValue() : -1;
    }

    /** Kolon filtresini uygular: Tumunu sec kaldirilir, pickFold iceren deger isaretlenir, Tamam. */
    private void filtreUygula(StringBuilder sb, String headerFold, String pickFold) {
        if (!openHeader(headerFold)) {
            sb.append("filtre dialogu ACILMADI").append(System.lineSeparator());
            return;
        }
        ReproKit.sleep(800);
        sb.append("dialog metin=").append(overlayText()).append(System.lineSeparator());
        sb.append("checkbox etiketleri=").append(kit.js(OV + "return o?JSON.stringify(Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).map(function(e){return (e.textContent||'').replace(/[ ]+/g,' ').trim()+(e.checked?' [x]':' [ ]');})):'';")).append(System.lineSeparator());
        kit.clickElementFrom(OV_CB, true);
        ReproKit.sleep(500);
        boolean picked = kit.clickElementFrom(OV + "if(!o)return null;var w=arguments[0];var cs=Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).filter(function(e){var f=fold(e.textContent);return f.indexOf('tumunu sec')<0&&f.indexOf(w)>=0;});return cs.length?cs[0]:null;", pickFold);
        sb.append("deger secildi(").append(pickFold).append(")=").append(picked).append(System.lineSeparator());
        ReproKit.sleep(500);
        ovClick("tamam");
    }

    /** Filtre: uygula -> satir sayisi; Tumunu sec ile geri alma; Filtreyi kaldir ile geri alma. */
    private void filtreKolon(StringBuilder sb, String headerFold, String pickFold) {
        sb.append("== FILTRE ").append(headerFold).append(" ==").append(System.lineSeparator());
        int before = rowCount();
        sb.append("baslangic satir sayisi=").append(before).append(System.lineSeparator());
        filtreUygula(sb, headerFold, pickFold);
        sb.append("filtre sonrasi satir sayisi=").append(rowCount()).append(" matris=").append(matrix()).append(System.lineSeparator());
        sb.append("filtre sonrasi cipler=").append(kit.js(JS_CHIPS)).append(System.lineSeparator());
        sb.append("filtre sonrasi sayfalama=").append(kit.js("return (document.body.innerText.match(/(\\d+\\s*Sayfa)|(Toplam[^\\n]{0,30})/gi)||[]).join(' ; ');")).append(System.lineSeparator());
        // (a) Tumunu sec ile geri alma
        if (openHeader(headerFold)) {
            ReproKit.sleep(600);
            sb.append("TUMUNU SEC oncesi etiketler=").append(kit.js(JS_CB_STATE)).append(System.lineSeparator());
            kit.clickElementFrom(OV_CB, true);
            ReproKit.sleep(500);
            sb.append("TUMUNU SEC tiklandi, etiketler=").append(kit.js(JS_CB_STATE)).append(System.lineSeparator());
            ovClick("tamam");
            int n = rowCount();
            sb.append("TUMUNU SEC + Tamam sonrasi satir sayisi=").append(n).append(" (beklenen=").append(before).append(")").append(System.lineSeparator());
            if (n != before) {
                try {
                    snap("6165_tumunu_sec_sonrasi");
                } catch (IOException e) {
                    sb.append("screenshot hatasi=").append(e.getMessage()).append(System.lineSeparator());
                }
            }
        }
        // (b) Filtreyi kaldir ile geri alma: once gercek bir filtre uygula
        if (rowCount() != before) {
            filtreKaldir(sb, headerFold, "toparlama");
        }
        filtreUygula(sb, headerFold, pickFold);
        sb.append("2. filtre sonrasi satir sayisi=").append(rowCount()).append(System.lineSeparator());
        filtreKaldir(sb, headerFold, "FILTREYI KALDIR");
        sb.append("Filtreyi kaldir sonrasi satir sayisi=").append(rowCount()).append(" (beklenen=").append(before).append(") matris=").append(matrix()).append(System.lineSeparator());
    }

    private static final String JS_CB_STATE = OV + "return o?JSON.stringify(Array.from(o.querySelectorAll('vaadin-checkbox')).filter(vis).map(function(e){return (e.textContent||'').replace(/[ ]+/g,' ').trim()+(e.checked?' [x]':(e.indeterminate?' [~]':' [ ]'));})):'';";

    private void filtreKaldir(StringBuilder sb, String headerFold, String label) {
        if (openHeader(headerFold)) {
            ReproKit.sleep(600);
            sb.append(label).append(" dialog metin=").append(overlayText()).append(System.lineSeparator());
            sb.append(label).append(" tiklandi=").append(kit.clickElementFrom(OV_BTN, "filtreyi kaldir")).append(System.lineSeparator());
            ReproKit.sleep(1200);
            waitIdle(20);
            if (Boolean.TRUE.equals(kit.js(OV + "return !!o;"))) {
                ovClick("tamam");
            }
        } else {
            sb.append(label).append(": dialog ACILMADI").append(System.lineSeparator());
        }
    }

    /** Siralama: dialogdaki Artan/Azalan butonlari; basliktaki ok (U+25B2/U+25BC) yok sayilir. Her adimda matris kaydedilir. */
    private void siralaKolon(StringBuilder sb, String headerFold) {
        sb.append("== SIRALAMA ").append(headerFold).append(" ==").append(System.lineSeparator());
        for (String dir : new String[] {"artan", "azalan", "artan"}) {
            if (!openHeader(headerFold)) {
                sb.append(dir).append(": dialog ACILMADI").append(System.lineSeparator());
                continue;
            }
            ReproKit.sleep(500);
            sb.append(dir).append(" dialog metin=").append(overlayText()).append(System.lineSeparator());
            boolean ok = kit.clickElementFrom(OV + "if(!o)return null;var w=arguments[0];var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)===w;});return bs.length?bs[0]:null;", dir);
            sb.append(dir).append(" tiklandi=").append(ok).append(System.lineSeparator());
            ReproKit.sleep(1200);
            waitIdle(20);
            if (Boolean.TRUE.equals(kit.js(OV + "return !!o;"))) {
                ovClick("tamam");
            }
            sb.append(dir).append(" matris=").append(matrix()).append(System.lineSeparator());
        }
    }

    private void aramaAlanlari(StringBuilder sb) {
        String[][] cases = {{"bordro no", "A2026_79819"}, {"bordro no", "A2026_00000"}, {"fatura no", "TZF261202081724-2"}};
        for (String[] c : cases) {
            sb.append("== ARAMA ").append(c[0]).append("=").append(c[1]).append(" ==").append(System.lineSeparator());
            Object f = kit.js("var w=arguments[0];var fs=Array.from(document.querySelectorAll('vaadin-text-field')).filter(vis).filter(function(e){return !e.closest('vaadin-grid')&&fold(e.placeholder||e.label||'').indexOf(w)>=0;});return fs.length?fs[0]:null;", c[0]);
            if (!(f instanceof org.openqa.selenium.WebElement)) {
                sb.append("alan bulunamadi").append(System.lineSeparator());
                continue;
            }
            kit.js("var f=arguments[0];f.value=arguments[1];f.dispatchEvent(new Event('change',{bubbles:true}));f.dispatchEvent(new CustomEvent('value-changed',{bubbles:true}));return 1;", f, c[1]);
            ReproKit.sleep(600);
            // alanin satirindaki Gozat butonu: ayni dsn-form-grid icinde
            boolean b = kit.clickElementFrom("var f=arguments[0];var row=f.closest('.dsn-form-grid')||f.parentElement;var bs=Array.from(row.querySelectorAll('vaadin-button,button')).filter(vis).filter(function(e){return fold(e.textContent)==='gozat'&&!e.disabled;});return bs.length?bs[0]:null;", f);
            sb.append("Gozat tiklandi=").append(b).append(System.lineSeparator());
            ReproKit.sleep(2500);
            waitIdle(20);
            String ov = overlayText();
            sb.append("dialog metin=").append(ov, 0, Math.min(900, ov.length())).append(System.lineSeparator());
            sb.append("toast=").append(kit.js("return Array.from(document.querySelectorAll('vaadin-notification-card')).filter(vis).map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).join(' ; ');")).append(System.lineSeparator());
            if (Boolean.TRUE.equals(kit.js(OV + "return !!o;"))) {
                confirmClickAny();
                ReproKit.sleep(1200);
            }
            kit.js("var f=arguments[0];f.value='';f.dispatchEvent(new CustomEvent('value-changed',{bubbles:true}));return 1;", f);
            ReproKit.sleep(400);
        }
    }

    private void tabloFonksiyonlari() {
        StringBuilder sb = new StringBuilder();
        sb.append("baslangic matris=").append(matrix()).append(System.lineSeparator());
        siralaKolon(sb, "bordro no");
        String dateHdr = String.valueOf(kit.js(JS_HDR_BY_WORD, "baslama"));
        String amtHdr = String.valueOf(kit.js(JS_HDR_BY_WORD, "tutar"));
        sb.append("tarih basligi=").append(dateHdr).append(" tutar basligi=").append(amtHdr).append(System.lineSeparator());
        if (!dateHdr.isEmpty()) {
            siralaKolon(sb, dateHdr);
        }
        if (!amtHdr.isEmpty()) {
            siralaKolon(sb, amtHdr);
        }
        filtreKolon(sb, "ticari isletme", "isbank");
        aramaAlanlari(sb);
        sb.append("son matris=").append(matrix()).append(System.lineSeparator());
        kit.writeText(OUT.resolve("6165_tablo_fonksiyonlari.txt"), sb.toString());
    }

    private void gozatDialog(String id) {
        boolean clicked = kit.clickElementFromPolled(15, "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return null;"
                + "var b=Array.from(g.querySelectorAll('vaadin-grid-cell-content vaadin-button,vaadin-grid-cell-content button')).filter(vis).filter(function(e){return fold(e.textContent)==='gozat';})"
                + ".filter(function(e){var r=e.getBoundingClientRect();return r.top>=0&&r.bottom<=window.innerHeight&&r.left>=0&&r.right<=window.innerWidth;});"
                + "return b.length?b[0]:null;");
        kit.note("Ilk satir GOZAT tiklandi=" + clicked);
        StringBuilder sb = new StringBuilder("GOZAT tiklandi=" + clicked + System.lineSeparator());
        if (clicked) {
            boolean open = waitFor(OV + "return !!o;", 20);
            ReproKit.sleep(2000);
            waitIdle(20);
            String txt = overlayText();
            sb.append("dialog acildi=").append(open).append(System.lineSeparator());
            sb.append("dialog metin=").append(txt, 0, Math.min(1500, txt.length())).append(System.lineSeparator());
            sb.append("dialog baslik elemanlari=").append(kit.js(OV + "if(!o)return '';return Array.from(o.querySelectorAll('h1,h2,h3,[slot=title],[class*=title],[class*=header]')).filter(vis).map(function(e){return e.localName+'.'+(e.className||'')+' => '+(e.innerText||'').replace(/\\s+/g,' ').trim().substring(0,100);}).join(' || ');")).append(System.lineSeparator());
            if (open) {
                try {
                    snap(id + "_gozat_dialog");
                } catch (IOException e) {
                    sb.append("screenshot hatasi=").append(e.getMessage()).append(System.lineSeparator());
                }
                if (!confirmClickAny()) {
                    kit.js("document.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',keyCode:27,bubbles:true}));return 1;");
                }
                ReproKit.sleep(1200);
                sb.append("dialog kapandi=").append(!Boolean.TRUE.equals(kit.js(OV + "return !!o;"))).append(System.lineSeparator());
            }
        }
        kit.writeText(OUT.resolve(id + "_gozat_dialog_dom.txt"), sb.toString());
    }

    private boolean confirmClickAny() {
        for (String f : new String[] {"kapat", "iptal", "vazgec", "tamam"}) {
            if (kit.clickElementFrom(OV + "if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis);"
                    + "for(var b of bs){if(fold(b.textContent)===arguments[0]&&!b.disabled)return b;}return null;", f)) {
                return true;
            }
        }
        return false;
    }

    @When("[S134] NEW_SHELL_USER_TYPES onceki degere geri alinir")
    public void geriAl() throws Exception {
        st("GERI AL: NEW_SHELL_USER_TYPES bosa", true, () -> {
            doRollback();
            kit.check("kurulum", "Geri alma: ADMIN kalkti", !shellDb().toUpperCase().contains("ADMIN"), "deger='" + shellDb() + "' (onceki='" + prevShellVal + "')");
        });
    }

    @Then("[S134] DB read-back ve degerlendirme")
    public void degerlendir() {
        List<String> failed = kit.failures();
        kit.progress("DEGERLENDIRME: " + failed.size() + " FAIL; DB=" + shellDb());
        for (String f : failed) {
            kit.progress("  FAIL " + f);
        }
        Assert.assertTrue(!shellDb().toUpperCase().contains("ADMIN"), "NEW_SHELL_USER_TYPES icinde ADMIN kaldi: " + shellDb());
        Assert.assertTrue(failed.isEmpty(), "FAIL kontroller:\n - " + String.join("\n - ", failed));
    }
}
