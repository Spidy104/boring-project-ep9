package com.spidy.Modems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SymbolLevelSim Monte Carlo BER simulation.
 * Verifies simulation logic, constellation generation, and output.
 */
class SymbolLevelSimTest {

    private static final double TOLERANCE = 0.05; // 5% tolerance for statistical tests

    @Test
    void testBpskSimulationAtHighSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("BPSK", 15.0, 100_000L, 1000L);

        assertEquals("BPSK", result.modem());
        assertEquals(15.0, result.snrDb());
        assertTrue(result.ber() < 0.001, "BPSK BER at 15 dB should be < 0.001, got: " + result.ber());
        assertTrue(result.bitsSent() > 0, "Should have sent bits");
        assertTrue(result.bitErrors() >= 0, "Bit errors should be non-negative");
    }

    @Test
    void testBpskSimulationAtLowSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("BPSK", 0.0, 10_000L, 1000L);

        assertTrue(result.ber() > 0.05 && result.ber() < 0.15,
            "BPSK BER at 0 dB should be around 0.08, got: " + result.ber());
    }

    @Test
    void testQpskSimulationAtHighSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("QPSK", 15.0, 100_000L, 1000L);

        assertEquals("QPSK", result.modem());
        assertTrue(result.ber() < 0.01, "QPSK BER at 15 dB should be < 0.01, got: " + result.ber());
        // QPSK sends 2 bits per symbol
        assertTrue(result.bitsSent() >= 2, "QPSK should send at least 2 bits per symbol");
    }

    @Test
    void test16QamSimulationAtHighSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("16QAM", 20.0, 50_000L, 1000L);

        assertEquals("16QAM", result.modem());
        assertTrue(result.ber() < 0.01, "16QAM BER at 20 dB should be < 0.01, got: " + result.ber());
        // 16QAM sends 4 bits per symbol
        assertTrue(result.bitsSent() % 4 == 0, "16QAM should send multiples of 4 bits");
    }

    @Test
    void test64QamSimulationAtHighSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("64QAM", 25.0, 50_000L, 1000L);

        assertEquals("64QAM", result.modem());
        assertTrue(result.ber() < 0.01, "64QAM BER at 25 dB should be < 0.01, got: " + result.ber());
        // 64QAM sends 6 bits per symbol
        assertTrue(result.bitsSent() % 6 == 0, "64QAM should send multiples of 6 bits");
    }

    @Test
    void testSimulationStopsAtMaxSymbols() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        long maxSymbols = 1000L;
        SymbolLevelSim.Result result = sim.runOnce("BPSK", 20.0, maxSymbols, 1_000_000L);

        // At high SNR, we should hit maxSymbols before stopErrors
        assertEquals(maxSymbols, result.bitsSent(),
            "Should stop at maxSymbols (BPSK has 1 bit/symbol), got: " + result.bitsSent());
    }

    @Test
    void testSimulationStopsAtErrorThreshold() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        long stopErrors = 50L;
        SymbolLevelSim.Result result = sim.runOnce("BPSK", -5.0, 1_000_000L, stopErrors);

        // At low SNR, we should hit stopErrors before maxSymbols
        assertTrue(result.bitErrors() >= stopErrors,
            "Should stop after reaching stopErrors, got: " + result.bitErrors());
        assertTrue(result.bitsSent() < 1_000_000L,
            "Should stop before maxSymbols when error threshold is reached");
    }

    @Test
    void testBerIncreasesWithLowerSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);

        SymbolLevelSim.Result highSnr = sim.runOnce("BPSK", 10.0, 50_000L, 500L);
        SymbolLevelSim.Result midSnr = sim.runOnce("BPSK", 5.0, 50_000L, 500L);
        SymbolLevelSim.Result lowSnr = sim.runOnce("BPSK", 0.0, 50_000L, 500L);

        assertTrue(lowSnr.ber() > midSnr.ber(),
            "BER should increase as SNR decreases: low=" + lowSnr.ber() + " mid=" + midSnr.ber());
        assertTrue(midSnr.ber() > highSnr.ber(),
            "BER should increase as SNR decreases: mid=" + midSnr.ber() + " high=" + highSnr.ber());
    }

    @Test
    void testReproducibilityWithSameSeed() {
        SymbolLevelSim sim1 = new SymbolLevelSim(1234L);
        SymbolLevelSim sim2 = new SymbolLevelSim(1234L);

        SymbolLevelSim.Result result1 = sim1.runOnce("QPSK", 10.0, 10_000L, 500L);
        SymbolLevelSim.Result result2 = sim2.runOnce("QPSK", 10.0, 10_000L, 500L);

        assertEquals(result1.ber(), result2.ber(), 1e-10,
            "Same seed should produce identical results");
        assertEquals(result1.bitErrors(), result2.bitErrors(),
            "Same seed should produce identical bit errors");
        assertEquals(result1.bitsSent(), result2.bitsSent(),
            "Same seed should produce identical bits sent");
    }

    @Test
    void testDifferentSeedsProduceDifferentResults() {
        SymbolLevelSim sim1 = new SymbolLevelSim(1234L);
        SymbolLevelSim sim2 = new SymbolLevelSim(5678L);

        SymbolLevelSim.Result result1 = sim1.runOnce("QPSK", 10.0, 10_000L, 500L);
        SymbolLevelSim.Result result2 = sim2.runOnce("QPSK", 10.0, 10_000L, 500L);

        // Results should be statistically similar but not identical
        assertTrue(Math.abs(result1.ber() - result2.ber()) < 0.01,
            "Different seeds should produce similar but not identical BER");
        assertNotEquals(result1.bitErrors(), result2.bitErrors(),
            "Different seeds should produce different bit error counts");
    }

    @Test
    void testUnsupportedModemThrowsException() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);

        assertThrows(IllegalArgumentException.class, () -> {
            sim.runOnce("UNSUPPORTED", 10.0, 1000L, 100L);
        }, "Unsupported modem should throw IllegalArgumentException");
    }

    @Test
    void testGridWritesToFile(@TempDir Path tempDir) throws IOException {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        Path outputFile = tempDir.resolve("test_ber.csv");

        sim.runGridAndWrite("BPSK", 0.0, 10.0, 5.0, 10_000L, 100L, outputFile);

        assertTrue(Files.exists(outputFile), "Output file should be created");

        List<String> lines = Files.readAllLines(outputFile);
        assertTrue(lines.size() > 1, "File should have header + data rows");
        assertEquals("snr_db,ber,bits_sent,bit_errors", lines.get(0),
            "Header should match expected format");

        // Should have 3 data rows (0.0, 5.0, 10.0 dB)
        assertEquals(4, lines.size(), "Should have header + 3 data rows");

        // Verify first data row format
        String[] parts = lines.get(1).split(",");
        assertEquals(4, parts.length, "Each data row should have 4 columns");

        double snr = Double.parseDouble(parts[0]);
        double ber = Double.parseDouble(parts[1]);
        long bitsSent = Long.parseLong(parts[2]);
        long bitErrors = Long.parseLong(parts[3]);

        assertEquals(0.0, snr, 0.01, "First SNR should be 0.0");
        assertTrue(ber > 0.0 && ber <= 0.5, "BER should be in valid range");
        assertTrue(bitsSent > 0, "Should have sent bits");
        assertTrue(bitErrors >= 0, "Bit errors should be non-negative");
    }

    @Test
    void testGridCoversFullRange(@TempDir Path tempDir) throws IOException {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        Path outputFile = tempDir.resolve("full_range.csv");

        sim.runGridAndWrite("QPSK", -5.0, 5.0, 2.0, 5_000L, 100L, outputFile);

        List<String> lines = Files.readAllLines(outputFile);

        // Should have header + rows for -5.0, -3.0, -1.0, 1.0, 3.0, 5.0 = 6 data rows
        assertEquals(7, lines.size(), "Should have header + 6 data rows");

        // Verify SNR values in ascending order
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",");
            double snr = Double.parseDouble(parts[0]);
            double expectedSnr = -5.0 + (i - 1) * 2.0;
            assertEquals(expectedSnr, snr, 0.01, "SNR values should match expected grid");
        }
    }

    @Test
    void testResultRecord() {
        SymbolLevelSim.Result result = new SymbolLevelSim.Result(
            "BPSK", 10.0, 0.001, 10000L, 10L
        );

        assertEquals("BPSK", result.modem());
        assertEquals(10.0, result.snrDb());
        assertEquals(0.001, result.ber());
        assertEquals(10000L, result.bitsSent());
        assertEquals(10L, result.bitErrors());
    }

    @Test
    void testSimulationAgainstAnalyticFormula() {
        // Compare simulation results with analytical Modem BER
        SymbolLevelSim sim = new SymbolLevelSim(12345L);
        Modem modem = new Modem("BPSK", 1, 10);

        double snr = 8.0;
        SymbolLevelSim.Result simResult = sim.runOnce("BPSK", snr, 100_000L, 5000L);
        double analyticBer = modem.ber(snr);

        // Simulation should be close to analytical (within 20% relative error for reasonable sample size)
        double relativeError = Math.abs(simResult.ber() - analyticBer) / analyticBer;
        assertTrue(relativeError < 0.2,
            "Simulation BER should be close to analytical BER. " +
            "Sim: " + simResult.ber() + ", Analytic: " + analyticBer + ", Rel error: " + relativeError);
    }

    @Test
    void testQpskSimulationAgainstAnalytic() {
        SymbolLevelSim sim = new SymbolLevelSim(12345L);
        Modem modem = new Modem("QPSK", 2, 15);

        double snr = 12.0;
        SymbolLevelSim.Result simResult = sim.runOnce("QPSK", snr, 100_000L, 5000L);
        double analyticBer = modem.ber(snr);

        double relativeError = Math.abs(simResult.ber() - analyticBer) / analyticBer;
        assertTrue(relativeError < 0.3,
            "QPSK simulation should be close to analytical. " +
            "Sim: " + simResult.ber() + ", Analytic: " + analyticBer);
    }

    @Test
    void testZeroBerAtVeryHighSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("BPSK", 30.0, 100_000L, 10000L);

        // At very high SNR, we might get zero bit errors
        assertTrue(result.ber() < 1e-4, "BER at 30 dB should be extremely low, got: " + result.ber());
    }

    @Test
    void testHighBerAtVeryLowSNR() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);
        SymbolLevelSim.Result result = sim.runOnce("BPSK", -10.0, 10_000L, 5000L);

        // At very low SNR, BER should be high (approaching 0.5 for random guessing)
        assertTrue(result.ber() > 0.2, "BER at -10 dB should be high, got: " + result.ber());
    }

    @Test
    void testBitsPerSymbolCorrectForAllModulations() {
        SymbolLevelSim sim = new SymbolLevelSim(42L);

        // BPSK: 1 bit/symbol
        SymbolLevelSim.Result bpsk = sim.runOnce("BPSK", 10.0, 1000L, 1000L);
        assertEquals(1000L, bpsk.bitsSent(), "BPSK should send 1000 bits for 1000 symbols");

        // QPSK: 2 bits/symbol
        SymbolLevelSim.Result qpsk = sim.runOnce("QPSK", 10.0, 1000L, 1000L);
        assertEquals(2000L, qpsk.bitsSent(), "QPSK should send 2000 bits for 1000 symbols");

        // 16QAM: 4 bits/symbol
        SymbolLevelSim.Result qam16 = sim.runOnce("16QAM", 15.0, 1000L, 1000L);
        assertEquals(4000L, qam16.bitsSent(), "16QAM should send 4000 bits for 1000 symbols");

        // 64QAM: 6 bits/symbol
        SymbolLevelSim.Result qam64 = sim.runOnce("64QAM", 20.0, 1000L, 1000L);
        assertEquals(6000L, qam64.bitsSent(), "64QAM should send 6000 bits for 1000 symbols");
    }
}

