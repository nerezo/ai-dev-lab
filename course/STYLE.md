# Yazım kuralları

Her ders aynı iskeleti ve aynı sesi kullanır; böylece kurs tek elden çıkmış gibi okunur ve yayına taşırken düzeltme gerekmez.

## Ses ve dil

- Dil Türkçe. Sen diye hitap edilir, kısa ve doğrudan cümleler.
- Yerleşik İngilizce terimler çevrilmez (hook, skill, harness, context window, prompt). İlk geçtiği yerde [sözlüğe](glossary.md) bağlanır.
- Sıfat yerine somut bilgi: sayı, komut, dosya yolu, çıktı.
- Dersin içinde bu repoya ya da kişisel bilgiye özel ayrıntı olmaz; okuyucu kendi makinesinde aynısını yapabilmelidir.

## Ders iskeleti

`_template/lesson.md` dosyasındaki başlıklar sırasıyla kullanılır. Başlık eklenebilir, çıkarılmaz.

## Kod ve komutlar

- Her komut kopyalanıp çalıştırılabilir olmalı; çıktı örneği varsa ayrı blokta verilir.
- Java örnekleri Java 21, testler JUnit 5.
- Gizli değerler `<TOKEN>` gibi yer tutucularla yazılır.

## Sürüm notu

Araçlar hızlı değişiyor. Her dersin ön bilgisinde `tested_with` alanı, dersin doğrulandığı araç sürümlerini verir. Bakımda ilk kontrol edilen alan budur.
