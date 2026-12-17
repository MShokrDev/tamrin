package com.mahamad.gym;

import android.graphics.Bitmap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Decodes every bundled gif and writes frames out for a pixel check against PIL. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h892dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GifAnimationTest {

    private static final File OUT = new File("/downloads/gifcheck");

    private List<String> gifNames() throws Exception {
        List<String> names = new ArrayList<>();
        String[] children = org.robolectric.RuntimeEnvironment.getApplication()
                .getAssets().list("data/images");
        assertNotNull(children);
        for (String child : children) {
            if (child.endsWith(".gif")) names.add(child);
        }
        return names;
    }

    private byte[] bytes(String name) throws Exception {
        InputStream in = org.robolectric.RuntimeEnvironment.getApplication()
                .getAssets().open("data/images/" + name);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        int read;
        while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
        in.close();
        return out.toByteArray();
    }

    @Test public void everyGifDecodesIntoAnimatedFrames() throws Exception {
        List<String> names = gifNames();
        assertEquals("gifs in the pack", 60, names.size());
        int animated = 0;
        for (String name : names) {
            GifAnimation animation = GifAnimation.decode(bytes(name));
            assertNotNull("could not decode " + name, animation);
            assertEquals(name + " size", 360, animation.frames[0].getWidth());
            assertEquals(name + " height", 360, animation.frames[0].getHeight());
            if (animation.isAnimated()) animated++;
        }
        assertEquals("every gif must be animated", names.size(), animated);
    }

    @Test public void framesCarryTheirOwnDelayAndDifferFromEachOther() throws Exception {
        GifAnimation animation = GifAnimation.decode(bytes("machine-chest-press.gif"));
        assertNotNull(animation);
        assertEquals(3, animation.frames.length);
        for (int duration : animation.frameDurationsMs) {
            assertEquals("frame delay from the file", 200, duration);
        }
        int differing = 0;
        for (int frame = 1; frame < animation.frames.length; frame++) {
            if (!samePixels(animation.frames[0], animation.frames[frame])) differing++;
        }
        assertTrue("frames should not all be identical", differing > 0);
    }

    @Test public void writesFramesForPixelComparison() throws Exception {
        OUT.mkdirs();
        for (String name : new String[]{"machine-chest-press.gif", "lat-pulldown.gif",
                "plank.gif", "assisted-pull-up.gif"}) {
            GifAnimation animation = GifAnimation.decode(bytes(name));
            assertNotNull(name, animation);
            for (int frame = 0; frame < animation.frames.length; frame++) {
                File target = new File(OUT, name.replace(".gif", "") + "-" + frame + ".png");
                FileOutputStream out = new FileOutputStream(target);
                animation.frames[frame].compress(Bitmap.CompressFormat.PNG, 100, out);
                out.close();
            }
        }
    }

    private static boolean samePixels(Bitmap first, Bitmap second) {
        int width = first.getWidth();
        int height = first.getHeight();
        int[] a = new int[width * height];
        int[] b = new int[width * height];
        first.getPixels(a, 0, width, 0, 0, width, height);
        second.getPixels(b, 0, width, 0, 0, width, height);
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }
}
