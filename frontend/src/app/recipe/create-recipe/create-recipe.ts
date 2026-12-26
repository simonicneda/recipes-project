import { Component, computed, inject, OnDestroy, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { FormField, form, maxLength, min, pattern, required, validate } from '@angular/forms/signals';
import { RecipeTypeService } from '../recipe-type.service';
import { RecipeTypeCategory } from '../recipe-type.model';
import { RecipeService } from '../recipes.service';
import { RecipeIngredient } from '../../ingredient/recipe-ingredient';
import { IngredientPicker } from '../../shared/ingredient-picker/ingredient-picker';
import { IngredientService } from '../../ingredient/ingredient.service';
import { AuthService } from '../../auth/auth.service';
import { CreateRecipe as CreateRecipeData, Recipe, RecipeDetails } from '../recipe.model';
import { ConfirmDialog } from '../../shared/confirm-dialog/confirm-dialog';
import { StepsEditor } from '../steps-editor/steps-editor';
import { hasErrors, PreparationType, SelectedPhoto, StepForm } from '../preparation-step';
import { checkPhoto } from '../photo-check';

const MAX_ADDITIONAL_PHOTOS = 5;

@Component({
    selector: 'app-create-recipe',
    imports: [FormField, RouterLink, IngredientPicker, ConfirmDialog, StepsEditor],
    templateUrl: './create-recipe.html',
    styleUrl: './create-recipe.css',
})
export class CreateRecipe implements OnDestroy {
    private readonly recipeTypeService = inject(RecipeTypeService);
    private readonly recipeService = inject(RecipeService);
    private readonly ingredientService = inject(IngredientService);
    private readonly router = inject(Router);
    private readonly route = inject(ActivatedRoute);
    private readonly authService = inject(AuthService);

    // /recipes/5/modify pravi novu verziju recepta 5, a /recipes/5/edit menja recept 5
    protected readonly isModify = this.route.snapshot.data['modify'] === true;
    private readonly routeId = Number(this.route.snapshot.paramMap.get('id')) || null;
    // id recepta koji se menja, a kod novog recepta i modifikacije ga nema
    protected readonly recipeId = this.isModify ? null : this.routeId;
    protected readonly originalId = this.isModify ? this.routeId : null;
    // polje za objašnjenje se vidi kod nove verzije i pri izmeni postojeće verzije
    protected readonly isModification = signal(this.isModify);
    protected readonly existingPhoto = signal<string | null>(null);
    protected readonly loadError = signal<string | null>(null);

    private readonly model = signal({
        name: '',
        mealTypeId: '',
        dishTypeId: '',
        dietTypeId: '',
        servings: 1,
        preparationTime: 30,
        // dodatni sadržaj opciono
        videoUrl: '',
        country: '',
        region: '',
        city: '',
        story: '',
        // objašnjenje izmena, samo kod modifikacije
        changes: '',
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

        pattern(path.videoUrl, /^$|^https?:\/\/.+/, { message: 'Link mora početi sa http:// ili https://.' });
        maxLength(path.story, 5000, { message: 'Priča može imati najviše 5000 karaktera.' });
        maxLength(path.changes, 2000, { message: 'Objašnjenje može imati najviše 2000 karaktera.' });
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

    // koraci pripreme
    protected readonly steps = signal<StepForm[]>([]);
    // greške koraka se prikazuju tek posle prvog klika na Sačuvaj
    protected readonly showStepErrors = signal(false);

    // glavna fotografija
    protected readonly photo = signal<File | null>(null);
    protected readonly photoPreview = signal<string | null>(null);
    protected readonly photoError = signal<string | null>(null);

    // dodatne fotografije
    protected readonly additionalPhotos = signal<SelectedPhoto[]>([]);
    protected readonly existingAdditionalPhotos = signal<string[]>([]);
    protected readonly additionalError = signal<string | null>(null);
    protected readonly maxAdditionalPhotos = MAX_ADDITIONAL_PHOTOS;

    // koje polje je trenutno ispod prevučenog fajla, da se oboji
    protected readonly dragTarget = signal<'main' | 'additional' | null>(null);

    // čuvanje recepta
    protected readonly saving = signal(false);
    protected readonly saveError = signal<string | null>(null);
    protected readonly showSaveDialog = signal(false);

    constructor() {
        // forma se popunjava i kod izmene i kod nove verzije recepta
        if (this.routeId) {
            this.loadRecipe(this.routeId);
        }
    }

    protected imageUrl(path: string): string {
        return this.recipeService.imageUrl(path);
    }

    protected onPhotoSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.[0];
        if (file) {
            this.setMainPhoto(file);
        }
        // isti fajl može ponovo da se izabere
        input.value = '';
    }

    protected onAdditionalSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        this.addAdditionalPhotos(Array.from(input.files ?? []));
        input.value = '';
    }

    // bez preventDefault pregledač bi sam otvorio prevučenu sliku
    protected onDragOver(event: DragEvent, target: 'main' | 'additional'): void {
        event.preventDefault();
        this.dragTarget.set(target);
    }

    protected onMainPhotoDrop(event: DragEvent): void {
        event.preventDefault();
        this.dragTarget.set(null);
        const file = event.dataTransfer?.files[0];
        if (file) {
            this.setMainPhoto(file);
        }
    }

    protected onAdditionalDrop(event: DragEvent): void {
        event.preventDefault();
        this.dragTarget.set(null);
        this.addAdditionalPhotos(Array.from(event.dataTransfer?.files ?? []));
    }

    protected removeAdditionalPhoto(index: number): void {
        URL.revokeObjectURL(this.additionalPhotos()[index].preview);
        this.additionalPhotos.update((photos) => photos.filter((_, i) => i !== index));
        this.additionalError.set(null);
    }

    protected submit(event: Event): void {
        event.preventDefault();

        // prikazuje poruke i pored polja koja korisnik nije ni otvorio
        this.form().markAsTouched();
        this.showStepErrors.set(true);

        // pri izmeni i modifikaciji fotografija nije obavezna, ostaje postojeća
        const photoRequired = !this.recipeId && !this.originalId;
        if (photoRequired && !this.photo() && !this.photoError()) {
            this.photoError.set('Glavna fotografija je obavezna.');
        }

        const photo = this.photo();
        const stepsValid = this.steps().every((step) => !hasErrors(step));
        if (!this.form().valid() || !stepsValid || (photoRequired && !photo) || this.saving()) {
            return;
        }

        // pri izmeni se prvo traži potvrda, a čuva se tek u save()
        if (this.recipeId) {
            this.showSaveDialog.set(true);
            return;
        }

        this.save();
    }

    protected save(): void {
        this.showSaveDialog.set(false);

        const photo = this.photo();
        const values = this.model();
        const origin = {
            country: values.country.trim() || null,
            region: values.region.trim() || null,
            city: values.city.trim() || null,
        };
        const recipe: CreateRecipeData = {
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
            videoUrl: values.videoUrl.trim() || null,
            story: values.story.trim() || null,
            // poreklo se šalje samo ako je bar nešto upisano
            origin: origin.country || origin.region || origin.city ? origin : null,
            steps: this.steps().map((step) => ({
                title: step.title.trim(),
                description: step.description.trim(),
                preparationType: step.preparationType as PreparationType,
                duration: step.duration,
                photoCount: step.photos.length,
                existingPhotos: step.existingPhotos,
            })),
            // veza ka originalu, samo kod nove verzije
            originalRecipeId: this.originalId,
            changes: this.isModification() ? values.changes.trim() || null : null,
        };
        const additional = this.additionalPhotos().map((selected) => selected.file);
        // nove slike svih koraka redom, kako ih bek ocekuje
        const stepPhotos = this.steps().flatMap((step) => step.photos.map((selected) => selected.file));
        this.saving.set(true);
        this.saveError.set(null);

        // kod modifikacije photo može biti null, pa bek uzima sliku originala
        const request: Observable<Recipe> = this.recipeId
            ? this.recipeService.updateRecipe(this.recipeId, recipe, photo, additional, stepPhotos)
            : this.recipeService.createRecipe(recipe, photo, additional, stepPhotos);

        request.subscribe({
            // posle izmene i nove verzije otvaraju se detalji, a novi recept vodi na profil
            next: (saved) => this.router.navigate(
                this.recipeId ? ['/recipes', this.recipeId] : this.isModify ? ['/recipes', saved.id] : ['/profile'],
            ),
            error: () => {
                this.saving.set(false);
                this.saveError.set('Recept nije sačuvan. Proveri podatke i pokušaj ponovo.');
            },
        });
    }

    ngOnDestroy(): void {
        this.clearPhoto();
        this.additionalPhotos().forEach((selected) => URL.revokeObjectURL(selected.preview));
    }

    private loadRecipe(id: number): void {
        this.recipeService.getRecipe(id).subscribe({
            next: (recipe) => {
                const isAuthor = recipe.authorId === this.authService.session()?.id;
                // recept menja samo autor, a svoju verziju pravi samo neko drugi
                if (!this.isModify && !isAuthor) {
                    this.loadError.set('Možeš da menjaš samo svoje recepte.');
                    return;
                }
                if (this.isModify && isAuthor) {
                    this.loadError.set('Ne možeš da napraviš svoju verziju sopstvenog recepta.');
                    return;
                }
                this.fillForm(recipe);
            },
            error: () => this.loadError.set('Recept nije moguće učitati.'),
        });
    }

    // forma se popunjava postojećim podacima recepta
    private fillForm(recipe: RecipeDetails): void {
        this.model.set({
            name: recipe.name,
            // select radi sa tekstom, zato String
            mealTypeId: String(recipe.mealTypeId),
            dishTypeId: String(recipe.dishTypeId),
            dietTypeId: String(recipe.dietTypeId),
            servings: recipe.servings,
            preparationTime: recipe.preparationTime,
            videoUrl: recipe.videoUrl ?? '',
            country: recipe.origin?.country ?? '',
            region: recipe.origin?.region ?? '',
            city: recipe.origin?.city ?? '',
            story: recipe.story ?? '',
            // nova verzija počinje bez objašnjenja, a izmena verzije zadržava svoje
            changes: this.isModify ? '' : recipe.changes ?? '',
        });
        // polje se vidi i kad autor menja svoju postojeću verziju
        this.isModification.set(this.isModify || recipe.originalRecipeId !== null);

        // namirnice se pretvaraju u oblik koji koristi birač namirnica
        this.ingredients.set(recipe.ingredients.map((item) => ({
            ingredient: {
                id: item.ingredientId,
                name: item.name,
                category: '',
                unit: item.unit ?? 'GRAM',
                type: item.type,
                allergenIds: item.allergenIds,
            },
            quantity: item.quantity ?? undefined,
            unit: item.unit ?? 'GRAM',
        })));

        this.existingPhoto.set(recipe.mainPhoto);
        this.existingAdditionalPhotos.set(recipe.additionalPhotos);
        this.steps.set(recipe.steps.map((step, index) => ({
            key: index + 1,
            title: step.title,
            description: step.description,
            preparationType: step.preparationType,
            duration: step.duration,
            photos: [],
            existingPhotos: step.photos,
        })));
    }

    private setMainPhoto(file: File): void {
        this.clearPhoto();
        const error = checkPhoto(file);
        if (error) {
            this.photoError.set(error);
            return;
        }
        this.photo.set(file);
        this.photoPreview.set(URL.createObjectURL(file));
    }

    private addAdditionalPhotos(files: File[]): void {
        this.additionalError.set(null);

        if (this.additionalPhotos().length + files.length > MAX_ADDITIONAL_PHOTOS) {
            this.additionalError.set(`Dozvoljeno je najviše ${MAX_ADDITIONAL_PHOTOS} dodatnih fotografija.`);
            return;
        }
        for (const file of files) {
            const error = checkPhoto(file);
            if (error) {
                this.additionalError.set(error);
                return;
            }
        }
        const selected = files.map((file) => ({ file, preview: URL.createObjectURL(file) }));
        this.additionalPhotos.update((photos) => [...photos, ...selected]);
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