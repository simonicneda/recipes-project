import { Component, model, OnDestroy, signal } from '@angular/core';
import { MAX_STEP_PHOTOS, PREPARATION_TYPES, PreparationType, StepForm } from '../preparation-step';
import { checkPhoto } from '../photo-check';

@Component({
    selector: 'app-steps-editor',
    templateUrl: './steps-editor.html',
    styleUrl: './steps-editor.css',
})
export class StepsEditor implements OnDestroy {
    readonly steps = model<StepForm[]>([]);
    protected readonly types = PREPARATION_TYPES;
    protected readonly maxPhotos = MAX_STEP_PHOTOS;
    protected readonly photoErrors = signal<Record<number, string>>({});
    protected readonly dragKey = signal<number | null>(null);
    // otvoren je samo jedan korak, ostali su zatvoreni u jedan red
    protected readonly openKey = signal<number | null>(null);

    private nextKey = 1;

    protected addStep(): void {
        const key = this.nextKey++;
        this.steps.update((steps) => [...steps, {
            key,
            title: '',
            description: '',
            preparationType: '',
            duration: null,
            photos: [],
        }]);
        // novi korak se odmah otvara za popunjavanje
        this.openKey.set(key);
    }

    // klik na otvoren korak ga zatvara, a na zatvoren ga otvara
    protected toggleStep(key: number): void {
        this.openKey.update((open) => (open === key ? null : key));
    }

    protected typeLabel(value: PreparationType | ''): string {
        return this.types.find((type) => type.value === value)?.label ?? '';
    }
    protected removeStep(index: number): void {
        this.steps()[index].photos.forEach((photo) => URL.revokeObjectURL(photo.preview));
        this.steps.update((steps) => steps.filter((_, i) => i !== index));
    }

    protected moveStep(index: number, direction: -1 | 1): void {
        const target = index + direction;
        this.steps.update((steps) => {
            const moved = [...steps];
            [moved[index], moved[target]] = [moved[target], moved[index]];
            return moved;
        });
    }

    protected setText(index: number, field: 'title' | 'description', event: Event): void {
        const value = (event.target as HTMLInputElement | HTMLTextAreaElement).value;
        this.updateStep(index, { [field]: value });
    }

    protected setType(index: number, event: Event): void {
        const value = (event.target as HTMLSelectElement).value as PreparationType;
        this.updateStep(index, { preparationType: value });
    }

    protected setDuration(index: number, event: Event): void {
        const input = event.target as HTMLInputElement;
        this.updateStep(index, { duration: input.value === '' ? null : input.valueAsNumber });
    }

    protected onPhotosSelected(index: number, event: Event): void {
        const input = event.target as HTMLInputElement;
        this.addPhotos(index, Array.from(input.files ?? []));
        input.value = '';
    }

    protected onDragOver(event: DragEvent, key: number): void {
        event.preventDefault(); //ovo mora da pregledac sam ne otvori sliku 
        this.dragKey.set(key);
    }

    protected onDrop(index: number, event: DragEvent): void {
        event.preventDefault();
        this.dragKey.set(null);
        this.addPhotos(index, Array.from(event.dataTransfer?.files ?? []));
    }

    protected removePhoto(index: number, photoIndex: number): void {
        const step = this.steps()[index];
        URL.revokeObjectURL(step.photos[photoIndex].preview);
        this.updateStep(index, { photos: step.photos.filter((_, i) => i !== photoIndex) });
        this.setPhotoError(step.key, null);
    }

    ngOnDestroy(): void {
        this.steps().forEach((step) => step.photos.forEach((photo) => URL.revokeObjectURL(photo.preview)));
    }

    private addPhotos(index: number, files: File[]): void {
        const step = this.steps()[index];
        this.setPhotoError(step.key, null);

        if (step.photos.length + files.length > MAX_STEP_PHOTOS) {
            this.setPhotoError(step.key, `Korak može imati najviše ${MAX_STEP_PHOTOS} fotografije.`);
            return;
        }
        for (const file of files) {
            const error = checkPhoto(file);
            if (error) {
                this.setPhotoError(step.key, error);
                return;
            }
        }
        const selected = files.map((file) => ({ file, preview: URL.createObjectURL(file) }));
        this.updateStep(index, { photos: [...step.photos, ...selected] });
    }

    // menja samo jedan korak, ostali ostaju isti
    private updateStep(index: number, changes: Partial<StepForm>): void {
        this.steps.update((steps) => steps.map((step, i) => (i === index ? { ...step, ...changes } : step)));
    }

    private setPhotoError(key: number, message: string | null): void {
        this.photoErrors.update((errors) => {
            const next = { ...errors };
            if (message) {
                next[key] = message;
            } else {
                delete next[key];
            }
            return next;
        });
    }
}