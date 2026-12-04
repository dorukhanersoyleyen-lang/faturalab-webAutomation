# OP#6088 Finansal Kurumlar (BuyerFactoringView, commit 606292826). Alici 596 Tedarikci Yonetimi - Finansal Kurumlar. Veri yazan adim YOK.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6088 @wp6088
Feature: REPRO 6088 - Alici Finansal Kurumlar eski ve yeni kabuk

  @r6088-kurulum
  Scenario: R6088-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6088-yeni
  Scenario: R6088-YENI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "finansal kurumlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "anlasmali finansal kurum ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6088-eski
  Scenario: R6088-ESKI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "finansal kurumlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "anlasmali finansal kurum ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "finansal kurumlar"
    Then [v2m] tum kontroller degerlendirilir

  @r6088-temizlik
  Scenario: R6088-TEMIZLIK
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
