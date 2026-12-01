package com.haui.tripweave;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.haui.tripweave.ui.expenses.ExpenseActivity;
import com.haui.tripweave.ui.places.PlaceFragment;
import com.haui.tripweave.ui.stops.ItineraryActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DatabaseInstaller.installOnce(this);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set Default Fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new PlaceFragment())
                    .commit();
            bottomNav.setSelectedItemId(R.id.nav_places);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_places) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PlaceFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_stops) { // Đổi lại đúng ID trong res/menu/bottom_nav_menu.xml
                startActivity(new Intent(this, ItineraryActivity.class));
                return false; // Trả về false để không làm mất trạng thái tab đang chọn
            } else if (itemId == R.id.nav_expenses) { // Đổi lại đúng ID trong res/menu/bottom_nav_menu.xml
                startActivity(new Intent(this, ExpenseActivity.class));
                return false;
            } else {
                // Các tab chưa ghép (Chuyến đi, Hồ sơ...) tạm mở BlankFragment
                Fragment selectedFragment = new BlankFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
        });
    }
}