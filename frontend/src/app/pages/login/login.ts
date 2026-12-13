import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { messageErreur } from '../../core/utils';
import { NotificationService } from '../../shared/notification/notification.service';
import { Toast } from '../../shared/notification/toast';

@Component({
  selector: 'app-login',
  imports: [FormsModule, Toast],
  templateUrl: './login.html',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  protected username = '';
  protected password = '';
  protected readonly chargement = signal(false);

  constructor() {
    if (this.auth.connecte()) {
      this.router.navigateByUrl(this.auth.pageAccueil());
    }
  }

  protected seConnecter(): void {
    this.chargement.set(true);
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigateByUrl(this.auth.pageAccueil()),
      error: (e) => {
        this.notify.erreur(e.status === 401 ? 'Identifiants incorrects' : messageErreur(e));
        this.chargement.set(false);
      },
    });
  }
}
