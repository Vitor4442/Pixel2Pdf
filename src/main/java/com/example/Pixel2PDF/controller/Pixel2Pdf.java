package com.example.Pixel2PDF.controller;

import com.example.Pixel2PDF.service.Pixel2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class Pixel2Pdf {

    private final Pixel2Service pixel2Service;

    @PostMapping("/images")
    public ResponseEntity<String> uploadImage(@RequestParam("file")MultipartFile file){
        String response = pixel2Service.uploadImage(file);
        return ResponseEntity.ok().body(response);
    }
}
