export type PreparationType =
    | 'COOKING' | 'BAKING' | 'FRYING' | 'STEWING' | 'GRILLING'
    | 'BREADING' | 'STEAMING' | 'NO_HEAT' | 'OTHER';

//iste su mi vrednosti i u PreparationType na beku
export const PREPARATION_TYPES: { value: PreparationType; label: string }[] = [
    { value: 'COOKING', label: 'Kuvanje' },
    { value: 'BAKING', label: 'Pečenje' },
    { value: 'FRYING', label: 'Prženje' },
    { value: 'STEWING', label: 'Dinstanje' },
    { value: 'GRILLING', label: 'Grilovanje' },
    { value: 'BREADING', label: 'Pohovanje' },
    { value: 'STEAMING', label: 'Kuvanje na pari' },
    { value: 'NO_HEAT', label: 'Bez termičke obrade' },
    { value: 'OTHER', label: 'Ostalo' },
];

export const MAX_STEP_PHOTOS = 3;

export interface SelectedPhoto {
    file: File;
    preview: string;
}

export interface StepForm {
    key: number;
    title: string;
    description: string;
    preparationType: PreparationType | '';
    duration: number | null;
    photos: SelectedPhoto[];
    existingPhotos: string[];
}
export interface StepErrors {
    title?: string;
    description?: string;
    preparationType?: string;
    duration?: string;
}

// trajanje nije obavezno samo za pripremu bez termičke obrade i ostalo
export function requiresDuration(type: PreparationType | ''): boolean {
    return type !== '' && type !== 'NO_HEAT' && type !== 'OTHER';
}

// iste provere kao na beku, da korisnik odmah vidi šta fali
export function stepErrors(step: StepForm): StepErrors {
    const errors: StepErrors = {};
    if (!step.title.trim()) {
        errors.title = 'Naslov koraka je obavezan.';
    }
    if (!step.description.trim()) {
        errors.description = 'Opis koraka je obavezan.';
    }
    if (!step.preparationType) {
        errors.preparationType = 'Tip pripreme je obavezan.';
    }
    if (step.duration !== null && (step.duration < 1 || !Number.isInteger(step.duration))) {
        errors.duration = 'Trajanje mora biti pozitivan ceo broj.';
    } else if (step.duration === null && requiresDuration(step.preparationType)) {
        errors.duration = 'Trajanje je obavezno za izabrani tip pripreme.';
    }
    return errors;
}

export function hasErrors(step: StepForm): boolean {
    return Object.keys(stepErrors(step)).length > 0;
}
