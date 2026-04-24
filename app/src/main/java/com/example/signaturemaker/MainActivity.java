package com.example.signaturemaker;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_WRITE_PERMISSION = 100;

    private SignatureView signatureView;
    private MaterialButton btnClear;
    private MaterialButton btnSave;
    private MaterialButton btnColorBlack;
    private MaterialButton btnColorBlue;
    private MaterialButton btnColorRed;
    private SeekBar seekBarStroke;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        signatureView = findViewById(R.id.signatureView);
        btnClear = findViewById(R.id.btnClear);
        btnSave = findViewById(R.id.btnSave);
        btnColorBlack = findViewById(R.id.btnColorBlack);
        btnColorBlue = findViewById(R.id.btnColorBlue);
        btnColorRed = findViewById(R.id.btnColorRed);
        seekBarStroke = findViewById(R.id.seekBarStroke);

        btnClear.setOnClickListener(v -> signatureView.clear());

        btnSave.setOnClickListener(v -> saveSignature());

        btnColorBlack.setOnClickListener(v -> signatureView.setStrokeColor(Color.BLACK));
        btnColorBlue.setOnClickListener(v -> signatureView.setStrokeColor(Color.BLUE));
        btnColorRed.setOnClickListener(v -> signatureView.setStrokeColor(Color.RED));

        seekBarStroke.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float width = 2f + progress;
                signatureView.setStrokeWidth(width);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Default stroke width matches SeekBar initial progress (3 = 2+3 = 5dp)
        seekBarStroke.setProgress(3);
    }

    private void saveSignature() {
        if (signatureView.isEmpty()) {
            Toast.makeText(this, R.string.empty_signature_message, Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_WRITE_PERMISSION);
                return;
            }
        }

        performSave();
    }

    private void performSave() {
        Bitmap bitmap = signatureView.getSignatureBitmap();
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "signature_" + timestamp + ".png";

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SignatureMaker");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }

        Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (imageUri == null) {
            Toast.makeText(this, R.string.save_error_message, Toast.LENGTH_SHORT).show();
            return;
        }

        try (OutputStream out = getContentResolver().openOutputStream(imageUri)) {
            if (out == null) {
                Toast.makeText(this, R.string.save_error_message, Toast.LENGTH_SHORT).show();
                return;
            }
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException e) {
            Toast.makeText(this, R.string.save_error_message, Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            getContentResolver().update(imageUri, values, null, null);
        }

        Toast.makeText(this, getString(R.string.save_success_message, fileName), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WRITE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                performSave();
            } else {
                Toast.makeText(this, R.string.permission_denied_message, Toast.LENGTH_SHORT).show();
            }
        }
    }
}
