package px.disk;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Disquettes fournies par l'utilisateur : reconnaissance, refus, copie. */
class AdfImportTest {

    @TempDir Path tmp;

    private Path source(String... names) throws IOException {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        AdfSet set = AdfSet.load(AdfDownload.defaultDir());
        Path dir = Files.createDirectories(tmp.resolve("source"));
        for (int i = 0; i < names.length; i++) Files.write(dir.resolve(names[i]), set.raw(i + 1));
        return dir;
    }

    @Test
    void recognisedWhateverTheNamesAndOtherDisks() throws IOException {
        Path src = source("c.adf", "b.ADF", "a.adf");
        Files.write(src.resolve("autre.adf"), new byte[AdfSet.ADF_SIZE]);
        AdfImport in = AdfImport.read(List.of(src));
        assertTrue(in.expectedVersion);
        Path dir = tmp.resolve("adf");
        in.copyTo(dir);
        AdfSet copy = AdfSet.load(dir);
        assertEquals(List.copyOf(AdfDownload.EXPECTED.values()),
                List.of(AdfDownload.sha1(copy.raw(1)), AdfDownload.sha1(copy.raw(2)), AdfDownload.sha1(copy.raw(3))));
        try (var s = Files.list(dir)) { assertEquals(3, s.count()); }
    }

    @Test
    void otherVersionOfTheGameIsReported() throws IOException {
        Path src = source("px1.adf", "px2.adf", "px3.adf");
        byte[] d = Files.readAllBytes(src.resolve("px1.adf"));
        d[d.length - 1] ^= 1;
        Files.write(src.resolve("px1.adf"), d);
        AdfImport in = AdfImport.read(List.of(src.resolve("px1.adf"), src.resolve("px2.adf"), src.resolve("px3.adf")));
        assertFalse(in.expectedVersion);
        in.copyTo(tmp.resolve("adf"));
        assertArrayEquals(d, AdfSet.load(tmp.resolve("adf")).raw(1));
    }

    @Test
    void refusesIncompleteOrForeignDisks() throws IOException {
        assertThrows(IOException.class, () -> AdfImport.read(List.of(tmp)));
        for (int i = 1; i <= 2; i++) Files.write(tmp.resolve("disk" + i + ".adf"), new byte[AdfSet.ADF_SIZE]);
        assertThrows(IOException.class, () -> AdfImport.read(List.of(tmp)));
        Files.write(tmp.resolve("disk3.adf"), new byte[AdfSet.ADF_SIZE]);
        assertThrows(IOException.class, () -> AdfImport.read(List.of(tmp)));
    }
}
