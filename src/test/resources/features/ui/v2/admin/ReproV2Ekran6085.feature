# OP#6085 Engellenen Ticari Isletmeler (DisplayBlockedCompaniesView, commit acabc9ccb). Admin Firma Engelle - Izin Ver ilk sekmesi. Veri yazan adim YOK (Engelle bos alanla, Engeli Kaldir Hayir ile).
@ui @v2 @v2-admin @regression @repro-v2menu @repro-6085 @wp6085
Feature: REPRO 6085 - Engellenen Ticari Isletmeler eski ve yeni kabuk

  @r6085-yeni
  Scenario: R6085-YENI
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "engelle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "liste ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "engeli kaldir" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "hayir" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6085-eski
  Scenario: R6085-ESKI
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "ana sayfa" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "engelle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "liste ekle" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "engeli kaldir" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "hayir" ile kapatilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "firma engelle - izin ver"
    Then [v2m] tum kontroller degerlendirilir

  @r6085-temizlik
  Scenario: R6085-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
