package com.ysan.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.ysan.app.R;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;

/**
 * This form is used for both creating a new event AND editing an existing one.
 * If an event_id extra is passed in I load the existing data and save changes;
 * otherwise I start with a blank form.
 */
public class CreateEditEventActivity extends AppCompatActivity {

    private TextInputEditText    etName, etDate, etVenue, etCapacity, etCoordinator;
    private AutoCompleteTextView ddCategory, ddStatus;
    private Button               btnSave, btnCancel;

    private DatabaseHelper db;
    private int            eventId = -1; // -1 means we're creating, not editing
    private Event          existingEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_edit_event);

        db = DatabaseHelper.getInstance(this);

        bindViews();
        setupDropdowns();

        // Check if we were passed an event id to edit
        if (getIntent().hasExtra("event_id")) {
            eventId = getIntent().getIntExtra("event_id", -1);
            existingEvent = db.getEventById(eventId);
            if (existingEvent != null) populateForm(existingEvent);
        }

        btnSave.setOnClickListener(v -> saveEvent());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void bindViews() {
        etName        = findViewById(R.id.et_event_name);
        etDate        = findViewById(R.id.et_event_date);
        etVenue       = findViewById(R.id.et_venue);
        etCapacity    = findViewById(R.id.et_capacity);
        etCoordinator = findViewById(R.id.et_coordinator);
        ddCategory    = findViewById(R.id.dd_category);
        ddStatus      = findViewById(R.id.dd_status);
        btnSave       = findViewById(R.id.btn_save);
        btnCancel     = findViewById(R.id.btn_cancel);
    }

    private void setupDropdowns() {
        String[] categories = {
            Event.CAT_SOCCER, Event.CAT_ATHLETICS,
            Event.CAT_BASKETBALL, Event.CAT_NETBALL, Event.CAT_FITNESS
        };
        String[] statuses = {
            Event.STATUS_ACTIVE, Event.STATUS_FULL,
            Event.STATUS_CANCELLED, Event.STATUS_COMPLETED
        };

        ddCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories));
        ddStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, statuses));

        // Sensible defaults for a new event
        ddCategory.setText(Event.CAT_SOCCER, false);
        ddStatus.setText(Event.STATUS_ACTIVE, false);
    }

    private void populateForm(Event e) {
        etName.setText(e.getEventName());
        etDate.setText(e.getEventDate());
        etVenue.setText(e.getVenue());
        etCapacity.setText(String.valueOf(e.getCapacity()));
        etCoordinator.setText(e.getCoordinatorName());
        ddCategory.setText(e.getCategory(), false);
        ddStatus.setText(e.getStatus(), false);
    }

    private void saveEvent() {
        // Basic validation — all fields are required
        String name        = getText(etName);
        String date        = getText(etDate);
        String venue       = getText(etVenue);
        String capStr      = getText(etCapacity);
        String coordinator = getText(etCoordinator);
        String category    = ddCategory.getText().toString().trim();
        String status      = ddStatus.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(date) ||
            TextUtils.isEmpty(venue) || TextUtils.isEmpty(capStr) ||
            TextUtils.isEmpty(coordinator)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capStr);
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Capacity must be a number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (eventId == -1) {
            // New event
            Event newEvent = new Event(name, category, date, venue, capacity, coordinator);
            newEvent.setStatus(status);
            long id = db.insertEvent(newEvent);
            if (id > 0) {
                Toast.makeText(this, "Event created!", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            // Update existing
            existingEvent.setEventName(name);
            existingEvent.setCategory(category);
            existingEvent.setEventDate(date);
            existingEvent.setVenue(venue);
            existingEvent.setCapacity(capacity);
            existingEvent.setCoordinatorName(coordinator);
            existingEvent.setStatus(status);
            boolean ok = db.updateEvent(existingEvent);
            if (ok) {
                Toast.makeText(this, "Event updated!", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
