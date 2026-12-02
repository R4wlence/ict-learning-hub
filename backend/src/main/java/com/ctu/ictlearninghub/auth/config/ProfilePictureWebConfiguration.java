package com.ctu.ictlearninghub.auth.config;

import com.ctu.ictlearninghub.auth.service.authservice.ProfilePictureStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ProfilePictureWebConfiguration implements WebMvcConfigurer {
    private final ProfilePictureStorageService profilePictureStorageService;

    public ProfilePictureWebConfiguration(ProfilePictureStorageService profilePictureStorageService) {
        this.profilePictureStorageService = profilePictureStorageService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = profilePictureStorageService.getUploadDirectory().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/profile-pictures/**")
                .addResourceLocations(location);
    }
}
