import { Component, ElementRef, OnInit, ViewChild } from "@angular/core";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { FormsModule } from "@angular/forms";
import { ActivatedRoute } from '@angular/router';
import { AuditLog, AuditService } from '../../services/audit.service';
import { Candidature } from "../../models/candidature";
import { CandidatureService } from "../../services/candidature.service";
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

@Component({
  selector: 'app-historique',
  standalone: true,
  imports: [CommonModule],  
  templateUrl: './historique.component.html',
})
export class HistoriqueComponent implements OnInit {
  candidatureId!: number;
  candidature!: Candidature;
  logs: AuditLog[] = [];


  @ViewChild('historyContent', { static: false })
  historyContent!: ElementRef;

  constructor(
    private route: ActivatedRoute,
    private auditService: AuditService,
    private candService: CandidatureService
  ) {}

  ngOnInit(): void {
    this.candidatureId = Number(this.route.snapshot.paramMap.get('id'));

    // 1) Charger les infos générales de la candidature
    this.candService.getCandidatureById(this.candidatureId)
      .subscribe(c => this.candidature = c);

    // 2) Charger l’historique
    this.auditService.getHistory(this.candidatureId)
      .subscribe(data => this.logs = data);
  }


  get submissionDate(): Date | null {
    if (!this.logs.length) return null;
    // On trie par date et on prend la plus ancienne
      const sorted = [...this.logs].sort((a,b) =>
        new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()
      );
    return new Date(sorted[0].timestamp);
  }
  
    

    exportHistoriquePDF(): void {
      const doc = new jsPDF();
      const today = new Date();
      const dateString = today.toLocaleDateString('fr-FR', {
        weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
      });

      // En-tête
      doc.setFontSize(10);
      doc.text(`Date : ${dateString}`, 10, 10);
      doc.text('Tunis, Tunisie 1002', 10, 16);

      // Logo Tunisys
      const img = new Image();
      img.src = 'assets/images/Tunisys.png';
      img.onload = () => {
        doc.addImage(img, 'PNG', 160, 6, 35, 12);

        // Titre centré
        const title = 'Historique de la candidature';
        doc.setFontSize(14).setTextColor(33, 37, 41);
        const pw = doc.internal.pageSize.getWidth();
        const tw = doc.getTextWidth(title);
        doc.text(title, (pw - tw) / 2, 28);

        // Préparation des lignes : on swap le lien par le titre
        const rows = this.logs.map(log => {
          let detail = log.details;

          // Si c’est la planification d’un entretien, on remplace le lien par le titre du test
          if (log.action === 'PLANIFICATION_ENTRETIEN' && this.candidature.resultats) {
            // extraction de l'URL : tout ce qui ressemble à "http(s)://…"
            const urlMatch = /https?:\/\/\S+/.exec(detail);
            if (urlMatch) {
              const lien = urlMatch[0];
              // recherche dans resultats
              const found = this.candidature.resultats
                .find(r => (r as any).lienTest === lien);
              if (found) {
                detail = found.test.titre;  // on remplace par le titre
              }
            }
          }

          return [
            new Date(log.timestamp)
              .toLocaleString('fr-FR',{ dateStyle:'short', timeStyle:'short' }),
            log.action,
            log.username,
            detail
          ];
        });

        // Génération du tableau
        autoTable(doc, {
          startY: 35,
          head: [['Date','Action','Par','Détails']],
          body: rows,
          styles:           { fontSize:9, cellPadding:4, overflow:'linebreak' },
          headStyles:       { fillColor:[189,19,19], textColor:255, fontStyle:'bold' },
          alternateRowStyles:{ fillColor:[245,245,245] },
          columnStyles:     { 3: { cellWidth:70 } },
          margin:           { left:10, right:10 }
        });

        // Sauvegarde
        doc.save(`historique-candidature-${this.candidature.id}.pdf`);
      };
    }
  



}