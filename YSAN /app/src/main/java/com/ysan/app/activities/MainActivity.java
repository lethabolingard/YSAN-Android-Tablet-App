package com.ysan.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.ysan.app.R;
import com.ysan.app.adapters.EventCardAdapter;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;

import java.util.List;

/**
 * This is the first screen users see — an overview dashboard showing all
 * upcoming events in a grid, grouped by category.
 * I also show three stat cards at the top: total events, registrations, and capacity %.
 */
public class MainActivity extends AppCompatActivity
        implements EventCardAdapter.OnEventClickListener {

    private RecyclerView    rvEvents;
    private EventCardAdapter adapter;
    private DatabaseHelper  db;

    private TextView    tvTotalEvents;
    private TextView    tvActiveEvents;
    private TextView    tvTotalRegs;
    private TextView    tvCapacityPercent;
    private ProgressBar pbCapacity;

    private TabLayout   tabCategories;

    // The currently selected category filter — "All Sports" by default
    private String currentCategory = "All Sports";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DatabaseHelper.getInstance(this);

        bindViews();
        setupTabs();
        setupRecyclerView();
        setupNavButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data every time I come back to this screen
        updateStats();
        loadEvents(currentCategory);
    }

    private void bindViews() {
        tvTotalEvents     = findViewById(R.id.tv_total_events);
        tvActiveEvents    = findViewById(R.id.tv_active_events);
        tvTotalRegs       = findViewById(R.id.tv_total_regs);
        tvCapacityPercent = findViewById(R.id.tv_capacity_percent);
        pbCapacity        = findViewById(R.id.pb_capacity);
        rvEvents          = findViewById(R.id.rv_events);
        tabCategories     = findViewById(R.id.tab_categories);
    }

    private void updateStats() {
        int total   = db.getTotalEventCount();
        int active  = db.getActiveEventCount();
        int regs    = db.getTotalRegistrations();
        int capPct  = db.getOverallCapacityPercent();

        tvTotalEvents.setText(String.valueOf(total));
        tvActiveEvents.setText(active + " active");
        tvTotalRegs.setText(String.valueOf(regs));
        tvCapacityPercent.setText(capPct + "%");
        pbCapacity.setProgress(capPct);
    }

    private void setupTabs() {
        String[] categories = {
            "All Sports", Event.CAT_SOCCER, Event.CAT_ATHLETICS,
            Event.CAT_BASKETBALL, Event.CAT_NETBALL, Event.CAT_FITNESS
        };
        for (String cat : categories) tabCategories.addTab(tabCategories.newTab().setText(cat));

        tabCategories.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                currentCategory = tab.getText().toString();
                loadEvents(currentCategory);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        // Three-column grid — looks good on a landscape tablet
        rvEvents.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new EventCardAdapter(this, this);
        rvEvents.setAdapter(adapter);
    }

    private void loadEvents(String category) {
        List<Event> events;
        if ("All Sports".equals(category)) {
            events = db.getAllEvents();
        } else {
            events = db.getEventsByCategory(category);
        }
        adapter.setEvents(events);
    }

    private void setupNavButtons() {
        // Bottom nav — Overview is current screen so I just highlight it
        findViewById(R.id.btn_nav_overview).setSelected(true);

        findViewById(R.id.btn_nav_manage).setOnClickListener(v ->
                startActivity(new Intent(this, ManageEventsActivity.class)));

        findViewById(R.id.btn_nav_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    // Called when a card in the grid is tapped — opens the event detail
    @Override
    public void onEventClick(Event event) {
        Intent i = new Intent(this, EventDetailActivity.class);
        i.putExtra("event_id", event.getId());
        startActivity(i);
    }
}
