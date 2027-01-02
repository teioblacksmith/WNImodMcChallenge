package id.wni100.client;

import id.wni100.Data;
import id.wni100.KabarKlien;
import id.wni100.Pilihan;
import id.wni100.StatusKlien;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.Difficulty;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class KlienSetup {
    private static Screen layarBuat;

    private KlienSetup() {}

    public static void pasang() {
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post e) -> Hud.gambar(e.getGuiGraphics()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            StatusKlien.reset();
            KabarKlien.reset();
        });
        // Layar buat dunia yang baru dibuka selalu mulai tanpa WNI.
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Opening e) -> {
            if (e.getNewScreen() instanceof CreateWorldScreen && e.getNewScreen() != layarBuat) {
                layarBuat = e.getNewScreen();
                Pilihan.mode = Data.MATI;
            }
        });
        // Tombol "Mode WNI" tersendiri di layar buat dunia dan menu pause.
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post e) -> TombolMode.pasang(e));
        // Di dalam dunia WNI, tombol Difficulty di Options dibuat abu-abu.
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post e) -> {
            if (!(e.getScreen() instanceof OptionsScreen) || !TombolSulit.terkunci()) return;
            for (Object anak : e.getListenersList()) {
                if (anak instanceof CycleButton<?> tombol && (Object) tombol.getValue() instanceof Difficulty) {
                    tombol.active = false;
                }
            }
        });
    }
}
