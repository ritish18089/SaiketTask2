package com.example;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {
    private Path drawPath;
    private Paint drawPaint, canvasPaint;
    private int paintColor = Color.RED;
    private Canvas drawCanvas;
    private Bitmap canvasBitmap;
    private float brushSize = 10;
    
    private List<DrawPath> paths = new ArrayList<>();
    private List<DrawPath> undonePaths = new ArrayList<>();

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupDrawing();
    }

    private void setupDrawing() {
        drawPath = new Path();
        drawPaint = new Paint();
        drawPaint.setColor(paintColor);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(brushSize);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        canvasPaint = new Paint(Paint.DITHER_FLAG);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            drawCanvas = new Canvas(canvasBitmap);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);
        canvas.drawPath(drawPath, drawPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                undonePaths.clear();
                drawPath.moveTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_MOVE:
                drawPath.lineTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_UP:
                drawCanvas.drawPath(drawPath, drawPaint);
                paths.add(new DrawPath(new Path(drawPath), paintColor, brushSize, drawPaint.getXfermode() != null));
                drawPath.reset();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    public void setBrushSize(float newSize) {
        brushSize = newSize;
        drawPaint.setStrokeWidth(brushSize);
    }

    public void setColor(int newColor) {
        invalidate();
        paintColor = newColor;
        drawPaint.setColor(paintColor);
        drawPaint.setXfermode(null);
    }

    public void setEraser(boolean isEraser) {
        if (isEraser) {
            drawPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        } else {
            drawPaint.setXfermode(null);
        }
    }

    public void setHighlighter(boolean isHighlighter) {
        if (isHighlighter) {
            drawPaint.setAlpha(100);
            drawPaint.setStrokeWidth(brushSize * 2);
        } else {
            drawPaint.setAlpha(255);
            drawPaint.setStrokeWidth(brushSize);
        }
    }

    public void undo() {
        if (paths.size() > 0) {
            undonePaths.add(paths.remove(paths.size() - 1));
            redraw();
        }
    }

    public void redo() {
        if (undonePaths.size() > 0) {
            paths.add(undonePaths.remove(undonePaths.size() - 1));
            redraw();
        }
    }

    private void redraw() {
        canvasBitmap.eraseColor(Color.TRANSPARENT);
        for (DrawPath dp : paths) {
            drawPaint.setColor(dp.color);
            drawPaint.setStrokeWidth(dp.strokeWidth);
            if (dp.isEraser) {
                drawPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            } else {
                drawPaint.setXfermode(null);
            }
            drawCanvas.drawPath(dp.path, drawPaint);
        }
        // Reset to current settings
        drawPaint.setColor(paintColor);
        drawPaint.setStrokeWidth(brushSize);
        drawPaint.setXfermode(null);
        invalidate();
    }

    public Bitmap getDrawingBitmap() {
        return canvasBitmap;
    }

    private static class DrawPath {
        Path path;
        int color;
        float strokeWidth;
        boolean isEraser;
        DrawPath(Path p, int c, float sw, boolean e) {
            path = p; color = c; strokeWidth = sw; isEraser = e;
        }
    }
}
