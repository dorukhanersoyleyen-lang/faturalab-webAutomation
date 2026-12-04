# OP#6083 Roller (RolesAndPrivilegesView, commit c09a6a7da). Alici 596 Yonetim Paneli - Kullanicilar - Roller sekmesi.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6083 @wp6083
Feature: REPRO 6083 - Alici Roller sekmesi eski ve yeni kabuk

  @r6083-kurulum
  Scenario: R6083-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6083-yeni
  Scenario: R6083-YENI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "kullanicilar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "roller" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6083-eski
  Scenario: R6083-ESKI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "kullanicilar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "roller" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6083-temizlik
  Scenario: R6083-TEMIZLIK
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
