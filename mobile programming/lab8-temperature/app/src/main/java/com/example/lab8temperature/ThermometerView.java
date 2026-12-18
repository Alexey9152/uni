package com.example.lab8temperature;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class ThermometerView extends View {

    private static final float MIN_CELSIUS = -40f;
    private static final float MAX_CELSIUS = 100f;
    private static final int COLD = 0xFF1E88E5;
    private static final int HOT = 0xFFE53935;

    private final Paint bulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tubeRect = new RectF();
    private final ArgbEvaluator colorEvaluator = new ArgbEvaluator();
    private float level = 0f;
    private int fillColor = COLD;
    private ValueAnimator animator;

    public ThermometerView(Context context) {
        this(context, null);
    }

    public ThermometerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        bulbPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(3));
        borderPaint.setColor(Color.DKGRAY);
        tickPaint.setColor(Color.GRAY);
        tickPaint.setStrokeWidth(dp(1.5f));
    }

    public void setTemperatureCelsius(double celsius) {
        float target = (float) ((celsius - MIN_CELSIUS) / (MAX_CELSIUS - MIN_CELSIUS));
        target = Math.max(0f, Math.min(1f, target));
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(level, target);
        animator.setDuration(800);
        animator.addUpdateListener(a -> {
            level = (float) a.getAnimatedValue();
            fillColor = (Integer) colorEvaluator.evaluate(level, COLD, HOT);
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float pad = dp(8);
        float bulbR = Math.min(w * 0.3f, (h - 2 * pad) * 0.18f);
        float cx = w / 2f;
        float bulbCy = h - pad - bulbR;
        float tubeHalf = bulbR * 0.45f;
        float tubeTop = pad;

        tubeRect.set(cx - tubeHalf, tubeTop, cx + tubeHalf, bulbCy);
        canvas.drawRoundRect(tubeRect, tubeHalf, tubeHalf, bulbPaint);
        canvas.drawCircle(cx, bulbCy, bulbR, bulbPaint);

        for (int i = 0; i <= 7; i++) {
            float y = bulbCy - (bulbCy - tubeTop) * i / 7f;
            canvas.drawLine(cx + tubeHalf, y, cx + tubeHalf + dp(6), y, tickPaint);
        }

        float fillTop = bulbCy - (bulbCy - tubeTop) * level;
        fillPaint.setColor(fillColor);
        canvas.drawCircle(cx, bulbCy, bulbR * 0.75f, fillPaint);
        canvas.drawRect(cx - tubeHalf * 0.6f, fillTop, cx + tubeHalf * 0.6f, bulbCy, fillPaint);

        canvas.drawRoundRect(tubeRect, tubeHalf, tubeHalf, borderPaint);
        canvas.drawCircle(cx, bulbCy, bulbR, borderPaint);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
