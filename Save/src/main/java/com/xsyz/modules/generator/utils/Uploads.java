package com.xsyz.modules.generator.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class Uploads {

    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");

    public static String upload(MultipartFile uploadFile) throws IOException {
        //oldName获取文件拓展名，新名字用来保存
        String oldName = uploadFile.getOriginalFilename();
        //UUID加扩展名
        String newName = UUID.randomUUID() +
                oldName.substring(oldName.lastIndexOf("."), oldName.length());
        return upload(uploadFile, "D://upload/file/", newName);
    }


    public static String uploadPart(MultipartFile uploadFile, String uploadId) throws IOException {
        String oldName = uploadFile.getOriginalFilename();
        String newName = uploadId + oldName;
        return upload(uploadFile, "D://upload/temp/", newName);
    }

    public static String uploadPart(MultipartFile uploadFile, String uploadId, Long uploaderId, Long bucketId) throws IOException {
        String oldName = uploadFile.getOriginalFilename();
        String newName = uploadId + oldName;

        return upload(uploadFile, "D://upload/temp/" + uploaderId + "/" + bucketId + "/", newName);
    }

    //通用上传方法
    public static String upload(MultipartFile uploadFile, String path, String targetName) throws IOException {
        String format = sdf.format(new Date());
        File folder = new File(path + format);

        if (!folder.isDirectory()) {
            folder.mkdirs();
        }

        //transferTo用于移动文件到指定的位置
        uploadFile.transferTo(new File(folder, targetName));

        //返回相对文件路径，完整访问地址为：http://localhost:8080/#{桶名}/2020/03/05/xxxx.jpg
        //相对文件路径：/2020/03/05/xxxx.jpg
        return format + targetName;
    }

}
