package com.example.tutormatch.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReportServiceCsvTest {
    @Test
    void quotesFieldsAndNeutralisesFormulas() {
        assertThat(ReportService.cell("Nguyễn \"Bé\"")).isEqualTo("\"Nguyễn \"\"Bé\"\"\"");
        assertThat(ReportService.cell("=HYPERLINK(1)")).isEqualTo("\"'=HYPERLINK(1)\"");
        assertThat(ReportService.cell("  +cmd")).isEqualTo("\"'  +cmd\"");
        assertThat(ReportService.cell("\nabc")).isEqualTo("\"'\nabc\"");
        assertThat(ReportService.cell(null)).isEqualTo("\"\"");
    }
}
