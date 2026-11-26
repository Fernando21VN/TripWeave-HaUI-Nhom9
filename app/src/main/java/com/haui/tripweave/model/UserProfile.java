package com.haui.tripweave.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Module 1 - Hồ sơ du khách. Ánh xạ 1 dòng của bảng user_profile:
 * user_profile(id, traveler_name, emergency_phone, default_transport, travel_styles, updated_at)
 * travel_styles được lưu dạng chuỗi phân tách bằng dấu phẩy, ví dụ "Thiên nhiên,Ẩm thực".
 */
public final class UserProfile {
    public long id;
    public String travelerName;
    public String emergencyPhone;
    public String defaultTransport;
    public String travelStyles;
    public String updatedAt;

    public UserProfile(long id, String travelerName, String emergencyPhone,
                       String defaultTransport, String travelStyles, String updatedAt) {
        this.id = id;
        this.travelerName = travelerName;
        this.emergencyPhone = emergencyPhone;
        this.defaultTransport = defaultTransport;
        this.travelStyles = travelStyles;
        this.updatedAt = updatedAt;
    }

    /** Tách chuỗi travel_styles thành danh sách tag (bỏ khoảng trắng, bỏ trùng). */
    public List<String> getStyleList() {
        Set<String> out = new LinkedHashSet<>();
        if (travelStyles != null) {
            for (String part : travelStyles.split(",")) {
                String tag = part.trim();
                if (!tag.isEmpty()) out.add(tag);
            }
        }
        return new ArrayList<>(out);
    }

    /** Ghép danh sách tag thành chuỗi lưu vào cột travel_styles. */
    public void setStyleList(List<String> styles) {
        StringBuilder sb = new StringBuilder();
        for (String s : styles) {
            if (s == null || s.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(s.trim());
        }
        travelStyles = sb.toString();
    }

    /** Chữ viết tắt hiển thị trên avatar, ví dụ "Nguyễn Xuân Trường" -> "XT". */
    public String getInitials() {
        if (travelerName == null || travelerName.trim().isEmpty()) return "?";
        String[] words = travelerName.trim().split("\\s+");
        if (words.length == 1) return words[0].substring(0, 1).toUpperCase();
        return (words[words.length - 2].substring(0, 1) + words[words.length - 1].substring(0, 1)).toUpperCase();
    }
}
