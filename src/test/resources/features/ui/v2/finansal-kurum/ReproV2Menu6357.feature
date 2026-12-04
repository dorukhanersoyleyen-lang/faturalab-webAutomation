# OP#6357 Finansal Kurum - Hesap Ayarlari menu sinifi (FactoringUserMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6357" -Dfaturalab.open.reports=false
# Kullanicilar: 226 (Akbank rol 3, 6 oge), 368 (rol 7: 330-380 yok ama 511 var -> Bildirimlerim gorunur)
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6357 @wp6357
Feature: REPRO 6357 - Finansal Kurum - Hesap Ayarlari menusu eski ve yeni kabuk

  @r6357-kurulum
  Scenario: R6357-KURULUM - on durum ve FACTORING yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6357-yeni
  Scenario: R6357-YENI - yeni kabukta hesap ayarlari
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 310
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 330|340|350|360|370|380|511
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "yeni" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 310
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 330|340|350|360|370|380|511
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6357-eski
  Scenario: R6357-ESKI - eski kabukta hesap ayarlari ve karsilastirma
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 310
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 330|340|350|360|370|380|511
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "eski" kabukta acilir
    And [v2m] "hesap ayarlari" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; *
      kullanici bilgileri ; *
      sirket bilgileri ; 310
      sifre degistir ; *
      e-posta degistir ; *
      iki adimli dogrulama ; *
      bildirimlerim ; 330|340|350|360|370|380|511
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6357-temizlik
  Scenario: R6357-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
