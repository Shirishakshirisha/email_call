package com.scm.services;

import org.springframework.web.multipart.MultipartFile;

public interface ImageService {

    String uploadImage(MultipartFile contactImage, String filename);

    String uploadImage(MultipartFile image, String filename, String folder);

    String getUrlFromPublicId(String publicId);

}
