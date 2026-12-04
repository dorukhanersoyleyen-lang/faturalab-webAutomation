# OP#6287 Ticari Isletme - Bayi (Dogrudan Tahsilat) menu sinifi (CompanyDealerMenuView) yeni kabuga (commit 039f13281). Tek seferlik test.
# Komut: mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-6287" -Dfaturalab.open.reports=false
# Kullanicilar: 138 (BCD rol 2, dealerenabled=true), 133 (CDE rol 2, dealerenabled=false -> grup gizli), 1674 (CDE rol 8: 100/211 yok -> grup gizli)
# Grup kosulu kabukta: MENU_ADMIN_PANEL(100) & MENU_DEALER(211) & company.dealerenabled
@ui @v2 @v2-tedarikci @regression @repro-v2menu @repro-6287 @wp6287
Feature: REPRO 6287 - Ticari Isletme - Bayi (Dogrudan Tahsilat) menusu eski ve yeni kabuk

  @r6287-kurulum
  Scenario: R6287-KURULUM - on durum ve COMPANY yeni kabuga alinir
    When [v2m] on durum okunur ve yeni kabuk tipi "COMPANY" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6287-yeni
  Scenario: R6287-YENI - yeni kabukta dogrudan tahsilat
    When [v2m] "ticari isletme" sekmesinden "138" kullanicisi "yeni" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "yeni" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "yeni" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    Then [v2m] tum kontroller degerlendirilir

  @r6287-eski
  Scenario: R6287-ESKI - eski kabukta dogrudan tahsilat ve karsilastirma
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] "ticari isletme" sekmesinden "138" kullanicisi "eski" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    And [v2m] "ticari isletme" sekmesinden "133" kullanicisi "eski" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    And [v2m] "ticari isletme" sekmesinden "1674" kullanicisi "eski" kabukta acilir
    And [v2m] "dogrudan tahsilat" grubu envanterlenir, tiklanir ve beklenen listeyle karsilastirilir:
      """
      grup ; 100 & 211 & sql:SELECT c.dealerenabled FROM appuser u JOIN company c ON c.id=u.companyid WHERE u.id=?
      bayiler ; 211 & 212|213
      bayi limitleri ; 211 & 214
      finansal kurumlar ; 211 & 215
      dogrudan tahsilat ayarlari ; 211 & 216
      """
    And [v2m] eski ve yeni kabuk envanterleri karsilastirilir
    Then [v2m] tum kontroller degerlendirilir

  @r6287-temizlik
  Scenario: R6287-TEMIZLIK - ayar geri alma dogrulamasi
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
