package com.eeg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.result-dir:results}")
    private String resultDir;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        String location = baseDir.toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);

        Path resultBaseDir = Paths.get(resultDir).toAbsolutePath().normalize();
        String resultLocation = resultBaseDir.toUri().toString();
        registry.addResourceHandler("/results/**")
                .addResourceLocations(resultLocation);
    }
}
