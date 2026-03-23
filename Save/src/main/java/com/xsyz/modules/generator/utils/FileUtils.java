package com.xsyz.modules.generator.utils;

import com.xsyz.modules.generator.exception.MD5Exception;
import org.springframework.util.DigestUtils;

import java.io.*;

public class FileUtils {
    public static void check(String etag, String path) {
        try (InputStream is = new FileInputStream(path)) {
            if(!etag.equals(DigestUtils.md5DigestAsHex(is))) {
                //抛出分片 MD5 校验不通过异常
                throw new MD5Exception("MD5 校验失败：" + path);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static void remove(String partPath) {
        File partFile = new File(partPath);
//            System.out.println(partPath);
        if (partFile.exists()) {
            System.out.println("删除分片" + partFile);
            partFile.delete();
        }
    }

    /**
     * 合并分片
     * @param bos 合并结果的输出流
     * @param path 被合并的文件路径
     */
    public static void merge(BufferedOutputStream bos, String path) {
        File file = new File(path);
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file))
        ) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
