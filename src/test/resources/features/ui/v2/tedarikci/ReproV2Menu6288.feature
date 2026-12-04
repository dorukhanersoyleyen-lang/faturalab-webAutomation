# OP#6288 Ticari Isletme - Hesap Ayarlari menu sinifi (CompanyUserMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6288" -Dfaturalab.open.reports=false
# Kullanicilar: 138 (BCD rol 2 Super, 6 oge), 1674 (CDE rol 8 Yonetici: 110 yok -> Sirket Bilgileri gizli)
@ui @v2 @v2-tedarikci @regression @repro-v2menu @repro-6288 @wp6288
Feature: REPRO 6288 - Ticari Isletme - Hesap Ayarlari menusu eski ve yeni kabuk

  @r6288-kurulum
  Scenario: R6288-KURULUM - on durum ve COMPANY yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "COMPANY" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6288-yeni
  Scenario: R6288-YENI - yeni kabukta hesap ayarlari
    When [v2m] "ticari isletme" sekmesinden "138" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 110
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 130|140|150
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 110
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 130|140|150
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6288-eski
  Scenario: R6288-ESKI - eski kabukta hesap ayarlari ve karsilastirma
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] "ticari isletme" sekmesinden "138" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 110
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 130|140|150
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 110
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 130|140|150
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6288-temizlik
  Scenario: R6288-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
