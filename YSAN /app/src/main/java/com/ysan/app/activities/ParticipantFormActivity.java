package com.ysan.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.ysan.app.R;
import com.ysan.app.database.DatabaseHelper;
import com.ysan.app.models.Event;
import com.ysan.app.models.Participant;

/**
 * Steps 2 and 3 of the registration wizard.
 * Step 2 = the form (name, email, phone)
 * Step 3 = confirmation card with a success animation
 *
 * I switch between the two views inside the same activity to avoid
 * the overhead of another screen transition.
 */
public class ParticipantFormActivity extends AppCompatActivity {

    private View formView;
    private View confirmView;

    private TextInputEditText etName, etEmail, etPhone;
    private Button            btnConfirm, btnDone;
    private TextView          tvConfirmEventName, tvConfirmName,
                              tvConfirmTimestamp, tvSelectedEvent;

    private DatabaseHelper db;
    private Event          event;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_participant_form);

        db = DatabaseHelper.getInstance(this);

        int eventId = getIntent().getIntExtra("event_id", -1);
        if (eventId == -1) { finish(); return; }

        event = db.getEventById(eventId);
        if (event == null) { finish(); return; }

        bindViews();

        // Show which event the user picked
        tvSelectedEvent.setText(event.getEventName() + " — " + event.getEventDate());

        btnConfirm.setOnClickListener(v -> submitRegistration());
        btnDone.setOnClickListener(v -> finish());
    }

    private void bindViews() {
        formView          = findViewById(R.id.layout_form);
        confirmView       = findViewById(R.id.layout_confirm);
        etName            = findViewById(R.id.et_participant_name);
        etEmail           = findViewById(R.id.et_email);
        etPhone           = findViewById(R.id.et_phone);
        btnConfirm        = findViewById(R.id.btn_confirm_registration);
        btnDone           = findViewById(R.id.btn_done);
        tvConfirmEventName = findViewById(R.id.tv_confirm_event);
        tvConfirmName     = findViewById(R.id.tv_confirm_name);
        tvConfirmTimestamp = findViewById(R.id.tv_confirm_timestamp);
        tvSelectedEvent   = findViewById(R.id.tv_selected_event);

        confirmView.setVisibility(View.GONE);
    }

    private void submitRegistration() {
        String name  = getText(etName);
        String email = getText(etEmail);
        String phone = getText(etPhone);

        // Validate inputs before hitting the DB
        if (TextUtils.isEmpty(name)) {
            etName.setError("Please enter your name");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Please enter your phone number");
            return;
        }

        Participant p = new Participant(event.getId(), name, email, phone);
        boolean success = db.registerParticipant(p);

        if (success) {
            showConfirmation(p);
        } else {
            Toast.makeText(this, "Registration failed — event may be full", Toast.LENGTH_LONG).show();
        }
    }

    private void showConfirmation(Participant p) {
        // Hide the form and show the confirmation with a fade-in + scale animation
        formView.setVisibility(View.GONE);
        confirmView.setVisibility(View.VISIBLE);

        Animation scaleIn = AnimationUtils.loadAnimation(this, R.anim.scale_in);
        confirmView.startAnimation(scaleIn);

        tvConfirmEventName.setText(event.getEventName());
        tvConfirmName.setText(p.getParticipantName());
        tvConfirmTimestamp.setText("Registered: " + p.getRegistrationTimestamp());
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
