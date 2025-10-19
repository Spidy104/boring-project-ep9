package com.spidy.Modems;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * Symbol-level AWGN Monte-Carlo simulator to produce empirical BER vs SNR curves.
 * - Supports BPSK, QPSK, 16QAM, 64QAM (square QAM).
 * - Stopping rule: stop after `stopErrors` bit errors OR `maxSymbols` reached.
 * - Normalizes constellation average symbol energy to Es = 1.
 */
public class SymbolLevelSim {

    private final Random rng;

    public SymbolLevelSim(long seed) {
        this.rng = new Random(seed);
    }

    private record Complex(double re, double im) {
        Complex add(Complex o) {
            return new Complex(re + o.re, im + o.im);
        }
    }

    private static int[] bitsOf(int value, int k) {
        int[] bits = new int[k];
        for (int i = 0; i < k; ++i) bits[i] = (value >> i) & 1;
        return bits;
    }

    private static int hamming(int[] a, int[] b) {
        int c = 0;
        for (int i = 0; i < a.length; ++i) if (a[i] != b[i]) c++;
        return c;
    }

    private static Complex[] buildConstellation(String modemName) {
        switch (modemName.toUpperCase()) {
            case "BPSK":
                return new Complex[]{new Complex(1.0, 0.0), new Complex(-1.0, 0.0)};
            case "QPSK": {
                double s = 1.0 / Math.sqrt(2.0);
                return new Complex[]{new Complex(s, s), new Complex(-s, s), new Complex(-s, -s), new Complex(s, -s)};
            }
            default: {
                // assume square QAM for 16,64
                int M = switch (modemName.toUpperCase()) {
                    case "16QAM" -> 16;
                    case "64QAM" -> 64;
                    default -> throw new IllegalArgumentException("Unsupported modem for symbol sim: " + modemName);
                };
                int m = (int) Math.round(Math.sqrt(M));
                double[] levels = new double[m];
                for (int i = 0; i < m; ++i) levels[i] = -(m - 1) + 2.0 * i; // -(m-1), -(m-3), ...
                Complex[] points = new Complex[M];
                int idx = 0;
                double accEnergy = 0.0;
                for (int y = 0; y < m; ++y) {
                    for (int x = 0; x < m; ++x) {
                        double re = levels[x];
                        double im = levels[y];
                        points[idx++] = new Complex(re, im);
                        accEnergy += re * re + im * im;
                    }
                }
                double meanEs = accEnergy / M;
                double norm = Math.sqrt(meanEs);
                // normalize to Es=1
                for (int i = 0; i < M; ++i) {
                    Complex c = points[i];
                    points[i] = new Complex(c.re / norm, c.im / norm);
                }
                return points;
            }
        }
    }

    private int nearestIndex(Complex[] constellation, Complex r) {
        double best = Double.POSITIVE_INFINITY;
        int idx = 0;
        for (int i = 0; i < constellation.length; ++i) {
            double dx = constellation[i].re - r.re;
            double dy = constellation[i].im - r.im;
            double d = dx * dx + dy * dy;
            if (d < best) {
                best = d;
                idx = i;
            }
        }
        return idx;
    }

    /**
     * Run symbol-level sim at a single SNR (Es/N0 in dB).
     */
    public Result runOnce(String modemName, double snrDb, long maxSymbols, long stopErrors) {
        Complex[] constellation = buildConstellation(modemName);
        int k = (int) (Math.log(constellation.length) / Math.log(2));
        double esn0 = Math.pow(10.0, snrDb / 10.0);
        double sigma2 = 1.0 / (2.0 * esn0);
        double sigma = Math.sqrt(sigma2);

        long symbols = 0;
        long bitErrors = 0;
        long bitsSent = 0;

        while (symbols < maxSymbols && bitErrors < stopErrors) {
            int symbolIndex = rng.nextInt(constellation.length);
            Complex s = constellation[symbolIndex];
            double nx = sigma * rng.nextGaussian();
            double ny = sigma * rng.nextGaussian();
            Complex r = s.add(new Complex(nx, ny));
            int decoded = nearestIndex(constellation, r);
            int[] tb = bitsOf(symbolIndex, k);
            int[] db = bitsOf(decoded, k);
            int he = hamming(tb, db);
            bitErrors += he;
            bitsSent += k;
            symbols++;
        }
        double ber = bitsSent == 0 ? 0.0 : ((double) bitErrors) / bitsSent;
        return new Result(modemName, snrDb, ber, bitsSent, bitErrors);
    }

    public record Result(String modem, double snrDb, double ber, long bitsSent, long bitErrors) {
    }

    public void runGridAndWrite(String modemName, double snrStart, double snrStop, double step, long maxSymbols, long stopErrors, Path outFile) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(outFile))) {
            pw.println("snr_db,ber,bits_sent,bit_errors");
            for (double s = snrStart; s <= snrStop + 1e-9; s += step) {
                Result r = runOnce(modemName, s, maxSymbols, stopErrors);
                pw.printf("%.6f,%.12e,%d,%d%n", r.snrDb(), r.ber(), r.bitsSent(), r.bitErrors());
            }
        }
    }
}
