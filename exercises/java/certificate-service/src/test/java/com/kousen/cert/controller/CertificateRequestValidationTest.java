package com.kousen.cert.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kousen.cert.analytics.service.AnalyticsService;
import com.kousen.cert.analytics.service.CertificateMetadataService;
import com.kousen.cert.service.CertificateStorageService;
import com.kousen.cert.service.PdfService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CertificateController.class)
@ActiveProfiles("test")
class CertificateRequestValidationTest {

    private static final String VALID_NAME = "Grace Hopper";
    private static final String VALID_BOOK = "Making Java Groovy";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PdfService pdfService;

    @MockitoBean
    private CertificateStorageService storageService;

    @MockitoBean
    private AnalyticsService analyticsService;

    @MockitoBean
    private CertificateMetadataService metadataService;

    private ResultActions postJson(String json) throws Exception {
        return mockMvc.perform(post("/api/certificates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions postFields(Object name, Object book, Object email) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        if (name != null) body.put("purchaserName", name);
        if (book != null) body.put("bookTitle", book);
        if (email != null) body.put("purchaserEmail", email);
        return postJson(objectMapper.writeValueAsString(body));
    }

    private ResultActions expectValidationError(ResultActions result, String key, String message) throws Exception {
        return result
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors['" + key + "']").value(message));
    }

    private void stubSuccessfulGeneration() throws Exception {
        Path tempPdf = Files.createTempFile("test-cert-", ".pdf");
        tempPdf.toFile().deleteOnExit();
        try (PDDocument doc = new PDDocument()) {
            doc.addPage(new PDPage());
            doc.save(tempPdf.toFile());
        }
        when(pdfService.createPdf(any())).thenReturn(tempPdf);
        when(storageService.storeCertificate(any(), any())).thenReturn(tempPdf);
    }

    private static String emailOfLength(int total) {
        // 64-char local part, '@', then dot-separated domain labels of at most 63 chars, ending in ".com"
        String local = "a".repeat(64);
        int domainLength = total - local.length() - 1;
        int labelsLength = domainLength - ".com".length();
        StringBuilder domain = new StringBuilder();
        while (labelsLength > 0) {
            int len = Math.min(63, labelsLength);
            if (labelsLength - len == 1) len--; // avoid a lone dot-separator with an empty label
            domain.append("d".repeat(len));
            labelsLength -= len;
            if (labelsLength > 0) {
                domain.append('.');
                labelsLength--;
            }
        }
        return local + "@" + domain + ".com";
    }

    // ---- purchaserName ----

    @Test
    void shouldRejectMissingPurchaserName() throws Exception {
        expectValidationError(postFields(null, VALID_BOOK, null),
                "purchaserName", "Purchaser name is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankPurchaserName(String name) throws Exception {
        expectValidationError(postFields(name, VALID_BOOK, null),
                "purchaserName", "Purchaser name is required");
    }

    @Test
    void shouldRejectPurchaserNameLongerThan100Characters() throws Exception {
        expectValidationError(postFields("a".repeat(101), VALID_BOOK, null),
                "purchaserName", "Purchaser name must be at most 100 characters");
    }

    @Test
    void shouldAcceptPurchaserNameOfExactly100Characters() throws Exception {
        stubSuccessfulGeneration();
        postFields("a".repeat(100), VALID_BOOK, null)
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Grace\nHopper", "Grace\tHopper", "Grace\u0000Hopper",
            "Grace\u202EHopper", "Grace\u200BHopper"})
    void shouldRejectPurchaserNameWithControlCharacters(String name) throws Exception {
        expectValidationError(postFields(name, VALID_BOOK, null),
                "purchaserName", "Purchaser name must not contain control characters");
    }

    // ---- bookTitle ----

    @Test
    void shouldRejectMissingBookTitle() throws Exception {
        expectValidationError(postFields(VALID_NAME, null, null),
                "bookTitle", "Book title is required");
    }

    @Test
    void shouldRejectBlankBookTitle() throws Exception {
        // Blank also fails @ValidBookTitle, so only assert a bookTitle error exists
        postFields(VALID_NAME, "   ", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.bookTitle").exists());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Not A Real Book", "kotlin cookbook", "Kotlin Cookbook ", "Kotlin"})
    void shouldRejectBookTitleNotInAllowedList(String title) throws Exception {
        expectValidationError(postFields(VALID_NAME, title, null),
                "bookTitle", "Invalid book title");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Gradle Recipes for Android",
            "Help Your Boss Help You",
            "Kotlin Cookbook",
            "Making Java Groovy",
            "Mockito Made Clear",
            "Modern Java Recipes"
    })
    void shouldAcceptEachAllowedBookTitle(String title) throws Exception {
        stubSuccessfulGeneration();
        postFields(VALID_NAME, title, null)
                .andExpect(status().isOk());
    }

    // ---- purchaserEmail ----

    @Test
    void shouldRejectMalformedEmail() throws Exception {
        String result = postFields(VALID_NAME, VALID_BOOK, "not-an-email")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400))
                .andReturn().getResponse().getContentAsString();
        String key = objectMapper.readTree(result).get("errors").fieldNames().next();
        org.junit.jupiter.api.Assertions.assertTrue(key.startsWith("purchaserEmail"), "unexpected key " + key);
        org.junit.jupiter.api.Assertions.assertEquals("Invalid email format",
                objectMapper.readTree(result).get("errors").get(key).asText());
    }

    @Test
    void shouldRejectEmailLongerThan254Characters() throws Exception {
        // Valid format (local part 64 chars, domain labels <= 63 chars), 255 characters in total
        String email = emailOfLength(255);
        org.junit.jupiter.api.Assertions.assertEquals(255, email.length());

        String result = postFields(VALID_NAME, VALID_BOOK, email)
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        var errors = objectMapper.readTree(result).get("errors");
        String key = errors.fieldNames().next();
        org.junit.jupiter.api.Assertions.assertTrue(key.startsWith("purchaserEmail"), "unexpected key " + key);
        org.junit.jupiter.api.Assertions.assertEquals("Email must be at most 254 characters", errors.get(key).asText());
    }

    @Test
    void shouldAcceptEmailOfExactly254Characters() throws Exception {
        stubSuccessfulGeneration();
        String email = emailOfLength(254);
        org.junit.jupiter.api.Assertions.assertEquals(254, email.length());

        postFields(VALID_NAME, VALID_BOOK, email)
                .andExpect(status().isOk());
    }

    @Test
    void shouldAcceptRequestWithoutEmail() throws Exception {
        stubSuccessfulGeneration();
        postFields(VALID_NAME, VALID_BOOK, null)
                .andExpect(status().isOk());
    }

    // ---- happy path and malformed bodies ----

    @Test
    void shouldStillReturnPdfForFullyValidRequest() throws Exception {
        stubSuccessfulGeneration();
        postFields(VALID_NAME, VALID_BOOK, "grace@example.com")
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        postJson("{ \"purchaserName\": ")
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingRequestBody() throws Exception {
        mockMvc.perform(post("/api/certificates").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
