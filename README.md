# ai-dev-lab

AI destekli yazılım geliştirme ve harness engineering eğitiminin lab reposu.
Müfredat: https://claude.ai/artifact/9wWGQcCKMjmDfHDuzKsmda

## Yapı

| Klasör | İçerik |
| --- | --- |
| `labs/NN-*` | Her modülün lab çalışması (Java 21 / Maven modülleri) |
| `.claude/` | Projenin harness'ı: ayarlar, hook'lar, skill'ler, alt ajanlar (modül modül büyür) |
| `docs/adr/` | Mimari karar kayıtları (Modül 8) |
| `CLAUDE.md` | Ajan için proje talimatları (Modül 2'de yeniden tasarlanacak) |

## Gereksinimler

- Java 21, Maven 3.9+
- Claude Code CLI
- Docker (sandbox lab'ları için)

## Derleme

```
mvn -q verify
```
