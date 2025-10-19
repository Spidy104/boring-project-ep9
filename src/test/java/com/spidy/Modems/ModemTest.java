package com.spidy.Modems;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for Modem BER calculations.
 * Verifies analytic BER formulas against known values and sanity checks.
 */
class ModemTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testBpskBerAtHighSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        // At high SNR (20 dB), BER should be very low
        double ber = bpsk.ber(20.0);
        assertTrue(ber < 1e-6, "BPSK BER at 20 dB should be < 1e-6, got: " + ber);
        assertTrue(ber >= 1e-12, "BER should be clamped to >= 1e-12, got: " + ber);
    }

    @Test
    void testBpskBerAtLowSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        // At low SNR (0 dB), BER should be moderate
        double ber = bpsk.ber(0.0);
        assertTrue(ber > 0.05 && ber < 0.15, "BPSK BER at 0 dB should be ~0.08, got: " + ber);
    }

    @Test
    void testBpskBerMonotonicity() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        // BER should decrease as SNR increases
        double ber1 = bpsk.ber(0.0);
        double ber2 = bpsk.ber(5.0);
        double ber3 = bpsk.ber(10.0);
        assertTrue(ber1 > ber2, "BER should decrease with increasing SNR");
        assertTrue(ber2 > ber3, "BER should decrease with increasing SNR");
    }

    @Test
    void testQpskBerAtHighSNR() {
        Modem qpsk = new Modem("QPSK", 2, 15);
        double ber = qpsk.ber(20.0);
        assertTrue(ber < 1e-5, "QPSK BER at 20 dB should be very low, got: " + ber);
    }

    @Test
    void testQpskBerAtLowSNR() {
        Modem qpsk = new Modem("QPSK", 2, 15);
        double ber = qpsk.ber(5.0);
        assertTrue(ber > 0.01 && ber < 0.1, "QPSK BER at 5 dB should be moderate, got: " + ber);
    }

    @Test
    void test16QamBerAtHighSNR() {
        Modem qam16 = new Modem("16QAM", 4, 20);
        double ber = qam16.ber(25.0);
        assertTrue(ber < 1e-4, "16QAM BER at 25 dB should be low, got: " + ber);
    }

    @Test
    void test16QamBerAtLowSNR() {
        Modem qam16 = new Modem("16QAM", 4, 20);
        double ber = qam16.ber(10.0);
        assertTrue(ber > 0.001 && ber < 0.1, "16QAM BER at 10 dB should be moderate, got: " + ber);
    }

    @Test
    void test64QamBerAtHighSNR() {
        Modem qam64 = new Modem("64QAM", 6, 25);
        double ber = qam64.ber(30.0);
        assertTrue(ber < 1e-3, "64QAM BER at 30 dB should be low, got: " + ber);
    }

    @Test
    void test64QamBerAtLowSNR() {
        Modem qam64 = new Modem("64QAM", 6, 25);
        double ber = qam64.ber(15.0);
        assertTrue(ber > 0.001 && ber < 0.2, "64QAM BER at 15 dB should be moderate, got: " + ber);
    }

    @Test
    void testBerClampingAtVeryLowSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        double ber = bpsk.ber(-10.0);
        assertTrue(ber <= 0.5, "BER should be clamped to <= 0.5, got: " + ber);
        assertTrue(ber >= 1e-12, "BER should be clamped to >= 1e-12, got: " + ber);
    }

    @Test
    void testBerClampingAtVeryHighSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        double ber = bpsk.ber(50.0);
        assertEquals(1e-12, ber, EPSILON, "BER at very high SNR should be clamped to 1e-12");
    }

    @Test
    void testThroughputAtHighSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        double throughput = bpsk.throughput(20.0);
        // At high SNR, throughput should be close to bitsPerSymbol
        assertTrue(throughput > 0.99 && throughput <= 1.0,
            "BPSK throughput at high SNR should be ~1.0, got: " + throughput);
    }

    @Test
    void testThroughputAtLowSNR() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        double throughput = bpsk.throughput(-5.0);
        // At low SNR, throughput should be significantly reduced
        assertTrue(throughput < 0.9, "BPSK throughput at low SNR should be reduced, got: " + throughput);
    }

    @Test
    void testQpskThroughputHigherBitsPerSymbol() {
        Modem qpsk = new Modem("QPSK", 2, 15);
        double throughput = qpsk.throughput(20.0);
        // QPSK has 2 bits per symbol
        assertTrue(throughput > 1.9 && throughput <= 2.0,
            "QPSK throughput at high SNR should be ~2.0, got: " + throughput);
    }

    @Test
    void test16QamThroughputHigherBitsPerSymbol() {
        Modem qam16 = new Modem("16QAM", 4, 20);
        double throughput = qam16.throughput(25.0);
        // 16QAM has 4 bits per symbol
        assertTrue(throughput > 3.9 && throughput <= 4.0,
            "16QAM throughput at high SNR should be ~4.0, got: " + throughput);
    }

    @Test
    void testUnknownModemDefaultsBerToSmallValue() {
        Modem unknown = new Modem("UNKNOWN", 8, 30);
        double ber = unknown.ber(10.0);
        assertEquals(1e-6, ber, EPSILON, "Unknown modem should default to conservative BER of 1e-6");
    }

    @Test
    void testBpskVsQpskBerComparison() {
        Modem bpsk = new Modem("BPSK", 1, 10);
        Modem qpsk = new Modem("QPSK", 2, 15);

        // At same Es/N0, BPSK and QPSK should have similar BER (QPSK uses k=2, so Eb/N0 is 3dB lower)
        // But QPSK has 2x throughput
        double snr = 10.0;
        double bpskBer = bpsk.ber(snr);
        double qpskBer = qpsk.ber(snr);

        // QPSK should have higher BER at same Es/N0 due to Eb/N0 being 3dB lower
        assertTrue(qpskBer > bpskBer,
            "QPSK BER should be higher than BPSK at same Es/N0, BPSK: " + bpskBer + ", QPSK: " + qpskBer);
    }

    @Test
    void testHigherOrderModulationNeedsHigherSNR() {
        double snr = 15.0;
        Modem bpsk = new Modem("BPSK", 1, 10);
        Modem qpsk = new Modem("QPSK", 2, 15);
        Modem qam16 = new Modem("16QAM", 4, 20);
        Modem qam64 = new Modem("64QAM", 6, 25);

        double berBpsk = bpsk.ber(snr);
        double berQpsk = qpsk.ber(snr);
        double berQam16 = qam16.ber(snr);
        double berQam64 = qam64.ber(snr);

        // At same SNR, higher-order modulation should have higher BER
        assertTrue(berQpsk >= berBpsk * 0.8, "QPSK BER should be similar or higher than BPSK");
        assertTrue(berQam16 > berQpsk, "16QAM BER should be higher than QPSK");
        assertTrue(berQam64 > berQam16, "64QAM BER should be higher than 16QAM");
    }

    @Test
    void testModemRecordEquality() {
        Modem m1 = new Modem("BPSK", 1, 10);
        Modem m2 = new Modem("BPSK", 1, 10);
        Modem m3 = new Modem("QPSK", 2, 15);

        assertEquals(m1, m2, "Modems with same parameters should be equal");
        assertNotEquals(m1, m3, "Modems with different parameters should not be equal");
    }

    @Test
    void testModemToString() {
        Modem modem = new Modem("BPSK", 1, 10);
        String str = modem.toString();
        assertTrue(str.contains("BPSK"), "toString should contain modem name");
        assertTrue(str.contains("1"), "toString should contain bitsPerSymbol");
        assertTrue(str.contains("10"), "toString should contain snrThreshold");
    }

    @Test
    void testBerFormulaSanityCheck() {
        // Test that BER is always between 0 and 0.5
        Modem[] modems = {
            new Modem("BPSK", 1, 10),
            new Modem("QPSK", 2, 15),
            new Modem("16QAM", 4, 20),
            new Modem("64QAM", 6, 25)
        };

        double[] snrValues = {-10.0, -5.0, 0.0, 5.0, 10.0, 15.0, 20.0, 25.0, 30.0};

        for (Modem modem : modems) {
            for (double snr : snrValues) {
                double ber = modem.ber(snr);
                assertTrue(ber >= 0.0 && ber <= 0.5,
                    modem.name() + " BER at SNR " + snr + " dB is out of range [0, 0.5]: " + ber);
            }
        }
    }
}

