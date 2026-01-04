import { Routes } from '@angular/router';
import { HomePage } from './pages/home/home';
import { LoginPage } from './pages/login/login';
import { ProfilePage } from './pages/profile/profile';
import { ProfileDetailPage } from './pages/profile-detail/profile-detail';

export const routes: Routes = [
  { path: '', component: LoginPage },
  { path: 'home', component: HomePage },
  { path: 'profile', component: ProfilePage },
  { path: 'profile/:id', component: ProfileDetailPage },
  { path: '**', redirectTo: '' }
];
