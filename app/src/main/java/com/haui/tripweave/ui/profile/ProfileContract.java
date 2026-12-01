package com.haui.tripweave.ui.profile;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Hằng số dùng chung của Module 1 (Hồ sơ du khách). */
public final class ProfileContract {
    private ProfileContract() {}

    public static final List<String> TRANSPORTS = Collections.unmodifiableList(Arrays.asList(
            "Xe máy", "Ô tô", "Xe khách"));

    public static final List<String> TRAVEL_STYLES = Collections.unmodifiableList(Arrays.asList(
            "Thiên nhiên", "Ẩm thực", "Chụp ảnh", "Tiết kiệm", "Văn hóa", "Cắm trại"));
}
