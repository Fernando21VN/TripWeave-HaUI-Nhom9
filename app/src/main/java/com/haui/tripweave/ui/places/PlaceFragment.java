package com.haui.tripweave.ui.places;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.haui.tripweave.R;
import com.haui.tripweave.database.PlaceDAO;
import com.haui.tripweave.model.Place;

import java.util.ArrayList;
import java.util.List;

public class PlaceFragment extends Fragment {

    private PlaceDAO placeDAO;
    private PlaceAdapter adapter;
    private List<Place> allPlaces;
    private List<Place> filteredPlaces;

    private EditText etSearch;
    private Spinner spProvince;
    private RecyclerView rvPlaces;

    private String currentCategory = "ALL";
    private Button btnCatAll, btnCatNature, btnCatFood, btnCatPhoto, btnCatCulture;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_place, container, false);
        placeDAO = new PlaceDAO(getContext());

        etSearch = view.findViewById(R.id.etSearch);
        spProvince = view.findViewById(R.id.spProvince);
        rvPlaces = view.findViewById(R.id.rvPlaces);

        Button btnAddPlace = view.findViewById(R.id.btnAddPlace);
        btnAddPlace.setOnClickListener(v -> showAddEditDialog(null));

        setupCategoryChips(view);
        setupProvinceSpinner();

        rvPlaces.setLayoutManager(new LinearLayoutManager(getContext()));
        allPlaces = placeDAO.getAllPlaces();
        filteredPlaces = new ArrayList<>(allPlaces);

        adapter = new PlaceAdapter(getContext(), filteredPlaces, new PlaceAdapter.OnPlaceActionListener() {
            @Override
            public void onEdit(Place place) {
                showAddEditDialog(place);
            }

            @Override
            public void onDelete(Place place) {
                confirmDelete(place);
            }
        });
        rvPlaces.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterData();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void setupCategoryChips(View view) {
        btnCatAll = view.findViewById(R.id.btnCatAll);
        btnCatNature = view.findViewById(R.id.btnCatNature);
        btnCatFood = view.findViewById(R.id.btnCatFood);
        btnCatPhoto = view.findViewById(R.id.btnCatPhoto);
        btnCatCulture = view.findViewById(R.id.btnCatCulture);

        View.OnClickListener clickListener = v -> {
            resetChips();
            Button b = (Button) v;
            b.setBackgroundTintList(getResources().getColorStateList(R.color.green));
            b.setTextColor(getResources().getColor(R.color.white));

            if (v.getId() == R.id.btnCatAll) currentCategory = "ALL";
            else if (v.getId() == R.id.btnCatNature) currentCategory = "Thiên nhiên";
            else if (v.getId() == R.id.btnCatFood) currentCategory = "Ẩm thực";
            else if (v.getId() == R.id.btnCatPhoto) currentCategory = "Chụp ảnh";
            else if (v.getId() == R.id.btnCatCulture) currentCategory = "Văn hóa";

            filterData();
        };

        btnCatAll.setOnClickListener(clickListener);
        btnCatNature.setOnClickListener(clickListener);
        btnCatFood.setOnClickListener(clickListener);
        btnCatPhoto.setOnClickListener(clickListener);
        btnCatCulture.setOnClickListener(clickListener);
    }

    private void resetChips() {
        Button[] btns = {btnCatAll, btnCatNature, btnCatFood, btnCatPhoto, btnCatCulture};
        for (Button b : btns) {
            b.setBackgroundTintList(getResources().getColorStateList(android.R.color.transparent));
            b.setBackgroundColor(Color.parseColor("#F1F5F9"));
            b.setTextColor(getResources().getColor(R.color.muted));
        }
    }

    private void setupProvinceSpinner() {
        String[] provinces = {"Tất cả tỉnh", "Ninh Bình", "Hải Phòng", "Sơn La", "Hà Nội"};
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, provinces);
        spinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProvince.setAdapter(spinAdapter);

        spProvince.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filterData() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        String selectedProvince = spProvince.getSelectedItem().toString();

        filteredPlaces.clear();
        for (Place p : allPlaces) {
            boolean matchQuery = p.getName().toLowerCase().contains(query) || (p.getAddress() != null && p.getAddress().toLowerCase().contains(query));
            boolean matchProvince = selectedProvince.equals("Tất cả tỉnh") || p.getProvince().equals(selectedProvince);
            boolean matchCategory = currentCategory.equals("ALL") || p.getCategory().equals(currentCategory);

            if (matchQuery && matchProvince && matchCategory) {
                filteredPlaces.add(p);
            }
        }
        adapter.setPlaces(filteredPlaces);
    }

    private void showAddEditDialog(Place place) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_place, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        // Setup views in dialog
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etCost = dialogView.findViewById(R.id.etCost);
        EditText etOpenTime = dialogView.findViewById(R.id.etOpenTime);
        EditText etAddress = dialogView.findViewById(R.id.etAddress);
        Spinner spProvinceDialog = dialogView.findViewById(R.id.spProvinceDialog);
        Spinner spCategoryDialog = dialogView.findViewById(R.id.spCategoryDialog);

        String[] provinces = {"Ninh Bình", "Hải Phòng", "Sơn La", "Hà Nội"};
        ArrayAdapter<String> provAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, provinces);
        provAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProvinceDialog.setAdapter(provAdapter);

        String[] categories = {"Thiên nhiên", "Ẩm thực", "Chụp ảnh", "Văn hóa"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoryDialog.setAdapter(catAdapter);

        if (place != null) {
            etName.setText(place.getName());
            etCost.setText(String.valueOf(place.getEstimatedCost()));
            etOpenTime.setText(place.getOpenTime());
            etAddress.setText(place.getAddress());
            
            for (int i=0; i<provinces.length; i++) {
                if (provinces[i].equals(place.getProvince())) spProvinceDialog.setSelection(i);
            }
            for (int i=0; i<categories.length; i++) {
                if (categories[i].equals(place.getCategory())) spCategoryDialog.setSelection(i);
            }
        }

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập tên địa điểm", Toast.LENGTH_SHORT).show();
                return;
            }

            int cost = 0;
            try {
                cost = Integer.parseInt(etCost.getText().toString().trim());
            } catch (Exception ignored) {}

            String address = etAddress.getText().toString().trim();
            String openTime = etOpenTime.getText().toString().trim();
            String prov = spProvinceDialog.getSelectedItem().toString();
            String cat = spCategoryDialog.getSelectedItem().toString();

            Place p = (place != null) ? place : new Place();
            p.setName(name);
            p.setProvince(prov);
            p.setCategory(cat);
            p.setEstimatedCost(cost);
            p.setOpenTime(openTime);
            p.setAddress(address);
            
            // Generate some random coordinates near Ninh Binh for mock map preview
            if (place == null) {
                p.setLat(20.2506 + (Math.random() * 0.02));
                p.setLng(105.9380 + (Math.random() * 0.02));
            }

            if (place == null) {
                placeDAO.insertPlace(p);
                Toast.makeText(getContext(), "Thêm mới thành công!", Toast.LENGTH_SHORT).show();
            } else {
                placeDAO.updatePlace(p);
                Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            }

            reloadList();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void confirmDelete(Place place) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xóa địa điểm")
                .setMessage("Bạn có chắc chắn muốn xóa '" + place.getName() + "' không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    placeDAO.deletePlace(place.getId());
                    reloadList();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void reloadList() {
        allPlaces = placeDAO.getAllPlaces();
        filterData();
    }
}
