package com.mahamad.gym;

import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * A small GIF reader, so exercise gifs animate on every device and in tests.
 *
 * <p>The platform gives us either a still frame or an opaque animated drawable,
 * and the exercise art needs its background keyed out, so the frames are read
 * here. The data contract stays "img points at a gif".</p>
 */
final class GifAnimation {

    /** Longest a single frame may be shown, in case a file carries a silly delay. */
    private static final int MAX_FRAME_MS = 1000;
    /** Browsers use 100ms for a zero delay; gifs in the wild rely on that. */
    private static final int ZERO_DELAY_MS = 100;
    private static final int MAX_COLOURS = 256;
    private static final int MAX_CODE = 4096;
    private static final int MAX_CODE_BITS = 12;
    private static final int BYTE_MASK = 0xFF;
    private static final int TRAILER = 0x3B;
    private static final int EXTENSION = 0x21;
    private static final int IMAGE_DESCRIPTOR = 0x2C;
    private static final int GRAPHIC_CONTROL_LABEL = 0xF9;
    private static final int DISPOSAL_RESTORE_BACKGROUND = 2;
    private static final int DISPOSAL_RESTORE_PREVIOUS = 3;
    private static final int FLAG_LOCAL_COLOUR_TABLE = 0x80;
    private static final int FLAG_INTERLACE = 0x40;
    private static final int FLAG_TRANSPARENT = 0x01;
    private static final int DISPOSAL_SHIFT = 2;
    private static final int DISPOSAL_MASK = 0x07;
    private static final int COLOUR_TABLE_MASK = 0x07;

    final Bitmap[] frames;
    final int[] frameDurationsMs;

    private GifAnimation(Bitmap[] frames, int[] frameDurationsMs) {
        this.frames = frames;
        this.frameDurationsMs = frameDurationsMs;
    }

    boolean isAnimated() {
        return frames != null && frames.length > 1;
    }

    /** Frames in order, or null when the bytes are not a readable gif. */
    static GifAnimation decode(byte[] data) {
        if (data == null || data.length < 13) return null;
        try {
            return new Decoder(data).decode();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static final class Decoder {
        private final byte[] data;
        private int position;

        private int screenWidth;
        private int screenHeight;
        private int[] globalColours;
        private int backgroundColour;

        Decoder(byte[] data) {
            this.data = data;
        }

        GifAnimation decode() {
            if (!readHeader()) return null;

            int[] canvas = new int[screenWidth * screenHeight];
            java.util.Arrays.fill(canvas, backgroundColour);

            List<Bitmap> frames = new ArrayList<>();
            List<Integer> durations = new ArrayList<>();
            int[] previousFrame = null;
            int previousDisposal = 0;
            int[] previousRect = null;
            int delayMs = ZERO_DELAY_MS;
            int transparentIndex = -1;

            while (position < data.length) {
                int block = nextByteOrEnd();
                if (block < 0 || block == TRAILER) break;

                if (block == EXTENSION) {
                    int label = nextByteOrEnd();
                    if (label == GRAPHIC_CONTROL_LABEL) {
                        int[] control = readGraphicControl();
                        delayMs = control[0];
                        transparentIndex = control[1];
                    } else {
                        skipSubBlocks();
                    }
                    continue;
                }
                if (block != IMAGE_DESCRIPTOR) break;

                int[] descriptor = readImageDescriptor();
                int[] localColours = readColourTableIfPresent(descriptor[4]);
                int[] colours = localColours != null ? localColours : globalColours;
                if (colours == null) return null;

                if (previousDisposal == DISPOSAL_RESTORE_BACKGROUND && previousRect != null) {
                    fillRect(canvas, previousRect, backgroundColour);
                } else if (previousDisposal == DISPOSAL_RESTORE_PREVIOUS && previousFrame != null) {
                    System.arraycopy(previousFrame, 0, canvas, 0, canvas.length);
                }

                drawFrame(canvas, descriptor, colours, transparentIndex);
                previousFrame = canvas.clone();
                previousDisposal = descriptor[5];
                previousRect = descriptor;
                transparentIndex = -1;

                frames.add(toBitmap(canvas));
                durations.add(delayMs);
            }

            if (frames.isEmpty()) return null;
            int[] durationsArray = new int[durations.size()];
            for (int i = 0; i < durationsArray.length; i++) durationsArray[i] = durations.get(i);
            return new GifAnimation(frames.toArray(new Bitmap[0]), durationsArray);
        }

        private boolean readHeader() {
            StringBuilder signature = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                int value = nextByteOrEnd();
                if (value < 0) return false;
                signature.append((char) value);
            }
            if (!signature.toString().startsWith("GIF")) return false;
            screenWidth = nextShort();
            screenHeight = nextShort();
            if (screenWidth <= 0 || screenHeight <= 0) return false;
            int packed = nextByteOrEnd();
            int backgroundIndex = nextByteOrEnd();
            nextByteOrEnd(); // pixel aspect ratio, unused
            if ((packed & FLAG_LOCAL_COLOUR_TABLE) != 0) {
                globalColours = readColourTable(2 << (packed & COLOUR_TABLE_MASK));
                backgroundColour = backgroundIndex >= 0 && backgroundIndex < globalColours.length
                        ? globalColours[backgroundIndex] : 0;
            }
            return true;
        }

        /** delay in ms, transparent colour index (-1 when the frame is opaque). */
        private int[] readGraphicControl() {
            int size = nextByteOrEnd();
            int packed = nextByteOrEnd();
            int delay = nextShort() * 10;
            int transparentIndex = nextByteOrEnd();
            for (int i = 4; i < size; i++) nextByteOrEnd();
            skipSubBlocks();
            int duration = delay <= 0 ? ZERO_DELAY_MS : Math.min(delay, MAX_FRAME_MS);
            int transparent = (packed & FLAG_TRANSPARENT) != 0 ? transparentIndex : -1;
            return new int[]{duration, transparent};
        }

        /** left, top, width, height, packed flags, disposal method. */
        private int[] readImageDescriptor() {
            int left = nextShort();
            int top = nextShort();
            int width = nextShort();
            int height = nextShort();
            int packed = nextByteOrEnd();
            int disposal = (packed >> DISPOSAL_SHIFT) & DISPOSAL_MASK;
            return new int[]{left, top, width, height, packed, disposal};
        }

        private int[] readColourTableIfPresent(int packed) {
            if ((packed & FLAG_LOCAL_COLOUR_TABLE) == 0) return null;
            return readColourTable(2 << (packed & COLOUR_TABLE_MASK));
        }

        private int[] readColourTable(int colourCount) {
            int count = Math.min(colourCount, MAX_COLOURS);
            int[] colours = new int[count];
            for (int i = 0; i < count; i++) {
                int red = nextByteOrEnd();
                int green = nextByteOrEnd();
                int blue = nextByteOrEnd();
                colours[i] = 0xFF000000 | (red << 16) | (green << 8) | blue;
            }
            return colours;
        }

        private void drawFrame(int[] canvas, int[] descriptor, int[] colours, int transparentIndex) {
            int left = descriptor[0];
            int top = descriptor[1];
            int width = descriptor[2];
            int height = descriptor[3];
            boolean interlaced = (descriptor[4] & FLAG_INTERLACE) != 0;

            int minCodeSize = nextByteOrEnd();
            byte[] indices = decodePixels(readSubBlockData(), minCodeSize, width * height);
            if (indices == null) throw new IllegalStateException("bad pixel data");

            int[] rowOrder = interlaced ? interlacedRowOrder(height) : null;
            for (int row = 0; row < height; row++) {
                int canvasY = top + (rowOrder == null ? row : rowOrder[row]);
                if (canvasY < 0 || canvasY >= screenHeight) continue;
                int sourceStart = row * width;
                int canvasStart = canvasY * screenWidth + left;
                for (int column = 0; column < width; column++) {
                    int canvasX = left + column;
                    if (canvasX < 0 || canvasX >= screenWidth) continue;
                    int colourIndex = indices[sourceStart + column] & BYTE_MASK;
                    if (colourIndex == transparentIndex || colourIndex >= colours.length) continue;
                    canvas[canvasStart + column] = colours[colourIndex];
                }
            }
        }

        /** Image data is stored as length-prefixed sub-blocks; join them first. */
        private byte[] readSubBlockData() {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while (true) {
                int size = nextByteOrEnd();
                if (size <= 0) break;
                for (int i = 0; i < size; i++) {
                    int value = nextByteOrEnd();
                    if (value < 0) break;
                    out.write(value);
                }
            }
            return out.toByteArray();
        }

        /** Standard GIF LZW: codes grow as the dictionary fills, clear code resets it. */
        private byte[] decodePixels(byte[] compressed, int minCodeSize, int pixelCount) {
            if (minCodeSize <= 0 || minCodeSize > 8) return null;
            byte[] indices = new byte[pixelCount];
            int written = 0;

            int clearCode = 1 << minCodeSize;
            int endCode = clearCode + 1;
            int codeSize = minCodeSize + 1;
            int nextCode = endCode + 1;

            int[] prefix = new int[MAX_CODE];
            byte[] suffix = new byte[MAX_CODE];
            byte[] stack = new byte[MAX_CODE + 1];
            for (int i = 0; i < clearCode; i++) {
                prefix[i] = -1;
                suffix[i] = (byte) i;
            }

            int bitBuffer = 0;
            int bitCount = 0;
            int readPosition = 0;
            int previousCode = -1;
            byte firstByte = 0;

            while (written < pixelCount) {
                while (bitCount < codeSize) {
                    if (readPosition >= compressed.length) return indices;
                    bitBuffer |= (compressed[readPosition++] & BYTE_MASK) << bitCount;
                    bitCount += 8;
                }
                int code = bitBuffer & ((1 << codeSize) - 1);
                bitBuffer >>>= codeSize;
                bitCount -= codeSize;

                if (code == clearCode) {
                    codeSize = minCodeSize + 1;
                    nextCode = endCode + 1;
                    previousCode = -1;
                    continue;
                }
                if (code == endCode) break;

                int stackSize = 0;
                int current;
                if (code < nextCode) {
                    current = code;
                } else if (code == nextCode && previousCode >= 0) {
                    current = previousCode;
                    stack[stackSize++] = firstByte;
                } else {
                    return null;
                }

                while (current >= 0 && stackSize <= MAX_CODE) {
                    stack[stackSize++] = suffix[current];
                    current = prefix[current];
                }
                if (stackSize == 0) return null;
                firstByte = stack[stackSize - 1];

                for (int i = stackSize - 1; i >= 0 && written < pixelCount; i--) {
                    indices[written++] = stack[i];
                }

                if (previousCode >= 0 && nextCode < MAX_CODE) {
                    prefix[nextCode] = previousCode;
                    suffix[nextCode] = firstByte;
                    nextCode++;
                    if (nextCode == (1 << codeSize) && codeSize < MAX_CODE_BITS) codeSize++;
                }
                previousCode = code;
            }
            return indices;
        }

        private int[] interlacedRowOrder(int height) {
            int[] order = new int[height];
            int index = 0;
            int[] starts = {0, 4, 2, 1};
            int[] steps = {8, 8, 4, 2};
            for (int pass = 0; pass < starts.length; pass++) {
                for (int row = starts[pass]; row < height; row += steps[pass]) {
                    order[index++] = row;
                }
            }
            return order;
        }

        private void skipSubBlocks() {
            while (true) {
                int size = nextByteOrEnd();
                if (size <= 0) return;
                position = Math.min(position + size, data.length);
            }
        }

        private int nextShort() {
            int low = nextByteOrEnd();
            int high = nextByteOrEnd();
            if (low < 0 || high < 0) throw new IllegalStateException("truncated gif");
            return (high << 8) | low;
        }

        private int nextByteOrEnd() {
            if (position >= data.length) return -1;
            return data[position++] & BYTE_MASK;
        }

        private void fillRect(int[] canvas, int[] rect, int colour) {
            int right = Math.min(rect[0] + rect[2], screenWidth);
            int bottom = Math.min(rect[1] + rect[3], screenHeight);
            for (int y = Math.max(rect[1], 0); y < bottom; y++) {
                int rowStart = y * screenWidth;
                for (int x = Math.max(rect[0], 0); x < right; x++) {
                    canvas[rowStart + x] = colour;
                }
            }
        }

        private Bitmap toBitmap(int[] canvas) {
            Bitmap bitmap = Bitmap.createBitmap(screenWidth, screenHeight, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(canvas, 0, screenWidth, 0, 0, screenWidth, screenHeight);
            return bitmap;
        }
    }
}
