import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  // Beginner note: these control the links in the top header.
  isLoggedIn = false;

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  ngOnInit() {
    // Beginner note: refresh session info on every page change.
    this.refreshSession();
    this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        this.refreshSession();
      }
    });
  }

  refreshSession() {
    // Beginner note: withCredentials sends cookies so the backend session is preserved.
    this.http.get<{ authenticated: boolean; profileId?: number }>(
      'http://localhost:8080/api/auth/me',
      { withCredentials: true }
    ).subscribe({
      next: (response) => {
        this.isLoggedIn = response.authenticated;
      },
      error: () => {
        this.isLoggedIn = false;
      }
    });
  }

  goToProfile() {
    // Beginner note: always ask the backend for the latest profile before routing.
    this.http.get<{ authenticated: boolean; profileId?: number }>(
      'http://localhost:8080/api/auth/me',
      { withCredentials: true }
    ).subscribe({
      next: (response) => {
        if (!response.authenticated) {
          this.router.navigate(['/']);
          return;
        }
        if (response.profileId) {
          this.router.navigate(['/profile', response.profileId]);
        } else {
          this.router.navigate(['/profile']);
        }
      },
      error: () => {
        this.router.navigate(['/']);
      }
    });
  }

  logout() {
    // Beginner note: logging out clears the backend session.
    this.http.post(
      'http://localhost:8080/api/auth/logout',
      {},
      { withCredentials: true }
    ).subscribe({
      next: () => {
        this.isLoggedIn = false;
        this.router.navigate(['/']);
      },
      error: () => {
        this.isLoggedIn = false;
        this.router.navigate(['/']);
      }
    });
  }
}
