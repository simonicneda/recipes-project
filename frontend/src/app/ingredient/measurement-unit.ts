//  iste vrednosti kao u MeasurementUnit na beku
export const MEASUREMENT_UNITS = [
    { value: 'GRAM', label: 'g' },
    { value: 'KILOGRAM', label: 'kg' },
    { value: 'MILLIGRAM', label: 'mg' },
    { value: 'MILLILITER', label: 'ml' },
    { value: 'LITER', label: 'l' },
    { value: 'PIECE', label: 'kom' },
    { value: 'TEASPOON', label: 'kašičica' },
    { value: 'TABLESPOON', label: 'kašika' },
];

export function unitLabel(value: string): string {
    return MEASUREMENT_UNITS.find((unit) => unit.value === value)?.label ?? value;
}

const WEIGHT = ['GRAM', 'KILOGRAM', 'MILLIGRAM', 'TEASPOON', 'TABLESPOON'];
const VOLUME = ['MILLILITER', 'LITER', 'TEASPOON', 'TABLESPOON'];
const PIECE = ['PIECE', 'GRAM', 'KILOGRAM'];

// nudi samo jedinice koje imaju smisla,zat sto npr mleko ne moze e u komadima
export function unitsFor(ingredientUnit: string) {
    let allowed: string[];

    switch (ingredientUnit) {
        case 'GRAM':
        case 'KILOGRAM':
        case 'MILLIGRAM':
            allowed = WEIGHT;
            break;
        case 'MILLILITER':
        case 'LITER':
            allowed = VOLUME;
            break;
        case 'PIECE':
            allowed = PIECE;
            break;
        default:
            return MEASUREMENT_UNITS;
    }

    return MEASUREMENT_UNITS.filter((unit) => allowed.includes(unit.value));
}