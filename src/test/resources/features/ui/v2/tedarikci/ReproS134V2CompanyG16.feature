# Sprint 134 QA: Grup 16 (#6307 CompanyAddEditFactoringDialogV2, #6329 CompanyIntegrationCodeDialogV2; #6308/#6326 dev'de acilmiyor - kod kaniti).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup16/. GLOBAL ayar (NEW_SHELL_USER_TYPES) eski kabuk icin gecici degisir, baslangic degerine geri alinir.
# Firma 998 verisi: companyfactoring (yeni satir silinir, satir 19 geri yazilir), company.integratorpassword (baslangica alinir).
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g16 @wp6307 @wp6308 @wp6326 @wp6329
Feature: REPRO S134 V2 Tedarikci Grup 16 Faktoring + Entegrasyon Kodu dialoglari

  Scenario: S134-V2-COMPANY-G16 - eski + yeni Finansal Kurum Ekle/Duzenle ve Entegrasyon Kodu dialoglari
    When [S134G16] on durum okunur
    And [S134G16] eski kabuk hazirlanir
    And [S134G16] eski dialoglar yakalanir
    And [S134G16] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G16] firma 998 gecilir
    And [S134G16] 6307 yeni dialog islevleri
    And [S134G16] 6329 yeni dialog islevleri
    And [S134G16] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G16] DB read-back ve degerlendirme
