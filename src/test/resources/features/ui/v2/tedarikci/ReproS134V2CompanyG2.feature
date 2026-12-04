# Sprint 134 QA kanit toplama: Tedarikci Ana Sayfa ekranlari YENI KABUK (MainViewV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup2/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) ve @After ile geri alir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g2 @wp6333 @wp6334 @wp6335 @wp6336 @wp6337 @wp6338 @wp6339
Feature: REPRO S134 V2 Tedarikci Grup 2

  Scenario: S134-V2-COMPANY-G2 - yeni kabukta tedarikci Ana Sayfa ekranlari
    When [S134G2] on durum okunur
    And [S134G2] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G2] admin giris yapar, tedarikciye gecilir ve yeni kabuk dogrulanir
    And [S134G2] tedarikci Ana Sayfa ekranlari icin ekran goruntusu ve DOM kaniti alinir
    And [S134G2] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G2] DB read-back ve degerlendirme
