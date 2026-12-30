package id.wni100;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;

/** Semua kesulitan yang dipicu kejadian di dalam game. */
public final class Susah {
    private Susah() {}

    private static void kabari(ServerPlayer p, String pesan) {
        p.sendSystemMessage(Component.literal(pesan));
    }

    // ---- Harga villager ikut inflasi ----

    @SubscribeEvent
    public static void bukaDagang(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        if (!(event.getContainer() instanceof MerchantMenu menu)) return;
        for (MerchantOffer tawaran : menu.getOffers()) {
            int dasar = tawaran.getBaseCostA().getCount();
            tawaran.addToSpecialPriceDiff(Math.max(1, (int) Math.ceil(dasar * (Aturan.inflasi() - 1))));
        }
    }

    @SubscribeEvent
    public static void tutupDagang(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer) || !Aturan.aktif()) return;
        if (!(event.getContainer() instanceof MerchantMenu menu)) return;
        menu.getOffers().forEach(MerchantOffer::resetSpecialPriceDiff);
    }

    // ---- Sembako mahal ----

    @SubscribeEvent
    public static void selesaiMakan(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        FoodProperties makanan = event.getItem().getFoodProperties(p);
        if (makanan == null) return;
        double bagian = Math.min(0.5, 1 - 1 / Aturan.inflasi());
        FoodData f = p.getFoodData();
        f.setFoodLevel(Math.max(0, f.getFoodLevel() - (int) Math.round(makanan.nutrition() * bagian)));
        f.setSaturation(Math.min(f.getSaturationLevel() * 0.6f, f.getFoodLevel()));
    }

    // ---- Gagal panen, gas langka ----

    @SubscribeEvent
    public static void tumbuh(CropGrowEvent.Pre event) {
        if (!Aturan.aktif() || !(event.getLevel() instanceof Level level)) return;
        if (level.random.nextFloat() < 0.4f) event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
    }

    @SubscribeEvent
    public static void bahanBakar(FurnaceFuelBurnTimeEvent event) {
        if (Aturan.aktif() && event.getBurnTime() > 1) event.setBurnTime(event.getBurnTime() / 2);
    }

    // ---- Gaji kecil ----

    @SubscribeEvent
    public static void xp(PlayerXpEvent.XpChange event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        int n = event.getAmount();
        if (n > 0) event.setAmount(n / 2 + (n % 2 == 1 && p.getRandom().nextBoolean() ? 1 : 0));
    }

    // ---- Korupsi: hasil tambang disunat ----

    @SubscribeEvent
    public static void hasilTambang(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        if (!event.getState().is(Tags.Blocks.ORES) || p.getRandom().nextFloat() >= 0.2f) return;
        boolean disunat = false;
        for (ItemEntity jatuh : event.getDrops()) {
            ItemStack s = jatuh.getItem();
            if (s.is(event.getState().getBlock().asItem())) continue; // silk touch dibiarkan
            s.shrink((s.getCount() + 1) / 2);
            disunat = true;
        }
        event.getDrops().removeIf(jatuh -> jatuh.getItem().isEmpty());
        if (disunat) kabari(p, "§6Hasil tambangmu dikorupsi sebagian.");
    }

    // ---- Barang KW: alat cepat rusak ----

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hancurkan(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        ItemStack alat = p.getMainHandItem();
        if (!alat.isDamageableItem() || alat.getMaxDamage() - alat.getDamageValue() <= 2) return;
        if (event.getState().getDestroySpeed(event.getLevel(), event.getPos()) <= 0) return;
        alat.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    // ---- Parkir liar ----

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void turun(EntityMountEvent event) {
        if (!event.isDismounting() || !(event.getEntityMounting() instanceof ServerPlayer p)) return;
        if (!Aturan.kena(p) || !p.isAlive() || p.hasDisconnected() || !Data.jeda(p, "parkir", 1200)) return;
        if (Uang.ambilEmerald(p, 1) == 1) {
            kabari(p, "§7Tukang parkir muncul entah dari mana. -1 emerald.");
        } else {
            Data.aturUtang(p, Data.utang(p) + 1);
            kabari(p, "§7Tidak punya uang parkir. Utang +1.");
        }
    }

    // ---- Paspor ke Nether dan visa ke End ----

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pindahDimensi(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        ResourceKey<Level> tujuan = event.getDimension();
        if ((tujuan != Level.NETHER && tujuan != Level.END) || tujuan == p.level().dimension()) return;
        boolean end = tujuan == Level.END;
        int emerald = end ? 16 : 5;
        int emas = end ? 32 : 12;

        if (Uang.hitung(p, Items.EMERALD) >= emerald && Uang.hitung(p, Items.PAPER) >= 1) {
            Uang.ambilEmerald(p, emerald);
            Uang.ambil(p, Items.PAPER, 1);
            kabari(p, "§aDokumen resmi: " + emerald + " emerald + 1 kertas. Selamat jalan.");
        } else if (Uang.hitung(p, Items.GOLD_INGOT) >= emas) {
            Uang.ambil(p, Items.GOLD_INGOT, emas);
            kabari(p, "§6Lewat calo: " + emas + " batang emas. Jangan bilang-bilang.");
        } else if (end) {
            // Portal End tidak boleh ditolak: di bawahnya ada lava. Biayanya jadi utang.
            int kurang = emerald - Uang.ambilEmerald(p, emerald);
            Data.aturUtang(p, Data.utang(p) + kurang);
            kabari(p, "§cBerangkat tanpa visa. " + kurang + " emerald jadi utang.");
        } else {
            event.setCanceled(true);
            if (Data.jeda(p, "paspor", 100)) {
                kabari(p, "§cMau #KaburAjaDulu? Paspor: 5 emerald + 1 kertas, atau calo 12 batang emas.");
            }
        }
    }

    // ---- Monster lebih kuat tiap fase, naga dua kali lipat ----

    @SubscribeEvent
    public static void monsterMasuk(EntityJoinLevelEvent event) {
        if (!Aturan.aktif() || event.getLevel().isClientSide()) return;
        Entity e = event.getEntity();
        if (e instanceof EnderDragon naga) {
            if (perkuat(naga.getAttribute(Attributes.MAX_HEALTH), "naga", 1.0)) naga.setHealth(naga.getMaxHealth());
            return;
        }
        if (event.loadedFromDisk()) return;
        if (!(e instanceof Mob mob) || !(e instanceof Enemy) || mob.getTags().contains(Penagih.TANDA)) return;
        int fase = Aturan.fase();
        boolean baru = perkuat(mob.getAttribute(Attributes.MAX_HEALTH), "nyawa", 0.1 + 0.2 * fase);
        perkuat(mob.getAttribute(Attributes.ATTACK_DAMAGE), "pukulan", 0.1 + 0.1 * fase);
        perkuat(mob.getAttribute(Attributes.MOVEMENT_SPEED), "lari", 0.1);
        if (baru) mob.setHealth(mob.getMaxHealth());
    }

    private static boolean perkuat(AttributeInstance atribut, String nama, double tambah) {
        if (atribut == null) return false;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Wni100.ID, nama);
        if (atribut.hasModifier(id)) return false;
        atribut.addPermanentModifier(new AttributeModifier(id, tambah, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        return true;
    }

    @SubscribeEvent
    public static void dipukul(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Aturan.kena(p)) return;
        Entity pelaku = event.getSource().getEntity();
        if (pelaku == null) return;
        if (pelaku instanceof EnderDragon) {
            event.setAmount(event.getAmount() * 1.5f);
            return;
        }
        if (!pelaku.getTags().contains(Penagih.TANDA)) return;
        int diambil = Uang.ambilEmerald(p, Math.min(3, Data.utang(p)));
        if (diambil == 0) return;
        Data.aturUtang(p, Data.utang(p) - diambil);
        kabari(p, "§cDebt collector merampas " + diambil + " emerald.");
        if (Data.utang(p) <= 0) pelaku.discard();
    }

    // ---- Antrean BPJS ----

    @SubscribeEvent
    public static void sembuh(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && Aturan.kena(p)) {
            event.setAmount(event.getAmount() * 0.5f);
        }
    }

    // ---- Tanggal tua: tidak bisa tidur di hari gerudukan ----

    @SubscribeEvent
    public static void tidur(CanPlayerSleepEvent event) {
        ServerPlayer p = event.getEntity();
        if (!Aturan.kena(p) || event.getProblem() != null) return;
        Data data = Data.ambil(p.server);
        if (data.menang != 0 || !Geruduk.hariGeruduk(data.hari)) return;
        event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        kabari(p, "§7Tidak bisa tidur, kepikiran cicilan. Siap-siap gerudukan.");
    }
}
