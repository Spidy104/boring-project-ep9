package com.spidy.Modems;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelectionMetricTest {

    @Test
    void selectsRobustAtModerateSnrForLargePackets() {
        // Large packet ~ 1500 bytes
        ModulationTable table = new ModulationTable(1500 * 8);
        // Estimated SNR 15 dB -> 16QAM bit error is non-negligible; QPSK should win
        Modem chosen = table.select(15.0);
        assertEquals("QPSK", chosen.name(), "At 15 dB with large packets, QPSK should be selected");
    }

    @Test
    void selectsHigherOrderWhenSnrIsHighEnough() {
        // Large packet ~ 1500 bytes; at 20 dB, 16QAM should be feasible and beat QPSK
        ModulationTable table = new ModulationTable(1500 * 8);
        Modem chosen = table.select(20.0);
        assertEquals("16QAM", chosen.name(), "At 20 dB with large packets, 16QAM should be selected");
    }

    @Test
    void smallControlPacketsAtVeryHighSnrFavor64QAM() {
        // Small control packet ~ 200 bytes
        ModulationTable table = new ModulationTable(200 * 8);
        // Very high SNR -> 64QAM should win
        Modem chosen = table.select(25.0);
        assertEquals("64QAM", chosen.name(), "At 25 dB with small packets, 64QAM should be selected");
    }
}

