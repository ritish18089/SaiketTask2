package com.example;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class CropOverlayView extends View {
    private RectF cropRect = new RectF();
    private Paint borderPaint, gridPaint, overlayPaint;
    private float lastX, lastY;
    private int activeHandle = -1; // 0-3 corners, 4 center

    public CropOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setup();
    }

    private void setup() {
        borderPaint = new Paint();
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStrokeWidth(5);
        borderPaint.setStyle(Paint.Style.STROKE);

        gridPaint = new Paint();
        gridPaint.setColor(Color.WHITE);
        gridPaint.setAlpha(100);
        gridPaint.setStrokeWidth(2);

        overlayPaint = new Paint();
        overlayPaint.setColor(Color.BLACK);
        overlayPaint.setAlpha(150);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cropRect.set(w * 0.1f, h * 0.1f, w * 0.9f, h * 0.9f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Draw dimmed overlay
        canvas.drawRect(0, 0, getWidth(), cropRect.top, overlayPaint);
        canvas.drawRect(0, cropRect.bottom, getWidth(), getHeight(), overlayPaint);
        canvas.drawRect(0, cropRect.top, cropRect.left, cropRect.bottom, overlayPaint);
        canvas.drawRect(cropRect.right, cropRect.top, getWidth(), cropRect.bottom, overlayPaint);

        // Draw border
        canvas.drawRect(cropRect, borderPaint);

        // Draw grid
        float w = cropRect.width();
        float h = cropRect.height();
        canvas.drawLine(cropRect.left + w/3, cropRect.top, cropRect.left + w/3, cropRect.bottom, gridPaint);
        canvas.drawLine(cropRect.left + 2*w/3, cropRect.top, cropRect.left + 2*w/3, cropRect.bottom, gridPaint);
        canvas.drawLine(cropRect.left, cropRect.top + h/3, cropRect.right, cropRect.top + h/3, gridPaint);
        canvas.drawLine(cropRect.left, cropRect.top + 2*h/3, cropRect.right, cropRect.top + 2*h/3, gridPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                activeHandle = getHandle(x, y);
                lastX = x;
                lastY = y;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (activeHandle != -1) {
                    float dx = x - lastX;
                    float dy = y - lastY;
                    moveHandle(activeHandle, dx, dy);
                    lastX = x;
                    lastY = y;
                    invalidate();
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    private int getHandle(float x, float y) {
        float threshold = 50;
        if (Math.abs(x - cropRect.left) < threshold && Math.abs(y - cropRect.top) < threshold) return 0;
        if (Math.abs(x - cropRect.right) < threshold && Math.abs(y - cropRect.top) < threshold) return 1;
        if (Math.abs(x - cropRect.right) < threshold && Math.abs(y - cropRect.bottom) < threshold) return 2;
        if (Math.abs(x - cropRect.left) < threshold && Math.abs(y - cropRect.bottom) < threshold) return 3;
        if (cropRect.contains(x, y)) return 4;
        return -1;
    }

    private void moveHandle(int handle, float dx, float dy) {
        switch (handle) {
            case 0: cropRect.left += dx; cropRect.top += dy; break;
            case 1: cropRect.right += dx; cropRect.top += dy; break;
            case 2: cropRect.right += dx; cropRect.bottom += dy; break;
            case 3: cropRect.left += dx; cropRect.bottom += dy; break;
            case 4: cropRect.offset(dx, dy); break;
        }
        // Boundaries
        cropRect.left = Math.max(0, Math.min(cropRect.left, cropRect.right - 100));
        cropRect.top = Math.max(0, Math.min(cropRect.top, cropRect.bottom - 100));
        cropRect.right = Math.min(getWidth(), Math.max(cropRect.right, cropRect.left + 100));
        cropRect.bottom = Math.min(getHeight(), Math.max(cropRect.bottom, cropRect.top + 100));
    }

    public RectF getCropRect() { return cropRect; }
    
    public void setAspectRatio(float ratio) {
        float w = cropRect.width();
        float h = w / ratio;
        if (h > getHeight()) {
            h = getHeight() * 0.8f;
            w = h * ratio;
        }
        float cx = cropRect.centerX();
        float cy = cropRect.centerY();
        cropRect.set(cx - w/2, cy - h/2, cx + w/2, cy + h/2);
        invalidate();
    }
}
