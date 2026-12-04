# OP#6089 Teklif Verilebilecek Alicilar (FactoringCustomersView, commit 2e0c458b1). Finansal Kurum 226, Firma Engelle - Izin Ver ikinci sekmesi. Veri yazan adim YOK (Izin Ver bos alanla).
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6089 @wp6089
Feature: REPRO 6089 - Teklif Verilebilecek Alicilar eski ve yeni kabuk

  @r6089-kurulum
  Scenario: R6089-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6089-yeni
  Scenario: R6089-YENI
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "izin ver" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "liste ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6089-eski
  Scenario: R6089-ESKI
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "izin ver" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "liste ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6089-temizlik
  Scenario: R6089-TEMIZLIK
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
