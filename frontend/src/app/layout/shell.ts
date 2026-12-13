import { Component, OnInit, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { Role } from '../core/models';
import { Icon, IconName } from '../shared/icon/icon';
import { Toast } from '../shared/notification/toast';
import { UtilisateurService } from '../services/utilisateur.service';

interface Entree {
  lien: string;
  libelle: string;
  roles: Role[];
  icon: IconName;
}

/** Cadre de l'application : menu lateral filtre selon le role + zone de contenu. */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon, Toast],
  templateUrl: './shell.html',
})
export class Shell implements OnInit {
  protected readonly auth = inject(AuthService);
  protected readonly utilisateurSvc = inject(UtilisateurService);

  private readonly entrees: Entree[] = [
    { lien: '/dashboard', libelle: 'Tableau de bord', roles: ['GERANT', 'COMPTABLE', 'ADMIN'], icon: 'home' },
    { lien: '/poste', libelle: 'Mon poste', roles: ['POMPISTE'], icon: 'fuel' },
    { lien: '/poste/historique', libelle: 'Historique des postes', roles: ['GERANT', 'POMPISTE', 'ADMIN'], icon: 'history' },
    { lien: '/cuves', libelle: 'Cuves et jaugeages', roles: ['GERANT'], icon: 'tank' },
    { lien: '/achats', libelle: 'Achats', roles: ['GERANT', 'COMPTABLE'], icon: 'truck' },
    { lien: '/clients', libelle: 'Clients et factures', roles: ['COMPTABLE'], icon: 'users' },
    { lien: '/statistiques', libelle: 'Statistiques des pertes', roles: ['GERANT', 'COMPTABLE', 'ADMIN'], icon: 'trend-down' },
    { lien: '/parametrage', libelle: 'Paramétrage', roles: ['GERANT', 'COMPTABLE'], icon: 'settings' },
    { lien: '/utilisateurs', libelle: 'Utilisateurs', roles: ['ADMIN'], icon: 'user-group' },
  ];

  protected readonly menu = computed(() => this.entrees.filter((e) => this.auth.aRole(...e.roles)));

  protected readonly initiales = computed(() => {
    const nom = this.auth.nomAffiche().trim();
    if (!nom) {
      return '?';
    }
    const mots = nom.split(/\s+/);
    return mots.length > 1 ? (mots[0][0] + mots[mots.length - 1][0]).toUpperCase() : nom.slice(0, 2).toUpperCase();
  });

  ngOnInit(): void {
    this.utilisateurSvc.chargerProfil().subscribe({ error: () => {} });
  }
}
