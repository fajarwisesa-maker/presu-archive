package com.example.nextbatch.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.nextbatch.R;

/**
 * ArrayAdapter for a Spinner whose first item is a hint ("Choose ...").
 * The hint is shown in grey and cannot be picked from the dropdown.
 */
public class HintSpinnerAdapter extends ArrayAdapter<String> {

    public HintSpinnerAdapter(@NonNull Context context, @NonNull String[] items) {
        super(context, R.layout.item_spinner, items);
        setDropDownViewResource(R.layout.item_spinner_dropdown);
    }

    @Override
    public boolean isEnabled(int position) {
        return position != 0;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View view = super.getView(position, convertView, parent);
        tint((TextView) view, position);
        return view;
    }

    @Override
    public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
        View view = super.getDropDownView(position, convertView, parent);
        tint((TextView) view, position);
        return view;
    }

    private void tint(TextView text, int position) {
        int color = position == 0 ? R.color.text_hint : R.color.text_primary;
        text.setTextColor(ContextCompat.getColor(getContext(), color));
    }

    /** Position of the item with this text, or 0 (the hint) if not found. */
    public int positionOf(String value) {
        for (int i = 1; i < getCount(); i++) {
            if (getItem(i) != null && getItem(i).equals(value)) return i;
        }
        return 0;
    }
}
