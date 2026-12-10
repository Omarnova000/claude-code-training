package com.kousen.cert.analytics.controller;

import com.kousen.cert.analytics.model.AnalyticsDTO;
import com.kousen.cert.analytics.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AnalyticsControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        var service = mock(AnalyticsService.class);
        var summary = new AnalyticsDTO.Summary(10, 1, 4, 8, 3, 5, 12.5, "Modern Java");
        var perf = new AnalyticsDTO.PerformanceMetrics(10, 5, 15, 9, 1, 0.9);
        var dashboard = new AnalyticsDTO.DashboardData(
                summary,
                List.of(new AnalyticsDTO.TimeSeriesData(Instant.parse("2025-01-01T00:00:00Z"), 2)),
                List.of(new AnalyticsDTO.BookPopularity("Modern Java", 7, 70.0)),
                List.of(), perf, Map.of());
        when(service.getDashboardData()).thenReturn(dashboard);
        mockMvc = MockMvcBuilders.standaloneSetup(new AnalyticsController(service)).build();
    }

    @Test
    void shouldReturnSummaryFromDashboardData() throws Exception {
        mockMvc.perform(get("/api/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCertificates").value(10))
                .andExpect(jsonPath("$.mostPopularBook").value("Modern Java"));
    }

    @Test
    void shouldReturnTrendsBooksAndPerformanceSlices() throws Exception {
        mockMvc.perform(get("/api/analytics/trends"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].count").value(2));
        mockMvc.perform(get("/api/analytics/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookTitle").value("Modern Java"));
        mockMvc.perform(get("/api/analytics/performance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successRate").value(0.9));
        mockMvc.perform(get("/api/analytics/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalVerifications").value(3));
    }
}
