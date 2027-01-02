package id.wni100.client;

import id.wni100.Data;
import id.wni100.Pilihan;
import id.wni100.StatusKlien;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;

/** Urutan tombol: Peaceful, Easy, Normal, Hard, WNI Bisa Respawn, WNI 1 Nyawa. */
public final class TombolSulit {
    private TombolSulit() {}

    private static boolean diDalamDunia() {
        return Minecraft.getInstance().level != null;
    }

    /** Di dalam dunia WNI, kesulitan tidak bisa diganti. */
    public static boolean terkunci() {
        return diDalamDunia() && StatusKlien.status.mode() != Data.MATI;
    }

    /** Mengembalikan kesulitan tujuan kalau langkahnya menyangkut WNI, selain itu null. */
    public static Difficulty putar(Difficulty sekarang, int delta) {
        if (diDalamDunia()) return null;
        int lama = sekarang == Difficulty.HARD ? Pilihan.mode : Data.MATI;
        boolean maju = delta > 0;
        int baru;
        if (lama == Data.MATI) {
            if (maju && sekarang == Difficulty.HARD) baru = Data.HIDUP_LAGI;
            else if (!maju && sekarang == Difficulty.PEACEFUL) baru = Data.SATU_NYAWA;
            else return null;
        } else if (lama == Data.HIDUP_LAGI) {
            baru = maju ? Data.SATU_NYAWA : Data.MATI;
        } else {
            baru = maju ? Data.MATI : Data.HIDUP_LAGI;
        }
        Pilihan.mode = baru;
        if (baru != Data.MATI) return Difficulty.HARD;
        return maju ? Difficulty.PEACEFUL : Difficulty.HARD;
    }

    /** Tulisan tombol untuk WNI, atau null kalau pakai tulisan biasa. */
    public static Component label(Difficulty sulit) {
        int mode;
        if (diDalamDunia()) mode = StatusKlien.status.mode();
        else mode = sulit == Difficulty.HARD ? Pilihan.mode : Data.MATI;
        if (mode == Data.MATI) return null;
        String kunci = mode == Data.SATU_NYAWA ? "wni100.sulit.satu" : "wni100.sulit.hidup";
        return CommonComponents.optionNameValue(Component.translatable("options.difficulty"),
                Component.translatable(kunci).withStyle(ChatFormatting.RED));
    }
}
