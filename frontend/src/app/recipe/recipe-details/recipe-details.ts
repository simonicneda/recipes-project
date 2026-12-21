import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { IngredientType } from '../../ingredient/ingredient.model';
import { unitLabel } from '../../ingredient/measurement-unit';
import { RecipeDetails } from '../recipe.model';
import { RecipeService } from '../recipes.service';

@Component({
    selector: 'app-recipe-details',
    imports: [DecimalPipe, RouterLink],
    templateUrl: './recipe-details.html',
    styleUrl: './recipe-details.css',
})
export class RecipeDetailsPage implements OnInit {
    private readonly route = inject(ActivatedRoute);
    private readonly recipeService = inject(RecipeService);

    protected readonly recipe = signal<RecipeDetails | null>(null);
    protected readonly errorMessage = signal('');

    // koristi ih HTML
    protected readonly unitLabel = unitLabel;
    protected readonly BRANDED = IngredientType.BRANDED;

    ngOnInit(): void {
        this.route.paramMap.subscribe((params) => this.loadRecipe(Number(params.get('id'))));
    }

    protected imageUrl(path: string): string {
        return this.recipeService.imageUrl(path);
    }

    private loadRecipe(id: number): void {
        this.recipe.set(null);
        this.errorMessage.set('');

        this.recipeService.getRecipe(id).subscribe({
            next: (recipe) => this.recipe.set(recipe),
            error: (error: HttpErrorResponse) =>
                this.errorMessage.set(
                    error.status === 404
                        ? 'Recept ne postoji.'
                        : 'Recept nije moguće učitati. Pokušaj ponovo.',
                ),
        });
    }
}