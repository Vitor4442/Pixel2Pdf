package com.example.Pixel2PDF.consumer;

import com.example.Pixel2PDF.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImageToPdfRoute extends RouteBuilder {

    private final PdfService pdfService;

    @Override
    public void configure() {
        from("jms:queue:{{app.queue.image-upload}}")
                .routeId("image-to-pdf-route")
                .log("Imagem recebida da fila: ${body}")
                .bean(pdfService, "convertImageToPdf")
                .log("PDF gerado em: ${body}");
    }
}
