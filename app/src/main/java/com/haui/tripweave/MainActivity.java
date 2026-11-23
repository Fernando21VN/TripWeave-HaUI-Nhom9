package com.haui.tripweave;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import com.haui.tripweave.ui.expenses.ExpenseActivity;
import com.haui.tripweave.ui.stops.ItineraryActivity;

/** Standalone launcher only. Replace with the group's MainActivity during integration. */
public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        DatabaseInstaller.installOnce(this);
        setContentView(R.layout.activity_main);
        Button btn = findViewById(R.id.btnOpenExpense);
        btn.setOnClickListener(v -> startActivity(new Intent(this, ExpenseActivity.class)));

        Button btnStops = findViewById(R.id.btnOpenItinerary);
        btnStops.setOnClickListener(v -> startActivity(new Intent(this, ItineraryActivity.class)));
    }
}