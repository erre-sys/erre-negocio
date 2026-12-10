package ec.com.erre.business.infrastructure.in.rest;

import ec.com.erre.business.application.BrandService;
import ec.com.erre.business.domain.LogoImage;
import ec.com.erre.business.infrastructure.security.Permissions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The brand of the business (ADR 0032): {@code /brand}, public as {@code /api/v1/negocio/brand}
 * (the Ingress strips the prefix). Reading is public, because the login shows the brand before
 * anyone signs in; only the admin changes it.
 *
 * <p>Responses carry an {@code ETag} and {@code Cache-Control: no-cache}: the browser keeps the
 * brand and asks each time whether it changed, and gets a 304 without a body when it did not.
 *
 * <p>The logo is a file of its own ({@code /brand/logo}): public to read, only the admin changes
 * it. It is sent as the raw body of the request (PNG, JPEG or WebP), and read up to 1 MB and one
 * byte, so a larger file never fills the memory.
 */
@RestController
@RequestMapping("/brand")
public class BrandController {

    private static final String CAN_UPDATE = "hasAuthority('" + Permissions.BRAND_UPDATE + "')";

    private final BrandService brands;

    public BrandController(BrandService brands) {
        this.brands = brands;
    }

    @GetMapping
    public ResponseEntity<BrandResponse> get() {
        return withEtag(BrandResponse.from(brands.get()));
    }

    @PutMapping
    @PreAuthorize(CAN_UPDATE)
    public ResponseEntity<BrandResponse> update(@Valid @RequestBody BrandUpdateRequest request) {
        return withEtag(BrandResponse.from(brands.update(request.toChanges())));
    }

    @GetMapping("/logo")
    public ResponseEntity<byte[]> logo() {
        var logo = brands.logo();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .eTag('"' + logo.version() + '"')
                .contentType(MediaType.parseMediaType(logo.type().mediaType()))
                .body(logo.content());
    }

    @PutMapping(
            path = "/logo",
            consumes = {MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_JPEG_VALUE, "image/webp"})
    @PreAuthorize(CAN_UPDATE)
    public ResponseEntity<BrandResponse> changeLogo(HttpServletRequest request) throws IOException {
        var content = request.getInputStream().readNBytes(LogoImage.MAX_BYTES + 1);
        return withEtag(BrandResponse.from(brands.changeLogo(content)));
    }

    @DeleteMapping("/logo")
    @PreAuthorize(CAN_UPDATE)
    public ResponseEntity<BrandResponse> removeLogo() {
        return withEtag(BrandResponse.from(brands.removeLogo()));
    }

    private static ResponseEntity<BrandResponse> withEtag(BrandResponse brand) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .eTag(brand.etag())
                .body(brand);
    }
}
