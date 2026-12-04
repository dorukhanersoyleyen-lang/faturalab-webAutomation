# Sprint 134 QA yeniden test: Grup 10 (#6333 Yuklenmisler, #6337 Arsivdekiler, #6339 Dogrudan Tahsilat Sistemi, #6342 Bayi Limitleri) YENI KABUK.
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup10/.
# GLOBAL ayar yazar (NEW_SHELL_USER_TYPES); @After ile geri alinir. Baska veri yazilmaz.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g10 @wp6333 @wp6337 @wp6339 @wp6342
Feature: REPRO S134 V2 Tedarikci Grup 10

  Scenario: S134-V2-COMPANY-G10 - yeniden test: 4 ekran, duzeltme olcumleri ve tablo islevleri
    When [S134G10] on durum okunur
    And [S134G10] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G10] firma 998 gecilir
    And [S134G10] yuklenmisler ekrani kaniti
    And [S134G10] arsivdekiler ekrani kaniti
    And [S134G10] dogrudan tahsilat ekrani kaniti
    And [S134G10] firma vestel gecilir
    And [S134G10] bayi limitleri ekrani kaniti
    And [S134G10] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G10] DB read-back ve degerlendirme

  @g10bayi @wp6342
  Scenario: S134-V2-COMPANY-G10-BAYI - yalniz #6342 Bayi Limitleri (Vestel)
    When [S134G10] on durum okunur
    And [S134G10] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G10] firma vestel gecilir
    And [S134G10] bayi limitleri ekrani kaniti
    And [S134G10] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G10] DB read-back ve degerlendirme

  @g10yuk @wp6333
  Scenario: S134-V2-COMPANY-G10-YUK - yalniz #6333 Yuklenmisler
    When [S134G10] on durum okunur
    And [S134G10] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G10] firma 998 gecilir
    And [S134G10] yuklenmisler ekrani kaniti
    And [S134G10] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G10] DB read-back ve degerlendirme

  Scenario: S134-V2-COMPANY-G10-R2 - 2. deneme: Yuklenmisler, Arsivdekiler, DTS (ust cubuk islevleri)
    When [S134G10] on durum okunur
    And [S134G10] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G10] firma 998 gecilir
    And [S134G10] yuklenmisler ekrani kaniti
    And [S134G10] arsivdekiler ekrani kaniti
    And [S134G10] dogrudan tahsilat ekrani kaniti
    And [S134G10] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G10] DB read-back ve degerlendirme

  @g10eski @wp6339 @wp6342
  Scenario: S134-V2-COMPANY-G10-ESKI - ESKI kabuk kaniti: #6339 DTS (998) + #6342 Bayi Limitleri (Vestel). NEW_SHELL_USER_TYPES DEGISTIRILMEZ
    When [S134G10] on durum okunur
    And [S134G10] firma 998 gecilir eski kabuk
    And [S134G10] eski dogrudan tahsilat ekrani kaniti
    And [S134G10] firma vestel gecilir eski kabuk
    And [S134G10] eski bayi limitleri ekrani kaniti
    Then [S134G10] DB read-back ve degerlendirme
