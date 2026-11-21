package px.tools;

import java.nio.file.Path;
import px.data.ProjectXData;
import px.game.OriginalLevel;
import px.game.Paula;

/** Diagnostic : fait tourner un niveau d'origine sans affichage et trace son état. */
public final class RunLevel {

    public static void main(String[] args) throws Exception {
        ProjectXData px = ProjectXData.load(Path.of(args.length > 0 ? args[0] : "../adf"));
        int frames = args.length > 1 ? Integer.parseInt(args[1]) : 300;
        OriginalLevel g = new px.game.Campaign(px, 1, 0, 0, 1).startStage();
        g.pcRing = new int[256];
        g.bus.traceUnknown = true;
        g.bus.pcSupplier = () -> g.cpu.pc - g.base[0];
        java.io.ByteArrayOutputStream wav = new java.io.ByteArrayOutputStream();
        java.util.Map<Integer, Integer> hist = new java.util.TreeMap<>();
        for (int f = 0; f < frames && !g.finished; f++) {
            g.bus.fire = (f >= 150 && f < 160) || (f > 200 && f % 8 < 4);
            g.bus.right = f >= 250 && f < 300;
            g.bus.up = f % 400 < 60 && f >= 200;
            g.bus.down = f % 400 >= 200 && f % 400 < 260;
            try {
                g.runFrame();
            } catch (RuntimeException ex) {
                System.out.printf("trame %d : %s (pc=$%x, hunk0+$%x)%n", f, ex.getMessage(), g.cpu.pc, g.cpu.pc - g.base[0]);
                break;
            }
            int pc = g.cpu.pc - g.base[0];
            for (short v : g.audio) { wav.write(v); wav.write(v >> 8); }
            if (g.cpu.pc < g.base[0] && g.pcRing != null) {
                StringBuilder sb = new StringBuilder("PC hors code ; derniers PC (h0+) :");
                for (int i = 0; i < 256; i++) {
                    int v = g.pcRing[(g.pcRingPos + i) & 255] - g.base[0];
                    if (v >= 0 && v < 0x6a000) sb.append(String.format(" %x", v));
                }
                System.out.println(sb);
                g.pcRing = null;
            }
            hist.merge(pc & ~0xf, 1, Integer::sum);
            if (f % 100 == 0) {
                System.out.printf("trame %4d pc=h0+$%05x scroll=%d ennemis=%d L28c=%d L29c=%d L75c=%d L36c=%d L56c=%d L774=%d joueur=%d,%d L29e=%d L2d8=%x accel=%d delai=%d vmax=%d craft=%d%n", f, pc,
                        g.peek16(0, 0x2a4), g.peek16(0, 0x4fea), g.peek16(0, 0x28c), g.peek16(0, 0x29c), g.peek16(0, 0x75c), (short) g.peek16(0, 0x36c), (short) g.peek16(0, 0x56c), g.peek16(0, 0x774), g.peek16(0, 0x14d88), g.peek16(0, 0x14d8a), g.peek16(0, 0x29e), g.peek32(0, 0x2d8), g.peek16(0, 0x6f4 + 0x24), g.peek16(0, 0x6f4 + 0x28), g.peek16(0, 0x6f4 + 0x20), g.peek32(0, 0x6f4 + 0x84));
            }
        }
        byte[] pcm = wav.toByteArray();
        java.nio.ByteBuffer h = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        h.put("RIFF".getBytes()).putInt(36 + pcm.length).put("WAVE".getBytes()).put("fmt ".getBytes()).putInt(16)
                .putShort((short) 1).putShort((short) 2).putInt(Paula.RATE).putInt(Paula.RATE * 4)
                .putShort((short) 4).putShort((short) 16).put("data".getBytes()).putInt(pcm.length);
        try (var os = java.nio.file.Files.newOutputStream(Path.of("build/run_audio.wav"))) {
            os.write(h.array());
            os.write(pcm);
        }
        System.out.println("son : build/run_audio.wav");
        System.out.println("finished=" + g.finished + " instructions=" + g.cpu.instructions);
        hist.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(8)
                .forEach(e -> System.out.printf("  pc h0+$%05x : %d trames%n", e.getKey(), e.getValue()));
    }
}
