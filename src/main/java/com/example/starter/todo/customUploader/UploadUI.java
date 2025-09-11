package com.example.starter.todo.customUploader;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.Route;

@CssImport("./themes/my-theme/styles.css")
@Route("upload")
public class UploadUI extends VerticalLayout {
    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);

        H2 h2 = new H2("upload application ");
        add(h2);

        CustomUploadHandler uploadHandler = new CustomUploadHandler()
                .whenStart(() -> System.out.println("Upload started"))
                .onProgress((transferredBytes, totalBytes) -> {
                    double percentage = (double) transferredBytes / totalBytes * 100;
                    System.out.printf("Upload progress: %.2f%%\n", percentage);
                })
                .whenComplete((success) -> {
                    if (success) {
                        System.out.println("Upload completed successfully");
                    } else {
                        System.out.println("Upload failed");
                    }
                });

        Upload upload = new Upload(uploadHandler);
        add(upload);


        VerticalLayout layout = new VerticalLayout();
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        layout.setWrap(true);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMargin(true);
//        layout.set

        Div container = new Div();
        container.setWidth("200px");
        container.setHeight("200px");
        container.getStyle()
                .set("border", "2px dotted lightgray")
                .set("padding", "10px")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "5px");

        container.getStyle().set("border-radius", "8px");

//        Style style = Style().set("border", "2px dotted lightgray")
//                .set("padding", "10px");

        Div item1 = new Div("Item 1");
        item1.setClassName("styled-item");

        Div item2 = new Div("Item 2");
        item2.setClassName("styled-item");


        Div item3 = new Div("Item 3");
        item3.setClassName("styled-item");


        container.add(item1, item2, item3);
        layout.add(container);

        add(layout);
    }
}
