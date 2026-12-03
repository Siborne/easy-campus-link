package org.bytefly.storage;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class MinioObjectStorage implements ObjectStorage {

    private final MinioClient client;
    private final String bucket;
    private final String publicBase;

    public MinioObjectStorage(@Value("${app.storage.endpoint}") String endpoint,
                              @Value("${app.storage.access-key}") String accessKey,
                              @Value("${app.storage.secret-key}") String secretKey,
                              @Value("${app.storage.bucket}") String bucket,
                              @Value("${app.storage.public-base}") String publicBase) {
        this.client = MinioClient.builder().endpoint(endpoint)
                .credentials(accessKey, secretKey).build();
        this.bucket = bucket;
        this.publicBase = publicBase;
    }

    @Override
    public String upload(String objectName, InputStream inputStream, long size, String contentType) {
        try {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(inputStream, size, -1)
                    .contentType(contentType)
                    .build());
            return publicUrl(objectName);
        } catch (Exception exception) {
            throw new IllegalStateException("MinIO 上传失败", exception);
        }
    }

    @Override
    public String publicUrl(String objectName) {
        return publicBase.replaceAll("/$", "") + "/" + bucket + "/" + objectName;
    }
}
