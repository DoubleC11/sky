package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.utils.MinioUtil;
import com.sky.utils.MinioUtilsTest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

//通用接口
@RestController
@RequestMapping("/admin/common")
@Slf4j
@Api(tags = "通用接口")
public class CommonController {
//    @Autowired
//    private MinioUtil minioUtil;
//
//    @PostMapping("/upload")
//    @ApiOperation("通用接口")
//    public Result<String> upload(MultipartFile file) {
//        log.info("文件上传：{}", file);
//
//        try {
//            String originalFilename = file.getOriginalFilename();
//            String extension = "";
//            if (originalFilename != null) {
//                int dot = originalFilename.lastIndexOf('.');
//                if (dot >= 0) {
//                    extension = originalFilename.substring(dot);
//                }
//            }
//            String objectName = UUID.randomUUID().toString() + extension;
//            String fileUrl = minioUtil.upload(file.getBytes(), objectName);
//            return Result.success(fileUrl);
//        } catch (IOException e) {
//            log.error("读取文件失败", e);
//            return Result.error("上传失败");
//        } catch (RuntimeException e) {
//            log.error("上传到对象存储失败", e);
//            return Result.error("上传失败");
//        }
//
//    }
    @Autowired
    private MinioUtilsTest minioUtilsTest;
    @PostMapping("/upload")
    @ApiOperation("通用接口")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}", file);
        String originalFilename = file.getOriginalFilename();
        String[] split = originalFilename.split("//.");
        String s = split[split.length - 1];
        String s1 = UUID.randomUUID().toString() + "." + s;
        String fileUrl = null;
        try {
            fileUrl = minioUtilsTest.upload(file.getBytes(), s1);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return Result.success(fileUrl);


    }

}
