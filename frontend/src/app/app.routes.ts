import { Routes } from '@angular/router';
import { Home } from './home/home/home';
import { adminGuard } from './admin/admin.guard';
import { authGuard } from './auth/auth.guard';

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
    canActivate: [authGuard],
    loadComponent: () =>
      import('./user-profile/user-profile/user-profile').then(m => m.UserProfile),
  },
  {
    path: 'profile/edit',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./user-profile/edit-profile/edit-profile').then(m => m.EditProfile),
  },
  {
    path: 'profile/password',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./auth/change-password/change-password').then(m => m.ChangePassword),
  },
  {
    path: 'profile/:id',
    loadComponent: () =>
      import('./user-profile/user-profile/user-profile').then(m => m.UserProfile),
  },
  {
    path: 'notifications',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./notifications/notifications')
        .then(m => m.Notifications),
  },
  {
    path: 'recipes/new',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./recipe/create-recipe/create-recipe').then(m => m.CreateRecipe),
  },
  {
    path: 'recipes/:id/edit',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./recipe/create-recipe/create-recipe').then(m => m.CreateRecipe),
  },
  {
    path: 'recipes/:id/modify',
    canActivate: [authGuard],
    // ista forma, ali pravi novu verziju tuđeg recepta
    data: { modify: true },
    loadComponent: () =>
      import('./recipe/create-recipe/create-recipe').then(m => m.CreateRecipe),
  },
  {
    path: 'recipes/:id',
    loadComponent: () =>
      import('./recipe/recipe-details/recipe-details').then(m => m.RecipeDetailsPage),
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./auth/login/login').then(m => m.Login),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./auth/register/register').then(m => m.Register),
  },
  {
    path: 'activate',
    loadComponent: () =>
      import('./auth/activate/activate').then(m => m.Activate),
  },
  {
    path: 'forgot-password',
    loadComponent: () =>
      import('./auth/forgot-password/forgot-password').then(m => m.ForgotPassword),
  },
  {
    path: 'reset-password',
    loadComponent: () =>
      import('./auth/reset-password/reset-password').then(m => m.ResetPassword),
  },
  {
    path: 'my-reports',
    canActivate: [authGuard],
    loadComponent: () => import('./my-reports/my-reports').then(m => m.MyReports),
  },
  {
    path: 'user-ingredients',
    canActivate: [authGuard],
    loadComponent: () => import('./user-ingredients/user-ingredients').then(m => m.UserIngredients),
  },
  {
    path: 'category-proposals',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./category-proposals/category-proposal')
        .then(m => m.CategoryProposals),
  },
  {
    path: 'my-reports/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./my-reports/my-reports')
        .then(m => m.MyReports),
  },
  {
    path: 'category-proposals/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./category-proposals/category-proposal')
        .then(m => m.CategoryProposals),
  },
  { path: '**', redirectTo: '' }
];
