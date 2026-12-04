# OP#6355 Finansal Kurum - Ana Sayfa menu sinifi (FactoringDashboardMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6355" -Dfaturalab.open.reports=false
# Kullanicilar: 226 (Akbank rol 3 Super, 7 oge), 368 (D Yatirim rol 7 Sistem Yoneticisi: 330-380 yok -> grup bos/gizli)
# V2 grubu en az 1 oge varsa gorunur.
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6355 @wp6355
Feature: REPRO 6355 - Finansal Kurum - Ana Sayfa menusu eski ve yeni kabuk

  @r6355-kurulum
  Scenario: R6355-KURULUM - on durum ve FACTORING yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6355-yeni
  Scenario: R6355-YENI - yeni kabukta ana sayfa
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 330|340|350|360|370|380
      aktif ; 330
      teklif verdiklerim ; 340
      teklif bekleyenler ; 350
      kazandiklarim ; 360
      iskonto edilenler ; 360
      kaybettiklerim ; 370
      iptal edilenler ; 380
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 330|340|350|360|370|380
      aktif ; 330
      teklif verdiklerim ; 340
      teklif bekleyenler ; 350
      kazandiklarim ; 360
      iskonto edilenler ; 360
      kaybettiklerim ; 370
      iptal edilenler ; 380
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6355-eski
  Scenario: R6355-ESKI - eski kabukta ana sayfa ve karsilastirma
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 330|340|350|360|370|380
      aktif ; 330
      teklif verdiklerim ; 340
      teklif bekleyenler ; 350
      kazandiklarim ; 360
      iskonto edilenler ; 360
      kaybettiklerim ; 370
      iptal edilenler ; 380
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "eski" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 330|340|350|360|370|380
      aktif ; 330
      teklif verdiklerim ; 340
      teklif bekleyenler ; 350
      kazandiklarim ; 360
      iskonto edilenler ; 360
      kaybettiklerim ; 370
      iptal edilenler ; 380
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6355-temizlik
  Scenario: R6355-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
