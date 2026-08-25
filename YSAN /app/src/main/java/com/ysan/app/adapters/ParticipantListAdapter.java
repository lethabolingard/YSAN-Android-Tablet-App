package com.ysan.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ysan.app.R;
import com.ysan.app.models.Participant;

import java.util.List;

/** Simple list of participants shown in the event detail screen. */
public class ParticipantListAdapter extends RecyclerView.Adapter<ParticipantListAdapter.VH> {

    private List<Participant> participants;

    public ParticipantListAdapter(List<Participant> list) {
        this.participants = list;
    }

    public void setParticipants(List<Participant> list) {
        this.participants = list;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Participant p = participants.get(position);
        h.tvName.setText(p.getParticipantName());
        h.tvContact.setText(p.getEmail() + "  ·  " + p.getPhone());
        h.tvTimestamp.setText(p.getRegistrationTimestamp());
    }

    @Override public int getItemCount() { return participants != null ? participants.size() : 0; }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvContact, tvTimestamp;
        VH(View v) {
            super(v);
            tvName      = v.findViewById(R.id.tv_p_name);
            tvContact   = v.findViewById(R.id.tv_p_contact);
            tvTimestamp = v.findViewById(R.id.tv_p_timestamp);
        }
    }
}
