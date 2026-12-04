# OP#6081 Onay Bekleyenler (Onay Talepleri) ekrani yeni tasarim (DisplayPendingUsersView, commit 13c5a3bb3).
@ui @v2 @v2-tedarikci @regression @repro-v2menu @repro-6081 @wp6081
Feature: REPRO 6081 - Onay Talepleri ekrani eski ve yeni kabuk

  @r6081-kurulum
  Scenario: R6081-KURULUM
    When [v2m] on durum okunur ve yeni kabuk tipi "COMPANY" acilir
    Then [v2m] tum kontroller degerlendirilir

  @r6081-yeni
  Scenario: R6081-YENI - yeni tasarim
    When [v2m] "ticari isletme" sekmesinden "1644" kullanicisi "yeni" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "onay talepleri" ekrani acilir ve envanterlenir
    And [v2m] ekranda "kull. detayi" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "onayla" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "reddet" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "onaylananlar" tiklanir ve sonuc kaydedilir
    Then [v2m] tum kontroller degerlendirilir

  @r6081-eski
  Scenario: R6081-ESKI - eski tasarim ve karsilastirma
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] "ticari isletme" sekmesinden "1644" kullanicisi "eski" kabukta acilir
    And [v2m] "yonetim paneli" grubunda "onay talepleri" ekrani acilir ve envanterlenir
    And [v2m] ekranda "kull. detayi" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "onayla" tiklanir ve sonuc kaydedilir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] ekranda "onaylananlar" tiklanir ve sonuc kaydedilir
    And [v2m] eski ve yeni ekran grid basliklari karsilastirilir: "onay talepleri"
    Then [v2m] tum kontroller degerlendirilir

  @r6081-temizlik
  Scenario: R6081-TEMIZLIK
    When [v2m] yeni kabuk tipi "COMPANY" onceki degere alinir
    And [v2m] temizlik dogrulanir
    Then [v2m] tum kontroller degerlendirilir
