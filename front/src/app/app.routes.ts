import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/home/home.component').then((m) => m.HomeComponent),
  },
  {
    path: 'topics',
    loadComponent: () => import('./pages/topics/topics.component').then((m) => m.TopicsComponent),
  },
];
