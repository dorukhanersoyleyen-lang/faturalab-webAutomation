# Sprint 134 QA kanit toplama: Tedarikci Grup 3 ekranlari YENI KABUK (MainViewV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup3/. GLOBAL ayar yazar (NEW_SHELL_USER_TYPES) ve @After ile geri alir.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g3 @wp6340 @wp6342 @wp6347 @wp6348 @wp6349
Feature: REPRO S134 V2 Tedarikci Grup 3

  Scenario: S134-V2-COMPANY-G3 - yeni kabukta tedarikci Grup 3 ekranlari
    When [S134G3] on durum okunur
    And [S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G3] "def" firmasina gecilir
    And [S134G3] ekran alinir "vdmk" "6340_vdmk"
    And [S134G3] ekran alinir "bildirimler" "6347_bildirimler"
    And [S134G3] ekran alinir "alicilar" "6348_alicilar"
    And [S134G3] ekran alinir "limitler" "6349_limitler"
    And [S134G3] "vestel" firmasina gecilir
    And [S134G3] ekran alinir "bayi limitleri" "6342_bayi_limitleri"
    And [S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G3] DB read-back ve degerlendirme

  @s134g3-bildirim
  Scenario: S134-V2-COMPANY-G3-BILDIRIM - Bildirimler ayrinti (tablo sonu, siralama, bilgi balonu, DUZENLE)
    When [S134G3] on durum okunur
    And [S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G3] "def" firmasina gecilir
    And [S134G3] bildirimler ayrinti kaniti
    And [S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G3] DB read-back ve degerlendirme

  @s134g3-alici
  Scenario: S134-V2-COMPANY-G3-ALICI - Alicilar ayrinti (tablo sonu, siralama, DUZENLE, grup kaydet + geri al)
    When [S134G3] on durum okunur
    And [S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G3] "def" firmasina gecilir
    And [S134G3] alicilar ayrinti kaniti
    And [S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G3] DB read-back ve degerlendirme

  @s134g3-limit
  Scenario: S134-V2-COMPANY-G3-LIMIT - Limitler ayrinti (bilgi ikonu, siralama, tablo sonu)
    When [S134G3] on durum okunur
    And [S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G3] "def" firmasina gecilir
    And [S134G3] limitler ayrinti kaniti
    And [S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G3] DB read-back ve degerlendirme

  @s134g3-bayi
  Scenario: S134-V2-COMPANY-G3-BAYI - Bayi Limitleri ayrinti (varsayilan filtre, temizle, Etkin iptal, tutarlar)
    When [S134G3] on durum okunur
    And [S134G3] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G3] "vestel" firmasina gecilir
    And [S134G3] bayi limitleri ayrinti kaniti
    And [S134G3] NEW_SHELL_USER_TYPES onceki degere geri alinir
    Then [S134G3] DB read-back ve degerlendirme
