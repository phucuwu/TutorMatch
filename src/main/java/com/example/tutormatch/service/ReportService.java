package com.example.tutormatch.service;

import com.example.tutormatch.repository.TutorReportQueries;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {
    private static final Locale VI = Locale.forLanguageTag("vi");
    private final TutorReportQueries queries;
    private final MessageSource messages;

    public List<TutorReportQueries.Row> tutorPerformance() {
        return queries.performance();
    }

    /** CSV with a UTF-8 byte-order mark so Excel opens Vietnamese names correctly. */
    public String tutorPerformanceCsv() {
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append("Gia sư,Email,Trạng thái hồ sơ,Yêu cầu nhận được,Đã chấp nhận,Đã từ chối,Tỷ lệ chấp nhận (%),Buổi học đã xác nhận,Điểm đánh giá,Số đánh giá\r\n");
        for (var row : tutorPerformance()) {
            csv.append(cell(row.getName())).append(',')
                    .append(cell(row.getEmail())).append(',')
                    .append(cell(messages.getMessage("tutor.approval." + row.getApprovalStatus().name(), null, VI))).append(',')
                    .append(row.getRequests()).append(',')
                    .append(row.getAccepted()).append(',')
                    .append(row.getDeclined()).append(',')
                    .append(row.getAcceptanceRate() == null ? "" : row.getAcceptanceRate()).append(',')
                    .append(row.getAttended()).append(',')
                    .append(row.getAverageRating() == null ? "" : String.format(Locale.ROOT, "%.1f", row.getAverageRating())).append(',')
                    .append(row.getRatings()).append("\r\n");
        }
        return csv.toString();
    }

    /** Quotes a field and neutralises spreadsheet formulas in user-entered text. */
    static String cell(String value) {
        String text = value == null ? "" : value;
        String lead = text.stripLeading();
        boolean formula = !lead.isEmpty() && "=+-@".indexOf(lead.charAt(0)) >= 0;
        boolean control = !text.isEmpty() && "\t\r\n".indexOf(text.charAt(0)) >= 0;
        if (formula || control) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
