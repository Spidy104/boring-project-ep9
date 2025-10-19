package com.spidy.Modems;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;


public class AdaptiveLinkSim {
    private final ModulationTable table;
    private final Random rng;
    private final boolean useEmpiricalLut;
    private final EmpiricalBERLUT lut; // may be null if not using empirical


    public AdaptiveLinkSim(ModulationTable table, long seed) {
        this(table, seed, false, null);
    }


    public AdaptiveLinkSim(ModulationTable table, long seed, boolean useEmpiricalLut, EmpiricalBERLUT lut) {
        this.table = table;
        this.rng = new Random(seed);
        this.useEmpiricalLut = useEmpiricalLut;
        this.lut = lut;
    }


    public SimulationResult run(int steps, double snrMean, double snrStd, double estimatorBias, double estimatorStd) {
        SimulationResult out = new SimulationResult();
        for (int i = 0; i < steps; ++i) {
            double snrTrue = snrMean + snrStd * rng.nextGaussian();
            double snrEstimated = snrTrue + estimatorBias + estimatorStd * rng.nextGaussian();

            Modem selected = table.select(snrEstimated);
            double ber;
            if (useEmpiricalLut && lut != null) {
                try {
                    ber = lut.getBER(selected.name(), snrTrue);
                } catch (IllegalArgumentException e) {
                    ber = selected.ber(snrTrue);
                }
            } else {
                ber = selected.ber(snrTrue);
            }
            // Expected delivered bits per symbol using whole-packet success probability at true SNR
            double throughput = selected.throughputForPacket(snrTrue, table.packetBits());

            out.add(new SimulationRow(snrTrue, snrEstimated, selected.name(), ber, throughput));
        }
        return out;
    }


    static void main(String[] args) throws IOException {
        // Allow overriding packet size via -Dpacket.bits=...
        int packetBits = Modem.DEFAULT_PACKET_BITS;
        String p = System.getProperty("packet.bits");
        if (p != null) {
            try { packetBits = Integer.parseInt(p.trim()); } catch (NumberFormatException ignored) {}
        }

        ModulationTable table = new ModulationTable(packetBits);

        AdaptiveLinkSim sim = new AdaptiveLinkSim(table, 42L, false, null);

        var healthy = sim.run(10000, 15.0, 3.0, 0.0, 1.5);
        var conservative = sim.run(10000, 15.0, 3.0, -3.0, 1.5);
        var aggressive = sim.run(10000, 15.0, 3.0, +3.0, 1.5);

        Path out = Path.of("benchmarks/week9");
        java.nio.file.Files.createDirectories(out);
        healthy.writeCsv(out.resolve("healthy.csv"));
        conservative.writeCsv(out.resolve("biased_conservative.csv"));
        aggressive.writeCsv(out.resolve("biased_aggressive.csv"));

        // consolidated CSV
        SimulationResult combined = new SimulationResult();
        healthy.rows().forEach(combined::add);
        conservative.rows().forEach(combined::add);
        aggressive.rows().forEach(combined::add);
        combined.writeCsv(out.resolve("adaptive.csv"));

        // simple report
        Path report = out.resolve("report.txt");
        try (var pw = java.nio.file.Files.newBufferedWriter(report)) {
            pw.write(String.format("packet_bits=%d%n", packetBits));
            pw.write(String.format("healthy_mean_throughput=%.6f%n", healthy.meanThroughput()));
            pw.write(String.format("conservative_mean_throughput=%.6f%n", conservative.meanThroughput()));
            pw.write(String.format("aggressive_mean_throughput=%.6f%n", aggressive.meanThroughput()));
        }

        System.out.println("Simulation finished (packet_bits=" + packetBits + "). CSVs written to " + out.toAbsolutePath());
    }
}