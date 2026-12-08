import { Component, inject, signal, OnDestroy } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { UserProfileService } from '../user.profile.service';
import { FormField, disabled, form, maxLength, required } from '@angular/forms/signals';

const BIO_MAX_LENGTH = 500;
const IMAGE_MAX_BYTES = 10 * 1024 * 1024;

@Component({
  selector: 'app-edit-profile',
  standalone: true,
  imports: [FormField, RouterLink],
  templateUrl: './edit-profile.html',
  styleUrl: './edit-profile.css',
})
export class EditProfile implements OnDestroy {
  private readonly router = inject(Router);
  private readonly profileService = inject(UserProfileService);

  protected readonly bioMax = BIO_MAX_LENGTH;

  private readonly model = signal({
    username: '',
    region: '',
    bio: '',
  });

  protected readonly form = form(this.model, (path) => {
    disabled(path.username);
    required(path.region, { message: 'Region je obavezan.' });
    maxLength(path.bio, BIO_MAX_LENGTH, {
      message: `Biografija može imati najviše ${BIO_MAX_LENGTH} karaktera.`,
    });
  });

  protected readonly saving = signal(false);
  protected readonly saveError = signal<string | null>(null);

  // profilna slika
  protected readonly imagePreview = signal<string | null>(null);
  protected readonly imageError = signal<string | null>(null);

  private selectedImage: File | null = null;

  constructor() {
    this.profileService.loadMyProfile().subscribe({
      next: (user) =>
        this.model.set({
          username: user.username,
          region: user.region,
          bio: user.bio ?? '',
        }),
      error: () => this.saveError.set('Profil nije moguće učitati.'),
    });
  }

  protected onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    if (!file) {
      return;
    }

    const allowedTypes = ['image/jpeg', 'image/png', 'image/webp'];

    if (!allowedTypes.includes(file.type)) {
      this.selectedImage = null;
      this.imagePreview.set(null);
      this.imageError.set('Neispravan format slike. Dozvoljeni su JPG, PNG i WEBP formati.');
      input.value = '';
      return;
    }

    if (file.size > IMAGE_MAX_BYTES) {
      this.selectedImage = null;
      this.imagePreview.set(null);
      this.imageError.set('Slika je prevelika. Najveća dozvoljena veličina je 10 MB.');
      input.value = '';
      return;
    }

    this.imageError.set(null);
    this.selectedImage = file;

    const previewUrl = URL.createObjectURL(file);
    const previousPreview = this.imagePreview();
    if (previousPreview) {
      URL.revokeObjectURL(previousPreview);
    }
    this.imagePreview.set(previewUrl);
  }

  ngOnDestroy(): void {
    const preview = this.imagePreview();
    if (preview) {
      URL.revokeObjectURL(preview);
    }
  }

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.form().valid() || this.saving()) {
      return;
    }

    const values = this.model();
    const image = this.selectedImage;
    this.saving.set(true);
    this.saveError.set(null);

    const update$ = this.profileService.updateProfile({
      region: values.region,
      bio: values.bio,
    });

    // prvo se čuvaju region i biografija, pa tek onda slika (ako je izabrana)
    const request$ = image
      ? update$.pipe(switchMap(() => this.profileService.uploadImage(image)))
      : update$;

    request$.subscribe({
      next: () => this.router.navigate(['/profile']),
      error: () => {
        this.saving.set(false);
        this.saveError.set('Greška pri čuvanju profila. Pokušaj ponovo.');
      },
    });
  }
}