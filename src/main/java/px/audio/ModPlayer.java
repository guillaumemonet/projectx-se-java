package px.audio;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * ProTracker 2.x compatible MOD replayer (4 channels) with a small Paula emulation.
 * <p>
 * The replay routine follows the structure of the original PT2.3 replayer (intMusic / playVoice /
 * checkEffects / checkMoreEffects) including its well known quirks (sample offset accumulation,
 * tremolo ramp using the vibrato position, fine slides re-applied during pattern delay, instrument
 * swap on loop boundary, arpeggio period lookup).
 * <p>
 * Output: 44100 Hz, 16-bit, stereo, PAL timing. Paula channel panning L R R L with a mild crossfeed.
 */
public final class ModPlayer implements AutoCloseable {

    // ------------------------------------------------------------------ constants

    static final int SAMPLE_RATE = 44100;
    static final double PAULA_CLOCK = 3546895.0; // PAL
    /** fraction of the opposite side mixed into each output side */
    static final double CROSSFEED = 0.25;
    private static final int BLOCK_FRAMES = 1024;

    private static final int[] VIBRATO_TABLE = {
        0, 24, 49, 74, 97, 120, 141, 161, 180, 197, 212, 224, 235, 244, 250, 253,
        255, 253, 250, 244, 235, 224, 212, 197, 180, 161, 141, 120, 97, 74, 49, 24
    };

    /** PT period table: 16 finetunes x 37 (36 periods + 0), plus padding for arpeggio overflow. */
    private static final int[] PERIODS;

    static {
        int[][] t = {
            {856, 808, 762, 720, 678, 640, 604, 570, 538, 508, 480, 453, 428, 404, 381, 360, 339, 320, 302, 285, 269, 254, 240, 226, 214, 202, 190, 180, 170, 160, 151, 143, 135, 127, 120, 113},
            {850, 802, 757, 715, 674, 637, 601, 567, 535, 505, 477, 450, 425, 401, 379, 357, 337, 318, 300, 284, 268, 253, 239, 225, 213, 201, 189, 179, 169, 159, 150, 142, 134, 126, 119, 113},
            {844, 796, 752, 709, 670, 632, 597, 563, 532, 502, 474, 447, 422, 398, 376, 355, 335, 316, 298, 282, 266, 251, 237, 224, 211, 199, 188, 177, 167, 158, 149, 141, 133, 125, 118, 112},
            {838, 791, 746, 704, 665, 628, 592, 559, 528, 498, 470, 444, 419, 395, 373, 352, 332, 314, 296, 280, 264, 249, 235, 222, 209, 198, 187, 176, 166, 157, 148, 140, 132, 125, 118, 111},
            {832, 785, 741, 699, 660, 623, 588, 555, 524, 495, 467, 441, 416, 392, 370, 350, 330, 312, 294, 278, 262, 247, 233, 220, 208, 196, 185, 175, 165, 156, 147, 139, 131, 124, 117, 110},
            {826, 779, 736, 694, 655, 619, 584, 551, 520, 491, 463, 437, 413, 390, 368, 347, 328, 309, 292, 276, 260, 245, 232, 219, 206, 195, 184, 174, 164, 155, 146, 138, 130, 123, 116, 109},
            {820, 774, 730, 689, 651, 614, 580, 547, 516, 487, 460, 434, 410, 387, 365, 345, 325, 307, 290, 274, 258, 244, 230, 217, 205, 193, 183, 172, 163, 154, 145, 137, 129, 122, 115, 109},
            {814, 768, 725, 684, 646, 610, 575, 543, 513, 484, 457, 431, 407, 384, 363, 342, 323, 305, 288, 272, 256, 242, 228, 216, 204, 192, 181, 171, 161, 152, 144, 136, 128, 121, 114, 108},
            {907, 856, 808, 762, 720, 678, 640, 604, 570, 538, 508, 480, 453, 428, 404, 381, 360, 339, 320, 302, 285, 269, 254, 240, 226, 214, 202, 190, 180, 170, 160, 151, 143, 135, 127, 120},
            {900, 850, 802, 757, 715, 675, 636, 601, 567, 535, 505, 477, 450, 425, 401, 379, 357, 337, 318, 300, 284, 268, 253, 238, 225, 212, 200, 189, 179, 169, 159, 150, 142, 134, 126, 119},
            {894, 844, 796, 752, 709, 670, 632, 597, 563, 532, 502, 474, 447, 422, 398, 376, 355, 335, 316, 298, 282, 266, 251, 237, 223, 211, 199, 188, 177, 167, 158, 149, 141, 133, 125, 118},
            {887, 838, 791, 746, 704, 665, 628, 592, 559, 528, 498, 470, 444, 419, 395, 373, 352, 332, 314, 296, 280, 264, 249, 235, 222, 209, 198, 187, 176, 166, 157, 148, 140, 132, 125, 118},
            {881, 832, 785, 741, 699, 660, 623, 588, 555, 524, 494, 467, 441, 416, 392, 370, 350, 330, 312, 294, 278, 262, 247, 233, 220, 208, 196, 185, 175, 165, 156, 147, 139, 131, 123, 117},
            {875, 826, 779, 736, 694, 655, 619, 584, 551, 520, 491, 463, 437, 413, 390, 368, 347, 328, 309, 292, 276, 260, 245, 232, 219, 206, 195, 184, 174, 164, 155, 146, 138, 130, 123, 116},
            {868, 820, 774, 730, 689, 651, 614, 580, 547, 516, 487, 460, 434, 410, 387, 365, 345, 325, 307, 290, 274, 258, 244, 230, 217, 205, 193, 183, 172, 163, 154, 145, 137, 129, 122, 115},
            {862, 814, 768, 725, 684, 646, 610, 575, 543, 513, 484, 457, 431, 407, 384, 363, 342, 323, 305, 288, 272, 256, 242, 228, 216, 203, 192, 181, 171, 161, 152, 144, 136, 128, 121, 114}
        };
        PERIODS = new int[16 * 37 + 16];
        for (int f = 0; f < 16; f++) {
            if (t[f].length != 36) {
                throw new AssertionError("period table row " + f);
            }
            System.arraycopy(t[f], 0, PERIODS, f * 37, 36);
        }
    }

    // ------------------------------------------------------------------ state

    private final ModFile mod;
    private final byte[] smp;
    private final Object lock = new Object();
    private final Chan[] ch = new Chan[4];
    private final Voice[] voice = new Voice[4];

    /** linear interpolation between sample points (false = Amiga-like sample&amp;hold) */
    volatile boolean interpolate = false;

    // song position state (PT names)
    private int speed, bpm, counter;
    private int songPos, row;
    private int pBreakPos;
    private boolean pBreakFlag, posJumpAssert;
    private int pattDelTime, pattDelTime2;

    // tick timing
    private double tickFrac;
    private int tickSamplesLeft;

    // loop detection
    private final boolean[] visited = new boolean[128 * 64];
    private long framesRendered;
    private long firstLoopFrame = -1;
    private int loopCount;

    // output
    private volatile float targetVolume = 1f;
    private float curVolume = 1f;
    private volatile long fadeTotal, fadeLeft; // in frames; fadeTotal 0 = no fade
    private volatile boolean fadeDone;
    private volatile boolean running;
    private Thread thread;
    private SourceDataLine line;

    // ------------------------------------------------------------------ API

    public ModPlayer(byte[] modData) throws IOException {
        this.mod = new ModFile(modData);
        this.smp = mod.sampleData;
        for (int i = 0; i < 4; i++) {
            ch[i] = new Chan();
            voice[i] = new Voice();
        }
        reset();
    }

    public static ModPlayer load(Path p) throws IOException {
        return new ModPlayer(Files.readAllBytes(p));
    }

    ModFile module() {
        return mod;
    }

    /** Starts playback from the beginning of the song on a daemon thread. No-op if already playing. */
    public void start() {
        if (isPlaying()) {
            return;
        }
        stop(); // release a finished (faded) thread/line, outside the monitor
        synchronized (this) {
            if (thread != null) {
                return; // raced with another start()
            }
            synchronized (lock) {
                reset();
                curVolume = targetVolume;
            }
            fadeTotal = 0;
            fadeLeft = 0;
            fadeDone = false;
            AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 2, true, false);
            try {
                SourceDataLine l = AudioSystem.getSourceDataLine(fmt);
                l.open(fmt, BLOCK_FRAMES * 4 * 8); // ~186 ms buffer
                l.start();
                line = l;
            } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
                System.err.println("ModPlayer: audio line unavailable: " + e);
                line = null;
                return;
            }
            running = true;
            Thread th = new Thread(this::playLoop, "ModPlayer");
            th.setDaemon(true);
            thread = th;
            th.start();
        }
    }

    /** Stops playback and releases the audio line. */
    public void stop() {
        Thread th;
        synchronized (this) {
            running = false;
            th = thread;
            thread = null;
        }
        if (th != null && th != Thread.currentThread()) {
            try {
                th.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        SourceDataLine l;
        synchronized (this) {
            l = line;
            line = null;
        }
        if (l != null) {
            try {
                l.stop();
                l.flush();
                l.close();
            } catch (RuntimeException ignored) {
                // best effort
            }
        }
    }

    /** Master volume 0..1 (smoothed to avoid clicks). */
    public void setVolume(float v) {
        if (Float.isNaN(v)) {
            v = 0f;
        }
        targetVolume = Math.max(0f, Math.min(1f, v));
    }

    /** Fades the song out linearly over {@code millis} ms, then stops. */
    public void fadeOut(int millis) {
        if (!isPlaying()) {
            return;
        }
        if (millis <= 0) {
            stop();
            return;
        }
        long frames = Math.max(1, (long) millis * SAMPLE_RATE / 1000);
        synchronized (lock) {
            fadeLeft = frames;
            fadeTotal = frames;
        }
    }

    public boolean isPlaying() {
        Thread th = thread;
        return running && th != null && th.isAlive() && !fadeDone;
    }

    @Override
    public void close() {
        stop();
    }

    /** Enable/disable linear interpolation (default off: Amiga-like nearest sample). */
    public void setInterpolation(boolean on) {
        interpolate = on;
    }

    private void playLoop() {
        short[] buf = new short[BLOCK_FRAMES * 2];
        byte[] out = new byte[BLOCK_FRAMES * 4];
        SourceDataLine l = line;
        try {
            while (running && l != null) {
                boolean done;
                synchronized (lock) {
                    renderTo(buf);
                    done = fadeTotal > 0 && fadeLeft <= 0;
                }
                for (int i = 0, j = 0; i < buf.length; i++, j += 2) {
                    short s = buf[i];
                    out[j] = (byte) s;
                    out[j + 1] = (byte) (s >> 8);
                }
                l.write(out, 0, out.length);
                if (done) {
                    l.drain();
                    fadeDone = true;
                    break;
                }
            }
        } catch (RuntimeException e) {
            System.err.println("ModPlayer: playback error: " + e);
        } finally {
            running = false;
            if (fadeDone) {
                // release the line ourselves; stop() may never be called
                synchronized (this) {
                    if (line == l) {
                        line = null;
                    }
                }
                if (l != null) {
                    try {
                        l.close();
                    } catch (RuntimeException ignored) {
                        // best effort
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ offline rendering / diagnostics

    /** Renders interleaved stereo 16-bit frames into {@code buf} (length must be even). */
    void renderTo(short[] buf) {
        synchronized (lock) {
            int frames = buf.length / 2;
            int idx = 0;
            while (idx < frames) {
                if (tickSamplesLeft <= 0) {
                    tick();
                    tickFrac += 2.5 * SAMPLE_RATE / bpm;
                    int n = (int) tickFrac;
                    tickFrac -= n;
                    tickSamplesLeft = n;
                    continue;
                }
                int n = Math.min(frames - idx, tickSamplesLeft);
                mix(buf, idx, n);
                idx += n;
                tickSamplesLeft -= n;
                framesRendered += n;
            }
        }
    }

    /** Frame index at which the song first revisited a row (end of first pass), or -1. */
    long firstLoopFrame() {
        return firstLoopFrame;
    }

    int loopCount() {
        return loopCount;
    }

    /** Renders {@code seconds} of audio into a 16-bit stereo WAV file. */
    void renderWav(Path out, double seconds) throws IOException {
        long frames = (long) (seconds * SAMPLE_RATE);
        try (OutputStream os = new java.io.BufferedOutputStream(Files.newOutputStream(out))) {
            long dataBytes = frames * 4;
            byte[] h = new byte[44];
            putStr(h, 0, "RIFF");
            putLE(h, 4, (int) (36 + dataBytes), 4);
            putStr(h, 8, "WAVE");
            putStr(h, 12, "fmt ");
            putLE(h, 16, 16, 4);
            putLE(h, 20, 1, 2);
            putLE(h, 22, 2, 2);
            putLE(h, 24, SAMPLE_RATE, 4);
            putLE(h, 28, SAMPLE_RATE * 4, 4);
            putLE(h, 32, 4, 2);
            putLE(h, 34, 16, 2);
            putStr(h, 36, "data");
            putLE(h, 40, (int) dataBytes, 4);
            os.write(h);
            short[] buf = new short[BLOCK_FRAMES * 2];
            byte[] b = new byte[BLOCK_FRAMES * 4];
            long left = frames;
            while (left > 0) {
                int n = (int) Math.min(BLOCK_FRAMES, left);
                short[] bb = n == BLOCK_FRAMES ? buf : new short[n * 2];
                renderTo(bb);
                for (int i = 0; i < n * 2; i++) {
                    b[i * 2] = (byte) bb[i];
                    b[i * 2 + 1] = (byte) (bb[i] >> 8);
                }
                os.write(b, 0, n * 4);
                left -= n;
            }
        }
    }

    private static void putStr(byte[] b, int o, String s) {
        for (int i = 0; i < s.length(); i++) {
            b[o + i] = (byte) s.charAt(i);
        }
    }

    private static void putLE(byte[] b, int o, int v, int n) {
        for (int i = 0; i < n; i++) {
            b[o + i] = (byte) (v >> (8 * i));
        }
    }

    // ------------------------------------------------------------------ Paula

    /** One Paula audio channel. Positions are absolute byte indices into {@link #smp}. */
    private final class Voice {
        boolean dma;        // DMA enabled (channel produces sound / follows loops)
        boolean idle;       // playing a 1-word "loop" (one-shot finished): silent, waits for a real loop
        double pos;
        int end;            // exclusive end of current segment
        int latchStart;     // AUDxLC as latched for next segment
        int latchLen;       // AUDxLEN in words
        int period;
        int volume;

        void trigger(int start, int lenWords) {
            dma = true;
            if (lenWords <= 0) {
                idle = true;
                return;
            }
            idle = false;
            pos = start;
            end = Math.min(smp.length, start + lenWords * 2);
            if (pos >= end) {
                idle = true;
            }
        }

        void setLoop(int start, int lenWords) {
            latchStart = start;
            latchLen = lenWords;
            if (dma && idle && lenWords > 1) {
                // Paula reloads the new location at the end of the 1-word idle loop (instrument swap quirk)
                idle = false;
                pos = start;
                end = Math.min(smp.length, start + lenWords * 2);
                if (pos >= end) {
                    idle = true;
                }
            }
        }

        /** advance past the end of the current segment */
        void wrap() {
            if (latchLen > 1) {
                double over = pos - end;
                int ns = latchStart;
                int ne = Math.min(smp.length, ns + latchLen * 2);
                if (ne <= ns) {
                    idle = true;
                    return;
                }
                int len = ne - ns;
                if (over >= len) {
                    over %= len;
                }
                pos = ns + over;
                end = ne;
            } else {
                idle = true;
            }
        }
    }

    private void mix(short[] buf, int off, int n) {
        // accumulate per side
        float vt = targetVolume;
        boolean interp = interpolate;
        for (int i = 0; i < n; i++) {
            int left = 0, right = 0;
            for (int c = 0; c < 4; c++) {
                Voice v = voice[c];
                if (!v.dma || v.idle || v.period == 0) {
                    continue;
                }
                int ip = (int) v.pos;
                int s;
                if (interp) {
                    double fr = v.pos - ip;
                    int a = smp[ip];
                    int nx = ip + 1;
                    int b = nx < v.end ? smp[nx] : (v.latchLen > 1 ? smp[v.latchStart] : 0);
                    s = (int) Math.round((a + (b - a) * fr) * 256.0);
                } else {
                    s = smp[ip] << 8;
                }
                int val = s * v.volume; // 16-bit sample * 0..64
                if (c == 0 || c == 3) {
                    left += val;
                } else {
                    right += val;
                }
                int per = v.period < 113 ? 113 : v.period;
                v.pos += PAULA_CLOCK / per / SAMPLE_RATE;
                if (v.pos >= v.end) {
                    v.wrap();
                }
            }
            // each side: 2 channels * 32768 * 64 -> scale to 16 bit
            double l = left / 128.0, r = right / 128.0;
            double ol = l * (1.0 - CROSSFEED) + r * CROSSFEED;
            double or = r * (1.0 - CROSSFEED) + l * CROSSFEED;
            // master volume smoothing (~5 ms)
            curVolume += (vt - curVolume) * 0.005f;
            double g = curVolume;
            if (fadeTotal > 0) {
                g *= Math.max(0, fadeLeft) / (double) fadeTotal;
                if (fadeLeft > 0) {
                    fadeLeft--;
                }
            }
            buf[(off + i) * 2] = clamp(ol * g);
            buf[(off + i) * 2 + 1] = clamp(or * g);
        }
    }

    private static short clamp(double d) {
        int v = (int) Math.round(d);
        return (short) (v > 32767 ? 32767 : (v < -32768 ? -32768 : v));
    }

    // ------------------------------------------------------------------ replayer (PT2.3 semantics)

    private static final class Chan {
        int prevRaw;        // previous row cell (PT 'tst.l (a6)')
        int note;           // period from pattern (12 bit)
        int cmd;            // effect<<8 | param (12 bit)
        int start, length;  // sample start (abs byte offset) and length (words)
        int loopStart, repLen;
        int period, finetune, volume;
        int wantedPeriod, tonePortDirec, tonePortSpeed;
        int vibratoCmd, vibratoPos; // vibratoPos as signed byte
        int tremoloCmd, tremoloPos;
        int waveControl, glissFunk;
        int sampleOffset;
        int pattPos, loopCount;
    }

    private void reset() {
        for (int i = 0; i < 4; i++) {
            ch[i] = new Chan();
            voice[i] = new Voice();
        }
        speed = 6;
        bpm = 125;
        counter = speed; // first tick reads row 0
        songPos = 0;
        row = 0;
        pBreakPos = 0;
        pBreakFlag = false;
        posJumpAssert = false;
        pattDelTime = 0;
        pattDelTime2 = 0;
        tickFrac = 0;
        tickSamplesLeft = 0;
        java.util.Arrays.fill(visited, false);
        framesRendered = 0;
        firstLoopFrame = -1;
        loopCount = 0;
    }

    private void tick() {
        counter++;
        if (counter >= speed) {
            counter = 0;
            if (pattDelTime2 == 0) {
                getNewNote();
            } else {
                for (int c = 0; c < 4; c++) {
                    checkEffects(c);
                }
            }
            row++;
            if (pattDelTime != 0) {
                pattDelTime2 = pattDelTime;
                pattDelTime = 0;
            }
            if (pattDelTime2 != 0) {
                pattDelTime2--;
                if (pattDelTime2 != 0) {
                    row--;
                }
            }
            if (pBreakFlag) {
                pBreakFlag = false;
                row = pBreakPos;
                pBreakPos = 0;
            }
            if (row >= 64 || posJumpAssert) {
                nextPosition();
            }
        } else {
            for (int c = 0; c < 4; c++) {
                checkEffects(c);
            }
            if (posJumpAssert) {
                nextPosition();
            }
        }
    }

    private void nextPosition() {
        row = pBreakPos;
        pBreakPos = 0;
        posJumpAssert = false;
        songPos = (songPos + 1) & 0x7F;
        if (songPos >= mod.songLength) {
            songPos = 0;
        }
    }

    private void getNewNote() {
        int key = songPos * 64 + row;
        if (visited[key]) {
            if (firstLoopFrame < 0) {
                firstLoopFrame = framesRendered;
            }
            loopCount++;
            java.util.Arrays.fill(visited, false);
        }
        visited[key] = true;
        int pat = mod.order[songPos];
        for (int c = 0; c < 4; c++) {
            playVoice(c, mod.cell(pat, row, c));
        }
        // SetDMA: latch loop registers for all channels
        for (int c = 0; c < 4; c++) {
            voice[c].setLoop(ch[c].loopStart, ch[c].repLen);
        }
    }

    private void playVoice(int c, int raw) {
        Chan n = ch[c];
        if (n.prevRaw == 0) {
            voice[c].period = n.period;
        }
        n.prevRaw = raw;
        n.note = (raw >>> 16) & 0x0FFF;
        n.cmd = raw & 0x0FFF;
        int sNum = ((raw >>> 24) & 0xF0) | ((raw >>> 12) & 0x0F);
        if (sNum >= 1 && sNum <= 31) {
            ModFile.Sample s = mod.samples[sNum];
            n.start = s.offset;
            n.finetune = s.finetune;
            n.volume = s.volume;
            n.repLen = s.repeatLength;
            if (s.repeatStart > 0) {
                n.loopStart = n.start + s.repeatStart * 2;
                n.length = s.repeatStart + s.repeatLength;
            } else {
                n.loopStart = n.start;
                n.length = s.length;
            }
            voice[c].volume = n.volume;
        }
        if (n.note > 0) {
            int ec = n.cmd & 0xFF0;
            int e = n.cmd >> 8;
            if (ec == 0xE50) {
                n.finetune = n.cmd & 0x0F;
                setPeriod(c);
            } else if (e == 3 || e == 5) {
                setTonePorta(n);
                checkMoreEffects(c);
            } else if (e == 9) {
                checkMoreEffects(c);
                setPeriod(c);
            } else {
                setPeriod(c);
            }
        } else {
            checkMoreEffects(c);
        }
    }

    private void setPeriod(int c) {
        Chan n = ch[c];
        int i;
        for (i = 0; i < 37; i++) {
            if (n.note >= PERIODS[i]) {
                break;
            }
        }
        n.period = PERIODS[n.finetune * 37 + i];
        if ((n.cmd & 0xFF0) != 0xED0) {
            if ((n.waveControl & 0x04) == 0) {
                n.vibratoPos = 0;
            }
            if ((n.waveControl & 0x40) == 0) {
                n.tremoloPos = 0;
            }
            Voice v = voice[c];
            v.trigger(n.start, n.length);
            v.period = n.period;
        }
        checkMoreEffects(c);
    }

    private void checkMoreEffects(int c) {
        Chan n = ch[c];
        switch (n.cmd >> 8) {
            case 0x9 -> sampleOffset(n);
            case 0xB -> positionJump(n);
            case 0xD -> patternBreak(n);
            case 0xE -> eCommands(c);
            case 0xF -> setSpeed(n);
            case 0xC -> volumeChange(c);
            default -> voice[c].period = n.period;
        }
    }

    private void checkEffects(int c) {
        Chan n = ch[c];
        int e = n.cmd >> 8;
        if ((n.cmd & 0xFFF) != 0) {
            switch (e) {
                case 0x0 -> arpeggio(c);
                case 0x1 -> portaUp(c, 0xFF);
                case 0x2 -> portaDown(c, 0xFF);
                case 0x3 -> tonePortamento(c, true);
                case 0x4 -> vibrato(c, true);
                case 0x5 -> {
                    tonePortamento(c, false);
                    volumeSlide(n);
                }
                case 0x6 -> {
                    vibrato(c, false);
                    volumeSlide(n);
                }
                case 0xE -> eCommands(c);
                case 0x7 -> {
                    voice[c].period = n.period;
                    tremolo(c);
                }
                case 0xA -> {
                    voice[c].period = n.period;
                    volumeSlide(n);
                }
                default -> voice[c].period = n.period;
            }
        }
        if (e != 0x7) {
            voice[c].volume = n.volume;
        }
    }

    // ---- effects

    private void arpeggio(int c) {
        Chan n = ch[c];
        int dat = counter % 3;
        int arpNote;
        if (dat == 0) {
            voice[c].period = n.period;
            return;
        } else if (dat == 1) {
            arpNote = (n.cmd >> 4) & 0x0F;
        } else {
            arpNote = n.cmd & 0x0F;
        }
        int base = n.finetune * 37;
        for (int i = 0; i < 37; i++) {
            if (n.period >= PERIODS[base + i]) {
                voice[c].period = PERIODS[Math.min(PERIODS.length - 1, base + i + arpNote)];
                return;
            }
        }
    }

    private void portaUp(int c, int mask) {
        Chan n = ch[c];
        n.period -= (n.cmd & 0xFF) & mask;
        if (n.period < 113) {
            n.period = 113;
        }
        voice[c].period = n.period;
    }

    private void portaDown(int c, int mask) {
        Chan n = ch[c];
        n.period += (n.cmd & 0xFF) & mask;
        if (n.period > 856) {
            n.period = 856;
        }
        voice[c].period = n.period;
    }

    private void setTonePorta(Chan n) {
        int base = n.finetune * 37;
        int i = 0;
        while (true) {
            if (n.note >= PERIODS[base + i]) {
                break;
            }
            if (++i >= 37) {
                i = 35;
                break;
            }
        }
        if ((n.finetune & 8) != 0 && i > 0) {
            i--;
        }
        n.wantedPeriod = PERIODS[base + i];
        n.tonePortDirec = 0;
        if (n.period == n.wantedPeriod) {
            n.wantedPeriod = 0;
        } else if (n.period > n.wantedPeriod) {
            n.tonePortDirec = 1;
        }
    }

    private void tonePortamento(int c, boolean useParam) {
        Chan n = ch[c];
        if (useParam && (n.cmd & 0xFF) != 0) {
            n.tonePortSpeed = n.cmd & 0xFF;
            n.cmd &= 0xF00;
        }
        if (n.wantedPeriod <= 0) {
            return;
        }
        if (n.tonePortDirec > 0) {
            n.period -= n.tonePortSpeed;
            if (n.period <= n.wantedPeriod) {
                n.period = n.wantedPeriod;
                n.wantedPeriod = 0;
            }
        } else {
            n.period += n.tonePortSpeed;
            if (n.period >= n.wantedPeriod) {
                n.period = n.wantedPeriod;
                n.wantedPeriod = 0;
            }
        }
        if ((n.glissFunk & 0x0F) == 0) {
            voice[c].period = n.period;
        } else {
            int base = n.finetune * 37;
            int i;
            for (i = 0; i < 36; i++) {
                if (n.period >= PERIODS[base + i]) {
                    break;
                }
            }
            voice[c].period = PERIODS[base + i];
        }
    }

    private void vibrato(int c, boolean useParam) {
        Chan n = ch[c];
        int p = n.cmd & 0xFF;
        if (useParam && p != 0) {
            if ((p & 0x0F) != 0) {
                n.vibratoCmd = (n.vibratoCmd & 0xF0) | (p & 0x0F);
            }
            if ((p & 0xF0) != 0) {
                n.vibratoCmd = (p & 0xF0) | (n.vibratoCmd & 0x0F);
            }
        }
        int pos = (n.vibratoPos >> 2) & 0x1F;
        int data = switch (n.waveControl & 3) {
            case 0 -> VIBRATO_TABLE[pos];
            case 1 -> (byte) n.vibratoPos < 0 ? 255 - (pos << 3) : pos << 3;
            default -> 255;
        };
        data = (data * (n.vibratoCmd & 0x0F)) >> 7;
        int per = (byte) n.vibratoPos >= 0 ? n.period + data : n.period - data;
        voice[c].period = per;
        n.vibratoPos = (n.vibratoPos + ((n.vibratoCmd >> 2) & 0x3C)) & 0xFF;
    }

    private void tremolo(int c) {
        Chan n = ch[c];
        int p = n.cmd & 0xFF;
        if (p != 0) {
            if ((p & 0x0F) != 0) {
                n.tremoloCmd = (n.tremoloCmd & 0xF0) | (p & 0x0F);
            }
            if ((p & 0xF0) != 0) {
                n.tremoloCmd = (p & 0xF0) | (n.tremoloCmd & 0x0F);
            }
        }
        int pos = (n.tremoloPos >> 2) & 0x1F;
        int data = switch ((n.waveControl >> 4) & 3) {
            case 0 -> VIBRATO_TABLE[pos];
            // PT bug: ramp-down tremolo tests the vibrato position
            case 1 -> (byte) n.vibratoPos < 0 ? 255 - (pos << 3) : pos << 3;
            default -> 255;
        };
        data = (data * (n.tremoloCmd & 0x0F)) >> 6;
        int vol;
        if ((byte) n.tremoloPos >= 0) {
            vol = Math.min(64, n.volume + data);
        } else {
            vol = Math.max(0, n.volume - data);
        }
        voice[c].volume = vol;
        n.tremoloPos = (n.tremoloPos + ((n.tremoloCmd >> 2) & 0x3C)) & 0xFF;
    }

    private void volumeSlide(Chan n) {
        int p = n.cmd & 0xFF;
        if ((p & 0xF0) == 0) {
            n.volume = Math.max(0, n.volume - (p & 0x0F));
        } else {
            n.volume = Math.min(64, n.volume + (p >> 4));
        }
    }

    private void sampleOffset(Chan n) {
        if ((n.cmd & 0xFF) != 0) {
            n.sampleOffset = n.cmd & 0xFF;
        }
        int off = n.sampleOffset << 7; // words
        if (off < n.length) {
            n.length -= off;
            n.start += off << 1; // PT quirk: accumulates if repeated without a new sample number
        } else {
            n.length = 1;
        }
    }

    private void positionJump(Chan n) {
        songPos = ((n.cmd & 0xFF) - 1) & 0x7F;
        pBreakPos = 0;
        posJumpAssert = true;
    }

    private void patternBreak(Chan n) {
        int p = n.cmd & 0xFF;
        int r = (p >> 4) * 10 + (p & 0x0F);
        pBreakPos = r > 63 ? 0 : r;
        posJumpAssert = true;
    }

    private void volumeChange(int c) {
        Chan n = ch[c];
        n.volume = Math.min(64, n.cmd & 0xFF);
        voice[c].volume = n.volume;
    }

    private void setSpeed(Chan n) {
        int p = n.cmd & 0xFF;
        if (p == 0) {
            return; // F00 would stop the song in PT; we keep looping
        }
        if (p < 32) {
            counter = 0;
            speed = p;
        } else {
            bpm = p;
        }
    }

    private void eCommands(int c) {
        Chan n = ch[c];
        int p = n.cmd & 0x0F;
        switch ((n.cmd >> 4) & 0x0F) {
            case 0x0 -> {
                // E0x: Amiga LED filter - ignored
            }
            case 0x1 -> {
                if (counter == 0) {
                    portaUp(c, 0x0F);
                }
            }
            case 0x2 -> {
                if (counter == 0) {
                    portaDown(c, 0x0F);
                }
            }
            case 0x3 -> n.glissFunk = (n.glissFunk & 0xF0) | p;
            case 0x4 -> n.waveControl = (n.waveControl & 0xF0) | p;
            case 0x5 -> n.finetune = p;
            case 0x6 -> jumpLoop(n);
            case 0x7 -> n.waveControl = (n.waveControl & 0x0F) | (p << 4);
            case 0x8 -> {
                // E8x: Karplus-Strong / sync - ignored
            }
            case 0x9 -> {
                if (p == 0) {
                    break;
                }
                if (counter == 0 && n.note > 0) {
                    break;
                }
                if (counter % p == 0) {
                    doRetrig(c);
                }
            }
            case 0xA -> {
                if (counter == 0) {
                    n.volume = Math.min(64, n.volume + p);
                }
            }
            case 0xB -> {
                if (counter == 0) {
                    n.volume = Math.max(0, n.volume - p);
                }
            }
            case 0xC -> {
                if (counter == p) {
                    n.volume = 0;
                    voice[c].volume = 0;
                }
            }
            case 0xD -> {
                if (counter == p && n.note > 0) {
                    doRetrig(c);
                }
            }
            case 0xE -> {
                if (counter == 0 && pattDelTime2 == 0) {
                    pattDelTime = p + 1;
                }
            }
            default -> {
                // EFx: invert loop / funk repeat - ignored
            }
        }
    }

    private void jumpLoop(Chan n) {
        if (counter != 0) {
            return;
        }
        int p = n.cmd & 0x0F;
        if (p == 0) {
            n.pattPos = row & 63;
        } else {
            if (n.loopCount == 0) {
                n.loopCount = p;
            } else if (--n.loopCount == 0) {
                return;
            }
            pBreakPos = n.pattPos;
            pBreakFlag = true;
        }
    }

    private void doRetrig(int c) {
        Chan n = ch[c];
        Voice v = voice[c];
        v.trigger(n.start, n.length);
        v.period = n.period;
        v.setLoop(n.loopStart, n.repLen);
    }
}
