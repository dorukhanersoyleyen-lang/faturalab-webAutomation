# Sprint 133 "V2 | Ortak" task'lari: #6075 E-Posta Degistir, #6076 Iki Adimli Dogrulama, #6077 Sifre Degistir (yeni Dasein tasarimi),
# #5984/#5985 kayit sozlesme baglantilari, #6076 ortak bilesen (Validator/FormFieldHelperText) regresyonu.
# Tek seferlik repro. Kanit: v2_QA/output/screenshots/repro_<id>_20261120/adim_<id>.png + evidence_adim_<id>.txt
# Ilerleme: v2_QA/output/reports/repro_progress_s133_ortak_20261120.md
# KOSUM SIRASI (SIRALI; ayni anda baska Selenium kosusu olmasin):
#   @s133-kurulum -> @s133-6075 -> @s133-6076 -> @s133-6077 -> @s133-eski -> @s133-5984 -> @s133-ortak-regresyon -> @s133-temizlik
# Test admin (SQL ile uretilen) state: target/s133_state.properties. NEW_SHELL_USER_TYPES kurulumda ADMIN, @s133-eski basinda BOS yapilir.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@s133-6075" -Dfaturalab.open.reports=false

@ui @v2 @v2-ortak @regression @global-ayar @repro-s133-ortak @wp5984 @wp5985 @wp6075 @wp6076 @wp6077
Feature: REPRO S133 - Ortak: hesap ayarlari yeni tasarimi, kayit sozlesme baglantilari, ortak bilesen regresyonu

  @s133-kurulum
  Scenario: S133-KURULUM - on durum, test admin uretimi, yeni kabuk ADMIN
    When [S133] on durum DB'den okunur
    And [S133] test admin SQL ile uretilir
    And [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "ADMIN" yapilir
    And [S133] test admin giris yapar ve yeni kabuk dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133-6075 @wp6075
  Scenario: S133-6075 - E-Posta Degistir yeni tasarim
    When [S133] test admin giris yapar ve yeni kabuk dogrulanir
    And [S133] "E-Posta Değiştir" ekrani acilir ve yeni tasarim dogrulanir
    And [S133] e-posta negatif dogrulamalari
    And [S133] e-posta onay penceresi Vazgec ve ESC ile kod gondermez
    And [S133] e-posta Onayla ile kod adimina gecer, yanlis ve bos kod denenir
    And [S133] e-posta dogru kodla degisir ve yeni e-postayla giris yapilir
    Then [S133] tum kontroller degerlendirilir

  @s133-6076 @wp6076
  Scenario: S133-6076 - Iki Adimli Dogrulama yeni tasarim
    When [S133] test admin giris yapar ve yeni kabuk dogrulanir
    And [S133] "İki Adımlı Doğrulama" ekrani acilir ve yeni tasarim dogrulanir
    And [S133] OTP E-Posta secimi Hayir ve Evet ile guncellenir
    And [S133] OTP Google Authenticator anahtar, QR ve yenileme dogrulanir
    And [S133] OTP Google Authenticator guncellenir ve Kapali yapilir
    Then [S133] tum kontroller degerlendirilir

  @s133-6077 @wp6077
  Scenario: S133-6077 - Sifre Degistir yeni tasarim
    When [S133] test admin giris yapar ve yeni kabuk dogrulanir
    And [S133] "Şifre Değiştir" ekrani acilir ve yeni tasarim dogrulanir
    And [S133] sifre negatif dogrulamalari
    And [S133] sifre onay penceresi Vazgec sifreyi degistirmez
    And [S133] sifre onayla degisir, yeni sifreyle giris yapilir eski sifre reddedilir
    Then [S133] tum kontroller degerlendirilir

  @s133-eski
  Scenario: S133-ESKI - eski tasarim regresyonu (NEW_SHELL_USER_TYPES bos)
    When [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "" yapilir
    And [S133] test admin giris yapar ve eski kabuk dogrulanir
    And [S133] eski tasarim uc ekran acilir ve negatifler dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133-5984 @wp5984 @wp5985
  Scenario: S133-5984-5985 - Kayit Ol 3. adim sozlesme baglantilari
    When [S133] kayit sihirbazi 3. adima getirilir
    And [S133] sozlesme satirlari baglantilar ve dialog yoklugu dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133-ortak-regresyon
  Scenario: S133-ORTAK - oturumsuz ekranlarda alan alti mesaj regresyonu
    When [S133] giris ekraninda bos gonderim ve alan alti mesaj dogrulanir
    And [S133] sifremi unuttum ekraninda bos ve gecersiz e-posta dogrulanir
    And [S133] kayit 1. ve 2. adimda bos Devam Et ve VKN bilgi metni dogrulanir
    And [S133] sifre sifirla ekraninda bozuk link ve gecerli link dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133-temizlik
  Scenario: S133-TEMIZLIK - ayar geri alma ve test admin silme
    When [S133] NEW_SHELL_USER_TYPES bos degilse geri alinir
    And [S133] test admin ve bagli satirlar silinir
    Then [S133] tum kontroller degerlendirilir
