import { Component, OnInit } from '@angular/core';
import { CommonModule }      from '@angular/common';
import { FormsModule }       from '@angular/forms';

import { CandidatureService }   from '../../../../services/candidature.service';
import { DemandeExpertService } from '../../../../services/demande-expert.service';
import { AffectationService }   from '../../../../services/affectation.service';

import { Candidature }   from '../../../../models/candidature';
import { DemandeExpert } from '../../../../models/DemandeExpert';
import { User }          from '../../../../models/user';
import { Projet } from '../../../../models/projet';
import { ProjetService } from '../../../../services/projet.service';
import Swal                  from 'sweetalert2';


// un type minimal pour alimenter le <select>
interface ExpertMinimal {
  id: number;
  username: string;
}

@Component({
  selector:    'app-integration-list',
  standalone:  true,
  imports:     [ CommonModule, FormsModule ],
  templateUrl: './integration-list.component.html',
  styleUrls:   ['./integration-list.component.css']
})
export class IntegrationListComponent implements OnInit {
  // candidatures pré-sélectionnées par RH
  candidatures: Candidature[] = [];
  //demandes OPEN
  demandes: DemandeExpert[] = [];
  //listes experts techniques dispos
  expertsDisponibles: User[] = [];

  //liste des projets
  projets: Projet[] = [];

  // pour chaque cand.id on mémorise le projet choisi (id)
  selectedProjet: Record<number, number|null> = {};

  // pour chaque candidature, l’expert choisi
  selectedExpert: Record<number, number|null> = {};

  // pour chaque candidature, la liste des experts à proposer (id+username)
  expertsByCandidature: Record<number, ExpertMinimal[]> = {};

  constructor(
    private candService:    CandidatureService,
    private deService:      DemandeExpertService,
    private affectService:  AffectationService,
    private projetService:  ProjetService,
  ) {}

  ngOnInit(): void {
    // (1) la liste des candidatures à affecter
    this.candService.getCandidaturesPreselectionnees()
      .subscribe(cands => this.candidatures = cands);

    // (2) la liste de **toutes** les demandes experts OPEN
    this.deService.getOpenDemandes()
      .subscribe(ds => this.demandes = ds);

    // (3) la liste des projets pour afficher chefProjet
    this.projetService.getAllProjets()
      .subscribe(ps => this.projets = ps);
  }


  private loadCandidatures() {
    // n’appelle plus “preselectionnees” mais “non-affectees”
    this.candService.getNonAffectees()
      .subscribe(cands => this.candidatures = cands);
  }




  onDeleteAll(): void {
    if (!confirm('Vous êtes sûr ?')) return;
    this.affectService.clearAll().subscribe({
      next: () => {
        Swal.fire('Supprimé','Toutes les affectations ont été supprimées.','success');
        // **relance** le chargement du tableau, qui appelera désormais
        // uniquement les candidatures non-affectées
        this.loadCandidatures();
      },
      error: err => Swal.fire('Erreur', err.message, 'error')
    });
  }

  onProjectChange(candId: number): void {
    const projetId = this.selectedProjet[candId];
    // on filtre les demandes qui concernent ce projet
    this.expertsByCandidature[candId] = this.demandes
      .filter(d => d.projetId === projetId && d.statut === 'OPEN')
      .map(d => ({ id: d.id!, username: d.expertUsername! }));
  }



  onExpertDropdownOpen(candId: number): void {
    // récupère le poste souhaité du cand
    const cand = this.candidatures.find(c => c.id === candId);
    if (!cand) { return; }

    // on filtre toutes les demandes OPEN dont le poste demandé correspond
    // au poste souhaité du candidat
    const minis: ExpertMinimal[] = this.demandes
      .filter(d => d.projetTitre === cand.posteSouhaite)  // ou `d.projetId === cand.projet?.id`
      .map(d => ({
        id: d.expertId!,
        username: d.expertUsername!
      }))
      // dédoublonner par id
      .reduce<ExpertMinimal[]>((acc, e) => {
        if (!acc.find(x => x.id === e.id)) {
          acc.push(e);
        }
        return acc;
      }, []);

    this.expertsByCandidature[candId] = minis;
  }

  getChefProjet(candId: number): string {
    const projId = this.selectedProjet[candId];
    if (!projId) return '—';
    const p = this.projets.find(x => x.id === projId);
    return p?.chefProjet || '—';
  }


 affecter(candId: number): void {
    const projId = this.selectedProjet[candId];
    if (!projId) {
      Swal.fire({
        icon: 'warning',
        title: 'Oups…',
        text: 'Veuillez sélectionner un projet avant d’affecter.',
      });
      return;  
    }

    this.affectService.affecter(candId, projId)
      .subscribe({
        next: () => {
          Swal.fire({
            icon: 'success',
            title: 'Affectation réussie !',
            text: `Le candidat a été affecté au projet.`,
            confirmButtonColor: '#3085d6'
          });
        // On retire la candidature affectée du tableau...
        this.candidatures = this.candidatures.filter(c => c.id !== candId);

        // et on nettoie éventuellement les sélections
        delete this.selectedProjet[candId];
        },
        error: err => {
          Swal.fire({
            icon: 'error',
            title: 'Échec',
            text: `Impossible d\'affecter : ${err.message}`,
          });
        }
      });
  }


}
