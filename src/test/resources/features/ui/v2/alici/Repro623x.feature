# OP#6231/#6232/#6233 Buyer menuleri yeni kabuga (commit 039f13281). Tek seferlik test.
# Kanit: v2_QA/output/screenshots/repro_6231_20261125/adim_<N>.png + evidence_adim_<N>.txt
# Ilerleme: v2_QA/output/reports/test_progress_6231.md
# SIRA: @r623x-kurulum -> @r623x-yeni -> @r623x-eski -> @r623x-temizlik
@ui @v2 @v2-alici @regression @global-ayar @repro-623x @wp6231 @wp6232 @wp6233
Feature: REPRO 6231-6233 - Alici menuleri yeni kabuk (Dasein) ve eski kabuk paritesi

  @r623x-kesif
  Scenario: R623X-KESIF - kullanici grid kesfi
    When [623x] kullanici grid kesfi yapilir
    Then [623x] tum kontroller degerlendirilir

  @r623x-kurulum
  Scenario: R623X-KURULUM - on durum ve yeni kabuk BUYER
    When [623x] on durum DB okunur
    And [623x] admin Web Ayarlari NEW_SHELL_USER_TYPES "BUYER" yapilir
    Then [623x] tum kontroller degerlendirilir

  @r623x-yeni
  Scenario: R623X-YENI - yeni kabuk alici menuleri
    When [623x] alici "Super" olarak GIT yapilir ve yeni kabuk dogrulanir
    And [623x] yeni kabuk menu gruplari ve ogeleri dogrulanir
    And [623x] yeni kabukta B1 butonlari aranir
    And [623x] alici "Operasyon" olarak GIT yapilir ve yeni kabuk dogrulanir
    And [623x] operasyon kullanicisi menu gruplari dogrulanir
    Then [623x] tum kontroller degerlendirilir

  @r623x-eski
  Scenario: R623X-ESKI - eski kabuk parite
    When [623x] admin Web Ayarlari NEW_SHELL_USER_TYPES "" yapilir
    And [623x] alici "Super" olarak GIT yapilir ve eski kabuk dogrulanir
    And [623x] eski kabuk menu ogeleri ve butonlar dogrulanir
    And [623x] alici "Operasyon" olarak GIT yapilir ve eski kabuk dogrulanir
    And [623x] eski kabukta operasyon kullanicisi gruplari dogrulanir
    Then [623x] tum kontroller degerlendirilir

  @r623x-temizlik
  Scenario: R623X-TEMIZLIK - ayar geri alma
    When [623x] NEW_SHELL_USER_TYPES bos degere geri alinir
    Then [623x] tum kontroller degerlendirilir
