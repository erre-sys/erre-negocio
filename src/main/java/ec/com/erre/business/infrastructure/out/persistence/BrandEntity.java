package ec.com.erre.business.infrastructure.out.persistence;

import ec.com.erre.business.domain.Audit;
import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Color;
import ec.com.erre.business.domain.ImageType;
import ec.com.erre.business.domain.Logo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * The only row of the brand table (one brand per installation, id 1). Lives only in the
 * infrastructure; the domain uses Brand.
 */
@Entity
@Table(name = "brand")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
class BrandEntity implements Persistable<Short> {

    static final short ONLY_ID = 1;

    @Id private Short id = ONLY_ID;

    @Column(nullable = false, length = Brand.NAME_MAX)
    private String name;

    @Column(name = "primary_color", nullable = false, length = 7)
    private String primaryColor;

    @Column(name = "secondary_color", length = 7)
    private String secondaryColor;

    @Column(name = "tertiary_color", length = 7)
    private String tertiaryColor;

    // The file of the logo lives in the object storage (ADR 0034); here, which one it is
    @Column(name = "logo_version", length = 16)
    private String logoVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "logo_type", length = 10)
    private ImageType logoType;

    // Who and when, filled in by Spring Data auditing from the user in the token (ADR 0029: UTC).
    @CreatedBy
    @Column(name = "created_by", nullable = false, length = 100, updatable = false)
    private String createdBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** Not stored yet: the first save inserts the row. */
    @Override
    public boolean isNew() {
        return createdAt == null;
    }

    void copy(Brand brand) {
        name = brand.name();
        primaryColor = brand.primary().hex();
        secondaryColor = hex(brand.secondary());
        tertiaryColor = hex(brand.tertiary());
        logoVersion = brand.logo() == null ? null : brand.logo().version();
        logoType = brand.logo() == null ? null : brand.logo().type();
    }

    Brand toDomain() {
        return new Brand(
                name,
                new Color(primaryColor),
                color(secondaryColor),
                color(tertiaryColor),
                logoVersion == null ? null : new Logo(logoVersion, logoType),
                new Audit(createdBy, createdAt, updatedBy, updatedAt));
    }

    private static String hex(Color color) {
        return color == null ? null : color.hex();
    }

    private static Color color(String hex) {
        return hex == null ? null : new Color(hex);
    }
}
