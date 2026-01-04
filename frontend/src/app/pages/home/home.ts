import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [NgIf],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomePage implements OnInit {
  // Beginner note: we show these actions on the page itself.
  isLoggedIn = false;

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  ngOnInit() {
    // Beginner note: check who is logged in so the Profile button goes to the right place.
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
    // Beginner note: logging out clears the backend session and sends us to login.
    this.http.post('http://localhost:8080/api/auth/logout', {}, { withCredentials: true }).subscribe({
      next: () => {
        this.router.navigate(['/']);
      },
      error: () => {
        this.router.navigate(['/']);
      }
    });
  }
}
