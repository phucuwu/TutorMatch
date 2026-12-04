package com.example.tutormatch.exception;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(Exception.class)
    public ModelAndView handle(Exception error) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "Không thể xử lý yêu cầu. Vui lòng thử lại.";
        if (error instanceof ResponseStatusException e) {
            status = HttpStatus.valueOf(e.getStatusCode().value());
            message = e.getReason();
        } else if (error instanceof org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
                || error instanceof org.springframework.web.bind.MissingServletRequestParameterException) {
            status = HttpStatus.BAD_REQUEST;
            message = "Giá trị đã nhập không hợp lệ.";
        } else if (error instanceof org.springframework.web.bind.ServletRequestBindingException) {
            status = HttpStatus.BAD_REQUEST;
            message = "Thiếu thông tin bắt buộc trong biểu mẫu.";
        } else if (error instanceof NoResourceFoundException) {
            status = HttpStatus.NOT_FOUND;
            message = "Không tìm thấy trang.";
        } else if (error instanceof AccessDeniedException) {
            status = HttpStatus.FORBIDDEN;
            message = "Bạn không có quyền thực hiện thao tác này.";
        } else if (error instanceof MaxUploadSizeExceededException) {
            status = HttpStatus.PAYLOAD_TOO_LARGE;
            message = "Tệp PDF phải nhỏ hơn hoặc bằng 5 MB.";
        } else {
            log.error("Lỗi khi xử lý yêu cầu", error);
        }
        ModelAndView view = new ModelAndView("error", "detail", message);
        view.addObject("status", status.value());
        view.setStatus(status);
        return view;
    }
}
