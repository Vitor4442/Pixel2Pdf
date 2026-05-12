package com.example.Pixel2PDF.service;

import org.springframework.stereotype.Service;

@Service
public class PdfService {

    public String convertImageToPdf(String imagePath) {
        return imagePath.replace(".png", ".pdf");
    }
}
