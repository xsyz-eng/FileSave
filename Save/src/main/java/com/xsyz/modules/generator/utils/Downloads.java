package com.xsyz.modules.generator.utils;

import com.xsyz.modules.generator.exception.FileException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.File;
import java.nio.file.Path;

public class Downloads {

    public static Resource download(String path) {
        return download(new File(path));
    }

    public static Resource download(Path fullPath) {

        return download(fullPath.toFile());
    }

    public static Resource download(File file) {
        if (!file.exists()) {
            throw new FileException("文件不存在");
        }
        // 将文件包装为 Resource
        Resource resource = new FileSystemResource(file);

        return resource;
    }
}
