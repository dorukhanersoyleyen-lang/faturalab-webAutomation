# Sprint 134 QA: #6294 Ihale Bilgileri (CompanyTenderDetailDialogV2) - TEK hedefli 3. kosum.
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup13/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) + dev DB (tender 901/876 baslama tarihi); hepsi geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g13 @wp6294
Feature: REPRO S134 V2 Tedarikci Grup 13B - Ihale Bilgileri (#6294)

  Scenario: S134-V2-COMPANY-G13B - eski + yeni Ihale Bilgileri dialogu
    When [S134G13B] on durum okunur ve ihale verisi hazirlanir
    And [S134G13] firma 56 gecilir eski kabuk
    And [S134G13B] eski ihale bilgileri yakalanir
    And [S134G13] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G13] firma 56 gecilir
    And [S134G13B] 6294 yeni dialog islevleri
    And [S134G13] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G13] DB read-back ve degerlendirme
