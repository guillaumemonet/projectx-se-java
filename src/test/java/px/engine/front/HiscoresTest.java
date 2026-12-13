package px.engine.front;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.game.OriginalLevel;

/**
 * Programme des meilleurs scores : Java identique au 68000 à chaque trame. Affichage seul (attente du
 * menu), saisie d'un nom par un joueur ou deux (lettres, Retour arrière, Entrée ou tir), score hors table.
 */
class HiscoresTest {

    private static final int KEY_BYTE = 0x1187;

    @ParameterizedTest(name = "scores {0} / {1}, vaisseaux {2} / {3}, saisie « {4} »")
    @CsvSource({
            "0, 0, 0, 0, ''",
            "999999, 0, 1, 0, 'PX'",
            "123450, 0, 2, 0, '<'",
            "50, 0, 0, 0, ''",
            "250000, 180000, 0, 2, 'AB<C|DE'",
            "0, 77000, 0, 1, 'Z'",
    })
    void hiscores(int score1, int score2, int craft1, int craft2, String typed) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData d = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel ref = program(d, score1, score2, craft1, craft2), jav = program(d, score1, score2, craft1, craft2);
        FrontParity.Result r = FrontParity.run(ref, jav, (m, h0) -> new Hiscores(m, h0).registers(jav.cpu.d, jav.cpu.a),
                8000, (g, f) -> keys(g, f, typed));
        IntroTest.report("scores", r);
    }

    /** une touche toutes les 40 trames à partir de la trame 300 ; '<' = Retour arrière, '|' = Entrée ; tir à la fin */
    static void keys(OriginalLevel g, int f, String typed) {
        int k = (f - 300) / 40;
        int code = 0;
        if (f >= 300 && (f - 300) % 40 == 0 && k < typed.length()) {
            char c = typed.charAt(k);
            code = c == '<' ? 0x41 : c == '|' ? 0x44 : 0x10 + "QWERTYUIOP".indexOf(c);
            if (c >= 'A' && c <= 'Z' && "QWERTYUIOP".indexOf(c) < 0) {
                int i;
                if ((i = "ASDFGHJKL".indexOf(c)) >= 0) code = 0x20 + i;
                else code = 0x31 + "ZXCVBNM".indexOf(c);
            }
        }
        g.bus.ram[KEY_BYTE] = (byte) code;
        int end = 300 + 40 * typed.length() + 60;
        g.bus.fire = !typed.isEmpty() && f >= end && f < end + 3;
    }

    private static OriginalLevel program(ProjectXData d, int s1, int s2, int c1, int c2) {
        byte[] low = px.game.Hiscores.lowMemory(d);
        low[KEY_BYTE] = 0;
        OriginalLevel p = new OriginalLevel(new HunkExe(d.hiscoreProgram()), low);
        p.blankDisplay();
        p.bus.write16(p.addr(0, 0x168), 1);
        p.cpu.d[0] = s1;
        p.cpu.d[1] = s2;
        p.cpu.d[2] = c1;
        p.cpu.d[3] = c2;
        p.cpu.a[0] = px.game.Hiscores.ADDRESS;
        p.cpu.a[1] = KEY_BYTE;
        return p;
    }
}
