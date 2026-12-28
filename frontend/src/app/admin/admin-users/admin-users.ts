import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminUser, AdminUsersService } from './admin-users.service';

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
    }

    cancelSelection(): void {
        this.selected.set(null);
    }

    roleLabel(user: AdminUser): string {
        return user.role === 'ADMIN' ? 'Administrator' : 'Korisnik';
    }
}