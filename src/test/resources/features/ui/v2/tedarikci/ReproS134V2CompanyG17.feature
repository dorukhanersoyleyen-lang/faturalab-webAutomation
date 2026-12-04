# Sprint 134 QA: Grup 17 (#6291 CompanyFreezeDialogV2, #6310 CompanyEditAccountSettingsDialogV2, #6394 Kullanici Bilgileri alt satiri + FinBind).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup17/. GLOBAL: NEW_SHELL_USER_TYPES ve rol 2 FinBind yetkisi (101) gecici degisir, baslangic degerine geri alinir.
# Firma 998 verisi: company satiri (telefon NULL, adres, state FROZEN) snapshot'tan geri yazilir. Petek kullanilmaz.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g17 @wp6291 @wp6310 @wp6394
Feature: REPRO S134 V2 Tedarikci Grup 17 Hesap Ayarlari dialoglari ve Kullanici Bilgileri alt satiri

  Scenario: S134-V2-COMPANY-G17 - eski + yeni Hesabi Dondur, Sirket Bilgileri Duzenle, Kullanici Bilgileri alt satiri
    When [S134G17] on durum okunur
    And [S134G17] FinBind yetkisi gecici eklenir
    And [S134G17] eski kabuk hazirlanir
    And [S134G17] eski ekranlar yakalanir
    And [S134G17] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G17] eksik bilgi ile firma 998 gecilir
    And [S134G17] 6394 kullanici bilgileri alt satiri
    And [S134G17] 6310 duzenle dialogu
    And [S134G17] 6291 hesabi dondur dialogu
    And [S134G17] FinBind yetkisi geri alinir
    And [S134G17] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G17] DB read-back ve degerlendirme

  # 2. (son) kosum: yalniz #6310 - Duzenle Yonetim Paneli > Sirket Bilgileri'nden acilir
  Scenario: S134-V2-COMPANY-G17-R2 - yeni Sirket Bilgileri Duzenle (Yonetim Paneli yolu)
    When [S134G17] on durum okunur
    And [S134G17] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G17] firma 998 gecilir yeni kabuk
    And [S134G17] 6310 duzenle dialogu
    And [S134G17] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G17] DB read-back ve degerlendirme
