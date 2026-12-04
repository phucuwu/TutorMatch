package com.example.tutormatch.classroom;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

// Calendar exports use UTC so the same lesson imports correctly in another time zone.
final class LessonCalendar {
    private static final DateTimeFormatter UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
            .withZone(ZoneOffset.UTC);

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\r\n", "\n").replace('\r', '\n')
                .replace("\n", "\\n").replace(",", "\\,").replace(";", "\\;");
    }

    static String export(Lesson lesson, String subject, String tutor, String student) {
        String details = subject + "\nGia sư: " + tutor + "\nHọc viên: " + student;
        return String.join("\r\n", "BEGIN:VCALENDAR", "VERSION:2.0", "PRODID:-//TutorMatch//Lessons//VI",
                "BEGIN:VEVENT", "UID:lesson-" + lesson.getId() + "@tutormatch",
                "DTSTAMP:" + UTC.format(Instant.now()),
                "DTSTART:" + UTC.format(lesson.getStartsAt().atZone(ClassroomService.VIETNAM)),
                "DTEND:" + UTC.format(lesson.getEndsAt().atZone(ClassroomService.VIETNAM)),
                fold("SUMMARY:" + escape(lesson.getText())), fold("DESCRIPTION:" + escape(details)), "END:VEVENT", "END:VCALENDAR", "");
    }

    private static String fold(String line) {
        var result = new StringBuilder();
        int width = 0;
        for (int offset = 0; offset < line.length();) {
            String character = new String(Character.toChars(line.codePointAt(offset)));
            int bytes = character.getBytes(StandardCharsets.UTF_8).length;
            if (width + bytes > 75) {
                result.append("\r\n ");
                width = 1;
            }
            result.append(character);
            width += bytes;
            offset += character.length();
        }
        return result.toString();
    }
}
