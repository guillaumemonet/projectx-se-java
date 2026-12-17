package px.audio;

import java.io.IOException;

/** Sortie son stéréo 16 bits petit-boutiste, fournie par la plateforme (JavaSound sur PC, AudioTrack sur Android). */
public interface AudioOut {

    /** Octets que {@link #write} accepte sans attendre. */
    int available();

    /** Écrit tout, en attendant la place s'il le faut. */
    void write(byte[] pcm, int offset, int length);

    /** Attend que tout ce qui est écrit soit joué. */
    void drain();

    /** Coupe le son tout de suite et libère la sortie. */
    void close();

    interface Factory {
        AudioOut open(float rate, int bufferBytes) throws Exception;
    }

    /** À appeler une fois au démarrage ; sans plateforme, pas de son. */
    static void install(Factory factory) {
        Installed.factory = factory;
    }

    static AudioOut open(float rate, int bufferBytes) throws Exception {
        Factory f = Installed.factory;
        if (f == null) throw new IOException("aucune sortie son installée");
        return f.open(rate, bufferBytes);
    }

    final class Installed {
        private static volatile Factory factory;

        private Installed() { }
    }
}
