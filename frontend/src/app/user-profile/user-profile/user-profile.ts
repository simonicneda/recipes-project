import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { User } from '../user.model';
import { UserProfileService } from '../user.profile.service';
import { RecipeSummary } from '../recipe-summary.model';
import { DecimalPipe } from '@angular/common';
import { Paginator } from '../../shared/paginator/paginator';
@Component({
  selector: 'app-user-profile',
  standalone: true,
  imports: [RouterLink, DecimalPipe, Paginator],
  styleUrl: './user-profile.css',
  templateUrl: './user-profile.html',
})
export class UserProfile implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly profileService = inject(UserProfileService);

  protected readonly user = signal<User | null>(null);
  protected readonly isOwnProfile = signal(true);
  protected readonly notFound = signal(false);
  protected readonly recipes = signal<RecipeSummary[]>([]);
  protected readonly page = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly tab = signal<'recipes' | 'favorites'>('recipes');
  private profileId = 0;
  private readonly PAGE_SIZE = 3;

  protected imageUrl(path: string): string {
    return this.profileService.imageUrl(path);
  }
  private loadRecipes(): void {
    const request$ = this.tab() === 'favorites'
      ? this.profileService.getMyFavorites(this.page(), this.PAGE_SIZE)
      : this.profileService.getRecipesByUser(this.profileId, this.page(), this.PAGE_SIZE);

    request$.subscribe({
      next: response => {
        this.recipes.set(response.content);
        this.totalPages.set(response.totalPages);
      },
      error: () => {
        this.recipes.set([]);
        this.totalPages.set(0);
      },
    });
  }

  protected showTab(tab: 'recipes' | 'favorites'): void {
    if (this.tab() === tab) {
      return;
    }
    this.tab.set(tab);
    this.page.set(0);
    this.loadRecipes();
  }

  protected changePage(page: number): void {
    this.page.set(page);
    this.loadRecipes();
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      const requestedId = id ? Number(id) : this.profileService.myId;
      const isOwn = requestedId === this.profileService.myId;

      this.isOwnProfile.set(isOwn);
      this.notFound.set(false);
      this.profileId = requestedId;
      this.tab.set('recipes');
      this.page.set(0);
      this.loadRecipes();

      const request$ = isOwn
        ? this.profileService.loadMyProfile()
        : this.profileService.getProfileById(requestedId);

      request$.subscribe({
        next: user => this.user.set(user),
        error: () => {
          this.user.set(null);
          this.notFound.set(true);
        },
      });
    });
  }
}