package id.wni100.client;

import id.wni100.Data;
import id.wni100.Pilihan;
import id.wni100.StatusKlien;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Tombol WNI yang berdiri sendiri, terpisah dari tombol Difficulty. */
public final class TombolMode {
    private static final String KUNCI_JUDUL = "wni100.tombol.";

    private TombolMode() {}

    static void pasang(ScreenEvent.Init.Post e) {
        Screen layar = e.getScreen();
        boolean buatDunia = layar instanceof CreateWorldScreen;
        if (!buatDunia && !(layar instanceof PauseScreen)) return;
        for (GuiEventListener ada : e.getListenersList()) {
            if (ada instanceof Button b && b.getMessage().getString().startsWith("WNI")) return;
        }

        if (buatDunia) {
            // Isi layar lebarnya 210 di tengah, jadi tombol dipasang di sisa ruang sebelah kiri.
            int lebar = Math.max(52, Math.min(120, (layar.width - 210) / 2 - 8));
            e.addListener(Button.builder(tulisan(Pilihan.mode), tombol -> {
                Pilihan.mode = (Pilihan.mode + 1) % 3;
                tombol.setMessage(tulisan(Pilihan.mode));
                // Segarkan tulisan tombol Difficulty supaya tidak beda sendiri.
                for (GuiEventListener anak : layar.children()) {
                    if (anak instanceof CycleButton<?> c && (Object) c.getValue() instanceof Difficulty) segarkan(c);
                }
            }).bounds(4, 30, lebar, 20).tooltip(Tooltip.create(Component.translatable(KUNCI_JUDUL + "buat"))).build());
            return;
        }

        int mode = StatusKlien.status.mode();
        Button tombol = Button.builder(tulisan(mode),
                        b -> net.minecraft.client.Minecraft.getInstance().setScreen(new LayarMulai(layar)))
                .bounds(6, 6, 120, 20)
                .tooltip(Tooltip.create(Component.translatable(KUNCI_JUDUL + (mode == Data.MATI ? "mulai" : "jalan"))))
                .build();
        tombol.active = mode == Data.MATI;
        e.addListener(tombol);
    }

    private static <T> void segarkan(CycleButton<T> tombol) {
        tombol.setValue(tombol.getValue());
    }

    private static Component tulisan(int mode) {
        String akhir = mode == Data.HIDUP_LAGI ? "respawn" : mode == Data.SATU_NYAWA ? "satu" : "mati";
        return Component.translatable(KUNCI_JUDUL + akhir);
    }
}
