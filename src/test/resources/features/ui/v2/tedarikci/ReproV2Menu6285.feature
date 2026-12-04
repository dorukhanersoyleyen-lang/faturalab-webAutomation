# OP#6285 Ticari Isletme - Ana Sayfa menu sinifi (CompanyDashboardMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6285" -Dfaturalab.open.reports=false
# Kullanicilar: 138 (BCD rol 2 Super), 133 (CDE rol 2 Super), 1674 (CDE rol 8 Yonetici: yalniz 130,140,150,164)
# Not: "Odeme Yukumlulukleri" kosulu kodda (A && WL!=null) ? .. : true -> WL yokken yetkiden bagimsiz gorunur (eski kodla ayni).
@ui @v2 @v2-tedarikci @regression @repro-v2menu @repro-6285 @wp6285
Feature: REPRO 6285 - Ticari Isletme Ana Sayfa menusu eski ve yeni kabuk

  @r6285-kurulum
  Scenario: R6285-KURULUM - on durum ve COMPANY yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "COMPANY" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6285-yeni
  Scenario: R6285-YENI - yeni kabukta Ana Sayfa
    When [v2m] "ticari isletme" sekmesinden "138" kullanicisi "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6285-eski
  Scenario: R6285-ESKI - eski kabukta Ana Sayfa ve karsilastirma
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] "ticari isletme" sekmesinden "138" kullanicisi "eski" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "eski" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "eski" kabukta acilir
    And [v2m] "ana sayfa" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      yuklenmisler ; 130
      odeme yukumlulukleri ; *
      islemdekiler ; 140
      iskonto edilenler ; 140
      arsivdekiler ; 150
      taslak teklif talepleri ; 164
      ihaleler ; 165|166
      dogrudan tahsilat sistemi ; 218
      vdmk ; 174
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6285-temizlik
  Scenario: R6285-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
