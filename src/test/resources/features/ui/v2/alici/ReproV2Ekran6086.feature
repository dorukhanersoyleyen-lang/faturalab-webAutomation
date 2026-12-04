# OP#6086 Bakiyeler ekrani yeni tasarim (DisplayBalanceView, commit 243ecc542). Admin Raporlar - Bakiyeler sekmesi; Alici 596 Tedarikci Yonetimi - Bakiyeler.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6086 @wp6086
Feature: REPRO 6086 - Bakiyeler ekrani eski ve yeni kabuk

  @r6086-kurulum
  Scenario: R6086-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-yeni-alici
  Scenario: R6086-YENI-ALICI
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "bakiyeler" ekrani acilir ve envanterlenir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-eski-alici
  Scenario: R6086-ESKI-ALICI
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "tedarikci yonetimi" grubunda "bakiyeler" ekrani acilir ve envanterlenir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "bakiyeler"
    Then [v2m] tum kontroller degerlendirilir

  @r6086-yeni-admin
  Scenario: R6086-YENI-ADMIN
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubunda "raporlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "bakiyeler" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "filtrele" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-eski-admin
  Scenario: R6086-ESKI-ADMIN
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "ana sayfa" grubunda "raporlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "bakiyeler" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-temizlik
  Scenario: R6086-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
