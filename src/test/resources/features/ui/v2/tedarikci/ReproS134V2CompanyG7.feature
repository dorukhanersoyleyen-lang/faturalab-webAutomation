# Sprint 134 QA kanit toplama: Tedarikci Grup 7 (#6341 Bayiler, #6343 Finansal Kurumlar, #6350 Cari Hesap, #6352 Entegrasyon Ayarlari) YENI KABUK.
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup7/.
# GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) + firma 998'e gecici test verisi ekler; hepsi @After ile geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g7 @wp6341 @wp6343 @wp6344 @wp6350 @wp6352
Feature: REPRO S134 V2 Tedarikci Grup 7

  Scenario: S134-V2-COMPANY-G7 - yeni kabukta tedarikci Grup 7 ekranlari ve tablo islevleri
    When [S134G7] on durum okunur
    And [S134G7] gecici test verisi hazirlanir
    And [S134G7] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G7] firma 998 gecilir
    And [S134G7] bayiler ekrani kaniti
    And [S134G7] finansal kurumlar ekrani kaniti
    And [S134G7] cari hesap ekrani kaniti
    And [S134G7] entegrasyon ayarlari ekrani kaniti
    And [S134G7] gecici test verisi geri alinir
    And [S134G7] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G7] DB read-back ve degerlendirme

  @g7cari @wp6350
  Scenario: S134-V2-COMPANY-G7-CARI - Cari Hesap Son 1 yil sayfalama ve toplamlar (yalniz #6350)
    When [S134G7] on durum okunur
    And [S134G7] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G7] firma 998 gecilir
    And [S134G7] cari hesap sayfalama kaniti
    And [S134G7] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G7] DB read-back ve degerlendirme

  @g7ent @wp6352
  Scenario: S134-V2-COMPANY-G7-ENT - Entegrasyon Ayarlari aksiyonlari (yalniz #6352)
    When [S134G7] on durum okunur
    And [S134G7] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G7] firma 998 gecilir
    And [S134G7] entegrasyon aksiyon kaniti
    And [S134G7] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G7] DB read-back ve degerlendirme

  @g8dts @wp6344
  Scenario: S134-V2-COMPANY-G8-DTS - Dogrudan Tahsilat Ayarlari ekrani ve aksiyonlari (yalniz #6344)
    When [S134G7] on durum okunur
    And [S134G7] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G7] firma 998 gecilir
    And [S134G7] dogrudan tahsilat ayarlari kaniti
    And [S134G7] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G7] DB read-back ve degerlendirme
