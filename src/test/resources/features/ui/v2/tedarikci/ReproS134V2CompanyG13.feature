# Sprint 134 QA: Grup 13 Teklif Talebi / Ihale dialoglari (#6301 CompanyAuctionApprovalDialogV2, #6294 CompanyTenderDetailDialogV2; #6297/#6298 V2 dialoglari dev'de acilamaz - kod kaniti).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup13/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) + dev DB (auction 79502/79358, tender 901, gecici WAITING); hepsi geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g13 @wp6294 @wp6297 @wp6298 @wp6301
Feature: REPRO S134 V2 Tedarikci Grup 13 Teklif Talebi ve Ihale dialoglari

  Scenario: S134-V2-COMPANY-G13 - eski + yeni Teklif Talebi Ayrintilari ve Ihale Bilgileri dialoglari
    When [S134G13] on durum okunur ve veri hazirlanir
    And [S134G13] firma 56 gecilir eski kabuk
    And [S134G13] eski ekranlar yakalanir
    And [S134G13] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G13] firma 56 gecilir
    And [S134G13] 6301 yeni dialog islevleri
    And [S134G13] 6294 yeni dialog islevleri
    And [S134G13] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G13] DB read-back ve degerlendirme
