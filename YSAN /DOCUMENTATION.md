# YSAN Android Tablet Application — Project Documentation

**Module:** Android Systems Development (HASD200-1)
**Assessment:** Praxis S2 — Summative Assessment 2

---

## 1. Project Overview

I built this app for the Youth Sports Advancement Network (YSAN) to replace their manual spreadsheet system. The app runs on a tablet and lets staff manage events and lets participants register on the spot. The three main screens are the Overview dashboard, the Manage Events screen, and the Register screen — matching the three functional areas described in the brief.

---

## 2. Database Design

### Why SQLite on-device + MySQL schema

The brief has two separate requirements: (a) persistent local data on the tablet and (b) demonstrated MySQL knowledge. I addressed both:

- **SQLite** (via `DatabaseHelper.java`) handles on-device persistence so data survives app restarts — this is what the app actually uses at runtime.
- **`ysan_mysql_schema.sql`** is the equivalent MySQL script — same tables, same columns, same constraints — showing how the schema would be set up on a server.

### Table structure

**`events`**

| Column | Type | Notes |
|---|---|---|
| id | INTEGER PK AUTOINCREMENT | |
| event_name | TEXT NOT NULL | |
| category | TEXT NOT NULL | Soccer / Athletics / Basketball / Netball / Fitness |
| event_date | TEXT NOT NULL | Stored as "YYYY-MM-DD HH:mm" |
| venue | TEXT NOT NULL | |
| capacity | INTEGER DEFAULT 30 | |
| current_registrations | INTEGER DEFAULT 0 | |
| status | TEXT DEFAULT 'Active' | Active / Full / Cancelled / Completed |
| coordinator_name | TEXT NOT NULL | |

**`participants`**

| Column | Type | Notes |
|---|---|---|
| id | INTEGER PK AUTOINCREMENT | |
| event_id | INTEGER NOT NULL | FK → events(id) ON DELETE CASCADE |
| participant_name | TEXT NOT NULL | |
| email | TEXT NOT NULL | |
| phone | TEXT NOT NULL | |
| registration_timestamp | TEXT NOT NULL | Set automatically in Participant constructor |

### Relationships

- One event → many participants (one-to-many)
- `ON DELETE CASCADE` means deleting an event also deletes all its participant records — no orphaned rows

---

## 3. Transaction Management

I used explicit transactions in two places:

### 3.1 Registering a participant (`DatabaseHelper.registerParticipant`)

When someone registers, I need to do three things atomically:

1. Insert a row into `participants`
2. Increment `current_registrations` on the event
3. Flip `status` to `Full` if the event just hit capacity

If any of these fail (e.g. a database error halfway through), the transaction rolls back and nothing is saved. This prevents situations like a participant being inserted but the event counter not updating — which would cause the capacity display to be wrong.

```java
db.beginTransaction();
try {
    // insert participant ...
    // update event counter ...
    db.setTransactionSuccessful();
} catch (Exception ex) {
    // setTransactionSuccessful was never called, so endTransaction() rolls back
} finally {
    db.endTransaction();
}
```

### 3.2 Updating an event (`DatabaseHelper.updateEvent`)

Updating an event also uses a transaction so the status auto-update (Active → Full) happens in the same atomic operation as the field update.

The MySQL file (`ysan_mysql_schema.sql`) shows the equivalent `START TRANSACTION / COMMIT / ROLLBACK` syntax with a rollback example for a full event.

---

## 4. Data Persistence

Data persists across sessions because I'm using SQLite, which writes to a file on the device's internal storage. The `DatabaseHelper` is a singleton — every activity gets the same instance — so all screens see the same data without passing objects between them.

The database file survives:
- App being minimised and reopened
- Device screen-off / screen-on
- App being swiped from recents and relaunched

The only time data is lost is if the user uninstalls the app or clears app data in device settings.

---

## 5. Animations

I implemented both types required by the brief:

### Frame animation
- **File:** `res/drawable/loading_animation.xml`
- **Type:** `<animation-list>` (frame-by-frame)
- **What it does:** Cycles through four coloured circle drawables (frame1–frame4) to create a pulsing dot indicator

### Tween animations
| File | Type | Where used |
|---|---|---|
| `fade_in.xml` | Alpha | Event cards fading in as the RecyclerView loads |
| `slide_in_right.xml` | Translate + Alpha | Event detail card sliding in from the right |
| `bounce.xml` | Scale with BounceInterpolator | Register Now button when tapped |
| `scale_in.xml` | Scale + Alpha with OvershootInterpolator | Confirmation card appearing after successful registration |

---

## 6. Tablet Optimisation

- `android:screenOrientation="landscape"` set on all activities — tablets are used landscape
- Grid layout uses `GridLayoutManager(this, 3)` — three columns looks right on a 10" tablet
- All forms use a two-column row layout (`layout_weight="1"`) so the form isn't a single narrow column in the middle of a big screen
- `layout-sw600dp` folder is included — Android will use these layouts on screens 600dp or wider (all standard tablets)
- Minimum SDK is 26 (Android 8.0) which covers all modern tablets

---

## 7. Material Design Compliance

- `Theme.MaterialComponents.DayNight.NoActionBar` base theme
- `TextInputLayout` with `OutlinedBox` style for all form fields
- `CardView` for all event cards and detail panels
- `FloatingActionButton` for the Create Event action
- Status and category badges use rounded rectangle drawables with white text
- Colour palette uses Material primary blue (#1565C0) with semantic colours for each status (green = Active, red = Full, grey = Cancelled, blue = Completed)

---

## 8. Project Structure

```
YSAN/
├── app/src/main/
│   ├── java/com/ysan/app/
│   │   ├── activities/
│   │   │   ├── MainActivity.java            ← Overview dashboard
│   │   │   ├── ManageEventsActivity.java     ← Staff event management
│   │   │   ├── CreateEditEventActivity.java  ← Create / edit form
│   │   │   ├── EventDetailActivity.java      ← Event detail + participants
│   │   │   ├── RegisterActivity.java         ← Step 1: choose event
│   │   │   └── ParticipantFormActivity.java  ← Step 2+3: form + confirmation
│   │   ├── adapters/
│   │   │   ├── EventCardAdapter.java
│   │   │   ├── ManageEventAdapter.java
│   │   │   └── ParticipantListAdapter.java
│   │   ├── database/
│   │   │   └── DatabaseHelper.java           ← SQLite + transaction logic
│   │   └── models/
│   │       ├── Event.java
│   │       └── Participant.java
│   └── res/
│       ├── anim/                             ← fade_in, slide_in_right, bounce, scale_in
│       ├── drawable/                         ← loading_animation (frame), badge_bg, frames 1-4
│       ├── layout/                           ← all screen and item layouts
│       └── values/                           ← colors, strings, themes, dimens
└── database/
    └── ysan_mysql_schema.sql                 ← MySQL schema + sample data + transactions
```
