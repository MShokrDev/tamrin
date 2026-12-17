package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The small set of views every screen is built from: text, headers, list rows,
 * the primary button, stat cards and the drawn widgets (chevron, tab icon,
 * toggle). Screens describe layout; this class owns how things look.
 */
public final class UiKit {

    private UiKit() {}

    // ------------------------------------------------------------------ text

    public static TextView text(Context context, CharSequence content, float sizeSp,
                                int color, android.graphics.Typeface typeface) {
        TextView view = new TextView(context);
        view.setText(content == null ? "" : content);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface(typeface);
        view.setIncludeFontPadding(false);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        view.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        view.setSingleLine(true);
        return view;
    }

    /**
     * Text in a fixed-height box, vertically centred. Font metrics then cannot
     * push the rest of the screen around.
     */
    public static TextView fixedText(Context context, CharSequence content, float sizeSp,
                                     int color, android.graphics.Typeface typeface, float heightDp) {
        TextView view = text(context, content, sizeSp, color, typeface);
        view.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(context, heightDp)));
        return view;
    }

    // -------------------------------------------------------------- structure

    public static LinearLayout.LayoutParams layoutParams(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    public static LinearLayout.LayoutParams layoutParams(int width, int height, float weight) {
        return new LinearLayout.LayoutParams(width, height, weight);
    }

    public static LinearLayout.LayoutParams layoutParamsWithTopMargin(Context context,
                                                                     int width, int height,
                                                                     float topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.topMargin = Design.dp(context, topMarginDp);
        return params;
    }

    public static View divider(Context context) {
        View view = new View(context);
        view.setBackgroundColor(Design.DIVIDER);
        view.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(context, Dimens.DIVIDER_HEIGHT)));
        return view;
    }

    public static View space(Context context, float heightDp) {
        View view = new View(context);
        view.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(context, heightDp)));
        return view;
    }

    /** Label, title and subtitle at the top of every screen. */
    public static LinearLayout header(Context context, CharSequence label, CharSequence title,
                                      CharSequence subtitle) {
        return header(context, label, title, subtitle, null, null);
    }

    /**
     * A header whose label line carries one action on its other side, such as the
     * way into the exercise library. Without an action it is the plain header.
     */
    public static LinearLayout header(Context context, CharSequence label, CharSequence title,
                                      CharSequence subtitle, CharSequence actionLabel,
                                      View.OnClickListener onAction) {
        LinearLayout column = verticalColumn(context);
        if (actionLabel == null || actionLabel.length() == 0) {
            column.addView(text(context, label, Dimens.HEADER_LABEL_SIZE, Design.TEXT_MUTED,
                    Design.REGULAR));
        } else {
            LinearLayout labelRow = horizontalRow(context);
            TextView action = text(context, actionLabel, Dimens.HEADER_LABEL_SIZE,
                    Design.TEXT_PRIMARY, Design.MEDIUM);
            action.setClickable(true);
            action.setFocusable(true);
            action.setOnClickListener(onAction);
            labelRow.addView(text(context, label, Dimens.HEADER_LABEL_SIZE, Design.TEXT_MUTED,
                    Design.REGULAR), layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            labelRow.addView(action);
            column.addView(labelRow);
        }
        if (title != null && title.length() > 0) {
            column.addView(text(context, title, Dimens.HEADER_TITLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD),
                    layoutParamsWithTopMargin(context, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.HEADER_LABEL_TITLE_GAP));
        }
        if (subtitle != null && subtitle.length() > 0) {
            column.addView(text(context, subtitle, Dimens.HEADER_SUBTITLE_SIZE,
                            Design.TEXT_MUTED, Design.REGULAR),
                    layoutParamsWithTopMargin(context, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.HEADER_TITLE_SUBTITLE_GAP));
        }
        return column;
    }

    public static LinearLayout verticalColumn(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return column;
    }

    public static LinearLayout horizontalRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    /** A page: background, right-to-left, with the design's side padding. */
    public static LinearLayout page(Context context, float topPaddingDp) {
        LinearLayout page = verticalColumn(context);
        page.setBackgroundColor(Design.BACKGROUND);
        page.setPadding(Design.dp(context, Dimens.PAGE_PADDING), Design.dp(context, topPaddingDp),
                Design.dp(context, Dimens.PAGE_PADDING), 0);
        page.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return page;
    }

    /** A screen frame: scrolling body plus a footer pinned above the tab bar. */
    public static final class Screen {
        public final LinearLayout root;
        public final LinearLayout body;
        public final LinearLayout footer;

        private Screen(LinearLayout root, LinearLayout body, LinearLayout footer) {
            this.root = root;
            this.body = body;
            this.footer = footer;
        }
    }

    public static Screen scrollingScreen(Context context, float topPaddingDp) {
        LinearLayout root = verticalColumn(context);
        root.setBackgroundColor(Design.BACKGROUND);
        root.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ScrollView scroller = new ScrollView(context);
        scroller.setFillViewport(true);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.setClipToPadding(false);

        LinearLayout body = page(context, topPaddingDp);
        scroller.addView(body, layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroller, layoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout footer = verticalColumn(context);
        footer.setPadding(Design.dp(context, Dimens.PAGE_PADDING), 0,
                Design.dp(context, Dimens.PAGE_PADDING), 0);
        root.addView(footer, layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return new Screen(root, body, footer);
    }

    // ------------------------------------------------------------ backgrounds

    public static GradientDrawable roundedBackground(Context context, float radiusDp, int color) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(Design.dp(context, radiusDp));
        background.setColor(color);
        return background;
    }

    // -------------------------------------------------------------- controls

    /**
     * The page's one action. It is the shared primary button, so it is the same blue
     * with the same press feedback as every other primary in the app.
     */
    public static TextView primaryButton(android.app.Activity activity, CharSequence label) {
        return Buttons.primary(activity, label);
    }

    /** Art tile: the exercise drawing on a rounded card. */
    public static AnimatedArtView artTile(Context context, DataStore data, Models.Exercise exercise,
                                          int sizeDp, float radiusDp, int paddingDp) {
        AnimatedArtView view = new AnimatedArtView(context);
        view.setBackground(roundedBackground(context, radiusDp, Figures.TILE_COLOR));
        int padding = Design.dp(context, paddingDp);
        view.setPadding(padding, padding, padding, padding);
        view.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        view.setLayoutParams(layoutParams(Design.dp(context, sizeDp), Design.dp(context, sizeDp)));
        ExerciseFigure figure = Figures.forExercise(data, exercise,
                Design.dp(context, sizeDp - 2 * paddingDp));
        view.setFigure(figure);
        if (figure == null) {
            // The type he chose has nothing for this exercise: the tile stays empty and
            // says so quietly, instead of borrowing another type's picture.
            view.setContentDescription(context.getString(R.string.figure_missing));
            view.setMarker(context.getString(R.string.figure_missing));
        }
        return view;
    }

    /** Which list a row belongs to. */
    public static final class RowStyle {
        static final RowStyle STANDARD = new RowStyle(Dimens.ROW_HEIGHT, Dimens.ROW_TILE_SIZE,
                Dimens.ROW_TILE_RADIUS);
        static final RowStyle COMPACT = new RowStyle(Dimens.LIBRARY_ROW_HEIGHT,
                Dimens.LIBRARY_TILE_SIZE, Dimens.LIBRARY_TILE_RADIUS);

        final int heightDp;
        final int tileSizeDp;
        final float tileRadiusDp;

        private RowStyle(int heightDp, int tileSizeDp, float tileRadiusDp) {
            this.heightDp = heightDp;
            this.tileSizeDp = tileSizeDp;
            this.tileRadiusDp = tileRadiusDp;
        }
    }

    /** Art tile at the start, title and subtitle, chevron at the end. */
    public static LinearLayout listRow(Context context, DataStore data, Models.Exercise exercise,
                                       CharSequence title, CharSequence subtitle, RowStyle style) {
        return listRow(context, data, exercise, title, subtitle, style, true);
    }

    /** Same row without a chevron, for rows that do not open anything. */
    public static LinearLayout listRow(Context context, DataStore data, Models.Exercise exercise,
                                       CharSequence title, CharSequence subtitle, RowStyle style,
                                       boolean withChevron) {
        LinearLayout row = horizontalRow(context);
        row.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(context, style.heightDp)));
        row.addView(artTile(context, data, exercise, style.tileSizeDp, style.tileRadiusDp,
                Dimens.ROW_TILE_PADDING));

        LinearLayout textColumn = verticalColumn(context);
        textColumn.setGravity(Gravity.CENTER_VERTICAL);
        textColumn.setPadding(0, Design.dp(context, Dimens.ROW_TEXT_TOP_PADDING), 0, 0);
        textColumn.addView(fixedText(context, title, Dimens.ROW_TITLE_SIZE, Design.TEXT_PRIMARY,
                Design.BOLD, Dimens.ROW_TITLE_BOX));
        textColumn.addView(fixedText(context, subtitle, Dimens.ROW_SUBTITLE_SIZE, Design.TEXT_MUTED,
                        Design.REGULAR, Dimens.ROW_SUBTITLE_BOX),
                layoutParamsWithTopMargin(context, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(context, Dimens.ROW_SUBTITLE_BOX), Dimens.ROW_TITLE_SUBTITLE_GAP));
        LinearLayout.LayoutParams columnParams =
                layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        columnParams.setMarginStart(Design.dp(context, Dimens.ROW_TEXT_INSET));
        row.addView(textColumn, columnParams);

        if (withChevron) {
            row.addView(new ChevronView(context), chevronParams(context));
        }
        return row;
    }

    private static LinearLayout.LayoutParams chevronParams(Context context) {
        LinearLayout.LayoutParams params = layoutParams(Design.dp(context, Dimens.ROW_CHEVRON_SIZE),
                Design.dp(context, Dimens.ROW_CHEVRON_SIZE));
        params.setMarginStart(Design.dp(context, Dimens.ROW_CHEVRON_GAP));
        return params;
    }

    /** One cell of a stat card. */
    public static final class Stat {
        final CharSequence value;
        final CharSequence label;

        public Stat(CharSequence value, CharSequence label) {
            this.value = value;
            this.label = label;
        }
    }

    public static LinearLayout statCard(Context context, Stat[] stats, int heightDp) {
        LinearLayout card = horizontalRow(context);
        card.setBackground(roundedBackground(context, Dimens.STAT_CARD_RADIUS, Design.SURFACE_STAT));
        card.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(context, heightDp)));

        for (int i = 0; i < stats.length; i++) {
            if (i > 0) {
                View separator = new View(context);
                separator.setBackgroundColor(Design.SURFACE_CARD);
                card.addView(separator, layoutParams(Design.dp(context, Dimens.DIVIDER_HEIGHT),
                        Design.dp(context, heightDp * Dimens.STAT_SEPARATOR_HEIGHT_RATIO)));
            }
            LinearLayout cell = verticalColumn(context);
            cell.setGravity(Gravity.CENTER);
            TextView value = text(context, stats[i].value, Dimens.STAT_VALUE_SIZE,
                    Design.TEXT_PRIMARY, Design.BOLD);
            value.setGravity(Gravity.CENTER);
            TextView label = text(context, stats[i].label, Dimens.STAT_LABEL_SIZE,
                    Design.TEXT_MUTED, Design.REGULAR);
            label.setGravity(Gravity.CENTER);
            cell.addView(value, layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Design.dp(context, Dimens.STAT_VALUE_BOX)));
            cell.addView(label, layoutParamsWithTopMargin(context, ViewGroup.LayoutParams.MATCH_PARENT,
                    Design.dp(context, Dimens.STAT_LABEL_BOX), Dimens.STAT_VALUE_LABEL_GAP));
            card.addView(cell, layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return card;
    }

    /** Label at the start of a settings row, value at the end, chevron when it opens something. */
    public static LinearLayout valueRow(Context context, CharSequence label, CharSequence value) {
        return valueRow(context, label, value, true);
    }

    public static LinearLayout valueRow(Context context, CharSequence label, CharSequence value,
                                        boolean withChevron) {
        return valueRow(context, label, null, value, withChevron);
    }

    /**
     * The same row, with one muted line under the title that says what the row does. The
     * note never wraps: a second line would turn the page into a wall of text, so it is
     * cut with an ellipsis instead, and the row keeps its height by tightening its own
     * padding rather than by shrinking either line.
     */
    public static LinearLayout valueRow(Context context, CharSequence label, CharSequence note,
                                        CharSequence value, boolean withChevron) {
        LinearLayout row = horizontalRow(context);
        row.setLayoutParams(layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(context, Dimens.SETTINGS_ROW_HEIGHT)));

        TextView title = text(context, label, Dimens.SETTINGS_LABEL_SIZE, Design.TEXT_PRIMARY,
                Design.BOLD);
        if (note == null) {
            row.addView(title, layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            LinearLayout titles = new LinearLayout(context);
            titles.setOrientation(LinearLayout.VERTICAL);
            titles.addView(title, layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView noteView = text(context, note, Dimens.SETTINGS_NOTE_SIZE, Design.TEXT_MUTED,
                    Design.REGULAR);
            noteView.setMaxLines(1);
            noteView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams noteParams = layoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noteParams.topMargin = Design.dp(context, Dimens.SETTINGS_NOTE_GAP);
            titles.addView(noteView, noteParams);
            row.addView(titles, layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        TextView valueView = text(context, value, Dimens.SETTINGS_VALUE_SIZE, Design.TEXT_MUTED,
                Design.REGULAR);
        valueView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams valueParams =
                layoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valueParams.setMarginStart(Design.dp(context, Dimens.ROW_CHEVRON_GAP));
        row.addView(valueView, valueParams);

        if (withChevron) {
            row.addView(new ChevronView(context), chevronParams(context));
        }
        return row;
    }

    // ---------------------------------------------------------------- widgets

    /** Left-pointing chevron, drawn rather than shipped as an asset. */
    public static final class ChevronView extends View {
        public ChevronView(Context context) {
            super(context);
        }

        @Override protected void onDraw(Canvas canvas) {
            Icons.chevronLeft(canvas, getWidth() / 2f, getHeight() / 2f, getHeight() * 0.32f,
                    Dimens.CHEVRON_STROKE, Design.CHEVRON, getContext());
        }
    }

    /** Icon of one bottom-navigation tab. */
    public static final class TabIconView extends View {
        private final int iconKind;
        private final Paint paint;

        public TabIconView(Context context, int iconKind, int color) {
            super(context);
            this.iconKind = iconKind;
            this.paint = Icons.strokePaint(context, Dimens.ICON_STROKE, color);
        }

        public void setColor(int color) {
            paint.setColor(color);
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            RectF bounds = new RectF(0, 0, getWidth(), getHeight());
            float inset = getWidth() * 0.06f;
            bounds.inset(inset, inset);
            switch (iconKind) {
                case Navigation.TAB_PLANS: Icons.calendar(canvas, bounds, paint); break;
                case Navigation.TAB_HOME: Icons.dumbbell(canvas, bounds, paint); break;
                default: Icons.sliders(canvas, bounds, paint); break;
            }
        }
    }

}
