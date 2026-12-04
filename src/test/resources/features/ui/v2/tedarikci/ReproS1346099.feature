# Sprint 134 QA: #6099 Cari Hesap - KK tahsil bedeli alacaga yazilmiyor (fix ec795b4ee).
# Degisen metot CurrentAccountModel.approvePendingCurrentAccountWithSession taze tetiklenir:
#   TZF-001 adimlariyla bugun taze bordro (firma 998 izole otomasyon firmasi, hizmet bedeli Havale/EFT) uretilir,
#   Admin > Teklif Talebi Yonetimi > Gunluk (yalniz bugun baslayanlar) > ONAYLA
#   -> HandleWonOfferProcedureModel.updateOfferApprovedStates -> approvePendingCurrentAccountWithSession (EFT dali).
# KK dali (Paynet charge/capture) 3. taraf odeme adimi oldugu icin bu kosuma DAHIL DEGIL.
# Kanit: v2_QA/output/screenshots/sprint134/6099/. Petek'e dokunulmaz; global ayar degistirilmez.
#
#   mvn test -Dtest=UITestRunner -Denv=dev "-Dcucumber.filter.tags=@repro-s134-6099" -Dfaturalab.open.reports=false
@ui @v2 @v2-tedarikci @regression @global-ayar @repro-s134-6099 @wp6099
Feature: REPRO S134 #6099 Cari Hesap onay akisi regresyon kontrolu

  Scenario: S134-6099 - bekleyen teklif admin tarafindan onaylanir, cari hesap satiri dogrulanir
    Given TZF senaryosu için 3 adet E-Fatura içeren Excel hazırlanır
    When admin TZF alıcı kullanıcısına geçiş yapar
    And alıcı ekranında hazırlanan Excel ile faturalar yüklenir
    Then faturaların başarıyla yüklendiği doğrulanır
    When admin TZF tedarikçi kullanıcısına geçiş yapar
    Then yüklenen faturalar tedarikçi listesinde görünmeli
    When yüklenen faturalardan biri için teklif alınır
    And teklif modalı onaylanır ve işlemdekiler sayfasına yönlenilir
    And işlemdekiler sayfasında ilk teklif kabul edilir ve onaylanır
    Then bordro numarası yakalanır
    When [S6099] on durum okunur
    And [S6099] admin Teklif Talebi Yonetimi ekraninda bordro onaylanir
    And [S6099] cari hesap satiri DB'den dogrulanir
    And [S6099] tedarikci Cari Hesap ekraninda satir gorulur
    Then [S6099] degerlendirme yazilir
