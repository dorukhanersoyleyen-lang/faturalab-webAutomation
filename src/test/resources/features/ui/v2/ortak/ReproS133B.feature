# Sprint 133 #6078 Kullanici Bilgileri (yeni tasarim) ve #6079 Bildirimlerim - tek seferlik repro (S133B)
# Kanit: v2_QA/output/screenshots/repro_6078_20261120 ve repro_6079_20261120 (adim_*.png + evidence_adim_*.txt)
# Ilerleme: v2_QA/output/reports/repro_progress_s133b_20261120.md
# Kosum sirasi (SIRALI): @s133b-kurulum -> @s133b-6078 -> @s133b-6078-eski -> @s133b-dasein-bayrak -> @s133b-6079 -> @s133b-temizlik
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-s133b" -Dfaturalab.open.reports=false

@ui @v2 @v2-ortak @regression @global-ayar @repro-s133b @wp6078 @wp6079
Feature: REPRO S133B - #6078 Kullanici Bilgileri (yeni tasarim) ve #6079 Bildirimlerim

  @s133b-kurulum
  Scenario: S133B-KURULUM - on durum, test admin, yeni kabuk ADMIN
    When [S133] on durum DB'den okunur
    And [S133] test admin SQL ile uretilir
    And [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "ADMIN" yapilir
    And [S133] test admin giris yapar ve yeni kabuk dogrulanir
    Then [S133] tum kontroller degerlendirilir

  @s133b-6078 @wp6078
  Scenario: S133B-6078 - Kullanici Bilgileri yeni tasarim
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

  @s133b-6078-eski @wp6078
  Scenario: S133B-6078-ESKI - eski tasarim (NEW_SHELL bos)
    When [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "" yapilir
    And [S133] test admin giris yapar ve eski kabuk dogrulanir
    And [S133B] eski kabukta Kullanici Bilgileri acilir gorunum dogrulanir ve alan guncellenip geri alinir
    Then [S133] tum kontroller degerlendirilir

  @s133b-dasein-bayrak
  Scenario: S133B-DASEIN-BAYRAK (K-1) - eski kabukta Dasein UI butonu
    When [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "" yapilir
    And [S133] test admin giris yapar ve eski kabuk dogrulanir
    And [S133B] eski kabukta ana menude Dasein UI butonu aranir
    Then [S133] tum kontroller degerlendirilir

  @s133b-6079 @wp6079
  Scenario: S133B-6079 - Bildirimlerim (yeni tasarim acilamiyor; eski tasarim regresyonu)
    When [S133] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "ADMIN" yapilir
    And [S133] test admin giris yapar ve yeni kabuk dogrulanir
    And [S133B] ADMIN yeni kabukta Hesap Ayarlari altinda Bildirimlerim olmadigi gosterilir
    And [S133B] test admin ile tedarikci kullanicisina GIT yapilir ve Bildirimlerim eski tasarimla acilir
    And [S133B] bildirim satiri degistirilir Guncelle ile kaydedilir DB okunur ve geri alinir
    And [S133B] ayni islem bir Alici kullanicisiyla yalniz acilis icin tekrarlanir
    Then [S133] tum kontroller degerlendirilir

  @s133b-temizlik
  Scenario: S133B-TEMIZLIK - ayar geri alma, bildirim geri alma, test admin silme
    When [S133B] tedarikci bildirim ayarlari baslangic degerine esit dogrulanir
    And [S133] NEW_SHELL_USER_TYPES bos degilse geri alinir
    And [S133] test admin ve bagli satirlar silinir
    Then [S133] tum kontroller degerlendirilir
