import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

/** Bloque les pages si l'utilisateur n'est pas connecte. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.connecte() ? true : inject(Router).parseUrl('/login');
};

/**
 * Bloque une page si le role de l'utilisateur n'est pas dans data.roles (ADMIN passe toujours).
 * Redirige vers data.repli si fourni, sinon vers la page d'accueil habituelle du role.
 */
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const roles = (route.data['roles'] as Role[] | undefined) ?? [];
  if (auth.aRole(...roles)) {
    return true;
  }
  const repli = (route.data['repli'] as string | undefined) ?? auth.pageAccueil();
  return inject(Router).parseUrl(repli);
};
