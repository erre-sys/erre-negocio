package ec.com.erre.business.infrastructure.in.rest;

import ec.com.erre.business.application.BrandChanges;
import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Color;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code PUT /brand} (contract: {@code BrandUpdate}): the whole brand. A color left out is
 * removed. Unknown fields are rejected.
 */
record BrandUpdateRequest(
        @NotBlank(message = "{field.required}")
                @Size(max = Brand.NAME_MAX, message = "{brand.name.invalid}")
                String name,
        @NotNull(message = "{field.required}")
                @Pattern(regexp = ApiPatterns.COLOR, message = "{color.invalid}")
                String primaryColor,
        @Pattern(regexp = ApiPatterns.COLOR, message = "{color.invalid}") String secondaryColor,
        @Pattern(regexp = ApiPatterns.COLOR, message = "{color.invalid}") String tertiaryColor) {

    BrandChanges toChanges() {
        return new BrandChanges(
                name.strip(), new Color(primaryColor), color(secondaryColor), color(tertiaryColor));
    }

    private static Color color(String hex) {
        return hex == null ? null : new Color(hex);
    }
}
