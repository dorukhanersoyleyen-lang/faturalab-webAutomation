# OP#6106 Eski menude Dasein UI demo menusu (fix ee60f3766: DASEIN_UI_ENABLED=false).
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6106" -Dfaturalab.open.reports=false
@ui @v2 @v2-admin @regression @repro-v2menu @repro-6106 @wp6106
Feature: REPRO 6106 - Eski kabukta admin icin Dasein UI butonu gorunmemeli

  @r6106-kurulum
  Scenario: R6106-KURULUM - admin eski kabuga alinir
    When [v2m] admin eski kabuga alinir
    Then [v2m] tum kontroller degerlendirilir

  @r6106-eski
  Scenario: R6106-ESKI - eski kabukta ust butonlar ve Yonetim Paneli
    When [v2m] eski kabukta admin ust butonlari ve Dasein UI denetlenir
    Then [v2m] tum kontroller degerlendirilir

  @r6106-temizlik
  Scenario: R6106-TEMIZLIK - ADMIN yeni kabuga geri alinir
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
