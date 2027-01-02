package id.wni100;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server -> client: kabar yang tampil di bagian atas layar. */
public record Kabar(Component judul, Component isi) implements CustomPacketPayload {
    public static final Type<Kabar> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Wni100.ID, "kabar"));

    public static final StreamCodec<RegistryFriendlyByteBuf, Kabar> CODEC = StreamCodec.of(
            (buf, k) -> {
                ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, k.judul());
                ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, k.isi());
            },
            buf -> new Kabar(ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf),
                    ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf)));

    static void kirim(ServerPlayer p, String judul, String isi) {
        PacketDistributor.sendToPlayer(p, new Kabar(Component.literal(judul), Component.literal(isi)));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
