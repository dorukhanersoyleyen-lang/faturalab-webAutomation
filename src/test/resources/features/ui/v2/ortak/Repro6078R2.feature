# #6078 Kullanici Bilgileri (yeni tasarim) - 2. tur yeniden test (26.11.2026, fix 613cbcc07 + ee60f3766)
# Kanit: v2_QA/output/screenshots/repro_6078_20261126 (-Drepro.runDate=20261126)
# On kosul: NEW_SHELL_USER_TYPES = ADMIN (-Drepro.shellInitial=ADMIN); sonunda ADMIN'e geri alinir
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6078" -Drepro.runDate=20261126 -Drepro.shellInitial=ADMIN -Dfaturalab.open.reports=false
# Commit/push YAPILMAZ (tek seferlik repro).

@ui @v2 @v2-ortak @regression @global-ayar @repro-s133b @repro-6078 @wp6078
Feature: REPRO #6078 R2 - Kullanici Bilgileri yeni tasarim yeniden test

  @s133b-kurulum
  Scenario: 6078R2-KURULUM - on durum, test admin, yeni kabuk (ADMIN zaten acik)
    When [S133] on durum DB'den okunur
    And [S133] test admin SQL ile uretilir
    And [S133] test admin giris yapar ve yeni kabuk dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133b-6078
  Scenario: 6078R2 - Kullanici Bilgileri yeni tasarim
    When [S133B] Kullanici Bilgileri ekrani acilir ve yeni tasarim yapisi dogrulanir
    And [S133B] ad bos ve gecersiz telefon negatifleri dogrulanir
    And [S133B] ad gorev telefon ve dil guncellenir DB ve arayuz dili dogrulanir
    And [S133B] fotograf dialogu acilir ve yapisi dokumante edilir
    And [S133B] png yuklenir ve Iptal ile kayit olmaz
    And [S133B] yuklenen dosya X ile kaldirilir ve Ekle denenir
    And [S133B] png yuklenir ve Ekle ile kaydedilir
    And [S133B] dosya tipleri ve boyut denenir
    And [S133B] fotograf kaldirma onayi Vazgec sonra onay ile silinir
    Then [S133] tum kontroller degerlendirilir

  @s133b-6078-eski
  Scenario: 6078R2-ESKI - eski tasarim (NEW_SHELL bos) + Dasein UI butonu yok
    When [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "" yapilir
    And [S133] test admin giris yapar ve eski kabuk dogrulanir
    And [S133B] eski kabukta Kullanici Bilgileri acilir gorunum dogrulanir ve alan guncellenip geri alinir
    And [S133B] eski kabukta ana menude Dasein UI butonu aranir
    Then [S133] tum kontroller degerlendirilir

  @s133b-temizlik
  Scenario: 6078R2-TEMIZLIK - ayari ADMIN'e geri al, test admin sil
    When [S133] NEW_SHELL_USER_TYPES "ADMIN" degerine geri alinir
    And [S133] test admin ve bagli satirlar silinir
    Then [S133] tum kontroller degerlendirilir
