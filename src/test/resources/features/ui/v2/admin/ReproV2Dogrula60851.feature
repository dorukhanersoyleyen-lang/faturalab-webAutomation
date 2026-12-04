# #6085 dogrulama: yeni kabukta grid satirindaki ENGELI KALDIR gercek fare tiklamasiyla onay penceresi aciyor mu. Ayar degistirmez, veri yazmaz (Hayir).
@ui @v2 @v2-admin @regression @repro-v2menu @repro-60851 @wp6085
Feature: DOGRULAMA 6085 - Engeli Kaldir onay penceresi (yeni kabuk)

  Scenario: R60851 - admin yeni kabuk Engeli Kaldir fare tiklamasi
    When [v2m] admin "yeni" kabukta acilir
    And [v2m] "ana sayfa" grubunda "firma engelle - izin ver" ekrani acilir ve envanterlenir
    And [v2m] grid ilk satirdaki "engeli kaldir" butonuna fareyle tiklanir
    And [v2m] acik dialog "hayir" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir
