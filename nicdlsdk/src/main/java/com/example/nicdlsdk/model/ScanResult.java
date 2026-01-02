package com.example.nicdlsdk.model;

import android.graphics.Bitmap;

public class ScanResult {
    public enum CardType { NIC, DRIVING_LICENSE, UNKNOWN }

    public CardType cardType;
    public String nicNumber;
    public String fullName;
    public String dateOfBirth; // Format: yyyy-MM-dd
    public String gender;      // Male / Female
    public Bitmap croppedImage;
    public boolean isSuccess;

    public ScanResult() {
        this.cardType = CardType.UNKNOWN;
        this.isSuccess = false;
    }

    @Override
    public String toString() {
        return "Type: " + cardType + "\nNIC: " + nicNumber + "\nName: " + fullName +
                "\nDOB: " + dateOfBirth + "\nGender: " + gender;
    }
}