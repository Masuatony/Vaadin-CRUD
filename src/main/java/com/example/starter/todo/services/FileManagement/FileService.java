package com.example.starter.todo.services.FileManagement;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.mongodb.client.gridfs.GridFSFindIterable;
import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private final GridFsOperations gridFsOperations;
    public final GridFsTemplate gridFsTemplate;

    public GridFSFile storeFile(InputStream inputStream, String fileName, Long size, String contentType) {
        DBObject metaData = new BasicDBObject();
        metaData.put("_contentType", contentType);
        metaData.put("size", size);
        ObjectId objectId = gridFsOperations.store(inputStream,fileName);
        return gridFsOperations.findOne(new Query(Criteria.where("_id").is(objectId)));
    }

    public GridFSFindIterable listFiles() {
        return gridFsOperations.find(new Query());
    }

    public void deleteFile(String fileId) {
        log.info("deleteing");
        gridFsTemplate.delete(new Query(Criteria.where("_id").is(fileId)));
    }
}
