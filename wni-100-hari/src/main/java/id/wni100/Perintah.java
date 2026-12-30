package id.wni100;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /wni info, bayarutang, dan untuk op: mulai, stop, hidupkan. */
public final class Perintah {
    private Perintah() {}

    @SubscribeEvent
    public static void daftar(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wni")
                .then(Commands.literal("info").executes(c -> info(c.getSource())))
                .then(Commands.literal("bayarutang").executes(c -> bayar(c.getSource().getPlayerOrException())))
                .then(Commands.literal("mulai").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("hidup").executes(c -> atur(c.getSource(), Data.HIDUP_LAGI)))
                        .then(Commands.literal("satunyawa").executes(c -> atur(c.getSource(), Data.SATU_NYAWA))))
                .then(Commands.literal("stop").requires(s -> s.hasPermission(2))
                        .executes(c -> atur(c.getSource(), Data.MATI)))
                .then(Commands.literal("hidupkan").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("pemain", EntityArgument.player())
                                .executes(c -> hidupkan(EntityArgument.getPlayer(c, "pemain"))))));
    }

    /** Dikirim langsung supaya tetap tampil walau sendCommandFeedback mati. */
    private static void balas(CommandSourceStack s, String pesan) {
        ServerPlayer p = s.getPlayer();
        if (p != null) p.sendSystemMessage(Component.literal(pesan));
        else s.sendSystemMessage(Component.literal(pesan));
    }

    private static int info(CommandSourceStack s) {
        Data data = Data.ambil(s.getServer());
        if (data.mode == Data.MATI) {
            balas(s, "Tantangan belum jalan. Buat dunia baru dan pilih WNI di tombol Difficulty.");
            return 1;
        }
        balas(s, String.format("§eHari %d/100 | fase %d %s | inflasi x%.2f | %s",
                data.hari, Aturan.fase(data.hari), Aturan.namaFase(Aturan.fase(data.hari)), Aturan.inflasi(),
                data.mode == Data.SATU_NYAWA ? "1 nyawa" : "bisa respawn"));
        ServerPlayer p = s.getPlayer();
        if (p != null) balas(s, "Utang: " + Data.utang(p) + " emerald");
        return 1;
    }

    private static int bayar(ServerPlayer p) {
        int utang = Data.utang(p);
        if (utang <= 0) {
            p.sendSystemMessage(Component.literal("Kamu tidak punya utang."));
            return 0;
        }
        int dibayar = Uang.ambilEmerald(p, utang);
        Data.aturUtang(p, utang - dibayar);
        if (utang == dibayar) Penagih.usir(p.server, p);
        p.sendSystemMessage(Component.literal("Dibayar " + dibayar + " emerald. Sisa utang: " + (utang - dibayar) + "."));
        return 1;
    }

    private static int atur(CommandSourceStack s, int mode) {
        MinecraftServer server = s.getServer();
        Data data = Data.ambil(server);
        if (mode == Data.MATI) {
            data.mode = Data.MATI;
            data.setDirty();
            server.getPlayerList().getPlayers().forEach(p -> Penagih.usir(server, p));
            balas(s, "Tantangan dihentikan.");
        } else {
            data.mulai(server, mode);
            balas(s, "§cTantangan 100 hari dimulai dari hari ke-1.");
        }
        Aturan.atur(mode != Data.MATI, data.hari);
        return 1;
    }

    private static int hidupkan(ServerPlayer target) {
        target.setGameMode(GameType.SURVIVAL);
        target.sendSystemMessage(Component.literal("Kamu dihidupkan lagi."));
        return 1;
    }
}
