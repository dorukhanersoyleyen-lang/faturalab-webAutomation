# OP#6231/#6232/#6233 "Buyer menu siniflarini yeni kabuga tasima" (fix commit 039f13281).
# Tek seferlik test. Kanit: v2_QA/output/screenshots/repro_6231_20261125/adim_<N>.png + evidence_adim_<N>.txt
# Ilerleme: v2_QA/output/reports/test_progress_6231.md
# KOSUM SIRASI (SIRALI, tek mvn kosumu): kurulum -> yeni -> eski -> temizlik
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6231" -Dfaturalab.open.reports=false

@ui @v2 @v2-alici @regression @global-ayar @repro-6231 @wp6231 @wp6232 @wp6233
Feature: REPRO 6231 - Alici menu gruplari (Ana Sayfa, Yonetim Paneli, Tedarikci Yonetimi) eski ve yeni kabuk

  @r6231-kurulum @wp6231
  Scenario: R6231-KURULUM - on durum ve BUYER yeni kabuga alinir
    When [6231] on durum DB'den okunur
    And [6231] Web Ayarlari'nda yeni kabuk tipleri BUYER olarak acilir
    Then [6231] tum kontroller degerlendirilir

  @r6231-yeni @wp6231
  Scenario: R6231-YENI - yeni kabukta alici menu envanteri
    When [6231] "SUPER" alicisi ile "yeni" kabukta envanter cikarilir ve ogeler tiklanir
    And [6231] "YONETICI" alicisi ile "yeni" kabukta envanter cikarilir ve ogeler tiklanir
    And [6231] "IMZACI" alicisi ile "yeni" kabukta envanter cikarilir ve ogeler tiklanir
    Then [6231] tum kontroller degerlendirilir

  @r6231-eski @wp6231
  Scenario: R6231-ESKI - eski kabukta alici menu envanteri ve karsilastirma
    When [6231] Web Ayarlari'nda yeni kabuk tipleri onceki degere alinir
    And [6231] "SUPER" alicisi ile "eski" kabukta envanter cikarilir ve ogeler tiklanir
    And [6231] "YONETICI" alicisi ile "eski" kabukta envanter cikarilir ve ogeler tiklanir
    And [6231] "IMZACI" alicisi ile "eski" kabukta envanter cikarilir ve ogeler tiklanir
    And [6231] eski ve yeni kabuk envanterleri karsilastirilir
    Then [6231] tum kontroller degerlendirilir

  @r6231-temizlik @wp6231
  Scenario: R6231-TEMIZLIK - ayar geri alma dogrulamasi
    When [6231] Web Ayarlari'nda yeni kabuk tipleri onceki degere alinir
    And [6231] temizlik dogrulanir
    Then [6231] tum kontroller degerlendirilir
