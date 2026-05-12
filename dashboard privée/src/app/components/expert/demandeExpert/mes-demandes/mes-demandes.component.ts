import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { DemandeExpertService } from '../../../../services/demande-expert.service';
import { DemandeExpert } from '../../../../models/DemandeExpert';
import Swal from 'sweetalert2';
import { StatutDemande } from '../../../../models/statut-demande.enum';

@Component({
  selector: 'app-mes-demandes',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule
  ],
  templateUrl: './mes-demandes.component.html',
  styleUrls: ['./mes-demandes.component.css']
})
export class MesDemandesComponent implements OnInit {
  demandes: DemandeExpert[] = [];
  cols: string[] = ['projet', 'domaine', 'competences', 'dateDemande', 'statut'];
  constructor(private demandeService: DemandeExpertService) {}


  onStatutChange(id: number, newStatut: string) {
    this.demandeService.changeStatut(id, newStatut as StatutDemande).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Statut mis à jour',
          text: `La demande a été ${newStatut === 'CLOSED' ? 'clôturée' : 'réouverte'}.`
        });
        // optionnel : recharger la liste
        this.ngOnInit();
      },
      error: () => {
        Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: 'Une erreur est survenue lors du changement de statut.'
        });
      }
    });
  }

  onStatutChangeEvent(demandeId: number, event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    const newStatut = selectElement.value as StatutDemande;
    this.onStatutChange(demandeId, newStatut);
  }


  ngOnInit(): void {
    this.demandeService.getMesDemandes().subscribe({
      next: (data) => this.demandes = data,
      error: (err) => console.error('Erreur lors de la récupération des demandes', err)
    });
  }
}
