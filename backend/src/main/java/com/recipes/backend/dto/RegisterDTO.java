package com.recipes.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
        @NotBlank(message = "Korisničko ime je obavezno")
        @Size(min = 3, max = 30, message = "Korisničko ime mora imati od 3 do 30 karaktera")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Korisničko ime sme imati samo slova, brojeve i _")
        String username,

        @NotBlank(message = "Mejl je obavezan")
        @Email(message = "Mejl nije ispravan")
        String email,

        @NotBlank(message = "Lozinka je obavezna")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "Lozinka mora imati bar 8 karaktera, malo i veliko slovo i cifru")
        String password,

        @NotBlank(message = "Potvrda lozinke je obavezna")
        String confirmPassword
) {
    @AssertTrue(message = "Lozinke se ne poklapaju")
    public boolean isPasswordConfirmed() {
        return password == null || password.equals(confirmPassword);
    }
}