package com.ysan.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.ysan.app.R;
import com.ysan.app.models.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Powers the grid of event cards on the Overview and Register screens.
 * Each card shows the event name, category badge, date, venue, and a
 * registration progress bar.
 */
public class EventCardAdapter extends RecyclerView.Adapter<EventCardAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    private List<Event>           events = new ArrayList<>();
    private final Context         context;
    private final OnEventClickListener listener;

    // Track the last position I animated so cards don't re-animate on scroll-back
    private int lastAnimatedPosition = -1;

    public EventCardAdapter(Context ctx, OnEventClickListener listener) {
        this.context  = ctx;
        this.listener = listener;
    }

    public void setEvents(List<Event> list) {
        this.events = list;
        lastAnimatedPosition = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_event_card, parent, false);
        return new EventViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event e = events.get(position);
        holder.bind(e);

        // Fade-in animation as cards appear — only play once per position
        if (position > lastAnimatedPosition) {
            Animation fadeIn = AnimationUtils.loadAnimation(context, R.anim.fade_in);
            holder.itemView.startAnimation(fadeIn);
            lastAnimatedPosition = position;
        }

        holder.itemView.setOnClickListener(v -> listener.onEventClick(e));
    }

    @Override
    public int getItemCount() { return events.size(); }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        CardView  card;
        TextView  tvName, tvCategory, tvStatus, tvDate, tvVenue, tvRegs;
        ProgressBar pbCap;

        EventViewHolder(View v) {
            super(v);
            card       = v.findViewById(R.id.card_event);
            tvName     = v.findViewById(R.id.tv_card_name);
            tvCategory = v.findViewById(R.id.tv_card_category);
            tvStatus   = v.findViewById(R.id.tv_card_status);
            tvDate     = v.findViewById(R.id.tv_card_date);
            tvVenue    = v.findViewById(R.id.tv_card_venue);
            tvRegs     = v.findViewById(R.id.tv_card_regs);
            pbCap      = v.findViewById(R.id.pb_card_capacity);
        }

        void bind(Event e) {
            tvName.setText(e.getEventName());
            tvCategory.setText(e.getCategory());
            tvStatus.setText(e.getStatus());
            tvDate.setText(e.getEventDate());
            tvVenue.setText(e.getVenue());
            tvRegs.setText(e.getRegistrationSummary() + " registered");
            pbCap.setProgress(e.getCapacityPercent());

            // Colour the status badge based on the event state
            int colour;
            switch (e.getStatus()) {
                case Event.STATUS_FULL:      colour = 0xFFE53935; break; // red
                case Event.STATUS_CANCELLED: colour = 0xFF9E9E9E; break; // grey
                case Event.STATUS_COMPLETED: colour = 0xFF1E88E5; break; // blue
                default:                     colour = 0xFF43A047; break; // green = Active
            }
            tvStatus.setBackgroundColor(colour);
        }
    }
}
