package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.config.StorageProperties;
import com.nderitu.ecommerce.dto.UploadUrlResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageStorageService {
    /*
     * NOTE:
     * Map.of(...) is a static factory method that creates an immutable (read-only) map in a
     * single line without needing new HashMap<>() or repeated .put() calls.
     * Strictly Read-Only: Calling .put(), .remove(), or .clear() on TYPES later will throw an UnsupportedOperationException.
     * That is why it is paired with private static final—it's meant for fixed lookup tables.
     * 10-Pair Limit: If u need more than 10 key-value pairs, you must use Map.ofEntries() instead
     *
     */

    private static final Map<String, String> TYPES =
            Map.of("image/jpeg", "jpg",
                    "image/png", "png",
                    "image/webp", "webp");

    private final S3Presigner presigner;
    private final S3Client s3;
    private final StorageProperties props;

    public UploadUrlResponseDTO createUploadUrl(String contentType) {
        String ext = TYPES.get(contentType);
        if (ext == null) throw new IllegalArgumentException("Unsupported image type"); //todo use your own exception
        String key = "products/" + UUID.randomUUID() + "." + ext;

        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(props.bucket()).key(key).contentType(contentType).build();
        String url = presigner.presignPutObject(r -> r
                .signatureDuration(props.uploadUrlTtl()).putObjectRequest(put)).url().toString();
        return new UploadUrlResponseDTO(key, url);
    }

    public String readUrl(String key) {
        if (key == null) return null;
        GetObjectRequest get = GetObjectRequest.builder().bucket(props.bucket()).key(key).build();
        return presigner.presignGetObject(r -> r
                .signatureDuration(props.readUrlTtl()).getObjectRequest(get)).url().toString();
    }

    public boolean exists(String key) {
        try {
            s3.headObject(b -> b.bucket(props.bucket()).key(key));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    public void delete(String key) {
        if (key != null) s3.deleteObject(b -> b.bucket(props.bucket()).key(key));
    }
}

