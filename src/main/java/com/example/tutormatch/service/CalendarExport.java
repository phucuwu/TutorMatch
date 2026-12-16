package com.example.tutormatch.service;

import com.example.tutormatch.config.TimeConfig;
import com.example.tutormatch.entity.BookingRequest;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import java.util.Locale;

/** Builds an RFC 5545 iCalendar file for one accepted trial lesson. */
@Component
@RequiredArgsConstructor
public class CalendarExport {
    private static final DateTimeFormatter UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private final SubjectCatalog catalog;
    private final MessageSource messages;
    private final Clock clock;

    public String icsFor(BookingRequest booking) {
        String subject = catalog.label(booking.getSubject().getName());
        String level = messages.getMessage("tutor.level." + booking.getLevel().name(), null, Locale.forLanguageTag("vi"));
        String summary = "Học thử " + subject + " · " + booking.getTutor().getUser().getFullName();
        String description = "Học viên: " + booking.getStudent().getFullName() + "\n"
                + "Gia sư: " + booking.getTutor().getUser().getFullName() + "\n"
                + "Môn học: " + subject + " · " + level;
        StringBuilder ics = new StringBuilder();
        line(ics, "BEGIN:VCALENDAR");
        line(ics, "VERSION:2.0");
        line(ics, "PRODID:-//TutorMatch//Lich hoc thu//VI");
        line(ics, "CALSCALE:GREGORIAN");
        line(ics, "BEGIN:VEVENT");
        line(ics, "UID:booking-" + booking.getId() + "@tutormatch");
        line(ics, "DTSTAMP:" + UTC.format(Instant.now(clock)));
        line(ics, "DTSTART:" + utc(booking.getProposedStart()));
        line(ics, "DTEND:" + utc(booking.getProposedEnd()));
        line(ics, "SUMMARY:" + escape(summary));
        line(ics, "DESCRIPTION:" + escape(description));
        if (booking.getTutor().getDistrict() != null && !booking.getTutor().getDistrict().isBlank()) {
            line(ics, "LOCATION:" + escape(booking.getTutor().getDistrict() + ", Hà Nội"));
        }
        line(ics, "END:VEVENT");
        line(ics, "END:VCALENDAR");
        return ics.toString();
    }

    private static String utc(LocalDateTime local) {
        return UTC.format(local.atZone(TimeConfig.ZONE).toInstant());
    }

    static String escape(String text) {
        // Normalise every newline form, drop other control characters, then escape per RFC 5545 §3.3.11.
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n')
                .replaceAll("[\\p{Cntrl}&&[^\n\t]]", "");
        return normalized.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\n", "\\n");
    }

    /** Appends a content line, folding it so no physical line exceeds 75 octets. */
    private static void line(StringBuilder out, String content) {
        int octets = 0;
        int i = 0;
        while (i < content.length()) {
            int codePoint = content.codePointAt(i);
            int size = new String(Character.toChars(codePoint)).getBytes(StandardCharsets.UTF_8).length;
            if (octets + size > 75) {
                out.append("\r\n ");
                octets = 1;
            }
            out.appendCodePoint(codePoint);
            octets += size;
            i += Character.charCount(codePoint);
        }
        out.append("\r\n");
    }
}
