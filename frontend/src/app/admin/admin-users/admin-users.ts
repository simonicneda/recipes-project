import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminUser, AdminUsersService } from './admin-users.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
    selector: 'app-admin-users',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './admin-users.html',
    styleUrl: './admin-users.css',
})
export class AdminUsers {
    private readonly adminUsersService = inject(AdminUsersService);

    readonly users = signal<AdminUser[]>([]);
    readonly loading = signal(true);
    readonly error = signal('');
    readonly search = signal('');
    readonly selected = signal<AdminUser | null>(null);
    readonly saving = signal(false);
    readonly assignError = signal('');
    readonly success = signal('');

    readonly filteredUsers = computed(() => {
        const term = this.search().trim().toLowerCase();
        return this.users().filter(user =>
            user.username.toLowerCase().includes(term) ||
            user.email.toLowerCase().includes(term)
        );
    });

    constructor() {
        this.loadUsers();
    }

    loadUsers(): void {
        this.loading.set(true);
        this.error.set('');

        this.adminUsersService.getUsers().subscribe({
            next: users => {
                this.users.set(users);
                this.loading.set(false);
            },
            error: () => {
                this.error.set('Učitavanje korisnika nije uspelo.');
                this.loading.set(false);
            }
        });
    }

    canSelect(user: AdminUser): boolean {
        return user.enabled && user.role === 'USER';
    }

    select(user: AdminUser): void {
        this.selected.set(user);
        this.assignError.set('');
        this.success.set('');
    }

    cancelSelection(): void {
        this.selected.set(null);
        this.assignError.set('');
    }
    confirmAssign(): void {
        const user = this.selected();
        if (!user || this.saving()) {
            return;
        }

        this.saving.set(true);
        this.assignError.set('');
        this.success.set('');

        this.adminUsersService.assignAdminRole(user.id).subscribe({
            next: updated => {
                this.saving.set(false);
                this.selected.set(null);
                this.success.set(`Korisnik ${updated.username} je sada administrator.`);
            },
            error: (err: HttpErrorResponse) => {
                this.saving.set(false);
                this.assignError.set(this.assignErrorMessage(err.status));
            }
        });
    }

    private assignErrorMessage(status: number): string {
        if (status === 400) {
            return 'Ovom korisniku nije moguće dodeliti ulogu. Nalog nije aktivan ili je već administrator.';
        }
        if (status === 404) {
            return 'Korisnik više ne postoji.';
        }
        if (status === 401 || status === 403) {
            return 'Nemaš pravo da dodeljuješ uloge. Prijavi se ponovo kao administrator.';
        }
        if (status === 0) {
            return 'Server nije dostupan. Pokušaj ponovo.';
        }
        return 'Dodela uloge nije uspela.';
    }
    roleLabel(user: AdminUser): string {
        return user.role === 'ADMIN' ? 'Administrator' : 'Korisnik';
    }
}