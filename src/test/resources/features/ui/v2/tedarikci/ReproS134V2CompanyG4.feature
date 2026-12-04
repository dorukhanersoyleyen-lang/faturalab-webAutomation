# Sprint 134 QA kanit toplama: Tedarikci Grup 4 (Kullanicilar/Sozlesmeler sekmeli listeler) YENI KABUK.
# GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) ve @After ile geri alir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g4 @wp6346 @wp6351
Feature: REPRO S134 V2 Tedarikci Grup 4

  Scenario: S134-V2-COMPANY-G4 - yeni kabukta Kullanicilar ve Sozlesmeler sekmeleri
    When [S134G4] on durum okunur
    And [S134G4] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G4] "bcd" firmasina gecilir
    And [S134G4] ekran alinir "kullanicilar" sekme "aktif" "6346_kullanicilar_aktif"
    And [S134G4] ekran alinir "kullanicilar" sekme "pasif" "6346_kullanicilar_pasif"
    And [S134G4] ekran alinir "kullanicilar" sekme "roller" "6346_kullanicilar_roller"
    And [S134G4] kullanicilar ayrinti kaniti
    And [S134G4] ekran alinir "sozlesmeler" sekme "sozlesmeler" "6351_sozlesmeler_sozlesmeler"
    And [S134G4] ekran alinir "sozlesmeler" sekme "sozlesme gecmisi" "6351_sozlesmeler_gecmis"
    And [S134G4] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G4] DB read-back ve degerlendirme

  @g4-6351 @wp6351
  Scenario: S134-V2-COMPANY-G4-6351 - Sozlesmeler ayrinti (imzasiz satir, Gozat, Indir, kabul dialogu)
    When [S134G4] on durum okunur
    And [S134G4] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G4] "bcd" firmasina gecilir
    And [S134G4] sozlesmeler ayrinti kaniti
    And [S134G4] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G4] DB read-back ve degerlendirme
