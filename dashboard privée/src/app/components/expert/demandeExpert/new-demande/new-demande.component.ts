import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormArray, Validators, FormsModule, ReactiveFormsModule, FormControl } from '@angular/forms';
import { DemandeExpertService } from '../../../../services/demande-expert.service';
import { Projet } from '../../../../models/projet';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ProjetService } from '../../../../services/projet.service';
import Swal from 'sweetalert2';


@Component({
  selector: 'app-new-demande',
  standalone: true,
  imports: [CommonModule, FormsModule,ReactiveFormsModule,RouterModule],
  templateUrl: './new-demande.component.html',
  styleUrls: ['./new-demande.component.css']
})
export class NewDemandeComponent implements OnInit {
  demandeForm!: FormGroup;
  projets: Projet[] = []; 

  constructor(private fb: FormBuilder, private demandeService: DemandeExpertService, private projetService: ProjetService) {}

  ngOnInit(): void {
    // Initialisation du formulaire
    this.demandeForm = this.fb.group({
      projet: [null, Validators.required],
      domaine: ['', Validators.required],
      competences: this.fb.array([this.fb.control('', Validators.required)]),
      nombrePlaces: [1, [Validators.required, Validators.min(1)]]
    });

    // Appel au service pour récupérer les projets
    this.projetService.getAllProjets().subscribe({
      next: (data) => {
        this.projets = data;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des projets', err);
      }
    });
  }

  get competences(): FormArray<FormControl> {
    return this.demandeForm.get('competences') as FormArray<FormControl>;
  }


  addCompetence(): void {
    this.competences.push(this.fb.control('', Validators.required));
  }

  removeCompetence(index: number): void {
    if (this.competences.length > 1) {
      this.competences.removeAt(index);
    }
  }

  onSubmit(): void {
    if (this.demandeForm.valid) {
      this.demandeService.createDemande(this.demandeForm.value).subscribe({
        next: res => {
          Swal.fire({
            icon: 'success',
            title: 'Succès',
            text: 'Demande envoyée avec succès',
            confirmButtonColor: '#28a745'
          });
          this.demandeForm.reset();
        },
        error: err => {
          Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: 'Une erreur est survenue lors de l\'envoi de la demande',
            confirmButtonColor: '#dc3545'
          });
          console.error(err);
        }
      });
    }
  }
}
