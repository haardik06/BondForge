
package com.finance.bondpricingengine.core;

import java.time.LocalDate;

public interface MarketDataProvider {

    YieldCurve getYieldCurve(LocalDate valuationDate);
}
