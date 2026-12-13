import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { messageErreur } from '../../core/utils';
import { NotificationService } from '../../shared/notification/notification.service';
import { UtilisateurService } from '../../services/utilisateur.service';

const TYPES_PHOTO_AUTORISES = ['image/jpeg', 'image/png'];
const TAILLE_PHOTO_MAX = 2 * 1024 * 1024;

/** Profil de l'utilisateur connecte : ses informations et sa photo (accessible a tous les roles). */
@Component({
  selector: 'app-profil',
  imports: [],
  templateUrl: './profil.html',
})
export class ProfilPage implements OnInit {
  protected readonly auth = inject(AuthService);
  protected readonly utilisateurSvc = inject(UtilisateurService);
  private readonly notify = inject(NotificationService);

  protected readonly apercu = signal<string | null>(null);
  protected readonly enCours = signal(false);
  private fichierChoisi: File | null = null;

  protected readonly initiales = computed(() => {
    const nom = (this.utilisateurSvc.profil()?.nomComplet || this.auth.nomAffiche()).trim();
    if (!nom) {
      return '?';
    }
    const mots = nom.split(/\s+/);
    return mots.length > 1 ? (mots[0][0] + mots[mots.length - 1][0]).toUpperCase() : nom.slice(0, 2).toUpperCase();
  });

  ngOnInit(): void {
    this.utilisateurSvc.chargerProfil().subscribe({ error: (e) => this.notify.erreur(messageErreur(e)) });
  }

  protected choisirFichier(event: Event): void {
    const input = event.target as HTMLInputElement;
    const fichier = input.files?.[0] ?? null;
    input.value = '';
    if (!fichier) {
      return;
    }
    if (!TYPES_PHOTO_AUTORISES.includes(fichier.type)) {
      this.notify.erreur('Format de fichier invalide : seuls les fichiers JPG et PNG sont acceptés.');
      return;
    }
    if (fichier.size > TAILLE_PHOTO_MAX) {
      this.notify.erreur('Fichier trop volumineux (2 Mo maximum).');
      return;
    }
    this.annulerApercu();
    this.fichierChoisi = fichier;
    this.apercu.set(URL.createObjectURL(fichier));
  }

  protected confirmerEnvoi(): void {
    if (!this.fichierChoisi) {
      return;
    }
    this.enCours.set(true);
    this.utilisateurSvc.changerPhoto(this.fichierChoisi).subscribe({
      next: () => {
        this.enCours.set(false);
        this.notify.succes('Photo de profil mise à jour.');
        this.annulerApercu();
      },
      error: (e) => {
        this.enCours.set(false);
        this.notify.erreur(messageErreur(e));
      },
    });
  }

  protected annulerApercu(): void {
    const ancien = this.apercu();
    if (ancien) {
      URL.revokeObjectURL(ancien);
    }
    this.apercu.set(null);
    this.fichierChoisi = null;
  }
}
