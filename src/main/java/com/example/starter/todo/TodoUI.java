package com.example.starter.todo;

import com.example.starter.todo.model.Todo;
import com.example.starter.todo.services.*;
import com.example.starter.todo.services.FileManagement.FileService;
import com.mongodb.MongoGridFSException;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.flow.server.streams.InMemoryUploadHandler;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.shared.Registration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.gridfs.GridFsResource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Route("t/:name")
@RequiredArgsConstructor
public class TodoUI extends VerticalLayout implements BeforeEnterObserver, HasDynamicTitle {
//    private final InMemoryDB inMemoryDB;
    private final ExcelGenerator excelGenerator;
    private final PDFGeneratorService pdfGeneratorService;
//    @Qualifier("")
    private final DbService dbService;
    private final FileService fileService;
    String author;

    Grid<Todo> view;
    Registration broadcastRegistration;
    Div downloadArea = new Div();

    private final Div getDownloadArea = new Div();


    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        H2 h2 = new H2("todos list application "+ author.toUpperCase());
        add(h2);

        Button btnAdd = new Button("Add");
        btnAdd.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
        btnAdd.addClickListener(e -> {
            Dialog dialog = createDialog();
            dialog.open();

        });

        Button removeButton = new Button("Remove");
        removeButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);



        removeButton.addClickListener(e -> {
            dbService.deleteTodos(view.getSelectedItems());
            BroadCaster.broadcast("Items(s) removed by " + author.toUpperCase());
//            refreshItems();
        });

        Anchor downloadExcel = getDownloadFile("excel.xlsx");
        downloadExcel.getElement().setAttribute("download", true);

        Button exportExcel = new Button("Export Selected to Excel");
        exportExcel.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        downloadExcel.add(exportExcel);


        //pdf

        Anchor downloadPdf = getDownloadFile("todo-list.pdf");
        downloadPdf.getElement().setAttribute("download", true);
        downloadPdf.setTarget("_blank");


        Button exportPdf = new Button("Export Selected to PDF");
        exportPdf.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        downloadPdf.add(exportPdf);


        add(new HorizontalLayout(btnAdd, removeButton, downloadExcel, downloadPdf));


        view = new Grid<>();
        view.setAllRowsVisible(true);
        view.setSelectionMode(Grid.SelectionMode.MULTI);
        view.addColumn(Todo::getTitle);
        view.addColumn(Todo::getAuthor);
        view.addColumn(Todo::getContent);
        view.addColumn(Todo::getDateTime);
        view.addColumn(Todo::getId);
        refreshItems();
        add(view);

        Button btnSelectAll = new Button("Select All");
        btnSelectAll.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btnSelectAll.setIcon(VaadinIcon.PLUS.create());
        btnSelectAll.addClickListener(e -> {
            view.asMultiSelect().select(dbService.getAllItems());
        });

        Button btnDeselectSAll = new Button("Deselect All");
        btnDeselectSAll.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btnDeselectSAll.setIcon(VaadinIcon.MINUS.create());
        btnDeselectSAll.addClickListener(e -> {
            view.asMultiSelect().deselect(dbService.getAllItems());
        });

        add(new HorizontalLayout(btnSelectAll, btnDeselectSAll));

        Upload upload = fileUploader();
        add(upload);

//        add(fetchFiles(), downloadArea);
        add( getDownloadArea );
        refreshFiles();

        UI ui = attachEvent.getUI();
        broadcastRegistration = BroadCaster.register(message -> {
//            if (ui.isAttached()) {
                ui.access(() -> {
                    refreshItems();
                    Notification.show( message);
                });
//            }
        });


    }

    private Upload fileUploader() {
        InMemoryUploadHandler inMemoryHandler = UploadHandler.inMemory(
                (metadata, data) -> {
                    String fileName = metadata.fileName();
                    String mimeType = metadata.contentType();
                    long contentLength = metadata.contentLength();

                    try (ByteArrayInputStream bais = new ByteArrayInputStream(data)) {
                        fileService.storeFile(bais, fileName, contentLength, mimeType);
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to store file", e);
                    }
                });
        Upload upload = new Upload(inMemoryHandler);
        upload.setDropAllowed(true);
        upload.addAllFinishedListener(event -> {
            Notification.show(
                    "Uploaded: ",
                    5000,
                    Notification.Position.TOP_END
            );
            BroadCaster.broadcast("File uploaded!!");
            refreshFiles();
        });
        return upload;
    }

    private Anchor getDownloadFile(String fileType) {
        DownloadHandler handler = DownloadHandler.fromInputStream(event -> {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                String fileNameOut = "";
                String contentType = "";

                if (fileType.contains("pdf")) {
                    pdfGeneratorService.createPdf(view.getSelectedItems()).writeTo(baos);

                    fileNameOut = "todo-list.pdf";
                    contentType = "application/pdf";
                } else if(fileType.contains("xlsx")){
                    excelGenerator.generateExcel(view.getSelectedItems()).write(baos);

                    fileNameOut = "todo-list.xlsx";
                    contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                }

                return new DownloadResponse(
                        new ByteArrayInputStream(baos.toByteArray()),
                        fileNameOut,
                        contentType,
                        baos.size()
                );

            } catch (IOException e) {
                throw new RuntimeException("Failed to generate file: " + fileType, e);
            }
        });

        return new Anchor(handler, "");
    }



    private void refreshItems() {
        view.setItems(dbService.getAllItems());

        getDownloadArea.removeAll();
        refreshFiles();
    }

    private Dialog createDialog() {
        Dialog dialog = new Dialog();

        dialog.setHeaderTitle("New Todo");
        VerticalLayout dialogLayout = new VerticalLayout();

        TextField title = new TextField("Wahala");
        dialogLayout.add(title);

        ComboBox<String> comboBox = new ComboBox<>("Fruit");
        comboBox.setItems(List.of("Apple", "Banana", "Orange", "Pear"));
        comboBox.setClassNameGenerator((item) -> {
            return switch (item) {
                case "Apple" -> "coral";
                case "Banana" -> "gold";
                case "Orange" -> "orange";
                case "Pear" -> "yellowgreen";
                default -> "";
            };
        });
        dialogLayout.add(comboBox);

        dialog.add(dialogLayout);

        Button save = new Button("Save");
        save.addClickListener(e -> {
            dbService.addTodos(Todo.builder()
                    .title(title.getValue())
                    .content("Body from " + title.getValue())
                    .author(author)
                    .dateTime(LocalDateTime.now())
                    .build());
            dialog.close();
            BroadCaster.broadcast("Items(s) added by "+ author.toUpperCase());
            refreshItems();
        });

        Button cancel = new Button("Cancel");
        cancel.addThemeVariants(ButtonVariant.LUMO_ERROR);
        cancel.addClickListener(e -> dialog.close());
        dialog.getFooter().add(save);
        dialog.getFooter().add(cancel);
        return dialog;
    }


    private void refreshFiles() {
        getDownloadArea.removeAll();

        fileService.listFiles().forEach(gridFSFile -> {
            String filename = gridFSFile.getFilename();

            DownloadHandler downloadHandler = DownloadHandler.fromInputStream(event -> {
                GridFsResource resource = fileService.gridFsTemplate.getResource(gridFSFile);

                String contentType;
                try {
                    contentType = resource.getContentType();
                } catch (MongoGridFSException e) {
                    contentType = null;
                }

                if (contentType == null || contentType.isBlank()) {
                    contentType = "application/octet-stream";
                }

                return new DownloadResponse(
                        resource.getInputStream(),
                        filename,
                        contentType,
                        resource.contentLength()
                );
            });

            Anchor downloadLink = new Anchor(downloadHandler, null);
            Button downloadButton = new Button(filename, new Icon(VaadinIcon.DOWNLOAD_ALT));
            downloadButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            downloadLink.add(downloadButton);

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            deleteButton.addClickListener(click -> {
                fileService.deleteFile(gridFSFile.getObjectId().toString());
//                refreshFiles();
                BroadCaster.broadcast("File deleted: " + filename +" "+author);
            });

            HorizontalLayout fileRow = new HorizontalLayout(downloadLink, deleteButton);
            fileRow.setAlignItems(FlexComponent.Alignment.CENTER);

            getDownloadArea.add(fileRow);
        });
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        author = beforeEnterEvent.getRouteParameters().get("name").get();
    }

    @Override
    public String getPageTitle() {
        return "Todo: " + author.toUpperCase();
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        super.onDetach(detachEvent);
        if (broadcastRegistration != null) {
            broadcastRegistration.remove();
            broadcastRegistration = null;
        }
    }

}
