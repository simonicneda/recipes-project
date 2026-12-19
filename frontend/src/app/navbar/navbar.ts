import { Component, signal, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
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
  private readonly authService = inject(AuthService);
  readonly session = this.authService.session;
  private readonly router = inject(Router);

  logout(): void {
    this.authService.logout();
    this.menuOpen.set(false);
    this.router.navigate(['/login']);
  }

  toggleMenu(): void {
    this.menuOpen.update(value => !value);
  }
}