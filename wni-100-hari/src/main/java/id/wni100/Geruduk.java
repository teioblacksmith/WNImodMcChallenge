package id.wni100;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

/** Gerombolan monster tiap malam ke-10, 20, ... 100. */
final class Geruduk {
    private Geruduk() {}

    static boolean hariGeruduk(int hari) {
        return hari % 10 == 0 && hari <= Aturan.BATAS_HARI;
    }

    static void cek(MinecraftServer server, Data data) {
        if (!hariGeruduk(data.hari) || data.geruduk == data.hari) return;
        ServerLevel dunia = server.overworld();
        long jam = dunia.getDayTime() % 24000L;
        if (jam < 13000 || jam > 22000) return;

        boolean muncul = false;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!Aturan.kena(p) || p.level().dimension() != Level.OVERWORLD) continue;
            muncul = true;
            int jumlah = 4 + 2 * Aturan.fase();
            if (data.hari == Aturan.BATAS_HARI) jumlah *= 2;
            for (int i = 0; i < jumlah; i++) satu(dunia, p);
            p.sendSystemMessage(Component.literal("§4GERUDUKAN! Monster mengepung rumahmu."));
        }
        if (muncul) {
            data.geruduk = data.hari;
            data.setDirty();
        }
    }

    private static void satu(ServerLevel level, ServerPlayer p) {
        BlockPos pos = Tempat.cari(level, p, 8, 20);
        if (pos == null) return;
        EntityType<? extends Mob> jenis = switch (p.getRandom().nextInt(2 + Aturan.fase())) {
            case 0 -> EntityType.ZOMBIE;
            case 1 -> EntityType.SKELETON;
            case 2 -> EntityType.SPIDER;
            case 3 -> EntityType.CREEPER;
            case 4 -> EntityType.ZOMBIE;
            default -> EntityType.WITCH;
        };
        Mob mob = jenis.create(level);
        if (mob == null) return;
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, p.getRandom().nextFloat() * 360f, 0f);
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        mob.setTarget(p);
        level.addFreshEntity(mob);
    }
}
