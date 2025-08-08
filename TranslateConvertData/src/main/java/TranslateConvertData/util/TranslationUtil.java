package TranslateConvertData.util;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.TranslateOptions;
import com.google.cloud.translate.Translation;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Component
public class TranslationUtil {

    @Value("${google.cloud.translation.api.key}")
    private String apiKey;

    public String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document);
        }
    }

    public String translateTextToTelugu(String text) {
        Translate translate = TranslateOptions.newBuilder().setApiKey(apiKey).build().getService();
        Translation translation = translate.translate(
                text,
                Translate.TranslateOption.sourceLanguage("en"),
                Translate.TranslateOption.targetLanguage("te")
        );
        return translation.getTranslatedText();
    }

    public byte[] generateTeluguPdf(String translatedText) throws IOException {
        try (PDDocument teluguDoc = new PDDocument()) {
            PDPage page = new PDPage();
            teluguDoc.addPage(page);

            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                 PDPageContentStream contentStream = new PDPageContentStream(teluguDoc, page)) {
                contentStream.beginText();
                PDType0Font teluguFont = PDType0Font.load(teluguDoc, new File("NotoSansTelugu-Regular.ttf"));
                contentStream.setFont(teluguFont, 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText(translatedText);
                contentStream.endText();
            }

            // Save the PDF to a byte array
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                teluguDoc.save(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
}
