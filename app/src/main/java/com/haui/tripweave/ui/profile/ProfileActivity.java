package com.haui.tripweave.ui.profile;

import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import com.haui.tripweave.R;

/**
 * Module 1 - Activity chứa ProfileFragment, để mở màn hình Hồ sơ bằng Explicit Intent:
 *   startActivity(new Intent(this, ProfileActivity.class));
 * Dùng FragmentActivity (không cần theme AppCompat) nên chạy được với Theme.TripWeave hiện tại.
 */
public class ProfileActivity extends FragmentActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.profileContainer, new ProfileFragment())
                    .commit();
        }
    }
}
