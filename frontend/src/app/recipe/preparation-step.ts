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
}