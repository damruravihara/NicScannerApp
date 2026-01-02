package com.example.nicdlsdk.ocr;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import androidx.annotation.NonNull;

import com.example.nicdlsdk.ScanCallback;
import com.example.nicdlsdk.model.ScanResult;
import com.example.nicdlsdk.parser.NicParser;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;
import com.google.mlkit.vision.objects.DetectedObject;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextProcessor {
    private final ObjectDetector objectDetector;
    private final TextRecognizer textRecognizer;

    public TextProcessor(Context context) {
        // 1. Configure Object Detector for cropping
        ObjectDetectorOptions options =
                new ObjectDetectorOptions.Builder()
                        .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                        .enableMultipleObjects()
                        .build();
        objectDetector = ObjectDetection.getClient(options);

        // 2. Configure Text Recognizer (Offline Latin script)
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }

    public void processImage(Bitmap originalBitmap, ScanCallback callback) {
        InputImage image = InputImage.fromBitmap(originalBitmap, 0);

        // Step 1: Detect Object to Crop (Optional but requested)
        objectDetector.process(image)
                .addOnSuccessListener(detectedObjects -> {
                    Bitmap processedBitmap = originalBitmap;

                    // If a prominent object is found, crop it.
                    // Otherwise, use the center 80% as fallback.
                    if (!detectedObjects.isEmpty()) {
                        DetectedObject obj = detectedObjects.get(0);
                        Rect box = obj.getBoundingBox();

                        // Safety check boundaries
                        if (box.left >= 0 && box.top >= 0 &&
                                box.right <= originalBitmap.getWidth() &&
                                box.bottom <= originalBitmap.getHeight()) {
                            processedBitmap = Bitmap.createBitmap(originalBitmap,
                                    box.left, box.top, box.width(), box.height());
                        }
                    }

                    // Step 2: Run OCR on (cropped) image
                    runTextRecognition(processedBitmap, callback);
                })
                .addOnFailureListener(e -> {
                    // Fallback to full image OCR if detection fails
                    runTextRecognition(originalBitmap, callback);
                });
    }

    private void runTextRecognition(Bitmap bitmap, ScanCallback callback) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        textRecognizer.process(image)
                .addOnSuccessListener(text -> {
                    ScanResult result = parseOcrResult(text);
                    result.croppedImage = bitmap;
                    if (result.isSuccess) {
                        callback.onSuccess(result);
                    } else {
                        callback.onError("No valid ID found in image.");
                    }
                })
                .addOnFailureListener(e -> callback.onError("OCR Failed: " + e.getMessage()));
    }

    private ScanResult parseOcrResult(Text text) {
        ScanResult result = new ScanResult();
        String fullText = text.getText();

        // 1. Detect Type
        if (fullText.contains("DRIVING") || fullText.contains("LICENCE") || fullText.contains("DL")) {
            result.cardType = ScanResult.CardType.DRIVING_LICENSE;
            parseDrivingLicense(text, result);
        } else {
            // Default to NIC logic first
            if (tryParseNic(fullText, result)) {
                result.cardType = ScanResult.CardType.NIC;
            }
        }

        // If DL parsing failed to find NIC, try standard NIC parse again
        if (result.cardType == ScanResult.CardType.DRIVING_LICENSE && result.nicNumber == null) {
            tryParseNic(fullText, result);
        }

        result.isSuccess = (result.nicNumber != null);
        return result;
    }

    private boolean tryParseNic(String fullText, ScanResult result) {
        // Regex for Old (9+V/X) and New (12 digits)
        Pattern oldNicPattern = Pattern.compile("\\b[0-9]{9}[VvXx]\\b");
        Pattern newNicPattern = Pattern.compile("\\b[0-9]{12}\\b");

        Matcher oldMatcher = oldNicPattern.matcher(fullText);
        Matcher newMatcher = newNicPattern.matcher(fullText);

        String foundNic = null;
        if (oldMatcher.find()) foundNic = oldMatcher.group();
        else if (newMatcher.find()) foundNic = newMatcher.group();

        if (foundNic != null) {
            result.nicNumber = foundNic;
            NicParser.ParsedData data = NicParser.parse(foundNic);
            if (data != null) {
                result.dateOfBirth = data.dob;
                result.gender = data.gender;
            }
            return true;
        }
        return false;
    }

    private void parseDrivingLicense(Text text, ScanResult result) {
        // Driving License Parsing strategy:
        // 1. Look for NIC pattern inside DL
        // 2. Map Name based on keywords "Name" or positions

        List<Text.TextBlock> blocks = text.getTextBlocks();
        for (int i = 0; i < blocks.size(); i++) {
            String txt = blocks.get(i).getText();

            // Heuristic: Name usually appears after "Name" or "1, 2"
            if ((txt.contains("Name") || txt.contains("1.")) && i + 1 < blocks.size()) {
                // Take the next block as name (simplistic approach for demo)
                String potentialName = blocks.get(i+1).getText();
                // Filter out junk
                if(potentialName.length() > 3 && !potentialName.matches(".*\\d.*")) {
                    result.fullName = potentialName.replace("\n", " ");
                }
            }
        }

        // Fallback: search for NIC in DL
        tryParseNic(text.getText(), result);
    }
}