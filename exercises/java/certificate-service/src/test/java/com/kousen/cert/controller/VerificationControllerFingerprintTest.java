package com.kousen.cert.controller;

import com.kousen.cert.analytics.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ConcurrentModel;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class VerificationControllerFingerprintTest {

    private static final String KEYSTORE = "src/test/resources/keystores/test-keystore.p12";

    @Test
    void shouldComputeColonSeparatedSha256Fingerprint() {
        // Given
        assertThat(Files.exists(Path.of(KEYSTORE))).isTrue();

        // When
        var controller = new VerificationController(KEYSTORE, null);
        var model = new ConcurrentModel();
        controller.verifyPage(null, null, null, null, model, new MockHttpServletRequest());

        // Then - 32 bytes => 32 hex pairs joined by 31 colons
        assertThat((String) model.getAttribute("certificateFingerprint"))
                .matches("([0-9A-F]{2}:){31}[0-9A-F]{2}");
    }

    @Test
    void shouldTrackVerificationOnlyWhenCertificateIdProvided() {
        // Given
        var analytics = mock(AnalyticsService.class);
        var controller = new VerificationController(KEYSTORE, analytics);
        var request = new MockHttpServletRequest();

        // When
        controller.verifyPage("A", "B", "2025-01-01", "", new ConcurrentModel(), request);
        verify(analytics, never()).trackCertificateVerified(any(), any());
        controller.verifyPage("A", "B", "2025-01-01", "cert-1", new ConcurrentModel(), request);

        // Then
        verify(analytics).trackCertificateVerified(eq("cert-1"), eq(request));
    }

    @Test
    void shouldStillRenderWhenTrackingFails() {
        // Given
        var analytics = mock(AnalyticsService.class);
        doThrow(new RuntimeException("db down")).when(analytics).trackCertificateVerified(any(), any());
        var controller = new VerificationController(KEYSTORE, analytics);

        // When
        String view = controller.verifyPage(null, null, null, "cert-1", new ConcurrentModel(),
                new MockHttpServletRequest());

        // Then
        assertThat(view).isEqualTo("verify-certificate");
    }

    @Test
    void shouldReportUnavailableWhenEnvVarPathIsNotSet() {
        // When
        var controller = new VerificationController(KEYSTORE, null);
        String result = controller.generateCertificateFingerprint("${NO_SUCH_ENV_VAR_FOR_TEST}");

        // Then
        assertThat(result).contains("not available");
    }
}
