package com.example.tutormatch.service;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class HanoiDistricts {
    private static final List<String> NAMES = List.of(
            "Ba Đình", "Bắc Từ Liêm", "Cầu Giấy", "Đống Đa", "Hà Đông", "Hai Bà Trưng",
            "Hoàn Kiếm", "Hoàng Mai", "Long Biên", "Nam Từ Liêm", "Tây Hồ", "Thanh Xuân",
            "Ba Vì", "Chương Mỹ", "Đan Phượng", "Đông Anh", "Gia Lâm", "Hoài Đức",
            "Mê Linh", "Mỹ Đức", "Phú Xuyên", "Phúc Thọ", "Quốc Oai", "Sóc Sơn",
            "Thạch Thất", "Thanh Oai", "Thanh Trì", "Thường Tín", "Ứng Hòa", "Sơn Tây");

    public List<String> names() {
        return NAMES;
    }

    public static boolean contains(String name) {
        return name != null && NAMES.contains(name);
    }
}
