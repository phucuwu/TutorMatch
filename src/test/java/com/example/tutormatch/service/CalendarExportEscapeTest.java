package com.example.tutormatch.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarExportEscapeTest {
    @Test
    void escapesSeparatorsAndEveryNewlineForm() {
        assertThat(CalendarExport.escape("a;b,c\\d")).isEqualTo("a\\;b\\,c\\\\d");
        assertThat(CalendarExport.escape("x\r\ny\rz\nw")).isEqualTo("x\\ny\\nz\\nw");
        assertThat(CalendarExport.escape("bell\u0007 tab\t")).isEqualTo("bell tab\t");
    }
}
