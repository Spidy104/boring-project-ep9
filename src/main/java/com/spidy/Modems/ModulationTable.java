package com.spidy.Modems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ModulationTable {
    private final List<Modem> modems = new ArrayList<>();
    private final int packetBits;


    public ModulationTable() {
        this(Modem.DEFAULT_PACKET_BITS);
    }

    public ModulationTable(int packetBits) {
        this.packetBits = packetBits;
        // order doesn't matter; selection will be based on highest expected delivered bits per symbol
        modems.add(new Modem("BPSK", 1, 0));
        modems.add(new Modem("QPSK", 2, 6));
        modems.add(new Modem("16QAM", 4, 12));
        modems.add(new Modem("64QAM", 6, 20));
    }


    public List<Modem> getModems() {
        return List.copyOf(modems);
    }


    /**
     * Selects a modem given an estimated SNR (dB).
     * Policy: pick modem that maximizes expected delivered bits per symbol = k * (1 - P_b_est)^{L_bits}.
     */
    public Modem select(double estimatedSnrDb) {
        return modems.stream()
                .max(Comparator.comparingDouble(m -> m.throughputForPacket(estimatedSnrDb, packetBits)))
                .orElseThrow(() -> new IllegalStateException("No modems configured"));
    }


    public Optional<Modem> byName(String name) {
        return modems.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst();
    }

    public int packetBits() {
        return packetBits;
    }
}