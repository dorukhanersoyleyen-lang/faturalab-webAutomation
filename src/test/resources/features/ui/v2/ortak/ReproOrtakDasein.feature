# "V2 | Ortak" Dasein yeni tasarim story'leri: #5979 Kayit+Hesap dogrulama, #5980 Giris, #5981 Sifremi unuttum+Sifre sifirlama,
# #5982 Hesap secim dialogu, #5983 OTP, #5986 HB Portal sozlesme dialogu.
# Flag: appsettings.NEW_UI_ENABLED (Admin > Yonetim Paneli > Uygulama Ayarlari > WEB UYGULAMA > "Yeni Arayüz Tasarımı (Dasein V2)").
# Kanit: v2_QA/output/screenshots/repro_ortak_dasein_20261028/adim_<id>.png + evidence_adim_<id>.txt (parola/cookie GORUNTUYE GIRMEZ).
#
# KOSUM SIRASI (flag degisimi yazar; ayni hesapla baska test kosmasin):
#   1) @ortak-flag-on     2) @ortak-uctan-uca   3) @ortak-hb-portal   4) @parity (RedesignParity)
#   5) @ortak-flag-off    6) @ortak-legacy-referans  (flag KAPALI iken)
#   Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@ortak-flag-on" -Dfaturalab.open.reports=false
#   (tag birlesimi @repro-ortak-dasein ile hepsini siraya koymayin: senaryolar flag durumuna baglidir)
# @ortak-hesap-secim: 2. hesap Admin dialogundan acilir (VERI YAZAR) -> ana akisa bagli degil, WIP.

@ui @v2 @v2-ortak @regression @global-ayar @repro-ortak-dasein @wp5979 @wp5980 @wp5981 @wp5982 @wp5983 @wp5986
Feature: REPRO - Ortak Dasein yeni tasarim (Kayit, Giris, Sifre, OTP, Hesap secimi, HB Portal)

  @ortak-flag-on
  Scenario: ORTAK-FLAG-ON - Yeni Arayuz Tasarimi ACIK yapilir, DB ve login sayfasi dogrulanir
    When [ORTAK] on durum okunur
    And [ORTAK] admin olarak girilip Web Ayarlari acilir
    And [ORTAK] CAPTCHA ve GIB combobox degerleri ekrandan okunur ve loglanir
    And [ORTAK] Web Ayarlari'nda tasarim combobox'i "AÇIK" yapilip kaydedilir
    Then [ORTAK] DB'de NEW_UI_ENABLED "true" olur
    And [ORTAK] giris sayfasi yeniden yuklenince "Dasein" tasarimi gorunur
    And [ORTAK] tum kontroller degerlendirilir

  @ortak-flag-off
  Scenario: ORTAK-FLAG-OFF - Yeni Arayuz Tasarimi KAPALI yapilir, DB ve login sayfasi dogrulanir
    When [ORTAK] on durum okunur
    And [ORTAK] admin olarak girilip Web Ayarlari acilir
    And [ORTAK] CAPTCHA ve GIB combobox degerleri ekrandan okunur ve loglanir
    And [ORTAK] Web Ayarlari'nda tasarim combobox'i "KAPALI" yapilip kaydedilir
    Then [ORTAK] DB'de NEW_UI_ENABLED "false" olur
    And [ORTAK] giris sayfasi yeniden yuklenince "Legacy" tasarimi gorunur
    And [ORTAK] tum kontroller degerlendirilir

  # Flag ACIK varsayar. Form GONDERIR (kayit, onay, giris, OTP, sifre sifirlama) — yalniz flag-on turunda kos.
  @ortak-uctan-uca
  Scenario: ORTAK-E2E - Kayit, hesap dogrulama, giris, OTP, cikis, sifremi unuttum, sifirlama, yeni sifreyle giris
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] benzersiz kayit test verisi uretilir
    And [ORTAK] kayit ekrani acilir ve form alan envanteri alinir
    And [ORTAK] kayit 1. adimda bos Devam Et ile zorunlu alan uyarisi dogrulanir
    And [ORTAK] kayit 1. adimda zayif sifre ile sifre gucu gostergesi ve uyari dogrulanir
    And [ORTAK] kayit 1. adim doldurulur
    And [ORTAK] kayit 2. adim bos Devam Et ile zorunlu alan uyarisi dogrulanir
    And [ORTAK] kayit 2. adim doldurulur
    And [ORTAK] kayit 3. adim doldurulup Kayit Ol gonderilir
    Then [ORTAK] DB'de kayit, firma ve dogrulama anahtari dogrulanir
    And [ORTAK] hesap dogrulama ekrani ve alan envanteri dogrulanir
    When [ORTAK] dogrulama linki DB'deki anahtarla acilir
    Then [ORTAK] DB'de kullanici verified olur
    When [ORTAK] admin firmayi Onay Bekleyen Ticari Isletmeler'den onaylar
    Then [ORTAK] DB'de firma ACTIVE olur
    When [ORTAK] yeni kullanici ile giris yapilir
    Then [ORTAK] ana sayfa gorunur
    When [ORTAK] iki adimli dogrulama EMAIL yapilir
    Then [ORTAK] DB'de otpstatus "EMAIL" olur
    When [ORTAK] cikis yapilip tekrar giris yapilir ve OTP kodu DB'den girilir
    Then [ORTAK] ana sayfa gorunur
    When [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] DB'de yeni sifirlama anahtari uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    And [ORTAK] yeni sifre ile giris yapilir ve OTP kodu DB'den girilir
    Then [ORTAK] ana sayfa gorunur
    And [ORTAK] tum kontroller degerlendirilir

  # HB Portal sozlesme dialogu: HP linki ile kayit 3. adimi — FORM GONDERILMEZ. Link sirlari runtime DB'den bellekte okunur (yazilmaz/loglanmaz).
  @ortak-hb-portal
  Scenario: ORTAK-HB - HB Portal sozlesme dialogu HP linkiyle acilir (gonderim yok)
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] HP linki uretilip kayit 3. adima gelinir
    And [ORTAK] HB Portal sozlesme baglantisina tiklanip dialog icerigi dogrulanir
    Then [ORTAK] tum kontroller degerlendirilir

  # #6037 parity - kayit: dev eski tek sayfalik form (NEW_UI_ENABLED=false baseline) vs yeni 3 adimli sihirbazin birlesimi.
  # Flag ACIK varsayar. FORM GONDERILMEZ: adimlar "Devam Et" ile gecilir, "Kayit Ol" tiklanmaz -> kayit/kullanici olusmaz.
  # @parity kosumuna dahildir: mvn test -Dtest=UITestRunner -Denv=dev "-Dcucumber.filter.tags=@parity" -Dfaturalab.open.reports=false
  @parity @parity-kayit-tam
  Scenario: PARITY-KAYIT-TAM - yeni kayit sihirbazinin 3 adimi dev eski tek sayfalik kayit formuyla karsilastirilir
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] benzersiz kayit test verisi uretilir
    And [ORTAK] kayit ekrani acilir ve form alan envanteri alinir
    And [ORTAK] kayit 1. adim doldurulur
    And [ORTAK] kayit 2. adim doldurulur
    Then [ORTAK] kayit adimlari birlestirilip dev eski kayit formu ile karsilastirilir
    And [ORTAK] tum kontroller degerlendirilir

  # 2. hesap (ayni e-posta, farkli VKN) Admin > Firma Listesi > Alici/FK ekle dialogundan acilir => VERI YAZAR. WIP: step'ler pending.
  @ortak-hesap-secim @wip
  Scenario: ORTAK-HESAP-SECIM - ayni e-postaya bagli 2 hesapla giriste hesap secim dialogu
    When [ORTAK] admin dialogundan ayni e-postayla ikinci hesap acilir
    Then [ORTAK] giriste hesap secim dialogu acilir ve GIT ile ana sayfaya gecilir

  # S132 (#5982): ikinci hesap kosumdan once v2_QA db_query --write ile kopyalanir, kosum sonrasi silinir. Flag ACIK varsayar.
  @ortak-hesap-secim-s132
  Scenario: ORTAK-HESAP-SECIM-S132 - ayni e-postali 2 hesapla giriste yeni tasarim hesap secim dialogu
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] S132 son uctan-uca kullanicisi ve ikinci hesabi DB'den alinir
    Then [ORTAK] S132 giriste hesap secim dialogu acilir ve GIT ile ana sayfaya gecilir
    And [ORTAK] tum kontroller degerlendirilir

  # S132 #5980 ek: hatali sifre uyarisi + ayni e-postali 2 hesapla hesap secim dialogu.
  # Ikinci hesap kosumdan once v2_QA'da DB'ye kopyalanir, kosum sonrasi silinir. Flag ACIK varsayar.
  @repro-5980 @ortak-giris-ek-s132
  Scenario: ORTAK-GIRIS-EK-S132 - hatali sifre uyarisi ve hesap secim dialogu yeni giris ekraniyla
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] S132 "261112031338" damgali uctan-uca kullanicisi ve ikinci hesabi DB'den alinir
    And [ORTAK] S132 hatali sifre ile giris uyarisi dogrulanir
    Then [ORTAK] S132 giriste hesap secim dialogu acilir ve GIT ile ana sayfaya gecilir
    And [ORTAK] tum kontroller degerlendirilir

  # S132 #5987/#5988: yeni kabuk ADMIN icin acilir, gezilir, sonra bos'a geri alinip eski kabuk dogrulanir. GLOBAL ayar yazar.
  @ortak-kabuk-s132
  Scenario: ORTAK-KABUK-S132 - yeni kabuk (Sidebar+Navbar) ADMIN ile gezilir, geri alinir, eski kabuk regresyonsuz
    When [ORTAK] on durum okunur
    And [ORTAK] admin olarak girilip Web Ayarlari acilir
    And [ORTAK] S132 yeni menu kullanici tipleri "ADMIN" yapilip kaydedilir
    Then [ORTAK] S132 DB'de NEW_SHELL_USER_TYPES "ADMIN" olur
    When [ORTAK] S132 admin yeniden girilir ve "Yeni" kabuk dogrulanip menuler gezilir
    And [ORTAK] S132 yeni kabukta Uygulama Ayarlari acilir
    And [ORTAK] S132 yeni menu kullanici tipleri "" yapilip kaydedilir
    Then [ORTAK] S132 DB'de NEW_SHELL_USER_TYPES "" olur
    When [ORTAK] S132 admin yeniden girilir ve "Eski" kabuk dogrulanip menuler gezilir
    Then [ORTAK] tum kontroller degerlendirilir

  # S132 #5988 (12.11.2026): yeni kabuk Admin icin TAM menu envanteri, her oge, akordeon, logo, profil, guvenli cikis,
  # eski kabukla parite; sonra ayar bos'a geri alinip eski kabuk regresyonu. GLOBAL ayar yazar (sonunda geri alinir).
  @repro-5988
  Scenario: ORTAK-KABUK-5988 - yeni kabuk (Navbar+Sidebar) Admin ile tam gezilir, eski kabukla parite, geri alinir
    When [ORTAK] on durum okunur
    And [ORTAK] admin olarak girilip Web Ayarlari acilir
    And [ORTAK] 5988 eski kabuk admin menu envanteri alinir
    And [ORTAK] admin olarak girilip Web Ayarlari acilir
    And [ORTAK] S132 yeni menu kullanici tipleri "ADMIN" yapilip kaydedilir
    Then [ORTAK] S132 DB'de NEW_SHELL_USER_TYPES "ADMIN" olur
    When [ORTAK] 5988 admin yeniden girilir
    And [ORTAK] 5988 yeni kabuk tam menu envanteri gezilir
    And [ORTAK] 5988 logo ve profil alani dogrulanir
    And [ORTAK] 5988 guvenli cikis onay sorar ve cikis kaydedilir
    And [ORTAK] 5988 admin yeniden girilir
    And [ORTAK] S132 yeni kabukta Uygulama Ayarlari acilir
    And [ORTAK] S132 yeni menu kullanici tipleri "" yapilip kaydedilir
    Then [ORTAK] S132 DB'de NEW_SHELL_USER_TYPES "" olur
    When [ORTAK] S132 admin yeniden girilir ve "Eski" kabuk dogrulanip menuler gezilir
    Then [ORTAK] tum kontroller degerlendirilir

  # S132 #5980/#5981: Admin + Alici + Finansal Kurum girisi yeni tasarimla (+ iki adimli dogrulama), sifremi unuttum/sifirlama.
  # Alici/FK kullanicilari kosumdan once v2_QA'da DB'ye kopyalanir, kosum sonrasi silinir. Flag ACIK varsayar. VERI YAZAR (sifre).
  @repro-5980 @ortak-roller-s132
  Scenario: ORTAK-ROLLER-S132 - Admin, Alici ve Finansal Kurum yeni giris ekraniyla girer (sifre sifirlama + OTP)
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] S132 giris ekrani klavye ve ekran okuyucu ozellikleri dogrulanir
    And [ORTAK] S132 admin yeni giris formuyla girilir
    When [ORTAK] S132 "BUYER" rol kullanicisi kurulum dosyasindan alinir
    And [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] DB'de yeni sifirlama anahtari uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    And [ORTAK] yeni sifre ile giris yapilir ve OTP kodu DB'den girilir
    Then [ORTAK] S132 rol ana sayfasi acilir ve DB'de son giris guncellenir
    When [ORTAK] S132 "FACTORING" rol kullanicisi kurulum dosyasindan alinir
    And [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] DB'de yeni sifirlama anahtari uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    And [ORTAK] yeni sifre ile giris yapilir ve OTP kodu DB'den girilir
    Then [ORTAK] S132 rol ana sayfasi acilir ve DB'de son giris guncellenir
    And [ORTAK] tum kontroller degerlendirilir

  # S132 #5981: Sifremi Unuttum + Sifre Sifirla ekranlarinda klavye (EN, logo) ve yeni sifre uzunluk siniri; S132 Alici kullanicisiyla.
  @repro-5981 @ortak-sifre-s132
  Scenario: ORTAK-SIFRE-S132 - Sifremi unuttum/sifirlama klavye erisimi ve uzunluk siniri, sonra yeni sifreyle giris
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] S132 "BUYER" rol kullanicisi kurulum dosyasindan alinir
    And [ORTAK] S132 sifremi unuttum ekraninda EN ve logo klavyeyle kullanilir
    And [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] DB'de yeni sifirlama anahtari uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] S132 sifre sifirlama ekraninda klavye ve 30 karakter siniri kontrol edilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    And [ORTAK] yeni sifre ile giris yapilir ve OTP kodu DB'den girilir
    Then [ORTAK] S132 rol ana sayfasi acilir ve DB'de son giris guncellenir
    And [ORTAK] tum kontroller degerlendirilir

  # S132 #5987: AppShell ayristirma — 03.11 commit'iyle getAppShell()'e gecen Tedarikci ekranlari (eski kabuk).
  # Normal: dialoglar acilir. Blok: kosumdan once v2_QA'da blacklist(blockerid=0, VKN 4050604050) eklenir, sonra silinir.
  @repro-5987 @ortak-appshell-s132
  Scenario: ORTAK-APPSHELL-S132 - Tedarikci Yuklenmisler/Taslak Teklif Talepleri aksiyonlari AppShell uzerinden calisir
    When [ORTAK] on durum okunur
    And [ORTAK] S132 tedarikci "tzf.company.impersonate.identifier" olarak girilir
    And [ORTAK] S132 Yuklenmisler'de TEKLIF AL ile teklif talebi dialogu "acilir"
    And [ORTAK] S132 Taslak Teklif Talepleri'nde satir aksiyonu ile dialog "acilir"
    Then [ORTAK] tum kontroller degerlendirilir

  @repro-5987-blok @ortak-appshell-blok-s132
  Scenario: ORTAK-APPSHELL-BLOK-S132 - Admin engelli Tedarikcide ayni aksiyonlar uyari verir
    When [ORTAK] on durum okunur
    And [ORTAK] S132 tedarikci "tzf.company.impersonate.identifier" olarak girilir
    And [ORTAK] S132 Yuklenmisler'de TEKLIF AL ile teklif talebi dialogu "engellenir"
    And [ORTAK] S132 Taslak Teklif Talepleri'nde satir aksiyonu ile dialog "engellenir"
    Then [ORTAK] tum kontroller degerlendirilir

  # flag KAPALI iken: ayni ekranlarin eski tasarim referansi (form GONDERILMEZ; bos-Devam-Et dogrulamasi sunucuya gitmez)
  @ortak-legacy-referans
  Scenario: ORTAK-LEGACY - eski tasarimda ayni ekranlar ve dogrulama davranislari referans alinir
    When [ORTAK] on durum okunur
    And [ORTAK] "Legacy" tasarimi onkosul olarak dogrulanir
    And [ORTAK] giris, kayit ve sifremi unuttum ekranlari acilip envanter referansi alinir
    And [ORTAK] kayit ekrani acilir ve form alan envanteri alinir
    And [ORTAK] kayit 1. adimda bos Devam Et ile zorunlu alan uyarisi dogrulanir
    And [ORTAK] kayit 1. adimda zayif sifre ile sifre gucu gostergesi ve uyari dogrulanir
    Then [ORTAK] tum kontroller degerlendirilir

  # #5982 Hesap secim dialogu (ChooseLoginDialog -> NEW_UI_ENABLED=true ise ChooseLoginDialogDasein).
  # Onkosul (v2_QA): s5982_hesap.py --setup -> ayni SIFRELI e-postali 2 hesap (Alici 1633 + FK 1704 kopyasi), otpstatus OFF.
  # Sifremi unuttum akisi iki hesabi da uygulama bellek onbellegine (UserModel.appUsers) alir. VERI YAZAR (sifre, lastlogindate).
  @repro-5982 @ortak-hesap-secim-5982 @wp5982
  Scenario: HESAP-SECIM-5982 - ayni e-postali 2 hesapla giriste yeni tasarim hesap secim dialogu (OTP kapali yol)
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] 5982 hesap secim kullanicilari kurulum dosyasindan alinir sifre eki "eV"
    And [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] 5982 sifirlama anahtari hesaplardan birine uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    Then [ORTAK] 5982 giris yapilir ve hesap secim dialogu dogrulanir
    And [ORTAK] 5982 dialogda klavye gezinmesi dogrulanir
    And [ORTAK] 5982 giris yapilir ve dialog ESC ile kapatilir
    When [ORTAK] 5982 giris yapilir ve "test banka" hesabi GIT ile secilir
    And [ORTAK] 5982 giris yapilir ve "test otomasyon sadece alici" hesabi GIT ile secilir
    Then [ORTAK] tum kontroller degerlendirilir

  # Onkosul: s5982_hesap.py --otp EMAIL (onbellek bu senaryodaki sifre sifirlamasiyla tazelenir).
  @repro-5982 @ortak-hesap-secim-5982-otp @wp5982
  Scenario: HESAP-SECIM-5982-OTP - iki adimli dogrulama sonrasi hesap secim dialogu, X ile kapatma, GIT
    When [ORTAK] on durum okunur
    And [ORTAK] "Dasein" tasarimi onkosul olarak dogrulanir
    And [ORTAK] 5982 hesap secim kullanicilari kurulum dosyasindan alinir sifre eki "dW"
    And [ORTAK] cikis yapilir ve Sifremi unuttum ekrani acilir
    And [ORTAK] sifremi unuttum ekrani alan envanteri dogrulanir ve e-posta gonderilir
    Then [ORTAK] 5982 sifirlama anahtari hesaplardan birine uretilir
    When [ORTAK] sifirlama linki DB'deki anahtarla acilir
    And [ORTAK] sifre sifirlama ekrani dogrulanir ve yeni sifre belirlenir
    Then [ORTAK] 5982 giris yapilir ve hesap secim dialogu dogrulanir
    And [ORTAK] 5982 dialog X ile kapatilir ve giris ekranina donulur
    When [ORTAK] 5982 giris yapilir ve "test banka" hesabi GIT ile secilir
    Then [ORTAK] tum kontroller degerlendirilir

  # Parite referansi: NEW_UI_ENABLED=false iken (once @ortak-flag-off, sonra MUTLAKA @ortak-flag-on) eski dialog. Sifre: OTP senaryosundaki "bY".
  @repro-5982 @ortak-hesap-secim-5982-legacy @ortak-legacy-referans @wp5982
  Scenario: HESAP-SECIM-5982-LEGACY - eski tasarim hesap secim dialogu (parite referansi)
    When [ORTAK] on durum okunur
    And [ORTAK] 5982 hesap secim kullanicilari kurulum dosyasindan alinir sifre eki "eV"
    Then [ORTAK] 5982 giris yapilir ve hesap secim dialogu dogrulanir
    And [ORTAK] 5982 dialogda klavye gezinmesi dogrulanir
    And [ORTAK] 5982 giris yapilir ve dialog ESC ile kapatilir
    When [ORTAK] 5982 giris yapilir ve "test otomasyon sadece alici" hesabi GIT ile secilir
    Then [ORTAK] tum kontroller degerlendirilir
