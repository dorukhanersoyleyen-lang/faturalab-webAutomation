package com.faturalab.automation.stepdefinitions.ui;

import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import com.faturalab.automation.pages.AdminPanelPage;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Dimension;
import org.testng.Assert;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Sprint 134 QA - OP#6099 (fix ec795b4ee) icin tek seferlik repro/regresyon kosumu. Commit edilmez.
 * Bekleyen (WONAUCTION) teklif admin "Teklif Talebi Yonetimi" ekranindan onaylanir; degisen
 * CurrentAccountModel.approvePendingCurrentAccountWithSession taze tetiklenir ve satir DB'den dogrulanir.
 */
public class ReproS1346099StepDefs extends Repro6107Base {

    private static final Path OUT = Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "sprint134", "6099");
    private static String REF = "";
    private static long AUCTION_ID;
    private static long CA_ID;
    private static final long COMPANY_ID = 998L;
    private static final String[] FIRM = {"998", "Test Otomasyon Sa", "test otomasyon sadece tedarikci"};

    private static final String ROW_JS = "var ref=arguments[0],w=arguments[1];var gs=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis);"
            + "for(var g of gs){var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(r){return !r.hidden&&r.offsetHeight>0;});"
            + "for(var r of rows){var cs=Array.from(r.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');return s?s.assignedElements()[0]:null;});"
            + "var txt=cs.map(function(c){return c?(c.innerText||c.textContent||''):'';}).join(' | ').replace(/\\s+/g,' ');"
            + "if(txt.indexOf(ref)<0)continue;if(!w)return txt;"
            + "for(var c of cs){if(!c)continue;var b=Array.from(c.querySelectorAll('vaadin-button,button')).filter(function(x){return fold(x.textContent)===w&&!x.disabled;})[0];"
            + "if(b){b.scrollIntoView({block:'center'});return b;}}}}return null;";
    private static final String SCROLL_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return -1;g.scrollToIndex(arguments[0]);return g.size||0;";
    private static final String HEADS_JS = "var g=Array.from(document.querySelectorAll('vaadin-grid')).filter(vis)[0];if(!g)return '';"
            + "var hs=Array.from(g.shadowRoot.querySelectorAll('thead th')).map(function(th){var s=th.querySelector('slot');var c=s?s.assignedElements()[0]:null;return c?(c.textContent||'').replace(/\\s+/g,' ').trim():'';});"
            + "return hs.filter(function(x){return x;}).join(' | ');";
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

    private Map<String, String> caBefore;
    private BigDecimal balanceBefore;
    private String offerStateBefore;
    private int caCountBefore;
    private String approveToast = "";
    private String adminRowText = "";

    // ------------------------------------------------------------------ yardimcilar

    private void st(String title, boolean critical, ReproKit.Body body) throws Exception {
        final String sid = String.valueOf(++seq);
        kit.noFinalShot = true;
        kit.progress("ADIM " + sid + " basladi: " + title);
        kit.runStep(sid, title, critical, body);
        kit.progress("ADIM " + sid + " bitti (" + kit.failures().size() + " FAIL)");
    }

    private Map<String, String> one(String sql, Object... p) {
        List<Map<String, String>> r = kit.db(sql, p);
        return r.isEmpty() ? null : r.get(0);
    }

    private static BigDecimal dec(String v) {
        return v == null || v.isEmpty() || "null".equalsIgnoreCase(v) ? null : new BigDecimal(v);
    }

    private static boolean same(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }

    /** Gorunur gridde ref'i iceren satiri bulana kadar kaydirir; w bos ise satir metnini, degilse butonu dondurur. */
    private Object findRow(String ref, String w) {
        Object hit = kit.js(ROW_JS, ref, w);
        if (hit != null) {
            return hit;
        }
        Object sz = kit.js(SCROLL_JS, 0);
        int size = sz instanceof Number ? ((Number) sz).intValue() : 0;
        kit.note("Grid satir sayisi (size)=" + size);
        for (int i = 0; i < size; i += 10) {
            kit.js(SCROLL_JS, i);
            ReproKit.sleep(500);
            hit = kit.js(ROW_JS, ref, w);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    private void switchFirm() throws Exception {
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
                + "if(!inp){var is=Array.from(dlg.querySelectorAll('input[type=\"text\"], input:not([type])'));inp=is.length?is[is.length-1]:null;if(!inp)return false;}inp.focus();inp.value=s;inp.dispatchEvent(new Event('input',{bubbles:true}));inp.dispatchEvent(new Event('change',{bubbles:true}));return true;", FIRM[1]);
        waitIdle(10);
        ReproKit.sleep(1500);
        final String chkJs = "var target=arguments[0];var dlg=document.querySelector('vaadin-dialog-overlay.table-filter-dialog');var cells=Array.from(dlg.querySelectorAll('vaadin-grid.check-table vaadin-grid-cell-content'));"
                + "var texts=cells.map(function(c){return (c.textContent||'').trim();}).filter(function(x){return x;}).slice(0,15).join(' ; ');"
                + "var idx=cells.findIndex(function(c){var r=(c.textContent||'');if(r.indexOf('münü seç')>=0)return false;var t=fold(r);return t.length>0&&t.indexOf(target)>=0;});"
                + "if(idx<1)return 'YOK: '+texts;var cb=cells[idx-1].querySelector('vaadin-checkbox,input[type=checkbox]');if(!cb)return 'cb yok';if(cb.checked!==true){cb.click();}return 'OK: '+(cells[idx].textContent||'').trim();";
        Object chk = null;
        for (int tr = 0; tr < 8; tr++) {
            chk = kit.js(chkJs, FIRM[2]);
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
        Assert.assertTrue(pi >= 0, "GIT'li satir yok");
        Assert.assertTrue(kit.clickElementFromPolled(10, CLICK_GIT_JS, pi), "GIT tiklanamadi");
        ReproKit.sleep(1000);
        kit.note("GIT onay dialogu: " + confirmClick("evet"));
        ReproKit.sleep(4000);
        waitIdle(30);
        kit.note("Firma 998 gecildi; yeni kabuk=" + isNewShell());
    }

    private boolean openCariHesap() {
        if (clickSidebar("cari hesap")) {
            return true;
        }
        String heads = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar [class*=\"heading\"],[class*=\"dasein-sidebar-menu\"] [class*=\"heading\"]')).filter(vis).map(function(e){return fold(e.textContent);}).filter(function(x,i,a){return x&&a.indexOf(x)===i;}).join('|');"));
        kit.note("Sidebar ust gruplar: " + heads);
        for (String top : heads.split("[|]")) {
            if (!top.isEmpty()) {
                clickSidebar(top);
                ReproKit.sleep(800);
                if (clickSidebar("cari hesap")) {
                    return true;
                }
            }
        }
        return clickAnyText("cari hesap") || clickButton("cari hesap");
    }

    // ------------------------------------------------------------------ adimlar

    @Before(value = "@repro-s134-6099", order = 0)
    public void prepare(Scenario sc) throws IOException {
        kit = new ReproKit("S6099", OUT,
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "test_progress_s134_6099.md"));
        kit.prepare("s134-6099 " + sc.getName(), true);
        Files.createDirectories(OUT);
        seq = 0;
    }

    @When("[S6099] on durum okunur")
    public void onDurum() throws Exception {
        st("On durum (DB)", true, () -> {
            // TZF adimlarinin bugun urettigi taze bordro + PENDING EFT hizmet bedeli satiri
            Map<String, String> fresh = one("select a.id as aid, a.referenceno as ref, ca.id as caid from auction a join currentaccount ca on ca.auctionid=a.id"
                    + " where ca.companyid=? and ca.currentaccountmethod='EFT' and ca.currentaccounttype='DISCOUNT' and ca.currentaccountstate='PENDING'"
                    + " and a.createdon >= current_date order by a.id desc limit 1", COMPANY_ID);
            Assert.assertNotNull(fresh, "Bugun uretilmis PENDING EFT hizmet bedelli bordro yok (TZF adimlari)");
            REF = fresh.get("ref");
            AUCTION_ID = Long.parseLong(fresh.get("aid"));
            CA_ID = Long.parseLong(fresh.get("caid"));
            kit.evidence("TAZE BORDRO: ref=" + REF + " auction=" + AUCTION_ID + " ca=" + CA_ID);
            caBefore = one("select id, currentaccountstate, currentaccountmethod, currentaccounttype, debitamount, creditamount, provisionamount, remainingdebitamount, completedpayment, balanceamount, description, updatedon from currentaccount where id=?", CA_ID);
            Map<String, String> off = one("select o.id, o.offerstate, o.servicefeeamount, a.valordate, a.status from auction a join auctionoffer o on o.id=a.acceptedofferid where a.id=?", AUCTION_ID);
            Map<String, String> comp = one("select balanceamount from company where id=?", COMPANY_ID);
            Map<String, String> cnt = one("select count(*) as n from currentaccount where auctionid=?", AUCTION_ID);
            caCountBefore = Integer.parseInt(cnt.get("n"));
            balanceBefore = dec(comp.get("balanceamount"));
            offerStateBefore = off.get("offerstate");
            kit.evidence("ON ca=" + caBefore);
            kit.evidence("ON teklif=" + off + " | firma bakiye=" + balanceBefore + " | auction ca sayisi=" + caCountBefore);
            kit.check("6099", "On durum: ca PENDING", "PENDING".equals(caBefore.get("currentaccountstate")), String.valueOf(caBefore));
            kit.check("6099", "On durum: teklif WONAUCTION", "WONAUCTION".equals(offerStateBefore), String.valueOf(off));
            Assert.assertEquals(caBefore.get("currentaccountstate"), "PENDING", "ca PENDING degil, test verisi bozuk");
            Assert.assertEquals(offerStateBefore, "WONAUCTION", "Teklif WONAUCTION degil");
        });
    }

    @When("[S6099] admin Teklif Talebi Yonetimi ekraninda bordro onaylanir")
    public void adminOnay() throws Exception {
        st("Admin > Teklif Talebi Yonetimi > Gunluk > ONAYLA", true, () -> {
            d().manage().window().setSize(new Dimension(1920, 1080));
            RoleSessionManager.loginAs(d(), RoleSessionManager.Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2000);
            new AdminPanelPage(d()).clickSidebarItem("Teklif Talebi Yönetimi");
            waitIdle(30);
            ReproKit.sleep(2500);
            waitFor("return Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length>0;", 30);
            kit.note("Ekran basliklari: " + ReproKit.abbreviate(String.valueOf(kit.js(HEADS_JS)), 500));
            Object row = findRow(REF, "");
            adminRowText = String.valueOf(row);
            kit.evidence("Admin satiri (onay oncesi): " + adminRowText);
            Assert.assertNotNull(row, REF + " Teklif Talebi Yonetimi gridinde bulunamadi");
            Object btn = findRow(REF, "onayla");
            Assert.assertNotNull(btn, "ONAYLA butonu yok");
            kit.shot("1_admin_bekleyen_onay_oncesi");
            Assert.assertTrue(kit.clickElementFrom(ROW_JS, REF, "onayla"), "ONAYLA tiklanamadi");
            ReproKit.sleep(1000);
            String dlg = confirmClick("evet");
            kit.evidence("Onay dialogu: " + dlg);
            approveToast = kit.pollToast("basari", 30);
            kit.evidence("Toast: " + approveToast);
            ReproKit.sleep(1500);
            waitIdle(20);
            kit.shot("2_admin_onay_sonrasi");
            kit.check("6099", "Basari bildirimi", ReproKit.fold(approveToast).contains("basari"), approveToast);
        });
    }

    @When("[S6099] cari hesap satiri DB'den dogrulanir")
    public void dbDogrula() throws Exception {
        st("DB read-back", true, () -> {
            Map<String, String> ca = one("select id, currentaccountstate, currentaccountmethod, currentaccounttype, debitamount, creditamount, provisionamount, remainingdebitamount, completedpayment, balanceamount, description, paymentdate, updatedon from currentaccount where id=?", CA_ID);
            Map<String, String> off = one("select o.id, o.offerstate, o.servicefeeamount from auction a join auctionoffer o on o.id=a.acceptedofferid where a.id=?", AUCTION_ID);
            Map<String, String> comp = one("select balanceamount from company where id=?", COMPANY_ID);
            List<Map<String, String>> all = kit.db("select id, currentaccountmethod, currentaccounttype, currentaccountstate, debitamount, creditamount from currentaccount where auctionid=? order by id", AUCTION_ID);
            kit.evidence("SON ca=" + ca);
            kit.evidence("SON teklif=" + off + " | firma bakiye=" + comp);
            kit.dumpRows("Bordrodaki tum cari hesap satirlari", all);
            BigDecimal fee = dec(off.get("servicefeeamount"));
            BigDecimal debit = dec(ca.get("debitamount"));
            BigDecimal balAfter = dec(comp.get("balanceamount"));
            kit.check("6099", "Teklif APPROVED", "APPROVED".equals(off.get("offerstate")), off.get("offerstate"));
            kit.check("6099", "ca APPROVED", "APPROVED".equals(ca.get("currentaccountstate")), ca.get("currentaccountstate"));
            kit.check("6099", "Borc = hizmet bedeli", same(debit, fee), "debit=" + debit + " fee=" + fee);
            kit.check("6099", "Provizyon temizlendi", dec(ca.get("provisionamount")) == null, ca.get("provisionamount"));
            kit.check("6099", "EFT: Alacak bos (EFT dalinda alacak yazilmaz, eski davranis)", dec(ca.get("creditamount")) == null, ca.get("creditamount"));
            boolean balPositive = balanceBefore != null && balanceBefore.signum() > 0;
            if (!balPositive) {
                kit.check("6099", "Bakiye <= 0: Odendi=false, Kalan=hizmet bedeli", "false".equalsIgnoreCase(ca.get("completedpayment")) && same(dec(ca.get("remainingdebitamount")), fee),
                        "cp=" + ca.get("completedpayment") + " kalan=" + ca.get("remainingdebitamount"));
            } else {
                kit.check("6099", "Bakiye > 0: odeme mahsubu yapildi", ca.get("paymentdate") != null && !"null".equals(ca.get("paymentdate")), "paymentdate=" + ca.get("paymentdate"));
            }
            kit.check("6099", "Firma bakiyesi hizmet bedeli kadar azaldi", balanceBefore != null && fee != null && same(balAfter, balanceBefore.subtract(fee)),
                    "once=" + balanceBefore + " sonra=" + balAfter + " fee=" + fee);
            kit.check("6099", "Yeni/mukerrer DISCOUNT satiri yok", all.stream().filter(r -> "DISCOUNT".equals(r.get("currentaccounttype"))).count() == 1, "satir sayisi=" + all.size() + " (once " + caCountBefore + ")");
        });
    }

    @When("[S6099] tedarikci Cari Hesap ekraninda satir gorulur")
    public void cariHesap() throws Exception {
        st("Tedarikci 998 > Cari Hesap", false, () -> {
            switchFirm();
            Assert.assertTrue(openCariHesap(), "Cari Hesap menusu bulunamadi");
            waitIdle(30);
            ReproKit.sleep(2500);
            waitFor("return Array.from(document.querySelectorAll('vaadin-grid')).filter(vis).length>0;", 30);
            kit.note("Cari Hesap basliklari: " + ReproKit.abbreviate(String.valueOf(kit.js(HEADS_JS)), 600));
            Object row = findRow(REF, "");
            kit.evidence("Cari Hesap satiri: " + row);
            kit.shot("3_tedarikci_cari_hesap");
            kit.check("6099", "Cari Hesap ekraninda bordro satiri", row != null && String.valueOf(row).contains(REF), String.valueOf(row));
        });
    }

    @Then("[S6099] degerlendirme yazilir")
    public void degerlendir() throws Exception {
        kit.writeSummary(Paths.get(ReproKit.QA_ROOT, "output", "reports", "repro_s134_6099_ozet.json"),
                " \"task\": 6099,\n \"ref\": \"" + REF + "\",\n \"adminRow\": \"" + ReproKit.esc(adminRowText) + "\",\n \"toast\": \"" + ReproKit.esc(approveToast) + "\",\n");
        List<String> f = kit.failures();
        kit.progress("BITTI. FAIL sayisi=" + f.size() + " " + f);
        Assert.assertTrue(f.isEmpty(), "Basarisiz kontroller: " + f);
    }
}
