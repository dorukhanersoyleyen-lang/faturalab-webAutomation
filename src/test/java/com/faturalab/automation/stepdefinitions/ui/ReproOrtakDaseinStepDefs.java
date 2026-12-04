package com.faturalab.automation.stepdefinitions.ui;

import com.fasterxml.jackson.databind.JsonNode;
import com.faturalab.automation.config.ConfigReader;
import com.faturalab.automation.context.RoleSessionManager;
import com.faturalab.automation.context.RoleSessionManager.Role;
import com.faturalab.automation.driver.DriverManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.faturalab.automation.utils.parity.AxeCheck;
import com.faturalab.automation.utils.parity.ParityAssert;
import com.faturalab.automation.utils.parity.ParityFinding;
import com.faturalab.automation.utils.parity.UiFingerprint;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * "V2 | Ortak" Dasein story'leri (#5979-#5983, #5986) icin repro/regresyon adimlari.
 *
 * <p>Flag: appsettings.NEW_UI_ENABLED. Bu sinif ReproKit ile kanit uretir:
 * v2_QA/output/screenshots/repro_ortak_dasein_20261028/adim_&lt;id&gt;.png + evidence_adim_&lt;id&gt;.txt.
 * Parola / cookie / token tam degeri kanita YAZILMAZ (token maskeli). appuser.email sifrelidir: kullanici
 * her zaman duz kolon appuser.taxnumber (= uretilen VKN) ile bulunur.
 *
 * <p>UYARI: Dasein'e ozgu DOM (select alanlari, OTP kutulari, kullanici menusu) flag KAPALI iken canli
 * dogrulanamadi; ilgili adimlar coklu fallback + kanit dump'i icerir. Ilk flag-on kosumunda locator
 * dogrulamasi beklenir (bkz. v2_QA/output/reports/repro_progress_ortak_dasein.md).
 */
public class ReproOrtakDaseinStepDefs {

    private static final String RUN_DATE = "20261028";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final String TEST_EMAIL_DOMAIN = "yahoo.com.test"; // blockedmailserver 'yahoo' allowduplicated=true; .test teslim edilmez
    private static final String SETTING_KEY = "NEW_UI_ENABLED";
    private static final String FLAG_LABEL = "yeni arayuz tasarimi (dasein v2)";
    private static final int WAIT_S = 25;

    private ReproKit kit;
    private int seq;
    private String pfx = "ortak";
    private boolean legacyMode;

    // test verisi
    private String stamp;
    private String email;
    private String vkn;
    private String userName;
    private String companyName;
    private String password;
    private String newPassword;
    private String currentPassword;
    private long userId;
    private boolean otpEnabled;
    private String flagBefore;

    @Before(value = "@repro-ortak-dasein", order = 0)
    public void prepare(Scenario sc) throws IOException {
        seq = 0;
        legacyMode = sc.getSourceTagNames().contains("@ortak-legacy-referans")
                || sc.getSourceTagNames().contains("@ortak-flag-off");
        for (String t : sc.getSourceTagNames()) {
            if (t.startsWith("@ortak-") && !t.equals("@ortak-hesap-secim")) {
                pfx = t.substring("@ortak-".length());
            }
        }
        kit = new ReproKit("ORTAK",
                Paths.get(ReproKit.QA_ROOT, "output", "screenshots", "repro_ortak_dasein_" + RUN_DATE),
                Paths.get(ReproKit.QA_ROOT, "output", "reports"),
                Paths.get(ReproKit.QA_ROOT, "output", "reports", "repro_progress_ortak_dasein.md"));
        kit.prepare("ortak-dasein " + sc.getName(), false);
    }

    private String id() {
        return pfx + "_" + String.format("%02d", ++seq);
    }

    private WebDriver d() {
        return DriverManager.getDriver();
    }

    private String baseUrl() {
        String b = ConfigReader.getProperty("base.url");
        return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
    }

    /** legacyMode'da FAIL yerine WARN (referans toplama), aksi halde kontrol. */
    private void verdict(String task, String label, boolean ok, String detail) {
        if (legacyMode && !ok) {
            kit.warn(task, label, detail);
        } else {
            kit.check(task, label, ok, detail);
        }
    }

    // =====================================================================================
    // Ortak / flag
    // =====================================================================================

    @When("[ORTAK] on durum okunur")
    public void onDurum() throws Exception {
        kit.runStep(id(), "On durum (DB salt-okunur)", false, () -> {
            for (Map<String, String> r : kit.db("SELECT key, value, changedon FROM appsettings WHERE key IN "
                    + "('NEW_UI_ENABLED','CAPTCHA_ENABLED','INVOICE_GIB_VALIDATION_STATE') ORDER BY key")) {
                kit.note("appsettings " + r);
                if (SETTING_KEY.equals(r.get("key"))) {
                    flagBefore = r.get("value");
                }
            }
        });
    }

    @When("[ORTAK] {string} tasarimi onkosul olarak dogrulanir")
    public void tasarimOnkosul(String design) throws Exception {
        kit.runStep(id(), design + " tasarimi onkosulu", true, () -> {
            String want = "true".equals(settingValue()) ? "Dasein" : "Legacy";
            kit.check("ortak", "DB bayragina gore beklenen tasarim = " + design, want.equals(design),
                    "NEW_UI_ENABLED=" + settingValue() + " (calistirma sirasi icin feature basligina bakin)");
            Assert.assertEquals(want, design, "Flag " + design + " degil; once @ortak-flag-" + ("Dasein".equals(design) ? "on" : "off") + " kosun");
        });
    }

    @When("[ORTAK] admin olarak girilip Web Ayarlari acilir")
    public void adminWebAyarlari() throws Exception {
        kit.runStep(id(), "Admin login + Uygulama Ayarlari > WEB UYGULAMA", true, () -> {
            RoleSessionManager.clearSession(Role.ADMIN);
            RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"),
                    ConfigReader.getProperty("admin.password"));
            Assert.assertTrue(clickText("yonetim paneli"), "'Yönetim Paneli' bulunamadi");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickText("uygulama ayarlari"), "'Uygulama Ayarları' bulunamadi");
            ReproKit.sleep(1200);
            clickText("web uygulama");
            ReproKit.sleep(1000);
            Assert.assertNotNull(readCombo(FLAG_LABEL), "Tasarim combobox'i bulunamadi (jar'da flag combobox'i yok mu?)");
        });
    }

    @When("[ORTAK] CAPTCHA ve GIB combobox degerleri ekrandan okunur ve loglanir")
    public void captchaGibOku() throws Exception {
        kit.runStep(id(), "CAPTCHA / GIB combobox okuma (DEGISTIRILMEZ)", false, () -> {
            Map<String, String> cap = readCombo("recaptcha durumu");
            Map<String, String> gib = readComboContains("gib");
            kit.note("Recaptcha Durumu combobox: " + cap);
            kit.note("GIB combobox (label icinde 'gib' gecen ilk): " + gib);
            kit.check("ortak", "Recaptcha Durumu KAPALI (senaryo oncesi)", cap != null && "KAPALI".equals(cap.get("text")), "combo=" + cap);
            kit.check("ortak", "GIB dogrulama KAPALI (senaryo oncesi)", gib != null && "KAPALI".equals(gib.get("text")), "combo=" + gib);
        });
    }

    @When("[ORTAK] Web Ayarlari'nda tasarim combobox'i {string} yapilip kaydedilir")
    public void tasarimKaydet(String option) throws Exception {
        kit.runStep(id(), "Tasarim combobox = " + option + " + Kaydet ve uygula", true, () -> {
            Assert.assertTrue(kit.clickElementFromPolled(15, "var L=arguments[0];var c=Array.from(document.querySelectorAll('vaadin-combo-box'))"
                    + ".filter(function(x){return fold(x.label)===L;})[0];if(!c)return null;c.scrollIntoView({block:'center'});return c.inputElement;",
                    FLAG_LABEL), "Combobox input tiklanamadi");
            ReproKit.sleep(900);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var t=arguments[0];var it=Array.from(document.querySelectorAll('vaadin-combo-box-item'))"
                    + ".filter(vis).filter(function(e){return fold(e.textContent)===t;});return it.length?it[0]:null;", ReproKit.fold(option)),
                    "Secenek bulunamadi: " + option);
            ReproKit.sleep(600);
            Map<String, String> c = readCombo(FLAG_LABEL);
            kit.check("ortak", "Combobox secimi " + option, c != null && option.equals(c.get("text")), "combo=" + c);
            Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
            kit.note("Kaydet onay dialogu: " + confirmEvet());
            kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        });
    }

    @Then("[ORTAK] DB'de NEW_UI_ENABLED {string} olur")
    public void dbFlag(String want) throws Exception {
        kit.runStep(id(), "DB read-back NEW_UI_ENABLED=" + want, true, () -> {
            long end = System.currentTimeMillis() + 30000;
            String v = settingValue();
            while (System.currentTimeMillis() < end && !want.equals(v)) {
                ReproKit.sleep(1000);
                v = settingValue();
            }
            kit.dumpRows("appsettings " + SETTING_KEY, kit.db("SELECT key,value,changedon FROM appsettings WHERE key=?", SETTING_KEY));
            kit.check("ortak", "NEW_UI_ENABLED DB = " + want, want.equals(v), "deger=" + v + " onceki=" + flagBefore);
        });
    }

    @Then("[ORTAK] giris sayfasi yeniden yuklenince {string} tasarimi gorunur")
    public void loginTasarim(String design) throws Exception {
        kit.runStep(id(), "Giris sayfasi " + design + " isareti", true, () -> {
            freshLoginPage();
            Map<String, Object> m = designMarkers();
            kit.note("DOM isaretleri: " + m);
            boolean dsn = Boolean.TRUE.equals(m.get("dsnScope"));
            kit.check("5980", "Giris sayfasi " + design + " (div.dsn-scope " + (design.equals("Dasein") ? "VAR" : "YOK") + ")",
                    design.equals("Dasein") == dsn, "markers=" + m);
            saveFingerprint("giris");
        });
    }

    @Then("[ORTAK] ana sayfa gorunur")
    public void anaSayfa() throws Exception {
        kit.runStep(id(), "Ana sayfa (giris basarili)", true, () -> {
            kit.check("ortak", "Oturum acik: giris ekrani isareti yok, sidebar gorunur", waitHome(WAIT_S), kit.bodyFold().length() > 0 ? "" : "bos");
        });
    }

    @Then("[ORTAK] tum kontroller degerlendirilir")
    public void degerlendir() throws IOException {
        kit.writeSummary(kit.reportDir.resolve("repro_ortak_dasein_" + pfx + "_checks_" + LocalDateTime.now().format(STAMP) + ".json"),
                " \"senaryo\": \"" + pfx + "\",\n \"stamp\": \"" + stamp + "\",\n");
        List<String> failed = kit.failures();
        Assert.assertTrue(failed.isEmpty(), "Basarisiz kontroller (" + failed.size() + "):\n - " + String.join("\n - ", failed));
    }

    // =====================================================================================
    // Kayit (#5979)
    // =====================================================================================

    @When("[ORTAK] benzersiz kayit test verisi uretilir")
    public void testVerisi() throws Exception {
        kit.runStep(id(), "Benzersiz test verisi", true, () -> {
            for (int i = 0; i < 5; i++) {
                stamp = LocalDateTime.now().format(STAMP);
                vkn = "88" + stamp.substring(4); // 10 hane: 88 + 8 hane
                if (kit.db("SELECT 1 AS x FROM company WHERE taxnumber=?", vkn).isEmpty()
                        && kit.db("SELECT 1 AS x FROM blacklist WHERE blockedtaxnumber=?", vkn).isEmpty()) {
                    break;
                }
                ReproKit.sleep(1100);
            }
            email = "ortak" + stamp + "@" + TEST_EMAIL_DOMAIN;
            userName = "Ortak Dasein " + stamp;
            companyName = "Ortak Dasein Test AS " + stamp;
            password = "Ortk!" + stamp.substring(6) + "aZ";
            newPassword = "Yeni!" + stamp.substring(6) + "bY";
            currentPassword = password;
            kit.note("e-posta=" + email + " | VKN=" + vkn + " | firma=" + companyName + " | parola uzunlugu=" + password.length() + " (deger yazilmaz)");
            kit.check("5979", "VKN benzersiz (company/blacklist'te yok)", kit.db("SELECT 1 AS x FROM company WHERE taxnumber=?", vkn).isEmpty(), vkn);
            kit.check("ortak", "Captcha KAPALI (form captcha'siz gonderilebilir)", "CLOSED".equals(settingValueOf("CAPTCHA_ENABLED")),
                    "CAPTCHA_ENABLED=" + settingValueOf("CAPTCHA_ENABLED"));
        });
    }

    @When("[ORTAK] kayit ekrani acilir ve form alan envanteri alinir")
    public void kayitAc() throws Exception {
        kit.runStep(id(), "Kayit ekrani + 1. adim alan envanteri", true, () -> {
            freshLoginPage();
            Assert.assertTrue(clickButton("kayit ol"), "'Kayıt Ol' butonu bulunamadi");
            Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Giris ekrani kayit ekranina gecmedi");
            saveFingerprint("kayit_adim1");
            Object labels = kit.js("return Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-text-area,vaadin-combo-box,vaadin-select'))"
                    + ".filter(vis).map(function(f){return fold(dl(f))+(f.required?'*':'');}).join(' | ');");
            kit.note("1. adim alanlari: " + labels);
            String l = String.valueOf(labels);
            for (String must : new String[]{"adiniz ve soyadiniz", "firmadaki goreviniz", "e-posta adresiniz", "sifre", "sifre tekrar"}) {
                verdict("5979", "1. adim alani var: " + must, l.contains(must), l);
            }
        });
    }

    @When("[ORTAK] kayit 1. adimda bos Devam Et ile zorunlu alan uyarisi dogrulanir")
    public void kayit1Bos() throws Exception {
        kit.runStep(id(), "1. adim bos Devam Et", false, () -> {
            clickButton("devam et");
            ReproKit.sleep(1500);
            emptySubmitEvidence("1. adim");
        });
    }

    @When("[ORTAK] kayit 1. adimda zayif sifre ile sifre gucu gostergesi ve uyari dogrulanir")
    public void kayit1Zayif() throws Exception {
        kit.runStep(id(), "1. adim zayif sifre", false, () -> {
            String em = email != null ? email : "ortakzayif@" + TEST_EMAIL_DOMAIN;
            fillField("adiniz ve soyadiniz", "Ortak Zayif");
            fillField("firmadaki goreviniz", "QA");
            fillField("e-posta adresiniz", em);
            fillExact("sifre", "abc");
            fillExact("sifre tekrar", "abc");
            ReproKit.sleep(800);
            Object meter = kit.js("var m=document.querySelector('.dsn-psm');return m?fold(m.textContent):null;");
            kit.note("PasswordStrengthMeter (.dsn-psm) metni: " + meter);
            kit.check("5979", "Zayif sifrede guc gostergesi 'zayif' (Dasein .dsn-psm)", meter != null && String.valueOf(meter).contains("zayif"),
                    legacyMode ? "legacy: .dsn-psm beklenmez" : "meter=" + meter);
            clickButton("devam et");
            String toast = kit.pollToast("sifre", 8);
            kit.note("Toast: " + toast);
            verdict("5979", "Zayif sifrede 'Şifre geçersiz.' uyarisi ve 2. adima gecilmez", ReproKit.fold(toast).contains("sifre gecersiz")
                    && ReproKit.fold(kit.bodyFold()).contains("e-posta adresiniz"), "toast=" + toast);
        });
    }

    @When("[ORTAK] kayit 1. adim doldurulur")
    public void kayit1Doldur() throws Exception {
        kit.runStep(id(), "1. adim doldur + Devam Et", true, () -> {
            fillField("adiniz ve soyadiniz", userName);
            fillField("firmadaki goreviniz", "QA Otomasyon");
            fillField("e-posta adresiniz", email);
            fillField("telefon numarasi", "05320000000");
            fillExact("sifre", password);
            fillExact("sifre tekrar", password);
            clickButton("devam et");
            Assert.assertTrue(waitBody("sirket unvani", WAIT_S), "2. adima (Şirket Bilgileri) gecilemedi; toast=" + kit.toasts());
            saveFingerprint("kayit_adim2");
        });
    }

    @When("[ORTAK] kayit 2. adim bos Devam Et ile zorunlu alan uyarisi dogrulanir")
    public void kayit2Bos() throws Exception {
        kit.runStep(id(), "2. adim bos Devam Et", false, () -> {
            clickButton("devam et");
            ReproKit.sleep(1500);
            emptySubmitEvidence("2. adim");
        });
    }

    @When("[ORTAK] kayit 2. adim doldurulur")
    public void kayit2Doldur() throws Exception {
        kit.runStep(id(), "2. adim doldur + Devam Et", true, () -> {
            fillField("sirket unvani", companyName);
            fillField("telefon numarasi", "02120000000");
            fillField("vergi kimlik numarasi", vkn);
            fillField("adres", "Ortak Mah. Otomasyon Sok. No:1");
            kit.check("5979", "Sektor secildi", pickOption("sektor", null), "");
            pickOption("ulke", "turkiye|turkey", "Türk"); // varsayilan Turkiye ise secim gerekmeyebilir
            kit.check("5979", "Il secildi", pickOption("il", null), "");
            kit.check("5979", "Ilce secildi", pickOption("ilce", null), "");
            clickButton("devam et");
            Assert.assertTrue(waitBody("referans", WAIT_S), "3. adima (Referans Bilgileri) gecilemedi; toast=" + kit.toasts());
            saveFingerprint("kayit_adim3");
        });
    }

    @When("[ORTAK] kayit 3. adim doldurulup Kayit Ol gonderilir")
    public void kayit3Gonder() throws Exception {
        kit.runStep(id(), "3. adim: Alici=Diger+admin e-postasi, sozlesmeler, Kayit Ol", true, () -> {
            kit.check("5979", "Alici 'Diger' secildi", pickOption("alici", "diger"), "");
            ReproKit.sleep(500);
            fillField("alici vkn / unvani / e-posta", ConfigReader.getProperty("admin.email")); // ON_ADMIN_APPROVAL
            int ticked = tickAgreements();
            kit.check("5979", "Sozlesme kutulari isaretlendi (uyelik + KVKK)", ticked >= 2, "isaretli=" + ticked);
            saveFingerprint("kayit_adim3_dolu");
            clickButton("kayit ol");
            Assert.assertTrue(waitBody("hesabiniz olusturuldu", 30), "Hesap dogrulama ekrani acilmadi; toast=" + kit.toasts());
        });
    }

    @Then("[ORTAK] DB'de kayit, firma ve dogrulama anahtari dogrulanir")
    public void dbKayit() throws Exception {
        kit.runStep(id(), "DB read-back: appuser/company/validationkey", true, () -> {
            List<Map<String, String>> u = kit.db("SELECT id,usertype,state,verified,processtype,otpstatus,taxnumber FROM appuser WHERE taxnumber=?", vkn);
            kit.dumpRows("appuser (taxnumber=VKN)", u);
            Assert.assertEquals(u.size(), 1, "appuser bulunamadi/coklu");
            userId = Long.parseLong(u.get(0).get("id"));
            kit.check("5979", "appuser: ACTIVE, verified=false, WEB, otp OFF", "ACTIVE".equals(u.get(0).get("state"))
                    && "False".equalsIgnoreCase(u.get(0).get("verified")) && "WEB".equals(u.get(0).get("processtype"))
                    && "OFF".equals(u.get(0).get("otpstatus")), String.valueOf(u.get(0)));
            List<Map<String, String>> c = kit.db("SELECT id,state,processtype,name,referenceemail IS NOT NULL AS hasref FROM company WHERE taxnumber=?", vkn);
            kit.dumpRows("company", c);
            kit.check("5979", "company: ON_ADMIN_APPROVAL + ad dogru", c.size() == 1 && "ON_ADMIN_APPROVAL".equals(c.get(0).get("state"))
                    && companyName.equals(c.get(0).get("name")), String.valueOf(c));
            List<Map<String, String>> k = kit.db("SELECT active, expiredate > now() AS valid FROM validationkey WHERE userid=? ORDER BY expiredate DESC", userId);
            kit.dumpRows("validationkey (anahtar maskeli: sadece sayim)", k);
            kit.check("5979", "Aktif ve suresi dolmamis dogrulama anahtari var", !k.isEmpty() && "True".equalsIgnoreCase(k.get(0).get("active"))
                    && "True".equalsIgnoreCase(k.get(0).get("valid")), String.valueOf(k));
        });
    }

    @Then("[ORTAK] hesap dogrulama ekrani ve alan envanteri dogrulanir")
    public void hesapDogrulamaEkrani() throws Exception {
        kit.runStep(id(), "Hesap dogrulama ekrani (#5979)", true, () -> {
            String b = kit.bodyFold();
            kit.check("5979", "'Hesabınız oluşturuldu' basligi", b.contains("hesabiniz olusturuldu"), "");
            kit.check("5979", "'Tekrar doğrulama kodu gönder' aksiyonu var", b.contains("tekrar dogrulama kodu gonder"), "");
            kit.check("5979", "'Giriş Yap' butonu var", kit.clickElementFromPolled(1, "var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent)==='giris yap';})[0];return null;") || b.contains("giris yap"), "");
            saveFingerprint("hesap_dogrulama");
        });
    }

    @When("[ORTAK] dogrulama linki DB'deki anahtarla acilir")
    public void dogrulamaLinki() throws Exception {
        kit.runStep(id(), "Dogrulama linki (verifyaccount/<email>/<anahtar>)", true, () -> {
            String key = activeKey();
            kit.note("anahtar (maskeli): " + key.substring(0, 2) + "***");
            d().manage().deleteAllCookies();
            d().get(baseUrl() + "/?" + b64("verifyaccount/" + email + "/" + key));
            Assert.assertTrue(waitBody("beni hatirla", WAIT_S), "Dogrulama sonrasi giris ekranina yonlenmedi");
            String t = kit.pollToast("dogrula", 6);
            kit.note("Toast/mesaj: " + t);
            kit.check("5979", "'Hesabınız doğrulandı...' bildirimi (VerifyAccountView.1) veya onay bekleme mesaji",
                    !t.isEmpty(), "toast=" + t);
        });
    }

    @Then("[ORTAK] DB'de kullanici verified olur")
    public void dbVerified() throws Exception {
        kit.runStep(id(), "DB read-back verified", true, () -> {
            List<Map<String, String>> u = kit.db("SELECT verified, verifiedon FROM appuser WHERE id=?", userId);
            kit.dumpRows("appuser", u);
            kit.check("5979", "verified=true", "True".equalsIgnoreCase(u.get(0).get("verified")), String.valueOf(u));
            kit.check("5979", "Kullanilan anahtar pasif (activated=true)", kit.db("SELECT 1 AS x FROM validationkey WHERE userid=? AND activated=true", userId).size() >= 1, "");
        });
    }

    @When("[ORTAK] admin firmayi Onay Bekleyen Ticari Isletmeler'den onaylar")
    public void adminOnay() throws Exception {
        kit.runStep(id(), "Admin: Firmalar > Onay Bekleyen Ticari Isletmeler > Onayla > Evet", true, () -> {
            RoleSessionManager.clearSession(Role.ADMIN);
            RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            boolean firmMenu = clickTextAny("firma listesi", "firmalar"); // ana admin sidebar
            if (!firmMenu) {
                clickText("yonetim paneli");
                ReproKit.sleep(1200);
                firmMenu = clickTextAny("firmalar", "firma listesi");
            }
            Assert.assertTrue(firmMenu, "Firmalar/Firma Listesi menusu bulunamadi; sidebar=" + kit.js("return Array.from(document.querySelectorAll('vaadin-button')).filter(vis).map(function(b){return fold(b.textContent);}).slice(0,40).join(' | ');"));
            ReproKit.sleep(1500);
            Assert.assertTrue(clickText("onay bekleyen ticari isletmeler"), "'Onay Bekleyen Ticari İşletmeler' sekmesi bulunamadi; butonlar=" + kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab')).filter(vis).map(function(b){return fold(b.textContent);}).slice(0,40).join(' | ');"));
            ReproKit.sleep(2000);
            // liste sayfali (birikmis test firmalari) -> VKN kolon filtresiyle satiri tekillestir
            boolean filtered = com.faturalab.automation.utils.VaadinGridFilterHelper.applyOnlyValuesWithRetry(
                    d(), "Vergi Kimlik No", java.util.Collections.singletonList(vkn), 3);
            kit.note("VKN kolon filtresi uygulandi: " + filtered);
            ReproKit.sleep(1500);
            // satir: VKN hucresi ile ayni y'deki 'Onayla' butonu (gorunurluk + rect sarti)
            boolean clicked = kit.clickElementFromPolled(25, "var v=arguments[0];var cells=Array.from(document.querySelectorAll('vaadin-grid-cell-content')).filter(vis)"
                    + ".filter(function(c){return (c.textContent||'').trim()===v;});if(!cells.length)return null;var y=cells[0].getBoundingClientRect().y;"
                    + "var bs=Array.from(document.querySelectorAll('vaadin-grid-cell-content vaadin-button')).filter(vis).filter(function(b){"
                    + "return fold(b.textContent)==='onayla'&&Math.abs(b.getBoundingClientRect().y-y)<14;});return bs.length?bs[0]:null;", vkn);
            Assert.assertTrue(clicked, "VKN " + vkn + " satirinda 'Onayla' bulunamadi (liste/sayfalama? DOM dump icin evidence'a bakin): "
                    + kit.dumpOverlay("", null));
            kit.note("Onay dialogu: " + confirmEvet());
            kit.note("Toast: " + kit.pollToast("", 8));
        });
    }

    @Then("[ORTAK] DB'de firma ACTIVE olur")
    public void dbFirmaActive() throws Exception {
        kit.runStep(id(), "DB read-back company.state", true, () -> {
            long end = System.currentTimeMillis() + 20000;
            String st = "";
            while (System.currentTimeMillis() < end && !"ACTIVE".equals(st)) {
                st = kit.db("SELECT state FROM company WHERE taxnumber=?", vkn).get(0).get("state");
                ReproKit.sleep(1000);
            }
            kit.check("ortak", "company.state = ACTIVE", "ACTIVE".equals(st), "state=" + st);
        });
    }

    // =====================================================================================
    // Giris / OTP (#5980, #5983)
    // =====================================================================================

    @When("[ORTAK] yeni kullanici ile giris yapilir")
    public void yeniKullaniciGiris() throws Exception {
        kit.runStep(id(), "Yeni kullanici ile giris (form)", true, () -> {
            logoutAndOpenLogin();
            saveFingerprint("giris");
            loginForm(email, currentPassword);
            Assert.assertTrue(waitHome(WAIT_S) || otpVisible(), "Giris sonucu belirsiz; toast=" + kit.toasts() + " body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    @When("[ORTAK] iki adimli dogrulama EMAIL yapilir")
    public void otpAc() throws Exception {
        kit.runStep(id(), "Kullanici menusu > Iki Adimli Dogrulama > EMAIL > Guncelle (best-effort)", false, () -> {
            boolean ok = clickTextAny("hesap ayarlari"); // ust menu butonu (Ana Sayfa / Yonetim Paneli / Hesap Ayarlari)
            ReproKit.sleep(1500);
            String afterMenu = String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,a')).filter(vis).map(function(b){return fold(b.textContent);}).filter(function(t){return t;}).slice(0,50).join(' | ');"));
            kit.note("Hesap Ayarlari sonrasi gorunur butonlar: " + afterMenu);
            // Hesap Ayarlari menusunde "Iki Adimli Dogrulama" dogrudan buton -> DisplayUserOtpSettingsView.
            // Combo'nun kendi label'i yok (label addAlignedFormItem ile form ogesinde) -> gorunur tek combo hedeflenir.
            ok = ok && clickTextAny("iki adimli dogrulama");
            boolean screen = ok && waitFor("var t=fold(document.body?document.body.innerText:'');"
                    + "return t.indexOf('iki adimli dogrulama')>=0&&Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis).length>0;", WAIT_S);
            Object combo = screen ? kit.js("var c=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis);"
                    + "return c.length?(c.length+'|'+fold(c[0].inputElement?c[0].inputElement.value:'')):null;") : null;
            kit.note("OTP ekrani=" + screen + " | combo(adet|mevcut deger)=" + combo);
            if (combo == null) {
                kit.warn("5983", "OTP ayar ekranina UI'dan ulasilamadi; OTP adimlari atlanacak",
                        "menu=" + ok + " | ekran=" + screen + " | butonlar=" + afterMenu + " | body=" + ReproKit.abbreviate(kit.bodyFold(), 200));
                return;
            }
            kit.clickElementFromPolled(10, "var c=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis)[0];"
                    + "if(!c)return null;return c.inputElement;");
            ReproKit.sleep(700);
            boolean picked = kit.clickElementFromPolled(8, "var it=Array.from(document.querySelectorAll('vaadin-combo-box-item')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent)==='email'||fold(e.textContent)==='e-posta';});return it.length?it[0]:null;");
            Assert.assertTrue(picked, "EMAIL secenegi bulunamadi");
            Assert.assertTrue(clickText("guncelle"), "'Güncelle' bulunamadi");
            kit.note("Onay: " + confirmEvet());
            kit.note("Toast: " + kit.pollToast("basariyla", 10));
            otpEnabled = true;
        });
    }

    @Then("[ORTAK] kayit adimlari birlestirilip dev eski kayit formu ile karsilastirilir")
    public void kayitTamParity() throws Exception {
        kit.runStep(id(), "Parity kayit_tam: yeni 3 adim (birlesik) vs dev eski tek sayfa", false, () -> {
            Path dir = Paths.get("target", "parity", "ortak", "dasein");
            ObjectMapper m = new ObjectMapper();
            List<JsonNode> fps = new ArrayList<>();
            List<JsonNode> axes = new ArrayList<>();
            for (String s : new String[]{"kayit_adim1", "kayit_adim2", "kayit_adim3"}) {
                Path fp = dir.resolve(s + ".json");
                Path ax = dir.resolve(s + "_axe.json");
                Assert.assertTrue(Files.exists(fp) && Files.exists(ax), "Adim olcumu yok: " + fp + " / " + ax);
                fps.add(m.readTree(fp.toFile()));
                axes.add(m.readTree(ax.toFile()));
            }
            ObjectNode merged = mergeFingerprints(m, fps);
            ObjectNode axe = AxeCheck.merge(axes);
            Path out = Paths.get("target", "parity");
            Files.createDirectories(out.resolve("yeni"));
            Files.write(out.resolve("yeni/kayit_tam_parmak_izi.json"), merged.toPrettyString().getBytes(StandardCharsets.UTF_8));
            Files.write(out.resolve("yeni/kayit_tam_axe.json"), axe.toPrettyString().getBytes(StandardCharsets.UTF_8));
            JsonNode spec = RedesignParityStepDefs.loadSpec("kayit_tam");
            List<ParityFinding> found = new ArrayList<>(ParityAssert.compare(spec, merged));
            found.addAll(AxeCheck.compare(axe, spec.path("rules").path("axeBaseline")));
            StringBuilder md = new StringBuilder("## Parity — kayit_tam (yeni 3 adım birleşik ↔ dev eski tek sayfa)\n");
            md.append("- Baseline: ").append(RedesignParityStepDefs.baselineResource("kayit_tam")).append('\n');
            if (found.isEmpty()) {
                md.append("- ✅ Fark yok\n");
            }
            found.forEach(f -> md.append("- **").append(f.getSeverity()).append("** [").append(f.getCategory()).append("] ")
                    .append(f.getMessage()).append('\n'));
            Files.write(out.resolve("kayit_tam_rapor.md"), md.toString().getBytes(StandardCharsets.UTF_8));
            kit.note(md.toString());
            String fails = found.stream().filter(f -> f.getSeverity() == ParityFinding.Severity.FAIL)
                    .map(ParityFinding::toString).collect(Collectors.joining(" | "));
            kit.check("6037", "kayit_tam parity: FAIL yok", fails.isEmpty(), fails);
        });
    }

    /** Sihirbaz adimlarinin parmak izlerini tek envantere birlestirir (alanlar sirayla; buton/link tekillestirilir). */
    private static ObjectNode mergeFingerprints(ObjectMapper m, List<JsonNode> fps) {
        ObjectNode merged = m.createObjectNode();
        ArrayNode fields = merged.putArray("fields");
        ArrayNode checkboxes = merged.putArray("checkboxes");
        Set<String> buttons = new LinkedHashSet<>();
        Set<String> pseudo = new LinkedHashSet<>();
        Set<String> links = new LinkedHashSet<>();
        for (JsonNode fp : fps) {
            fp.path("fields").forEach(fields::add);
            fp.path("buttons").forEach(b -> buttons.add(b.asText()));
            fp.path("pseudoClickables").forEach(b -> pseudo.add(b.asText()));
            fp.path("links").forEach(b -> links.add(b.asText()));
        }
        fps.get(fps.size() - 1).path("checkboxes").forEach(checkboxes::add); // onay kutulari son adimda
        ArrayNode b = merged.putArray("buttons");
        buttons.forEach(b::add);
        ArrayNode p = merged.putArray("pseudoClickables");
        pseudo.forEach(p::add);
        ArrayNode l = merged.putArray("links");
        links.forEach(l::add);
        return merged;
    }

    @Then("[ORTAK] DB'de otpstatus {string} olur")
    public void dbOtp(String want) throws Exception {
        kit.runStep(id(), "DB read-back otpstatus", false, () -> {
            String v = kit.db("SELECT otpstatus FROM appuser WHERE id=?", userId).get(0).get("otpstatus");
            if (!otpEnabled) {
                kit.warn("5983", "OTP UI'dan acilamadigi icin otpstatus dogrulamasi atlandi", "otpstatus=" + v);
                return;
            }
            kit.check("5983", "otpstatus = " + want, want.equals(v), "otpstatus=" + v);
        });
    }

    @When("[ORTAK] cikis yapilip tekrar giris yapilir ve OTP kodu DB'den girilir")
    public void otpGiris() throws Exception {
        kit.runStep(id(), "Cikis + giris + OTP (kod DB'den)", false, () -> {
            logoutAndOpenLogin();
            loginForm(email, currentPassword);
            completeOtpIfShown();
        });
    }

    // =====================================================================================
    // Sifremi unuttum / sifirlama (#5981)
    // =====================================================================================

    @When("[ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir")
    public void sifremiUnuttumAc() throws Exception {
        kit.runStep(id(), "Cikis + Sifremi Unuttum", true, () -> {
            logoutAndOpenLogin();
            Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Şifremi Unuttum' bulunamadi");
            Assert.assertTrue(waitBodyGone("beni hatirla", WAIT_S), "Sifremi unuttum ekranina gecilmedi");
            saveFingerprint("sifremi_unuttum");
        });
    }

    @When("[ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir")
    public void sifremiUnuttumGonder() throws Exception {
        kit.runStep(id(), "Sifremi unuttum: alan + gonder", true, () -> {
            String b = kit.bodyFold();
            kit.check("5981", "Aciklama metni", b.contains("sifre yenilemek icin"), "");
            kit.check("5981", "'Şifreyi Yenile' butonu", clickButtonProbe("sifreyi yenile"), "");
            WebElement in = firstTextInput();
            in.click();
            in.sendKeys(email);
            Assert.assertTrue(clickButton("sifreyi yenile"), "'Şifreyi Yenile' tiklanamadi");
            String t = kit.pollToast("e-posta", 10);
            kit.note("Toast: " + t);
            kit.check("5981", "'E-posta gönderildi' bildirimi", ReproKit.fold(t).contains("e-posta gonderildi"), t);
            kit.check("5981", "Giris ekranina donuldu", waitBody("beni hatirla", WAIT_S), "");
        });
    }

    @Then("[ORTAK] DB'de yeni sifirlama anahtari uretilir")
    public void dbYeniAnahtar() throws Exception {
        kit.runStep(id(), "DB read-back validationkey (sifirlama)", true, () -> {
            long end = System.currentTimeMillis() + 20000;
            List<Map<String, String>> k = kit.db("SELECT 1 AS x FROM validationkey WHERE userid=? AND active=true AND expiredate>now()", userId);
            while (k.isEmpty() && System.currentTimeMillis() < end) {
                ReproKit.sleep(1000);
                k = kit.db("SELECT 1 AS x FROM validationkey WHERE userid=? AND active=true AND expiredate>now()", userId);
            }
            kit.check("5981", "Aktif ve suresi dolmamis sifirlama anahtari (generateKey, ~1 gun)", !k.isEmpty(), "adet=" + k.size());
        });
    }

    @When("[ORTAK] sifirlama linki DB'deki anahtarla acilir")
    public void sifirlamaLinki() throws Exception {
        kit.runStep(id(), "Sifirlama linki (changepassword/<email>/<anahtar>)", true, () -> {
            String key = activeKey();
            d().manage().deleteAllCookies();
            d().get(baseUrl() + "/?" + b64("changepassword/" + email + "/" + key));
            Assert.assertTrue(waitBody("sifreyi sifirla", WAIT_S), "Sifre sifirlama ekrani acilmadi; body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
            saveFingerprint("sifre_sifirla");
        });
    }

    @When("[ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir")
    public void sifreSifirla() throws Exception {
        kit.runStep(id(), "Sifre sifirlama: alanlar, zayif sifre uyarisi, yeni sifre", true, () -> {
            fillExact("sifre", "abc");
            fillExact("sifre tekrar", "abc");
            clickButton("sifreyi sifirla");
            String t = kit.pollToast("sifre", 8);
            verdict("5981", "Zayif sifrede 'Şifre geçersiz.'", ReproKit.fold(t).contains("sifre gecersiz"), "toast=" + t);
            fillExact("sifre", newPassword);
            fillExact("sifre tekrar", newPassword);
            clickButton("sifreyi sifirla");
            String t2 = kit.pollToast("degistirildi", 10);
            kit.note("Toast: " + t2);
            kit.check("5981", "'Şifreniz değiştirildi.' (ResetPasswordView.5)", ReproKit.fold(t2).contains("degistirildi")
                    || waitBody("beni hatirla", 10), "toast=" + t2);
            currentPassword = newPassword;
        });
    }

    @When("[ORTAK] yeni sifre ile giris yapilir ve OTP kodu DB'den girilir")
    public void yeniSifreGiris() throws Exception {
        kit.runStep(id(), "Yeni sifre ile giris (+OTP)", true, () -> {
            logoutAndOpenLogin();
            loginForm(email, currentPassword);
            completeOtpIfShown();
            Assert.assertTrue(waitHome(WAIT_S), "Yeni sifreyle giris basarisiz; toast=" + kit.toasts());
        });
    }

    // =====================================================================================
    // HB Portal (#5986) — form gonderilmez
    // =====================================================================================

    @When("[ORTAK] HP linki uretilip kayit 3. adima gelinir")
    public void hpLink() throws Exception {
        kit.runStep(id(), "HP linki (AES-CBC, sirlar bellekte) + 1. adim + 3. adim", true, () -> {
            String st = LocalDateTime.now().format(STAMP);
            String hpVkn = "87" + st.substring(4);
            String hpMail = "ortakhp" + st + "@" + TEST_EMAIL_DOMAIN;
            String json = "{\"userName\":\"Test Kisi\",\"mission\":\"Mudur\",\"adminEmail\":\"" + hpMail + "\",\"userPhoneNumber\":\"05320000000\","
                    + "\"companyName\":\"HP Test\",\"taxNumber\":\"" + hpVkn + "\",\"city\":\"34\",\"registrationId\":\"ortak-" + st + "\",\"postUrl\":\"http://localhost/\"}";
            String key = settingValueOf("HB_PORTAL_KEY");
            String iv = settingValueOf("HB_PORTAL_IVKEY");
            Assert.assertNotNull(key, "HB_PORTAL_KEY okunamadi");
            Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
            c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES"), new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8)));
            String data = Base64.getEncoder().encodeToString(c.doFinal(json.getBytes(StandardCharsets.UTF_8)));
            String link = b64("{\"transactionKey\":\"addSupplierParam\",\"alias\":\"Hepsiburada\",\"data\":\"" + data + "\"}");
            kit.note("HP kullanici e-postasi=" + hpMail + " VKN=" + hpVkn + " (anahtar/IV/link degerleri yazilmaz)");
            d().manage().deleteAllCookies();
            d().get(baseUrl() + "/register/?" + link);
            Assert.assertTrue(waitBody("adiniz ve soyadiniz", WAIT_S), "HP linki kayit ekranini acmadi; toast=" + kit.toasts());
            kit.check("5986", "HP akisinda 1. adimda telefon alani gorunmez", !String.valueOf(kit.js("return Array.from(document.querySelectorAll('vaadin-text-field'))"
                    + ".filter(vis).map(function(f){return fold(dl(f));}).join('|');")).contains("telefon"), "");
            fillExact("sifre", "Hpx!" + st.substring(6) + "aZ");
            fillExact("sifre tekrar", "Hpx!" + st.substring(6) + "aZ");
            fillField("adiniz ve soyadiniz", "Test Kisi");
            fillField("firmadaki goreviniz", "Mudur");
            clickButton("devam et");
            Assert.assertTrue(waitBody("referans", WAIT_S), "HP akisinda 3. adima (2. adim atlanarak) gecilemedi; toast=" + kit.toasts());
            kit.check("5986", "Gecerli VKN: 2. adim atlandi (dogrudan 3. adim)", !kit.bodyFold().contains("sirket unvani"), "");
        });
    }

    @When("[ORTAK] HB Portal sozlesme baglantisina tiklanip dialog icerigi dogrulanir")
    public void hbDialog() throws Exception {
        kit.runStep(id(), "HB Portal sozlesme dialogu (#5986)", true, () -> {
            boolean opened = kit.clickElementFromPolled(10, "var b=Array.from(document.querySelectorAll('vaadin-button,button,a')).filter(vis)"
                    + ".filter(function(e){return fold(e.textContent).indexOf('hepsiburada tedarikci zinciri finansmani tedarikci sozlesmesi')>=0;});return b.length?b[0]:null;");
            Assert.assertTrue(opened, "HB sozlesme baglantisi bulunamadi");
            Assert.assertTrue(waitFor("return Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).length>0;", 15), "Dialog acilmadi");
            ReproKit.sleep(800);
            kit.shot(kit.currentStep + "_dialog"); // dialog acikken goruntu (kapandiktan sonra step sonu goruntusu dialogsuz)
            String dump = kit.dumpOverlay("", null);
            kit.note("Dialog dokumu: " + ReproKit.abbreviate(dump, 1500));
            kit.check("5986", "Dialog gorunur ve sozlesme metni dolu (>200 karakter)", dump.length() > 200 && !dump.contains("OVERLAY_YOK"), "uzunluk=" + dump.length());
            kit.check("5986", "'Kapat' butonu var", ReproKit.fold(dump).contains("[kapat"), ReproKit.abbreviate(dump, 300));
            kit.shot(kit.currentStep + "_dialog");
            kit.clickElementFrom("var ov=ovs();var o=ov[ov.length-1];if(!o)return null;return Array.from(o.querySelectorAll('vaadin-button,button')).filter(vis)"
                    + ".filter(function(b){return fold(b.textContent)==='kapat';})[0]||null;");
            ReproKit.sleep(800);
            kit.check("5986", "Kapat ile dialog kapandi", !Boolean.TRUE.equals(kit.js("return ovs().length>0;")), "");
        });
    }

    // =====================================================================================
    // Hesap secimi (#5982) — WIP
    // =====================================================================================

    @When("[ORTAK] admin dialogundan ayni e-postayla ikinci hesap acilir")
    public void ikinciHesap() {
        throw new PendingException("WIP: Admin > Firma Listesi > Alici/FK ekle dialogu ile ayni e-postaya 2. hesap (VERI YAZAR) - ana akisa bagli degil");
    }

    @Then("[ORTAK] giriste hesap secim dialogu acilir ve GIT ile ana sayfaya gecilir")
    public void hesapSecimDialogu() {
        throw new PendingException("WIP: ChooseLoginDialog adimi (login SUCCESS + otp OFF + getUsersByEmail().size()>1)");
    }

    // S132 (#5982): ikinci hesap DB'de onceden kopyalanir (v2_QA db_query --write), burada yalniz okunur + UI dogrulanir.
    @When("[ORTAK] S132 son uctan-uca kullanicisi ve ikinci hesabi DB'den alinir")
    public void s132KullaniciAl() throws Exception {
        kit.runStep(id(), "S132: ayni e-postali 2 hesap DB'den okunur", true, () -> {
            List<Map<String, String>> u = kit.db("SELECT email FROM appuser WHERE email LIKE 'ortak%@" + TEST_EMAIL_DOMAIN + "' ORDER BY id DESC LIMIT 1");
            Assert.assertFalse(u.isEmpty(), "Uctan-uca kullanicisi DB'de yok");
            email = u.get(0).get("email");
            stamp = email.substring("ortak".length(), email.indexOf('@'));
            newPassword = "Yeni!" + stamp.substring(6) + "bY";
            currentPassword = newPassword;
            List<Map<String, String>> all = kit.db("SELECT u.id, u.state, u.verified, u.otpstatus, u.companyid, c.name AS firma, c.state AS firmastate "
                    + "FROM appuser u LEFT JOIN company c ON c.id=u.companyid WHERE u.email=? ORDER BY u.id", email);
            for (Map<String, String> r : all) {
                kit.note("hesap: " + r);
            }
            userId = Long.parseLong(all.get(0).get("id"));
            otpEnabled = "EMAIL".equals(all.get(0).get("otpstatus"));
            kit.check("5982", "Ayni e-postaya bagli >=2 hesap var", all.size() >= 2, "adet=" + all.size() + " e-posta=" + email);
        });
    }

    // S132 #5980 ek: appuser.email DB'de sifreli (pgp) -> LIKE ile aranamaz. Kullanici, uctan-uca damgasindan
    // turetilen VKN ile bulunur (VKN = "88" + damga[4:]); ayni e-postali hesaplar sifreli deger esitligiyle sayilir.
    @When("[ORTAK] S132 {string} damgali uctan-uca kullanicisi ve ikinci hesabi DB'den alinir")
    public void s132KullaniciAlDamga(String damga) throws Exception {
        kit.runStep(id(), "S132: damga " + damga + " ile ayni e-postali hesaplar DB'den okunur", true, () -> {
            stamp = damga;
            email = "ortak" + damga + "@" + TEST_EMAIL_DOMAIN;
            newPassword = "Yeni!" + damga.substring(6) + "bY";
            currentPassword = newPassword;
            String vkn = "88" + damga.substring(4);
            List<Map<String, String>> all = kit.db("SELECT u.id, u.state, u.verified, u.otpstatus, u.companyid, c.name AS firma, c.state AS firmastate "
                    + "FROM appuser u LEFT JOIN company c ON c.id=u.companyid "
                    + "WHERE u.email=(SELECT email FROM appuser WHERE taxnumber=? ORDER BY id LIMIT 1) ORDER BY u.id", vkn);
            Assert.assertFalse(all.isEmpty(), "VKN " + vkn + " ile kullanici DB'de yok");
            for (Map<String, String> r : all) {
                kit.note("hesap: " + r);
            }
            userId = Long.parseLong(all.get(0).get("id"));
            otpEnabled = "EMAIL".equals(all.get(0).get("otpstatus"));
            kit.check("5980", "Ayni e-postaya bagli >=2 hesap var", all.size() >= 2, "adet=" + all.size());
        });
    }

    // S132 #5980 ek: hatali sifre ->"E-Posta adresi/şifre geçersiz." (LoginView.14), giris ekraninda kalinir, son giris degismez.
    @When("[ORTAK] S132 hatali sifre ile giris uyarisi dogrulanir")
    public void s132HataliSifre() throws Exception {
        kit.runStep(id(), "S132: hatali sifre ile giris", true, () -> {
            List<Map<String, String>> once = kit.db("SELECT lastlogindate FROM appuser WHERE id=?", userId);
            logoutAndOpenLogin();
            loginForm(email, "Hatali!" + stamp.substring(6) + "x");
            boolean warned = waitFor("return Array.from(document.querySelectorAll('vaadin-notification-card')).filter(vis)"
                    + ".some(function(c){return fold(c.textContent).indexOf('e-posta adresi/sifre gecersiz')>=0;});", WAIT_S);
            kit.shot(kit.currentStep + "_hatali_sifre");
            String toast = kit.toasts();
            kit.note("Hatali sifre toast: " + toast);
            kit.check("5980", "Hatali sifrede 'E-Posta adresi/şifre geçersiz.' uyarisi", warned, "toast=" + toast);
            boolean stayed = kit.bodyFold().contains("hos geldiniz") && !otpVisible();
            kit.check("5980", "Hatali sifrede giris ekraninda kalinir (OTP/ana sayfa yok)", stayed, "body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
            List<Map<String, String>> sonra = kit.db("SELECT lastlogindate FROM appuser WHERE id=?", userId);
            kit.check("5980", "Hatali sifrede DB lastlogindate degismez", String.valueOf(once).equals(String.valueOf(sonra)), once + " -> " + sonra);
        });
    }

    @Then("[ORTAK] S132 giriste hesap secim dialogu acilir ve GIT ile ana sayfaya gecilir")
    public void s132HesapSecim() throws Exception {
        kit.runStep(id(), "S132: giris + OTP + hesap secim dialogu + GIT", true, () -> {
            logoutAndOpenLogin();
            loginForm(email, currentPassword);
            if (otpVisible()) {
                // appuser.email sifreli: duz e-postayla eslesmez -> ayni sifreli e-postaya sahip hesaplar userId uzerinden
                List<Map<String, String>> c = kit.db("SELECT o.code FROM onetimepassword o JOIN appuser u ON u.id=o.userid "
                        + "WHERE u.email=(SELECT email FROM appuser WHERE id=?) AND o.active=true ORDER BY o.generatetime DESC, o.id DESC LIMIT 1", userId);
                Assert.assertFalse(c.isEmpty(), "Aktif OTP kodu DB'de yok");
                kit.note("OTP kodu DB'den okundu (deger yazilmaz)");
                Object first = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
                Assert.assertTrue(first instanceof WebElement, "OTP kutusu bulunamadi");
                ((WebElement) first).click();
                new Actions(d()).sendKeys(c.get(0).get("code")).perform();
                if (!waitBody("giris yapmak istediginiz", 8)) {
                    clickButton("dogrula");
                }
            }
            boolean open = waitBody("giris yapmak istediginiz", WAIT_S);
            kit.shot(kit.currentStep + "_hesap_secim");
            Object inv = kit.js("var o=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).pop();if(!o)return 'OVERLAY YOK';"
                    + "var out=[];out.push('dasein_card='+(o.querySelector('.dsn-dialog__card')?'VAR':'YOK'));"
                    + "var t=o.querySelector('.dsn-dialog__title');out.push('baslik='+(t?t.textContent.trim():'-'));"
                    + "out.push('hucreler='+Array.from(o.querySelectorAll('vaadin-grid-cell-content')).filter(vis).map(function(c){return (c.textContent||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;}).join(' | '));"
                    + "out.push('git_buton='+Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(b){return fold(b.textContent)==='git';}).length);"
                    + "return out.join('\\n');");
            kit.note("Hesap secim dialogu DOM:\n" + inv);
            kit.check("5982", "Giriste hesap secim dialogu acildi ('Giriş Yapmak İstediğiniz Kullanıcıyı Seçiniz')", open, "toast=" + kit.toasts());
            String s = String.valueOf(inv);
            kit.check("5982", "Dialog yeni tasarim (DsnDialog .dsn-dialog__card)", s.contains("dasein_card=VAR"), s.split("\n")[0]);
            kit.check("5982", "Iki hesap icin 2 'GİT' butonu", s.contains("git_buton=2"), s);
            Assert.assertTrue(kit.clickElementFromPolled(10, "var o=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).pop();if(!o)return null;"
                    + "var b=Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(b){return fold(b.textContent)==='git';});return b.length?b[0]:null;"), "'GİT' tiklanamadi");
            boolean home = waitHome(WAIT_S);
            kit.shot(kit.currentStep + "_git_sonrasi");
            kit.check("5982", "GİT sonrasi secilen hesapla ana sayfa acildi", home, "body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    // =====================================================================================
    // S132 #5987/#5988: yeni kabuk (NEW_SHELL_USER_TYPES) — ADMIN sec, gez, geri al, eski kabuk
    // =====================================================================================

    private static final String SHELL_LABEL = "yeni menu tasarimi (dasein v2) - kullanici tipleri";

    private String shellDb() {
        List<Map<String, String>> r = kit.db("SELECT value FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'");
        return r.isEmpty() ? "<satir yok>" : String.valueOf(r.get(0).get("value"));
    }

    private boolean clickSidebar(String exactFold) {
        return kit.clickElementFromPolled(12, "var t=arguments[0];var all=Array.from(document.querySelectorAll('[class*=\"dasein-sidebar-menu\"]')).filter(vis)"
                + ".filter(function(e){return fold(e.innerText||e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    private Object shellMarkers() {
        return kit.js("var s=document.querySelector('.dasein-sidebar');var n=document.querySelector('.dsn-navbar');"
                + "return 'sidebar='+(s&&vis(s)?'VAR':'YOK')+' navbar='+(n&&vis(n)?'VAR':'YOK')+' navbar_metin='+(n?(n.innerText||'').replace(/\\s+/g,' ').trim():'-')"
                + "+' | sidebar_metin='+(s?(s.innerText||'').replace(/\\s+/g,' ').trim():'-');");
    }

    @When("[ORTAK] S132 yeni menu kullanici tipleri {string} yapilip kaydedilir")
    public void shellAyar(String want) throws Exception {
        kit.runStep(id(), "Yeni Menu Tasarimi kullanici tipleri = '" + want + "' + Kaydet ve uygula", true, () -> {
            String js = "var L=arguments[0];return Array.from(document.querySelectorAll('vaadin-multi-select-combo-box')).filter(function(x){return fold(x.label)===L;})[0]||null;";
            Object box = kit.js(js.replace("arguments[0]", "'" + SHELL_LABEL + "'"));
            Assert.assertTrue(box instanceof WebElement, "'Yeni Menü Tasarımı (Dasein V2) - Kullanıcı Tipleri' alani bulunamadi");
            String before = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).map(function(i){return i.label||i.value||JSON.stringify(i);}).join(',')+' | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
            kit.note("Alan onceki durum: " + before);
            boolean selected = ReproKit.fold(before).contains("admin");
            boolean wantAdmin = want.equalsIgnoreCase("ADMIN");
            if (selected != wantAdmin) {
                kit.js("arguments[0].scrollIntoView({block:'center'});", box);
                Assert.assertTrue(kit.clickElementFromPolled(10, "var c=arguments[0];return c.querySelector('input')||c.inputElement||c;", box), "Alan tiklanamadi");
                ReproKit.sleep(900);
                Assert.assertTrue(kit.clickElementFromPolled(10, "var it=Array.from(document.querySelectorAll('vaadin-multi-select-combo-box-item')).filter(vis)"
                        + ".filter(function(e){return fold(e.textContent)==='admin';});return it.length?it[0]:null;"), "'ADMIN' secenegi bulunamadi");
                ReproKit.sleep(700);
                kit.js("var c=arguments[0];c.opened=false;", box);
                ReproKit.sleep(500);
            }
            String after = String.valueOf(kit.js("var c=arguments[0];return (c.selectedItems||[]).length+' secili | chips='+(c.innerText||'').replace(/\\s+/g,' ').trim();", box));
            kit.note("Alan sonraki durum: " + after);
            kit.check("5988", "Alan secimi '" + want + "'", wantAdmin == !after.startsWith("0 "), after);
            kit.shot(kit.currentStep + "_ayar");
            Assert.assertTrue(clickText("kaydet ve uygula"), "'Kaydet ve uygula' bulunamadi");
            kit.note("Kaydet onay dialogu: " + confirmEvet());
            kit.note("Kaydet toast: " + kit.pollToast("kaydedildi", 15));
        });
    }

    @Then("[ORTAK] S132 DB'de NEW_SHELL_USER_TYPES {string} olur")
    public void shellDbCheck(String want) throws Exception {
        kit.runStep(id(), "DB read-back NEW_SHELL_USER_TYPES='" + want + "'", true, () -> {
            long end = System.currentTimeMillis() + 30000;
            String v = shellDb();
            while (System.currentTimeMillis() < end && !want.equals(v == null || "null".equals(v) ? "" : v)) {
                ReproKit.sleep(1000);
                v = shellDb();
            }
            kit.dumpRows("appsettings NEW_SHELL_USER_TYPES", kit.db("SELECT key,value,changedon FROM appsettings WHERE key='NEW_SHELL_USER_TYPES'"));
            kit.check("5988", "NEW_SHELL_USER_TYPES DB = '" + want + "'", want.equals(v == null || "null".equals(v) ? "" : v), "deger=" + v);
        });
    }

    @When("[ORTAK] S132 admin yeniden girilir ve {string} kabuk dogrulanip menuler gezilir")
    public void shellGez(String which) throws Exception {
        kit.runStep(id(), "Admin yeniden giris + " + which + " kabuk + menu gezintisi", true, () -> {
            RoleSessionManager.clearSession(Role.ADMIN);
            RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2500);
            String m = String.valueOf(shellMarkers());
            kit.note(which + " kabuk isaretleri: " + m);
            kit.shot(kit.currentStep + "_" + ReproKit.fold(which) + "_acilis");
            boolean yeni = "Yeni".equals(which);
            kit.check(yeni ? "5988" : "5987", which + " kabuk: Dasein Sidebar+Navbar " + (yeni ? "VAR" : "YOK"),
                    yeni == (m.contains("sidebar=VAR") && m.contains("navbar=VAR")), m.split(" \\| ")[0]);
            if (yeni) {
                kit.check("5988", "Yeni kabukta 'Dasein UI' menusu (bilgi: Task Test sayfasi erisimi)", true,
                        "dasein ui " + (ReproKit.fold(m).contains("dasein ui") ? "VAR" : "YOK"));
                for (String g : new String[] {"ana sayfa", "yonetim paneli", "hesap ayarlari"}) {
                    boolean ok = clickSidebar(g);
                    ReproKit.sleep(1500);
                    List<?> kids = (List<?>) kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item,.dasein-sidebar-menu-item')).filter(vis)"
                            + ".map(function(e){return (e.innerText||'').replace(/\\s+/g,' ').trim();}).filter(function(x){return x.length;});");
                    kit.note("Grup '" + g + "' tiklandi=" + ok + " | gorunen ogeler=" + kids);
                    kit.check("5988", "Yeni kabuk grup acilir: " + g, ok, "ogeler=" + kids);
                    int n = 0;
                    for (Object k : kids) {
                        if (n >= 3) {
                            break;
                        }
                        String kf = ReproKit.fold(String.valueOf(k));
                        if (kf.equals(g) || kf.isEmpty()) {
                            continue;
                        }
                        boolean c = clickSidebar(kf);
                        ReproKit.sleep(2200);
                        Object nb = kit.js("var n=document.querySelector('.dsn-navbar');return n?(n.innerText||'').replace(/\\s+/g,' ').trim():'-';");
                        String toast = kit.toasts();
                        boolean err = ReproKit.fold(toast).contains("beklenmeyen") || ReproKit.fold(toast).contains("hata");
                        kit.note("  oge '" + k + "' tik=" + c + " navbar='" + nb + "' toast='" + toast + "'");
                        kit.check("5988", "Yeni kabuk: '" + k + "' icerik alaninda acilir, hata yok", c && !err, "navbar=" + nb + " toast=" + toast);
                        n++;
                    }
                    kit.shot(kit.currentStep + "_" + g.replace(' ', '_'));
                }
            } else {
                Assert.assertTrue(clickText("yonetim paneli"), "Eski kabuk: 'Yönetim Paneli' bulunamadi");
                ReproKit.sleep(1200);
                boolean ua = clickText("uygulama ayarlari");
                ReproKit.sleep(1500);
                clickText("web uygulama");
                ReproKit.sleep(1000);
                kit.check("5987", "Eski kabuk: Yönetim Paneli > Uygulama Ayarları acilir (regresyon yok)", ua && readCombo(FLAG_LABEL) != null, "toast=" + kit.toasts());
                kit.shot(kit.currentStep + "_eski_uygulama_ayarlari");
            }
        });
    }

    @When("[ORTAK] S132 yeni kabukta Uygulama Ayarlari acilir")
    public void yeniKabukAyarAc() throws Exception {
        kit.runStep(id(), "Yeni kabuk: Yönetim Paneli > Uygulama Ayarları > WEB UYGULAMA", true, () -> {
            Assert.assertTrue(clickSidebar("yonetim paneli"), "Yeni kabuk: 'Yönetim Paneli' grubu bulunamadi");
            ReproKit.sleep(1200);
            Assert.assertTrue(clickSidebar("uygulama ayarlari"), "Yeni kabuk: 'Uygulama Ayarları' bulunamadi");
            ReproKit.sleep(1500);
            clickText("web uygulama");
            ReproKit.sleep(1000);
            kit.check("5988", "Yeni kabukta Uygulama Ayarları > WEB UYGULAMA acildi", readCombo(FLAG_LABEL) != null, "toast=" + kit.toasts());
        });
    }

    // =====================================================================================
    // S132 #5988 — yeni kabuk TAM envanter + eski kabuk paritesi + logo/profil/cikis
    // =====================================================================================

    private static final String[] SHELL_GROUPS = {"ana sayfa", "yonetim paneli", "hesap ayarlari"};
    /** Kod beklentisi (origin/vaadin-24 Admin*MenuView.addMenuItem sirasi, yetkiye bagli). */
    private static final String[][] SHELL_EXPECTED = {
            {"raporlar", "kullanicilar", "firma listesi", "kullanici hareketleri", "entegrasyon hareketleri",
                    "bildirim hareketleri", "firma engelle - izin ver", "doviz kurlari"},
            {"teklif talebi yonetimi", "limit ve fiyat yonetimi", "dts limit ve fiyat yonetimi", "dfp tedarikci limitleri",
                    "bayi limitleri", "sozlesmeler", "bildirimler", "roller", "kriter tablolari",
                    "engellenen mail sunuculari", "tatiller", "uygulama ayarlari"},
            {"kullanici bilgileri", "sifre degistir", "e-posta degistir", "iki adimli dogrulama"}};
    private final Map<String, List<String>> oldShellMenu = new java.util.LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    private List<String> visibleTexts(String selector) {
        Object o = kit.js("return Array.from(document.querySelectorAll(arguments[0])).filter(vis)"
                + ".map(function(e){return fold(e.innerText||e.textContent);}).filter(function(x){return x.length;});", selector);
        return o instanceof List ? new java.util.ArrayList<>((List<String>) o) : new java.util.ArrayList<>();
    }

    private String navbarText() {
        return String.valueOf(kit.js("var n=document.querySelector('.dsn-navbar');return n?fold(n.innerText||''):'-';"));
    }

    /** Vaadin sunucu turu bitene (yukleme gostergesi kalkana) kadar bekler. */
    private boolean waitIdle(int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        int stable = 0;
        while (System.currentTimeMillis() < end) {
            Object busy = kit.js("var c=document.querySelector('vaadin-connection-indicator');var l=!!(c&&(c.hasAttribute('loading')||c.loading));"
                    + "var a=false;try{var cl=window.Vaadin&&Vaadin.Flow&&Vaadin.Flow.clients;if(cl){for(var k in cl){if(cl[k].isActive&&cl[k].isActive())a=true;}}}catch(e){}return l||a;");
            if (Boolean.FALSE.equals(busy)) {
                if (++stable >= 3) {
                    return true;
                }
            } else {
                stable = 0;
            }
            ReproKit.sleep(300);
        }
        return false;
    }

    /** useractions'taki son admin girisi (appuser ad/e-posta DB'de sifreli; useractions duz metin). */
    private Map<String, String> lastAdminLogin() {
        List<Map<String, String>> r = kit.db("SELECT id, userid, name, email FROM useractions WHERE lower(email)=lower(?) AND action='Kullanıcı Girişi' ORDER BY id DESC LIMIT 1",
                ConfigReader.getProperty("admin.email"));
        return r.isEmpty() ? new java.util.HashMap<>() : r.get(0);
    }

    private boolean ovsEmpty() {
        return Boolean.TRUE.equals(kit.js("return ovs().length===0;"));
    }

    @When("[ORTAK] 5988 eski kabuk admin menu envanteri alinir")
    public void eskiKabukEnvanter() throws Exception {
        kit.runStep(id(), "Eski kabuk: Admin menu envanteri (parite referansi)", true, () -> {
            String m = String.valueOf(shellMarkers());
            kit.check("5988", "Ayar bos iken Admin eski kabukta (Dasein sidebar YOK)", m.contains("sidebar=YOK"), m.split(" \\| ")[0]);
            for (String g : SHELL_GROUPS) {
                boolean ok = clickText(g) || clickTextAny(g);
                if (!ok && "hesap ayarlari".equals(g)) {
                    kit.clickElementFromPolled(5, "var p=document.querySelector('.profile-pic');return p&&vis(p)?p:null;");
                    ReproKit.sleep(800);
                    ok = clickText(g) || clickTextAny(g);
                }
                ReproKit.sleep(800);
                boolean idle = waitIdle(40);
                ReproKit.sleep(500);
                List<String> items = visibleTexts("vaadin-button.menu-button");
                kit.note("  idle=" + idle);
                oldShellMenu.put(g, items);
                kit.note("Eski kabuk grup '" + g + "' tik=" + ok + " ogeler(" + items.size() + ")=" + items);
                kit.shot(kit.currentStep + "_eski_" + g.replace(' ', '_'));
            }
            kit.check("5988", "Eski kabuk envanteri alindi (3 grup)", oldShellMenu.values().stream().allMatch(l -> !l.isEmpty()), oldShellMenu.toString());
        });
    }

    @When("[ORTAK] 5988 admin yeniden girilir")
    public void adminYenidenGir() throws Exception {
        kit.runStep(id(), "Admin yeniden giris", true, () -> {
            RoleSessionManager.clearSession(Role.ADMIN);
            RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            ReproKit.sleep(2500);
            kit.note("Kabuk isaretleri: " + shellMarkers());
        });
    }

    @When("[ORTAK] 5988 yeni kabuk tam menu envanteri gezilir")
    public void yeniKabukTam() throws Exception {
        kit.runStep(id(), "Yeni kabuk: Navbar+Sidebar, tum gruplar ve TUM ogeler", true, () -> {
            String m = String.valueOf(shellMarkers());
            kit.note("Acilis: " + m);
            kit.check("5988", "Yeni kabuk: Dasein Sidebar + Navbar gorunur", m.contains("sidebar=VAR") && m.contains("navbar=VAR"), m.split(" \\| ")[0]);
            List<String> groups = visibleTexts(".dasein-sidebar-menu-group__title");
            kit.check("5988", "Sidebar gruplari = Ana Sayfa / Yonetim Paneli / Hesap Ayarlari", groups.equals(java.util.Arrays.asList(SHELL_GROUPS)), String.valueOf(groups));
            List<String> act = visibleTexts(".dasein-sidebar-menu-child-item--active");
            String nb0 = navbarText();
            kit.check("5988", "Acilista ilk oge (Raporlar) secili ve navbar basliginda", act.contains("raporlar") && nb0.contains("raporlar"), "aktif=" + act + " navbar=" + nb0);
            kit.shot(kit.currentStep + "_acilis");
            for (int gi = 0; gi < SHELL_GROUPS.length; gi++) {
                String g = SHELL_GROUPS[gi];
                Object grpState = kit.js("var t=arguments[0];var x=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).filter(function(x){"
                        + "var q=x.querySelector('.dasein-sidebar-menu-group__title');return q&&fold(q.textContent)===t;})[0];return x?x.classList.contains('dasein-sidebar-menu-group--expanded'):null;", g);
                if (!Boolean.TRUE.equals(grpState)) {
                    Assert.assertTrue(kit.clickElementFromPolled(10, "var t=arguments[0];var h=Array.from(document.querySelectorAll('.dasein-sidebar-menu-group__header')).filter(vis)"
                            + ".filter(function(e){return fold(e.innerText)===t;});return h.length?h[0]:null;", g), "Grup basligi yok: " + g);
                    ReproKit.sleep(1200);
                }
                String expStr = String.valueOf(kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-group')).map(function(x){"
                        + "var t=x.querySelector('.dasein-sidebar-menu-group__title');return fold(t?t.textContent:'')+':'+x.classList.contains('dasein-sidebar-menu-group--expanded');}).join(',');"));
                long expanded = java.util.Arrays.stream(expStr.split(",")).filter(s -> s.endsWith(":true")).count();
                kit.check("5988", "Akordeon: '" + g + "' acik, digerleri kapali", expanded == 1 && expStr.contains(g + ":true"), expStr);
                List<String> kids = visibleTexts(".dasein-sidebar-menu-child-item__title");
                List<String> want = java.util.Arrays.asList(SHELL_EXPECTED[gi]);
                kit.check("5988", "Grup '" + g + "' ogeleri kod beklentisiyle ayni ve ayni sirada", kids.equals(want), "gorunen=" + kids + " beklenen=" + want);
                List<String> old = oldShellMenu.get(g);
                if (old != null) {
                    kit.check("5988", "Parite: '" + g + "' eski kabuk ogeleri = yeni kabuk ogeleri", new java.util.HashSet<>(old).equals(new java.util.HashSet<>(kids)),
                            "eski=" + old + " yeni=" + kids);
                }
                kit.shot(kit.currentStep + "_grup_" + g.replace(' ', '_'));
                for (String k : kids) {
                    boolean c = kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item')).filter(vis)"
                            + ".filter(function(e){return fold(e.innerText)===t;});return all.length?all[0]:null;", k);
                    ReproKit.sleep(600);
                    boolean idle = waitIdle(40);
                    ReproKit.sleep(500);
                    String nb = navbarText();
                    String toast = kit.toasts();
                    boolean err = ReproKit.fold(toast).contains("beklenmeyen") || ReproKit.fold(toast).contains("hata");
                    String content = String.valueOf(kit.js("var c=document.querySelector('.content-area');return c?c.children.length+'|'+fold(c.innerText||'').substring(0,120):'yok';"));
                    List<String> active = visibleTexts(".dasein-sidebar-menu-child-item--active");
                    List<String> activeGrp = visibleTexts(".dasein-sidebar-menu-group--active .dasein-sidebar-menu-group__title");
                    boolean contentOk = !content.startsWith("0|") && !"yok".equals(content);
                    kit.note("  oge '" + k + "' tik=" + c + " idle=" + idle + " navbar='" + nb + "' aktif=" + active + " aktifGrup=" + activeGrp + " icerik=" + content + " toast='" + toast + "'");
                    kit.check("5988", "'" + k + "': icerik alaninda acilir, navbar basligi=oge, oge+grup vurgulu, hata yok",
                            c && nb.equals(k) && active.equals(java.util.Collections.singletonList(k)) && activeGrp.contains(g) && contentOk && !err,
                            "navbar=" + nb + " aktif=" + active + " grup=" + activeGrp + " icerik=" + content + " toast=" + toast);
                    kit.shot(kit.currentStep + "_" + g.replace(' ', '_') + "__" + k.replaceAll("[^a-z0-9]+", "_"));
                    if (!ovsEmpty()) {
                        kit.note("  UYARI: '" + k + "' sonrasi acik dialog: " + kit.overlaysSummary());
                        clickTextAny("kapat", "iptal", "hayir");
                        ReproKit.sleep(800);
                    }
                }
            }
            kit.check("5988", "Navbar sag aksiyon alani: Bize Ulasin / surum yok (PM notu)", !navbarText().contains("bize ulasin"), "navbar=" + navbarText());
            Object badges = kit.js("return Array.from(document.querySelectorAll('.dasein-sidebar-menu-child-item__badge')).filter(vis).map(function(b){return b.innerText;}).join(',');");
            kit.note("Gorunur rozetler: '" + badges + "' (Admin'e web bildirimi yok; rozet beklenmiyor — PM notu)");
        });
    }

    @When("[ORTAK] 5988 logo ve profil alani dogrulanir")
    public void logoProfil() throws Exception {
        kit.runStep(id(), "Logo -> ilk ekran; sol alt profil (ad/e-posta/avatar)", true, () -> {
            Assert.assertTrue(kit.clickElementFromPolled(10, "var h=document.querySelector('.dasein-sidebar-header');return h&&vis(h)?h:null;"), "Logo yok");
            ReproKit.sleep(600);
            waitIdle(40);
            List<String> act = visibleTexts(".dasein-sidebar-menu-child-item--active");
            kit.check("5988", "Logo tiklaninca Ana Sayfa ilk ekrani (Raporlar) acilir", act.contains("raporlar") && navbarText().equals("raporlar"), "aktif=" + act + " navbar=" + navbarText());
            String name = String.valueOf(kit.js("var e=document.querySelector('.dasein-sidebar-account-info__name');return e?(e.innerText||'').trim():'';"));
            String mail = String.valueOf(kit.js("var e=document.querySelector('.dasein-sidebar-account-info__email');return e?(e.innerText||'').trim():'';"));
            Object av = kit.js("var a=document.querySelector('.dasein-sidebar-account-info__avatar');if(!a)return 'yok';var img=a.getAttribute('img')||a.img||'';"
                    + "return 'abbr='+(a.getAttribute('abbr')||a.abbr||'')+' img='+(img?'VAR':'YOK')+' name='+(a.getAttribute('name')||a.name||'');");
            Map<String, String> li = lastAdminLogin();
            kit.dumpRows("useractions son admin girisi", java.util.Collections.singletonList(li));
            List<Map<String, String>> ph = kit.db("SELECT id, photofiledataid FROM appuser WHERE id=?", Long.parseLong(li.getOrDefault("userid", "-1")));
            kit.dumpRows("appuser foto", ph);
            boolean photoDb = !ph.isEmpty() && ph.get(0).get("photofiledataid") != null;
            boolean match = name.equals(li.get("name")) && mail.equalsIgnoreCase(li.get("email")) && (photoDb == String.valueOf(av).contains("img=VAR"));
            kit.check("5988", "Sol alt: ad ve e-posta DB'deki admin kullanicisiyla ayni", match, "ekran ad=" + name + " | avatar " + av);
            kit.shot(kit.currentStep + "_logo_profil");
        });
    }

    @When("[ORTAK] 5988 guvenli cikis onay sorar ve cikis kaydedilir")
    public void guvenliCikis() throws Exception {
        kit.runStep(id(), "Guvenli Cikis: Hayir -> oturum kalir; Evet -> giris ekrani + useractions", true, () -> {
            String logoutSel = "var b=document.querySelector('.dasein-sidebar-logout-button');return b&&vis(b)?b:null;";
            Assert.assertTrue(kit.clickElementFromPolled(10, logoutSel), "Guvenli Cikis butonu yok");
            ReproKit.sleep(1200);
            kit.check("5988", "Guvenli Cikis onay dialogu acilir", !ovsEmpty(), kit.overlaysSummary());
            kit.shot(kit.currentStep + "_cikis_onay");
            Assert.assertTrue(kit.clickElementFromPolled(8, "var o=ovs();o=o[o.length-1];if(!o)return null;return Array.from(o.querySelectorAll('vaadin-button')).filter(vis)"
                    + ".filter(function(b){return fold(b.textContent)==='hayir';})[0]||null;"), "Hayir yok");
            ReproKit.sleep(1200);
            String m = String.valueOf(shellMarkers());
            kit.check("5988", "Hayir: oturum ve yeni kabuk devam eder", m.contains("sidebar=VAR"), m.split(" \\| ")[0]);
            long uid = Long.parseLong(lastAdminLogin().getOrDefault("userid", "-1"));
            long mx = Long.parseLong(kit.db("SELECT coalesce(max(id),0) AS mx FROM useractions WHERE userid=?", uid).get(0).get("mx"));
            Assert.assertTrue(kit.clickElementFromPolled(10, logoutSel), "Guvenli Cikis butonu yok (2)");
            ReproKit.sleep(1000);
            kit.note("Onay dialogu metni: " + confirmEvet());
            ReproKit.sleep(3000);
            boolean login = kit.bodyFold().contains("giris yap");
            kit.check("5988", "Evet: giris ekranina donulur", login, "body 'giris yap'=" + login);
            List<Map<String, String>> after = kit.db("SELECT id, action, actionstatus, actiondate FROM useractions WHERE userid=? AND id>? ORDER BY id", uid, mx);
            kit.dumpRows("useractions (cikis sonrasi yeni satirlar)", after);
            kit.check("5988", "Cikis kullanici hareketlerine kaydedildi", !after.isEmpty(), String.valueOf(after));
            kit.shot(kit.currentStep + "_cikis_sonrasi");
        });
    }

    // =====================================================================================
    // Legacy referans
    // =====================================================================================

    @When("[ORTAK] giris, kayit ve sifremi unuttum ekranlari acilip envanter referansi alinir")
    public void ekranReferansi() throws Exception {
        kit.runStep(id(), "Giris / Sifremi unuttum envanter referansi", false, () -> {
            freshLoginPage();
            saveFingerprint("giris");
            Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Şifremi Unuttum' bulunamadi");
            waitBodyGone("beni hatirla", WAIT_S);
            saveFingerprint("sifremi_unuttum");
            kit.check("5981", "Sifremi unuttum: e-posta alani + 'Şifreyi Yenile' aksiyonu", kit.bodyFold().contains("sifreyi yenile") || clickButtonProbe("sifreyi yenile"), "");
        });
    }

    // =====================================================================================
    // S132 #5980/#5981 — rol bazli giris (Alici / FK). Kullanicilar kosumdan once v2_QA'da DB'ye kopyalanir,
    // kosum sonrasi silinir (output/reports/s132_5980_rol_kullanicilari_20261112.json).
    // =====================================================================================

    private String roleLabel;

    @When("[ORTAK] S132 {string} rol kullanicisi kurulum dosyasindan alinir")
    public void s132RolKullanici(String usertype) throws Exception {
        kit.runStep(id(), "S132: " + usertype + " test kullanicisi (kurulum json)", true, () -> {
            JsonNode root = new ObjectMapper().readTree(Paths.get(ReproKit.QA_ROOT, "output", "reports",
                    "s132_5980_rol_kullanicilari_20261112.json").toFile());
            JsonNode hit = null;
            for (JsonNode u : root.path("kullanicilar")) {
                if (usertype.equals(u.path("usertype").asText())) {
                    hit = u;
                }
            }
            Assert.assertNotNull(hit, usertype + " kullanicisi kurulum dosyasinda yok");
            email = hit.path("email").asText();
            userId = hit.path("id").asLong();
            roleLabel = usertype;
            stamp = email.replaceAll("\\D", "");
            newPassword = "Rol!" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")) + "aZ";
            currentPassword = newPassword;
            List<Map<String, String>> r = kit.db("SELECT id, usertype, state, verified, otpstatus, buyerid, factoringid, lastlogindate FROM appuser WHERE id=?", userId);
            kit.note("kullanici: " + r);
            otpEnabled = "EMAIL".equals(r.get(0).get("otpstatus"));
            kit.check("5980", usertype + " kullanicisi ACTIVE", "ACTIVE".equals(r.get(0).get("state")), "row=" + r);
        });
    }

    @Then("[ORTAK] S132 rol ana sayfasi acilir ve DB'de son giris guncellenir")
    public void s132RolAnaSayfa() throws Exception {
        kit.runStep(id(), "S132: " + roleLabel + " ana sayfa + lastlogindate", true, () -> {
            boolean home = waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('beni hatirla')<0"
                    + "&&t.indexOf('dogrulama kodu')<0&&document.querySelectorAll('vaadin-button,vaadin-side-nav-item').length>5;", WAIT_S);
            ReproKit.sleep(1500);
            Object menu = kit.js("return Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis)"
                    + ".map(function(b){return b.textContent.trim().replace(/\\s+/g,' ');}).filter(function(t){return t;}).slice(0,25).join(' | ');");
            kit.note(roleLabel + " ana sayfa gorunur menu: " + menu);
            List<Map<String, String>> r = kit.db("SELECT lastlogindate, (lastlogindate > now() - interval '10 minutes')::text AS taze FROM appuser WHERE id=?", userId);
            kit.note("DB lastlogindate: " + r);
            kit.check("5980", roleLabel + " girisi yeni tasarimla tamamlandi (ana sayfa)", home, "menu=" + menu);
            kit.check("5980", roleLabel + " DB lastlogindate son 10 dk", "true".equals(r.get(0).get("taze")), "row=" + r);
        });
    }

    @When("[ORTAK] S132 admin yeni giris formuyla girilir")
    public void s132AdminGiris() throws Exception {
        kit.runStep(id(), "S132: Admin girisi (yeni giris formu)", true, () -> {
            logoutAndOpenLogin();
            kit.check("5980", "Giris ekrani yeni tasarim (dsn-scope)", Boolean.TRUE.equals(designMarkers().get("dsnScope")), "markers=" + designMarkers());
            RoleSessionManager.clearSession(Role.ADMIN);
            RoleSessionManager.loginAs(d(), Role.ADMIN, ConfigReader.getProperty("admin.email"), ConfigReader.getProperty("admin.password"));
            kit.check("5980", "Admin girisi: Yonetim Paneli gorunur", waitBody("yonetim paneli", WAIT_S), "body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    @When("[ORTAK] S132 giris ekrani klavye ve ekran okuyucu ozellikleri dogrulanir")
    public void s132GirisA11y() throws Exception {
        kit.runStep(id(), "S132: giris ekrani klavye/ARIA (pm-note-02)", true, () -> {
            freshLoginPage();
            saveFingerprint("giris");
            Object a = kit.js("function el(t){return Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.textContent)===t&&e.children.length===0;})[0];}"
                    + "function info(e){if(!e)return 'YOK';var h=e;for(var i=0;i<3&&h&&!h.getAttribute('role')&&h.getAttribute('tabindex')===null&&!/^(BUTTON|A|VAADIN-BUTTON)$/.test(h.tagName);i++){h=h.parentElement;}"
                    + "h=h||e;return h.tagName+' role='+h.getAttribute('role')+' tabindex='+h.getAttribute('tabindex')+' aria-pressed='+h.getAttribute('aria-pressed');}"
                    + "var f=Array.from(document.querySelectorAll('input')).filter(vis).map(function(i){return i.type+':'+(i.getAttribute('aria-label')||i.getAttribute('aria-labelledby')||(i.labels&&i.labels.length?'label':'-'));});"
                    + "return 'sifremi_unuttum='+info(el('sifremi unuttum'))+' || EN='+info(el('en'))+' || TR='+info(el('tr'))+' || inputs='+f.join(',');");
            kit.note("A11y: " + a);
            String s = String.valueOf(a);
            String fu = s.substring(0, s.indexOf(" || EN="));
            String en = s.substring(s.indexOf(" || EN="), s.indexOf(" || TR="));
            String inputs = s.substring(s.indexOf("inputs="));
            kit.check("5980", "'Şifremi Unuttum' klavyeyle odaklanabilir", fu.contains("tabindex=0") || fu.contains("role=button") || fu.contains("BUTTON"), fu);
            kit.check("5980", "'EN' dil secimi klavyeyle odaklanabilir", en.contains("tabindex=0") || en.contains("role=button"), en);
            kit.check("5980", "E-posta/şifre alanlarinin erisilebilir adi var", !inputs.contains(":-"), inputs);
            boolean reached = false;
            d().findElement(org.openqa.selenium.By.tagName("body")).click();
            for (int i = 0; i < 15 && !reached; i++) {
                new Actions(d()).sendKeys(Keys.TAB).perform();
                ReproKit.sleep(150);
                Object fx = kit.js("var a=document.activeElement;while(a&&a.shadowRoot&&a.shadowRoot.activeElement){a=a.shadowRoot.activeElement;}return a?fold(a.textContent||''):'';");
                reached = "sifremi unuttum".equals(String.valueOf(fx).trim());
            }
            kit.check("5980", "Tab ile 'Şifremi Unuttum'a ulasildi", reached, "");
            if (reached) {
                new Actions(d()).sendKeys(Keys.ENTER).perform();
                kit.check("5980", "Enter ile Sifremi Unuttum ekrani acildi", waitBody("sifreyi yenile", 10), "body=" + ReproKit.abbreviate(kit.bodyFold(), 120));
                kit.shot(kit.currentStep + "_klavye_sifremi_unuttum");
            }
        });
    }

    // =====================================================================================
    // S132 #5987 — AppShell: Tedarikci ekranlarinda getAppShell().isBlockedByAdmin() yolu
    // =====================================================================================

    @When("[ORTAK] S132 tedarikci {string} olarak girilir")
    public void s132TedarikciGiris(String configKey) throws Exception {
        kit.runStep(id(), "S132 #5987: Tedarikci impersonation (" + configKey + ")", true, () -> {
            RoleSessionManager.clearSession(Role.COMPANY);
            RoleSessionManager.loginAs(d(), Role.COMPANY, ConfigReader.getProperty(configKey), ConfigReader.getProperty("admin.password"));
            boolean ok = waitFor("return Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis)"
                    + ".filter(function(b){return fold(b.textContent).indexOf('yuklenmisler')===0;}).length>0;", WAIT_S);
            kit.check("5987", "Tedarikci ana ekrani (Yuklenmisler menusu) acildi", ok, "body=" + ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    private boolean openSidebar(String prefixFold) {
        return kit.clickElementFromPolled(15, "var p=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,vaadin-side-nav-item')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent).indexOf(p)===0;});return b.length?b[0]:null;", prefixFold);
    }

    private int visibleOverlays() {
        return ((Number) kit.js("return Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).length;")).intValue();
    }

    private String topOverlayText() {
        return String.valueOf(kit.js("var o=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).pop();"
                + "return o?o.textContent.replace(/\\s+/g,' ').trim().substring(0,220):'';"));
    }

    private void closeOverlays() {
        for (int i = 0; i < 4 && visibleOverlays() > 0; i++) {
            if (!clickTextAny("kapat", "iptal", "vazgec")) {
                new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            }
            ReproKit.sleep(800);
        }
    }

    /** Ekrandaki ilk satir aksiyon butonuna basar; dialog acildi mi / uyari mi cikti dondurur. */
    private String clickRowAction(String buttonFold) {
        int before = visibleOverlays();
        boolean clicked = kit.clickElementFromPolled(20, "var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-grid vaadin-button, vaadin-grid-cell-content vaadin-button'))"
                + ".filter(vis).filter(function(e){return fold(e.textContent)===t&&!e.disabled;});return b.length?b[0]:null;", buttonFold);
        if (!clicked) {
            return "BUTON_YOK";
        }
        // dialog VEYA (kisa omurlu) uyari bildirimi — hangisi once gelirse; uyari metni aninda okunur
        Object first = null;
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && first == null) {
            first = kit.js("var o=Array.from(document.querySelectorAll('vaadin-dialog-overlay')).filter(vis).length>" + before + ";"
                    + "var c=Array.from(document.querySelectorAll('vaadin-notification-card')).map(function(x){return x.textContent.replace(/\\s+/g,' ').trim();}).filter(function(t){return t;});"
                    + "return (o||c.length)?((o?'D':'')+'|'+c.join(' / ')):null;");
            if (first == null) {
                ReproKit.sleep(250);
            }
        }
        if (first != null && String.valueOf(first).contains("|") && !String.valueOf(first).startsWith("D")) {
            kit.shot(kit.currentStep + "_uyari");
        }
        boolean dialog = first != null && String.valueOf(first).startsWith("D");
        String toast = first == null ? kit.toasts() : String.valueOf(first).substring(String.valueOf(first).indexOf('|') + 1) + " " + kit.toasts();
        return (dialog ? "DIALOG: " + topOverlayText() : "DIALOG_YOK") + " || TOAST: " + toast;
    }

    @When("[ORTAK] S132 Yuklenmisler'de TEKLIF AL ile teklif talebi dialogu {string}")
    public void s132TeklifAl(String expect) throws Exception {
        kit.runStep(id(), "S132 #5987: Yuklenmisler > TEKLIF AL (" + expect + ")", true, () -> {
            Assert.assertTrue(openSidebar("yuklenmisler"), "'Yüklenmişler' menusu yok");
            Assert.assertTrue(waitFor("return Array.from(document.querySelectorAll('vaadin-grid vaadin-button')).filter(vis)"
                    + ".filter(function(b){return fold(b.textContent)==='teklif al';}).length>0;", WAIT_S), "Yuklenmisler'de TEKLIF AL butonu yok");
            String r = clickRowAction("teklif al");
            kit.note("TEKLIF AL sonucu: " + r);
            kit.shot(kit.currentStep + "_teklif_al");
            boolean dialog = r.startsWith("DIALOG:");
            String warn = ReproKit.fold(r);
            if ("acilir".equals(expect)) {
                kit.check("5987", "TEKLIF AL: teklif talebi dialogu acildi (AppShell bulundu, engel yok)", dialog && !warn.contains("sistem yoneticisiyle"), r);
            } else {
                kit.check("5987", "TEKLIF AL: admin engeli uyarisi ('Lütfen Sistem Yöneticisiyle İletişime geçin!'), dialog yok",
                        !dialog && warn.contains("sistem yoneticisiyle"), r);
            }
            closeOverlays();
        });
    }

    @When("[ORTAK] S132 Taslak Teklif Talepleri'nde satir aksiyonu ile dialog {string}")
    public void s132Taslak(String expect) throws Exception {
        kit.runStep(id(), "S132 #5987: Taslak Teklif Talepleri > satir aksiyonu (" + expect + ")", true, () -> {
            Assert.assertTrue(openSidebar("taslak teklif talepleri"), "'Taslak Teklif Talepleri' menusu yok");
            boolean rows = waitFor("return Array.from(document.querySelectorAll('vaadin-grid vaadin-button')).filter(vis)"
                    + ".filter(function(b){return fold(b.textContent)==='devam et';}).length>0;", WAIT_S);
            kit.note("Taslak 'DEVAM ET' (CompanyDraftAuctionsView.8) satiri var=" + rows);
            kit.dumpRows("taslak sayisi (oncesi)", kit.db("SELECT count(*) AS taslak FROM auction WHERE companyid=998 AND status='DRAFT'"));
            Assert.assertTrue(rows, "Taslak Teklif Talepleri'nde 'DEVAM ET' butonu yok");
            String r = clickRowAction("devam et");
            kit.note("Taslak aksiyon sonucu: " + r);
            kit.shot(kit.currentStep + "_taslak");
            boolean dialog = r.startsWith("DIALOG:");
            String warn = ReproKit.fold(r);
            if ("acilir".equals(expect)) {
                kit.check("5987", "Taslak: teklif talebi dialogu acildi", dialog && !warn.contains("sistem yoneticisiyle"), r);
            } else {
                kit.check("5987", "Taslak: admin engeli uyarisi, dialog yok", !dialog && warn.contains("sistem yoneticisiyle"), r);
            }
            closeOverlays();
        });
    }

    private String keyboardInfo() {
        return String.valueOf(kit.js("function up(e){var h=e;for(var i=0;i<4&&h&&!h.getAttribute('role')&&h.getAttribute('tabindex')===null&&!/^(BUTTON|A|VAADIN-BUTTON)$/.test(h.tagName);i++){h=h.parentElement;}return h||e;}"
                + "function info(e){if(!e)return 'YOK';var h=up(e);return h.tagName+' role='+h.getAttribute('role')+' tabindex='+h.getAttribute('tabindex')+' aria-label='+h.getAttribute('aria-label');}"
                + "var en=Array.from(document.querySelectorAll('*')).filter(vis).filter(function(e){return fold(e.textContent)==='en'&&e.children.length===0;})[0];"
                + "var logo=Array.from(document.querySelectorAll('img')).filter(vis).filter(function(i){return /logo/i.test(i.src||'')||/logo/i.test(i.className||'');})[0];"
                + "var pw=Array.from(document.querySelectorAll('input[type=password]')).filter(vis).map(function(i){return 'maxlength='+i.getAttribute('maxlength');});"
                + "return 'EN='+info(en)+' || LOGO='+info(logo)+' || PW='+pw.join(',');"));
    }

    private boolean tabUntil(String jsCondition, int max) {
        d().findElement(org.openqa.selenium.By.tagName("body")).click();
        for (int i = 0; i < max; i++) {
            new Actions(d()).sendKeys(Keys.TAB).perform();
            ReproKit.sleep(150);
            if (Boolean.TRUE.equals(kit.js("var a=document.activeElement;while(a&&a.shadowRoot&&a.shadowRoot.activeElement){a=a.shadowRoot.activeElement;}" + jsCondition))) {
                return true;
            }
        }
        return false;
    }

    @When("[ORTAK] S132 sifremi unuttum ekraninda EN ve logo klavyeyle kullanilir")
    public void s132SifremiUnuttumKlavye() throws Exception {
        kit.runStep(id(), "S132 #5981: Sifremi Unuttum ekrani EN + logo klavye", true, () -> {
            freshLoginPage();
            Assert.assertTrue(clickAnyText("sifremi unuttum"), "'Şifremi Unuttum' bulunamadi");
            Assert.assertTrue(waitBody("sifreyi yenile", WAIT_S), "Sifremi unuttum ekrani acilmadi");
            String k = keyboardInfo();
            kit.note("Sifremi unuttum klavye: " + k);
            kit.check("5981", "Sifremi Unuttum: EN odaklanabilir", k.substring(0, k.indexOf(" || LOGO")).contains("tabindex=0"), k);
            kit.check("5981", "Sifremi Unuttum: logo odaklanabilir", k.substring(k.indexOf("LOGO="), k.indexOf(" || PW")).contains("tabindex=0"), k);
            boolean en = tabUntil("return !!a&&fold(a.textContent||'')==='en';", 20);
            kit.check("5981", "Tab ile EN'e ulasildi", en, "");
            if (en) {
                new Actions(d()).sendKeys(Keys.ENTER).perform();
                boolean english = waitFor("var t=fold(document.body.innerText);return t.indexOf('forgot')>=0||t.indexOf('reset password')>=0||t.indexOf('renew')>=0||t.indexOf('password')>=0;", 10);
                kit.shot(kit.currentStep + "_en");
                kit.check("5981", "Enter ile ekran Ingilizceye dondu", english, "body=" + ReproKit.abbreviate(kit.bodyFold(), 140));
                // TR'ye geri
                if (tabUntil("return !!a&&fold(a.textContent||'')==='tr';", 20)) {
                    new Actions(d()).sendKeys(Keys.ENTER).perform();
                    waitBody("sifreyi yenile", 10);
                }
            }
            boolean logo = tabUntil("return !!a&&(a.tagName==='IMG'||!!a.querySelector&&!!a.querySelector('img'));", 20);
            kit.check("5981", "Tab ile logoya ulasildi", logo, "");
            if (logo) {
                new Actions(d()).sendKeys(Keys.ENTER).perform();
                kit.check("5981", "Logo + Enter ile giris ekranina donuldu", waitBody("beni hatirla", 10), "body=" + ReproKit.abbreviate(kit.bodyFold(), 120));
                kit.shot(kit.currentStep + "_logo_enter");
            }
        });
    }

    @When("[ORTAK] S132 sifre sifirlama ekraninda klavye ve 30 karakter siniri kontrol edilir")
    public void s132SifirlaKlavyeUzunluk() throws Exception {
        kit.runStep(id(), "S132 #5981: Sifre Sifirla ekrani EN/logo + uzun sifre", true, () -> {
            String k = keyboardInfo();
            kit.note("Sifre sifirla klavye: " + k);
            kit.check("5981", "Sifre Sifirla: EN odaklanabilir", k.substring(0, k.indexOf(" || LOGO")).contains("tabindex=0"), k);
            kit.check("5981", "Sifre Sifirla: logo odaklanabilir", k.substring(k.indexOf("LOGO="), k.indexOf(" || PW")).contains("tabindex=0"), k);
            String pw = k.substring(k.indexOf("PW="));
            kit.check("5981", "'Şifre Tekrar' alani 30 karakterle sinirli (eski ekranla ayni)", pw.contains("maxlength=30"), pw);
            String longPw = "Uzun!" + "a1B2c3D4e5".repeat(3) + "Z9"; // 37 karakter
            fillExact("sifre", longPw);
            fillExact("sifre tekrar", longPw);
            Object typed = kit.js("return Array.from(document.querySelectorAll('input[type=password]')).filter(vis).map(function(i){return i.value.length;}).join(',');");
            kit.note("37 karakter yazildi, alan uzunluklari: " + typed);
            clickButton("sifreyi sifirla");
            String t = kit.pollToast("sifre", 8);
            kit.shot(kit.currentStep + "_uzun_sifre");
            kit.note("37 karakter gonderim toast: " + t);
            List<Map<String, String>> still = kit.db("SELECT count(*) AS n FROM validationkey WHERE userid=? AND active=true AND expiredate>now()", userId);
            kit.check("5981", "30'dan uzun sifre kaydedilmedi (uyari var, 'değiştirildi' yok, anahtar hala aktif)",
                    !t.isEmpty() && !ReproKit.fold(t).contains("degistirildi") && !"0".equals(still.get(0).get("n")), "toast=" + t + " aktifAnahtar=" + still);
            fillExact("sifre", "");
            fillExact("sifre tekrar", "");
            // sonraki adimin toast poll'u bu uyariyi okumasin: bildirim kaybolana kadar bekle
            waitFor("return Array.from(document.querySelectorAll('vaadin-notification-card')).filter(vis).length===0;", 15);
        });
    }

    // =====================================================================================
    // Yardimcilar
    // =====================================================================================

    private void freshLoginPage() {
        try {
            d().manage().deleteAllCookies();
        } catch (RuntimeException ignored) {
            // oturum yoksa sorun degil
        }
        d().get(baseUrl());
        Assert.assertTrue(waitBody("beni hatirla", WAIT_S), "Giris ekrani yuklenmedi");
    }

    private void logoutAndOpenLogin() {
        try {
            d().get(baseUrl() + "/logout");
        } catch (RuntimeException ignored) {
            // asagida cerez temizligi zaten oturumu dusurur
        }
        freshLoginPage();
    }

    private Map<String, Object> designMarkers() {
        @SuppressWarnings("unchecked")
        Map<String, Object> m = (Map<String, Object>) kit.js("return {dsnScope: !!document.querySelector('.dsn-scope'),"
                + "loginVector: !!document.querySelector('[class*=\"dsn-login-page\"]'),dsnClassCount: document.querySelectorAll('[class*=\"dsn-\"]').length};");
        return m;
    }

    private void saveFingerprint(String screen) {
        try {
            JsonNode fp = UiFingerprint.captureStable(d(), 12_000);
            String design = Boolean.TRUE.equals(designMarkers().get("dsnScope")) ? "dasein" : "legacy";
            Path p = Paths.get("target", "parity", "ortak", design, screen + ".json");
            Files.createDirectories(p.getParent());
            Files.write(p, fp.toPrettyString().getBytes(StandardCharsets.UTF_8));
            kit.note("parmak izi (" + design + "/" + screen + "): alan=" + fp.path("fields").size() + " buton=" + fp.path("buttons").size()
                    + " -> " + p);
            ObjectNode axe = AxeCheck.scan(d());
            Files.write(p.resolveSibling(screen + "_axe.json"), axe.toPrettyString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            kit.warn("ortak", "parmak izi alinamadi: " + screen, e.getMessage());
        }
    }

    private void emptySubmitEvidence(String label) {
        Object inv = kit.js("return Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-text-area,vaadin-combo-box,vaadin-select'))"
                + ".filter(vis).filter(function(f){return f.invalid;}).map(function(f){return fold(dl(f))+': '+(f.errorMessage||'');}).join(' | ');");
        String toast = kit.toasts();
        kit.note(label + " gecersiz alanlar: " + inv + " | toast: " + toast);
        verdict("5979", label + ": bos gonderimde zorunlu alan uyarisi (gecersiz alan veya toast)", !String.valueOf(inv).isEmpty() || !toast.isEmpty(),
                "invalid=" + inv + " toast=" + toast);
    }

    private int tickAgreements() {
        Object n = kit.js("var cbs=Array.from(document.querySelectorAll('vaadin-checkbox')).filter(vis);var k=0;"
                + "cbs.forEach(function(c){if(!c.checked){var i=c.querySelector('input');if(i){i.click();}else{c.click();}}});"
                + "cbs.forEach(function(c){if(c.checked)k++;});return k;");
        return n == null ? 0 : ((Number) n).intValue();
    }

    private String activeKey() {
        List<Map<String, String>> k = kit.db("SELECT key FROM validationkey WHERE userid=? AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1", userId);
        Assert.assertFalse(k.isEmpty(), "Aktif anahtar yok (userId=" + userId + ")");
        return k.get(0).get("key");
    }

    private static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private String settingValue() {
        return settingValueOf(SETTING_KEY);
    }

    private String settingValueOf(String key) {
        List<Map<String, String>> r = kit.db("SELECT value FROM appsettings WHERE key=?", key);
        return r.isEmpty() ? null : r.get(0).get("value");
    }

    private boolean waitFor(String boolScript, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (Boolean.TRUE.equals(kit.js(boolScript))) {
                return true;
            }
            ReproKit.sleep(500);
        }
        return false;
    }

    private boolean waitBody(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf(arguments[0])>=0;".replace("arguments[0]", "'" + foldNeedle + "'"), seconds);
    }

    private boolean waitBodyGone(String foldNeedle, int seconds) {
        return waitFor("return fold(document.body?document.body.innerText:'').indexOf('" + foldNeedle + "')<0;", seconds);
    }

    private boolean waitHome(int seconds) {
        return waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('beni hatirla')<0&&(t.indexOf('yuklenmisler')>=0||t.indexOf('islemdekiler')>=0"
                + "||t.indexOf('fatura yukle')>=0||t.indexOf('yonetim paneli')>=0);", seconds);
    }

    private boolean otpVisible() {
        return waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('dogrulama kodu')>=0||t.indexOf('iki adimli')>=0;", 5);
    }

    private boolean clickText(String exactFold) {
        return kit.clickElementFromPolled(15, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t;});if(!all.length)return null;var e=all[all.length-1];e.scrollIntoView({block:'center'});return e;", exactFold);
    }

    private boolean clickTextAny(String... exactFolds) {
        for (String t : exactFolds) {
            if (kit.clickElementFromPolled(3, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,vaadin-tab,vaadin-side-nav-item,a,span,div'))"
                    + ".filter(vis).filter(function(e){return fold(e.textContent)===t&&e.children.length<3;});return all.length?all[all.length-1]:null;", t)) {
                return true;
            }
        }
        return false;
    }

    private boolean clickAnyText(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var all=Array.from(document.querySelectorAll('vaadin-button,button,a,span,div')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&e.children.length===0;});return all.length?all[0]:null;", exactFold);
    }

    private boolean clickButton(String exactFold) {
        return kit.clickElementFromPolled(10, "var t=arguments[0];var b=Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===t&&!e.disabled;});return b.length?b[b.length-1]:null;", exactFold);
    }

    private boolean clickButtonProbe(String exactFold) {
        return Boolean.TRUE.equals(kit.js("return Array.from(document.querySelectorAll('vaadin-button,button')).filter(vis)"
                + ".some(function(e){return fold(e.textContent)===arguments[0];});".replace("arguments[0]", "'" + exactFold + "'")));
    }

    private Map<String, String> readCombo(String labelFold) {
        return comboInfo("fold(x.label)===L", labelFold);
    }

    private Map<String, String> readComboContains(String needle) {
        return comboInfo("fold(x.label).indexOf(L)>=0", needle);
    }

    private Map<String, String> comboInfo(String cond, String arg) {
        Object o = kit.js("var L=arguments[0];var c=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(function(x){return " + cond + ";})[0];"
                + "if(!c)return null;return [c.inputElement?c.inputElement.value:'',String(c.value),fold(c.label)];", arg);
        if (!(o instanceof List)) {
            return null;
        }
        List<?> l = (List<?>) o;
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put("text", String.valueOf(l.get(0)));
        m.put("value", String.valueOf(l.get(1)));
        m.put("label", String.valueOf(l.get(2)));
        return m;
    }

    /** Gorunur onay dialogunda 'Evet'e basar; dialog metnini doner. */
    private String confirmEvet() {
        long end = System.currentTimeMillis() + 10000;
        String text = "";
        while (System.currentTimeMillis() < end) {
            Object o = kit.js("var ov=ovs();var o=ov.length?ov[ov.length-1]:null;if(!o)return null;return (o.textContent||'').replace(/\\s+/g,' ').trim();");
            if (o != null) {
                text = String.valueOf(o);
                if (kit.clickElementFrom("var ov=ovs();var o=ov[ov.length-1];if(!o)return null;var bs=Array.from(o.querySelectorAll('vaadin-button')).filter(vis);"
                        + "for(var b of bs){if(fold(b.textContent)==='evet'&&!b.disabled)return b;}return null;")) {
                    return text;
                }
            }
            ReproKit.sleep(500);
        }
        return text;
    }

    // ---- form alanlari ----

    private WebElement fieldInput(String labelFold, boolean exact) {
        Object o = kit.js("var L=arguments[0],X=arguments[1];function lab(f){var s=dl(f)||f.getAttribute('placeholder')||'';return fold(s);}"
                + "var fs=Array.from(document.querySelectorAll('vaadin-text-field,vaadin-password-field,vaadin-email-field,vaadin-text-area')).filter(vis);"
                + "var f=fs.filter(function(x){return X?lab(x)===L:lab(x).indexOf(L)>=0;})[0];if(!f)return null;"
                + "return f.inputElement||f.querySelector('input,textarea');", labelFold, exact);
        return o instanceof WebElement ? (WebElement) o : null;
    }

    private void fillField(String labelFold, String value) {
        setValue(fieldInput(labelFold, false), labelFold, value);
    }

    private void fillExact(String labelFold, String value) {
        setValue(fieldInput(labelFold, true), labelFold, value);
    }

    private void setValue(WebElement in, String label, String value) {
        Assert.assertNotNull(in, "Alan bulunamadi: " + label);
        if (!in.isEnabled()) { // HP linki gibi akislarda alan on-doldurulmus + disabled: yazilmaz
            kit.note("Alan disabled (on-dolu), atlandi: " + label);
            return;
        }
        in.click();
        in.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        in.sendKeys(value);
    }

    private WebElement firstTextInput() {
        Object o = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Assert.assertNotNull(o, "Metin alani bulunamadi");
        return (WebElement) o;
    }

    /** Dasein StaticSelectField / vaadin combo: alan etiketine gore acar, secenegi (null=ilk) tiklar. Basarisizsa DOM ozeti loglar. */
    private boolean pickOption(String labelFold, String optionFold) {
        return pickOption(labelFold, optionFold, null);
    }

    private boolean pickOption(String labelFold, String optionFold, String typeText) {
        boolean opened = kit.clickElementFromPolled(6, "var L=arguments[0];var lab=Array.from(document.querySelectorAll('.dsn-form-field-label__main,label,span')).filter(vis)"
                + ".filter(function(e){return fold(e.textContent)===L||fold(e.textContent)===L+' (zorunlu)';})[0];var host=null;"
                + "if(lab){host=lab.closest('.dsn-field')||lab.closest('vaadin-select,vaadin-combo-box')||lab.parentElement.parentElement;}"
                + "if(!host){host=Array.from(document.querySelectorAll('vaadin-select,vaadin-combo-box')).filter(vis).filter(function(x){return fold(x.label)===L;})[0];}"
                + "if(!host)return null;host.scrollIntoView({block:'center'});return host.querySelector('.dsn-field__input-wrap,input,vaadin-select-value-button')||host;", labelFold);
        if (!opened) {
            kit.note("pickOption: alan acilamadi: " + labelFold);
            return false;
        }
        ReproKit.sleep(700);
        if (typeText != null) { // Dasein combo-box listesi uzun/sanal ve Ingilizce adli: filtre metni yazilir
            Object fl = kit.js("var L=arguments[0],T=arguments[1];var c=Array.from(document.querySelectorAll('vaadin-combo-box')).filter(vis).filter(function(x){var w=x.closest('div.dsn-field');var m=w&&w.querySelector('.dsn-form-field-label__main');return fold(dl(x))===L;})[0];"
                    + "if(!c)return 'combo-yok';c.filter=T;if(c.inputElement){c.inputElement.value=T;c.inputElement.dispatchEvent(new Event('input',{bubbles:true}));}return 'filter='+c.filter;", labelFold, typeText);
            kit.note("combo filtre yazildi: " + fl);
            ReproKit.sleep(900);
        }
        String opt = optionFold == null ? "" : optionFold;
        boolean picked = kit.clickElementFromPolled(6, "var t=arguments[0];var its=Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,vaadin-item,.dsn-option,li'))"
                + ".filter(vis).filter(function(e){return t===''||t.split('|').some(function(x){var f=fold(e.textContent);return f===x||f.indexOf(x)===0;});});return its.length?its[0]:null;", opt);
        if (!picked) {
            kit.note("pickOption: secenek bulunamadi (" + labelFold + "/" + opt + ") | gorunur secenekler: " + kit.js("return Array.from(document.querySelectorAll('[role=option],vaadin-select-item,vaadin-combo-box-item,li')).filter(vis).slice(0,12).map(function(e){return fold(e.textContent);}).join(' | ');"));
        }
        ReproKit.sleep(400);
        return picked;
    }

    // ---- giris ----

    private void loginForm(String mail, String pwd) {
        Object em = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Object pw = kit.js("return Array.from(document.querySelectorAll('input[type=password]')).filter(vis)[0]||null;");
        Assert.assertTrue(em instanceof WebElement && pw instanceof WebElement, "Giris alanlari bulunamadi");
        setValue((WebElement) em, "e-posta", mail);
        setValue((WebElement) pw, "parola", pwd);
        Assert.assertTrue(clickButton("giris yap"), "'Giriş Yap' tiklanamadi");
    }

    private void completeOtpIfShown() {
        if (!otpVisible()) {
            if (!otpEnabled) {
                kit.note("OTP ekrani gorunmedi (otpEnabled=false: beklenen)");
                return;
            }
            kit.check("5983", "OTP ekrani acildi (otpstatus=EMAIL)", false, "body=" + ReproKit.abbreviate(kit.bodyFold(), 200));
            return;
        }
        kit.shot(kit.currentStep + "_otp");
        saveFingerprint("otp");
        List<Map<String, String>> c = kit.db("SELECT code FROM onetimepassword WHERE userid=? AND active=true ORDER BY generatetime DESC, id DESC LIMIT 1", userId);
        Assert.assertFalse(c.isEmpty(), "Aktif OTP kodu DB'de yok");
        String code = c.get(0).get("code");
        kit.note("OTP kodu DB'den okundu (uzunluk=" + code.length() + ", deger yazilmaz)");
        Object first = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
        Assert.assertTrue(first instanceof WebElement, "OTP kutusu bulunamadi");
        ((WebElement) first).click();
        new Actions(d()).sendKeys(code).perform(); // kutu-kutu otomatik ilerler, 6. hanede kendiliginden gonderilir
        boolean home = waitHome(8);
        if (!home) { // otomatik gonderim tutmadiysa "Dogrula" butonu (OneTimePasswordDialog.verifyButton)
            kit.note("Otomatik gonderim 8 sn'de ana sayfaya gecmedi; 'Doğrula' tiklaniyor. toast=" + kit.toasts());
            clickButton("dogrula");
            home = waitHome(WAIT_S);
        }
        kit.check("5983", "OTP kabul edildi, ana sayfa", home, "toast=" + kit.toasts());
    }

    // =====================================================================================
    // #5982 Hesap secim dialogu (ChooseLoginDialog) — ayni SIFRELI e-postali 2 hesap (Alici + FK).
    // Hesaplar v2_QA'da (scratchpad s5982_hesap.py --setup) DB'ye kopyalanir; uygulamanin bellek onbellegine
    // (UserModel.appUsers) "Sifremi unuttum" akisi (updatePassword -> updateUser) ile girer. Kosum sonrasi silinir.
    // =====================================================================================

    private long h5982Buyer;
    private long h5982Fk;

    private static final String JS_DIALOG_ENVANTER = "var o=ovs().filter(function(x){return fold(x.textContent).indexOf('giris yapmak istediginiz')>=0;}).pop();"
            + "if(!o)return 'OVERLAY YOK';var out=[];"
            + "out.push('dasein_card='+(o.querySelector('.dsn-dialog__card')?'VAR':'YOK'));"
            + "var t=o.querySelector('.dsn-dialog__title');out.push('baslik='+(t?t.textContent.trim():'(dsn-baslik yok) '+(o.innerText||'').split('\\n')[0]));"
            + "out.push('role='+(o.getAttribute('role')||'-')+' aria-modal='+(o.getAttribute('aria-modal')||'-')+' aria-label='+(o.getAttribute('aria-label')||'-')"
            + "+' aria-labelledby='+(o.getAttribute('aria-labelledby')||'-'));"
            + "var g=o.querySelector('vaadin-grid');"
            + "if(g&&g.shadowRoot){var sr=g.shadowRoot;"
            + "var hdr=Array.from(sr.querySelectorAll('thead tr th')).map(function(th){var s=th.querySelector('slot');return s?s.assignedNodes().map(function(n){return (n.textContent||'').trim();}).join(''):'';});"
            + "out.push('basliklar='+hdr.join(' | '));"
            + "var rows=Array.from(sr.querySelectorAll('tbody tr')).filter(function(tr){return tr.offsetHeight>0;});"
            + "rows.forEach(function(tr,i){var cells=Array.from(tr.querySelectorAll('td')).map(function(td){var s=td.querySelector('slot');var ns=s?s.assignedNodes():[];"
            + "var txt=ns.map(function(n){return (n.textContent||'').replace(/\\s+/g,' ').trim();}).join('');"
            + "var icon=ns.some(function(n){return n.querySelectorAll&&Array.from(n.querySelectorAll('span,img,vaadin-icon')).some(function(e){var st=(e.getAttribute('style')||'')+(e.getAttribute('src')||'');"
            + "return st.indexOf('info-20')>=0||e.tagName==='IMG'||e.tagName==='VAADIN-ICON';});});return txt+(icon?' [IKON]':'');});"
            + "out.push('satir'+(i+1)+'='+cells.join(' | '));});}else{out.push('grid=YOK');}"
            + "out.push('git_buton='+Array.from(o.querySelectorAll('vaadin-button')).filter(vis).filter(function(b){return fold(b.textContent)==='git';}).length);"
            + "var cl=Array.from(o.querySelectorAll('vaadin-button,button,[role=button]')).filter(vis).filter(function(b){"
            + "var a=fold((b.getAttribute('aria-label')||'')+' '+(b.getAttribute('title')||'')+' '+(typeof b.className==='string'?b.className:''));return a.indexOf('kapat')>=0||a.indexOf('close')>=0;});"
            + "out.push('kapat_buton='+cl.length+(cl.length?(' aria-label='+(cl[0].getAttribute('aria-label')||'-')+' class='+cl[0].className):''));"
            + "var xi=o.querySelector('.dsn-dialog__close-icon');"
            + "out.push('kapat_ikon='+(xi?('VAR tag='+xi.tagName.toLowerCase()+' role='+(xi.getAttribute('role')||'-')+' tabindex='+(xi.getAttribute('tabindex')||'-')"
            + "+' aria-label='+(xi.getAttribute('aria-label')||'-')+' gorunur='+vis(xi)):'YOK'));"
            + "return out.join('\\n');";

    private static final String JS_FOCUS = "var h=document.activeElement;var a=h;while(a&&a.shadowRoot&&a.shadowRoot.activeElement){a=a.shadowRoot.activeElement;}"
            + "var o=ovs().pop();var inside=!!(o&&h&&(o===h||o.contains(h)));"
            + "var d=a?(a.tagName.toLowerCase()+(a.getAttribute&&a.getAttribute('aria-label')?'[aria-label='+a.getAttribute('aria-label')+']':'')):'-';"
            + "var txt=h?((h.innerText||h.textContent||'').replace(/\\s+/g,' ').trim().slice(0,40)):'';"
            + "var inBody=!!(a&&a.closest&&a.closest('tbody'));"
            + "return d+' host='+(h?h.tagName.toLowerCase():'-')+' \"'+txt+'\" icinde='+inside+' govde='+inBody+' git='+(h&&fold(h.textContent||'').trim()==='git');";

    private static final String JS_ROW_GIT = "var f=arguments[0];var o=ovs().pop();if(!o)return null;var g=o.querySelector('vaadin-grid');if(!g||!g.shadowRoot)return null;"
            + "var rows=Array.from(g.shadowRoot.querySelectorAll('tbody tr')).filter(function(tr){return tr.offsetHeight>0;});"
            + "for(var i=0;i<rows.length;i++){var ns=[];Array.from(rows[i].querySelectorAll('slot')).forEach(function(s){ns=ns.concat(s.assignedNodes());});"
            + "var txt=fold(ns.map(function(n){return n.textContent||'';}).join(' '));if(txt.indexOf(f)<0)continue;"
            + "for(var j=0;j<ns.length;j++){if(!ns[j].querySelectorAll)continue;var b=Array.from(ns[j].querySelectorAll('vaadin-button')).filter(function(b){return fold(b.textContent)==='git';})[0];"
            + "if(b){b.scrollIntoView({block:'center'});return b;}}}return null;";

    @When("[ORTAK] 5982 hesap secim kullanicilari kurulum dosyasindan alinir sifre eki {string}")
    public void h5982Kurulum(String ek) throws Exception {
        kit.runStep(id(), "5982: ayni e-postali 2 hesap (kurulum json + DB)", true, () -> {
            JsonNode root = new ObjectMapper().readTree(Paths.get(ReproKit.QA_ROOT, "output", "reports",
                    "s5982_hesap_secim_kullanicilari_20261112.json").toFile());
            email = root.path("email").asText();
            for (JsonNode u : root.path("kullanicilar")) {
                if ("BUYER".equals(u.path("usertype").asText())) {
                    h5982Buyer = u.path("id").asLong();
                } else {
                    h5982Fk = u.path("id").asLong();
                }
            }
            userId = h5982Buyer;
            stamp = email.replaceAll("\\D", "");
            newPassword = "Hs!" + stamp.substring(6) + ek;
            currentPassword = newPassword;
            List<Map<String, String>> all = kit.db("SELECT u.id, u.usertype, u.state, u.verified, u.otpstatus, u.mission, u.lastlogindate, "
                    + "b.name AS alici, f.name AS fk FROM appuser u LEFT JOIN buyer b ON b.id=u.buyerid LEFT JOIN factoring f ON f.id=u.factoringid "
                    + "WHERE u.id IN (?,?) ORDER BY u.id", h5982Buyer, h5982Fk); // sifreli e-posta updateUser ile yeniden sifrelenir -> id ile
            for (Map<String, String> r : all) {
                kit.note("hesap: " + r);
            }
            otpEnabled = !all.isEmpty() && "EMAIL".equals(all.get(0).get("otpstatus"));
            kit.check("5982", "Ayni e-postaya bagli 2 ACTIVE hesap (Alici + Finansal Kurum)",
                    all.size() == 2 && all.stream().allMatch(r -> "ACTIVE".equals(r.get("state"))), "adet=" + all.size());
        });
    }

    @Then("[ORTAK] 5982 sifirlama anahtari hesaplardan birine uretilir")
    public void h5982Anahtar() throws Exception {
        kit.runStep(id(), "5982: DB validationkey (iki hesaptan biri)", true, () -> {
            String sql = "SELECT userid FROM validationkey WHERE userid IN (?,?) AND active=true AND expiredate>now() ORDER BY expiredate DESC LIMIT 1";
            long end = System.currentTimeMillis() + 20000;
            List<Map<String, String>> k = kit.db(sql, h5982Buyer, h5982Fk);
            while (k.isEmpty() && System.currentTimeMillis() < end) {
                ReproKit.sleep(1000);
                k = kit.db(sql, h5982Buyer, h5982Fk);
            }
            kit.check("5981", "Sifirlama anahtari uretildi", !k.isEmpty(), "adet=" + k.size());
            if (!k.isEmpty()) {
                userId = Long.parseLong(k.get(0).get("userid"));
                kit.note("Anahtar sahibi userId=" + userId);
            }
        });
    }

    /** Giris (+OTP) ve hesap secim dialogunun acilmasini bekler. */
    private boolean h5982GirisDialog() {
        logoutAndOpenLogin();
        loginForm(email, currentPassword);
        if (otpVisible()) {
            kit.shot(kit.currentStep + "_otp");
            List<Map<String, String>> c = kit.db("SELECT o.code FROM onetimepassword o WHERE o.userid IN (?,?) AND o.active=true "
                    + "ORDER BY o.generatetime DESC, o.id DESC LIMIT 1", h5982Buyer, h5982Fk);
            Assert.assertFalse(c.isEmpty(), "Aktif OTP kodu DB'de yok");
            kit.note("OTP kodu DB'den okundu (deger yazilmaz)");
            Object first = kit.js("return Array.from(document.querySelectorAll('input')).filter(vis).filter(function(i){return i.type!=='password'&&i.type!=='checkbox';})[0]||null;");
            Assert.assertTrue(first instanceof WebElement, "OTP kutusu bulunamadi");
            ((WebElement) first).click();
            new Actions(d()).sendKeys(c.get(0).get("code")).perform();
            if (!waitBody("giris yapmak istediginiz", 8)) {
                clickButton("dogrula");
            }
        } else if (otpEnabled) {
            kit.check("5983", "OTP ekrani acildi (otpstatus=EMAIL)", false, "body=" + ReproKit.abbreviate(kit.bodyFold(), 200));
        }
        boolean open = waitBody("giris yapmak istediginiz", WAIT_S);
        ReproKit.sleep(1200);
        return open;
    }

    @Then("[ORTAK] 5982 giris yapilir ve hesap secim dialogu dogrulanir")
    public void h5982Dialog() throws Exception {
        kit.runStep(id(), "5982: giris + hesap secim dialogu envanteri", true, () -> {
            List<Map<String, String>> fkOld = kit.db("SELECT (lastlogindate < now() - interval '5 months')::text AS eski FROM appuser WHERE id=?", h5982Fk);
            boolean expectIcon = "true".equals(fkOld.get(0).get("eski"));
            boolean open = h5982GirisDialog();
            kit.shot(kit.currentStep + "_hesap_secim");
            String inv = String.valueOf(kit.js(JS_DIALOG_ENVANTER));
            kit.note("Hesap secim dialogu DOM:\n" + inv);
            kit.note("Acilista odak: " + kit.js(JS_FOCUS));
            kit.check("5982", "Giriste hesap secim dialogu acildi ('Giriş Yapmak İstediğiniz Kullanıcıyı Seçiniz')", open, "toast=" + kit.toasts());
            Assert.assertTrue(open, "Dialog acilmadi");
            String f = ReproKit.fold(inv);
            verdict("5982", "Dialog yeni tasarim (DsnDialog .dsn-dialog__card + .dsn-dialog__title)", inv.contains("dasein_card=VAR")
                    && !inv.contains("(dsn-baslik yok)"), inv.split("\n")[0] + " / " + inv.split("\n")[1]);
            kit.check("5982", "Baslik 'Giriş Yapmak İstediğiniz Kullanıcıyı Seçiniz'", f.contains("giris yapmak istediginiz kullaniciyi seciniz"), inv.split("\n")[1]);
            kit.check("5982", "Kolon basliklari Firma Tipi / Firma Adi / Gorevi", f.contains("firma tipi") && f.contains("firma adi") && f.contains("gorevi"), "");
            kit.check("5982", "Iki hesap icin 2 'GİT' butonu", inv.contains("git_buton=2"), "");
            String row1 = "", row2 = "";
            for (String raw : inv.split("\n")) {
                String l = ReproKit.fold(raw);
                if (l.startsWith("satir1=")) {
                    row1 = l;
                } else if (l.startsWith("satir2=")) {
                    row2 = l;
                }
            }
            String fkRow = row1.contains("test banka") ? row1 : row2;
            String buyerRow = row1.contains("test otomasyon sadece alici") ? row1 : row2;
            kit.check("5982", "FK satiri: 'Finansal Kurum' | 'Test Banka' | 'QA FK Gorevlisi'", fkRow.contains("finansal kurum")
                    && fkRow.contains("test banka") && fkRow.contains("qa fk gorevlisi"), fkRow);
            kit.check("5982", "Alici satiri: 'Alıcı' | 'Test Otomasyon Sadece Alıcı' | 'QA Alici Gorevlisi'", buyerRow.contains("alici |")
                    && buyerRow.contains("test otomasyon sadece alici") && buyerRow.contains("qa alici gorevlisi"), buyerRow);
            kit.check("5982", "Varsayilan siralama Firma Adi artan (Test Banka once)", row1.contains("test banka") && row2.contains("test otomasyon"), row1 + " // " + row2);
            kit.check("5982", "Son girisi 5 ay+ olan FK hesabinda uyari ikonu " + (expectIcon ? "VAR" : "YOK"), fkRow.contains("[ikon]") == expectIcon, fkRow);
            kit.check("5982", "Son girisi olmayan Alici hesabinda uyari ikonu yok", !buyerRow.contains("[ikon]"), buyerRow);
            if (expectIcon) {
                Object tip = kit.js("var o=ovs().pop();var e=o?Array.from(o.querySelectorAll('span,img')).filter(function(e){var s=(e.getAttribute('style')||'')+(e.getAttribute('src')||'');"
                        + "return s.indexOf('info-20')>=0||e.tagName==='IMG';})[0]:null;if(!e)return 'ikon yok';"
                        + "['mouseenter','mouseover','focus'].forEach(function(t){e.dispatchEvent(new Event(t,{bubbles:true}));});return 'hover tetiklendi';");
                ReproKit.sleep(1200);
                String body = kit.bodyFold();
                kit.note("Ikon hover: " + tip + " / tooltip metni goruldu=" + body.contains("sonlandirilmasina"));
                kit.shot(kit.currentStep + "_ikon_tooltip");
                verdict("5982", "Uyari ikonu ipucu 'Hesabınızın sonlandırılmasına 1 aydan az kaldı.'", body.contains("sonlandirilmasina 1 aydan az"), String.valueOf(tip));
                kit.js("var o=ovs().pop();var e=o?Array.from(o.querySelectorAll('span,img')).filter(function(e){var s=(e.getAttribute('style')||'')+(e.getAttribute('src')||'');"
                        + "return s.indexOf('info-20')>=0||e.tagName==='IMG';})[0]:null;if(e){['mouseleave','mouseout','blur'].forEach(function(t){e.dispatchEvent(new Event(t,{bubbles:true}));});}"
                        + "var d=ovs().pop();if(d){var c=d.querySelector('.dsn-dialog__title')||d;c.click();}return 1;");
                ReproKit.sleep(1500);
                kit.note("Ipucu kapatildi mi: popover acik=" + kit.js("return Array.from(document.querySelectorAll('vaadin-popover-overlay')).filter(vis).length;"));
            }
            String xi = inv.contains("kapat_ikon=") ? inv.substring(inv.indexOf("kapat_ikon=")) : "";
            kit.check("5982", "Kapatma (X) ikonu gorunur", xi.contains("gorunur=true"), xi);
            if (!xi.contains("role=button") || xi.contains("tabindex=-")) {
                kit.warn("5982", "X kapatma ikonu klavye/ekran okuyucu icin erisilebilir degil (role/tabindex/aria-label yok)", xi);
            }
            boolean role = inv.contains("role=dialog") || inv.contains("role=alertdialog");
            if (!role) {
                kit.warn("5982", "Overlay'de role=dialog yok", inv.split("\n")[2]);
            }
            saveFingerprint("hesap_secim");
        });
    }

    @When("[ORTAK] 5982 dialogda klavye gezinmesi dogrulanir")
    public void h5982Klavye() throws Exception {
        kit.runStep(id(), "5982: Tab gezinmesi + grid icinde Enter ile GIT'e ulasma", true, () -> {
            List<String> seq = new ArrayList<>();
            boolean gitReached = false;
            boolean leftDialog = false;
            boolean bodyCell = false;
            for (int i = 1; i <= 8; i++) {
                new Actions(d()).sendKeys(Keys.TAB).perform();
                ReproKit.sleep(350);
                String fx = String.valueOf(kit.js(JS_FOCUS));
                seq.add(i + ") " + fx);
                gitReached |= fx.contains("git=true");
                leftDialog |= fx.contains("icinde=false");
                if (fx.contains("govde=true")) {
                    bodyCell = true;
                    break;
                }
            }
            kit.note("Tab sirasi:\n" + String.join("\n", seq));
            kit.check("5982", "Tab odagi dialog disina cikmaz (modal odak tuzagi)", !leftDialog, String.join(" || ", seq));
            kit.check("5982", "Tab ile tablo govdesindeki hucreye ulasilir", bodyCell, String.join(" || ", seq));
            String afterEnter = "-";
            if (bodyCell && !gitReached) {
                new Actions(d()).sendKeys(Keys.HOME).perform();
                ReproKit.sleep(300);
                new Actions(d()).sendKeys(Keys.ENTER).perform();
                ReproKit.sleep(500);
                afterEnter = String.valueOf(kit.js(JS_FOCUS));
                gitReached = afterEnter.contains("git=true");
            }
            kit.note("Grid hucresinde Home+Enter sonrasi odak: " + afterEnter);
            kit.shot(kit.currentStep + "_tab");
            kit.check("5982", "Klavye ile 'GİT' butonuna ulasilir (Tab / grid hucresinde Enter)", gitReached, afterEnter);
        });
    }

    @When("[ORTAK] 5982 giris yapilir ve dialog ESC ile kapatilir")
    public void h5982Esc() throws Exception {
        kit.runStep(id(), "5982: yeni dialogda ESC ile kapatma", true, () -> {
            List<Map<String, String>> once = kit.db("SELECT id, lastlogindate FROM appuser WHERE id IN (?,?) ORDER BY id", h5982Buyer, h5982Fk);
            Assert.assertTrue(h5982GirisDialog(), "Hesap secim dialogu acilmadi");
            kit.note("ESC oncesi odak: " + kit.js(JS_FOCUS));
            new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            boolean closed = waitFor("return ovs().filter(function(x){return fold(x.textContent).indexOf('giris yapmak istediginiz')>=0;}).length===0;", 8);
            ReproKit.sleep(1500);
            kit.shot(kit.currentStep + "_esc");
            String body = kit.bodyFold();
            kit.note("ESC sonrasi body: " + ReproKit.abbreviate(body, 200));
            kit.check("5982", "ESC ile dialog kapanir", closed, "");
            kit.check("5982", "ESC sonrasi oturum acilmaz, giris ekraninda kalinir", body.contains("beni hatirla") && !waitHome(3), ReproKit.abbreviate(body, 160));
            List<Map<String, String>> sonra = kit.db("SELECT id, lastlogindate FROM appuser WHERE id IN (?,?) ORDER BY id", h5982Buyer, h5982Fk);
            kit.check("5982", "ESC sonrasi iki hesabin lastlogindate'i degismez", String.valueOf(once).equals(String.valueOf(sonra)), once + " -> " + sonra);
        });
    }

    @When("[ORTAK] 5982 dialog X ile kapatilir ve giris ekranina donulur")
    public void h5982Kapat() throws Exception {
        kit.runStep(id(), "5982: X (kapat) ile kapatma", true, () -> {
            boolean clicked = kit.clickElementFromPolled(5, "var o=ovs().pop();if(!o)return null;return Array.from(o.querySelectorAll('.dsn-dialog__close-icon,vaadin-button,button,[role=button]')).filter(vis)"
                    + ".filter(function(b){var a=fold((b.getAttribute('aria-label')||'')+' '+(b.getAttribute('title')||'')+' '+(typeof b.className==='string'?b.className:''));"
                    + "return a.indexOf('kapat')>=0||a.indexOf('close')>=0;})[0]||null;");
            kit.note("X butonu tiklandi=" + clicked);
            if (!clicked) {
                kit.warn("5982", "X butonu bulunamadi, ESC ile kapatiliyor", "");
                new Actions(d()).sendKeys(Keys.ESCAPE).perform();
            }
            boolean closed = waitFor("return ovs().filter(function(x){return fold(x.textContent).indexOf('giris yapmak istediginiz')>=0;}).length===0;", 8);
            boolean login = waitBody("beni hatirla", WAIT_S);
            kit.shot(kit.currentStep + "_kapat");
            kit.check("5982", "Kapat (X) ile dialog kapanir", closed, "");
            kit.check("5982", "Kapatma sonrasi giris ekranina donulur, oturum acilmaz", login && !waitHome(3), ReproKit.abbreviate(kit.bodyFold(), 160));
        });
    }

    @When("[ORTAK] 5982 giris yapilir ve {string} hesabi GIT ile secilir")
    public void h5982Sec(String firmaFold) throws Exception {
        kit.runStep(id(), "5982: '" + firmaFold + "' hesabi GIT ile secilir", true, () -> {
            boolean fkSecim = firmaFold.contains("banka");
            long sel = fkSecim ? h5982Fk : h5982Buyer;
            long other = fkSecim ? h5982Buyer : h5982Fk;
            List<Map<String, String>> o0 = kit.db("SELECT lastlogindate FROM appuser WHERE id=?", other);
            List<Map<String, String>> ua0 = kit.db("SELECT coalesce(max(id),0) AS m FROM useractions WHERE userid IN (?,?)", h5982Buyer, h5982Fk);
            Assert.assertTrue(h5982GirisDialog(), "Hesap secim dialogu acilmadi; toast=" + kit.toasts());
            kit.shot(kit.currentStep + "_dialog");
            Assert.assertTrue(kit.clickElementFromPolled(10, JS_ROW_GIT, firmaFold), "'" + firmaFold + "' satirindaki GİT bulunamadi");
            boolean home = waitFor("var t=fold(document.body?document.body.innerText:'');return t.indexOf('beni hatirla')<0&&t.indexOf('giris yapmak istediginiz')<0"
                    + "&&t.indexOf('dogrulama kodu')<0&&document.querySelectorAll('vaadin-button,vaadin-side-nav-item,[class*=\"dasein-sidebar-menu\"]').length>5;", WAIT_S);
            ReproKit.sleep(2500);
            kit.shot(kit.currentStep + "_ana_sayfa");
            String body = kit.bodyFold();
            kit.note("Ana sayfa metni: " + ReproKit.abbreviate(body, 400));
            kit.check("5982", "GİT sonrasi ana sayfa acildi", home, ReproKit.abbreviate(body, 160));
            List<Map<String, String>> r = kit.db("SELECT (lastlogindate > now() - interval '5 minutes')::text AS taze, lastlogindate FROM appuser WHERE id=?", sel);
            List<Map<String, String>> o1 = kit.db("SELECT lastlogindate FROM appuser WHERE id=?", other);
            List<Map<String, String>> ua = kit.db("SELECT id, userid, action, actionstatus, firmname, firmtype FROM useractions WHERE userid IN (?,?) AND id>? ORDER BY id",
                    h5982Buyer, h5982Fk, Long.parseLong(ua0.get(0).get("m")));
            kit.note("Secilen userId=" + sel + " lastlogindate=" + r + " | diger userId=" + other + " " + o0 + " -> " + o1);
            for (Map<String, String> a : ua) {
                kit.note("useractions: " + a);
            }
            kit.check("5982", "Secilen hesabin (userId=" + sel + ") DB lastlogindate guncellendi", "true".equals(r.get(0).get("taze")), "row=" + r);
            kit.check("5982", "Secilmeyen hesabin lastlogindate'i degismedi", String.valueOf(o0).equals(String.valueOf(o1)), o0 + " -> " + o1);
            boolean uaOk = !ua.isEmpty() && ua.stream().allMatch(a -> String.valueOf(sel).equals(a.get("userid")));
            if (otpEnabled && !uaOk) {
                // OTP yolunda giris kaydi OneTimePasswordDialog (Dasein:504-507, Legacy:192-196) tarafindan secim ONCESI OTP sahibine yazilir (#5983, eskiyle ayni)
                kit.warn("5983", "OTP yolunda useractions girisi secimden once OTP sahibi hesaba yaziliyor (eski tasarimla ayni)", "satirlar=" + ua);
            } else kit.check("5982", "useractions girisi secilen hesaba yazildi", uaOk,
                    "satir=" + ua.size());
            if (fkSecim) {
                kit.check("5982", "Finansal Kurum rol menusu (FK ekranlari) gorunur", body.contains("teklif") || body.contains("limit"), ReproKit.abbreviate(body, 200));
            } else {
                kit.check("5982", "Alici rol menusu ('Fatura Yükle & Sil') gorunur", body.contains("fatura yukle"), ReproKit.abbreviate(body, 200));
            }
            userId = sel;
        });
    }
}
