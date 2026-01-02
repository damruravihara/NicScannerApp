package com.example.nicdlsdk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;

import com.example.nicdlsdk.NicDlScanner;
import com.example.nicdlsdk.R;
import com.example.nicdlsdk.ScanCallback;
import com.example.nicdlsdk.model.ScanResult;

public class ScannerActivity extends AppCompatActivity {

    private NicDlScanner scanner;
    private ProgressBar progressBar;
    private Button btnCapture;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        PreviewView previewView = findViewById(R.id.previewView);
        progressBar = findViewById(R.id.progressBar);
        btnCapture = findViewById(R.id.btnCapture);

        scanner = new NicDlScanner(this);

        // Start Camera
        try {
            scanner.start(previewView);
        } catch (Exception e) {
            Toast.makeText(this, "Permission Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        btnCapture.setOnClickListener(v -> {
            progressBar.setVisibility(View.VISIBLE);
            btnCapture.setEnabled(false);

            scanner.capture(new ScanCallback() {
                @Override
                public void onSuccess(ScanResult result) {
                    progressBar.setVisibility(View.GONE);
                    showResultDialog(result);
                }

                @Override
                public void onError(String error) {
                    progressBar.setVisibility(View.GONE);
                    btnCapture.setEnabled(true);
                    Toast.makeText(ScannerActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showResultDialog(ScanResult result) {
        // Simple AlertDialog to show results
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Scan Success: " + result.cardType)
                .setMessage(result.toString())
                .setPositiveButton("OK", (dialog, which) -> {
                    // Return result to calling activity or reset
                    btnCapture.setEnabled(true);
                    Intent intent = new Intent();
                    intent.putExtra("result", String.valueOf(result));
                    setResult(RESULT_OK, intent);
                    finish();
                })
                .setCancelable(false)
                .show();
    }
}