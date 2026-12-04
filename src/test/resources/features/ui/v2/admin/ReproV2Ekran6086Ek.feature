# OP#6086 ek dogrulama (26.11.2026): ilk kosumda "filtrele" adimi ekranda olmayan bir butonu aradi (filtre kolon basligindan acilir).
# Bu senaryo Bakiyeler kolon basligi filtre dialogunu eski ve yeni tasarimda dener.
@ui @v2 @v2-admin @regression @repro-v2menu @repro-6086 @r6086-ek @wp6086
Feature: REPRO 6086 EK - Bakiyeler kolon basligi filtresi eski ve yeni kabuk

  @r6086-ek-yeni-admin
  Scenario: R6086-EK-YENI-ADMIN
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubunda "raporlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "bakiyeler" tiklanir ve sonuc kaydedilir
    And [v2m] grid basligi "bakiye" tiklanir ve filtre dialogu kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-ek-eski-admin
  Scenario: R6086-EK-ESKI-ADMIN
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "ana sayfa" grubunda "raporlar" ekrani acilir ve envanterlenir
    And [v2m] ekranda "bakiyeler" tiklanir ve sonuc kaydedilir
    And [v2m] grid basligi "bakiye" tiklanir ve filtre dialogu kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6086-ek-temizlik
  Scenario: R6086-EK-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
