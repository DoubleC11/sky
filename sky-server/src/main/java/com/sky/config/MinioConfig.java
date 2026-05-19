package com.sky.config;

import com.sky.properties.MinioProperties;
import com.sky.utils.MinioUtil;
import com.sky.utils.MinioUtilsTest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class MinioConfig {
    @Bean
//    @ConditionalOnMissingBean // 如果容器中没有这个对象，才创建这个对象
    public MinioUtilsTest MinioConfigTest(MinioProperties minioProperties) {
        log.info("开始创建MinioUtil对象，参数：{}", minioProperties);
       MinioUtilsTest minioUtilsTest = new MinioUtilsTest(minioProperties.getEndpoint(), minioProperties.getAccessKeyId(), minioProperties.getAccessKeySecret(), minioProperties.getBucketName());
       return minioUtilsTest;
    }
}
