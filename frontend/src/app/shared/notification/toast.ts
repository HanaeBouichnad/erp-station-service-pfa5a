import { Component, inject } from '@angular/core';
import { Icon, IconName } from '../icon/icon';
import { NotificationService, TypeNotification } from './notification.service';

const ICONES: Record<TypeNotification, IconName> = {
  succes: 'check-circle',
  erreur: 'alert-circle',
  avertissement: 'alert-triangle',
};

/** Bandeau de notification unique, monte une seule fois (Shell + page de connexion). */
@Component({
  selector: 'app-toast',
  imports: [Icon],
  templateUrl: './toast.html',
})
export class Toast {
  protected readonly notify = inject(NotificationService);

  protected icone(type: TypeNotification): IconName {
    return ICONES[type];
  }
}
