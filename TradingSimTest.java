package com.mycompany.tradingsim;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TradingSimTest {

    @Test
    void testGuestWalletAnonymization() {
        assertEquals("Xcb0000000", TradingSim.BlockchainUtils.getAnonymizedWallet("Guest"));
        assertEquals("Xcb0000000", TradingSim.BlockchainUtils.getAnonymizedWallet(null));
    }

    @Test
    void testUserWalletIsDeterministicAndPrefixed() {
        String wallet1 = TradingSim.BlockchainUtils.getAnonymizedWallet("daniyal01");
        String wallet2 = TradingSim.BlockchainUtils.getAnonymizedWallet("daniyal01");

        assertNotNull(wallet1);
        assertTrue(wallet1.startsWith("Xcb"));
        assertEquals(wallet1, wallet2);
        assertNotEquals("Xcb0000000", wallet1);
    }

    @Test
    void testBlockCreationAndHashIntegrity() {
        TradingSim.Block genesis = new TradingSim.Block(0, "Genesis Block", "0");
        TradingSim.Block block1 = new TradingSim.Block(1, "BUY BTC/USD", genesis.getHash());

        assertEquals(0, genesis.getIndex());
        assertEquals("0", genesis.getPreviousHash());
        assertNotNull(genesis.getHash());
        assertFalse(genesis.getHash().isEmpty());

        assertEquals(1, block1.getIndex());
        assertEquals(genesis.getHash(), block1.getPreviousHash());
        assertNotEquals(genesis.getHash(), block1.getHash());
    }
}