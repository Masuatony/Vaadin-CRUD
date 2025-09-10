package com.example.starter.todo.services;

import com.lowagie.text.DocumentException;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;

public class HTMLToPDFService {
    public static ByteArrayOutputStream createPdf(String html) {
        ITextRenderer renderer = new ITextRenderer();

        renderer.setDocumentFromString(html);
        renderer.layout();

        ByteArrayOutputStream os = new ByteArrayOutputStream();

        try {
            renderer.createPDF(os);
            return os;
        }catch (DocumentException e){
            throw new RuntimeException(e);
        }catch (Exception e){
            throw new RuntimeException(e);
        }

    }
}
