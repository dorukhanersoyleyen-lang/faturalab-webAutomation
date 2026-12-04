# OP#6093 Alici kullanici fatura onay limiti (ea2b65197, 6112993a8, 44b254365). ALBC buyer 2, giris 155 (rol 12: 4134).
# Surec (buyer.invoiceuploadapprovalprocesscontrol) kosum oncesi dev DB'den acilir, sonra false'a doner.
@ui @v2 @v2-alici @manuel-onkosul @repro-v2menu @repro-6093 @wp6093
Feature: REPRO 6093 - Kullanici fatura onay limiti

  @r6093
  Scenario: R6093-KURULUM-LIMIT - gorunurluk, negatifler, 100000 TL (maker-checker)
    When [v2m] 6093 baslangic durumu kaydedilir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "1725" DUZENLE acilir, limit alanlari "yok"
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "abc" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "-5" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "1.000,50" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "100000" para birimi "-" gorev "=" ile kaydedilir, beklenen "hata-para"
    And [v2m] 6093 limit "100000" para birimi "TL" gorev "QA6093" ile kaydedilir, beklenen "kaydedildi"
    Then [v2m] tum kontroller degerlendirilir

  @r6093
  Scenario: R6093-KONTROL - 596 limit 100000 TL, paket toplami ustunde
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 onceki kosumun "P2026_114" paketi "zip" anahtariyla tanimlanir
    And [v2m] 6095 "zip" paketi "kontrol-gorur" ile islenir
    And [v2m] acik dialog "esc" ile kapatilir
    Then [v2m] tum kontroller degerlendirilir

  @r6093
  Scenario: R6093-PARA-VE-GERI - yalniz para birimi degisikligi, sonra 10000000 TL
    When [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "100000" para birimi "USD" gorev "=" ile kaydedilir, beklenen "para-degismedi"
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "10000000" para birimi "TL" gorev "=" ile kaydedilir, beklenen "kaydedildi"
    Then [v2m] tum kontroller degerlendirilir

  @r6093
  Scenario: R6093-ONAYLA - 596 limit 10000000 TL, paket toplami altinda
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 onceki kosumun "P2026_114" paketi "zip" anahtariyla tanimlanir
    And [v2m] 6095 "zip" paketi "onayla-gorur" ile islenir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] 6095 "zip" paketi "onayla" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6093
  Scenario: R6093-BOS-VE-YETKI - limit temizleme, geri yukleme, 4134'suz kullanici
    When [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "" para birimi "=" gorev "=" ile kaydedilir, beklenen "kaydedildi-bos"
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "10000000" para birimi "TL" gorev "=" ile kaydedilir, beklenen "kaydedildi"
    And [v2m] "alici" sekmesinden "595" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "yok"
    Then [v2m] tum kontroller degerlendirilir

  @r6093-kapali
  Scenario: R6093-KAPALI - surec kapali alicida alanlar yok
    When [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "yok"
    Then [v2m] tum kontroller degerlendirilir

  @r6093-geri
  Scenario: R6093-GERI - 596 limiti DB'den geri yazilir
    When [v2m] 6093 limit "10000000" "TL" DB'den geri yazilir
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek
  Scenario: R6093-EK-NEGATIF - negatifler (Evet sonrasi dogrulama) ve 100000 TL
    When [v2m] 6093 baslangic durumu kaydedilir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "abc" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "-5" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "1.000,50" para birimi "=" gorev "=" ile kaydedilir, beklenen "hata-sayi"
    And [v2m] 6093 limit "100000" para birimi "-" gorev "=" ile kaydedilir, beklenen "hata-para"
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "100000" para birimi "TL" gorev "QA6093" ile kaydedilir, beklenen "kaydedildi"
    And [v2m] 6095 "tek" yuklemesi yapilir
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek
  Scenario: R6093-EK-KONTROL - 596 limit 100000 TL, yeni paket ustunde -> Kontrol; paket reddedilir
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tek" paketi "kontrol-gorur" ile islenir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] 6095 "tek" paketi "reddet" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek
  Scenario: R6093-EK-GERI - 596 limiti 10000000 TL'ye doner
    When [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "10000000" para birimi "TL" gorev "=" ile kaydedilir, beklenen "kaydedildi"
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek2
  Scenario: R6093-EK2-HAZIRLIK - 155 yeni paket yukler, sonra 596 limiti 100000 TL
    When [v2m] 6095 baslangic durumu kaydedilir, onay sureci "acik" beklenir
    And [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tek" yuklemesi yapilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "100000" para birimi "TL" gorev "=" ile kaydedilir, beklenen "kaydedildi"
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek2
  Scenario: R6093-EK2-KONTROL - 596 yalniz Kontrol gorur, paket reddedilir
    When [v2m] "alici" sekmesinden "596" kullanicisi "eski" kabukta acilir
    And [v2m] 6095 "tek" paketi "kontrol-gorur" ile islenir
    And [v2m] acik dialog "esc" ile kapatilir
    And [v2m] 6095 "tek" paketi "reddet" ile islenir
    Then [v2m] tum kontroller degerlendirilir

  @r6093-ek2
  Scenario: R6093-EK2-GERI - 596 limiti 10000000 TL
    When [v2m] "alici" sekmesinden "155" kullanicisi "eski" kabukta acilir
    And [v2m] 6093 kullanicilar ekraninda "596" DUZENLE acilir, limit alanlari "gorunur"
    And [v2m] 6093 limit "10000000" para birimi "TL" gorev "=" ile kaydedilir, beklenen "kaydedildi"
    Then [v2m] tum kontroller degerlendirilir
