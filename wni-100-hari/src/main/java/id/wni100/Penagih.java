package id.wni100;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.List;

/** Debt collector yang mendatangi pemain berutang. */
final class Penagih {
    static final String TANDA = "wni100_penagih";

    private Penagih() {}

    private static String milik(ServerPlayer p) {
        return "wni100_utang_" + p.getUUID();
    }

    static void usir(MinecraftServer server, ServerPlayer p) {
        String tanda = milik(p);
        List<Entity> buang = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (e.getTags().contains(tanda)) buang.add(e);
            }
        }
        buang.forEach(Entity::discard);
    }

    static void kirim(ServerPlayer p) {
        usir(p.server, p);
        ServerLevel level = p.serverLevel();
        BlockPos tempat = Tempat.cari(level, p, 4, 9);
        if (tempat == null) return;
        Vindicator v = EntityType.VINDICATOR.create(level);
        if (v == null) return;
        v.moveTo(tempat.getX() + 0.5, tempat.getY(), tempat.getZ() + 0.5, 0f, 0f);
        v.addTag(TANDA);
        v.addTag(milik(p));
        EventHooks.finalizeMobSpawn(v, level, level.getCurrentDifficultyAt(tempat), MobSpawnType.EVENT, null);
        // Bawa surat tagihan, bukan kapak.
        v.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.PAPER));
        v.setCustomName(Component.literal("Debt Collector Pinjol"));
        v.setCustomNameVisible(true);
        v.setTarget(p);
        level.addFreshEntity(v);
        p.sendSystemMessage(Component.literal("§cDebt collector datang menagih! Bayar dengan /wni bayarutang"));
    }
}
