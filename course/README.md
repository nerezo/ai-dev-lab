# AI ile Yazılım Geliştirme ve Harness Engineering

Deneyimli geliştiriciler için, AI kodlama ajanlarını yapılandırma, kullanma ve bakımını yapma üzerine uygulamalı bir kurs.
Ana araç Claude Code; lab dili Java 21 + Maven.

> Durum: taslak. Dersler işlendikçe bu klasöre yazılır, sonra yayına hazırlanır.

## Kimin için

- Yıllardır yazılım geliştiren, AI asistanlarını günlük kullanan ama etrafındaki düzeni (harness) bilinçli tasarlamak isteyenler.
- Kurs kodlamayı değil, modelin etrafındaki sistemi öğretir: talimatlar, izinler, hook'lar, skill'ler, MCP, eval.

## Müfredat

| # | Modül | Ders dosyası | Lab |
| --- | --- | --- | --- |
| 0 | Mevcut harness denetimi (temeller + kurulum) | [modules/00-harness-audit](modules/00-harness-audit/lesson.md) | [labs/00-harness-audit](../labs/00-harness-audit) |
| 1 | Claude Code ile günlük çalışma | – | – |
| 2 | Context engineering | – | – |
| 3 | Harness I: izinler ve hook'lar | – | – |
| 4 | Harness II: skill, komut ve alt ajanlar | – | – |
| 5 | Harness III: MCP | – | – |
| 6 | Kendi ajanını yazmak | – | – |
| 7 | AI ile yazılım geliştirme akışları | – | – |
| 8 | AI ile system design | – | – |
| 9 | Eval, gözlemlenebilirlik ve bakım | – | – |
| – | Bitirme projesi | – | – |

## Klasör yapısı

```
course/
  README.md            Bu dosya: kursun vitrini ve içindekiler
  STYLE.md             Yazım kuralları (her ders buna uyar)
  glossary.md          Terim sözlüğü
  _template/lesson.md  Yeni ders şablonu
  modules/NN-slug/
    lesson.md          Ders metni
    assets/            Görseller, diyagramlar
labs/NN-slug/          Dersin kodu (Maven modülü)
```
