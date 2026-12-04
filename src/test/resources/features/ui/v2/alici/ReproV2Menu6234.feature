# OP#6234 Alici - Hesap Ayarlari menu sinifi (BuyerAccountSettingsMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Kanit: v2_QA/output/screenshots/repro_6234_<tarih>/ ; ilerleme: v2_QA/output/reports/test_progress_6234.md
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6234" -Dfaturalab.open.reports=false
# Kullanicilar: 596 (ALBC rol 12 Super), 595 (ALBC rol 15 Yonetici: 4110 yok), 1724 (Cinar rol 17 Imzaci: 4110/4430/4440 yok)
@ui @v2 @v2-alici @regression @repro-v2menu @repro-6234 @wp6234
Feature: REPRO 6234 - Alici Hesap Ayarlari menusu eski ve yeni kabuk

  @r6234-kurulum
  Scenario: R6234-KURULUM - on durum ve BUYER yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "BUYER" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6234-yeni
  Scenario: R6234-YENI - yeni kabukta Hesap Ayarlari
    When [v2m] "alici" sekmesinden "596" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    And [v2m] "alici" sekmesinden "595" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    And [v2m] "alici" sekmesinden "1724" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6234-eski
  Scenario: R6234-ESKI - eski kabukta Hesap Ayarlari ve karsilastirma
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    And [v2m] "alici" sekmesinden "595" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    And [v2m] "alici" sekmesinden "1724" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      kullanici bilgileri ; *
      sirket bilgileri ; 4110
      sifre degistir ; *
      e-posta degistir ; *
      bildirimlerim ; 4430|4440
      iki adimli dogrulama ; 4430|4440
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6234-temizlik
  Scenario: R6234-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "BUYER" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
