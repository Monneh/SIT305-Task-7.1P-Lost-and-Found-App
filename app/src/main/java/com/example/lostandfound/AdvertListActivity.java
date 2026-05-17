package com.example.lostandfound;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

public class AdvertListActivity extends Activity {
    private DatabaseHelper databaseHelper;
    private AdvertAdapter advertAdapter;
    private Spinner categoryFilter;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_list);

        databaseHelper = new DatabaseHelper(this);
        advertAdapter = new AdvertAdapter(this);
        categoryFilter = findViewById(R.id.categoryFilter);
        ListView advertsList = findViewById(R.id.advertsList);
        emptyText = findViewById(R.id.emptyText);
        TextView backArrow = findViewById(R.id.backArrow);

        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.filter_categories_array,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoryFilter.setAdapter(filterAdapter);
        advertsList.setAdapter(advertAdapter);

        backArrow.setOnClickListener(v -> finish());
        advertsList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ADVERT_ID, id);
            startActivity(intent);
        });

        categoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadAdverts();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                loadAdverts();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAdverts();
    }

    private void loadAdverts() {
        String category = (String) categoryFilter.getSelectedItem();
        advertAdapter.setAdverts(databaseHelper.getAdverts(category));
        emptyText.setVisibility(advertAdapter.getCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
