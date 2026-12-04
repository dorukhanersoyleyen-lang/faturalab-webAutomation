# OP#6107 "V2 | Admin | Raporlar ekranı header yeni tasarıma geçiş" (fix commit 22bce2926).
# Tek seferlik repro/test. Kanit: v2_QA/output/screenshots/repro_6107_20261125/adim_<N>.png + evidence_adim_<N>.txt
# Ilerleme: v2_QA/output/reports/test_progress_6107.md
# KOSUM SIRASI (SIRALI): @r6107-kurulum -> @r6107-yeni -> @r6107-eski -> @r6107-temizlik
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@r6107-kurulum" -Dfaturalab.open.reports=false

@ui @v2 @v2-admin @regression @global-ayar @repro-6107 @wp6107
Feature: REPRO 6107 - Admin Raporlar ekrani header yeni tasarim (Navbar) ve eski tasarim regresyonu

  @r6107-kurulum
  Scenario: R6107-KURULUM - on durum, test admin uretimi, yeni kabuk ADMIN
    When [6107] on durum DB'den okunur
    And [6107] test admin SQL ile uretilir
    And [6107] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "ADMIN" yapilir
    Then [6107] tum kontroller degerlendirilir

  @r6107-yeni
  Scenario: R6107-YENI - yeni kabuk Raporlar Navbar
    When [6107] test admin giris yapar ve yeni kabuk dogrulanir
    And [6107] Raporlar acilir ve Navbar yapisi dogrulanir
    And [6107] tum sekmeler gezilir ve Navbar icerigi sekmeye gore dogrulanir
    And [6107] Teklif Talepleri sekmesinde filtre uygulanir etiket kapatilir ve Tumunu Temizle calisir
    And [6107] Raporu Indir cift tiklamada hata vermez
    And [6107] baska menuye gecilince Navbar Raporlar parcalarindan temizlenir
    Then [6107] tum kontroller degerlendirilir

  @r6107-eski
  Scenario: R6107-ESKI - yeni kabuk kapali Raporlar eski tasarim
    When [6107] admin Web Ayarlari'nda NEW_SHELL_USER_TYPES "" yapilir
    And [6107] test admin giris yapar ve eski kabuk dogrulanir
    And [6107] eski tasarimda Raporlar acilir sekmeler ve filtre dogrulanir
    Then [6107] tum kontroller degerlendirilir

  @r6107-temizlik
  Scenario: R6107-TEMIZLIK - ayar geri alma ve test admin silme
    When [6107] NEW_SHELL_USER_TYPES onceki degere geri alinir
    And [6107] test admin ve bagli satirlar silinir
    Then [6107] tum kontroller degerlendirilir
