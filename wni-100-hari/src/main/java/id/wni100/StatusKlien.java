package id.wni100;

/** Salinan keadaan di sisi client. */
public final class StatusKlien {
    public static volatile Status status = kosong();

    private StatusKlien() {}

    private static Status kosong() {
        return new Status(Data.MATI, 1, 0, 0, false);
    }

    public static void terima(Status baru) {
        status = baru;
    }

    public static void reset() {
        status = kosong();
    }
}
