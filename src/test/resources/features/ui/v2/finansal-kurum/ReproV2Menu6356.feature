# OP#6356 Finansal Kurum - Yonetim Paneli menu sinifi (FactoringAccountMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6356" -Dfaturalab.open.reports=false
# Kullanicilar: 226 (Akbank ALL, rol 3), 148 (LMN MARKETPLACE, rol 3 -> Limit ve Fiyat Yonetimi gizli), 368 (rol 7: 508/509 yok -> Onay Talepleri, Tatiller gizli)
# Tablolar (401|402) dev'de hicbir finansal kurum rolunde yok -> uc kullanicida gizli beklenir.
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6356 @wp6356
Feature: REPRO 6356 - Finansal Kurum - Yonetim Paneli menusu eski ve yeni kabuk

  @r6356-kurulum
  Scenario: R6356-KURULUM - on durum ve FACTORING yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6356-yeni
  Scenario: R6356-YENI - yeni kabukta yonetim paneli
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    And [v2m] "finansal kurum" sekmesinden "148" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6356-eski
  Scenario: R6356-ESKI - eski kabukta yonetim paneli ve karsilastirma
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    And [v2m] "finansal kurum" sekmesinden "148" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    And [v2m] "finansal kurum" sekmesinden "368" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 300
      sirket bilgileri ; 310
      entegrasyon ayarlari ; 310
      limit ve fiyat yonetimi ; 310 & sql:SELECT f.offertype<>'MARKETPLACE' FROM appuser u JOIN factoring f ON f.id=u.factoringid WHERE u.id=?
      tablolar ; 401|402
      kullanicilar ; 320
      onay talepleri ; 508
      bildirimler ; 312
      firma engelle - izin ver ; 313
      referans onayi ; 316
      tatiller ; 509
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6356-temizlik
  Scenario: R6356-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
