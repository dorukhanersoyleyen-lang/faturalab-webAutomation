# OP#6087 ek dogrulama (26.11.2026): ilk kosumda ust tablodan kriter secilmedigi icin "Yeni Kriter Degeri Ekle" pasifti ve Tablo Degerleri bos kaldi.
# Bu senaryo once kriteri secip Tablo Degerleri gridini ve ekleme dialogunu eski ve yeni tasarimda dener. Kayit yapilmaz (esc).
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6087 @r6087-ek @wp6087
Feature: REPRO 6087 EK - Tablo Degerleri kriter secimi eski ve yeni kabuk

  @r6087-ek-kurulum
  Scenario: R6087-EK-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6087-ek-yeni
  Scenario: R6087-EK-YENI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] gridde "albc hizmet bedeli" satiri secilir
    And [v2m] ekranda "yeni kriter degeri ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6087-ek-eski
  Scenario: R6087-EK-ESKI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] gridde "albc hizmet bedeli" satiri secilir
    And [v2m] ekranda "yeni kriter degeri ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6087-ek-temizlik
  Scenario: R6087-EK-TEMIZLIK
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
