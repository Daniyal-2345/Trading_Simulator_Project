package com.mycompany.tradingsim;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountManagerTest {

    @BeforeEach
    void setUp() {
        UserSession.clearSession();
        AccountManager.getAssetQuantities().clear();
        AccountManager.getAssetAvgPrices().clear();
        AccountManager.updateMarketPrice("BTC/USD", 81057.0);
        AccountManager.updateMarketPrice("ETH/USD", 3540.0);
        AccountManager.updateMarketPrice("EUR/USD", 1.0845);
    }

    @AfterEach
    void tearDown() {
        UserSession.clearSession();
        AccountManager.getAssetQuantities().clear();
        AccountManager.getAssetAvgPrices().clear();
    }

    @Test
    void testDefaultCashBalanceForGuest() {
        assertEquals(100000.0, AccountManager.getCashBalance(), 0.001);
    }

    @Test
    void testHoldingsValueAndNetWorthCalculation() {
        AccountManager.getAssetQuantities().put("BTC/USD", 2.0);
        AccountManager.updateMarketPrice("BTC/USD", 50000.0);

        // 2.0 * 50000.0 = 100000.0 holdings value
        assertEquals(100000.0, AccountManager.getTotalHoldingsValue(), 0.001);

        // Guest cash balance (100000.0) + holdings (100000.0) = 200000.0
        assertEquals(200000.0, AccountManager.getTotalNetWorth(), 0.001);
    }

    @Test
    void testSellRejectsWhenInsufficientQuantity() {
        AccountManager.getAssetQuantities().put("ETH/USD", 1.0);

        boolean sold = AccountManager.processTrade("SELL", "ETH/USD", 5.0);

        assertFalse(sold);
        assertEquals(1.0, AccountManager.getAssetQuantities().get("ETH/USD"), 0.001);
    }
}