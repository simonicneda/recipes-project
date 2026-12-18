import { Routes } from '@angular/router';
import { Home } from './home/home/home';
import { adminGuard } from './admin/admin.guard';

export const routes: Routes = [
  {
    path: 'admin',
    canMatch: [adminGuard],
    loadChildren: () => import('./admin/admin-module').then(module => module.AdminModule),
  },
  {
    path: '',
    component: Home,
    pathMatch: 'full'
  },
  { path: 'home', redirectTo: '', pathMatch: 'full' },
  {
    path: 'profile',
    loadComponent: () =>
      import('./user-profile/user-profile/user-profile').then(m => m.UserProfile),
  },
  {
    path: 'profile/edit',
    loadComponent: () =>
      import('./user-profile/edit-profile/edit-profile').then(m => m.EditProfile),
  },
  {
    path: 'profile/:id',
    loadComponent: () =>
      import('./user-profile/user-profile/user-profile').then(m => m.UserProfile),
  },
  {
    path: 'notifications',
    loadComponent: () =>
      import('./notifications/notifications')
        .then(m => m.Notifications),
  },
  {
    path: 'recipes/new',
    loadComponent: () =>
      import('./recipe/create-recipe/create-recipe').then(m => m.CreateRecipe),
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./auth/login/login').then(m => m.Login),
  },
  { path: '**', redirectTo: '' }
];
