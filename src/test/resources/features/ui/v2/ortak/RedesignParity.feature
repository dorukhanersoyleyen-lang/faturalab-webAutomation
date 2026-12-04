# Redesign Parity — Dasein yeni tasarım geçişi (Sprint 130 "V2 | Ortak": #5979 #5980 #5981)
#
# K1 Fonksiyonel parmak izi: eski tasarımın (dev.rakbank.faturalab.ae, #5979 öncesi jar) dondurulmuş envanteri
#    testdata/parity/<ekran>.json'da; yeni ekranda eksik alan/buton, kaybolan zorunluluk/maxlength/password tipi
#    ve "buton → klavyeyle erişilemeyen metin" dönüşümü FAIL'dir. Tenant farkları (logo, destek maili) allowlist'te.
# K4 Erişilebilirlik: axe-core WCAG 2.2 AA; referans = eski tasarımın ihlal listesi (kural bazında —
#    yeni critical/serious kural veya aynı kuralda artan öğe sayısı FAIL).
#
# Koşum (yeni):  mvn test -Dtest=UITestRunner -Denv=dev "-Dcucumber.filter.tags=@parity" -Dfaturalab.open.reports=false
# Baseline al:   mvn test -Dtest=UITestRunner -Denv=dev "-Dcucumber.filter.tags=@parity-capture" -Dfaturalab.open.reports=false
#                → target/parity/captured/<ekran>.json gözden geçirilip testdata/parity/<ekran>.json > baseline'a dondurulur.
# Baseline secimi: -Dparity.baseline=devlegacy|auto|rakbank. VARSAYILAN devlegacy = ayni ortamin (dev) eski tasarimi:
#   testdata/parity/<ekran>_devlegacy.json (NEW_UI_ENABLED=false iken @parity-capture ile alinir). Karsilastirma: dev eski sayfa <-> dev yeni sayfa.
#   rakbank (dev.rakbank dondurulmus <ekran>.json) yalniz acikca -Dparity.baseline=rakbank ile.
# Kayit tam formu (3 adim birlesik): ReproOrtakDasein.feature @parity-kayit-tam (ayni @parity kosumuna girer).
# Capture kaynagi: -Dparity.capture.source=devlegacy|rakbank (varsayilan devlegacy = dev, NEW_UI_ENABLED=false iken; Dasein gorulurse FAIL).
#                  Cikti: target/parity/captured/<ekran>_devlegacy.json (rakbank: <ekran>.json).
# Ortak Dasein e2e (Kayit adim 2-3, Hesap dogrulama, Sifre sifirla, OTP) ekranlari URL ile tek basina acilamaz (token/oturum ister):
#   ReproOrtakDasein.feature kosumunda parmak izleri target/parity/ortak/<dasein|legacy>/<ekran>.json olarak kaydedilir.
# Rapor:         target/parity/<ekran>_rapor.md + cucumber raporuna ek.
# Not: Hiçbir adım form GÖNDERMEZ (kayıt/şifre sıfırlama/giriş yapılmaz) — sadece ekran envanteri ölçülür.

@ui @v2 @v2-ortak @regression @global-ayar @redesign @wp5979 @wp5980 @wp5981 @wp6037
Feature: Redesign parity — giriş öncesi ekranlar eski tasarımın işlevini korur

  @parity
  Scenario Outline: "<ekran>" yeni tasarımda eski tasarımın alan, aksiyon ve erişim kurallarını korur
    Given "<ekran>" ekranı "yeni" tasarım ortamında açılır
    When ekranın UI parmak izi alınır
    And ekranın erişilebilirlik taraması yapılır
    Then parmak izi "<ekran>" baseline'ı ile karşılaştırılır
    And erişilebilirlik ihlalleri "<ekran>" baseline'ı ile karşılaştırılır
    And parity bulgularında FAIL yoktur

    Examples:
      | ekran           |
      | giris           |
      | kayit_adim1     |
      | sifremi_unuttum |

  @parity-capture
  Scenario Outline: "<ekran>" eski tasarım baseline adayı yakalanır
    Given "<ekran>" ekranı "eski" tasarım ortamında açılır
    When ekranın UI parmak izi alınır
    And ekranın erişilebilirlik taraması yapılır
    Then ölçüm baseline adayı olarak kaydedilir

    Examples:
      | ekran           |
      | giris           |
      | kayit_adim1     |
      | sifremi_unuttum |
