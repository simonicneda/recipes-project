package com.recipes.backend.controller;

import com.recipes.backend.dto.AddUserIngredientDTO;
import com.recipes.backend.dto.UserIngredientDTO;
import com.recipes.backend.service.UserIngredientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-ingredients")
@CrossOrigin(origins = "http://localhost:4200")
public class UserIngredientController {

    private final UserIngredientService userIngredientService;

    public UserIngredientController(UserIngredientService userIngredientService) {
        this.userIngredientService = userIngredientService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserIngredientDTO>> getUserIngredients(@RequestParam Long userId) {
        List<UserIngredientDTO> ingredients=userIngredientService.getUserIngredients(userId);
        if(ingredients.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(ingredients,HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> addUserIngredient(@RequestBody AddUserIngredientDTO dto) {
        try {
            UserIngredientDTO saved = userIngredientService.addUserIngredient(dto);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserIngredient(@RequestParam Long userId, @PathVariable Long id) {
        try {
            userIngredientService.deleteUserIngredient(userId, id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}