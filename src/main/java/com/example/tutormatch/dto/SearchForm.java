package com.example.tutormatch.dto;
import com.example.tutormatch.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SearchForm {
    public static final java.util.List<String> FILTER_NAMES = java.util.List.of(
            "subjectId", "level", "mode", "minRate", "maxRate", "city");

    public java.util.List<String> getFilterNames() {
        return FILTER_NAMES;
    }

    private Long subjectId;
    private Level level;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal minRate;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal maxRate;
    private TeachingMode mode;
    private String city;
}
