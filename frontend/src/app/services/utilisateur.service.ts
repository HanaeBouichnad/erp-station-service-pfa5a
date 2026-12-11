import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Role, Utilisateur } from '../core/models';

/** Appels vers authentification-service : gestion des comptes (ADMIN) et profil de l'utilisateur connecte. */
@Injectable({ providedIn: 'root' })
export class UtilisateurService {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiUrl}/api/utilisateurs`;
  private readonly apiAuth = `${environment.apiUrl}/api/auth`;

  readonly profil = signal<Utilisateur | null>(null);
  readonly photoUrl = signal<string | null>(null);

  lister() {
    return this.http.get<Utilisateur[]>(this.api);
  }

  creer(u: { username: string; motDePasse: string; nomComplet: string; role: Role }) {
    return this.http.post<Utilisateur>(this.api, u);
  }

  modifier(u: Utilisateur) {
    return this.http.put<Utilisateur>(`${this.api}/${u.id}`, { nomComplet: u.nomComplet, role: u.role, actif: u.actif });
  }

  /** Profil de l'utilisateur connecte (partage entre la sidebar et la page profil) ; charge aussi sa photo. */
  chargerProfil(): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(`${this.apiAuth}/me`).pipe(
      tap((p) => {
        this.profil.set(p);
        this.chargerPhoto();
      }),
    );
  }

  /** Remplace la photo de profil (JPG/PNG, 2 Mo max cote serveur, deja valide cote client avant l'appel). */
  changerPhoto(fichier: File): Observable<Utilisateur> {
    const form = new FormData();
    form.append('photo', fichier);
    return this.http.post<Utilisateur>(`${this.apiAuth}/me/photo`, form).pipe(
      tap((p) => {
        this.profil.set(p);
        this.chargerPhoto();
      }),
    );
  }

  /**
   * Recupere l'image en Blob plutot qu'une URL directe : seul HttpClient passe par l'intercepteur
   * qui pose l'en-tete Authorization. Une balise <img src="..."> brute partirait sans jeton (401).
   */
  private chargerPhoto(): void {
    this.http.get(`${this.apiAuth}/me/photo`, { responseType: 'blob' }).subscribe({
      next: (blob) => this.definirPhoto(URL.createObjectURL(blob)),
      error: () => this.definirPhoto(null),
    });
  }

  private definirPhoto(url: string | null): void {
    const ancienne = this.photoUrl();
    if (ancienne) {
      URL.revokeObjectURL(ancienne);
    }
    this.photoUrl.set(url);
  }
}
