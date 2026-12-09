package com.recipes.backend.service;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.UpdateProfileDTO;
import com.recipes.backend.dto.UserProfileDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.repository.UserRepository;
import com.recipes.backend.util.ImageUploadUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Service
public class UserService {

    private static final Map<String, String> ALLOWED_IMAGE_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");
    private static final long MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    @Value("${image-path}")
    private String imagesDirPath;

    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    public UserService(UserRepository userRepository,RecipeRepository recipeRepository) {
        this.userRepository = userRepository;
        this.recipeRepository=recipeRepository;
    }

    public UserProfileDTO getProfile(Long id) {
        return toDto(findUser(id));
    }

    public UserProfileDTO updateProfile(Long id, UpdateProfileDTO dto) {
        User user = findUser(id);
        if (dto.region() != null) user.setRegion(dto.region());
        if (dto.bio() != null) user.setBio(dto.bio());
        return toDto(userRepository.save(user));
    }

    public UserProfileDTO updateProfileImage(Long id, MultipartFile file) {
        User user = findUser(id);

        if (file.isEmpty()) throw new BadRequestException("Fajl je prazan");
        String type = file.getContentType();
        if (type == null || !ALLOWED_IMAGE_TYPES.containsKey(type))
            throw new BadRequestException("Dozvoljeni su JPG, PNG i WEBP formati");
        if (file.getSize() > MAX_IMAGE_BYTES)
            throw new BadRequestException("Slika može imati najviše 10 MB");

        String fileName = System.currentTimeMillis() + ALLOWED_IMAGE_TYPES.get(type);
        String uploadDir = StringUtils.cleanPath(imagesDirPath + id);

        try {
            ImageUploadUtil.saveImage(uploadDir, fileName, file);
        } catch (IOException e) {
            throw new UncheckedIOException("Čuvanje slike nije uspelo", e);
        }

        deleteStoredImage(user);
        user.setProfileImage(fileName);
        return toDto(userRepository.save(user));
    }

    public record StoredImage(byte[] data, String contentType) {}

    public StoredImage getProfileImage(Long id) {
        User user = findUser(id);
        String fileName = user.getProfileImage();
        if (!isStoredFile(fileName)) throw new NotFoundException("Slika ne postoji");

        Path path = Paths.get(StringUtils.cleanPath(imagesDirPath + id + "/" + fileName));
        try {
            String contentType = fileName.endsWith(".png") ? "image/png"
                    : fileName.endsWith(".webp") ? "image/webp" : "image/jpeg";
            return new StoredImage(Files.readAllBytes(path), contentType);
        } catch (IOException e) {
            throw new NotFoundException("Slika ne postoji");
        }
    }

    private boolean isStoredFile(String name) {
        return name != null && !name.startsWith("/");
    }

    private void deleteStoredImage(User user) {
        if (!isStoredFile(user.getProfileImage())) return;
        try {
            Files.deleteIfExists(Paths.get(StringUtils.cleanPath(
                    imagesDirPath + user.getId() + "/" + user.getProfileImage())));
        } catch (IOException ignored) {}
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
    }

    private UserProfileDTO toDto(User user) {
        String image = user.getProfileImage();
        String url = isStoredFile(image)
                ? "/api/users/" + user.getId() + "/profile-image?v=" + image
                : image;
        return new UserProfileDTO(user.getId(), user.getUsername(), url,
                user.getRegion(), user.getBio(),
                (int) recipeRepository.countByAuthorId(user.getId()));
    }
}