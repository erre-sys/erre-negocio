package ec.com.erre.business;

import static ec.com.erre.business.ApiTokens.admin;
import static ec.com.erre.business.ApiTokens.cashier;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
 * The brand API end to end (security, validation, use case, PostgreSQL), each response checked
 * against the contract. Every test rolls back.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class BrandApiTest {

    private static final String AL_VACIO =
            """
            {"name": "  Al Vacío ", "primaryColor": "#7C2D12", "secondaryColor": "#1e3a8a"}
            """;

    @Autowired WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc =
                MockMvcBuilders.webAppContextSetup(context)
                        .apply(SecurityMockMvcConfigurers.springSecurity())
                        .build();
    }

    private static MockHttpServletRequestBuilder update(String body) {
        return put("/brand").contentType(MediaType.APPLICATION_JSON).content(body).with(csrf());
    }

    // --- Read -------------------------------------------------------------------------------

    @Test
    void anyoneReadsTheBrandWithoutAToken() throws Exception {
        mvc.perform(get("/brand"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("erre"))
                .andExpect(jsonPath("$.primaryColor").value("#0f766e"))
                .andExpect(jsonPath("$.secondaryColor").doesNotExist())
                .andExpect(header().exists("ETag"))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(ApiContract.matches("Brand"));
    }

    @Test
    void anUnchangedBrandAnswers304WithoutABody() throws Exception {
        var etag = mvc.perform(get("/brand")).andReturn().getResponse().getHeader("ETag");

        mvc.perform(get("/brand").header("If-None-Match", etag))
                .andExpect(status().isNotModified())
                .andExpect(content().string(""));
    }

    // --- Update -----------------------------------------------------------------------------

    @Test
    void theAdminSetsTheBrandAndEveryoneSeesIt() throws Exception {
        var before = mvc.perform(get("/brand")).andReturn().getResponse().getHeader("ETag");

        mvc.perform(update(AL_VACIO).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Al Vacío"))
                .andExpect(jsonPath("$.primaryColor").value("#7c2d12"))
                .andExpect(jsonPath("$.secondaryColor").value("#1e3a8a"))
                .andExpect(jsonPath("$.tertiaryColor").doesNotExist())
                .andExpect(header().string("ETag", not(before)))
                .andExpect(ApiContract.matches("Brand"));
        mvc.perform(get("/brand").header("If-None-Match", before))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Al Vacío"));
    }

    @Test
    void theResponseCarriesNothingButTheNameAndTheColors() throws Exception {
        mvc.perform(update(AL_VACIO).with(admin()))
                .andExpect(content().string(not(containsString("eromero"))))
                .andExpect(content().string(not(containsString("created"))));
    }

    @Test
    void anUnreadableColorIsRejectedWithItsContrast() throws Exception {
        var body =
                """
                {"name": "Al Vacío", "primaryColor": "#14b8a6", "tertiaryColor": "#fde68a"}
                """;

        mvc.perform(update(body).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("primaryColor"))
                .andExpect(
                        jsonPath("$.errors[0].message")
                                .value(
                                        "Con texto blanco no se lee bien (contraste 2,5:1; el"
                                                + " mínimo es 4,5:1). Elige un tono más oscuro."))
                .andExpect(jsonPath("$.errors[1].field").value("tertiaryColor"))
                .andExpect(ApiContract.matches("Problem"));
        mvc.perform(get("/brand")).andExpect(jsonPath("$.name").value("erre"));
    }

    @Test
    void aColorMustLookLikeRrggbb() throws Exception {
        mvc.perform(update("{\"name\": \"Al Vacío\", \"primaryColor\": \"rojo\"}").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("primaryColor"))
                .andExpect(jsonPath("$.errors[0].message").value("Debe ser un color como #0f766e."))
                .andExpect(ApiContract.matches("Problem"));
    }

    @Test
    void theNameAndThePrimaryColorAreRequired() throws Exception {
        mvc.perform(update("{}").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(
                        jsonPath("$.errors[?(@.field == 'name')].message").value("Es obligatorio."))
                .andExpect(
                        jsonPath("$.errors[?(@.field == 'primaryColor')].message")
                                .value("Es obligatorio."));
    }

    @Test
    void anUnknownFieldIsRejected() throws Exception {
        var body = "{\"name\": \"Al Vacío\", \"primaryColor\": \"#7c2d12\", \"logo\": \"x\"}";

        mvc.perform(update(body).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("logo"))
                .andExpect(
                        jsonPath("$.errors[0].message")
                                .value("Este campo no existe o no se puede cambiar."));
    }

    @Test
    void aBodyThatIsNotJsonIsRejected() throws Exception {
        mvc.perform(
                        put("/brand")
                                .contentType(MediaType.TEXT_PLAIN)
                                .content("hola")
                                .with(csrf())
                                .with(admin()))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"))
                .andExpect(ApiContract.matches("Problem"));
    }

    // --- Who --------------------------------------------------------------------------------

    @Test
    void onlyTheAdminChangesTheBrand() throws Exception {
        mvc.perform(update(AL_VACIO).with(cashier()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(ApiContract.matches("Problem"));
    }

    @Test
    void changingTheBrandNeedsAToken() throws Exception {
        mvc.perform(update(AL_VACIO)).andExpect(status().isUnauthorized());
    }
}
