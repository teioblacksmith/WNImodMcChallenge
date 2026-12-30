package id.wni100;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Satu nyawa, atau hidup lagi dengan tagihan rumah sakit. */
public final class Nyawa {
    private Nyawa() {}

    @SubscribeEvent
    public static void hidupLagi(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer p)) return;
        Data data = Data.ambil(p.server);
        if (data.mode == Data.MATI || p.isCreative() || p.isSpectator()) return;
        if (data.mode == Data.SATU_NYAWA) {
            p.setGameMode(GameType.SPECTATOR);
            Harian.judul(p, "§4TAMAT", "Nyawamu habis di hari ke-" + data.hari);
            return;
        }
        Data.aturUtang(p, Data.utang(p) + 3);
        p.sendSystemMessage(Component.literal("§cTagihan rumah sakit belum dibayar. Utang +3."));
        p.setHealth(14f);
        p.getFoodData().setFoodLevel(14);
    }

    @SubscribeEvent
    public static void masuk(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Data data = Data.ambil(p.server);
        if (data.mode != Data.MATI) {
            p.sendSystemMessage(Component.literal("§cWNI 100 Hari: hari ke-" + data.hari
                    + ". Bunuh Ender Dragon sebelum hari ke-100 habis. (/wni info)"));
        }
    }
}
