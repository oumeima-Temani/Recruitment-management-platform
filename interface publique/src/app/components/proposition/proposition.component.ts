
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TokenStorageService } from '../../_services/token-storage.service';
import { CandidatureService  } from '../../_services/candidature.service';
import Swal from 'sweetalert2';

import { NavbarComponent }from '../navbar/navbar.component';
import { FooterComponent }from '../footer/footer.component';

import { Candidature }from '../../models/candidature';
import { OffreEmploi } from '../../models/offre-emploi.model';

interface PropositionDTO {
  candidature: Candidature;
  offre: OffreEmploi;
}

@Component({
  selector:    'app-proposition',
  standalone:  true,
  imports:     [
    CommonModule,
    FormsModule,
    NavbarComponent,
    FooterComponent
  ],
  templateUrl: './proposition.component.html',
  styleUrls:   ['./proposition.component.scss']
})
export class PropositionComponent implements OnInit {
  proposition: PropositionDTO | null = null;
  message     = '';
  isOpen      = false;

  constructor(
    private tokenStorage: TokenStorageService,
    private candService:  CandidatureService
  ) {}

  ngOnInit(): void {
    const email = this.tokenStorage.getUser()?.email;
    if (!email) {
      return;
    }

    // On récupère la proposition (DTO) ou un 204 → null
    this.candService.getProposition(email)
      .subscribe(dto => {
        this.proposition = dto;
      }, () => {
        this.proposition = null;
        this.message     = `Impossible de récupérer votre proposition pour le moment.`;
      });
  }

  repondre(accepte: boolean): void {
    if (!this.proposition) {
      return;
    }
    this.candService.planifierReponse(this.proposition.candidature.email, accepte)
      .subscribe(() => {
        this.message     = accepte
          ? "Vous avez accepté la proposition."
          : "Vous avez refusé la proposition.";
        this.proposition = null;
      }, () => {
        this.message = "Une erreur est survenue lors de votre réponse.";
      });
  }

  togggleModal(e: Event): void {
    e.preventDefault();
    this.isOpen = !this.isOpen;
  }
}