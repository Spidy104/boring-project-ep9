package com.spidy.Modems;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Main entry point for running BER simulations across all modulation schemes.
 */
public class BerSimulationRunner {

    static void main(String[] args) throws IOException {
        SymbolLevelSim sim = new SymbolLevelSim(1234L);
        Path out = Path.of("benchmarks/week9/ber_curves");
        Files.createDirectories(out);

        // quick grid; increase maxSymbols/stopErrors for high accuracy at low BER
        sim.runGridAndWrite("BPSK", -4.0, 30.0, 0.5, 1_000_000L, 200L, out.resolve("bpsk.csv"));
        sim.runGridAndWrite("QPSK", -4.0, 30.0, 0.5, 1_000_000L, 200L, out.resolve("qpsk.csv"));
        sim.runGridAndWrite("16QAM", 0.0, 30.0, 0.5, 1_000_000L, 200L, out.resolve("16qam.csv"));
        sim.runGridAndWrite("64QAM", 8.0, 30.0, 0.5, 1_000_000L, 200L, out.resolve("64qam.csv"));

        System.out.println("Empirical BER curves written to " + out.toAbsolutePath());
    }
}
