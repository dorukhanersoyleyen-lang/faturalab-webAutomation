# OP#6286 Ticari Isletme - Yonetim Paneli menu sinifi (CompanyAccountMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6286" -Dfaturalab.open.reports=false
# Kullanicilar: 138 (BCD rol 2 Super), 133 (CDE rol 2 Super), 1674 (CDE rol 8 Yonetici: 100 yok -> grup gizli)
# Not: "Alicilar" kosulu 115 && (WL config yok || quickOffer) -> dev ana alan adinda WL yok, 115 yeterli.
@ui @v2 @v2-tedarikci @regression @repro-v2menu @repro-6286 @wp6286
Feature: REPRO 6286 - Ticari Isletme Yonetim Paneli menusu eski ve yeni kabuk

  @r6286-kurulum
  Scenario: R6286-KURULUM - on durum ve COMPANY yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "COMPANY" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6286-yeni
  Scenario: R6286-YENI - yeni kabukta Yonetim Paneli
    When [v2m] "ticari isletme" sekmesinden "138" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6286-eski
  Scenario: R6286-ESKI - eski kabukta Yonetim Paneli ve karsilastirma
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] "ticari isletme" sekmesinden "138" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100
      sirket bilgileri ; 110
      kullanicilar ; 120
      onay talepleri ; 151
      bildirimler ; 124
      alicilar ; 115
      limitler ; 99
      cari hesap ; 117
      sozlesmeler ; 113
      entegrasyon ayarlari ; 110
      referans onayi ; 112
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6286-temizlik
  Scenario: R6286-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
