import { HttpClient } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NgIf } from '@angular/common';

type ProfileDetail = {
  id: number;
  firstName: string;
  lastName: string;
  gender: string;
  streetAddress: string;
  city: string;
  state: string;
  country: string;
  race: string;
  disabledStatus: string;
  protectedVeteranStatus: string;
  resumeFileName?: string | null;
  resumeContentType?: string | null;
  resumeUrl?: string | null;
};

@Component({
  selector: 'app-profile-detail-page',
  standalone: true,
  imports: [NgIf, RouterLink],
  templateUrl: './profile-detail.html',
  styleUrl: './profile-detail.css'
})
export class ProfileDetailPage implements OnInit {
  profile?: ProfileDetail;
  isLoading = true;
  loadError = '';

  constructor(
    private readonly http: HttpClient,
    private readonly route: ActivatedRoute,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!id) {
      this.loadError = 'Missing profile id.';
      this.isLoading = false;
      return;
    }

    // Beginner note: withCredentials keeps the login session active.
    this.http.get<ProfileDetail>(`http://localhost:8080/api/profiles/${id}`, {
      withCredentials: true
    }).subscribe({
      next: (profile) => {
        this.profile = profile;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        // Beginner note: 401/403 usually means the user is not logged in.
        this.loadError = 'Unable to load the saved profile. Please log in again.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
