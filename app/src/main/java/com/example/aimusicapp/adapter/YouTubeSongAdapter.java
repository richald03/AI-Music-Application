package com.example.aimusicapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.aimusicapp.R;
import com.example.aimusicapp.model.YouTubeSong;

import java.util.List;

public class YouTubeSongAdapter extends RecyclerView.Adapter<YouTubeSongAdapter.VH> {

    public interface Click { void onClick(YouTubeSong s); }

    List<YouTubeSong> list;
    Click click;

    public YouTubeSongAdapter(List<YouTubeSong> list, Click click) {
        this.list = list;
        this.click = click;
    }

    class VH extends RecyclerView.ViewHolder {
        TextView title, channel;

        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtTitle);
            channel = v.findViewById(R.id.txtChannel);
        }
    }

    @Override
    public VH onCreateViewHolder(ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext())
                .inflate(R.layout.item_youtube_song, p, false));
    }

    @Override
    public void onBindViewHolder(VH h, int i) {
        YouTubeSong s = list.get(i);
        h.title.setText(s.getTitle());
        h.channel.setText(s.getChannel());
        h.itemView.setOnClickListener(v -> click.onClick(s));
    }

    @Override
    public int getItemCount() { return list.size(); }
}
