# Sprint 134 QA kanit toplama: Admin Raporlar sekmeleri YENI KABUK (MainViewV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup1/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) ve @After ile geri alir.
@ui @v2 @v2-admin @regression @global-ayar @repro-s134-v2-admin @wp6165 @wp6166 @wp6167 @wp6168 @wp6181 @wp6182
Feature: REPRO S134 V2 Admin Raporlar

  Scenario: S134-V2-ADMIN - yeni kabukta Raporlar sekmeleri ekran goruntuleri
    When [S134] on durum okunur
    And [S134] NEW_SHELL_USER_TYPES "ADMIN" yapilir
    And [S134] admin giris yapar ve yeni kabuk dogrulanir
    And [S134] Raporlar acilir ve her sekme icin ekran goruntusu ve DOM kaniti alinir
    And [S134] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134] DB read-back ve degerlendirme

  @s134-6165 @wp6165
  Scenario: S134-V2-ADMIN-6165 - Gunluk Islemler sekmesi (grup6)
    When [S134] on durum okunur
    And [S134] NEW_SHELL_USER_TYPES "ADMIN" yapilir
    And [S134] admin giris yapar ve yeni kabuk dogrulanir
    And [S134] Gunluk Islemler icin ekran goruntusu, DOM ve filtre kaniti alinir
    And [S134] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134] DB read-back ve degerlendirme
