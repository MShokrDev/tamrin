package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exercises logged per muscle group, drawn as bars in the app's line-art
 * language. Empty groups are still labelled so the chart keeps its shape.
 */
public final class MuscleChartView extends View {

    private static final float BAR_RADIUS = 6f;
    private static final float BASELINE_SPACE = 22f;
    private static final float VALUE_SPACE = 16f;
    private static final float MIN_BAR_FRACTION = 0.02f;

    private final List<String> labels = new ArrayList<>();
    private final List<Integer> values = new ArrayList<>();
    private final int maximum;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public MuscleChartView(Context context, String[] muscleCodes, Map<String, Integer> counts) {
        super(context);
        int largest = 0;
        for (String code : muscleCodes) {
            Integer count = counts.get(code);
            int value = count == null ? 0 : count;
            labels.add(ArabicText.muscle(context, code));
            values.add(value);
            largest = Math.max(largest, value);
        }
        barPaint.setColor(Design.TEXT_PRIMARY);
        textPaint.setColor(Design.TEXT_MUTED);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(context.getResources().getDisplayMetrics().scaledDensity
                * Dimens.PROGRESS_CHART_LABEL_SIZE);
        this.maximum = Math.max(largest, 1);
    }

    @Override protected void onDraw(Canvas canvas) {
        if (labels.isEmpty()) return;
        float width = getWidth();
        float height = getHeight();
        float baseline = height - Design.dp(getContext(), BASELINE_SPACE);
        float usableHeight = baseline - Design.dp(getContext(), VALUE_SPACE);

        int count = labels.size();
        float slot = width / count;
        float barWidth = Math.max(Design.dp(getContext(), 8f), slot * 0.42f);

        for (int i = 0; i < count; i++) {
            float centerX = width - slot * (i + 0.5f); // right-to-left, like the rest of the app
            int value = values.get(i);
            float fraction = value == 0 ? MIN_BAR_FRACTION : value / (float) maximum;
            float barHeight = Math.max(Design.dp(getContext(), 3f), usableHeight * fraction);

            barPaint.setColor(value == 0 ? Design.SURFACE_CHIP : Design.TEXT_PRIMARY);
            RectF bar = new RectF(centerX - barWidth / 2f, baseline - barHeight,
                    centerX + barWidth / 2f, baseline);
            canvas.drawRoundRect(bar, Design.dp(getContext(), BAR_RADIUS),
                    Design.dp(getContext(), BAR_RADIUS), barPaint);

            if (value > 0) {
                canvas.drawText(ArabicText.digits(value), centerX,
                        baseline - barHeight - Design.dp(getContext(), 5f), textPaint);
            }
            canvas.drawText(labels.get(i), centerX,
                    height - Design.dp(getContext(), 4f), textPaint);
        }
    }
}
