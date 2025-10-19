package com.spidy.Modems;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Set;
import java.util.Collections;

/**
 * Simple in-memory LUT for empirical BER curves. CSV format expected:
 * snr_db,ber
 * This mapper stores ascending snr_db -> ber and performs linear interpolation.
 */
public class EmpiricalBERLUT {
    private final java.util.Map<String, NavigableMap<Double, Double>> curves = new java.util.HashMap<>();

    public void loadCsv(Path csv) throws IOException {
        String name = csv.getFileName().toString().replaceFirst("\\.csv$", "");
        NavigableMap<Double, Double> map = new TreeMap<>();
        try (BufferedReader br = Files.newBufferedReader(csv)) {
            String line = br.readLine(); // header maybe
            if (line != null && line.trim().toLowerCase().startsWith("snr")) {
                // skip header
                line = br.readLine();
            }
            // process first data line if present
            if (line != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    map.put(Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()));
                }
            }
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                double snr = Double.parseDouble(parts[0].trim());
                double ber = Double.parseDouble(parts[1].trim());
                map.put(snr, ber);
            }
        }
        curves.put(name, map);
    }

    /**
     * Query BER for a given modem name and SNR (dB) using linear interpolation.
     */
    public double getBER(String modemName, double snrDb) {
        NavigableMap<Double, Double> map = curves.get(modemName);
        if (map == null || map.isEmpty()) {
            throw new IllegalArgumentException("No BER curve loaded for modem: " + modemName);
        }
        if (map.containsKey(snrDb)) return map.get(snrDb);

        var floor = map.floorEntry(snrDb);
        var ceil = map.ceilingEntry(snrDb);
        if (floor == null) return map.firstEntry().getValue();
        if (ceil == null) return map.lastEntry().getValue();
        double x1 = floor.getKey(), y1 = floor.getValue();
        double x2 = ceil.getKey(), y2 = ceil.getValue();
        if (x1 == x2) return y1;
        double t = (snrDb - x1) / (x2 - x1);
        return y1 + t * (y2 - y1);
    }

    public boolean hasCurve(String modemName) {
        return curves.containsKey(modemName);
    }

    public Set<String> getLoadedModems() {
        return Collections.unmodifiableSet(curves.keySet());
    }
}
