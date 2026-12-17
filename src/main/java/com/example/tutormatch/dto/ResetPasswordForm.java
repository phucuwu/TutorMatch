package com.example.tutormatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordForm {
    @NotBlank(message = "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.")
    private String token;

    @NotBlank(message = "Nhập mật khẩu.")
    @Size(min = 8, max = 72, message = "Mật khẩu phải có từ 8 đến 72 ký tự.")
    private String password;

    @NotBlank(message = "Nhập lại mật khẩu.")
    private String confirmPassword;
}
