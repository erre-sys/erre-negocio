package ec.com.erre.business;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** The login of Keycloak, on another origin, may read the brand; nothing else crosses origins. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "erre.brand.login-origins=https://auth.example, https://auth2.example")
class BrandCorsTest {

    private static final String LOGIN = "https://auth.example";

    @Autowired WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc =
                MockMvcBuilders.webAppContextSetup(context)
                        .apply(SecurityMockMvcConfigurers.springSecurity())
                        .build();
    }

    @Test
    void theLoginReadsTheBrandFromItsOrigin() throws Exception {
        mvc.perform(get("/brand").header("Origin", LOGIN))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", LOGIN))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        mvc.perform(get("/brand").header("Origin", "https://auth2.example"))
                .andExpect(header().string("Access-Control-Allow-Origin", "https://auth2.example"));
    }

    @Test
    void anotherOriginCannotReadTheBrand() throws Exception {
        mvc.perform(get("/brand").header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void theLoginCannotChangeTheBrand() throws Exception {
        mvc.perform(
                        options("/brand")
                                .header("Origin", LOGIN)
                                .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isForbidden());
    }
}
