package top.asimov.sparrow.service;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import top.asimov.sparrow.config.MinioConfig;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MinioService {

    private final MinioClient minioClient;

    @Autowired
    private MinioConfig minioConfig;

    @Value("${minio.bucket-name:apk}")
    private String bucketName;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    /**
     * Upload file to MinIO and return the download URL
     */
    public String uploadFile(String bucket, byte[] bytes, String objectName, String contentType) {
        return uploadFile(bucket, new java.io.ByteArrayInputStream(bytes), bytes.length, objectName, contentType);
    }

    /**
     * Upload file to MinIO using stream and return the download URL
     */
    public String uploadFile(String bucket, InputStream stream, long size, String objectName, String contentType) {
        try {
            log.info("开始上传文件到MinIO: bucket={}, objectName={}, size={}", bucket, objectName, size);
            ensureBucketExists(bucket);

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(stream, stream.available(), -1)
                            .contentType(contentType)
                            .build()
            );

            String url = buildRespUrl("", objectName);
            log.info("文件上传成功: {}", url);
            return url;
        } catch (Exception e) {
            log.error("上传文件到MinIO失败: {}", e.getMessage(), e);
            throw new RuntimeException("上传文件到MinIO失败: " + e.getMessage(), e);
        }
    }
    /**
     * 构建文件key名称
     */
    protected String buildRespUrl(String folder, String fileName) {
        if (StringUtils.isNotBlank(folder)) {
            // 去除文件夹路径前后的斜杠
            folder = folder.replaceAll("^/+|/+$", "");
            return minioConfig.getViewDomain() + File.separator + bucketName + File.separator + folder + File.separator + fileName;
        }
        return minioConfig.getViewDomain() + File.separator +bucketName+File.separator + fileName;
    }
    private void ensureBucketExists(String bucket) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucket).build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucket).build()
                );
            }
        } catch (Exception e) {
            log.error("检查/创建Bucket失败: {}", e.getMessage(), e);
            throw new RuntimeException("检查/创建Bucket失败: " + e.getMessage(), e);
        }
    }
}
