package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TreasuryMarketDataProviderTest {

    @SuppressWarnings("unchecked")
    private HttpResponse<String> mockResponse(
            int statusCode,
            String body
    ) {
        HttpResponse<String> response = mock(HttpResponse.class);

        when(response.statusCode()).thenReturn(statusCode);
        when(response.body()).thenReturn(body);

        return response;
    }

    private String createXml(String... observations) {

        StringBuilder xml = new StringBuilder();

        xml.append("<feed>");

        for (String observation : observations) {
            xml.append("<entry>")
                    .append(observation)
                    .append("</entry>");
        }

        xml.append("</feed>");

        return xml.toString();
    }

    private String observation(
            String date,
            String oneMonth,
            String twoMonth,
            String twoYear
    ) {
        return "<NEW_DATE>" + date + "</NEW_DATE>"
                + "<BC_1MONTH>" + oneMonth + "</BC_1MONTH>"
                + "<BC_2MONTH>" + twoMonth + "</BC_2MONTH>"
                + "<BC_2YEAR>" + twoYear + "</BC_2YEAR>";
    }

    private TreasuryMarketDataProvider createProvider(
            HttpClient httpClient,
            String previousYearXml,
            String currentYearXml
    ) throws Exception {

        HttpResponse<String> previousResponse =
                mockResponse(200, previousYearXml);

        HttpResponse<String> currentResponse =
                mockResponse(200, currentYearXml);

        when(httpClient.send(
                any(java.net.http.HttpRequest.class),
                org.mockito.ArgumentMatchers
                        .<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(previousResponse, currentResponse);

        return new TreasuryMarketDataProvider(httpClient);
    }

    @Test
    void shouldSelectLatestObservationAcrossTwoYears()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        String previousYearXml = createXml(
                observation("2025-12-30", "3.90", "4.00", "4.20"),
                observation("2025-12-31", "4.00", "4.10", "4.30")
        );

        String currentYearXml = createXml(
                observation("2026-01-02", "4.50", "4.60", "4.70")
        );

        TreasuryMarketDataProvider provider = createProvider(
                httpClient,
                previousYearXml,
                currentYearXml
        );

        YieldCurve curve = provider.getYieldCurve(valuationDate);

        BigDecimal actualYield = curve.getYieldForDate(
                valuationDate.plusMonths(1)
        );

        assertEquals(
                0,
                new BigDecimal("0.04").compareTo(actualYield)
        );

        verify(httpClient, times(2)).send(
                any(java.net.http.HttpRequest.class),
                org.mockito.ArgumentMatchers
                        .<HttpResponse.BodyHandler<String>>any()
        );
    }

    @Test
    void shouldSelectLatestObservationBeforeValuationDate()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        LocalDate valuationDate = LocalDate.of(2026, 1, 10);

        String previousYearXml = createXml(
                observation("2025-12-31", "4.00", "4.10", "4.30")
        );

        String currentYearXml = createXml(
                observation("2026-01-05", "4.10", "4.20", "4.40"),
                observation("2026-01-09", "4.50", "4.60", "4.80"),
                observation("2026-01-12", "5.00", "5.10", "5.20")
        );

        TreasuryMarketDataProvider provider = createProvider(
                httpClient,
                previousYearXml,
                currentYearXml
        );

        YieldCurve curve = provider.getYieldCurve(valuationDate);

        BigDecimal actualYield = curve.getYieldForDate(
                valuationDate.plusMonths(1)
        );

        assertEquals(
                0,
                new BigDecimal("0.045").compareTo(actualYield)
        );
    }

    @Test
    void shouldConvertTreasuryPercentageIntoDecimal()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        LocalDate valuationDate = LocalDate.of(2026, 6, 1);

        String previousYearXml = createXml();

        String currentYearXml = createXml(
                observation("2026-05-29", "4.25", "4.50", "4.75")
        );

        TreasuryMarketDataProvider provider = createProvider(
                httpClient,
                previousYearXml,
                currentYearXml
        );

        YieldCurve curve = provider.getYieldCurve(valuationDate);

        BigDecimal actualYield = curve.getYieldForDate(
                valuationDate.plusMonths(1)
        );

        assertEquals(
                0,
                new BigDecimal("0.0425").compareTo(actualYield)
        );
    }

    @Test
    void shouldIgnoreUnavailableYieldTenors()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        LocalDate valuationDate = LocalDate.of(2026, 6, 1);

        String previousYearXml = createXml();

        String currentYearXml = createXml(
                "<NEW_DATE>2026-05-29</NEW_DATE>"
                + "<BC_1MONTH>N/A</BC_1MONTH>"
                + "<BC_2MONTH>4.25</BC_2MONTH>"
                + "<BC_2YEAR>null</BC_2YEAR>"
        );

        TreasuryMarketDataProvider provider = createProvider(
                httpClient,
                previousYearXml,
                currentYearXml
        );

        YieldCurve curve = provider.getYieldCurve(valuationDate);

        BigDecimal actualYield = curve.getYieldForDate(
                valuationDate.plusMonths(2)
        );

        assertEquals(
                0,
                new BigDecimal("0.0425").compareTo(actualYield)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> curve.getYieldForDate(
                        valuationDate.plusMonths(1)
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenNoMarketDataIsAvailable()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        TreasuryMarketDataProvider provider = createProvider(
                httpClient,
                createXml(),
                createXml()
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> provider.getYieldCurve(
                        LocalDate.of(2026, 1, 1)
                )
        );

        assertTrue(
                exception.getMessage().contains(
                        "Unable to retrieve Treasury market data"
                )
        );

        assertInstanceOf(
                IllegalStateException.class,
                exception.getCause()
        );
    }

    @Test
    void shouldThrowExceptionWhenTreasuryReturnsHttpError()
            throws Exception {

        HttpClient httpClient = mock(HttpClient.class);

        HttpResponse<String> errorResponse =
                mockResponse(500, "Internal Server Error");

        when(httpClient.send(
                any(java.net.http.HttpRequest.class),
                org.mockito.ArgumentMatchers
                        .<HttpResponse.BodyHandler<String>>any()
        )).thenReturn(errorResponse);

        TreasuryMarketDataProvider provider =
                new TreasuryMarketDataProvider(httpClient);

        assertThrows(
                IllegalStateException.class,
                () -> provider.getYieldCurve(
                        LocalDate.of(2026, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullValuationDate() {

        HttpClient httpClient = mock(HttpClient.class);

        TreasuryMarketDataProvider provider =
                new TreasuryMarketDataProvider(httpClient);

        assertThrows(
                IllegalArgumentException.class,
                () -> provider.getYieldCurve(null)
        );

        verifyNoInteractions(httpClient);
    }
}
