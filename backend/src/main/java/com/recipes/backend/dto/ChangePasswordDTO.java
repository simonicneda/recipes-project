package com.recipes.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePasswordDTO(
        @NotBlank(message = "Trenutna lozinka je obavezna")
        String currentPassword,

        //isto kao pri registraciji pravila
        @NotBlank(message = "Nova lozinka je obavezna")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "Lozinka mora imati bar 8 karaktera, malo i veliko slovo i cifru")
        String newPassword,

        @NotBlank(message = "Potvrda lozinke je obavezna")
        String confirmPassword
) {
    @AssertTrue(message = "Lozinke se ne poklapaju")
    public boolean isPasswordConfirmed() {
        return newPassword == null || newPassword.equals(confirmPassword);
    }
}