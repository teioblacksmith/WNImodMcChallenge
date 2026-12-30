package id.wni100;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/** Kemajuan tantangan (per dunia) dan catatan tiap pemain. */
public class Data extends SavedData {
    public static final int MATI = 0, HIDUP_LAGI = 1, SATU_NYAWA = 2;

    private static final SavedData.Factory<Data> PABRIK = new SavedData.Factory<>(Data::new, Data::muat);

    int mode = MATI;
    int hari = 1;
    long indeks = 0;
    int menang = 0;
    boolean gagal = false;
    int geruduk = 0;

    static Data ambil(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PABRIK, Wni100.ID);
    }

    void mulai(MinecraftServer server, int modeBaru) {
        mode = modeBaru;
        hari = 1;
        indeks = server.overworld().getDayTime() / 24000L;
        menang = 0;
        gagal = false;
        geruduk = 0;
        setDirty();
    }

    /** Catatan pemain yang tetap ada setelah mati. */
    static CompoundTag pemain(Player p) {
        CompoundTag akar = p.getPersistentData();
        if (!akar.contains(Player.PERSISTED_NBT_TAG)) akar.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag tetap = akar.getCompound(Player.PERSISTED_NBT_TAG);
        if (!tetap.contains(Wni100.ID)) tetap.put(Wni100.ID, new CompoundTag());
        return tetap.getCompound(Wni100.ID);
    }

    static int utang(Player p) {
        return pemain(p).getInt("utang");
    }

    static void aturUtang(Player p, int utang) {
        pemain(p).putInt("utang", Math.max(0, Math.min(64, utang)));
    }

    /** True kalau jeda untuk pesan atau tagihan berulang sudah lewat. */
    static boolean jeda(Player p, String nama, int tikJeda) {
        CompoundTag d = pemain(p);
        long sekarang = p.level().getGameTime();
        if (d.contains(nama) && sekarang >= d.getLong(nama) && sekarang - d.getLong(nama) < tikJeda) return false;
        d.putLong(nama, sekarang);
        return true;
    }

    private static Data muat(CompoundTag tag, HolderLookup.Provider registries) {
        Data d = new Data();
        d.mode = tag.getInt("mode");
        d.hari = Math.max(1, tag.getInt("hari"));
        d.indeks = tag.getLong("indeks");
        d.menang = tag.getInt("menang");
        d.gagal = tag.getBoolean("gagal");
        d.geruduk = tag.getInt("geruduk");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("mode", mode);
        tag.putInt("hari", hari);
        tag.putLong("indeks", indeks);
        tag.putInt("menang", menang);
        tag.putBoolean("gagal", gagal);
        tag.putInt("geruduk", geruduk);
        return tag;
    }
}
