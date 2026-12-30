package id.wni100;

import net.minecraft.server.level.ServerPlayer;

/** Keadaan tantangan yang dibaca seluruh mod. */
public final class Aturan {
    public static final int BATAS_HARI = 100;

    private static volatile boolean aktif = false;
    private static volatile int hari = 1;

    private Aturan() {}

    static void atur(boolean nyala, int hariKe) {
        aktif = nyala;
        hari = Math.max(1, hariKe);
    }

    static boolean aktif() {
        return aktif;
    }

    /** Pengali harga: 1,5 di hari pertama, sekitar 3 di hari ke-100. */
    static double inflasi() {
        return Math.min(3.0, 1.5 + 0.015 * (hari - 1));
    }

    /** Fase 1..4, ganti tiap 25 hari. */
    static int fase(int hariKe) {
        return Math.min(4, 1 + (hariKe - 1) / 25);
    }

    static int fase() {
        return fase(hari);
    }

    static String namaFase(int fase) {
        return switch (fase) {
            case 1 -> "Merantau";
            case 2 -> "Cari Kerja";
            case 3 -> "Kena Cicilan";
            default -> "Krisis Moneter";
        };
    }

    static boolean kena(ServerPlayer p) {
        return aktif && !p.isCreative() && !p.isSpectator();
    }
}
