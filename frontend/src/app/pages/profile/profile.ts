import { HttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-profile-page',
  standalone: true,
  imports: [NgIf],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class ProfilePage {
  isSaving = false;
  saveMessage = '';
  saveError = '';
  lastSavedId?: number;

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  saveProfile(event: Event) {
    event.preventDefault();
    if (this.isSaving) {
      return;
    }

    const form = event.target as HTMLFormElement | null;
    if (!form) {
      return;
    }

    this.isSaving = true;
    this.saveMessage = 'Saving profile...';
    this.saveError = '';
    this.lastSavedId = undefined;

    const rawData = new FormData(form);
    const payload = {
      firstName: rawData.get('firstName')?.toString() ?? '',
      lastName: rawData.get('lastName')?.toString() ?? '',
      gender: rawData.get('gender')?.toString() ?? '',
      streetAddress: rawData.get('streetAddress')?.toString() ?? '',
      city: rawData.get('city')?.toString() ?? '',
      state: rawData.get('state')?.toString() ?? '',
      country: rawData.get('country')?.toString() ?? '',
      race: rawData.get('race')?.toString() ?? '',
      disabled: rawData.get('disabled')?.toString() ?? '',
      protectedVeteran: rawData.get('protectedVeteran')?.toString() ?? ''
    };

    const formData = new FormData();
    formData.append('profile', new Blob([JSON.stringify(payload)], { type: 'application/json' }));

    const resume = rawData.get('resume');
    if (resume instanceof File && resume.size > 0) {
      formData.append('resume', resume);
    }

    // Beginner note: withCredentials keeps the login session active.
    this.http.post<{ id: number; created: boolean; message: string }>(
      'http://localhost:8080/api/profiles',
      formData,
      { withCredentials: true }
    ).subscribe({
      next: (response) => {
        this.lastSavedId = response?.id;
        this.saveMessage = response?.message || 'Profile saved to the database.';
        this.isSaving = false;
        if (this.lastSavedId) {
          this.router.navigate(['/profile', this.lastSavedId]);
        }
      },
      error: (error) => {
        // Beginner note: 409 means a profile already exists for this user.
        if (error?.status === 409 && error?.error?.id) {
          this.router.navigate(['/profile', error.error.id]);
        } else if (error?.status === 401) {
          this.saveError = 'Please log in before creating a profile.';
        } else {
          this.saveError = 'Unable to save the profile. Please try again.';
        }
        this.isSaving = false;
      }
    });
  }
}
