package com.example.nicdlsdk.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class OverlayView extends View {
    private Paint eraserPaint;
    private Paint borderPaint;
    private Paint backgroundPaint;
    private RectF cardBounds;
    private float radius = 30f;

    public OverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Semi-transparent background
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.parseColor("#99000000"));

        // Eraser to cut out the hole
        eraserPaint = new Paint();
        eraserPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));

        // Border for the hole
        borderPaint = new Paint();
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw full screen semi-transparent overlay
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);

        // Calculate card position (center)
        float width = getWidth();
        float height = getHeight();
        float cardWidth = width * 0.9f;
        float cardHeight = cardWidth * 0.63f; // Standard ID card ratio

        float left = (width - cardWidth) / 2;
        float top = (height - cardHeight) / 2;

        cardBounds = new RectF(left, top, left + cardWidth, top + cardHeight);

        // Cut the hole
        canvas.drawRoundRect(cardBounds, radius, radius, eraserPaint);

        // Draw the white border
        canvas.drawRoundRect(cardBounds, radius, radius, borderPaint);
    }

    public RectF getCardBounds() {
        return cardBounds;
    }
}