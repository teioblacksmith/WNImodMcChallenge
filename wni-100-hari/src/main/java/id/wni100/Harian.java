package id.wni100;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Jalannya 100 hari: penghitung hari, kelaparan, naga, gerudukan. */
public final class Harian {
    private Harian() {}

    @SubscribeEvent
    public static void mulai(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        int pilihan = Pilihan.mode;
        Pilihan.mode = Data.MATI;
        Data data = Data.ambil(server);
        // Pilihan hanya berlaku untuk dunia yang benar-benar baru.
        if (pilihan != Data.MATI && server.overworld().getGameTime() < 20) data.mulai(server, pilihan);
        Aturan.atur(data.mode != Data.MATI, data.hari);
    }

    /** Memulai tantangan di dunia yang sudah ada, dari tombol di menu pause (single player). */
    public static void mulaiDariMenu(MinecraftServer server, int mode) {
        Data data = Data.ambil(server);
        if (data.mode != Data.MATI || mode == Data.MATI) return;
        data.mulai(server, mode);
        Aturan.atur(true, data.hari);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            judul(p, "§cMODE WNI AKTIF", "Tantangan 100 hari dimulai dari hari ke-1");
        }
    }

    @SubscribeEvent
    public static void berhenti(ServerStoppedEvent event) {
        Aturan.atur(false, 1);
    }

    @SubscribeEvent
    public static void tik(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        Data data = Data.ambil(server);
        if (data.mode == Data.MATI) {
            Aturan.atur(false, 1);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) kirim(p, data);
            return;
        }
        if (server.getWorldData().getDifficulty() != Difficulty.HARD) {
            server.setDifficulty(Difficulty.HARD, true);
        }
        Aturan.atur(true, data.hari);
        if (server.getPlayerList().getPlayers().isEmpty()) return;

        int hariLama = data.hari;
        long indeks = server.overworld().getDayTime() / 24000L;
        if (indeks != data.indeks) {
            if (indeks > data.indeks) data.hari += (int) Math.min(indeks - data.indeks, 1000);
            data.indeks = indeks;
            data.setDirty();
        }
        Aturan.atur(true, data.hari);
        boolean hariBaru = data.hari > hariLama;

        cekNaga(server, data);
        if (data.menang == 0 && !data.gagal && data.hari > Aturan.BATAS_HARI) {
            data.gagal = true;
            data.setDirty();
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                judul(p, "§4TANTANGAN GAGAL", "Ender Dragon masih hidup setelah 100 hari");
            }
        }

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (Aturan.kena(p)) {
                // Biaya hidup: lapar lebih cepat.
                p.causeFoodExhaustion(0.06f);
                banjir(p);
                if (p.getRandom().nextFloat() < 0.0005f) matiLampu(p);
                if (hariBaru) hariBaru(p, data, hariLama);
            }
        }
        if (data.menang == 0) Geruduk.cek(server, data);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) kirim(p, data);
    }

    private static void kirim(ServerPlayer p, Data data) {
        PacketDistributor.sendToPlayer(p,
                new Status(data.mode, data.hari, Data.utang(p), data.menang, data.gagal));
    }

    private static void cekNaga(MinecraftServer server, Data data) {
        if (data.menang != 0) return;
        ServerLevel end = server.getLevel(Level.END);
        if (end == null || end.getDragonFight() == null || !end.getDragonFight().hasPreviouslyKilledDragon()) return;
        data.menang = data.hari;
        data.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            judul(p, data.gagal ? "§eNAGA TUMBANG" : "§aTANTANGAN SELESAI!",
                    (data.gagal ? "Telat, tapi tetap menang di hari ke-" : "Ender Dragon mati di hari ke-") + data.hari);
            Penagih.usir(server, p);
        }
    }

    static void judul(ServerPlayer p, String besar, String kecil) {
        Kabar.kirim(p, besar, kecil);
    }

    private static void banjir(ServerPlayer p) {
        if (!p.level().isRainingAt(p.blockPosition().above())) return;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, true));
        if (Data.jeda(p, "banjir", 6000)) {
            Kabar.kirim(p, "§9BANJIR", "Jalanmu jadi lambat selama kehujanan.");
        }
    }

    private static void matiLampu(ServerPlayer p) {
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 30, 0, false, false, true));
        Kabar.kirim(p, "§7MATI LAMPU", "Pemadaman bergilir. Harap bersabar.");
    }

    private static void hariBaru(ServerPlayer p, Data data, int hariLama) {
        int hari = data.hari;
        int fase = Aturan.fase(hari);
        if (fase != Aturan.fase(hariLama) && hari <= Aturan.BATAS_HARI) {
            judul(p, "§6Fase " + fase + ": " + Aturan.namaFase(fase), "Monster makin kuat, harga makin mahal");
        }
        Kabar.kirim(p, "§eHARI KE-" + hari, String.format("Dari 100 hari. Inflasi x%.2f.", Aturan.inflasi()));
        if (data.menang != 0) return;

        if (Geruduk.hariGeruduk(hari)) {
            Kabar.kirim(p, "§cTANGGAL TUA", "Malam ini ada gerudukan dan kamu tidak bisa tidur.");
        }
        if (p.getRandom().nextFloat() < 0.08f) {
            ItemStack bansos = new ItemStack(Items.BREAD, 3);
            if (!p.getInventory().add(bansos)) p.drop(bansos, false);
            Kabar.kirim(p, "§aBANSOS CAIR", "Kamu dapat 3 roti. Tumben.");
        }
        // Tiap 3 hari (tetap kena kalau harinya terlompati): kelaparan, lalu utang ditagih.
        if (hari / 3 == hariLama / 3) return;
        kelaparan(p, fase);
        tagihUtang(p);
    }

    private static void kelaparan(ServerPlayer p, int fase) {
        FoodData makan = p.getFoodData();
        // Lapar makin parah tiap fase, tapi tidak langsung sampai habis.
        makan.setFoodLevel(Math.max(Math.min(2, makan.getFoodLevel()), makan.getFoodLevel() - (4 + 2 * fase)));
        makan.setSaturation(0f);
        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 30, 0, false, false, true));
        Kabar.kirim(p, "§cKELAPARAN", "Harga beras naik. Perutmu kosong, cepat cari makan!");
    }

    private static void tagihUtang(ServerPlayer p) {
        int utang = Data.utang(p);
        if (utang <= 0) {
            Penagih.usir(p.server, p);
            return;
        }
        int dibayar = Uang.ambilEmerald(p, utang);
        Data.aturUtang(p, utang - dibayar);
        int sisa = Data.utang(p);
        Kabar.kirim(p, "§cTAGIHAN UTANG", "Terbayar " + dibayar + " emerald. Sisa utang " + sisa + ".");
        if (sisa >= 5) Penagih.kirim(p);
        else if (sisa == 0) Penagih.usir(p.server, p);
    }
}
