import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [RouterLink, NgIf],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginPage {
  loginMessage = '';
  loginError = '';
  signupMessage = '';
  signupError = '';
  isLoggingIn = false;
  isSigningUp = false;

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router,
    // Beginner note: ChangeDetectorRef lets us manually tell Angular to refresh the UI
    // if automatic change detection is not running.
    private readonly cdr: ChangeDetectorRef
  ) {}

  submitLogin(event: Event) {
    event.preventDefault();
    if (this.isLoggingIn) {
      return;
    }

    const form = event.target as HTMLFormElement | null;
    if (!form) {
      return;
    }

    const formData = new FormData(form);
    const email = formData.get('loginEmail')?.toString() ?? '';
    const password = formData.get('loginPassword')?.toString() ?? '';

    this.isLoggingIn = true;
    this.loginError = '';
    this.loginMessage = 'Logging in...';

    // Beginner note: we call the backend login API and show a message based on the response.
    // Beginner note: withCredentials sends cookies so the backend session is preserved.
    this.http.post<{ success: boolean; message: string; profileId?: number }>(
      'http://localhost:8080/api/auth/login',
      { email, password },
      { withCredentials: true }
    ).subscribe({
      next: (response) => {
        this.isLoggingIn = false;
        // Beginner note: some APIs return 200 with success=false, so we handle that here.
        if (response.success) {
          this.loginMessage = response.message || 'Login successful.';
          this.loginError = '';
          // Beginner note: if the user already has a profile, go directly to it.
          // Beginner note: after login, send the user to the home page.
          this.router.navigate(['/home']);
        } else {
          this.loginMessage = '';
          this.loginError = response.message || 'Invalid email or password.';
        }
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.loginMessage = '';
        // Beginner note: 401 means the credentials are invalid.
        if (error?.status === 401) {
          this.loginError = 'Invalid email or password.';
        } else {
          this.loginError = error?.error?.message || 'Login failed. Please try again.';
        }
        this.isLoggingIn = false;
        this.cdr.detectChanges();
      }
    });
  }

  submitSignup(event: Event) {
    event.preventDefault();
    if (this.isSigningUp) {
      return;
    }

    const form = event.target as HTMLFormElement | null;
    if (!form) {
      return;
    }

    const formData = new FormData(form);
    const email = formData.get('signupEmail')?.toString() ?? '';
    const password = formData.get('signupPassword')?.toString() ?? '';
    const confirm = formData.get('signupConfirm')?.toString() ?? '';

    if (password !== confirm) {
      this.signupMessage = '';
      this.signupError = 'Passwords do not match.';
      return;
    }

    this.isSigningUp = true;
    this.signupError = '';
    this.signupMessage = 'Creating account...';

    // Beginner note: withCredentials sends cookies so the backend session is preserved.
    this.http.post<{ success: boolean; message: string; profileId?: number }>(
      'http://localhost:8080/api/auth/signup',
      { email, password },
      { withCredentials: true }
    ).subscribe({
      next: (response) => {
        this.signupMessage = response.message || 'Signup successful.';
        this.isSigningUp = false;
        if (response.success) {
          // Beginner note: new users should create a profile first.
          if (response.profileId) {
            this.router.navigate(['/profile', response.profileId]);
          } else {
            this.router.navigate(['/profile']);
          }
        } else {
          this.signupMessage = '';
          this.signupError = response.message || 'Signup failed. Please try again.';
        }
      },
      error: (error) => {
        this.signupMessage = '';
        this.signupError = error?.error?.message || 'Signup failed. Please try again.';
        this.isSigningUp = false;
      }
    });
  }
}
