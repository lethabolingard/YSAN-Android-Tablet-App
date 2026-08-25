package com.ysan.app.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ysan.app.R;
import com.ysan.app.adapters.EventCardAdapter;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 1 of the 3-step registration wizard.
 * Participants see all ACTIVE events in a grid and tap one to start registering.
 * Only Active events with space left are shown here.
 */
public class RegisterActivity extends AppCompatActivity
        implements EventCardAdapter.OnEventClickListener {

    private RecyclerView   rvEvents;
    private EventCardAdapter adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = DatabaseHelper.getInstance(this);

        rvEvents = findViewById(R.id.rv_register_events);
        rvEvents.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new EventCardAdapter(this, this);
        rvEvents.setAdapter(adapter);

        setupNavButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadActiveEvents();
    }

    private void loadActiveEvents() {
        // Only show events where registration is still open
        List<Event> all    = db.getAllEvents();
        List<Event> active = new ArrayList<>();
        for (Event e : all) {
            if (Event.STATUS_ACTIVE.equals(e.getStatus())) active.add(e);
        }
        adapter.setEvents(active);
    }

    // Tapping an event card takes the user to the participant form (step 2)
    @Override
    public void onEventClick(Event event) {
        Intent i = new Intent(this, ParticipantFormActivity.class);
        i.putExtra("event_id", event.getId());
        startActivity(i);
    }

    private void setupNavButtons() {
        findViewById(R.id.btn_nav_register).setSelected(true);
        findViewById(R.id.btn_nav_overview).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));
        findViewById(R.id.btn_nav_manage).setOnClickListener(v ->
                startActivity(new Intent(this, ManageEventsActivity.class)));
    }
}
