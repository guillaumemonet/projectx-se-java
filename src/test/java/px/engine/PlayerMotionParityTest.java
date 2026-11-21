package px.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.oracle.Probe;
import px.tools.Coverage;

/**
 * Parité du déplacement du vaisseau (niveau 1) : {@link PlayerMotion} part de l'état du jeu d'origine,
 * reçoit les mêmes commandes, et doit donner exactement les mêmes valeurs à chaque trame.
 */
class PlayerMotionParityTest {

    static final int P = 0x6f4, SPRITE = 0x14d88;

    @Test
    void level1ShipMovesExactlyLikeTheOriginal() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, 0, 0, 1);
        OriginalLevel g = c.startStage();
        g.setInvincible(true);
        Probe o = new Probe(g);
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer();
        int f = 0;
        for (; f < 300; f++) { pilot.drive(g.bus, f); g.runFrame(); }

        // passage de la boucle principale (25 Hz) sur le tremblement : en attendant sa traduction, l'oracle le dit
        int shakeAt = o.at(0, 0x4aa8);
        boolean[] shook = new boolean[1];
        g.cpu.tracer = pc -> { if (pc == shakeAt) shook[0] = true; };
        PlayerMotion j = new PlayerMotion();
        sync(j, o);
        int checked = 0;
        for (; f < 6000 && !g.finished; f++) {
            pilot.drive(g.bus, f);
            int joy = Joystick.code(g.bus.up, g.bus.down, g.bus.left, g.bus.right);
            // contexte lu avant la trame (systèmes pas encore traduits)
            boolean moveGate = (o.h0(0x75c) != 0 || o.h0(0x29e) != 0) && o.h0(0x2bc) == 0;
            boolean steerGate = o.h0(0x28c) != 0 && o.h0(0x29e) != 0 && o.l(0, 0x2d8) == 0;
            short minY = o.h0(0x463e), scroll = o.h0(0x2a4);
            boolean leftLocked = o.h0(0x1f24) != 0;
            shook[0] = false;
            g.runFrame();
            if (shook[0]) j.hitShake();                    // boucle principale (h0_4a70), vaisseau touché
            if (moveGate) j.move(minY, scroll);            // interruption Copper (ligne $F0)
            if (steerGate) j.steer(joy, leftLocked);       // VBL
            String at = "trame " + f;
            assertEquals(o.h0(P + 0x18), j.vx, at + " vx");
            assertEquals(o.h0(P + 0x1c), j.vy, at + " vy");
            assertEquals(o.h0(P + 0x2c), j.tick, at + " tick");
            assertEquals(o.h0(P + 6), j.y, at + " y");
            assertEquals(o.h0(P + 4), j.worldY, at + " worldY");
            assertEquals(o.h0(P), j.worldX, at + " worldX");
            assertEquals(o.h0(SPRITE), j.screenX, at + " screenX");
            assertEquals(o.h0(SPRITE + 2), j.screenY, at + " screenY");
            assertEquals(o.l(0, 0x2b6), j.scrollOffset, at + " décalage vertical");
            assertEquals(o.h0(0x4b5e), j.shakePhase, at + " tremblement");
            // les autres systèmes (mort, réapparition, options) peuvent encore réécrire la structure :
            // on resynchronise ce qui n'est pas du ressort du déplacement
            j.maxSpeed = o.h0(P + 0x20);
            j.accel = o.h0(P + 0x24);
            j.reload = o.h0(P + 0x28);
            checked++;
        }
        System.out.println("[parité] déplacement du vaisseau identique sur " + checked + " trames");
    }

    static void sync(PlayerMotion j, Probe o) {
        j.worldX = o.h0(P);
        j.worldY = o.h0(P + 4);
        j.y = o.h0(P + 6);
        j.vx = o.h0(P + 0x18);
        j.vy = o.h0(P + 0x1c);
        j.maxSpeed = o.h0(P + 0x20);
        j.accel = o.h0(P + 0x24);
        j.reload = o.h0(P + 0x28);
        j.tick = o.h0(P + 0x2c);
        j.screenX = o.h0(SPRITE);
        j.screenY = o.h0(SPRITE + 2);
        j.scrollOffset = o.l(0, 0x2b6);
        j.shakePhase = o.h0(0x4b5e);
    }
}
