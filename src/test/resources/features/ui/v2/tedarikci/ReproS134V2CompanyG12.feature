# Sprint 134 QA: Grup 12 bayi dialoglari (#6321 CompanyEditDealerLimitDialogV2, #6322 CompanyAddEditDealerDialogV2) + #6290 ek filtre maddeleri.
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup12/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) + dev DB (dealer 27, dealerlimit 57, QA-S134G12 bayileri); hepsi geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g12 @wp6290 @wp6321 @wp6322
Feature: REPRO S134 V2 Tedarikci Grup 12 bayi dialoglari

  @wp6290
  Scenario: S134-V2-COMPANY-G12 - eski + yeni Bayi Ekle/Duzenle ve Bayi Limiti Duzenle dialoglari, #6290 ek filtre maddeleri
    When [S134G12] on durum okunur
    And [S134G12] firma vestel gecilir eski kabuk
    And [S134G12] eski dialoglar yakalanir
    And [S134G12] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G12] firma vestel gecilir
    And [S134G12] bayi limitleri filtre ek maddeleri ve limit duzenle dialogu
    And [S134G12] bayi ekle duzenle dialogu
    And [S134G12] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G12] DB read-back ve degerlendirme
