# Sprint 134 QA kanit toplama: Tedarikci Grup 5 (#6345 Sirket Bilgileri) YENI KABUK.
# GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) ve @After ile geri alir; firma 55 adresi degisir ve geri alinir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g5 @wp6345
Feature: REPRO S134 V2 Tedarikci Grup 5

  Scenario: S134-V2-COMPANY-G5 - yeni kabukta Sirket Bilgileri ekrani ve islevleri
    When [S134G5] on durum okunur
    And [S134G5] firma 55 onceki durumu yedeklenir
    And [S134G5] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G5] "bcd" firmasina gecilir
    And [S134G5] sirket bilgileri menu yollari acilir
    And [S134G5] sirket bilgileri ekran kaniti "6345_sirket_bilgileri"
    And [S134G5] duzenle ile adres degistirilir ve geri alinir
    And [S134G5] hesabi dondur penceresi hayir ile kapatilir
    And [S134G5] yeni kullanici penceresi kaydedilmeden kapatilir
    And [S134G5] hesap ayarlari yolu DOM kaydi
    And [S134G5] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G5] DB read-back ve degerlendirme
