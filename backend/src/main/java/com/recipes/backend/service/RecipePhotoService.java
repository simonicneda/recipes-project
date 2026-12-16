package com.recipes.backend.service;

import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.util.ImageUploadUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class RecipePhotoService {

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");
    private static final long MAX_BYTES = 10 * 1024 * 1024;

    @Value("${recipe-image-path}")
    private String photosDirPath;

    // čuva fotografiju na disk i vraća putanju preko koje se preuzima
    public String save(MultipartFile photo) {
        if (photo == null || photo.isEmpty())
            throw new BadRequestException("Glavna fotografija je obavezna");
        String type = photo.getContentType();
        if (type == null || !ALLOWED_TYPES.containsKey(type))
            throw new BadRequestException("Dozvoljeni su JPG, PNG i WEBP formati");
        if (photo.getSize() > MAX_BYTES)
            throw new BadRequestException("Fotografija može imati najviše 10 MB");

        String fileName = UUID.randomUUID() + ALLOWED_TYPES.get(type);
        try {
            ImageUploadUtil.saveImage(photosDirPath, fileName, photo);
        } catch (IOException e) {
            throw new UncheckedIOException("Čuvanje fotografije nije uspelo", e);
        }
        return "/api/recipes/photos/" + fileName;
    }

    public byte[] load(String fileName) {
        // dozvoljena su samo imena koja pravimo u save, da se ne čitaju drugi fajlovi sa diska
        if (!fileName.matches("[\\w-]+\\.(jpg|png|webp)"))
            throw new NotFoundException("Fotografija ne postoji");

        try {
            return Files.readAllBytes(Paths.get(photosDirPath, fileName));
        } catch (IOException e) {
            throw new NotFoundException("Fotografija ne postoji");
        }
    }
}