# Sprint 134 QA kanit toplama: Tedarikci Grup 9 (#6319 Bildirim Duzenle dialog V2, #6320 S.S.S. dialog V2) YENI KABUK.
# GLOBAL yazar: NEW_SHELL_USER_TYPES (+COMPANY) ve whitelabelconfigs(id=1).domainurl (gecici, ~3 dk); ikisi de @After ile MUTLAKA geri alinir.
# Dev DB'de company 57 icin gecici bildirim alicilari eklenir ve silinir (qa.g9.*).
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g9 @wp6319 @wp6320
Feature: REPRO S134 V2 Tedarikci Grup 9

  Scenario: S134-V2-COMPANY-G9 - Bildirim Duzenle dialog V2 (#6319) ve S.S.S. dialog V2 (#6320)
    When [S134G9] on durum okunur
    And [S134G9] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G9] admin Dasein Task-6319 yolu denenir
    And [S134G9] "def" firmasina gecilir
    And [S134G9] bildirimler ekranindan duzenle penceresi acilir
    And [S134G9] bildirim accordion davranisi
    And [S134G9] bildirim zorunlu alan ve gecersiz eposta uyarilari
    And [S134G9] bildirim alicisi eklenir ve DB dogrulanir
    And [S134G9] bildirim tablo siralama
    And [S134G9] bildirim alicilari silinir ve DB dogrulanir
    And [S134G9] bildirim vazgec kapat X ESC davranisi
    And [S134G9] white label destek menusu acilir
    And [S134G9] SSS dialog kaniti
    And [S134G9] SSS kapatma yollari
    And [S134G9] white label domain geri alinir
    And [S134G9] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G9] DB read-back ve degerlendirme
