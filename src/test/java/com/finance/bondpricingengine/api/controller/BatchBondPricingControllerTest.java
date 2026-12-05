package com.finance.bondpricingengine.api.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricingResult;
import com.finance.bondpricingengine.core.BondPricingService;

@WebMvcTest(BatchBondPricingController.class)
class BatchBondPricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BondPricingService bondPricingService;

    private String createBondJson(int index) {
        return """
                {
                    "faceValue": %d,
                    "annualCouponRate": 0.08,
                    "paymentsPerYear": 2,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01",
                    "annualMarketYield": 0.07,
                    "dayCountConvention": "ACT_365_FIXED"
                }
                """.formatted(10000 + index);
    }

    private String createBatchJson(int size) {
        String bonds = IntStream.range(0, size)
                .mapToObj(this::createBondJson)
                .collect(Collectors.joining(","));

        return """
                {
                    "bonds": [%s]
                }
                """.formatted(bonds);
    }

    private void mockPricingService() {
        when(bondPricingService.priceBond(
                any(Bond.class),
                any(BigDecimal.class)
        )).thenAnswer(invocation -> {
            Bond bond = invocation.getArgument(0);

            return new BondPricingResult(
                    bond.getFaceValue(),
                    List.of()
            );
        });
    }

    @Test
    void shouldRejectEmptyBatch() throws Exception {

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bonds": []}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bondPricingService);
    }

    @Test
    void shouldRejectBatchExceeding100Bonds() throws Exception {

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBatchJson(101)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bondPricingService);
    }

    @Test
    void shouldRejectNullBondInsideBatch() throws Exception {

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bonds": [null]}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bondPricingService);
    }

    @Test
    void shouldProcessBatchBelowParallelThreshold() throws Exception {

        mockPricingService();

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBatchJson(9)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9));

        verify(bondPricingService, times(9))
                .priceBond(any(Bond.class), any(BigDecimal.class));
    }

    @Test
    void shouldProcessBatchAtParallelThreshold() throws Exception {

        mockPricingService();

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBatchJson(10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));

        verify(bondPricingService, times(10))
                .priceBond(any(Bond.class), any(BigDecimal.class));
    }

    @Test
    void shouldAcceptMaximumBatchOf100Bonds() throws Exception {

        mockPricingService();

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBatchJson(100)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(100));

        verify(bondPricingService, times(100))
                .priceBond(any(Bond.class), any(BigDecimal.class));
    }

    @Test
    void shouldPreserveInputOrderInParallelBatch() throws Exception {

        mockPricingService();

        mockMvc.perform(post("/api/bonds/price/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBatchJson(10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[0].calculatedPrice").value(10000))
                .andExpect(jsonPath("$[1].calculatedPrice").value(10001))
                .andExpect(jsonPath("$[9].calculatedPrice").value(10009));
    }
}
