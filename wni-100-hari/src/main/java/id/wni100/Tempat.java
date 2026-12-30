package id.wni100;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Mencari pijakan kosong di sekitar pemain untuk memunculkan mob. */
final class Tempat {
    private Tempat() {}

    static BlockPos cari(ServerLevel level, ServerPlayer p, int dekat, int jauh) {
        BlockPos pusat = p.blockPosition();
        for (int coba = 0; coba < 60; coba++) {
            int dx = p.getRandom().nextInt(jauh * 2 + 1) - jauh;
            int dz = p.getRandom().nextInt(jauh * 2 + 1) - jauh;
            if (Math.abs(dx) < dekat && Math.abs(dz) < dekat) continue;
            for (int dy = 4; dy >= -4; dy--) {
                BlockPos pos = pusat.offset(dx, dy, dz);
                if (!level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()
                        && kosong(level, pos) && kosong(level, pos.above())) {
                    return pos;
                }
            }
        }
        return null;
    }

    private static boolean kosong(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos).getFluidState().isEmpty();
    }
}
