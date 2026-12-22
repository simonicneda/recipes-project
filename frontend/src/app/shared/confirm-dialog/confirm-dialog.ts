import { Component, input, output } from '@angular/core';

// prozor za potvrdu u stilu sajta, umesto confirm() iz pregledaca
@Component({
    selector: 'app-confirm-dialog',
    templateUrl: './confirm-dialog.html',
    styleUrl: './confirm-dialog.css',
})
export class ConfirmDialog {
    readonly heading = input.required<string>();
    readonly message = input.required<string>();
    readonly confirmText = input('Potvrdi');
    // crveno dugme za radnje koje ne mogu da se poniste npr za brisanje
    readonly danger = input(false);

    readonly confirmed = output<void>();
    readonly cancelled = output<void>();
}