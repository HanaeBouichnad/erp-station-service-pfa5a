import { Component, Input } from '@angular/core';

export type IconName =
  | 'home'
  | 'fuel'
  | 'history'
  | 'tank'
  | 'truck'
  | 'users'
  | 'trend-down'
  | 'settings'
  | 'user-group'
  | 'logout'
  | 'arrow-left'
  | 'calendar'
  | 'wallet'
  | 'banknote'
  | 'shield-check'
  | 'sigma'
  | 'credit-card'
  | 'coins'
  | 'check-circle'
  | 'alert-triangle'
  | 'alert-circle'
  | 'info-circle'
  | 'x'
  | 'bell'
  | 'receipt';

/** Icone SVG inline (aucune dependance externe) : un seul composant reutilise partout dans l'app. */
@Component({
  selector: 'app-icon',
  templateUrl: './icon.html',
})
export class Icon {
  @Input() name: IconName = 'info-circle';
  @Input() size = 18;
}
