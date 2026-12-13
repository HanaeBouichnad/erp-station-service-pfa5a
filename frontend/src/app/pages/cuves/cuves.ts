import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Cuve, Jaugeage } from '../../core/models';
import { aujourdhui, messageErreur } from '../../core/utils';
import { NotificationService } from '../../shared/notification/notification.service';
import { StockService } from '../../services/stock.service';

@Component({
  selector: 'app-cuves',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './cuves.html',
})
export class CuvesPage implements OnInit {
  private readonly stock = inject(StockService);
  private readonly notify = inject(NotificationService);
  private readonly decimal = new DecimalPipe('fr');

  protected readonly cuves = signal<Cuve[]>([]);
  protected readonly historiqueJour = signal<Jaugeage[]>([]);

  protected cuveId: number | null = null;
  protected volumeMesure: number | null = null;
  protected ajusterStock = true;
  protected filtreDate = aujourdhui();

  ngOnInit(): void {
    this.chargerCuves();
    this.chargerHistoriqueJour();
  }

  private chargerCuves(): void {
    this.stock.cuves().subscribe({
      next: (c) => this.cuves.set(c),
      error: (e) => this.notify.erreur(messageErreur(e)),
    });
  }

  protected chargerHistoriqueJour(): void {
    this.stock.jaugeagesJour(this.filtreDate).subscribe({
      next: (j) => this.historiqueJour.set(j),
      error: (e) => this.notify.erreur(messageErreur(e)),
    });
  }

  protected jauger(): void {
    if (this.cuveId === null || this.volumeMesure === null || this.volumeMesure < 0) {
      this.notify.erreur('Choisissez une cuve et saisissez le volume mesuré.');
      return;
    }
    this.stock.jauger(this.cuveId, this.volumeMesure, this.ajusterStock).subscribe({
      next: (j) => {
        const ecart = this.decimal.transform(j.ecart, '1.0-3');
        const pct = this.decimal.transform(j.ecartPourcentage, '1.2-2');
        const tol = this.decimal.transform(j.toleranceAppliquee, '1.2-2');
        if (j.anomalie) {
          this.notify.erreur(
            `${j.cuveCode} : écart de ${ecart} L (${pct} %), au-delà de la tolérance de ${tol} %. ` +
              'Anomalie de coulage enregistrée et ajoutée aux alertes du tableau de bord. ' +
              'À vérifier : fuite, erreur de mesure ou sortie non déclarée.',
          );
        } else {
          this.notify.succes(`${j.cuveCode} : écart de ${ecart} L (${pct} %), dans la tolérance de ${tol} %. Jaugeage conforme.`);
        }
        this.volumeMesure = null;
        this.chargerCuves();
        this.filtreDate = aujourdhui();
        this.chargerHistoriqueJour();
      },
      error: (e) => this.notify.erreur(messageErreur(e)),
    });
  }
}
