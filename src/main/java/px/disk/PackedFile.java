package px.disk;

/**
 * Un fichier retrouvé sur une disquette : bloc Imploder décompressé.
 *
 * @param disk     numéro de disquette (1..3)
 * @param path     chemin d'origine, ex. {@code d1_058400} ou {@code d1_058400_181a2} pour un bloc
 *                 compressé imbriqué dans un autre fichier (offsets en hexadécimal)
 * @param offset   position du bloc compressé dans son conteneur (ADF ou fichier parent)
 * @param packed   taille compressée
 * @param data     contenu décompressé
 */
public record PackedFile(int disk, String path, int offset, int packed, byte[] data) {

    /** Vrai si c'est un exécutable AmigaDOS (HUNK_HEADER). */
    public boolean isHunkExe() {
        return data.length >= 4 && Imploder.be32(data, 0) == 0x3F3;
    }

    /** Recherche d'une suite d'octets ASCII ; -1 si absente. */
    public int find(String ascii) {
        return Bytes.indexOf(data, ascii.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1), 0);
    }

    @Override
    public String toString() {
        return path + " (" + data.length + " o)";
    }
}
