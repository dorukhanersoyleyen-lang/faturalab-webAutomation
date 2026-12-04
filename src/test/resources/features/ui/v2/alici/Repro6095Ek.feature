# OP#6095 ek kosum (27.11): yukleyen kendi paketi (taze giris), tedarikcisiz tek XML, surec kapali regresyon + tedarikcisiz 2 XML.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6095 @wp6095
Feature: REPRO 6095 EK

  @r6095-ek-acik
  Scenario: R6095-EK-ACIK - kendi paketi ve tedarikcisiz tek XML
    When [v2m] 6095 baslangic durumu kaydedilir, onay sureci "acik" beklenir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tedarikcisiz-tek" yuklemesi yapilir
    Then [v2m] tum kontroller degerlendirilir

  @r6095-ek-acik
  Scenario: R6095-EK-RED - tedarikcisiz tek paketi reddedilir
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tedarikcisiz-tek" paketi "reddet" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6095-ek-kapali
  Scenario: R6095-EK-KAPALI - surec kapali regresyon
    When [v2m] 6095 baslangic durumu kaydedilir, onay sureci "kapali" beklenir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "kapali" yuklemesi yapilir
    And [v2m] 6095 "tedarikcisiz-kapali" yuklemesi yapilir
    Then [v2m] tum kontroller degerlendirilir
