package id.wni100;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Emerald dan barang lain di kantong pemain. */
final class Uang {
    private Uang() {}

    static int hitung(ServerPlayer p, Item item) {
        Inventory inv = p.getInventory();
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item)) total += s.getCount();
        }
        return total;
    }

    /** Mengambil sampai sebanyak jumlah, mengembalikan yang berhasil diambil. */
    static int ambil(ServerPlayer p, Item item, int jumlah) {
        Inventory inv = p.getInventory();
        int sisa = jumlah;
        for (int i = 0; i < inv.getContainerSize() && sisa > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.is(item)) continue;
            int n = Math.min(sisa, s.getCount());
            s.shrink(n);
            sisa -= n;
        }
        inv.setChanged();
        return jumlah - Math.max(0, sisa);
    }

    static int ambilEmerald(ServerPlayer p, int jumlah) {
        return jumlah <= 0 ? 0 : ambil(p, Items.EMERALD, jumlah);
    }
}
