package com.example.Pixel2PDF.service;

import com.example.Pixel2PDF.exception.ImageUploadException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class Pixel2Service {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${app.queue.image-upload}")
    private String imageUploadQueue;

    private final JmsTemplate jmsTemplate;

    public String uploadImage(MultipartFile file){
        try {
            String filepath = saveImage(file);
            jmsTemplate.convertAndSend(imageUploadQueue, filepath);
            return "Image uploaded successfully and sent to queue: " + filepath;

        } catch (IOException e){
            throw new ImageUploadException(
                    "Error saving uploaded image",
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    e
            );
        }
    }

    private String saveImage(MultipartFile file) throws IOException {
        validateImage(file);

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        Path filePath = uploadPath.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadPath)) {
            throw new ImageUploadException("Invalid image file name", HttpStatus.BAD_REQUEST);
        }

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filePath.toString();
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ImageUploadException("Image file is required", HttpStatus.BAD_REQUEST);
        }

        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (!StringUtils.hasText(fileName) || fileName.contains("..")) {
            throw new ImageUploadException("Invalid image file name", HttpStatus.BAD_REQUEST);
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ImageUploadException("Only image files are allowed", HttpStatus.BAD_REQUEST);
        }
    }
}
