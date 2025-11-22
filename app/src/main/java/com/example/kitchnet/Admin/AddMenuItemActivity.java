package com.example.kitchnet.Admin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.kitchnet.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AddMenuItemActivity extends AppCompatActivity {

    private static final String TAG = "AddMenuItemActivity";

    private EditText etItemName, etPrice, etDescription;
    private Spinner spinnerCategory;
    private ImageView ivPreviewImage;
    private Button btnSaveItem;
    private LinearLayout layoutUploadImage;
    private Uri imageUri;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageRef;
    private ProgressDialog progressDialog;



    private boolean isEditMode = false;
    private String itemId;
    private String existingImageUrl;


    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    ivPreviewImage.setImageURI(uri);
                    Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Image selected: " + uri.toString());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_menu_item);

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> {
            onBackPressed(); // go back to the fragment automatically
        });


        initViews();
        setupSpinner();
        setupFirebase();
        setupListeners();

        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra("isEditMode", false);

        if (isEditMode) {
            itemId = intent.getStringExtra("itemId");
            etItemName.setText(intent.getStringExtra("name"));
            etPrice.setText(String.valueOf(intent.getDoubleExtra("price", 0)));
            etDescription.setText(intent.getStringExtra("description"));
            existingImageUrl = intent.getStringExtra("imageUrl");

            // Change title and button
            TextView head = findViewById(R.id.addItemHead);
            head.setText("Edit Item");
            btnSaveItem.setText("Update Item");

            // Set category spinner position
            String category = intent.getStringExtra("category");
            ArrayAdapter adapter = (ArrayAdapter) spinnerCategory.getAdapter();
            int pos = adapter.getPosition(category);
            if (pos >= 0) spinnerCategory.setSelection(pos);

            // Load existing image
            if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                Glide.with(this)
                        .load(existingImageUrl)
                        .placeholder(R.drawable.ic_upload)
                        .into(ivPreviewImage);
            }
        }

        btnSaveItem.setOnClickListener(v -> {
            if (isEditMode) {
                updateMenuItem();
            } else {
                uploadMenuItem();
            }
        });

    }

    private void updateMenuItem() {
        progressDialog.setMessage("Updating item...");
        progressDialog.show();

        String name = etItemName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        double price = Double.parseDouble(etPrice.getText().toString().trim());

        if (imageUri != null) {
            uploadImageAndUpdate(name, price, category, description);
        } else {
            updateFirestoreItem(name, price, category, description, existingImageUrl);
        }
    }

    private void uploadImageAndUpdate(String name, double price, String category, String description) {
        String fileName = "menu_" + System.currentTimeMillis() + ".jpg";
        StorageReference fileRef = storageRef.child("menu_images/" + fileName);

        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    updateFirestoreItem(name, price, category, description, uri.toString());
                }))
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateFirestoreItem(String name, double price, String category, String description, String imageUrl) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("price", price);
        item.put("category", category);
        item.put("description", description);
        item.put("imageUrl", imageUrl);
        item.put("updatedAt", new Date());

        db.collection("menu_items").document(itemId)
                .update(item)
                .addOnSuccessListener(unused -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Item updated successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK); // Signal success
                    finish(); // ✅ go back to fragment
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void initViews() {
        etItemName = findViewById(R.id.etItemName);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivPreviewImage = findViewById(R.id.ivPreviewImage);
        btnSaveItem = findViewById(R.id.btnSaveItem);
        layoutUploadImage = findViewById(R.id.layoutUploadImage);

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait...");
    }

    private void setupSpinner() {
        String[] categories = {"Select Category", "Starter", "Main Course", "Dessert", "Beverages"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupFirebase() {
        try {
            db = FirebaseFirestore.getInstance();

            // Initialize storage with explicit bucket URL
//            storage = FirebaseStorage.getInstance("gs://kitchnet-9ed77.firebasestorage.app");
            storage = FirebaseStorage.getInstance("gs://kitchnet-9ed77.appspot.com");
            storageRef = storage.getReference();

            String storageBucket = storage.getApp().getOptions().getStorageBucket();
            Log.d(TAG, "Storage Bucket: " + storageBucket);
            Log.d(TAG, "Storage Reference: " + storageRef.toString());
            Log.d(TAG, "Firebase initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization error", e);
            Toast.makeText(this, "Firebase initialization failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupListeners() {
        layoutUploadImage.setOnClickListener(v -> {
            imagePickerLauncher.launch("image/*");
        });

        ivPreviewImage.setOnClickListener(v -> {
            imagePickerLauncher.launch("image/*");
        });

        btnSaveItem.setOnClickListener(v -> {
            if (validateInput()) {
                uploadMenuItem();
            }
        });
    }

    private boolean validateInput() {
        String itemName = etItemName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        if (itemName.isEmpty()) {
            etItemName.setError("Item name required");
            etItemName.requestFocus();
            return false;
        }

        if (priceStr.isEmpty()) {
            etPrice.setError("Price required");
            etPrice.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(priceStr);
            if (price <= 0) {
                etPrice.setError("Price must be greater than 0");
                etPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etPrice.setError("Invalid price format");
            etPrice.requestFocus();
            return false;
        }

        if (spinnerCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void uploadMenuItem() {
        String name = etItemName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        double price = Double.parseDouble(etPrice.getText().toString().trim());

        progressDialog.setMessage("Processing...");
        progressDialog.show();

        if (imageUri != null) {
            uploadImageAndSave(name, price, category, description);
        } else {
            // Save without image
            saveToFirestore(name, price, category, description, "");
        }
    }

    private void uploadImageAndSave(String name, double price, String category, String description) {
        try {
            // Create unique filename
            String fileName = "menu_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";

            // Create reference with explicit path
//            StorageReference fileRef = storageRef.child("menu_images/" + fileName);
            StorageReference fileRef = storageRef.child("menu_images/" + category + "/" + fileName);

            String fullPath = fileRef.getPath();
            Log.d(TAG, "Full storage path: " + fullPath);
            Log.d(TAG, "Storage bucket: " + fileRef.getBucket());
            Log.d(TAG, "Uploading from URI: " + imageUri.toString());

            progressDialog.setMessage("Uploading image...");

            fileRef.putFile(imageUri)
                    .addOnProgressListener(snapshot -> {
                        double progress = (100.0 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                        progressDialog.setMessage("Uploading: " + (int) progress + "%");
                        Log.d(TAG, "Upload progress: " + (int) progress + "%");
                    })
                    .addOnSuccessListener(taskSnapshot -> {
                        Log.d(TAG, "Image uploaded successfully");
                        progressDialog.setMessage("Getting image URL...");

                        fileRef.getDownloadUrl()
                                .addOnSuccessListener(uri -> {
                                    String downloadUrl = uri.toString();
                                    Log.d(TAG, "Download URL obtained: " + downloadUrl);
                                    saveToFirestore(name, price, category, description, downloadUrl);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to get download URL", e);
                                    progressDialog.dismiss();
                                    Toast.makeText(this, "Failed to get image URL. Saving without image...", Toast.LENGTH_SHORT).show();
                                    // Save without image URL as fallback
                                    saveToFirestore(name, price, category, description, "");
                                });
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Upload failed", e);
                        progressDialog.dismiss();

                        String errorMsg = e.getMessage();
                        if (errorMsg != null && errorMsg.contains("does not exist")) {
                            Toast.makeText(this, "Storage configuration error. Please check Firebase Console. Saving item without image...", Toast.LENGTH_LONG).show();
                            // Save without image as fallback
                            progressDialog.show();
                            saveToFirestore(name, price, category, description, "");
                        } else {
                            Toast.makeText(this, "Upload failed: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Log.e(TAG, "Exception in uploadImageAndSave", e);
            progressDialog.dismiss();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveToFirestore(String name, double price, String category, String description, String imageUrl) {
        progressDialog.setMessage("Saving to database...");

        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("price", price);
        item.put("category", category);
        item.put("description", description);
        item.put("imageUrl", imageUrl);
        item.put("available", true);
        item.put("createdAt", new Date());

        Log.d(TAG, "Saving item to Firestore: " + name);

        db.collection("menu_items")
                .add(item)
                .addOnSuccessListener(documentReference -> {
                    progressDialog.dismiss();
                    Log.d(TAG, "Item saved with ID: " + documentReference.getId());
                    Toast.makeText(this, "✓ Item added successfully!", Toast.LENGTH_SHORT).show();
                    clearFields();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "Firestore save failed", e);
                    Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void clearFields() {
        etItemName.setText("");
        etPrice.setText("");
        etDescription.setText("");
        spinnerCategory.setSelection(0);
        ivPreviewImage.setImageResource(R.drawable.ic_upload);
        imageUri = null;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}
