# Gorsel kanit: #6113 (admin Hesap Ayarlari), #6108 (Navbar icerigi + temizlenmesi), #6109 (V2 dialog), #6090 (not).
@ui @v2 @v2-admin @regression @repro-v2menu @repro-6113 @wp6090 @wp6108 @wp6109 @wp6113
Feature: REPRO 6113 - admin menuleri ve V2 dialog gorsel kaniti

  @r6113-yeni @wp6113
  Scenario: R6113-YENI - admin yeni kabuk
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubunda "kullanici bilgileri" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "sifre degistir" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "e-posta degistir" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "iki adimli dogrulama" ekrani acilir ve envanterlenir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    And [v2m] "ana sayfa" grubunda "kullanicilar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni admin ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "bize ulasin" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6113-eski @wp6113
  Scenario: R6113-ESKI - admin eski kabuk
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubunda "kullanici bilgileri" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "sifre degistir" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "e-posta degistir" ekrani acilir ve envanterlenir
    And [v2m] "hesap ayarlari" grubunda "iki adimli dogrulama" ekrani acilir ve envanterlenir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    Then [v2m] tum kontroller degerlendirilir

  @r6113-temizlik @wp6113
  Scenario: R6113-TEMIZLIK - admin yeni kabuga geri
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
