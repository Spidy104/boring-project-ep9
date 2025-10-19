package com.spidy.Modems;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmpiricalBERLUTTest {

    @Test
    void loadsCsvAndInterpolates(@TempDir Path tmp) throws IOException {
        Path csv = tmp.resolve("testmodem.csv");
        Files.writeString(csv, "snr_db,ber\n0,0.1\n10,0.001\n");

        EmpiricalBERLUT lut = new EmpiricalBERLUT();
        lut.loadCsv(csv);

        assertTrue(lut.hasCurve("testmodem"));

        // exact points
        assertEquals(0.1, lut.getBER("testmodem", 0.0), 1e-12);
        assertEquals(0.001, lut.getBER("testmodem", 10.0), 1e-12);
        // interpolation mid-point ~ 0.0505
        assertEquals(0.0505, lut.getBER("testmodem", 5.0), 5e-4);
        // extrapolation edge behavior
        assertEquals(0.1, lut.getBER("testmodem", -5.0), 1e-12);
        assertEquals(0.001, lut.getBER("testmodem", 20.0), 1e-12);
    }
}

