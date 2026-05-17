package com.example.lostandfound;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class CreateAdvertActivity extends Activity {
    private static final int PICK_IMAGE_REQUEST = 1001;

    private DatabaseHelper databaseHelper;
    private RadioGroup postTypeGroup;
    private Spinner categorySpinner;
    private EditText nameInput;
    private EditText contactNameInput;
    private EditText phoneInput;
    private EditText descriptionInput;
    private EditText dateInput;
    private EditText timeInput;
    private EditText locationInput;
    private ImageView selectedImage;
    private Button chooseImageButton;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        databaseHelper = new DatabaseHelper(this);
        postTypeGroup = findViewById(R.id.postTypeGroup);
        categorySpinner = findViewById(R.id.categorySpinner);
        nameInput = findViewById(R.id.nameInput);
        contactNameInput = findViewById(R.id.contactNameInput);
        phoneInput = findViewById(R.id.phoneInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dateInput = findViewById(R.id.dateInput);
        timeInput = findViewById(R.id.timeInput);
        locationInput = findViewById(R.id.locationInput);
        selectedImage = findViewById(R.id.selectedImage);
        chooseImageButton = findViewById(R.id.chooseImageButton);
        Button saveButton = findViewById(R.id.saveButton);
        TextView backArrow = findViewById(R.id.backArrow);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.categories_array,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        dateInput.setOnClickListener(v -> showDatePicker());
        timeInput.setOnClickListener(v -> showTimePicker());
        chooseImageButton.setOnClickListener(v -> openImagePicker());
        saveButton.setOnClickListener(v -> saveAdvert());
        backArrow.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> dateInput.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> timeInput.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)),
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = copyImageToAppStorage(data.getData());
            selectedImage.setImageURI(imageUri);
            chooseImageButton.setText("Change Image");
        } else if (requestCode == PICK_IMAGE_REQUEST) {
            Toast.makeText(this, "Image selection cancelled.", Toast.LENGTH_SHORT).show();
        }
    }

    private Uri copyImageToAppStorage(Uri sourceUri) {
        File imageFolder = new File(getFilesDir(), "post_images");
        if (!imageFolder.exists()) {
            imageFolder.mkdirs();
        }

        File imageFile = new File(imageFolder, "post_" + System.currentTimeMillis() + ".jpg");
        try (InputStream input = getContentResolver().openInputStream(sourceUri);
             OutputStream output = new FileOutputStream(imageFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while (input != null && (bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            return Uri.fromFile(imageFile);
        } catch (Exception e) {
            Toast.makeText(this, "Could not copy selected image.", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void saveAdvert() {
        String name = nameInput.getText().toString().trim();
        String contactName = contactNameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String time = timeInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String category = (String) categorySpinner.getSelectedItem();

        if (imageUri == null) {
            Toast.makeText(this, "Please upload an image for this post.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(location) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Please complete all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        Advert advert = new Advert();
        advert.postType = postTypeGroup.getCheckedRadioButtonId() == R.id.radioFound ? "Found" : "Lost";
        advert.category = category;
        advert.name = name;
        advert.contactName = contactName;
        advert.phone = phone;
        advert.description = TextUtils.isEmpty(description) ? "No additional description." : description;
        advert.itemDate = buildItemDate(date, time);
        advert.location = location;
        advert.imageUri = imageUri.toString();
        advert.postedAt = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(new Date());

        long id = databaseHelper.insertAdvert(advert);
        if (id > 0) {
            Toast.makeText(this, "Advert saved.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, AdvertListActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Could not save advert.", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildItemDate(String date, String time) {
        if (TextUtils.isEmpty(date) && TextUtils.isEmpty(time)) {
            return "Not provided";
        }
        if (TextUtils.isEmpty(time)) {
            return date;
        }
        if (TextUtils.isEmpty(date)) {
            return time;
        }
        return date + " " + time;
    }
}
