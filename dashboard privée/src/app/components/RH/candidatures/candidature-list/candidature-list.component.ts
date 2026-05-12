import { Component, OnInit } from "@angular/core";
import { CandidatureService } from "../../../../services/candidature.service";
import { PreselectionFormComponent } from "../preselection-form/preselection-form.component";
import { Candidature } from "../../../../models/candidature";
import { CommonModule } from "@angular/common";
import { RouterModule } from "@angular/router";
import { FormsModule } from "@angular/forms";
import Swal from 'sweetalert2';


@Component({
  selector: 'app-candidature-list',
  standalone: true,
  imports: [CommonModule, RouterModule, PreselectionFormComponent, FormsModule],
  templateUrl: './candidature-list.component.html',
  styleUrl: './candidature-list.component.css'
})

export class CandidatureListComponent implements OnInit {
  candidatures: Candidature[] = [];

  currentPage: number = 1;
  itemsPerPage: number = 8;

  filterPoste: string = '';
  filteredCandidatures: Candidature[] = [];

  selectedCandidature: Candidature | null = null;

  scoreMin: number | null = null;
  sortAsc: boolean = true;  

  constructor(private candidatureService: CandidatureService) {}

  ngOnInit() {
    this.fetchCandidatures();
    console.log("Chargement des candidatures...");
  }
  

  fetchCandidatures() {
    this.candidatureService.getAllCandidatures().subscribe((data: Candidature[]) => {
      this.candidatures = data;
      this.filteredCandidatures = data;
    });
  }
  

  deleteCandidature(id: number) {
    Swal.fire({
      title: 'Êtes-vous sûr(e) ?',
      text: 'Cette action supprimera définitivement la candidature.',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#3085d6',
      confirmButtonText: 'Oui, supprimer',
      cancelButtonText: 'Annuler'
    }).then((result) => {
      if (result.isConfirmed) {
        this.candidatureService.deleteCandidature(id).subscribe(() => {
          this.candidatures = this.candidatures.filter(c => c.id !== id);
          this.filteredCandidatures = this.filteredCandidatures.filter(c => c.id !== id);
  
          Swal.fire({
            icon: 'success',
            title: 'Candidature supprimée avec succès !',
            showConfirmButton: false,
            timer: 1500
          });
        }, error => {
          Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: 'Une erreur est survenue pendant la suppression.',
          });
          console.error("Erreur lors de la suppression :", error);
        });
      }
    });
  }
  
  

  viewDetails(c: Candidature) {
    this.selectedCandidature = c;
    const modal = new (window as any).bootstrap.Modal(document.getElementById('detailsModal'));
    modal.show();
  }

  

  //filtre par poste :
  applyFilter() {
    let result = this.candidatures;
  
    // Filtrage par poste
    if (this.filterPoste.trim()) {
      const term = this.filterPoste.trim().toLowerCase();
      result = result.filter(c =>
        c.posteSouhaite.toLowerCase().includes(term)
      );
    }
  
    // Filtrage par score minimum
    if (this.scoreMin !== null) {
      result = result.filter(c => c.score !== null && c.score >= (this.scoreMin ?? 0));
    }
  
    // Tri par score IA
    result = result.sort((a, b) =>
      this.sortAsc ? a.score - b.score : b.score - a.score
    );
  
    this.filteredCandidatures = result;
    this.currentPage = 1;
  }
  
  toggleScoreSort() {
    this.sortAsc = !this.sortAsc;
    this.applyFilter();
  }
  

  // pagination
  get paginatedCandidatures(): Candidature[] {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return this.filteredCandidatures.slice(startIndex, startIndex + this.itemsPerPage);
  }
  
  get totalPages(): number {
    return Math.ceil(this.candidatures.length / this.itemsPerPage);
  }
}
