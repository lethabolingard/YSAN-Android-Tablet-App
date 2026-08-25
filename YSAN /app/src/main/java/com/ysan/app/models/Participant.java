package com.ysan.app.models;

// Participant holds everything I need to capture when someone registers
public class Participant {

    private int    id;
    private int    eventId;           // FK to the event they registered for
    private String participantName;
    private String email;
    private String phone;
    private String registrationTimestamp; // recorded automatically on save

    public Participant() {}

    public Participant(int eventId, String participantName, String email, String phone) {
        this.eventId           = eventId;
        this.participantName   = participantName;
        this.email             = email;
        this.phone             = phone;
        // I set the timestamp here so the DB helper just uses what's on the object
        this.registrationTimestamp = new java.text.SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(new java.util.Date());
    }

    public int    getId()                          { return id; }
    public void   setId(int id)                    { this.id = id; }

    public int    getEventId()                     { return eventId; }
    public void   setEventId(int e)                { this.eventId = e; }

    public String getParticipantName()             { return participantName; }
    public void   setParticipantName(String n)     { this.participantName = n; }

    public String getEmail()                       { return email; }
    public void   setEmail(String e)               { this.email = e; }

    public String getPhone()                       { return phone; }
    public void   setPhone(String p)               { this.phone = p; }

    public String getRegistrationTimestamp()       { return registrationTimestamp; }
    public void   setRegistrationTimestamp(String t){ this.registrationTimestamp = t; }
}
