# OP#6074 "Admin | Raporlar: cok filtrede Filtrele/Indir gorunmuyor"
# Kanit: v2_QA/output/screenshots/repro_6074_20261126/adim_<N>.png ; kontrol ozeti: v2_QA/output/reports/repro_6074_checks_*.json
# KOSUM SIRASI: @r6074-yeni -> @r6074-eski -> @r6074-temizlik
# Komut: mvn test -Dtest=UITestRunner -Denv=dev "-Dcucumber.filter.tags=@r6074-yeni" -Dfaturalab.open.reports=false

@ui @v2 @v2-admin @regression @global-ayar @repro-6074 @wp6074
Feature: REPRO 6074 - Admin Raporlar cok filtrede Filtrele/Indir gorunurlugu

  @r6074-yeni
  Scenario: R6074-YENI - yeni kabuk (NEW_SHELL_USER_TYPES=ADMIN) Raporlar cok filtre
    When [6074] on durum DB'den okunur
    And [6074] admin giris yapar
    And [6074] Raporlar sekmelerinde cok filtre uygulanir ve butonlar 1920 ve 1366 genislikte olculur
    Then [6074] tum kontroller degerlendirilir

  @r6074-eski
  Scenario: R6074-ESKI - eski kabuk Raporlar ve Firma Listesi cok filtre
    When [6074] on durum DB'den okunur
    And [6074] NEW_SHELL_USER_TYPES "" yapilir
    And [6074] admin giris yapar
    And [6074] Raporlar sekmelerinde cok filtre uygulanir ve butonlar 1920 ve 1366 genislikte olculur
    And [6074] Firma Listesi ekraninda cok filtre uygulanir ve butonlar olculur
    Then [6074] tum kontroller degerlendirilir

  @r6074-temizlik
  Scenario: R6074-TEMIZLIK - NEW_SHELL_USER_TYPES onceki degere
    When [6074] NEW_SHELL_USER_TYPES "ADMIN" yapilir
    Then [6074] tum kontroller degerlendirilir
