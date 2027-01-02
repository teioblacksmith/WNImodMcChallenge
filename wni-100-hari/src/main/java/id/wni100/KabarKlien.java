package id.wni100;

import java.util.ArrayList;
import java.util.List;

/** Antrean kabar di sisi client. */
public final class KabarKlien {
    /** Satu kotak kabar; waktu mulai -1 artinya belum terlihat. */
    public static final class Isi {
        public final Kabar kabar;
        public long mulai = -1;

        Isi(Kabar kabar) {
            this.kabar = kabar;
        }
    }

    public static final List<Isi> antrean = new ArrayList<>();

    private KabarKlien() {}

    public static void terima(Kabar baru) {
        // Kabar yang sama tidak ditumpuk, cukup diperpanjang.
        for (Isi ada : antrean) {
            if (ada.kabar.judul().getString().equals(baru.judul().getString())
                    && ada.kabar.isi().getString().equals(baru.isi().getString())) {
                ada.mulai = -1;
                return;
            }
        }
        if (antrean.size() >= 12) antrean.remove(0);
        antrean.add(new Isi(baru));
    }

    public static void reset() {
        antrean.clear();
    }
}
