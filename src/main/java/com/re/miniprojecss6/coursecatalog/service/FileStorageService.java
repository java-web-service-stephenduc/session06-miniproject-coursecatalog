package com.re.miniprojecss6.coursecatalog.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {
    String storeFile(MultipartFile file) throws IOException;

    boolean deleteFile(String filename);
}

