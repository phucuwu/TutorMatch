package com.example.tutormatch.dto;
import com.example.tutormatch.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class SearchForm {
    public static final List<String> FILTER_NAMES = List.of(
            "subjectId", "level", "mode", "minRate", "maxRate", "district", "sort");

    public List<String> getFilterNames() {
        return FILTER_NAMES;
    }

    private Long subjectId;
    private Level level;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal minRate;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal maxRate;
    private TeachingMode mode;
    private String district;
    @Pattern(regexp="rate|rating|weighted", message="Thứ tự sắp xếp không hợp lệ.")
    private String sort;
}
