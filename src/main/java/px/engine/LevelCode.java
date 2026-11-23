package px.engine;

/**
 * Code d'un niveau traduit en Java ({@code px.engine.l1.Level1}, {@code px.engine.l2.Level2}…), tel que
 * le moteur ({@link LevelRunner}) le fait tourner : démarrage, tours de boucle principale, reprise après
 * une mort, sortie, interruptions ; plus les quelques adresses du niveau dont le moteur a besoin.
 */
public abstract class LevelCode {

    /** Suite après la boucle principale : reprendre le niveau, ou rendre la main au 68000 (adresse h0). */
    public static final int RESTART = -1;

    /**
     * Attente de n trames au milieu d'un tour de boucle principale : une routine très longue sur le
     * 68000 (décompression) dure plusieurs trames pendant lesquelles les interruptions continuent ;
     * le moteur fait passer ces trames. Sans moteur : rien.
     */
    public java.util.function.IntConsumer frameWait = n -> { };

    /** vrai quand un moteur fait passer les trames ({@link #frameWait}) : les attentes de VBL sont possibles */
    public boolean framesRun;

    /**
     * Interruptions rouvertes ({@code INTENA $c000}) après les avoir coupées : le moteur lance celles
     * restées en attente (audio, Copper, VBL), comme le 68000 dès la réouverture.
     */
    public Runnable interruptsOn = () -> { throw new Untranslated("interruptions rouvertes hors moteur"); };

    /** Attente « ligne 256 » (VHPOSR à $ff puis à 0), fournie par le moteur. */
    public Runnable lineWait = () -> { throw new Untranslated("attente du faisceau hors moteur"); };

    /** Graine du hasard imposée (outils de test : celle de l'original) ; null : lue au faisceau. */
    public Runnable seedOverride;

    /** Démarrage du niveau (bloc de paramètres du chargeur) : {@link #RESTART}, ou adresse de sortie. */
    public abstract int levelEntry(int block);

    /** Début de la boucle principale (avant la première attente de la VBL). */
    public abstract void mainPreamble();

    /** Un tour de boucle principale : 0 continuer, 1 fin de boucle (mort, fin), 2 Échap. */
    public abstract int mainIteration();

    /** Après la boucle principale : {@link #RESTART}, ou adresse de sortie. */
    public abstract int afterMainLoop();

    /** Sortie du niveau vers le chargeur ; renvoie la touche (d7). */
    public abstract int levelExit(int at);

    public abstract void copperInterrupt();

    public abstract void verticalBlank();

    public abstract void audioInterrupt();

    /** Indicateur posé par la VBL, attendu par la boucle principale (adresse absolue). */
    public abstract int vblFlag();

    /** Attente de la VBL dans la boucle principale : première et dernière instruction (adresses absolues). */
    public abstract int waitLoopStart();

    public abstract int waitLoopEnd();

    /** Retour de la boucle principale dans le code de démarrage (adresse absolue empilée). */
    public abstract int mainReturn();

    /** Routine de l'interruption audio du niveau (adresse absolue, vecteur $70). */
    public abstract int audioHandler();

    /** Adresse absolue d'une sortie renvoyée par {@link #levelEntry} / {@link #afterMainLoop} (décalages du niveau 1). */
    public abstract int exitPc(int at);

    /** Branche du code d'origine pas encore traduite (l'appel est alors laissé au code d'origine). */
    public static final class Untranslated extends RuntimeException {
        public Untranslated(String where) {
            super(where, null, false, false);
        }
    }
}
