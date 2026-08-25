package com.ysan.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.ysan.app.R;
import com.ysan.app.adapters.ManageEventAdapter;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;

import java.util.List;

/**
 * Staff use this screen to see all events in a list on the left and full
 * details on the right — classic tablet master-detail layout.
 * I can create new events, edit existing ones, or delete them from here.
 */
public class ManageEventsActivity extends AppCompatActivity
        implements ManageEventAdapter.OnEventActionListener {

    private RecyclerView       rvEventList;
    private ManageEventAdapter adapter;
    private DatabaseHelper     db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_events);

        db = DatabaseHelper.getInstance(this);

        rvEventList = findViewById(R.id.rv_event_list);
        rvEventList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageEventAdapter(this, this);
        rvEventList.setAdapter(adapter);

        // FAB to create a new event
        FloatingActionButton fabCreate = findViewById(R.id.fab_create_event);
        fabCreate.setOnClickListener(v ->
                startActivity(new Intent(this, CreateEditEventActivity.class)));

        setupNavButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        List<Event> events = db.getAllEvents();
        adapter.setEvents(events);
    }

    // Edit button on a list item
    @Override
    public void onEditClick(Event event) {
        Intent i = new Intent(this, CreateEditEventActivity.class);
        i.putExtra("event_id", event.getId()); // pass 0 if new, existing id if editing
        startActivity(i);
    }

    // Delete button — I show a confirm dialog so staff don't accidentally remove an event
    @Override
    public void onDeleteClick(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Delete \"" + event.getEventName() + "\"? This will also remove all registrations.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean ok = db.deleteEvent(event.getId());
                    if (ok) {
                        Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show();
                        loadEvents();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Tapping the row opens the detail pane
    @Override
    public void onEventClick(Event event) {
        Intent i = new Intent(this, EventDetailActivity.class);
        i.putExtra("event_id", event.getId());
        startActivity(i);
    }

    private void setupNavButtons() {
        findViewById(R.id.btn_nav_manage).setSelected(true);

        findViewById(R.id.btn_nav_overview).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.btn_nav_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}
