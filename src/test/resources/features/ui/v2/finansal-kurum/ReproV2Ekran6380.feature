# OP#6380 Factoring - Firma Engelle - Izin Ver ekrani yeni tasarim (DisplayBlockedsAndAllowedView, commit 25830c789).
# Kullanici 226 (Akbank, factoringid 57, Super Kullanici).
@ui @v2 @v2-finansal-kurum @regression @repro-v2menu @repro-6380 @wp6380
Feature: REPRO 6380 - Finansal Kurum Firma Engelle - Izin Ver ekrani eski ve yeni kabuk

  @r6380-kurulum
  Scenario: R6380-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "FACTORING" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6380-yeni
  Scenario: R6380-YENI - yeni tasarim
    When [v2m] "finansal kurum" sekmesinden "226" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "engellenen ticari isletmeler" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6380-eski
  Scenario: R6380-ESKI - eski tasarim ve karsilastirma
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] "finansal kurum" sekmesinden "226" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] ekranda "teklif verilebilecek alicilar" tiklanir ve sonuc kaydedilir
    And [v2m] ekranda "engellenen ticari isletmeler" tiklanir ve sonuc kaydedilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "firma engelle - izin ver"
    Then [v2m] tum kontroller degerlendirilir

  @r6380-temizlik
  Scenario: R6380-TEMIZLIK
    When [v2m] yeni kabuk tipi "FACTORING" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
