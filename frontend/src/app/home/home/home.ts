import { Component, computed, inject, signal } from '@angular/core';
import { RecipeService } from '../../recipe/recipes.service';
import { PageResponse, Recipe } from '../../recipe/recipe.model';
import { DecimalPipe } from '@angular/common';
import { IngredientService } from '../../ingredient/ingredient.service';
import { RecipeAvailability } from '../../ingredient/ingredient-search-filter';

@Component({
  selector: 'app-home',
  imports: [DecimalPipe],
  standalone: true,
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private recipeService = inject(RecipeService);
  private ingredientService = inject(IngredientService)

  protected readonly popularRecipes = signal<Recipe[]>([]);
  protected readonly latestRecipes = signal<Recipe[]>([]);
  protected readonly ingredientRecipes = signal<Recipe[]>([]);

  protected readonly selected = signal<'popular' | 'latest' | 'by_ingredients'>('popular');

  protected readonly isLoading = signal(true);
  protected readonly errorMessage = signal('');

  protected readonly search = signal('');
  protected readonly searchResults = signal<Recipe[]>([]);
  protected readonly isSearchActive = signal(false);

  protected readonly currentPage = signal(0);
  protected readonly pageSize = signal(10);
  protected readonly totalPages = signal(0);

  protected readonly showReportDialog = signal(false);
  protected readonly selectedContentType=signal("RECIPE");
  protected readonly selectedRecipe=signal<Recipe|null>(null);


  private mockAvailableIngredientIds: number[] = [1, 2, 3];

  constructor() {
    this.loadRecipes();
  }

  protected imageUrl(path: string): string {
    return this.recipeService.imageUrl(path);
  }

  protected loadRecipes(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');

    if (this.selected() === 'popular') {
      this.recipeService.getPopularRecipes(this.currentPage(), this.pageSize())
        .subscribe({
          next: (response: PageResponse<Recipe>) => {
            this.popularRecipes.set(response.content);
            this.updatePagination(response);
            this.isLoading.set(false);
          }, error: () => this.handleError()
        });

    } else if (this.selected() === 'latest') {
      this.recipeService.getLatestRecipes(this.currentPage(), this.pageSize()).subscribe({
        next: (response: PageResponse<Recipe>) => {
          this.latestRecipes.set(response.content);
          this.updatePagination(response);
          this.isLoading.set(false);
        }, error: () => this.handleError()
      });
    }

    else {
      this.loadRecipesByIngredients();
    }
  }

  protected loadRecipesByIngredients(): void {
    this.isLoading.set(true);
    this.recipeService.searchByAvailableIngredients(this.mockAvailableIngredientIds, this.currentPage(), this.pageSize()).subscribe({
      next: (response: PageResponse<Recipe>) => {
        this.ingredientRecipes.set(response.content);
        this.updatePagination(response);
        this.isLoading.set(false);
      }, error: () => this.handleError()
    });
  }

  protected onSearch(): void {
    this.currentPage.set(0);

    if (this.search().trim() === '') {
      this.isSearchActive.set(false);
      this.loadRecipes();

    } else {
      this.isSearchActive.set(true);
      this.loadSearchResults();
    }
  }

  private loadSearchResults(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');

    this.recipeService.searchByName(this.search(), this.currentPage(), this.pageSize()).subscribe({
      next: (response: PageResponse<Recipe>) => {
        this.searchResults.set(response.content);
        this.updatePagination(response);
        this.isLoading.set(false);
      },
      error: () => this.handleError()
    });
  }

  private updatePagination(response: PageResponse<Recipe>): void {
    this.totalPages.set(response.totalPages);
  }
  private handleError(): void {
    this.errorMessage.set('Greska pri ucitavanju recepata.');
    this.isLoading.set(false);
  }

  protected onRecipeSortChange(value: string): void {
    this.selected.set(value as 'popular' | 'latest' | 'by_ingredients');
    this.search.set('');
    this.isSearchActive.set(false);
    this.currentPage.set(0);
    this.loadRecipes();
  }

  protected previousPage(): void {
    if (this.currentPage() > 0) {
      this.currentPage.update(page => page - 1);
      this.loadCurrentResults();
    }
  }
  protected nextPage(): void {
    if (this.currentPage() < this.totalPages() - 1) {
      this.currentPage.update(page => page + 1);
      this.loadCurrentResults();
    }
  }

  private loadCurrentResults(): void {
    if (this.isSearchActive()) {
      this.loadSearchResults();
    } else {
      this.loadRecipes();
    }
  }

  protected readonly displayedRecipes = computed(() => {
    if (this.isSearchActive()) return this.searchResults();
    switch (this.selected()) {
      case 'popular': return this.popularRecipes();
      case 'latest': return this.latestRecipes();
      default: return this.ingredientRecipes();
    }
  });

  protected readonly sectionLabel = computed(() => {
    if (this.isSearchActive()) return 'PRETRAGA';
    switch (this.selected()) {
      case 'popular': return 'NAJPOPULARNIJE';
      case 'latest': return 'NOVO';
      default: return 'SASTOJCI';
    }
  });

  protected readonly sectionTitle = computed(() => {
    if (this.isSearchActive()) return `Rezultati za "${this.search()}"`;
    switch (this.selected()) {
      case 'popular': return 'Popularni recepti';
      case 'latest': return 'Najnoviji recepti';
      default: return 'Recepti od tvojih sastojaka';
    }
  });

  openReportDialog(recipe:Recipe):void{
    this.selectedRecipe.set(recipe);
    this.selectedContentType.set("RECIPE");
    this.showReportDialog.set(true);
  }
  closeReportDialog():void{
    this.selectedRecipe.set(null);
    this.showReportDialog.set(false);
  }

}
