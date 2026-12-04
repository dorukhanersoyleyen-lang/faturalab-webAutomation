# Sprint 134 QA: Grup 14 DTS dialoglari (#6299 CompanyCalculateBatchDetailDialogV2, #6315 CompanyBatchDetailDialogV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup14/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) + firma 998 taze DRAFT DTS (API); Devam Et akisi dts satirini degistirir; hepsi geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g14 @wp6299 @wp6315
Feature: REPRO S134 V2 Tedarikci Grup 14 DTS dialoglari

  Scenario: S134-V2-COMPANY-G14 - eski + yeni Toplu Islem Hesaplama Bilgileri ve Toplu Islem Bilgileri dialoglari
    When [S134G14] on durum okunur ve veri hazirlanir
    And [S134G14] firma 998 gecilir eski kabuk
    And [S134G14] eski dialoglar yakalanir
    And [S134G14] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G14] firma 998 gecilir
    And [S134G14] 6299 yeni dialog islevleri
    And [S134G14] 6315 yeni dialog islevleri
    And [S134G14] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G14] DB read-back ve degerlendirme
