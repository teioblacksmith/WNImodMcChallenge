package id.wni100.client;

import id.wni100.Aturan;
import id.wni100.Data;
import id.wni100.Status;
import id.wni100.StatusKlien;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Papan hari di pojok kiri atas. */
final class Hud {
    private Hud() {}

    static void gambar(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Status s = StatusKlien.status;
        if (s.mode() == Data.MATI || mc.player == null || mc.options.hideGui
                || mc.getDebugOverlay().showDebugScreen()) return;

        List<String> baris = new ArrayList<>();
        baris.add("§eHari " + s.hari() + "/" + Aturan.BATAS_HARI);
        baris.add(s.mode() == Data.SATU_NYAWA ? "§cWNI - 1 Nyawa" : "§cWNI - Bisa Respawn");
        if (s.menang() > 0) {
            baris.add("§aNaga mati, hari " + s.menang());
        } else {
            if (s.gagal()) baris.add("§4Lewat 100 hari");
            else {
                int lagi = (10 - s.hari() % 10) % 10;
                baris.add(lagi == 0 ? "§6Gerudukan malam ini!" : "§7Gerudukan " + lagi + " hari lagi");
            }
            baris.add("§7Pajak " + (3 - s.hari() % 3) + " hari lagi");
        }
        if (s.utang() > 0) baris.add("§cUtang: " + s.utang());

        int lebar = 80;
        for (String b : baris) lebar = Math.max(lebar, mc.font.width(b) + 10);
        int tinggi = baris.size() * 10 + 10;
        g.fill(4, 4, 4 + lebar, 4 + tinggi, 0x90000000);
        g.fill(4, 4, 6, 4 + tinggi, 0xFFD33647);
        for (int i = 0; i < baris.size(); i++) {
            g.drawString(mc.font, baris.get(i), 10, 8 + i * 10, 0xFFFFFFFF);
        }
        int maju = (lebar - 2) * Math.min(s.hari(), Aturan.BATAS_HARI) / Aturan.BATAS_HARI;
        g.fill(6, 4 + tinggi - 2, 6 + maju, 4 + tinggi, 0xFFFFD83D);
    }
}
