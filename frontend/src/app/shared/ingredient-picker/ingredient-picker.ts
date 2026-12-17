import { Component, computed, inject, model, signal } from '@angular/core';
import { Ingredient, IngredientType } from '../../ingredient/ingredient.model';
import { IngredientService } from '../../ingredient/ingredient.service';
import { RecipeIngredient } from '../../ingredient/recipe-ingredient';
import { unitLabel, unitsFor } from '../../ingredient/measurement-unit';

@Component({
    selector: 'app-ingredient-picker',
    templateUrl: './ingredient-picker.html',
    styleUrl: './ingredient-picker.css',
})
export class IngredientPicker {
    private readonly ingredientService = inject(IngredientService);

    // izabrani sastojci, vidi ih i roditelj preko [(ingredients)]
    readonly ingredients = model<RecipeIngredient[]>([]);

    protected readonly unitLabel = unitLabel;
    protected readonly units = computed(() => unitsFor(this.selected()?.unit ?? ''));

    // pretraga
    protected readonly search = signal('');
    protected readonly searchResults = this.ingredientService.searchIngredients(this.search);

    // već dodate namirnice se ne nude ponovo
    protected readonly options = computed(() => {
        const addedIds = this.ingredients().map((item) => item.ingredient.id);
        return this.searchResults.hasValue()
            ? this.searchResults.value().filter((item) => !addedIds.includes(item.id))
            : [];
    });

    // namirnica kojoj se unosi količina
    protected readonly selected = signal<Ingredient | null>(null);
    protected readonly quantity = signal<number | null>(null);
    protected readonly unit = signal('');
    protected readonly quantityError = signal(false);

    // brendirane namirnice se prikazuju drugom bojom
    protected isBranded(ingredient: Ingredient): boolean {
        return ingredient.type === IngredientType.BRANDED;
    }

    protected select(ingredient: Ingredient): void {
        this.selected.set(ingredient);
        this.quantity.set(null);
        this.quantityError.set(false);
        this.search.set('');
        this.unit.set(ingredient.unit ?? 'GRAM');
    }

    protected onQuantityInput(input: HTMLInputElement): void {
        const isEmpty = input.value === '' && !input.validity.badInput;
        this.quantity.set(isEmpty ? null : input.valueAsNumber);
        this.quantityError.set(false);
    }

    protected add(event: Event): void {
        event.preventDefault();

        const ingredient = this.selected();
        const quantity = this.quantity();
        if (!ingredient) {
            return;
        }

        // količina može da izostane, ali ako je uneta mora biti pozitivna
        if (quantity !== null && !(quantity >= 0.01)) {
            this.quantityError.set(true);
            return;
        }

        this.ingredients.update((items) => [
            ...items,
            { ingredient, quantity: quantity ?? undefined, unit: this.unit() },
        ]);
        this.selected.set(null);
    }

    protected cancel(): void {
        this.selected.set(null);
    }

    protected remove(id: number): void {
        this.ingredients.update((items) => items.filter((item) => item.ingredient.id !== id));
    }
}