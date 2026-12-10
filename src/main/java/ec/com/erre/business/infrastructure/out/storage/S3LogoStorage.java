package ec.com.erre.business.infrastructure.out.storage;

import ec.com.erre.business.domain.ImageType;
import ec.com.erre.business.domain.LogoImage;
import ec.com.erre.business.domain.port.LogoStorage;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

/**
 * Adapter: the logo in the bucket of the service (SeaweedFS over S3, ADR 0034), always under the
 * same key, so a new logo replaces the old one.
 */
@Component
class S3LogoStorage implements LogoStorage {

    static final String KEY = "brand/logo";

    private final S3Client s3;
    private final String bucket;

    S3LogoStorage(S3Client s3, @Value("${erre.storage.bucket}") String bucket) {
        this.s3 = s3;
        this.bucket = bucket;
    }

    @Override
    public void save(LogoImage image) {
        s3.putObject(
                put -> put.bucket(bucket).key(KEY).contentType(image.type().mediaType()),
                RequestBody.fromBytes(image.content()));
    }

    @Override
    public Optional<LogoImage> load() {
        try {
            var object = s3.getObjectAsBytes(get -> get.bucket(bucket).key(KEY));
            var type = ImageType.ofMediaType(object.response().contentType());
            return type.map(found -> new LogoImage(object.asByteArray(), found));
        } catch (NoSuchKeyException e) {
            return Optional.empty();
        }
    }

    @Override
    public void delete() {
        s3.deleteObject(delete -> delete.bucket(bucket).key(KEY));
    }
}
