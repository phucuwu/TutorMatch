package com.example.tutormatch.dto;
import com.example.tutormatch.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SearchForm {
    @NotNull(message="Chọn môn học.") private Long subjectId;
    @NotNull(message="Chọn cấp học.") private Level level;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal minRate;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal maxRate;
    private TeachingMode mode;
    private String city;
}
