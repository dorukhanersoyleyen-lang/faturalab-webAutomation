# OP#6191 Admin - Firma Engelle - Izin Ver ekrani yeni tasarim (DisplayBlockedsView, commit 9433c6660).
# ADMIN zaten NEW_SHELL_USER_TYPES icinde -> yeni kabuk dogrudan; eski kabuk icin ADMIN gecici cikarilir ve geri alinir.
@ui @v2 @v2-admin @regression @global-ayar @repro-v2menu @repro-6191 @wp6191
Feature: REPRO 6191 - Admin Firma Engelle - Izin Ver ekrani eski ve yeni kabuk

  @r6191-yeni
  Scenario: R6191-YENI - yeni tasarim
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "engellenen kullanicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "alici olabilecek sirketler" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "engellenen ticari isletmeler" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6191-eski
  Scenario: R6191-ESKI - eski tasarim ve karsilastirma
    When [v2m] admin eski kabuga alinir
    And [v2m] admin "eski" kabukta acilir
    And [v2m] "ana sayfa" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "engellenen kullanicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "alici olabilecek sirketler" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "engellenen ticari isletmeler" tiklanir ve sonuc kaydedilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "firma engelle - izin ver"
    Then [v2m] tum kontroller degerlendirilir

  @r6191-temizlik
  Scenario: R6191-TEMIZLIK
    When [v2m] admin yeni kabuga geri alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
