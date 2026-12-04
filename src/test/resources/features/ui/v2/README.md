# V2 (Dasein yeni tasarım) task otomasyonları

Her V2 task'ı için yazılan senaryolar burada, ekranın sahibi olan role göre durur.

| Klasör | Rol |
|--------|-----|
| `admin/` | Yönetici |
| `alici/` | Alıcı |
| `tedarikci/` | Ticari İşletme / Tedarikçi |
| `finansal-kurum/` | Finansal Kurum (Faktoring) |
| `ortak/` | Giriş öncesi ve tüm rollerde ortak ekranlar |

Step tanımları `stepdefinitions/ui/` paketindedir (`ReproKit` paket-özel olduğu için alt pakete taşınmaz).

## Etiketler

| Etiket | Anlamı |
|--------|--------|
| `@v2` | Tüm V2 senaryoları |
| `@v2-<rol>` | Rol klasörüyle aynı |
| `@wp<id>` | OpenProject task numarası (grup dosyalarında senaryo bazında da) |
| `@regression` | Günlük koşuma aday |
| `@global-ayar` | Global dev ayarını (NEW_SHELL_USER_TYPES vb.) geçici değiştirir, sonunda geri alır — paralel koşma |
| `@manuel-onkosul` | Kurulumu elle (DB) hazırlanır — günlük koşuma girmez |
| `@wip` | Yarım senaryo |
| `-kurulum` / `-yeni` / `-eski` / `-temizlik` | Kurulum, yeni kabuk, eski kabuk, geri alma adımları |

## Koşum

```powershell
# Tek task
mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@wp6342"
# Günlük aday küme
mvn test -Dtest=RegressionTestRunner -Denv=dev "-Dcucumber.filter.tags=@v2 and @regression and not @wip and not @manuel-onkosul"
# Adım eşleşmesi kontrolü (tarayıcı açmaz)
mvn test -Dtest=RegressionTestRunner -Dcucumber.execution.dry-run=true "-Dcucumber.filter.tags=@v2"
```

Yeni V2 senaryosu: doğru rol klasörüne koy, etiketleri yukarıdaki gibi ver, dry-run'da 0 tanımsız adım olduğunu gör, commit et.
