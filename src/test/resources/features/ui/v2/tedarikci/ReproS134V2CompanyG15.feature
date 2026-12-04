# Sprint 134 QA: Grup 15 Odeme dialoglari (#6300 dev'de acilmiyor - kod kaniti; #6302 CompanyAddPaymentDialogV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup15/. GLOBAL ayar (NEW_SHELL_USER_TYPES) eski kabuk icin gecici degisir, baslangic degerine geri alinir. Paynet odemesi YAPILMAZ.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g15 @wp6300 @wp6302
Feature: REPRO S134 V2 Tedarikci Grup 15 Odeme dialoglari

  Scenario: S134-V2-COMPANY-G15 - eski + yeni Odeme Bilgileri Girisi dialogu
    When [S134G15] on durum okunur
    And [S134G15] eski kabuk hazirlanir
    And [S134G15] eski Odeme Ekle dialogu yakalanir
    And [S134G15] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G15] firma 998 gecilir
    And [S134G15] 6302 yeni dialog islevleri
    And [S134G15] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G15] DB read-back ve degerlendirme
