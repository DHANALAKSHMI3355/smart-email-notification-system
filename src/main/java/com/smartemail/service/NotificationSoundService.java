package com.smartemail.service;

import javax.sound.sampled.*;
import java.awt.Toolkit;
import com.smartemail.utility.AppLogger;

public class NotificationSoundService {

    public static void playNotificationSound() {
        new Thread(() -> {
            try {
                // Synthesize pleasant double-chime notification sound
                byte[] buf = new byte[1];
                AudioFormat af = new AudioFormat(44100f, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();

                // Tone 1 (High chime)
                playTone(sdl, 880, 150); // A5 note
                Thread.sleep(50);
                // Tone 2 (Higher chime)
                playTone(sdl, 1174, 250); // D6 note

                sdl.drain();
                sdl.stop();
                sdl.close();
            } catch (Exception e) {
                AppLogger.warn("Audio synthesis error, using system beep fallback: " + e.getMessage());
                Toolkit.getDefaultToolkit().beep();
            }
        }).start();
    }

    private static void playTone(SourceDataLine sdl, int hz, int msecs) {
        byte[] buf = new byte[msecs * 44100 / 1000];
        for (int i = 0; i < buf.length; i++) {
            double angle = i / (44100f / hz) * 2.0 * Math.PI;
            buf[i] = (byte) (Math.sin(angle) * 100);
        }
        sdl.write(buf, 0, buf.length);
    }
}
