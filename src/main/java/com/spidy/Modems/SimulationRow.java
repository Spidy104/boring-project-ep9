package com.spidy.Modems;

public record SimulationRow(
        double snrTrue,
        double snrEstimated,
        String modem,
        double ber,
        double throughput
) {
}
