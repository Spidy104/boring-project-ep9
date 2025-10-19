package com.spidy.Modems;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdaptiveLinkSimTest {

    @Test
    void smokeRunProducesReasonableValues() {
        ModulationTable table = new ModulationTable();
        AdaptiveLinkSim sim = new AdaptiveLinkSim(table, 12345L);
        SimulationResult result = sim.run(500, 15.0, 3.0, 0.0, 1.5);

        assertEquals(500, result.rows().size());
        result.rows().forEach(r -> {
            assertNotNull(r.modem());
            assertTrue(r.ber() >= 0.0 && r.ber() <= 0.5, "BER in [0,0.5]");
            assertTrue(r.throughput() >= 0.0 && r.throughput() <= 6.0, "Throughput in [0,6]");
        });
    }
}

