import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './app.html',
  styleUrls: ['./app.scss']
})
export class App {
  title = 'ecommerce-app';
  currentYear = new Date().getFullYear();

  get isAdmin(): boolean {
    return this.authService.getCurrentUser()?.roles?.includes('ROLE_ADMIN') ?? false;
  }

  constructor(
    public authService: AuthService,
    private router: Router
  ) {}

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/products']);
  }
}
