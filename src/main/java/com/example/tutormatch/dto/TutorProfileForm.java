package com.example.tutormatch.dto;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TutorProfileForm {
    @NotBlank(message = "Hãy nhập giới thiệu.")
    @Size(max = 3000)
    private String bio;

    @Size(max = 1500)
    private String education;

    @Size(max = 2000)
    private String experience;

    @Min(0)
    @Max(80)
    private Integer yearsExperience;

    @NotNull(message = "Hãy nhập học phí.")
    @DecimalMin(value = "0", inclusive = false, message = "Học phí phải lớn hơn 0.")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal hourlyRate;

    @NotNull(message = "Hãy chọn hình thức dạy.")
    private TeachingMode teachingMode;

    @Size(max = 255)
    private String district;

    @NotEmpty(message = "Hãy thêm ít nhất một dòng môn học và cấp học.")
    private List<@NotNull @Valid OfferingRow> offerings = new ArrayList<>();

    @Getter
    @Setter
    public static class OfferingRow {
        @NotNull(message = "Hãy chọn môn học cho mỗi dòng.")
        private Long subjectId;

        @NotNull(message = "Hãy chọn cấp học cho mỗi dòng.")
        private Level level;
    }
}
