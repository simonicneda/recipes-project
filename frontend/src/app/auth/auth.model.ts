export type Role = 'USER' | 'ADMIN';

//ono što saljemo beku ima polja kao LoginDTO
export interface Credentials {
    username: string;
    password: string;
}

//ono sto bek vraca posle uspesne prijave ima polja LoginResponseDTO 
export interface Session {
    token: string;
    refreshToken: string;
    id: number;
    username: string;
    role: Role;
}

//ono sto saljem beku pri registraciji,ima polja kao RegisterDTO
export interface RegisterData {
    username: string;
    email: string;
    password: string;
    confirmPassword: string;
}

//odgovor provere zauzetosti, ima polja kao AvailabilityDTO
export interface Availability {
    usernameTaken: boolean;
    emailTaken: boolean;
}

export interface ChangePasswordData {
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
}
export interface ForgotPasswordData {
    email: string;
}
export interface ResetPasswordData {
    token: string;
    newPassword: string;
    confirmPassword: string;
}