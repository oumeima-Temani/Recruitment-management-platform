import { Component, Input, OnInit } from '@angular/core';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    NgbModule,
    TitleCasePipe,
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {
  @Input() dashboardTitle: any;

  currentTitle: string = '';
  username: string = 'Invité';
  role: string = '';

  constructor(private router: Router, private route: ActivatedRoute) {}

  ngOnInit(): void {
    // Récupérer depuis le localStorage
    const storedUser = localStorage.getItem('connectedUser');
    if (storedUser) {
      try {
        const parsed = JSON.parse(storedUser);
        this.username = parsed.username || 'Utilisateur';
        const roles: string[] = parsed.roles || [];
        const firstRole = roles[0] || '';
        this.role = this.getDisplayRole(firstRole);
      } catch (e) {
        console.error('❌ Erreur parsing connectedUser depuis localStorage', e);
      }
    }

    // Titre dynamique
    this.route.queryParams.subscribe(params => {
      if (params['title']) {
        this.currentTitle = decodeURIComponent(params['title']);
      }
    });
  }

  getDisplayRole(role: string): string {
    switch (role) {
      case 'ROLE_ADMIN': return 'Administrateur';
      case 'ROLE_RH': return 'Responsable RH';
      case 'ROLE_MANAGER': return 'Manager';
      case 'ROLE_EXPERT_TECHNIQUE': return 'Expert Technique';
      default: return 'Utilisateur';
    }
  }
}
