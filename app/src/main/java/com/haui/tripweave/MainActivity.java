package com.haui.tripweave;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.haui.tripweave.ui.expenses.ExpenseFragment;
import com.haui.tripweave.ui.places.PlaceFragment;
import com.haui.tripweave.ui.profile.ProfileFragment;
import com.haui.tripweave.ui.trips.TripFragment;
import com.haui.tripweave.ui.stops.ItineraryFragment;

public class MainActivity extends AppCompatActivity {
    public void navigateToFragment(Fragment fragment, int menuItemId) {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        bottomNav.getMenu().findItem(menuItemId).setChecked(true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DatabaseInstaller.installOnce(this);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Set Default Fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new TripFragment())
                    .commit();
            bottomNav.setSelectedItemId(R.id.nav_trips);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.nav_trips) {
                selectedFragment = new TripFragment();
            } else if (itemId == R.id.nav_stops) {
                selectedFragment = new ItineraryFragment();
            } else if (itemId == R.id.nav_places) {
                selectedFragment = new PlaceFragment();
            } else if (itemId == R.id.nav_expenses) {
                selectedFragment = new ExpenseFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });
    }
}