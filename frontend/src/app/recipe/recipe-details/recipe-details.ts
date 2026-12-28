import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { IngredientType } from '../../ingredient/ingredient.model';
import { roundQuantity, unitLabel } from '../../ingredient/measurement-unit';
import { Recipe, RecipeDetails } from '../recipe.model';
import { RecipeService } from '../recipes.service';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { AuthService } from '../../auth/auth.service';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { PREPARATION_TYPES, PreparationType } from '../preparation-step';
import { FavoriteService } from '../favorite.service';

@Component({
    selector: 'app-recipe-details',
    imports: [DecimalPipe, RouterLink, ConfirmDialog],
    templateUrl: './recipe-details.html',
    styleUrl: './recipe-details.css',
})
export class RecipeDetailsPage implements OnInit {
    private readonly route = inject(ActivatedRoute);
    private readonly favoriteService = inject(FavoriteService);
    private readonly recipeService = inject(RecipeService);
    private readonly authService = inject(AuthService);
    private readonly router = inject(Router);
    protected readonly recipe = signal<RecipeDetails | null>(null);
    protected readonly errorMessage = signal('');
    protected readonly showDeleteDialog = signal(false);
    protected readonly favorite = signal<boolean | null>(null);
    protected readonly favoriteError = signal('');
    protected readonly modifications = signal<Recipe[]>([]);
    protected readonly modificationsTotal = signal(0);
    private modificationsPage = 0;
    protected readonly isLoggedIn = computed(() => this.authService.session() !== null);
    protected readonly originText = computed(() => {
        const origin = this.recipe()?.origin;
        return origin ? [origin.country, origin.region, origin.city].filter(Boolean).join(', ') : '';
    });
    // dugme za izmenu vidi samo autor recepta
    protected readonly isAuthor = computed(
        () => this.recipe()?.authorId === this.authService.session()?.id,
    );
    // broj osoba koji korisnik izabere, original se ne menja
    protected readonly servings = signal(1);
    protected readonly minServings = 1;
    protected readonly maxServings = 50;
    protected readonly unitLabel = unitLabel;
    protected readonly BRANDED = IngredientType.BRANDED;

    ngOnInit(): void {
        this.route.paramMap.subscribe((params) => this.loadRecipe(Number(params.get('id'))));
    }
    // poziva se tek kad korisnik potvrdi u prozoru
    protected deleteRecipe(recipe: RecipeDetails): void {
        this.showDeleteDialog.set(false);

        this.recipeService.deleteRecipe(recipe.id).subscribe({
            // na profilu se lista ponovo učitava, pa obrisanog recepta više nema
            next: () => this.router.navigate(['/profile']),
            error: () => this.errorMessage.set('Recept nije obrisan. Pokušaj ponovo.'),
        });
    }


    protected toggleFavorite(recipe: RecipeDetails): void {
        const wasFavorite = this.favorite() === true;
        this.favorite.set(!wasFavorite);
        this.favoriteError.set('');

        const request = wasFavorite
            ? this.favoriteService.removeFavorite(recipe.id)
            : this.favoriteService.addFavorite(recipe.id);

        request.subscribe({
            error: () => {
                this.favorite.set(wasFavorite);
                this.favoriteError.set('Omiljeni nisu sačuvani. Pokušaj ponovo.');
            },
        });
    }

    protected changeServings(change: number): void {
        const next = this.servings() + change;
        if (next >= this.minServings && next <= this.maxServings) {
            this.servings.set(next);
        }
    }

    protected resetServings(recipe: RecipeDetails): void {
        this.servings.set(recipe.servings);
    }

    // nova količina se računa iz originalne i zaokružuje prema jedinici
    protected scaledQuantity(quantity: number, unit: string | null, recipe: RecipeDetails): number {
        if (this.servings() === recipe.servings) {
            return quantity;
        }
        return roundQuantity((quantity * this.servings()) / recipe.servings, unit);
    }

    protected typeLabel(value: PreparationType): string {
        return PREPARATION_TYPES.find((type) => type.value === value)?.label ?? value;
    }
    protected imageUrl(path: string): string {
        return this.recipeService.imageUrl(path);
    }
    protected showMoreModifications(recipeId: number): void {
        this.loadModifications(recipeId, this.modificationsPage + 1);
    }

    private loadModifications(recipeId: number, page: number = 0): void {
        this.recipeService.getModifications(recipeId, page).subscribe({
            next: (result) => {
                this.modificationsPage = page;
                this.modificationsTotal.set(result.totalElements);
                // sledeća strana se dodaje na već prikazane
                this.modifications.update((list) => (page === 0 ? result.content : [...list, ...result.content]));
            },
            error: () => this.modifications.set([]),
        });
    }

    private loadRecipe(id: number): void {
        this.recipe.set(null);
        this.errorMessage.set('');
        this.favorite.set(null);
        this.favoriteError.set('');
        this.modifications.set([]);
        this.modificationsTotal.set(0);

        this.recipeService.getRecipe(id).subscribe({
            next: (recipe) => {
                this.recipe.set(recipe);
                this.servings.set(recipe.servings);
                this.loadFavorite(recipe.id);
                this.loadModifications(recipe.id);
            },
            error: (error: HttpErrorResponse) =>
                this.errorMessage.set(
                    error.status === 404
                        ? 'Recept ne postoji.'
                        : 'Recept nije moguće učitati. Pokušaj ponovo.',
                ),
        });
    }

    private loadFavorite(recipeId: number): void {
        if (!this.isLoggedIn()) {
            return;
        }
        this.favoriteService.isFavorite(recipeId).subscribe({
            next: (status) => this.favorite.set(status.favorite),
        });
    }
}