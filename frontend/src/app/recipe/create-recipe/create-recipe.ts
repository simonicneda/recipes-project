import { Component, computed, inject, OnDestroy, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormField, form, min, pattern, required, validate } from '@angular/forms/signals';
import { RecipeTypeService } from '../recipe-type.service';
import { RecipeTypeCategory } from '../recipe-type.model';
import { RecipeService } from '../recipes.service';
import { RecipeIngredient } from '../../ingredient/recipe-ingredient';
import { IngredientPicker } from '../../shared/ingredient-picker/ingredient-picker';
import { IngredientService } from '../../ingredient/ingredient.service';

const PHOTO_MAX_BYTES = 10 * 1024 * 1024;
const PHOTO_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

@Component({
    selector: 'app-create-recipe',
    imports: [FormField, RouterLink, IngredientPicker],
    templateUrl: './create-recipe.html',
    styleUrl: './create-recipe.css',
})
export class CreateRecipe implements OnDestroy {
    private readonly recipeTypeService = inject(RecipeTypeService);
    private readonly recipeService = inject(RecipeService);
    private readonly ingredientService = inject(IngredientService);
    private readonly router = inject(Router);

    private readonly model = signal({
        name: '',
        mealTypeId: '',
        dishTypeId: '',
        dietTypeId: '',
        servings: 1,
        preparationTime: 30,
    });

    protected readonly form = form(this.model, (path) => {
        required(path.name, { message: 'Naziv je obavezan.' });
        pattern(path.name, /\S/, { message: 'Naziv ne može biti prazan.' });
        required(path.mealTypeId, { message: 'Tip obroka je obavezan.' });
        required(path.dishTypeId, { message: 'Tip jela je obavezan.' });
        required(path.dietTypeId, { message: 'Tip ishrane je obavezan.' });

        required(path.servings, { message: 'Broj porcija je obavezan.' });
        min(path.servings, 1, { message: 'Broj porcija mora biti pozitivan.' });
        validate(path.servings, ({ value }) => this.wholeNumber(value()));

        required(path.preparationTime, { message: 'Vreme pripreme je obavezno.' });
        min(path.preparationTime, 1, { message: 'Vreme pripreme mora biti pozitivno.' });
        validate(path.preparationTime, ({ value }) => this.wholeNumber(value()));
    });

    // tipovi iz API-ja
    protected readonly types = this.recipeTypeService.getRecipeTypes();

    protected readonly mealTypes = computed(() => this.typesByCategory('MEAL'));
    protected readonly dishTypes = computed(() => this.typesByCategory('DISH'));
    protected readonly dietTypes = computed(() => this.typesByCategory('DIET'));

    // namirnice
    protected readonly ingredients = signal<RecipeIngredient[]>([]);
    // alergeni se sami preracunaju kad se promeni lista namirnica
    protected readonly allAllergens = this.ingredientService.getAllergens();
    protected readonly allergens = computed(() => {
        const ids = this.ingredients().flatMap((item) => item.ingredient.allergenIds);
        return this.allAllergens.hasValue()
            ? this.allAllergens.value().filter((allergen) => ids.includes(allergen.id))
            : [];
    });

    // glavna fotografija
    protected readonly photo = signal<File | null>(null);
    protected readonly photoPreview = signal<string | null>(null);
    protected readonly photoError = signal<string | null>(null);

    // čuvanje recepta
    protected readonly saving = signal(false);
    protected readonly saveError = signal<string | null>(null);

    protected onPhotoSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];

        if (!file) {
            return;
        }

        this.clearPhoto();

        if (!PHOTO_TYPES.includes(file.type)) {
            this.photoError.set('Neispravan format. Dozvoljeni su JPG, PNG i WEBP.');
            input.value = '';
            return;
        }

        if (file.size > PHOTO_MAX_BYTES) {
            this.photoError.set('Fotografija je prevelika. Najviše je dozvoljeno 10 MB.');
            input.value = '';
            return;
        }

        this.photo.set(file);
        this.photoPreview.set(URL.createObjectURL(file));
    }

    protected submit(event: Event): void {
        event.preventDefault();

        // prikazuje poruke i pored polja koja korisnik nije ni otvorio
        this.form().markAsTouched();

        if (!this.photo() && !this.photoError()) {
            this.photoError.set('Glavna fotografija je obavezna.');
        }

        const photo = this.photo();
        if (!this.form().valid() || !photo || this.saving()) {
            return;
        }

        const values = this.model();
        this.saving.set(true);
        this.saveError.set(null);

        this.recipeService.createRecipe({
            name: values.name.trim(),
            mealTypeId: Number(values.mealTypeId),
            dishTypeId: Number(values.dishTypeId),
            dietTypeId: Number(values.dietTypeId),
            servings: values.servings,
            preparationTime: values.preparationTime,
            // beku treba samo id namirnice, količina i jedinica
            ingredients: this.ingredients().map((item) => ({
                ingredientId: item.ingredient.id,
                quantity: item.quantity,
                unit: item.unit,
            })),
        }, photo).subscribe({
            next: () => this.router.navigate(['/profile']),
            error: () => {
                this.saving.set(false);
                this.saveError.set('Recept nije sačuvan. Proveri podatke i pokušaj ponovo.');
            },
        });
    }

    ngOnDestroy(): void {
        this.clearPhoto();
    }

    private clearPhoto(): void {
        const preview = this.photoPreview();
        if (preview) {
            URL.revokeObjectURL(preview);
        }
        this.photo.set(null);
        this.photoPreview.set(null);
        this.photoError.set(null);
    }

    private wholeNumber(value: number | null) {
        return value === null || Number.isInteger(value)
            ? null
            : { kind: 'wholeNumber', message: 'Unesi ceo broj.' };
    }

    private typesByCategory(category: RecipeTypeCategory) {
        return this.types.hasValue()
            ? this.types.value().filter((type) => type.category === category)
            : [];
    }
}