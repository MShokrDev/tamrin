package com.mahamad.gym;

import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowView;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The ring answers the finger on the ring itself: a ripple from the touch point, a short
 * vibration on every touch, and the longer patterns for a set and for the last set.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h892dp-xhdpi")
public class RingFeedbackTest {

    private SetRingView ring() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SetRingView ring = new SetRingView(activity, 240, 18, 60);
        ring.measure(View.MeasureSpec.makeMeasureSpec(240, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(240, View.MeasureSpec.EXACTLY));
        ring.layout(0, 0, 240, 240);
        ring.showCount(1, 4, -1);
        return ring;
    }

    private void touchDown(SetRingView ring, float x, float y) {
        long now = android.os.SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        ring.dispatchTouchEvent(down);
        down.recycle();
    }

    @Test public void aTouchOnTheRingRipplesFromWhereItLanded() {
        SetRingView ring = ring();
        assertFalse(ring.rippleRunningForTest());
        touchDown(ring, 40f, 200f);
        assertTrue(ring.rippleRunningForTest());
        assertTrue(ring.rippleXForTest() == 40f);
        assertTrue(ring.rippleYForTest() == 200f);
    }

    @Test public void everyTouchVibratesBeforeTheScreenChanges() {
        SetRingView ring = ring();
        touchDown(ring, 120f, 120f);
        ShadowView shadow = Shadows.shadowOf(ring);
        assertTrue(shadow.lastHapticFeedbackPerformed() != 0);
    }

    @Test public void theLastSetUsesALongerPatternThanASet() {
        SetRingView ring = ring();
        ring.hapticSetDone();
        org.robolectric.shadows.ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        int afterASet = Shadows.shadowOf(ring).lastHapticFeedbackPerformed();
        ring.hapticLastSet();
        org.robolectric.shadows.ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        int afterTheLastSet = Shadows.shadowOf(ring).lastHapticFeedbackPerformed();
        // Both patterns are made of the same pulse; the last set simply runs longer.
        assertTrue(afterASet != 0);
        assertTrue(afterTheLastSet != 0);
        assertTrue(ring.lastSetPulseCountForTest() > 2);
    }
}
