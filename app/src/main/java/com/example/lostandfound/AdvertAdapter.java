package com.example.lostandfound;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class AdvertAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final List<Advert> adverts = new ArrayList<>();

    public AdvertAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    public void setAdverts(List<Advert> newAdverts) {
        adverts.clear();
        adverts.addAll(newAdverts);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return adverts.size();
    }

    @Override
    public Advert getItem(int position) {
        return adverts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return adverts.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.row_advert, parent, false);
        }

        Advert advert = getItem(position);
        ImageView image = view.findViewById(R.id.advertImage);
        TextView badge = view.findViewById(R.id.advertBadge);
        TextView title = view.findViewById(R.id.advertTitle);
        TextView category = view.findViewById(R.id.advertCategory);
        TextView location = view.findViewById(R.id.advertLocation);
        TextView posted = view.findViewById(R.id.advertPosted);

        title.setText(advert.name);
        badge.setText(advert.postType.toUpperCase());
        badge.setBackgroundResource("Found".equals(advert.postType) ? R.drawable.badge_found : R.drawable.badge_lost);
        category.setText(advert.category);
        location.setText(advert.location);
        posted.setText(advert.postedAt);
        image.setImageURI(Uri.parse(advert.imageUri));
        return view;
    }
}
