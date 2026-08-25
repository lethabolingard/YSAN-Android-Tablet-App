package com.ysan.app.models;

// This class represents a single YSAN event - I'm keeping it simple
// with just the fields I need from the data requirements table
public class Event {

    public static final String STATUS_ACTIVE    = "Active";
    public static final String STATUS_FULL      = "Full";
    public static final String STATUS_CANCELLED = "Cancelled";
    public static final String STATUS_COMPLETED = "Completed";

    // Sports category constants so I'm not just typing strings everywhere
    public static final String CAT_SOCCER    = "Soccer";
    public static final String CAT_ATHLETICS = "Athletics";
    public static final String CAT_BASKETBALL = "Basketball";
    public static final String CAT_NETBALL   = "Netball";
    public static final String CAT_FITNESS   = "Fitness & Conditioning";

    private int    id;
    private String eventName;
    private String category;
    private String eventDate;   // stored as "YYYY-MM-DD HH:mm"
    private String venue;
    private int    capacity;
    private int    currentRegistrations;
    private String status;
    private String coordinatorName;

    // Empty constructor needed for SQLite cursor mapping
    public Event() {}

    public Event(String eventName, String category, String eventDate,
                 String venue, int capacity, String coordinatorName) {
        this.eventName          = eventName;
        this.category           = category;
        this.eventDate          = eventDate;
        this.venue              = venue;
        this.capacity           = capacity;
        this.currentRegistrations = 0;
        this.status             = STATUS_ACTIVE;
        this.coordinatorName    = coordinatorName;
    }

    // --- getters & setters ---

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getEventName()              { return eventName; }
    public void setEventName(String n)        { this.eventName = n; }

    public String getCategory()              { return category; }
    public void setCategory(String c)         { this.category = c; }

    public String getEventDate()              { return eventDate; }
    public void setEventDate(String d)        { this.eventDate = d; }

    public String getVenue()                  { return venue; }
    public void setVenue(String v)            { this.venue = v; }

    public int getCapacity()                  { return capacity; }
    public void setCapacity(int c)            { this.capacity = c; }

    public int getCurrentRegistrations()      { return currentRegistrations; }
    public void setCurrentRegistrations(int r){ this.currentRegistrations = r; }

    public String getStatus()                 { return status; }
    public void setStatus(String s)           { this.status = s; }

    public String getCoordinatorName()        { return coordinatorName; }
    public void setCoordinatorName(String n)  { this.coordinatorName = n; }

    // Quick helper I use in the overview cards to show "24 / 30"
    public String getRegistrationSummary() {
        return currentRegistrations + " / " + capacity;
    }

    // Returns how full the event is as a 0-100 value for the progress bar
    public int getCapacityPercent() {
        if (capacity == 0) return 0;
        return (int) ((currentRegistrations / (float) capacity) * 100);
    }
}
