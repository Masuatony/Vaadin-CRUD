package com.example.starter.todo.services;

import com.example.starter.todo.model.Todo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.ByteArrayOutputStream;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PDFGeneratorService {

    private final SpringTemplateEngine engine;


    public ByteArrayOutputStream createPdf(Set<Todo> todos) {
        return HTMLToPDFService.createPdf(rendererHtml(todos));
    }

    private String rendererHtml(Set<Todo> todos) {
        Context context = new Context();
        context.setVariable("items", todos);
        context.setVariable("title", " Todos's List "+ todos.size());
        context.setVariable("img", ImageUtils.convertToBase64("img.png"));
        String barcode = BarCodeService.generateBarcodeBase64("TODOS-" + todos.size());
        context.setVariable("barcode", barcode);

        return engine.process("pdf/todos.html", context);
    }
}
