package com.doaibu.rebikeapi.service;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {
    String uploadFile(MultipartFile file, String folder);

    void deleteByPublicId(String publicId);
}
