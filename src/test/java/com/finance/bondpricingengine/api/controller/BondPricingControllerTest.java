package com.finance.bondpricingengine.api.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.finance.bondpricingengine.analytics.BondAnalyticsService;
import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricingResult;
import com.finance.bondpricingengine.core.BondPricingService;
import com.finance.bondpricingengine.core.CashFlow;
import com.finance.bondpricingengine.core.DayCountConvention;

@WebMvcTest(BondPricingController.class)
class BondPricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BondPricingService bondPricingService;

    @MockitoBean
    private BondAnalyticsService bondAnalyticsService;

    private BondPricingResult createPricingResult() {

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("500.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("500.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 7, 1),
                        new BigDecimal("500.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("500.00"),
                        new BigDecimal("10000.00")
                )
        );

        return new BondPricingResult(
                new BigDecimal("9653.49"),
                cashFlows
        );
    }

    private String createRequestJson(String convention) {

        String conventionField = convention == null
                ? ""
                : ",\n\"dayCountConvention\": \"" + convention + "\"";

        return """
                {
                    "faceValue": 10000,
                    "annualCouponRate": 0.10,
                    "paymentsPerYear": 2,
                    "issueDate": "2026-01-01",
                    "maturityDate": "2028-01-01",
                    "annualMarketYield": 0.12
                """ + conventionField + """
                }
                """;
    }

    private void verifyDayCountConvention(
            DayCountConvention expectedConvention
    ) {

        ArgumentCaptor<Bond> bondCaptor =
                ArgumentCaptor.forClass(Bond.class);

        verify(bondPricingService).priceBond(
                bondCaptor.capture(),
                any(BigDecimal.class)
        );

        assertEquals(
                expectedConvention,
                bondCaptor.getValue().getDayCountConvention()
        );
    }

    @Test
    void shouldCalculateBondPriceSuccessfully() throws Exception {

        when(bondPricingService.priceBond(
                any(Bond.class),
                any(BigDecimal.class)
        )).thenReturn(createPricingResult());

        mockMvc.perform(post("/api/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestJson(null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calculatedPrice").value(9653.49))
                .andExpect(jsonPath("$.cashFlows.length()").value(4))
                .andExpect(jsonPath("$.cashFlows[0].couponAmount").value(500.00))
                .andExpect(jsonPath("$.cashFlows[3].principalAmount").value(10000.00))
                .andExpect(jsonPath("$.cashFlows[3].totalAmount").value(10500.00));

        verifyDayCountConvention(DayCountConvention.ACT_365_FIXED);
    }

    @Test
    void shouldUseAct360WhenSpecified() throws Exception {

        when(bondPricingService.priceBond(
                any(Bond.class),
                any(BigDecimal.class)
        )).thenReturn(createPricingResult());

        mockMvc.perform(post("/api/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestJson("ACT_360")))
                .andExpect(status().isOk());

        verifyDayCountConvention(DayCountConvention.ACT_360);
    }

    @Test
    void shouldUseThirty360USWhenSpecified() throws Exception {

        when(bondPricingService.priceBond(
                any(Bond.class),
                any(BigDecimal.class)
        )).thenReturn(createPricingResult());

        mockMvc.perform(post("/api/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestJson("THIRTY_360_US")))
                .andExpect(status().isOk());

        verifyDayCountConvention(DayCountConvention.THIRTY_360_US);
    }

    @Test
    void shouldRejectInvalidDayCountConvention() throws Exception {

        mockMvc.perform(post("/api/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestJson("ACT_370")))
                .andExpect(status().isBadRequest());
    }
}
