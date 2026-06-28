package com.scm.services.impl;

import java.io.IOException;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.scm.helpers.AppConstants;
import com.scm.services.ImageService;

@Service
public class ImageServiceImpl implements ImageService {

    private Cloudinary cloudinary;

    public ImageServiceImpl(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String uploadImage(MultipartFile contactImage, String filename) {
        return uploadImage(contactImage, filename, null);
    }

    @Override
    public String uploadImage(MultipartFile image, String filename, String folder) {
        try {
            byte[] data = new byte[image.getInputStream().available()];
            image.getInputStream().read(data);

            String publicId = folder != null && !folder.isBlank()
                    ? folder + "/" + filename
                    : filename;

            cloudinary.uploader().upload(data, ObjectUtils.asMap("public_id", publicId));

            return this.getUrlFromPublicId(publicId);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String getUrlFromPublicId(String publicId) {

        return cloudinary
                .url()
                .transformation(
                        new Transformation<>()
                                .width(AppConstants.CONTACT_IMAGE_WIDTH)
                                .height(AppConstants.CONTACT_IMAGE_HEIGHT)
                                .crop(AppConstants.CONTACT_IMAGE_CROP))
                .generate(publicId);

    }

}
