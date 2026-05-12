import { Component, OnInit } from '@angular/core';
import { CommonModule }     from '@angular/common';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { CandidatureService } from '../../../services/candidature.service';
import { Candidature } from '../../../models/candidature';

@Component({
  selector: 'app-history-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './history-list.component.html',
})
export class HistoryListComponent implements OnInit {
  candidatures: Candidature[] = [];

  constructor(
    private service: CandidatureService,
    private router: Router,
    private route: ActivatedRoute  

  ) {}

  ngOnInit(): void {
    this.service.getAllCandidatures().subscribe(data => this.candidatures = data);
  }

  goToHistory(id: number) {
    this.router.navigate([id], { relativeTo: this.route });
  }

  delete(id: number) {
    if (confirm("Supprimer cette candidature ?")) {
      this.service.deleteCandidature(id).subscribe(() => {
        this.candidatures = this.candidatures.filter(c => c.id !== id);
      });
    }
  }
}
