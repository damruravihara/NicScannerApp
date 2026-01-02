package com.example.nicdlsdk;

import com.example.nicdlsdk.model.ScanResult;

public interface ScanCallback {
    void onSuccess(ScanResult result);
    void onError(String error);
}