import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CaJournalier, PerformancePompiste, RapportMarges, RapportPertes } from '../../core/models';
import { aujourdhui, debutDuMois, messageErreur } from '../../core/utils';
import { NotificationService } from '../../shared/notification/notification.service';
import { StatistiquesService } from '../../services/statistiques.service';

@Component({
  selector: 'app-statistiques',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './statistiques.html',
})
export class StatistiquesPage implements OnInit {
  private readonly stats = inject(StatistiquesService);
  private readonly notify = inject(NotificationService);

  protected debut = debutDuMois();
  protected fin = aujourdhui();
  protected readonly pertes = signal<RapportPertes | null>(null);
  protected readonly pompistes = signal<PerformancePompiste[]>([]);
  protected readonly marges = signal<RapportMarges | null>(null);
  protected readonly ca = signal<CaJournalier[]>([]);
  protected readonly caMax = computed(() => Math.max(1, ...this.ca().map((j) => j.chiffreAffaires)));
  protected readonly totalPompistes = computed(() => {
    const liste = this.pompistes();
    return {
      nombrePostes: liste.reduce((s, b) => s + b.nombrePostes, 0),
      volumeVendu: liste.reduce((s, b) => s + b.volumeVendu, 0),
      montantAttendu: liste.reduce((s, b) => s + b.montantAttendu, 0),
      montantVerse: liste.reduce((s, b) => s + b.montantVerse, 0),
      ecart: liste.reduce((s, b) => s + b.ecart, 0),
      nombreEcartsHorsTolerance: liste.reduce((s, b) => s + b.nombreEcartsHorsTolerance, 0),
      nombreIndexDiscontinus: liste.reduce((s, b) => s + b.nombreIndexDiscontinus, 0),
    };
  });

  ngOnInit(): void {
    this.charger();
  }

  protected charger(): void {
    const err = (e: unknown) => this.notify.erreur(messageErreur(e));
    this.stats.pertes(this.debut, this.fin).subscribe({ next: (p) => this.pertes.set(p), error: err });
    this.stats.pompistes(this.debut, this.fin).subscribe({ next: (p) => this.pompistes.set(p), error: err });
    this.stats.marges(this.debut, this.fin).subscribe({ next: (m) => this.marges.set(m), error: err });
    this.stats.chiffreAffaires(this.debut, this.fin).subscribe({ next: (c) => this.ca.set(c), error: err });
  }
}
