import { Component, computed, effect, inject, signal } from '@angular/core';
import { RecipeService } from '../../recipe/recipes.service';
import { PageResponse, Recipe } from '../../recipe/recipe.model';
import { DecimalPipe } from '@angular/common';
import { IngredientService } from '../../ingredient/ingredient.service';
import { RecipeAvailability } from '../../ingredient/ingredient-search-filter';
import { ReportService } from '../../report/report.service';
import { CreateReportDTO } from '../../report/report.model';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../auth/auth.service';
import { RouterLink } from '@angular/router';
import { RecipeTypeService } from '../../recipe/recipe-type.service';
import { RecipeType } from '../../recipe/recipe-type.model';
import { Ingredient } from '../../ingredient/ingredient.model';
import { UserIngredientService } from '../../ingredient/user-ingredient.service';

@Component({
  selector: 'app-home',
  imports: [DecimalPipe, RouterLink],
  standalone: true,
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private recipeService = inject(RecipeService);
  private ingredientService = inject(IngredientService);
  private reportService = inject(ReportService);
  private authService = inject(AuthService);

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
  protected readonly pageSize = signal(8);
  protected readonly totalPages = signal(0);

  protected readonly showReportDialog = signal(false);
  protected readonly selectedContentType = signal("RECIPE");
  protected readonly selectedRecipe = signal<Recipe | null>(null);

  protected readonly reportReason = signal('');
  protected readonly reportPending = signal(false);
  protected readonly reportError = signal('');
  protected readonly reportSuccess = signal(false);

  private recipeTypeService = inject(RecipeTypeService);

  protected readonly mealTypes = signal<RecipeType[]>([]);
  protected readonly dishTypes = signal<RecipeType[]>([]);
  protected readonly dietTypes = signal<RecipeType[]>([]);

  protected readonly selectedMealTypeId = signal<number | null>(null);
  protected readonly selectedDishTypeId = signal<number | null>(null);
  protected readonly selectedDietTypeId = signal<number | null>(null);

  private allergensResource = this.ingredientService.getAllergens();
  protected readonly allergens = computed(
    () => this.allergensResource.value() ?? []
  );
  protected readonly selectedAllergenIds = signal<number[]>([]);

  protected readonly minPreparationTime = signal<number | null>(null);
  protected readonly maxPreparationTime = signal<number | null>(null);

  protected readonly minTimeUnit = signal<'MINUTES' | 'HOURS'>('MINUTES');
  protected readonly maxTimeUnit = signal<'MINUTES' | 'HOURS'>('MINUTES');
  protected readonly timeError = signal<string | null>(null);

  protected readonly ingredientSearch = signal('');
  private ingredientsResource =this.ingredientService.searchIngredients(this.ingredientSearch);

  protected readonly availableIngredients = computed(
    () => this.ingredientsResource.value() ?? []
  );
  protected readonly selectedIngredients =signal<Pick<Ingredient, 'id' | 'name'>[]>([]);
  protected readonly maxMissingIngredients = signal(0);
  protected readonly ingredientError = signal('');

  private userIngredientService = inject(UserIngredientService);

  protected readonly ingredientSelectionMode = signal<'MANUAL' | 'EVIDENCE'>('MANUAL');
  protected readonly isLoadingUserIngredients = signal(false);
  protected readonly userIngredientError = signal('');

  private mockAvailableIngredientIds: number[] = [1, 2, 3];

  constructor() {
    this.loadRecipeTypes();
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
    this.applyFilters();
  }

  private loadSearchResults(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');

    this.recipeService.searchRecipes(this.search(),this.currentPage(),this.pageSize(),this.selectedIngredients().map(ingredient => ingredient.id),
      this.selectedMealTypeId() ?? undefined,this.selectedDishTypeId() ?? undefined, this.selectedDietTypeId() ?? undefined, this.selectedAllergenIds(),
      this.convertToMinutes(this.minPreparationTime(), this.minTimeUnit()),this.convertToMinutes(this.maxPreparationTime(), this.maxTimeUnit()),
      this.maxMissingIngredients())
      .subscribe({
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
    this.selectedMealTypeId.set(null);
    this.selectedDishTypeId.set(null);
    this.selectedDietTypeId.set(null);
    this.selectedAllergenIds.set([]);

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
    if (this.isSearchActive()) return 'Rezultati za ' + this.search();
    switch (this.selected()) {
      case 'popular': return 'Popularni recepti';
      case 'latest': return 'Najnoviji recepti';
      default: return 'Recepti od tvojih sastojaka';
    }
  });

  openReportDialog(recipe: Recipe): void {
    this.selectedRecipe.set(recipe);
    this.selectedContentType.set("RECIPE");
    this.showReportDialog.set(true);
    this.reportReason.set('');
    this.reportError.set('');
    this.reportSuccess.set(false);
  }
  closeReportDialog(): void {
    this.selectedRecipe.set(null);
    this.showReportDialog.set(false);
    this.reportReason.set('');
    this.reportError.set('');
    this.reportSuccess.set(false);
  }

  protected submitReport(): void {
    if (!this.reportReason().trim() || !this.selectedRecipe()) {
      return;
    }

    const session = this.authService.session();
    if (!session) {
      this.reportError.set('Morate biti ulogovani.');
      return;
    }

    this.reportPending.set(true);
    this.reportError.set('');
    const contentType = this.selectedContentType() as 'RECIPE' | 'PHOTO' | 'COMMENT';

    const dto: CreateReportDTO = {
      reason: this.reportReason(),
      reporterId: session.id,
      contentType: contentType,
      contentId: this.selectedRecipe()!.id,
      photoType: contentType === 'PHOTO' ? 'MAIN' : null
    };

    this.reportService.createReport(dto).subscribe({
      next: () => {
        this.reportSuccess.set(true);
        this.reportPending.set(false);
      },

      error: (err: HttpErrorResponse) => {
        this.reportError.set(typeof err.error === 'string'
          ? err.error : 'Greska prilikom slanja prijave.');
        this.reportPending.set(false);
      }
    });
  }

  private loadRecipeTypes(): void {
    const typesResource = this.recipeTypeService.getRecipeTypes();

    effect(() => {
      const types = typesResource.value();

      if (types) {
        this.mealTypes.set(types.filter(type => type.category === 'MEAL'));
        this.dishTypes.set(types.filter(type => type.category === 'DISH'));
        this.dietTypes.set(types.filter(type => type.category === 'DIET'));
      }
    });
  }

  protected applyFilters(): void {
    if (!this.validatePreparationTime()) {
      return;
    }
    this.currentPage.set(0);
    this.isSearchActive.set(true);
    this.loadSearchResults();
  }
  protected clearFilters(): void {
    this.search.set('');

    this.selectedMealTypeId.set(null);
    this.selectedDishTypeId.set(null);
    this.selectedDietTypeId.set(null);

    this.selectedAllergenIds.set([]);
    this.selectedIngredients.set([]);
    this.ingredientSearch.set('');

    this.minPreparationTime.set(null);
    this.maxPreparationTime.set(null);
    this.minTimeUnit.set('MINUTES');
    this.maxTimeUnit.set('MINUTES');
    this.timeError.set(null);

    this.maxMissingIngredients.set(0);

    this.currentPage.set(0);
    this.isSearchActive.set(true);

    this.ingredientSelectionMode.set('MANUAL');
    this.userIngredientError.set('');

    this.applyFilters();
  }

  protected toggleAllergen(allergenId: number, checked: boolean): void {
    this.selectedAllergenIds.update(ids =>
      checked ? [...ids, allergenId] : ids.filter(id => id !== allergenId)
    );
  }
  protected clearAllergens(): void {
    this.selectedAllergenIds.set([]);
  }

  private convertToMinutes(value: number | null,unit: 'MINUTES' | 'HOURS'): number | undefined {
    if (value === null) {
      return undefined;
    }
    return unit === 'HOURS' ? value * 60 : value;
  }

  private validatePreparationTime(): boolean {
    const min = this.convertToMinutes(this.minPreparationTime(),this.minTimeUnit());
    const max = this.convertToMinutes(this.maxPreparationTime(),this.maxTimeUnit());

    if (min !== undefined && min < 0 || max !== undefined && max < 0) {
      this.timeError.set('Vreme ne moze biti negativno.');
      return false;
    }

    if (min !== undefined && max !== undefined && min > max) {
      this.timeError.set('Minimalno vreme ne moze biti vece od maksimalnog.');
      return false;
    }

    this.timeError.set(null);
    return true;
  }

  protected toggleIngredient(ingredient: Pick<Ingredient, 'id' | 'name'>): void {
    this.selectedIngredients.update(selected => {
      if (selected.some(item => item.id === ingredient.id)) {
        return selected.filter(item => item.id !== ingredient.id);
      }

      return [...selected, ingredient];
    });
  }

  protected removeIngredient(ingredientId: number): void {
    this.selectedIngredients.update(selected =>
      selected.filter(item => item.id !== ingredientId)
    );
  }

  protected selectManualMode(): void {
    this.ingredientSelectionMode.set('MANUAL');
    this.selectedIngredients.set([]);
    this.userIngredientError.set('');
    this.ingredientSearch.set('');
  }

  protected selectEvidenceMode(): void {
    this.ingredientSelectionMode.set('EVIDENCE');
    this.selectedIngredients.set([]);
    this.ingredientSearch.set('');
    this.loadUserIngredients();
  }

  private loadUserIngredients(): void {
    const session = this.authService.session();
    if (!session) {
      this.userIngredientError.set('Morate biti ulogovani.');
      return;
    }

    this.isLoadingUserIngredients.set(true);
    this.userIngredientError.set('');

    this.userIngredientService.getUserIngredients(session.id).subscribe({
      next: (ingredients) => {
        this.selectedIngredients.set(
          ingredients.map(ingredient => ({
            id: ingredient.ingredientId,
            name: ingredient.name
          }))
        );

        this.isLoadingUserIngredients.set(false);
      },
      error: (error) => {
        this.selectedIngredients.set([]);

        if (error.status === 404) {
          this.userIngredientError.set(
            'Još uvek nemate evidentiranih namirnica.'
          );
        } else {
          this.userIngredientError.set(
            'Greška prilikom učitavanja vaše evidencije.'
          );
        }

        this.isLoadingUserIngredients.set(false);
      }
    });
  }

}
