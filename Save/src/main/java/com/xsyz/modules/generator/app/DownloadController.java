package com.xsyz.modules.generator.app;

import com.xsyz.modules.generator.entity.BucketsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.BucketsException;
import com.xsyz.modules.generator.service.BucketsService;
import com.xsyz.modules.generator.utils.AuthsUtils;
import com.xsyz.modules.generator.utils.Downloads;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;

@RestController
public class DownloadController {

    @Value("${upload.path}")
    private String basePath;

    @Autowired
    private BucketsService bucketsService;

    @GetMapping("download")
    public ResponseEntity<Resource> download(@RequestParam("filePath") String filePath,
                                             @RequestParam("bucketsId") Long bucketsId,
                                             HttpServletRequest request) throws IOException {

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        Long id = userInfo.getId();

        BucketsEntity byId = bucketsService.getById(bucketsId);
        if(byId == null) {
            //桶异常
            throw new BucketsException("桶id不存在");
        }

        if(byId.getOwnerId() != id) {
            //桶异常
            throw new BucketsException("桶归属与请求用户不同");
        }

        // 注意：filePath 是从上传接口返回的相对路径，如 "2026/03/11/xxx.docx"
        // 构建完整文件路径
        String fullPath = basePath + id + "/" + bucketsId + "/" + filePath;
        Resource resource = Downloads.download(fullPath);
        // 获取文件,设置http传输的方式
        File file = resource.getFile();
        // 设置响应头，强制下载或预览（根据需求）
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .body(resource);
    }

}
