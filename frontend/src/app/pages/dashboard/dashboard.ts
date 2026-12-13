import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Dashboard, TypeAlerte } from '../../core/models';
import { aujourdhui, messageErreur } from '../../core/utils';
import { Icon, IconName } from '../../shared/icon/icon';
import { NotificationService } from '../../shared/notification/notification.service';
import { StatistiquesService } from '../../services/statistiques.service';

/** Couleurs par carburant (identite), distinctes des couleurs de statut (vert/orange/rouge). */
const COULEURS_SERIE = ['#1f5a96', '#4a3aa7', '#1baf7a', '#eb6834', '#eda100'];

const RAYON_JAUGE = 50;
const CIRCONFERENCE_JAUGE = 2 * Math.PI * RAYON_JAUGE;

const LIBELLES_ALERTE: Record<TypeAlerte, string> = {
  STOCK_BAS: 'Stock bas',
  COULAGE: 'Coulage',
  ECART_CAISSE: 'Écart de caisse',
  INDEX_DISCONTINU: 'Index discontinu',
};

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe, DatePipe, FormsModule, Icon],
  templateUrl: './dashboard.html',
})
export class DashboardPage implements OnInit {
  private readonly stats = inject(StatistiquesService);
  private readonly notify = inject(NotificationService);

  protected readonly data = signal<Dashboard | null>(null);
  protected date = aujourdhui();

  protected readonly rayonJauge = RAYON_JAUGE;
  protected readonly circonferenceJauge = CIRCONFERENCE_JAUGE;

  protected readonly volumeMaxCarburant = computed(() => {
    const d = this.data();
    return d ? Math.max(1, ...d.ventesParCarburant.map((v) => v.volumeTotal)) : 1;
  });

  ngOnInit(): void {
    this.charger();
  }

  protected charger(): void {
    this.stats.dashboard(this.date).subscribe({
      next: (d) => this.data.set(d),
      error: (e) => this.notify.erreur(messageErreur(e)),
    });
  }

  protected couleurSerie(index: number): string {
    return COULEURS_SERIE[index % COULEURS_SERIE.length];
  }

  protected libelleAlerte(type: TypeAlerte): string {
    return LIBELLES_ALERTE[type];
  }

  /** Decalage du trait de la jauge circulaire : 0 = plein, circonference = vide. */
  protected dashOffsetJauge(tauxRemplissage: number): number {
    const pct = Math.min(100, Math.max(0, tauxRemplissage));
    return this.circonferenceJauge * (1 - pct / 100);
  }

  protected readonly iconeAlerte: IconName = 'alert-triangle';
}
