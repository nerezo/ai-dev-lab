---
id: 0
slug: harness-audit
title: Mevcut harness'ını denetle
module: 0
duration_min: 45
prerequisites: [Claude Code kurulu, en az bir aktif proje]
outcomes:
  - Claude Code yapılandırmasının hangi katmanlardan oluştuğunu ve nerede durduğunu bilmek
  - Kendi kurulumunu eksik, riskli ve context israfı açısından değerlendirmek
  - Sonraki modüller için önceliklendirilmiş bir iyileştirme listesi çıkarmak
tested_with:
  claude_code: "doğrulanacak"
  java: "21"
lab: labs/00-harness-audit
status: draft
---

# Ders 0: Mevcut harness'ını denetle

## Neden önemli

Aynı model, farklı ekiplerde çok farklı sonuç verir. Fark modelden değil, etrafındaki düzenden gelir: hangi talimatları okuduğu, hangi araçlara erişebildiği, neyin onu durdurduğu ve hatasını nasıl fark ettiği. Bu düzene [harness](../../glossary.md) diyoruz. İyileştirmeden önce ölçmek gerekir; bu ders bir envanter çıkarır.

## Kavram

Bir kodlama ajanının harness'ı dört soruya cevap verir:

| Soru | Katman | Claude Code'daki karşılığı |
| --- | --- | --- |
| Ne biliyor? | Talimatlar ve bellek | `CLAUDE.md` dosyaları (kullanıcı, proje, alt klasör) |
| Ne yapabiliyor? | Araçlar | Yerleşik araçlar, MCP sunucuları, skill'ler, alt ajanlar |
| Ne yapamıyor? | Sınırlar | İzin kuralları (allow/deny), izin modları, sandbox |
| Hatasını nasıl fark ediyor? | Geri bildirim | Hook'lar, testler, linter, CI |

Ayarlar katmanlıdır: kullanıcı düzeyi (`~/.claude/`), proje düzeyi (repodaki `.claude/`, ekiple paylaşılır) ve yerel düzey (`.claude/settings.local.json`, paylaşılmaz). Daha özel olan genel olanın üzerine yazar. Denetimde her katmanın hangi seviyede tanımlandığını da not ederiz.

## Lab

1. Sürümü kaydet:
   ```
   claude --version
   ```
2. Kullanıcı düzeyi yapılandırmayı listele:
   ```
   ls -la ~/.claude ~/.claude/{agents,commands,skills,plugins} 2>/dev/null
   cat ~/.claude/settings.json ~/.claude/CLAUDE.md 2>/dev/null
   ```
3. Bağlı MCP sunucularını listele:
   ```
   claude mcp list
   ```
4. Sık kullandığın bir projede Claude Code'u aç ve şu komutların çıktısını incele: `/context`, `/permissions`, `/hooks`, `/memory`.
5. Bulguları `labs/00-harness-audit/README.md` içindeki değerlendirme tablosuna yaz. Gizli değerleri sil.

## Doğrulama

- Tablodaki beş katmanın her biri için "şu an" sütunu dolu.
- `/context` çıktısında, sen daha bir şey yazmadan context'in ne kadarının dolu olduğunu biliyorsun.
- En az üç somut aksiyon maddesi var.

## Sık hatalar

- Proje düzeyi ile kullanıcı düzeyi ayarları karıştırmak: bir izin kuralının nereden geldiğini `/permissions` gösterir.
- Çok sayıda MCP sunucusunu sürekli açık tutmak: her biri araç tanımlarıyla context harcar.
- Token veya anahtarları denetim notlarına yapıştırmak.

## Özet

- Harness dört soruya cevap verir: ne biliyor, ne yapabiliyor, ne yapamıyor, hatasını nasıl fark ediyor.
- Ayarlar kullanıcı, proje ve yerel olarak katmanlıdır.
- Envanter, sonraki modüllerde neyi iyileştireceğimizi belirler.

## Ödev

Aksiyon listesinden context ile ilgili olanları işaretle. Modül 2 (context engineering) bunlarla başlayacak.

## Kaynaklar

- [Claude Code özelliklerine genel bakış](https://code.claude.com/docs/en/features-overview)

<!-- Eğitmen notları: Okan ile canlı işlendi (2026-12). tested_with sürümü denetim çıktısından doldurulacak. -->
