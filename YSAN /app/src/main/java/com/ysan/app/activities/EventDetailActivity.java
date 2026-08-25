package com.ysan.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ysan.app.R;
import com.ysan.app.adapters.ParticipantListAdapter;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;
import com.ysan.app.models.Participant;

import java.util.List;

/**
 * Shows the full details for one event plus the registered participant list.
 * I apply a slide-in tween animation when this screen opens.
 */
public class EventDetailActivity extends AppCompatActivity {

    private TextView      tvName, tvCategory, tvDate, tvVenue,
                          tvStatus, tvCoordinator, tvRegistrations;
    private ProgressBar   pbCapacity;
    private RecyclerView  rvParticipants;
    private Button        btnRegister, btnEdit;

    private DatabaseHelper      db;
    private Event               event;
    private ParticipantListAdapter participantAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        db = DatabaseHelper.getInstance(this);

        int eventId = getIntent().getIntExtra("event_id", -1);
        if (eventId == -1) { finish(); return; }

        event = db.getEventById(eventId);
        if (event == null) { finish(); return; }

        bindViews();
        populateDetails();
        loadParticipants();

        // Slide the detail card in from the right when the screen opens
        Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
        findViewById(R.id.card_event_detail).startAnimation(slideIn);

        btnRegister.setOnClickListener(v -> {
            // Bounce animation on the button for visual feedback
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            Intent i = new Intent(this, ParticipantFormActivity.class);
            i.putExtra("event_id", event.getId());
            startActivity(i);
        });

        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, CreateEditEventActivity.class);
            i.putExtra("event_id", event.getId());
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload in case a registration just happened
        event = db.getEventById(event.getId());
        if (event != null) {
            populateDetails();
            loadParticipants();
        }
    }

    private void bindViews() {
        tvName          = findViewById(R.id.tv_detail_name);
        tvCategory      = findViewById(R.id.tv_detail_category);
        tvDate          = findViewById(R.id.tv_detail_date);
        tvVenue         = findViewById(R.id.tv_detail_venue);
        tvStatus        = findViewById(R.id.tv_detail_status);
        tvCoordinator   = findViewById(R.id.tv_detail_coordinator);
        tvRegistrations = findViewById(R.id.tv_detail_registrations);
        pbCapacity      = findViewById(R.id.pb_detail_capacity);
        rvParticipants  = findViewById(R.id.rv_participants);
        btnRegister     = findViewById(R.id.btn_register_now);
        btnEdit         = findViewById(R.id.btn_edit_event);
    }

    private void populateDetails() {
        tvName.setText(event.getEventName());
        tvCategory.setText(event.getCategory());
        tvDate.setText(event.getEventDate());
        tvVenue.setText(event.getVenue());
        tvStatus.setText(event.getStatus());
        tvCoordinator.setText(event.getCoordinatorName());
        tvRegistrations.setText(event.getRegistrationSummary());
        pbCapacity.setProgress(event.getCapacityPercent());

        // Disable register button if event is full or not active
        boolean canRegister = Event.STATUS_ACTIVE.equals(event.getStatus());
        btnRegister.setEnabled(canRegister);
        btnRegister.setAlpha(canRegister ? 1f : 0.5f);
    }

    private void loadParticipants() {
        List<Participant> participants = db.getParticipantsForEvent(event.getId());
        if (rvParticipants.getAdapter() == null) {
            participantAdapter = new ParticipantListAdapter(participants);
            rvParticipants.setLayoutManager(new LinearLayoutManager(this));
            rvParticipants.setAdapter(participantAdapter);
        } else {
            participantAdapter.setParticipants(participants);
        }
    }
}
