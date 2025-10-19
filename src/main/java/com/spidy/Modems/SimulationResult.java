package com.spidy.Modems;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class SimulationResult {
    private final List<SimulationRow> rows = new ArrayList<>();


    public void add(SimulationRow r) {
        rows.add(r);
    }


    public List<SimulationRow> rows() {
        return List.copyOf(rows);
    }


    public void writeCsv(Path out) throws IOException {
        Files.createDirectories(out.getParent());
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(out))) {
            pw.println("snr_true,snr_estimated,modem,ber,throughput");
            for (SimulationRow r : rows) {
                pw.printf("%.6f,%.6f,%s,%.12f,%.8f\n",
                        r.snrTrue(), r.snrEstimated(), r.modem(), r.ber(), r.throughput());
            }
        }
    }


    public double meanThroughput() {
        return rows.stream().mapToDouble(SimulationRow::throughput).average().orElse(0.0);
    }
}