package tn.esprit.spring.project.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.*;
import org.springframework.stereotype.Service;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.OffreEmploiRepository;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class ReportService {

    private final OffreEmploiRepository offreEmploiRepository;
    private final CandidatureRepository candidatureRepository;

    public ReportService(OffreEmploiRepository offreEmploiRepository,
                         CandidatureRepository candidatureRepository) {
        this.offreEmploiRepository = offreEmploiRepository;
        this.candidatureRepository = candidatureRepository;
    }

    /**
     * Génère un PDF « Rapport Recrutement » avec :
     * - En-tête (titre + date actuelle)
     * - Quelques KPI (ex.: total offres, total candidatures, etc.)
     * - Un tableau récapitulatif des candidatures déposées (par exemple)
     */
    public byte[] generatePdfReport() throws Exception {
        // 1) Calculer quelques statistiques
        long totalOffres = offreEmploiRepository.count();
        long totalCandidatures = candidatureRepository.count();
        // Vous pouvez ajouter d’autres appels si besoin…

        // 2) Récupérer (éventuellement filtrer) les candidatures
        var listeCandidatures = candidatureRepository.findAll(); 
        // ou findByDateBetween(...) si vous voulez filtrer une période précise

        // 3) Créer le PDF en mémoire
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);
        document.setMargins(20, 20, 20, 20);

        // Titre du rapport
        Paragraph title = new Paragraph("Rapport Recrutement")
            .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
            .setFontSize(18)
            .setFontColor(ColorConstants.BLUE)
            .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        // Date du jour sous le titre
        Paragraph date = new Paragraph("Date : " + LocalDate.now().toString())
            .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
            .setFontSize(10)
            .setTextAlignment(TextAlignment.RIGHT);
        document.add(date);

        document.add(new Paragraph("\n")); // saut de ligne

        // 4) Ajouter un paragraphe avec les KPI
        document.add(new Paragraph("Chiffres clés :")
            .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
            .setFontSize(12)
            .setFontColor(ColorConstants.BLACK));

        // Table KPI à deux colonnes
        Table tableKpi = new Table(new float[]{2, 2});
        tableKpi.setWidth(50);

        tableKpi.addCell("Total Offres")
                 .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD));
        tableKpi.addCell(String.valueOf(totalOffres));

        tableKpi.addCell("Total Candidatures")
                 .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD));
        tableKpi.addCell(String.valueOf(totalCandidatures));

        // ... vous pouvez ajouter d’autres KPIs ici
        document.add(tableKpi);

        document.add(new Paragraph("\n")); // saut de ligne

        // 5) Ajouter un tableau listant les candidatures
        document.add(new Paragraph("Liste des Candidatures reçues :")
            .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
            .setFontSize(12));

        // On définit un tableau avec, disons, 5 colonnes : ID, Nom, Email, Poste, Score
        Table tableCand = new Table(new float[]{1, 3, 4, 3, 2});
        tableCand.setWidth(100);

        // En-têtes
        tableCand.addHeaderCell("ID");
        tableCand.addHeaderCell("Nom complet");
        tableCand.addHeaderCell("Email");
        tableCand.addHeaderCell("Poste souhaité");
        tableCand.addHeaderCell("Score IA");

        // Lignes des candidatures
        for (var c : listeCandidatures) {
            tableCand.addCell(c.getId().toString());
            tableCand.addCell(c.getNomComplet());
            tableCand.addCell(c.getEmail());
            tableCand.addCell(c.getPosteSouhaite());
            // Afficher le score arrondi ou format xx.x %
            tableCand.addCell(String.format(Locale.FRANCE, "%.1f%%", c.getScore()));
        }

        document.add(tableCand);

        // 6) Fermer le document
        document.close();

        // Retourner le PDF sous forme de tableau d’octets
        return baos.toByteArray();
    }
}
