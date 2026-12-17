package com.mahamad.gym;

// Archived 2026-12-17: the settings switch that nothing turned on. It was never
// shown on any screen; it is kept here with the code that drew it.
//
// It used Dimens.TOGGLE_WIDTH, TOGGLE_HEIGHT and TOGGLE_KNOB_INSET, which came out
// with it, and the two strings figure_images / figure_code are still in use by the
// drawing chooser that replaced it.

    /** The white pill switch in settings. */
    public static final class ToggleView extends View {
        private boolean checked;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public ToggleView(Context context, boolean checked) {
            super(context);
            this.checked = checked;
            setLayoutParams(layoutParams(Design.dp(context, Dimens.TOGGLE_WIDTH),
                    Design.dp(context, Dimens.TOGGLE_HEIGHT)));
        }

        public boolean isChecked() {
            return checked;
        }

        public void toggle() {
            checked = !checked;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            trackPaint.setColor(checked ? Design.TEXT_PRIMARY : Design.SURFACE_CHIP);
            canvas.drawRoundRect(new RectF(0, 0, width, height), height / 2f, height / 2f, trackPaint);
            knobPaint.setColor(checked ? Design.BACKGROUND : Design.TEXT_PRIMARY);
            float radius = height / 2f - Design.dp(getContext(), Dimens.TOGGLE_KNOB_INSET);
            float centerX = checked ? width - height / 2f : height / 2f;
            canvas.drawCircle(centerX, height / 2f, radius, knobPaint);
        }
    }
