# Sprint 134 QA: Grup 11 filtre dialoglari (#6289 CompanyFilterDialogV2, #6290 CompanyDealersFilterDialogV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup11/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES); @After ile geri alinir.
# Yazilan baska veri: kayitli filtre (QA-S134G11*), test icinde silinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g11 @wp6289 @wp6290
Feature: REPRO S134 V2 Tedarikci Grup 11 filtre dialoglari

  Scenario: S134-V2-COMPANY-G11 - eski + yeni filtre dialoglari (Arsivdekiler, Iskonto Edilenler, Cari Hesap, Bayiler, Bayi Limitleri)
    When [S134G11] on durum okunur
    And [S134G11] firma cde gecilir eski kabuk
    And [S134G11] eski filtre dialogu "arsivdekiler" "6289_eski_arsivdekiler"
    And [S134G11] eski filtre dialogu "iskonto edilenler" "6289_eski_iskonto"
    And [S134G11] eski filtre dialogu "cari hesap" "6289_eski_cari"
    And [S134G11] firma vestel gecilir eski kabuk
    And [S134G11] eski filtre dialogu "bayiler" "6290_eski_bayiler"
    And [S134G11] eski filtre dialogu "bayi limitleri" "6290_eski_bayi_limitleri"
    And [S134G11] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G11] firma cde gecilir
    And [S134G11] arsivdekiler filtre dialogu
    And [S134G11] iskonto edilenler filtre dialogu
    And [S134G11] cari hesap filtre dialogu
    And [S134G11] firma vestel gecilir
    And [S134G11] bayiler filtre dialogu
    And [S134G11] bayi limitleri filtre dialogu
    And [S134G11] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G11] DB read-back ve degerlendirme

  Scenario: S134-V2-COMPANY-G11-R2 - 2. deneme: eski Cari Hesap/Bayiler/Bayi Limitleri + yeni Arsivdekiler/Cari Hesap/Bayiler/Bayi Limitleri islevleri
    When [S134G11] on durum okunur
    And [S134G11] firma cde gecilir eski kabuk
    And [S134G11] eski filtre dialogu "cari hesap" "6289_eski_cari"
    And [S134G11] firma vestel gecilir eski kabuk
    And [S134G11] eski filtre dialogu "bayiler" "6290_eski_bayiler"
    And [S134G11] eski filtre dialogu "bayi limitleri" "6290_eski_bayi_limitleri"
    And [S134G11] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G11] firma cde gecilir
    And [S134G11] arsivdekiler filtre dialogu
    And [S134G11] cari hesap filtre dialogu
    And [S134G11] firma vestel gecilir
    And [S134G11] bayiler filtre dialogu
    And [S134G11] bayi limitleri filtre dialogu
    And [S134G11] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G11] DB read-back ve degerlendirme
