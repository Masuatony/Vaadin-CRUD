package com.example.starter.todo.services;

import com.example.starter.todo.model.Todo;
import com.example.starter.todo.repo.TodoRepo;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Set;

public class BarCodeService {
    public static String generateBarcodeBase64(String text) {
        try {
            int width = 200;
            int height = 80;
            BitMatrix bitMatrix = new MultiFormatWriter()
                    .encode(text, BarcodeFormat.CODE_128, width, height);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "png", baos);

            return "data:image/png;base64," +
                    Base64.getEncoder().encodeToString(baos.toByteArray());

        } catch (WriterException | IOException e) {
            throw new RuntimeException("Failed to generate barcode", e);
        }
    }

    public static interface DbServiceImp {
        List<TodoRepo> getAllItems();

        void addItems(Todo todo);

        void removeItems(Set<Todo> items);
    }
}
