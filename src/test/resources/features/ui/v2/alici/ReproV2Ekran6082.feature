# OP#6082 Tatiller ekrani yeni tasarim (DisplayHolidaysView, commit dac52cf1a). Admin + Alici 596 (Yonetim Paneli - Tatiller).
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6082 @wp6082
Feature: REPRO 6082 - Tatiller ekrani eski ve yeni kabuk

  @r6082-kurulum
  Scenario: R6082-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6082-yeni-alici
  Scenario: R6082-YENI-ALICI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    Then [v2m] tum kontroller degerlendirilir

  @r6082-eski-alici
  Scenario: R6082-ESKI-ALICI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    Then [v2m] tum kontroller degerlendirilir

  @r6082-yeni-admin
  Scenario: R6082-YENI-ADMIN
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni tatil ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "duzenle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6082-eski-admin
  Scenario: R6082-ESKI-ADMIN
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tatiller" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni tatil ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "tatiller"
    Then [v2m] tum kontroller degerlendirilir

  @r6082-temizlik
  Scenario: R6082-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
