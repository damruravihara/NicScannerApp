package com.example.nicscannerapp;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.nicdlsdk.NicDlScanner;
import com.example.nicdlsdk.ScanCallback;
import com.example.nicdlsdk.model.ScanResult;
// Note: You might need to import your library's R file if referencing specific views,
// but here we are using the SDK's internal activity so just the class is needed.
import com.example.nicdlsdk.ui.ScannerActivity;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_REQ_CODE = 101;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Make sure you have a basic layout with a button

        Button scanBtn = findViewById(R.id.btnStartScan);
        resultText = findViewById(R.id.txtResult);

        scanBtn.setOnClickListener(v -> {
            if (checkPermission()) {
                startScan();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQ_CODE);
            }
        });
    }

    private void startScan() {
        // Since we created a full ScannerActivity in the library,
        // the easiest way is to just launch that Activity!
        Intent intent = new Intent(this, ScannerActivity.class);
        startActivityForResult(intent, 1000);

        // Note: To get data back from ScannerActivity, you would ideally
        // implement startActivityForResult inside ScannerActivity or pass a singleton callback.
        // For the 'Public API' style requested (NicDlScanner.capture),
        // you would use the custom View integration approach shown in the previous answer.
    }

    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000 && resultCode == RESULT_OK) {
            if (data != null) {
                String result = data.getStringExtra("result");
                if (result != null) {
                    resultText.setText(result);
                }
            }
        }
    }
}