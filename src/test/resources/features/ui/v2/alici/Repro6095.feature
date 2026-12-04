# OP#6095 XML fatura yukleme onay sureci (commit bbaa0cd9b). ALBC (buyer 2), yukleyen 155, onaylayan 596.
# Ayar buyer.invoiceuploadapprovalprocesscontrol kosum oncesi/sonrasi dev DB'den acilir/geri alinir.
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6095 @wp6095
Feature: REPRO 6095 - XML fatura yukleme onay paketi

  @r6095-acik
  Scenario: R6095-KURULUM-YUKLEME - surec acik, yukleyen 155
    When [v2m] 6095 baslangic durumu kaydedilir, onay sureci "acik" beklenir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tek" yuklemesi yapilir
    And [v2m] 6095 "zip" yuklemesi yapilir
    And [v2m] 6095 "coklu" yuklemesi yapilir
    And [v2m] 6095 "mukerrer" yuklemesi yapilir
    And [v2m] 6095 "tedarikcisiz" yuklemesi yapilir
    And [v2m] 6095 "tek" paketi "kendi-gorur" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6095-acik
  Scenario: R6095-ONAY - onaylayan 596
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tek" paketi "onayla" ile islenir
    And [v2m] 6095 "coklu" paketi "reddet" ile islenir
    And [v2m] 6095 onceki kosumun "P2026_112" paketi "artik" anahtariyla tanimlanir
    And [v2m] 6095 "artik" paketi "reddet" ile islenir
    And [v2m] 6095 "tedarikcisiz" paketi "reddet" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6095-kapali
  Scenario: R6095-KAPALI - surec kapali regresyon
    When [v2m] 6095 baslangic durumu kaydedilir, onay sureci "kapali" beklenir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "kapali" yuklemesi yapilir
    Then [v2m] tum kontroller degerlendirilir
