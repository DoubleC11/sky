package com.sky.utils;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.net.URLConnection;

@Data
@AllArgsConstructor
@Slf4j
public class MinioUtil {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;

    /**
     * 文件上传
     *
     * @param bytes      文件字节数组
     * @param objectName 存储在 MinIO 中的对象名
     * @return 文件访问路径
     */
    public String upload(byte[] bytes, String objectName) {
        MinioClient minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();

        try {
            // 检查 bucket 是否存在，不存在则创建
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            if (!bucketExists) {
                log.warn("Bucket [{}] 不存在，正在创建...", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

            // 猜测文件类型
            String contentType = URLConnection.guessContentTypeFromName(objectName);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .contentType(contentType)
                            .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                            .build()
            );

            log.info("文件 [{}] 成功上传到 MinIO bucket [{}]", objectName, bucketName);

        } catch (MinioException e) {
            log.error("MinIO 错误: {}", e.getMessage(), e);
            throw new RuntimeException("上传失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("上传异常: {}", e.getMessage(), e);
            throw new RuntimeException("上传异常: " + e.getMessage(), e);
        }

        // 拼接文件访问路径
        String url = endpoint;
        if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
            url = "http://" + endpoint;
        }
        String fileUrl = url + "/" + bucketName + "/" + objectName;

        log.info("文件可访问地址: {}", fileUrl);
        return fileUrl;
    }
}
