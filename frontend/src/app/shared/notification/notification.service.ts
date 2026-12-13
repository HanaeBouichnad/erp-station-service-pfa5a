import { Injectable, signal } from '@angular/core';

export type TypeNotification = 'succes' | 'erreur' | 'avertissement';

export interface Notification {
  id: number;
  type: TypeNotification;
  texte: string;
}

const DUREE_SUCCES = 5000;
const DUREE_ALERTE = 10000;

/**
 * Point d'entree unique pour les bandeaux de message de l'application.
 * Un nouveau message remplace le precedent et relance le minuteur de disparition automatique.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly notification = signal<Notification | null>(null);

  private compteur = 0;
  private minuteur: ReturnType<typeof setTimeout> | null = null;

  succes(texte: string): void {
    this.afficher('succes', texte, DUREE_SUCCES);
  }

  erreur(texte: string): void {
    this.afficher('erreur', texte, DUREE_ALERTE);
  }

  avertissement(texte: string): void {
    this.afficher('avertissement', texte, DUREE_ALERTE);
  }

  fermer(): void {
    this.annulerMinuteur();
    this.notification.set(null);
  }

  private afficher(type: TypeNotification, texte: string, duree: number): void {
    this.annulerMinuteur();
    this.notification.set({ id: ++this.compteur, type, texte });
    this.minuteur = setTimeout(() => this.notification.set(null), duree);
  }

  private annulerMinuteur(): void {
    if (this.minuteur !== null) {
      clearTimeout(this.minuteur);
      this.minuteur = null;
    }
  }
}
