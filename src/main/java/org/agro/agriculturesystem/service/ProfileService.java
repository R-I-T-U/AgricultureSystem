package org.agro.agriculturesystem.service;

import org.agro.agriculturesystem.dto.ProfileDTO;
import org.agro.agriculturesystem.model.Profile;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.ProfileRepo;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Service
public class ProfileService {

    private final ProfileRepo profileRepo;
    private final UserRepository userRepository;

    public ProfileService(ProfileRepo profileRepo, UserRepository userRepository) {
        this.profileRepo = profileRepo;
        this.userRepository = userRepository;
    }

    public void addProfile(ProfileDTO profileDTO) {
        try {
            User user = userRepository.findById(profileDTO.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            String storeFileName = saveImage(profileDTO.getProfileImage());

            System.out.println("full name "+profileDTO.getFullName());
            Profile profile = Profile.builder()
                    .fullName(profileDTO.getFullName())
                    .phone(profileDTO.getPhone())
                    .experience(profileDTO.getExperience())
                    .profileImage(storeFileName)
                    .specialization(profileDTO.getSpecialization())
                    .user(user)
                    .build();
            System.out.println("Entity to save: " + profile);
            profileRepo.save(profile);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create profile: " + e.getMessage());
        }
    }

    public void updateProfile(ProfileDTO profileDTO) {
        try {
            // Find existing profile by user ID
            Profile existingProfile = profileRepo.findByUserId(profileDTO.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Profile not found for user"));

            // Update fields
            existingProfile.setPhone(profileDTO.getPhone());
            existingProfile.setFullName(profileDTO.getFullName());
            existingProfile.setExperience(profileDTO.getExperience());
            existingProfile.setSpecialization(profileDTO.getSpecialization());

            // Handle image update if new image is provided
            if (profileDTO.getProfileImage() != null && !profileDTO.getProfileImage().isEmpty()) {
                // Delete old image file if exists
                if (existingProfile.getProfileImage() != null) {
                    deleteImage(existingProfile.getProfileImage());
                }
                // Save new image
                String newFileName = saveImage(profileDTO.getProfileImage());
                existingProfile.setProfileImage(newFileName);
            }

            profileRepo.save(existingProfile);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update profile: " + e.getMessage());
        }
    }

    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            String uploadDir = "uploads/profile/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFilename;

            Path path = Paths.get(uploadDir, fileName);
            Files.write(path, file.getBytes());

            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }

    private void deleteImage(String filename) {
        if (filename == null || filename.isEmpty()) {
            return;
        }
        try {
            Path filePath = Paths.get("uploads/profile/", filename);
            Files.deleteIfExists(filePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete image: " + e.getMessage());
        }
    }

    public Optional<Profile> getProfileByUserId(Integer userId) {
        return profileRepo.findByUserId(userId);
    }
}