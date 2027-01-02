package id.wni100.client;

import id.wni100.Aturan;
import id.wni100.Data;
import id.wni100.KabarKlien;
import id.wni100.Status;
import id.wni100.StatusKlien;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Scoreboard di kanan layar dan kotak kabar di atas layar. */
final class Hud {
    private static final long LAMA_KABAR = 5000;

    private Hud() {}

    static void gambar(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        kabar(g, mc);
        papan(g, mc);
    }

    private static void papan(GuiGraphics g, Minecraft mc) {
        Status s = StatusKlien.status;
        if (s.mode() == Data.MATI) return;

        // Tiap baris: tulisan di kiri, angkanya rata kanan.
        List<String[]> baris = new ArrayList<>();
        baris.add(new String[] {"§fHari", "§e" + s.hari() + "/" + Aturan.BATAS_HARI});
        baris.add(new String[] {"§fUtang", (s.utang() > 0 ? "§c" : "§a") + s.utang()});
        baris.add(new String[] {"§fNyawa", s.mode() == Data.SATU_NYAWA ? "§cCuma 1" : "§aRespawn"});
        if (s.menang() > 0) {
            baris.add(new String[] {"§fNaga mati", "§ahari " + s.menang()});
        } else {
            if (s.gagal()) {
                baris.add(new String[] {"§fTarget", "§4Lewat"});
            } else {
                int lagi = (10 - s.hari() % 10) % 10;
                baris.add(new String[] {"§fGerudukan", lagi == 0 ? "§6malam ini" : "§7" + lagi + " hari"});
            }
            baris.add(new String[] {"§fKelaparan", "§7" + (3 - s.hari() % 3) + " hari"});
        }

        String judul = "§c§lWNI 100 HARI";
        int lebar = mc.font.width(judul);
        for (String[] b : baris) lebar = Math.max(lebar, mc.font.width(b[0]) + mc.font.width(b[1]) + 12);
        lebar += 6;
        int tinggi = (baris.size() + 1) * 10 + 2;
        int kanan = g.guiWidth() - 2;
        int kiri = kanan - lebar;
        int atas = (g.guiHeight() - tinggi) / 2;

        g.fill(kiri, atas, kanan, atas + 11, 0x90000000);
        g.fill(kiri, atas + 11, kanan, atas + tinggi, 0x60000000);
        g.drawString(mc.font, judul, kiri + (lebar - mc.font.width(judul)) / 2, atas + 2, 0xFFFFFFFF);
        for (int i = 0; i < baris.size(); i++) {
            String[] b = baris.get(i);
            int y = atas + 13 + i * 10;
            g.drawString(mc.font, b[0], kiri + 3, y, 0xFFFFFFFF);
            g.drawString(mc.font, b[1], kanan - 3 - mc.font.width(b[1]), y, 0xFFFFFFFF);
        }
    }

    private static void kabar(GuiGraphics g, Minecraft mc) {
        long kini = System.currentTimeMillis();
        KabarKlien.antrean.removeIf(k -> k.mulai >= 0 && kini - k.mulai > LAMA_KABAR);

        int batas = Math.min(260, g.guiWidth() - 24);
        int atas = 6;
        int tampil = Math.min(3, KabarKlien.antrean.size());
        for (int i = 0; i < tampil; i++) {
            KabarKlien.Isi k = KabarKlien.antrean.get(i);
            // Hitungan waktu baru jalan setelah layar lain (misalnya loading) tertutup.
            if (k.mulai < 0 && mc.screen == null) k.mulai = kini;

            List<FormattedCharSequence> isi = mc.font.split(k.kabar.isi(), batas);
            int lebar = mc.font.width(k.kabar.judul());
            for (FormattedCharSequence b : isi) lebar = Math.max(lebar, mc.font.width(b));
            lebar += 16;
            int tinggi = 18 + isi.size() * 10;
            int kiri = (g.guiWidth() - lebar) / 2;

            g.fill(kiri, atas, kiri + lebar, atas + tinggi, 0xE0151515);
            g.fill(kiri, atas, kiri + lebar, atas + 2, 0xFFD33647);
            g.drawString(mc.font, k.kabar.judul(),
                    kiri + (lebar - mc.font.width(k.kabar.judul())) / 2, atas + 5, 0xFFFFD83D);
            for (int j = 0; j < isi.size(); j++) {
                FormattedCharSequence b = isi.get(j);
                g.drawString(mc.font, b, kiri + (lebar - mc.font.width(b)) / 2, atas + 16 + j * 10, 0xFFFFFFFF);
            }
            atas += tinggi + 3;
        }
    }
}
