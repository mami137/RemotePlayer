package com.remoteplayer.mixin;

//? if <1.20.5 {
/*import com.remoteplayer.config.ModConfig;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$dynamicTabletMaxDamage(CallbackInfoReturnable<Integer> cir) {
        if (this.getItem() instanceof ControlTabletItem tabletItem) {
            ModConfig.TierSettings settings = TabletDataStorage.resolveSettings((ItemStack) (Object) this, tabletItem.getTier());
            cir.setReturnValue(settings.hasDurability() ? settings.maxDurability : 0);
        }
    }

    @Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$dynamicTabletDamageable(CallbackInfoReturnable<Boolean> cir) {
        if (this.getItem() instanceof ControlTabletItem tabletItem) {
            ModConfig.TierSettings settings = TabletDataStorage.resolveSettings((ItemStack) (Object) this, tabletItem.getTier());
            if (!settings.hasDurability()) {
                cir.setReturnValue(false);
            }
        }
    }
}
*///?}
