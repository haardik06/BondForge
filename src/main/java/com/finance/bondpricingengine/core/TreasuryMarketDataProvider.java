
package com.finance.bondpricingengine.core;

import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public class TreasuryMarketDataProvider implements MarketDataProvider {

    private static final String TREASURY_URL =
            "https://home.treasury.gov/resource-center/data-chart-center/"
            + "interest-rates/pages/xml";

    private final HttpClient httpClient;

    // Default constructor used by the application.
    public TreasuryMarketDataProvider() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build());
    }

    // Package-private constructor used by automated tests.
    TreasuryMarketDataProvider(HttpClient httpClient) {

        if (httpClient == null) {
            throw new IllegalArgumentException(
                    "HTTP client cannot be null"
            );
        }

        this.httpClient = httpClient;
    }

    @Override
    public YieldCurve getYieldCurve(LocalDate valuationDate) {

        if (valuationDate == null) {
            throw new IllegalArgumentException(
                    "Valuation date cannot be null"
            );
        }

        try {
            // Fetch both years to handle dates near January 1.
            String previousYearXml = fetchYear(
                    valuationDate.getYear() - 1
            );

            String currentYearXml = fetchYear(
                    valuationDate.getYear()
            );

            TreasuryObservation previousYearObservation =
                    findLatestObservation(
                            previousYearXml,
                            valuationDate
                    );

            TreasuryObservation currentYearObservation =
                    findLatestObservation(
                            currentYearXml,
                            valuationDate
                    );

            TreasuryObservation selectedObservation =
                    selectLatest(
                            previousYearObservation,
                            currentYearObservation
                    );

            if (selectedObservation == null) {
                throw new IllegalStateException(
                        "No Treasury market data available for "
                                + valuationDate
                );
            }

            return buildYieldCurve(
                    selectedObservation.entry(),
                    valuationDate
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Treasury market-data request was interrupted",
                    exception
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to retrieve Treasury market data",
                    exception
            );
        }
    }

    private String fetchYear(int year) throws Exception {

        String url = TREASURY_URL
                + "?data=daily_treasury_yield_curve"
                + "&field_tdr_date_value="
                + year;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/xml")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Treasury API returned HTTP "
                            + response.statusCode()
                            + " for year "
                            + year
            );
        }

        return response.body();
    }

    private TreasuryObservation findLatestObservation(
            String xml,
            LocalDate valuationDate
    ) throws Exception {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        // Secure XML parsing configuration.
        factory.setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING,
                true
        );

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        factory.setFeature(
                "http://xml.org/sax/features/external-general-entities",
                false
        );

        factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false
        );

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setNamespaceAware(true);

        Document document = factory.newDocumentBuilder().parse(
                new InputSource(new StringReader(xml))
        );

        NodeList entries =
                document.getElementsByTagNameNS("*", "entry");

        TreasuryObservation latest = null;

        // Find the latest observation on or before valuationDate.
        for (int i = 0; i < entries.getLength(); i++) {

            Element entry = (Element) entries.item(i);

            String dateValue = getFieldValue(
                    entry,
                    "NEW_DATE"
            );

            if (dateValue == null || dateValue.length() < 10) {
                continue;
            }

            LocalDate observationDate = LocalDate.parse(
                    dateValue.substring(0, 10)
            );

            if (!observationDate.isAfter(valuationDate)
                    && (latest == null
                    || observationDate.isAfter(latest.date()))) {

                latest = new TreasuryObservation(
                        entry,
                        observationDate
                );
            }
        }

        return latest;
    }

    private TreasuryObservation selectLatest(
            TreasuryObservation first,
            TreasuryObservation second
    ) {

        if (first == null) {
            return second;
        }

        if (second == null) {
            return first;
        }

        return second.date().isAfter(first.date())
                ? second
                : first;
    }

    private YieldCurve buildYieldCurve(
            Element selectedEntry,
            LocalDate valuationDate
    ) {

        List<YieldCurvePoint> points = new ArrayList<>();

        addPoint(points, selectedEntry, valuationDate,
                "BC_1MONTH", 1, false);

        addPoint(points, selectedEntry, valuationDate,
                "BC_2MONTH", 2, false);

        addPoint(points, selectedEntry, valuationDate,
                "BC_3MONTH", 3, false);

        addPoint(points, selectedEntry, valuationDate,
                "BC_4MONTH", 4, false);

        addPoint(points, selectedEntry, valuationDate,
                "BC_6MONTH", 6, false);

        addPoint(points, selectedEntry, valuationDate,
                "BC_1YEAR", 1, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_2YEAR", 2, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_3YEAR", 3, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_5YEAR", 5, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_7YEAR", 7, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_10YEAR", 10, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_20YEAR", 20, true);

        addPoint(points, selectedEntry, valuationDate,
                "BC_30YEAR", 30, true);

        if (points.isEmpty()) {
            throw new IllegalStateException(
                    "Treasury response contains no usable yield points"
            );
        }

        return new YieldCurve(valuationDate, points);
    }

    private void addPoint(
            List<YieldCurvePoint> points,
            Element entry,
            LocalDate valuationDate,
            String field,
            int tenor,
            boolean years
    ) {

        String value = getFieldValue(entry, field);

        if (value == null || value.isBlank()
                || value.equalsIgnoreCase("N/A")
                || value.equalsIgnoreCase("null")) {
            return;
        }

        // Treasury quotes are percentages.
        // Example: 4.25 becomes 0.0425.
        BigDecimal annualYield = new BigDecimal(value)
                .divide(new BigDecimal("100"));

        LocalDate maturityDate = years
                ? valuationDate.plusYears(tenor)
                : valuationDate.plusMonths(tenor);

        points.add(
                new YieldCurvePoint(
                        maturityDate,
                        annualYield
                )
        );
    }

    private String getFieldValue(
            Element entry,
            String fieldName
    ) {

        NodeList nodes = entry.getElementsByTagNameNS(
                "*",
                fieldName
        );

        if (nodes.getLength() == 0) {
            return null;
        }

        return nodes.item(0).getTextContent().trim();
    }

    private record TreasuryObservation(
            Element entry,
            LocalDate date
    ) {
    }
}
