package io.learnkube.knote.storage;

import io.minio.*;
import java.io.InputStream;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Educational adapter for the original LearnKube/MinIO storyline;
 * not a production endorsement.
 */
@Component
@ConditionalOnProperty(
    name = "knote.storage.provider",
    havingValue = "minio",
    matchIfMissing = true
)
public class MinioObjectStorage implements ObjectStorage {

    private final MinioClient client;
    private final String bucket;

    public MinioObjectStorage(org.springframework.core.env.Environment env) {
        this.bucket = env.getProperty(
            "knote.storage.bucket",
            "knote-images"
        );

        this.client = MinioClient.builder()
            .endpoint(env.getProperty(
                "knote.storage.endpoint",
                "http://localhost:9000"
            ))
            .credentials(
                env.getProperty("knote.storage.access-key", "knote-local"),
                env.getProperty("knote.storage.secret-key", "knote-local-change-me")
            )
            .build();
    }

    void ensureBucket() throws Exception {
        // Local lab convenience only.
        // Production should provision buckets outside the app identity.
        Exception last = null;

        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                if (!client.bucketExists(
                    BucketExistsArgs.builder()
                        .bucket(bucket)
                        .build()
                )) {
                    client.makeBucket(
                        MakeBucketArgs.builder()
                            .bucket(bucket)
                            .build()
                    );
                }

                return;
            } catch (Exception ex) {
                last = ex;

                if (attempt == 6) {
                    break;
                }

                Thread.sleep(Math.min(1000L * attempt, 5000L));
            }
        }

        throw new IllegalStateException(
            "Object storage is not ready after retries",
            last
        );
    }

    @Override
    public void put(
        String key,
        InputStream data,
        long size,
        String contentType
    ) throws Exception {

        ensureBucket();

        client.putObject(
            PutObjectArgs.builder()
                .bucket(bucket)
                .object(key)
                .stream(data, size, -1L)
                .contentType(contentType)
                .build()
        );
    }

    @Override
    public StoredObject get(String key) throws Exception {

        StatObjectResponse stat = client.statObject(
            StatObjectArgs.builder()
                .bucket(bucket)
                .object(key)
                .build()
        );

        return new StoredObject(
            client.getObject(
                GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build()
            ),
            stat.contentType(),
            stat.size()
        );
    }
}
