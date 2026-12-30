package id.wni100.mixin;

import id.wni100.client.TombolSulit;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Menambah dua pilihan WNI ke tombol Difficulty. */
@Mixin(CycleButton.class)
public abstract class CycleButtonMixin<T> {
    @Shadow @Final private CycleButton.OnValueChange<T> onValueChange;

    @Shadow public abstract T getValue();

    @Shadow public abstract void setValue(T value);

    @SuppressWarnings("unchecked")
    @Inject(method = "cycleValue", at = @At("HEAD"), cancellable = true)
    private void wni100$putar(int delta, CallbackInfo ci) {
        Object nilai = getValue();
        if (!(nilai instanceof Difficulty sulit)) return;
        if (TombolSulit.terkunci()) {
            ci.cancel();
            return;
        }
        Difficulty tujuan = TombolSulit.putar(sulit, delta);
        if (tujuan == null) return; // biarkan tombol bekerja seperti biasa
        ci.cancel();
        T baru = (T) (Object) tujuan;
        setValue(baru);
        onValueChange.onValueChange((CycleButton<T>) (Object) this, baru);
    }

    @Inject(method = "createLabelForValue", at = @At("RETURN"), cancellable = true)
    private void wni100$label(T value, CallbackInfoReturnable<Component> cir) {
        if ((Object) value instanceof Difficulty sulit) {
            Component label = TombolSulit.label(sulit);
            if (label != null) cir.setReturnValue(label);
        }
    }
}
