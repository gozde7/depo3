# 🧾 Java PDF Özgeçmiş Uygulaması

Bu proje, **Java** dilinde geliştirilmiş bir **PDF özgeçmiş (CV) oluşturma uygulamasıdır.**  
Uygulama, **Apache PDFBox kütüphanesini** kullanarak PDF dosyası üretir ve özgeçmişe **fotoğraf ekleme**, **kişisel bilgiler**, **eğitim**, **iş deneyimi** ve **yetenek** bölümlerini dahil eder.  
Arayüz bulunmamaktadır; tüm bilgiler Java kodu içinde tanımlanmıştır.

---

## 🔧 Kullanılan Teknolojiler
- Java 17  
- Apache PDFBox 3.0.5  

---

## 📄 Özellikler
- PDF formatında profesyonel özgeçmiş oluşturur  
- Fotoğraf ekleme özelliği  
- 3 hayali iş deneyimi içerir  
- Kolayca düzenlenebilir yapı  

---

## 🚀 Çalıştırma

1. PDFBox kütüphanesini proje dizinine ekleyin.  
2. Terminalden aşağıdaki komutu çalıştırın:  
   ```bash
   java -cp ".:pdfbox-app-3.0.5.jar" untitled3.DPResumeGenerator "/Users/gozde/Desktop/photo.jpg" "/Users/gozde/Desktop/output.pdf"
