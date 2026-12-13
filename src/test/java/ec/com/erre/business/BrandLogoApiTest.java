package ec.com.erre.business;

import static ec.com.erre.business.ApiTokens.admin;
import static ec.com.erre.business.ApiTokens.cashier;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * The logo end to end: security, the real type of the file, PostgreSQL and SeaweedFS over S3. The
 * database rolls back after each test; the object storage does not, so every test sets the logo it
 * needs.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class BrandLogoApiTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 1, 2};
    private static final byte[] JPEG = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0, 3, 4};

    @Autowired WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc =
                MockMvcBuilders.webAppContextSetup(context)
                        .apply(SecurityMockMvcConfigurers.springSecurity())
                        .build();
    }

    private static MockHttpServletRequestBuilder upload(String mediaType, byte[] content) {
        return put("/brand/logo").contentType(mediaType).content(content).with(csrf());
    }

    @Test
    void theAdminUploadsALogoAndAnyoneSeesItWithoutAToken() throws Exception {
        var version =
                JsonPath.<String>read(
                        mvc.perform(upload("image/png", PNG).with(admin()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.logoVersion").isString())
                                .andExpect(ApiContract.matches("Brand"))
                                .andReturn()
                                .getResponse()
                                .getContentAsString(),
                        "$.logoVersion");

        mvc.perform(get("/brand")).andExpect(jsonPath("$.logoVersion").value(version));
        mvc.perform(get("/brand/logo"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG))
                .andExpect(header().string("ETag", "\"" + version + "\""))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        mvc.perform(get("/brand/logo").header("If-None-Match", "\"" + version + "\""))
                .andExpect(status().isNotModified());
    }

    @Test
    void aNewLogoReplacesTheOldOneAndKeepsItsRealType() throws Exception {
        mvc.perform(upload("image/png", PNG).with(admin()));

        // Sent as PNG, but the bytes are a JPEG: the bytes win
        mvc.perform(upload("image/png", JPEG).with(admin())).andExpect(status().isOk());

        mvc.perform(get("/brand/logo"))
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(JPEG));
    }

    @Test
    void aFileThatIsNotAnImageIsRejected() throws Exception {
        var svg = "<svg onload=\"alert(1)\"/>".getBytes(StandardCharsets.UTF_8);

        mvc.perform(upload("image/png", svg).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_LOGO"))
                .andExpect(
                        jsonPath("$.detail").value("El logo debe ser una imagen PNG, JPEG o WebP."))
                .andExpect(ApiContract.matches("Problem"));
    }

    @Test
    void aLogoLargerThanOneMegabyteIsRejected() throws Exception {
        var tooLarge = Arrays.copyOf(PNG, 1024 * 1024 + 10);

        mvc.perform(upload("image/png", tooLarge).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El logo debe pesar hasta 1 MB."));
    }

    @Test
    void anotherTypeOfFileIsRejectedByItsHeader() throws Exception {
        mvc.perform(upload("image/svg+xml", PNG).with(admin()))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void theAdminRemovesTheLogo() throws Exception {
        mvc.perform(upload("image/png", PNG).with(admin()));

        mvc.perform(delete("/brand/logo").with(csrf()).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logoVersion").doesNotExist());
        mvc.perform(get("/brand/logo"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LOGO_NOT_FOUND"))
                .andExpect(ApiContract.matches("Problem"));
    }

    @Test
    void onlyTheAdminChangesTheLogo() throws Exception {
        mvc.perform(upload("image/png", PNG).with(cashier())).andExpect(status().isForbidden());
        mvc.perform(delete("/brand/logo").with(csrf()).with(cashier()))
                .andExpect(status().isForbidden());
        mvc.perform(upload("image/png", PNG)).andExpect(status().isUnauthorized());
    }

    @Test
    void changingTheColorsKeepsTheLogo() throws Exception {
        mvc.perform(upload("image/png", PNG).with(admin()));

        mvc.perform(
                        put("/brand")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\": \"Al Vacío\", \"primaryColor\": \"#7c2d12\"}")
                                .with(csrf())
                                .with(admin()))
                .andExpect(jsonPath("$.logoVersion").isString());
    }
}
