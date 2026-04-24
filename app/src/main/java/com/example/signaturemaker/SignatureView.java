package com.example.signaturemaker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * Custom view that provides a drawing canvas for capturing signatures.
 */
public class SignatureView extends View {

    private static final float STROKE_WIDTH = 5f;
    private static final float TOUCH_TOLERANCE = 4f;

    private Paint paint;
    private Path path;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private float lastX;
    private float lastY;
    private int strokeColor = Color.BLACK;
    private float strokeWidth = STROKE_WIDTH;
    private boolean hasDrawing = false;

    public SignatureView(Context context) {
        super(context);
        init();
    }

    public SignatureView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SignatureView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(strokeColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(strokeWidth);

        path = new Path();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
        bitmapCanvas.drawColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawBitmap(bitmap, 0, 0, null);
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchStart(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                touchMove(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                touchUp();
                invalidate();
                break;
        }
        return true;
    }

    private void touchStart(float x, float y) {
        path.reset();
        path.moveTo(x, y);
        lastX = x;
        lastY = y;
        hasDrawing = true;
    }

    private void touchMove(float x, float y) {
        float dx = Math.abs(x - lastX);
        float dy = Math.abs(y - lastY);
        if (dx >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
            path.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
            lastX = x;
            lastY = y;
        }
    }

    private void touchUp() {
        path.lineTo(lastX, lastY);
        bitmapCanvas.drawPath(path, paint);
        path.reset();
    }

    /** Clears the signature canvas. */
    public void clear() {
        if (bitmapCanvas != null) {
            bitmapCanvas.drawColor(Color.WHITE);
        }
        path.reset();
        hasDrawing = false;
        invalidate();
    }

    /** Returns true if the canvas is blank (no signature drawn). */
    public boolean isEmpty() {
        return !hasDrawing;
    }

    /** Returns the signature as a Bitmap with a white background. */
    public Bitmap getSignatureBitmap() {
        // Commit any in-progress strokes
        if (!path.isEmpty()) {
            bitmapCanvas.drawPath(path, paint);
            path.reset();
        }
        return bitmap.copy(Bitmap.Config.ARGB_8888, false);
    }

    /** Returns the signature as a transparent-background Bitmap. */
    public Bitmap getTransparentSignatureBitmap() {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pixels = new int[w * h];
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h);
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] == Color.WHITE) {
                pixels[i] = Color.TRANSPARENT;
            }
        }
        Bitmap transparent = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        transparent.setPixels(pixels, 0, w, 0, 0, w, h);
        return transparent;
    }

    /** Sets the ink color used for drawing. */
    public void setStrokeColor(int color) {
        strokeColor = color;
        paint.setColor(color);
    }

    /** Sets the stroke width used for drawing. */
    public void setStrokeWidth(float width) {
        strokeWidth = width;
        paint.setStrokeWidth(width);
    }
}
