package tn.esprit.spring.project.controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.esprit.spring.project.service.ReportService;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/api/report/download")
    public ResponseEntity<byte[]> downloadReport() {
        try {
            byte[] pdfBytes = reportService.generatePdfReport();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            // Le client téléchargera un fichier nommé "rapport_recrutement.pdf"
            headers.setContentDispositionFormData("attachment", "rapport_recrutement.pdf");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            // En cas d’erreur, renvoyer un 500
            return ResponseEntity
                    .status(500)
                    .body(null);
        }
    }
}
