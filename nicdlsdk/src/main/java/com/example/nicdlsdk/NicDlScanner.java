package com.example.nicdlsdk;

import android.app.Activity;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.camera.view.PreviewView;
import androidx.lifecycle.LifecycleOwner;
import com.example.nicdlsdk.camera.CameraController;

public class NicDlScanner {
    private final Activity activity;
    private final CameraController cameraController;

    public NicDlScanner(@NonNull Activity activity) {
        this.activity = activity;
        this.cameraController = new CameraController(activity);
    }

    /**
     * Starts the camera preview.
     * @param previewView The view where camera stream will be rendered.
     */
    public void start(PreviewView previewView) {
        if (activity instanceof LifecycleOwner) {
            cameraController.startCamera((LifecycleOwner) activity, previewView);
        } else {
            throw new IllegalArgumentException("Activity must be a LifecycleOwner");
        }
    }

    /**
     * Captures image, crops, and runs OCR.
     */
    public void capture(ScanCallback callback) {
        cameraController.captureAndProcess(callback);
    }

    public void stop() {
        // CameraX handles lifecycle automatically, but we can clean up if needed
    }
}