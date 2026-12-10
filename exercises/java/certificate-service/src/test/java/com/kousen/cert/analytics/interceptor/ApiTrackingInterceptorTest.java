package com.kousen.cert.analytics.interceptor;

import com.kousen.cert.analytics.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ApiTrackingInterceptorTest {

    private final AnalyticsService analyticsService = mock(AnalyticsService.class);
    private final ApiTrackingInterceptor interceptor = new ApiTrackingInterceptor(analyticsService);

    @Test
    void shouldTrackApiUsageUsingFirstForwardedForAddress() {
        // Given
        var request = new MockHttpServletRequest("GET", "/api/certificate");
        request.addHeader("X-Forwarded-For", "203.0.113.5, 10.0.0.1");
        request.addHeader("User-Agent", "JUnit");
        var response = new MockHttpServletResponse();

        // When
        assertThat(interceptor.preHandle(request, response, new Object())).isTrue();
        interceptor.afterCompletion(request, response, new Object(), null);

        // Then
        verify(analyticsService).trackApiUsageWithExtractedData(
                eq("/api/certificate"), anyLong(), eq("203.0.113.5"), eq("JUnit"));
    }

    @Test
    void shouldFallBackToRemoteAddrAndSkipTrackingWithoutStartTime() {
        // Given
        var request = new MockHttpServletRequest("GET", "/x");
        request.setRemoteAddr("192.0.2.9");
        var response = new MockHttpServletResponse();

        // When - afterCompletion without preHandle
        interceptor.afterCompletion(request, response, new Object(), null);
        verifyNoInteractions(analyticsService);

        interceptor.preHandle(request, response, new Object());
        interceptor.afterCompletion(request, response, new Object(), null);

        // Then
        verify(analyticsService).trackApiUsageWithExtractedData(
                eq("/x"), anyLong(), eq("192.0.2.9"), any());
    }

    @Test
    void shouldSwallowAnalyticsFailures() {
        // Given
        doThrow(new RuntimeException("boom")).when(analyticsService)
                .trackApiUsageWithExtractedData(any(), anyLong(), any(), any());
        var request = new MockHttpServletRequest("GET", "/x");
        var response = new MockHttpServletResponse();
        interceptor.preHandle(request, response, new Object());

        // When/Then - no exception propagates
        interceptor.afterCompletion(request, response, new Object(), null);
    }
}
