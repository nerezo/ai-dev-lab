# ai-dev-lab

Eğitim lab reposu. Java 21 + Maven multi-module.

- Derleme ve test: `mvn -q verify`
- Her lab `labs/NN-isim/` altında ayrı bir Maven modülüdür; yeni modülü kök `pom.xml` içindeki `<modules>` listesine ekle.
- Testler JUnit 5 ile yazılır.

<!-- Bu dosya bilinçli olarak kısa tutuldu. Modül 2'de (context engineering) ölçerek geliştireceğiz. -->

## Kurs içeriği

Bu repo ileride yayınlanacak bir kursun kaynağıdır.

- Ders metinleri `course/modules/NN-slug/lesson.md` altındadır; yeni ders `course/_template/lesson.md` kopyalanarak başlar.
- Ders yazarken `course/STYLE.md` kurallarına uy; yeni terimi `course/glossary.md` dosyasına ekle.
- Bir ders eklendiğinde `course/README.md` içindeki müfredat tablosunu güncelle.
