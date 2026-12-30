package id.wni100;

import id.wni100.client.KlienSetup;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Wni100.ID)
public class Wni100 {
    public static final String ID = "wni100";

    public Wni100(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1")
                .playToClient(Status.TYPE, Status.CODEC, (paket, ctx) -> StatusKlien.terima(paket)));
        NeoForge.EVENT_BUS.register(Harian.class);
        NeoForge.EVENT_BUS.register(Susah.class);
        NeoForge.EVENT_BUS.register(Nyawa.class);
        NeoForge.EVENT_BUS.register(Perintah.class);
        if (FMLEnvironment.dist.isClient()) KlienSetup.pasang();
    }
}
