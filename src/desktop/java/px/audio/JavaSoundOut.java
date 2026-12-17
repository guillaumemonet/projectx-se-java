package px.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** Sortie son du PC (JavaSound). */
public final class JavaSoundOut implements AudioOut {

    private final SourceDataLine line;

    public JavaSoundOut(float rate, int bufferBytes) throws LineUnavailableException {
        AudioFormat fmt = new AudioFormat(rate, 16, 2, true, false);
        line = AudioSystem.getSourceDataLine(fmt);
        line.open(fmt, bufferBytes);
        line.start();
    }

    @Override
    public int available() {
        return line.available();
    }

    @Override
    public void write(byte[] pcm, int offset, int length) {
        line.write(pcm, offset, length);
    }

    @Override
    public void drain() {
        line.drain();
    }

    @Override
    public void close() {
        line.stop();
        line.flush();
        line.close();
    }
}
