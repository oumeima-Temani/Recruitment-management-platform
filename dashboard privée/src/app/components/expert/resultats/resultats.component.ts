import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ResultatTest } from '../../../models/resultat-test';
import { Candidature } from '../../../models/candidature';
import { CandidatureService } from '../../../services/candidature.service';
import { EntretienService } from '../../../services/entretien.service';
import { ResultatService } from '../../../services/resultat.service';
import Swal from 'sweetalert2';
import { TestTechnique } from '../../../models/TestTechnique';
import { TestTechniqueService } from '../../../services/test-technique.service';

@Component({
  selector: 'app-resultats',
  standalone: true,
  imports: [CommonModule, FormsModule],
  providers: [DatePipe],
  templateUrl: './resultats.component.html',
  styleUrl: './resultats.component.css'
})
export class ResultatsComponent implements OnInit {
  resultats: ResultatTest[] = [];
  filtre: string = '';
tests: TestTechnique[] = [];

  constructor(
    private candidatureService: CandidatureService,
    private entretienService: EntretienService,
    private resultatService: ResultatService,
    private testService: TestTechniqueService,
    private datePipe: DatePipe
  ) {}


  ngOnInit(): void {
    this.testService.getAllTests().subscribe(tests => {
      this.tests = tests;
  
      this.resultatService.getAll().subscribe(resultatsEnregistres => {
        this.resultats = [...resultatsEnregistres];
  
        this.candidatureService.getCandidaturesPreselectionnees().subscribe(candidats => {
          candidats.forEach(c => {
            // NE PAS ajouter un nouveau résultat si un existe déjà pour cette candidature
            const existe = this.resultats.find(r => r.candidature?.id === c.id);
            if (existe) return;
  
            this.entretienService.getByCandidatureId(c.id).subscribe(entretiens => {
              if (entretiens && entretiens.length > 0) {
                const entretien = entretiens[0];
                const test = this.tests.find(t => t.lienTest === entretien.lienTest);
  
                const nouveauResultat: ResultatTest = {
                  id: 0,
                  candidature: c,
                  test: test!,
                  dateTest: entretien.dateEntretien,
                  score: 0,
                  statut: '—'
                };
  
                this.resultats.push(nouveauResultat);
              }
            });
          });
        });
      });
    });
  }
  
  supprimerResultat(resultat: ResultatTest) {
    Swal.fire({
      title: 'Êtes-vous sûr ?',
      text: "Ce résultat sera définitivement supprimé.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#aaa',
      confirmButtonText: 'Oui, supprimer'
    }).then((result) => {
      if (result.isConfirmed) {
        this.resultatService.deleteResultat(resultat.id).subscribe(() => {
          this.resultats = this.resultats.filter(r => r.id !== resultat.id);
          Swal.fire('Supprimé !', 'Le résultat a été supprimé.', 'success');
        });
      }
    });
  }
  

  

  chargerResultatsPreselectionnes() {
    this.candidatureService.getCandidaturesPreselectionnees().subscribe(candidats => {
      candidats.forEach(c => {
        this.entretienService.getByCandidatureId(c.id).subscribe(entretienList => {
          if (entretienList && entretienList.length > 0) {
            const entretien = entretienList[0]; 

            const resultat: ResultatTest = {
              id: 0, 
              candidature: c,
              test: entretien.lienTest,
              dateTest: entretien.dateEntretien,
              score: 0,
              statut: '—', 
            };

            this.resultats.push(resultat);
          }
        });
      });
    });
  }

  get resultatsFiltres(): ResultatTest[] {
    if (!this.filtre.trim()) return this.resultats;

    const filtreLower = this.filtre.toLowerCase();
    return this.resultats.filter(r =>
      r.candidature.nomComplet.toLowerCase().includes(filtreLower) ||
      r.candidature.email.toLowerCase().includes(filtreLower)
    );
  }

  saveResult(resultat: ResultatTest) {
    resultat.statut = resultat.score >= 60 ? 'REUSSI' : 'ECHOUE';
  
    // Vérifie que resultat.test.id existe
    if (!resultat.test?.id) {
      Swal.fire('Erreur', 'Test invalide : aucun ID trouvé pour ce test.', 'error');
      return;
    }
  

    const payload = {
      candidatureId: resultat.candidature.id,
      testId: resultat.test.id,
      score: resultat.score,
      dateTest: resultat.dateTest
    };
    
  
    this.resultatService.saveResultat(payload).subscribe(() => {
      Swal.fire('Succès', 'Résultat enregistré !', 'success');
    }, () => {
      Swal.fire('Erreur', 'Erreur lors de l\'enregistrement.', 'error');
    });
  }
  
}