# OP#6080 Kriter Tablolari yeni tasarim (commit e95377773 + f6f99c6e9). Admin (Kriter Tablolari) + Finansal Kurum 226 (Tablolar).
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6080 @wp6080
Feature: REPRO 6080 - Kriter Tablolari ekrani eski ve yeni kabuk

  @r6080-kurulum
  Scenario: R6080-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6080-yeni-fk
  Scenario: R6080-YENI-FK
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tablolar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "yeni kriter degeri ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6080-eski-fk
  Scenario: R6080-ESKI-FK
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "tablolar" ekrani acilir ve envanterlenir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "tablolar"
    Then [v2m] tum kontroller degerlendirilir

  @r6080-yeni-admin
  Scenario: R6080-YENI-ADMIN
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] ekranda "tablo ayarlari" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "yeni kriter tanimi ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "tablo degerleri" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6080-eski-admin
  Scenario: R6080-ESKI-ADMIN
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "kriter tablolari" ekrani acilir ve envanterlenir
    And [v2m] ekranda "tablo ayarlari" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "tablo degerleri" tiklanir ve sonuc kaydedilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "kriter tablolari"
    Then [v2m] tum kontroller degerlendirilir

  @r6080-temizlik
  Scenario: R6080-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
