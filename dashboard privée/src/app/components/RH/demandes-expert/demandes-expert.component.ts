import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';             
import { MatTableModule } from '@angular/material/table';   
import { MatButtonModule } from '@angular/material/button';  

import { DemandeExpertService } from '../../../services/demande-expert.service';
import { DemandeExpert } from '../../../models/DemandeExpert';
import { StatutDemande } from '../../../models/statut-demande.enum';


@Component({
  selector: 'app-demandes-expert',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
  ],
  templateUrl: './demandes-expert.component.html',
  styleUrls: ['./demandes-expert.component.css']
})
export class DemandesExpertComponent implements OnInit {
  
  public StatutDemande = StatutDemande;
  demandes: DemandeExpert[] = [];
  cols = ['projet', 'expertUsername', 'domaine', 'competences', 'dateDemande', 'statut', 'actions'];

  constructor(private deService: DemandeExpertService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.deService.getOpenDemandes().subscribe({
      next: data => {
        console.log('⟵ open demandes:', data);
        this.demandes = data;
      },
      error: err => console.error(err)
    });
  }

  updateStatut(id: number, statut: StatutDemande) {
    this.deService.changeStatut(id, statut).subscribe({
      next: () => this.load(),
      error: err => console.error('Erreur changement statut', err)
    });
  }
}
