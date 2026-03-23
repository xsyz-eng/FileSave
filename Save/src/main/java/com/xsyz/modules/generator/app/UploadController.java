package com.xsyz.modules.generator.app;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mysql.cj.util.StringUtils;
import com.mysql.cj.util.TimeUtil;
import com.xsyz.common.utils.R;
import com.xsyz.modules.generator.entity.MultipartUploadsEntity;
import com.xsyz.modules.generator.entity.ObjectsEntity;
import com.xsyz.modules.generator.entity.UploadPartsEntity;
import com.xsyz.modules.generator.entity.UsersEntity;
import com.xsyz.modules.generator.exception.CompleteException;
import com.xsyz.modules.generator.exception.UploadException;
import com.xsyz.modules.generator.service.FileService;
import com.xsyz.modules.generator.service.MultipartUploadsService;
import com.xsyz.modules.generator.service.ObjectsService;
import com.xsyz.modules.generator.service.UploadPartsService;
import com.xsyz.modules.generator.utils.AuthsUtils;
import com.xsyz.modules.generator.utils.FileUtils;
import com.xsyz.modules.generator.utils.Uploads;
import com.xsyz.modules.generator.vo.PartsVo;
import com.xsyz.modules.generator.vo.UploadIdVo;
import io.micrometer.core.instrument.util.TimeUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.print.DocFlavor;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@RestController
@RequestMapping("/upload")
public class UploadController {

    private ConcurrentHashMap<String, Lock> locks = new ConcurrentHashMap<>();

    private static final long LOCK_TIMEOUT_SECONDS = 5;

    /*
     * 上传文件
     * @param bucketsId 桶ID
     * @param uploadFile 文件
     * @return 上传结果
     */
    @PostMapping("/{bucketsId}")
    public R upload(@PathVariable Long bucketsId,
                    @RequestParam("uploadFile") MultipartFile uploadFile,
                    HttpServletRequest req
    ) throws IOException {

        String filePath = Uploads.upload(uploadFile);

        String downloadUrl = req.getScheme() + "://" + req.getServerName() + ":" +
                req.getServerPort() + "/download?filePath=" + filePath;
        return R.ok(downloadUrl);
    }

    @Autowired
    private MultipartUploadsService multipartUploadsService;

    /**
     * 创建分片上传ID
     * @param uploadIdVo 上传参数
     * @return 上传ID
     */
    @PostMapping("/")
    public R uploadId(@RequestBody UploadIdVo uploadIdVo,
                      HttpServletRequest request) throws JsonProcessingException {
        System.out.println(uploadIdVo);

        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        Long id = userInfo.getId();


        String uploadId = multipartUploadsService.uploadId(uploadIdVo, id);
        locks.computeIfAbsent(uploadId, k -> new ReentrantLock());;
        return R.ok().put("uploadId", uploadId);
    }

    @Autowired
    private UploadPartsService uploadPartsService;

    /**
     * 上传分片
     * @param uploadId 上传ID
     * @param partNumber 分片编号
     * @param uploadFile 分片文件
     * @return 上传结果
     */
    @PostMapping("{upload_id}/parts/{part_number}")
    public R uploadPart(@PathVariable("upload_id") String uploadId,
                        @PathVariable("part_number") Integer partNumber,
                        @RequestParam("uploadFile") MultipartFile uploadFile,
                        HttpServletRequest request) throws IOException {

        //当前登录用户是否是上传者
        UsersEntity userInfo = AuthsUtils.getUserInfo(request);
        Long id = userInfo.getId();
        //uploadId上传任务ID
        MultipartUploadsEntity byId = multipartUploadsService.getById(uploadId);
        if(byId.getUploaderId() != id) {
            //TODO 清理
            throw new UploadException("当前登录用户不是上传者，无法上传");
        }

        if(StringUtils.isNullOrEmpty(uploadId)) {
            //抛出上传ID异常
            throw new UploadException("上传ID异常");
        }

        // 修复 1：确保锁存在，避免空指针
        Lock lock = locks.computeIfAbsent(uploadId, k -> new ReentrantLock());

        if(multipartUploadsService.checkStatus(
                uploadId,
                MultipartUploadsEntity.Status.ABORTED,
                MultipartUploadsEntity.Status.COMPLETED)) {
            return R.error().put("msg", "this is no init or pending");
        }
        //加锁
        try {
            //超时锁
            if (!lock.tryLock(LOCK_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return R.error("lock timeout, please try again later");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return R.error("operation interrupted");
        }

        UploadPartsEntity uploadPartsEntity = null;
        try{
            //锁后重判
            if(multipartUploadsService.checkStatus(
                    uploadId,
                    MultipartUploadsEntity.Status.ABORTED,
                    MultipartUploadsEntity.Status.COMPLETED)) {
                return R.error().put("msg", "this is no init or pending");
            }

            //修改upload单状态
            multipartUploadsService.changeStatus(uploadId, MultipartUploadsEntity.Status.UPLOADING);

            System.out.println(uploadFile.getOriginalFilename());
            try{
                uploadPartsEntity = uploadPartsService.saveParts(uploadId, partNumber, uploadFile);
            }catch (Exception e) {
                throw new UploadException("分片下载异常");
            }

        }finally {
            lock.unlock();
        }

        String etag = uploadPartsEntity != null ? uploadPartsEntity.getEtag() : null;
        return R.ok().put("etag", etag);
    }

    @Autowired
    private FileService fileService;

    /**
     * 完成分片上传，合并分片
     * @param uploadId 上传ID
     * @return 上传结果
     */
    @PostMapping("{upload_id}/complete")
    public R complete(@PathVariable("upload_id") String uploadId) throws IOException {

        uploadIdCheck(uploadId);

        Lock lock = locks.computeIfAbsent(uploadId, k -> new ReentrantLock());

        if(multipartUploadsService.checkStatus(
                uploadId,
                MultipartUploadsEntity.Status.ABORTED,
                MultipartUploadsEntity.Status.COMPLETED)) {
            return R.error().put("msg", "this is no init or pending");
        }

//        lock.lock();

        //加锁
        try {
            //超时锁
            if (!lock.tryLock(LOCK_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return R.error("lock timeout, please try again later");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return R.error("operation interrupted");
        }

        ObjectsEntity objectsEntity = null;
        try{
            //锁后重判
            if(multipartUploadsService.checkStatus(
                    uploadId,
                    MultipartUploadsEntity.Status.ABORTED,
                    MultipartUploadsEntity.Status.COMPLETED)) {
                return R.error().put("msg", "this is no init or pending");
            }
            try{
                objectsEntity = fileService.saveObject(uploadId);
            }catch (Exception e) {
                throw new CompleteException("分片上传异常");
            }

        }finally {
            lock.unlock();
            locks.remove(uploadId);
        }

        String location = objectsEntity != null ? objectsEntity.getStorageLocation() + objectsEntity.getObjectsKey() : null;
        String etag = objectsEntity != null ? objectsEntity.getEtag() : null;

        return Objects
                .requireNonNull(
                    R
                        .ok()
                        .put("location", location)
                        .put("etag", etag)
                );
    }

    @GetMapping("/{upload_id}/parts")
    public R listParts(@PathVariable("upload_id") String uploadId) {

        uploadIdCheck(uploadId);

        List<PartsVo> partsVoList = uploadPartsService.getPartsVo(uploadId);

        return R.ok().put("parts", partsVoList);
    }

    @DeleteMapping("{upload_id}")
    public R delete(@PathVariable("upload_id") String uploadId) {

        uploadIdCheck(uploadId);

        Lock lock = locks.computeIfAbsent(uploadId, k -> new ReentrantLock());
//        lock.lock();

        //加锁
        try {
            //超时锁
            if (!lock.tryLock(LOCK_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return R.error("lock timeout, please try again later");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return R.error("operation interrupted");
        }

        try{
            fileService.deletePart(uploadId);
        }finally {
            lock.unlock();
            locks.remove(uploadId);
        }
        return R.ok().put("msg", "upload aborted");
    }

    private void uploadIdCheck(String uploadId) {
        if(StringUtils.isNullOrEmpty(uploadId)){
            //抛出上传ID异常
            throw new UploadException("上传ID异常");
        }
    }

    @Scheduled(fixedRate = 600000)
    public void cleanupStaleLocks() {
        locks.entrySet().removeIf(entry -> {
            String uploadId = entry.getKey();
            ReentrantLock lock =(ReentrantLock) entry.getValue();

            // 只清理未锁定且已完成/中止的上传
            if (!lock.isLocked()) {
                MultipartUploadsEntity entity = multipartUploadsService.getByUploadId(uploadId);
                return entity == null ||
                        entity.getStatus() == MultipartUploadsEntity.Status.COMPLETED ||
                        entity.getStatus() == MultipartUploadsEntity.Status.ABORTED;
            }
            return false;
        });

    }

    /**
     * 每天清理一次过期的uploadId，避免数据库资源浪费
     */
    @Scheduled(fixedRate = 8640000)
    public void cleanUploadId() {
        //超时处理
        QueryWrapper<MultipartUploadsEntity> wrapper = new QueryWrapper<MultipartUploadsEntity>().lt("expires_at", new Date());
        //状态处理
        wrapper.or().eq("status", MultipartUploadsEntity.Status.COMPLETED);
        multipartUploadsService.remove(wrapper);
    }


}
