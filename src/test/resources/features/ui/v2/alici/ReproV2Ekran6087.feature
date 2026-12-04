# OP#6087 Tablo Degerleri (DisplayCriteriaColumnValueView). Ayri commit yok, kod #6080 commit e95377773 icinde. Alici 596 Tedarikci Yonetimi - Kriter Tablolari.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6087 @wp6087
Feature: REPRO 6087 - Alici Kriter Tablolari Tablo Degerleri eski ve yeni kabuk

  @r6087-kurulum
  Scenario: R6087-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6087-yeni
  Scenario: R6087-YENI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni kriter degeri ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6087-eski
  Scenario: R6087-ESKI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni kriter degeri ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "kriter tablolari"
    Then [v2m] tum kontroller degerlendirilir

  @r6087-temizlik
  Scenario: R6087-TEMIZLIK
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
