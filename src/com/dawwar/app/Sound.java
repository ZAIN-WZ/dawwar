package com.dawwar.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class Sound {
    private final SoundPool pool;
    private final int tickId;
    private final int winId;
    public boolean enabled = true;
    public float volume = 1f;

    public Sound(Context c) {
        pool = new SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        tickId = pool.load(c, R.raw.tick, 1);
        winId = pool.load(c, R.raw.win, 1);
    }

    public void tick() {
        if (!enabled) return;
        pool.play(tickId, volume * 0.55f, volume * 0.55f, 1, 0, 1f);
    }

    public void win() {
        if (!enabled) return;
        pool.play(winId, volume, volume, 1, 0, 1f);
    }

    public void release() {
        pool.release();
    }
}
