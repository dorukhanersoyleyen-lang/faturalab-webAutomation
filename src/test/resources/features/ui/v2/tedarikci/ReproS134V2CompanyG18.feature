# Sprint 134 QA: Grup 18 (#6312 CompanyLicenceAgreementDialogV2, #6332 CompanyEditContractDialogV2, #6331 CompanyEditBuyerDialogV2, #6330 DisplayServiceFeeDialogV2).
# Kanit: v2_QA/output/screenshots/sprint134_v2/grup18/. GLOBAL: NEW_SHELL_USER_TYPES gecici degisir, baslangic degerine geri alinir.
# Firma 998 verisi: companycontract 1731/1806 (gecici imzasiz), supplier 1095 grubu, contract (998,63) — hepsi snapshot'tan geri alinir. Petek kullanilmaz.
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-v2-company-g18 @wp6312 @wp6330 @wp6331 @wp6332
Feature: REPRO S134 V2 Tedarikci Grup 18 Lisans Sozlesmesi, Sozlesme Durumu, Alici Duzenle, Hizmet Bedeli

  Scenario: S134-V2-COMPANY-G18 - eski + yeni dort dialog
    When [S134G18] on durum okunur
    And [S134G18] iki sozlesme gecici imzasiz yapilir
    And [S134G18] eski kabuk hazirlanir
    And [S134G18] eski dialoglar yakalanir
    And [S134G18] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G18] firma 998 gecilir yeni kabuk
    And [S134G18] 6312 lisans sozlesmesi dialogu
    And [S134G18] 6331 alici duzenle dialogu
    And [S134G18] 6332 sozlesme durumu dialogu
    And [S134G18] 6330 hizmet bedeli dialogu
    And [S134G18] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G18] DB read-back ve degerlendirme

  # Run2 (son deneme): run1'de imzasiz DTF penceresi 6332'yi kapatti, eski taslak satiri sanal kaydirmada kaldi; 6330 Destek erisimi kanitlanir.
  @wp6332 @wp6330
  Scenario: S134-V2-COMPANY-G18 run2 - 6332 eski+yeni, 6330 erisim
    When [S134G18] on durum okunur
    And [S134G18] eski kabuk hazirlanir
    And [S134G18] eski sozlesme durumu dialogu
    And [S134G18] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G18] firma 998 gecilir yeni kabuk
    And [S134G18] 6332 sozlesme durumu dialogu
    And [S134G18] 6330 destek erisim kaniti
    And [S134G18] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G18] DB read-back ve degerlendirme

  # Run3 (kullanici onayli tek ek kosum, 04.12.2026): 6332 Akbank "VAR" satirindan eski+yeni; 6330 WL 1 alan adi (host-resolver-rules) ile eski+yeni.
  @wp6332 @wp6330
  Scenario: S134-V2-COMPANY-G18 run3 - 6332 Akbank eski+yeni, 6330 white label
    When [S134G18] on durum okunur
    And [S134G18] eski kabuk hazirlanir
    And [S134G18] run3 eski sozlesme durumu akbank
    And [S134G18] run3 6330 eski white label
    And [S134G18] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G18] firma 998 gecilir yeni kabuk
    And [S134G18] run3 yeni sozlesme durumu akbank
    And [S134G18] run3 6330 yeni white label
    And [S134G18] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G18] DB read-back ve degerlendirme

  # Run4 (kullanici onayi 04.12.2026 "Evet, kisa kosum"): yalniz 6332 yeni V2 pencere, Akbank "VAR" satiri. 6330/WL yok.
  @wp6332
  Scenario: S134-V2-COMPANY-G18 run4 - 6332 yeni V2 pencere
    When [S134G18] on durum okunur
    And [S134G18] NEW_SHELL_USER_TYPES tedarikci tipi eklenir
    And [S134G18] firma 998 gecilir yeni kabuk
    And [S134G18] run3 yeni sozlesme durumu akbank
    And [S134G18] NEW_SHELL_USER_TYPES baslangic degerine geri alinir
    Then [S134G18] DB read-back ve degerlendirme
