//gerekli PDFBox kütüphanelerinin içe aktarımı

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
//ana sınıf
public class Main{

    // Basit veri nesneleri kişisel bilgileri tutan veri sınıfı
    static class Person {
        String fullName, title, email, phone, address, summary;
        Person(String n, String t, String e, String p, String a, String s) {
            fullName = n; title = t; email = e; phone = p; address = a; summary = s;
        }
    }
// iş deneyimini tutan sınıf
    static class Experience {
        String role, company, fromTo, description;
        Experience(String r, String c, String f, String d) {
            role = r; company = c; fromTo = f; description = d;
        }
    }
// programın başlangıç noktası
    public static void main(String[] args) {
        //kullanıcıdan fotoğraf ve çıktı PDF yolu alınır
        if (args.length < 2) {
            System.out.println("Kullanım: java -cp \".:../pdfbox-app-3.0.5.jar\" DPResumeGenerator <photoPath> <outputPdfPath>");
            System.exit(1);
        }

        String photoPath = args[0];
        String outPdf = args[1];
        //kişisel bilgiler oluşturuluyor

        Person p = new Person("Gözde Aydoğdu", "Software Engineer / Narrative Game Designer",
                "gozde.aydogdu@example.com", "+90 5xx xxx xx xx", "Istanbul, Turkey",
                "Software engineer passionate about merging storytelling with system design. " +
                        "Enjoys analyzing complex systems, debugging anomalies, and creating immersive mystery-driven experiences. " +
                        "Skilled in Java, backend development, and gameplay logic.");
//deneyim listesi oluşturuluyor
        List<Experience> experiences = new ArrayList<>();
        experiences.add(new Experience("Senior Backend Developer", "Nimbus Labs", "01/2032 - 08/2034",
                "Developed backend services for game inventory and player data management systems. " +
                        "Designed RESTful APIs, implemented authentication workflows, and optimized data synchronization between client and server."));

        experiences.add(new Experience("System Analyst & Process Manager", "Seher Health Systems", "06/2028 - 12/2031",
                "Analyzed operational workflows and automated repetitive tasks. " +
                        "Gained expertise in debugging, error tracking, and data consistency—skills later applied to software and game development projects."));

        experiences.add(new Experience("Junior Game Developer (Part-time)", "IndieGame Studio", "09/2026 - 05/2028",
                "Worked on prototype mystery games for mobile platforms. " +
                        "Implemented game logic, inventory systems, dialogue flow, and local save/load functionality."));
// PDF oluşturma işlemi
        try {
            generateResumePdf(photoPath, outPdf, p, experiences);
            System.out.println("PDF oluşturuldu: " + outPdf);
        } catch (IOException e) {
            System.err.println("Hata: " + e.getMessage());
            e.printStackTrace();
        }
    }
//PDF oluşturma işlemini yapan fonksiyon
    private static void generateResumePdf(String photoPath, String outputPdf,
                                          Person person, List<Experience> exps) throws IOException {

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
// yazı tipi yüklenir
            PDFont font = null;
            try {
                font = PDType0Font.load(doc, new File("/System/Library/Fonts/SFNS.ttf")); // Mac uyumlu font
            } catch (Exception ex) {
                System.err.println("Font yüklenemedi, default Helvetica kullanılacak.");
                font = PDType0Font.load(doc, new File("/System/Library/Fonts/SFNS.ttf")); // fallback
            }
//fotoğraf yüklenmesini sağlayan fonksiyon
            PDImageXObject pdImage = null;
            try {
                pdImage = PDImageXObject.createFromFile(photoPath, doc);
            } catch (Exception ex) {
                System.err.println("Fotoğraf yüklenemedi: " + photoPath + " (" + ex.getMessage() + ")");
            }
//sayfa üzerine çizim yapmak için içerik akışı başlatılır
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float margin = 50;
                float yStart = page.getMediaBox().getHeight() - margin;

                // Fotoğraf (sağ üst)
                if (pdImage != null) {
                    float imgWidth = 100, imgHeight = 100;
                    float imgX = page.getMediaBox().getWidth() - margin - imgWidth;
                    float imgY = yStart - imgHeight;
                    cs.drawImage(pdImage, imgX, imgY, imgWidth, imgHeight);
                }

                // Başlık - isim
                cs.beginText();
                cs.setFont(font, 20);
                cs.newLineAtOffset(margin, yStart - 10);
                cs.showText(person.fullName);
                cs.endText();

                // İletişim bilgileri
                cs.beginText();
                cs.setFont(font, 10);
                cs.newLineAtOffset(margin, yStart - 35);
                cs.showText(person.title + " | " + person.email + " | " + person.phone);
                cs.endText();

                // Kısa özet
                float yCursor = yStart - 60;
                yCursor = drawTextBlock(cs, font, 11, margin, yCursor, 14, 450, person.summary);

                // Ayırıcı çizgi
                cs.moveTo(margin, yCursor - 5);
                cs.lineTo(page.getMediaBox().getWidth() - margin, yCursor - 5);
                cs.stroke();

                // İş deneyimleri başlığı
                yCursor -= 25;
                cs.beginText();
                cs.setFont(font, 14);
                cs.newLineAtOffset(margin, yCursor);
                cs.showText("Work Experience");
                cs.endText();
                yCursor -= 18;

                for (Experience e : exps) {
                    cs.beginText();
                    cs.setFont(font, 11);
                    cs.newLineAtOffset(margin, yCursor);
                    cs.showText(e.role + " — " + e.company + " (" + e.fromTo + ")");
                    cs.endText();
                    yCursor -= 14;
                    yCursor = drawTextBlock(cs, font, 10, margin + 10, yCursor, 12, page.getMediaBox().getWidth() - margin*2 - 10, e.description);
                    yCursor -= 8;
                }

                // Eğitim / Skills (örnek)
                cs.beginText();
                cs.setFont(font, 12);
                cs.newLineAtOffset(margin, yCursor - 5);
                cs.showText("Education");
                cs.endText();

                cs.beginText();
                cs.setFont(font, 10);
                cs.newLineAtOffset(margin, yCursor - 22);
                cs.showText("software engineer — Kırklareli University (2024 - 2028)");
                cs.endText();
            }

            doc.save(outputPdf);
        }
    }
// tüm iş deneyimlerini sırayla yazdırır
    private static float drawTextBlock(PDPageContentStream cs, PDFont font, float fontSize,
                                       float startX, float startY, float leading, float maxWidth, String text) throws IOException {
        List<String> lines = wrapText(font, fontSize, maxWidth, text);
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(startX, startY);
        for (String line : lines) {
            cs.showText(line);
            cs.newLineAtOffset(0, -leading);
            startY -= leading;
        }
        cs.endText();
        return startY;
    }

    private static List<String> wrapText(PDFont font, float fontSize, float maxWidth, String text) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            String[] words = paragraph.split(" ");
            StringBuilder line = new StringBuilder();
            for (String word : words) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                float w = font.getStringWidth(candidate) / 1000 * fontSize;
                if (w > maxWidth) {
                    if (line.length() == 0) {
                        lines.add(candidate);
                        line = new StringBuilder();
                    } else {
                        lines.add(line.toString());
                        line = new StringBuilder(word);
                    }
                } else {
                    if (line.length() == 0) line.append(word);
                    else line.append(" ").append(word);
                }
            }
            if (line.length() > 0) lines.add(line.toString());
        }
        return lines;
    }
}

// bu kodun çalışması için pdfbox indirip onu dosya içine koymalıyız sonrasında onu kaydedip konsoldan çalıştırıyoruz
// çalıştıktan sonra output oluşturuyor ve pdf olarak özgeçmiş oluşturmuş oluyoruz.