package id.wni100.client;

import id.wni100.Data;
import id.wni100.Harian;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;

/** Pilihan memulai tantangan di dunia yang sudah ada. */
public class LayarMulai extends Screen {
    private final Screen asal;

    public LayarMulai(Screen asal) {
        super(Component.translatable("wni100.mulai.judul"));
        this.asal = asal;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 20;
        addRenderableWidget(Button.builder(Component.translatable("wni100.sulit.hidup"), b -> mulai(Data.HIDUP_LAGI))
                .bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("wni100.sulit.satu"), b -> mulai(Data.SATU_NYAWA))
                .bounds(x, y + 24, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(x, y + 54, 200, 20).build());
    }

    private void mulai(int mode) {
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server != null) {
            server.execute(() -> Harian.mulaiDariMenu(server, mode));
        } else if (minecraft.player != null) {
            // Di server orang lain: hanya berhasil kalau kita op.
            minecraft.player.connection.sendCommand(
                    "wni mulai " + (mode == Data.SATU_NYAWA ? "satunyawa" : "hidup"));
        }
        minecraft.setScreen(null);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(asal);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 62, 0xFFFFFF);
        g.drawCenteredString(font, Component.translatable("wni100.mulai.ingat1"), width / 2, height / 2 - 48, 0xFF7777);
        g.drawCenteredString(font, Component.translatable("wni100.mulai.ingat2"), width / 2, height / 2 - 36, 0xFF7777);
    }
}
