package com.haui.tripweave.ui.profile;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.haui.tripweave.R;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.UserProfileDAO;
import com.haui.tripweave.model.UserProfile;

import java.util.ArrayList;
import java.util.List;

/**
 * Module 1 - Nguyễn Xuân Trường. Hồ sơ du khách (bảng user_profile).
 * Dùng được ở 2 nơi:
 *  - gắn vào Bottom Navigation (mục nav_profile) của MainActivity: new ProfileFragment()
 *  - mở bằng Activity riêng: startActivity(new Intent(this, ProfileActivity.class))
 */
public class ProfileFragment extends Fragment {
    private DatabaseHelper helper;
    private UserProfileDAO dao;
    private UserProfile current;

    private TextView tvAvatar, tvCardName, tvCardSub;
    private EditText etName, etPhone;
    private Spinner spTransport;
    private GridLayout gridStyles;
    private final List<CheckBox> styleChips = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);
        Context ctx = requireContext();
        helper = new DatabaseHelper(ctx);
        dao = new UserProfileDAO(helper);

        tvAvatar = root.findViewById(R.id.tvProfileAvatar);
        tvCardName = root.findViewById(R.id.tvProfileCardName);
        tvCardSub = root.findViewById(R.id.tvProfileCardSub);
        etName = root.findViewById(R.id.etProfileName);
        etPhone = root.findViewById(R.id.etProfilePhone);
        spTransport = root.findViewById(R.id.spProfileTransport);
        gridStyles = root.findViewById(R.id.gridProfileStyles);

        ArrayAdapter<String> transportAdapter = new ArrayAdapter<>(ctx,
                android.R.layout.simple_spinner_item, ProfileContract.TRANSPORTS);
        transportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTransport.setAdapter(transportAdapter);
        buildStyleChips(ctx);

        Button btnSave = root.findViewById(R.id.btnProfileSave);
        btnSave.setOnClickListener(v -> saveProfile());

        loadProfile();
    }

    private void buildStyleChips(Context ctx) {
        gridStyles.removeAllViews();
        styleChips.clear();
        int margin = dp(4);
        for (String style : ProfileContract.TRAVEL_STYLES) {
            CheckBox chip = new CheckBox(ctx, null, 0, R.style.ProfileChip);
            chip.setText(style);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.setMargins(margin, margin, margin, margin);
            chip.setLayoutParams(lp);
            gridStyles.addView(chip);
            styleChips.add(chip);
        }
    }

    /** READ: đọc hồ sơ từ SQLite và đổ lên form. */
    private void loadProfile() {
        try {
            current = dao.getProfile();
        } catch (Exception ex) {
            current = null;
            toast("Không đọc được hồ sơ: " + ex.getMessage());
        }
        fillForm(current);
        renderCard(current);
    }

    private void fillForm(UserProfile p) {
        etName.setText(p == null ? "" : p.travelerName);
        etPhone.setText(p == null || p.emergencyPhone == null ? "" : p.emergencyPhone);
        String transport = p == null || p.defaultTransport == null ? UserProfileDAO.DEFAULT_TRANSPORT : p.defaultTransport;
        int idx = ProfileContract.TRANSPORTS.indexOf(transport);
        spTransport.setSelection(Math.max(idx, 0));
        List<String> selected = p == null ? new ArrayList<>() : p.getStyleList();
        for (CheckBox chip : styleChips) chip.setChecked(selected.contains(chip.getText().toString()));
    }

    private void renderCard(UserProfile p) {
        if (p == null) {
            tvAvatar.setText("?");
            tvCardName.setText("Chưa có hồ sơ");
            tvCardSub.setText("Nhập thông tin bên dưới rồi bấm “Cập nhật hồ sơ”.");
            return;
        }
        tvAvatar.setText(p.getInitials());
        tvCardName.setText(p.travelerName);
        String phone = p.emergencyPhone == null || p.emergencyPhone.isEmpty() ? "chưa có" : p.emergencyPhone;
        tvCardSub.setText("SĐT khẩn cấp: " + phone + " • Ưu tiên: " + p.defaultTransport);
    }

    /** CREATE / UPDATE: kiểm tra form rồi lưu vào bảng user_profile. */
    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        if (name.isEmpty()) { etName.setError("Nhập họ tên"); etName.requestFocus(); return; }
        if (!phone.isEmpty() && !UserProfileDAO.isValidPhone(phone)) {
            etPhone.setError("SĐT phải có 10 chữ số, bắt đầu bằng 0");
            etPhone.requestFocus();
            return;
        }
        List<String> styles = new ArrayList<>();
        for (CheckBox chip : styleChips) if (chip.isChecked()) styles.add(chip.getText().toString());

        UserProfile next = new UserProfile(current == null ? 0 : current.id, name, phone,
                (String) spTransport.getSelectedItem(), null, null);
        next.setStyleList(styles);
        boolean isNew = current == null;
        try {
            dao.save(next);
            toast(isNew ? "Đã tạo hồ sơ mới" : "Đã cập nhật hồ sơ");
            loadProfile();
        } catch (Exception ex) {
            toast("Không lưu được: " + ex.getMessage());
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void toast(String message) {
        Context ctx = getContext();
        if (ctx != null) Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (helper != null) helper.close();
    }
}
