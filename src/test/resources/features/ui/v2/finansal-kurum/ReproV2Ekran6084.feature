# OP#6084 Referans Onayi / Onay Bekleyen Ticari Isletmeler (ReferencedCompanyListView, commit 607c93dd5 + 35b0db996). Finansal Kurum 226 Yonetim Paneli - Referans Onayi. Veri yazan adim YOK.
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6084 @wp6084
Feature: REPRO 6084 - Referans Onayi eski ve yeni kabuk

  @r6084-kurulum
  Scenario: R6084-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6084-yeni
  Scenario: R6084-YENI
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "referans onayi" ekrani acilir ve envanterlenir
    And [v2m] ekranda "ticari isletme listesi davet et" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6084-eski
  Scenario: R6084-ESKI
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "referans onayi" ekrani acilir ve envanterlenir
    And [v2m] ekranda "ticari isletme listesi davet et" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "referans onayi"
    Then [v2m] tum kontroller degerlendirilir

  @r6084-temizlik
  Scenario: R6084-TEMIZLIK
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
