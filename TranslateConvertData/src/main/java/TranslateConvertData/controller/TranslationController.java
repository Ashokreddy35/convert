package TranslateConvertData.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.google.common.net.HttpHeaders;

import TranslateConvertData.model.PdfFileEntity;
import TranslateConvertData.repository.PdfStorageRepository;
import TranslateConvertData.service.TranslationService;

@RestController
@RequestMapping("/api/translate")
public class TranslationController {

    @Autowired
    private TranslationService translationService;

    @Autowired
    private PdfStorageRepository pdfStorageRepository;

    // 📥 Upload and translate
    @PostMapping("/upload")
    public ResponseEntity<byte[]> uploadPdf(@RequestParam("file") MultipartFile file) {
        byte[] translatedPdf = translationService.processAndTranslatePdf(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=translated_telugu.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(translatedPdf);
    }

    // 📤 Download by ID
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        PdfFileEntity pdf = pdfStorageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("PDF not found with ID: " + id));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + pdf.getFileName())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.getFileData());
    }
}