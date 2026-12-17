package com.mahamad.gym;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/**
 * The sound the set ring makes: a short tonal pop on every set, a step higher each time,
 * and a longer one when the last set of the exercise is reached. The tones are worked out
 * here rather than shipped as files, so the app carries no audio asset and owes nobody a
 * licence for one.
 *
 * <p>The stream is sonification, not media and not a notification: the phone's silent mode
 * mutes it, the media volume cannot blast it, and it never touches the notification
 * channel — his app has notifications switched off and the count must still be heard when
 * he wants it.</p>
 */
final class RingSound {

    /** The first set's pitch, and how far each set after it rises. */
    private static final float BASE_HZ = 520f;
    private static final float STEP_HZ = 70f;
    private static final float MAX_HZ = 1200f;
    /** A short pop: long enough to be a note, short enough not to sit on the next tap. */
    private static final int SET_MS = 80;
    /** The last set rings longer, so it is heard as the end and not another step. */
    private static final int LAST_MS = 170;
    /** How far the last set's tone sits above the step it would have had. */
    private static final float LAST_EXTRA_HZ = 180f;
    private static final int SAMPLE_RATE = 22050;
    private static final float AMPLITUDE = 0.35f;
    /** The attack and the decay, as a share of the whole tone: no click, no tail. */
    private static final float ATTACK_SHARE = 0.12f;
    private static final float DECAY_SHARE = 0.55f;
    private static final int BITS_PER_SAMPLE = 16;

    /** How many tones have been asked for, for the tests to read. */
    static int playsForTest;
    /** The pitch of the last tone asked for, for the tests to read. */
    static float lastHzForTest;
    /** True when the last tone asked for was the last set's. */
    static boolean lastWasFinalForTest;

    private RingSound() {}

    /**
     * Plays the tone for a set. {@code setsDone} is the count after this set, so the first
     * set is the lowest note; {@code lastOfExercise} makes it the longer, higher one.
     */
    static void play(Context context, int setsDone, boolean lastOfExercise) {
        if (context == null) return;
        float hz = Math.min(MAX_HZ, BASE_HZ + STEP_HZ * Math.max(0, setsDone - 1)
                + (lastOfExercise ? LAST_EXTRA_HZ : 0f));
        playsForTest++;
        lastHzForTest = hz;
        lastWasFinalForTest = lastOfExercise;
        final short[] samples = tone(hz, lastOfExercise ? LAST_MS : SET_MS);
        // The write is a few kilobytes, but it still does not belong on the frame that
        // draws the ring: a slow audio device must not stall the screen.
        new Thread(new Runnable() {
            @Override public void run() {
                write(samples);
            }
        }, "ring-sound").start();
    }

    /** One tone: a sine with a fast attack and a decay to silence, so it ends clean. */
    static short[] tone(float hz, int durationMs) {
        int count = Math.max(1, SAMPLE_RATE * durationMs / 1000);
        short[] samples = new short[count];
        int attack = Math.max(1, Math.round(count * ATTACK_SHARE));
        int decayStart = Math.round(count * (1f - DECAY_SHARE));
        for (int i = 0; i < count; i++) {
            double wave = Math.sin(2 * Math.PI * hz * i / SAMPLE_RATE);
            float envelope;
            if (i < attack) {
                envelope = i / (float) attack;
            } else if (i >= decayStart) {
                envelope = 1f - (i - decayStart) / (float) Math.max(1, count - decayStart);
            } else {
                envelope = 1f;
            }
            samples[i] = (short) (wave * envelope * AMPLITUDE * Short.MAX_VALUE);
        }
        return samples;
    }

    /** Writes the samples to a track of its own, then lets it finish and releases it. */
    private static void write(short[] samples) {
        AudioTrack track = null;
        try {
            int bytes = samples.length * 2;
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(Math.max(bytes, AudioTrack.getMinBufferSize(SAMPLE_RATE,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            track.write(samples, 0, samples.length);
            track.play();
            // Let the tone finish before the track goes away, or it is cut mid-note.
            Thread.sleep(samples.length * 1000L / SAMPLE_RATE + 40L);
        } catch (RuntimeException e) {
            android.util.Log.w("RingSound", "could not play the tone", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (track != null) {
                try {
                    track.release();
                } catch (RuntimeException ignored) {
                    // A released track is the state we wanted anyway.
                }
            }
        }
    }

    /** Unused constant guard: keeps the bit depth next to the format it describes. */
    static int bitsPerSample() {
        return BITS_PER_SAMPLE;
    }
}
