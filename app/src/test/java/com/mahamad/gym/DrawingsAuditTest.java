package com.mahamad.gym;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/** Draws every exercise's figure into a numbered grid, for looking at them all. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h892dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DrawingsAuditTest {

    private static final int CELL = 200;
    private static final int COLS = 6;
    private static final int ROWS = 4;

    @Test public void renderEveryDrawing() throws Exception {
        Activity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        DataStore data = new DataStore(activity);
        data.settings().figureMode = Models.Settings.FIGURE_CODE;
        List<Models.Exercise> exercises = data.exercises();
        int perSheet = COLS * ROWS;
        int sheets = (exercises.size() + perSheet - 1) / perSheet;
        File dir = new File("/downloads/shots");
        dir.mkdirs();
        for (int sheet = 0; sheet < sheets; sheet++) {
            Bitmap bitmap = Bitmap.createBitmap(COLS * CELL, ROWS * CELL, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(Color.rgb(0x0E, 0x11, 0x16));
            Paint paint = new Paint();
            paint.setColor(Color.WHITE);
            paint.setTextSize(26f);
            paint.setAntiAlias(true);
            StringBuilder order = new StringBuilder();
            for (int cell = 0; cell < perSheet; cell++) {
                int index = sheet * perSheet + cell;
                if (index >= exercises.size()) break;
                Models.Exercise exercise = exercises.get(index);
                int left = (cell % COLS) * CELL;
                int top = (cell / COLS) * CELL;
                canvas.drawRect(left, top, left + CELL, top + CELL, card());
                ExerciseFigure figure = Figures.forExercise(data, exercise, CELL - 40);
                if (figure != null) {
                    figure.drawFrame(canvas, figure.frameCount() / 2,
                            new Rect(left + 20, top + 20, left + CELL - 20, top + CELL - 20));
                }
                canvas.drawText(String.valueOf(index), left + 8, top + 30, paint);
                order.append(index).append('=').append(exercise.id).append(' ');
            }
            File out = new File(dir, "audit-sheet-" + (sheet + 1) + ".png");
            FileOutputStream stream = new FileOutputStream(out);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();
            System.out.println("AUDIT sheet " + (sheet + 1) + ": " + order);
        }
    }

    private static Paint card() {
        Paint paint = new Paint();
        paint.setColor(Design.SURFACE_CARD);
        return paint;
    }
}
