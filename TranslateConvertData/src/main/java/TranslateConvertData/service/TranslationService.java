package TranslateConvertData.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import TranslateConvertData.model.PdfFileEntity;
import TranslateConvertData.repository.PdfStorageRepository;
import TranslateConvertData.util.TranslationUtil;

@Service
public class TranslationService {
    private static final Logger logger = LoggerFactory.getLogger(TranslationService.class);

    @Autowired
    private TranslationUtil translationUtil;

    @Autowired
    private PdfStorageRepository pdfStorageRepository;

    public byte[] processAndTranslatePdfFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be null or empty");
        }

        // Validate that the file is a PDF
        if (!file.getContentType().equals("application/pdf")) {
            throw new IllegalArgumentException("Uploaded file is not a valid PDF.");
        }

        try {
            String extractedText = translationUtil.extractTextFromPdf(file);
            String translatedText = translationUtil.translateTextToTelugu(extractedText);
            byte[] teluguPdf = translationUtil.generateTeluguPdf(translatedText);
            return teluguPdf;
        } catch (Exception e) {
            logger.error("Failed to process PDF file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to load PDF file.", e);
        }
    }

    public byte[] processAndTranslatePdf(MultipartFile file) {
        // Implement this method if needed, or call processAndTranslatePdfFile
        return processAndTranslatePdfFile(file);
    }
}
