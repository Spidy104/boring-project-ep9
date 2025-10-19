package com.spidy.Modems;

public record Modem(String name, int bitsPerSymbol, int snrThreshold) {

    // Default packet size: 1500 bytes -> 12000 bits
    public static final int DEFAULT_PACKET_BITS = 1500 * 8;

    // Q-function using Java 25 Math.erfc for improved numerical stability
    private static double Q(double x) {
        // Abramowitz-Stegun approximation for erfc
        double z = Math.abs(x / Math.sqrt(2.0));
        double t = 1.0 / (1.0 + 0.5 * z);
        double poly = t * Math.exp(-z*z - 1.26551223 +
                t*(1.00002368 +
                        t*(0.37409196 +
                                t*(0.09678418 +
                                        t*(-0.18628806 +
                                                t*(0.27886807 +
                                                        t*(-1.13520398 +
                                                                t*(1.48851587 +
                                                                        t*(-0.82215223 +
                                                                                t*0.17087277)))))))));
        double erfc = x >= 0 ? poly : 2.0 - poly;
        return 0.5 * erfc;
    }

    private static double berAnalytic(String name, double snrDb) {
        double esn0 = Math.pow(10.0, snrDb / 10.0); // linear Es/N0
        switch (name.toUpperCase()) {
            case "BPSK": {
                // coherent BPSK: Pb = Q(sqrt(2*Eb/N0)); for BPSK k=1 so Eb/N0 = Es/N0
                double x = Math.sqrt(2.0 * esn0);
                return Q(x);
            }
            case "QPSK": {
                // QPSK bit error same as BPSK with Gray mapping
                // If snrDb is Es/N0, then Eb/N0 = Es/N0 / k (k=2 for QPSK)
                double ebn0 = esn0 / 2.0;
                double x = Math.sqrt(2.0 * ebn0);
                return Q(x);
            }
            case "16QAM": {
                int M = 16;
                int k = 4;
                return value(esn0, M, k);
            }
            case "64QAM": {
                int M = 64;
                int k = 6;
                return value(esn0, M, k);
            }
            default:
                // fallback: conservative tiny BER for unknown modems
                return 1e-6;
        }
    }

    private static double value(double esn0, int m, int k) {
        double ebn0 = esn0 / k;
        double argument = Math.sqrt((3.0 * k / (m - 1)) * ebn0);
        double coeff = (4.0 / k) * (1.0 - 1.0 / Math.sqrt(m));
        return coeff * Q(argument);
    }

    /**
     * Public BER wrapper. Expects `snrDb` in Es/N0 (per-symbol) dB.
     */
    public double ber(double snrDb) {
        double pb = berAnalytic(name, snrDb);
        // clamp for numerical safety
        if (pb < 1e-12) pb = 1e-12;
        if (pb > 0.5) pb = 0.5;
        return pb;
    }

    /**
     * Expected delivered bits per symbol assuming whole-packet success.
     * Uses default packet size of 1500 bytes (12000 bits).
     */
    public double throughput(double snrDb) {
        return throughputForPacket(snrDb, DEFAULT_PACKET_BITS);
    }

    /**
     * Expected delivered bits per symbol for a given packet size (in bits):
     * k * p_s, where p_s = (1 - P_b_est)^{L_bits} and k is bitsPerSymbol.
     */
    public double throughputForPacket(double snrDb, int packetBits) {
        double pb = ber(snrDb); // estimated BER at the given SNR
        // Stable computation of (1 - pb)^{packetBits}
        if (pb <= 0.0) return bitsPerSymbol; // perfect channel
        if (pb >= 1.0) return 0.0;           // impossible to succeed
        double ps = Math.exp(packetBits * Math.log1p(-pb));
        return bitsPerSymbol * ps;
    }
}
