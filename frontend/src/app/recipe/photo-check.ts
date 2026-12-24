const PHOTO_MAX_BYTES = 10 * 1024 * 1024;
const PHOTO_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

export function checkPhoto(file: File): string | null {
    if (!PHOTO_TYPES.includes(file.type)) {
        return 'Neispravan format. Dozvoljeni su JPG, PNG i WEBP.';
    }
    if (file.size > PHOTO_MAX_BYTES) {
        return 'Fotografija je prevelika. Najviše je dozvoljeno 10 MB.';
    }
    return null;
}