package px.android;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import px.audio.AudioOut;

/** Sortie son d'Android. Application en arrière-plan : tout est suspendu, et les écritures attendent. */
final class TrackOut implements AudioOut {

    private static final Set<TrackOut> OPEN = ConcurrentHashMap.newKeySet();
    private static volatile boolean paused;

    private final AudioTrack track;
    private final int capacity, rate;
    private long written;                 // en trames stéréo
    private volatile boolean closed;

    TrackOut(float rate, int bufferBytes) {
        this.rate = Math.round(rate);
        int min = AudioTrack.getMinBufferSize(this.rate, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT);
        track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(this.rate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(Math.max(min, bufferBytes))
                .build();
        capacity = track.getBufferSizeInFrames();
        OPEN.add(this);
        if (!paused) track.play();
    }

    static void pauseAll(boolean on) {
        paused = on;
        for (TrackOut t : OPEN) t.suspend(on);
    }

    private synchronized void suspend(boolean on) {
        if (closed) return;
        if (on) track.pause(); else track.play();
    }

    private synchronized int queued() {
        if (closed) return 0;
        // la position d'Android est un entier 32 bits non signé
        return (int) ((written - (track.getPlaybackHeadPosition() & 0xffffffffL)) & 0xffffffffL);
    }

    @Override
    public int available() {
        return Math.max(0, capacity - queued()) * 4;
    }

    @Override
    public void write(byte[] pcm, int offset, int length) {
        // file vide en cours de route : un peu de silence d'avance évite de la revider à chaque trame
        if (written > 0 && queued() == 0) push(new byte[rate / 25 * 4], 0, rate / 25 * 4);
        push(pcm, offset, length);
    }

    private void push(byte[] pcm, int offset, int length) {
        while (length > 0 && !closed) {
            int n = 0;
            synchronized (this) {
                if (!closed && !paused) n = track.write(pcm, offset, length, AudioTrack.WRITE_NON_BLOCKING);
                if (n > 0) written += n / 4;
            }
            if (n < 0) throw new IllegalStateException("AudioTrack.write : " + n);
            offset += n;
            length -= n;
            if (length > 0 && !sleep(paused ? 20 : 4)) return;
        }
    }

    @Override
    public void drain() {
        for (int waited = 0; !closed && queued() > 0 && waited < 1000; ) {
            if (!sleep(5)) return;
            if (!paused) waited += 5;
        }
    }

    @Override
    public synchronized void close() {
        if (closed) return;
        closed = true;
        OPEN.remove(this);
        track.pause();
        track.flush();
        track.release();
    }

    private static boolean sleep(int millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
