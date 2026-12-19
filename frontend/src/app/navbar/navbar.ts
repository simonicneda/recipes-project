import { Component, signal, inject, isDevMode } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { DemoRoleService } from '../core/demo-role.service';
import { AuthService } from '../auth/auth.service';
@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink],
  styleUrl: './navbar.css',
  templateUrl: './navbar.html',
})
export class Navbar {
  menuOpen = signal(false);
  readonly role = inject(DemoRoleService).role;
  private readonly authService = inject(AuthService);
  readonly session = this.authService.session;
  readonly demoMode = isDevMode();
  private readonly router = inject(Router);

  switchDemoRole(): void {
    if (!this.demoMode) {
      return;
    }

    if (this.role() === 'admin') {
      this.role.set('user');
      void this.router.navigate(['/']);
    } else {
      this.role.set('admin');
    }
  }

  logout(): void {
    this.authService.logout();
    this.menuOpen.set(false);
    this.router.navigate(['/login']);
  }

  toggleMenu(): void {
    this.menuOpen.update(value => !value);
  }
}
