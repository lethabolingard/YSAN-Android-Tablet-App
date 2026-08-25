package com.ysan.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ysan.app.R;
import com.ysan.app.models.Event;

import java.util.ArrayList;
import java.util.List;

/** Left-panel list of events in the management screen. */
public class ManageEventAdapter extends RecyclerView.Adapter<ManageEventAdapter.VH> {

    public interface OnEventActionListener {
        void onEventClick(Event event);
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    private List<Event>            events = new ArrayList<>();
    private final Context          context;
    private final OnEventActionListener listener;

    public ManageEventAdapter(Context ctx, OnEventActionListener l) {
        this.context  = ctx;
        this.listener = l;
    }

    public void setEvents(List<Event> list) {
        this.events = list;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_manage_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Event e = events.get(position);
        h.tvName.setText(e.getEventName());
        h.tvMeta.setText(e.getCategory() + "  ·  " + e.getStatus());
        h.tvDate.setText(e.getEventDate());

        h.itemView.setOnClickListener(v -> listener.onEventClick(e));
        h.btnEdit.setOnClickListener(v   -> listener.onEditClick(e));
        h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(e));
    }

    @Override public int getItemCount() { return events.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta, tvDate;
        Button   btnEdit, btnDelete;
        VH(View v) {
            super(v);
            tvName    = v.findViewById(R.id.tv_manage_name);
            tvMeta    = v.findViewById(R.id.tv_manage_meta);
            tvDate    = v.findViewById(R.id.tv_manage_date);
            btnEdit   = v.findViewById(R.id.btn_manage_edit);
            btnDelete = v.findViewById(R.id.btn_manage_delete);
        }
    }
}
