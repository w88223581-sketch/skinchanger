package com.skinchanger.mixin;

import com.skinchanger.SkinOverride;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// priority สูง = ทำงานทีหลังม็อดอื่น เพื่อให้ผลของเรามีผลสุดท้าย
@Mixin(value = AbstractClientPlayerEntity.class, priority = 1500)
public abstract class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinTexture", at = @At("RETURN"), cancellable = true)
    private void skinchanger$texture(CallbackInfoReturnable<Identifier> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        cir.setReturnValue(SkinOverride.texture(self.getUuid(), cir.getReturnValue()));
    }

    @Inject(method = "getModel", at = @At("RETURN"), cancellable = true)
    private void skinchanger$model(CallbackInfoReturnable<String> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        cir.setReturnValue(SkinOverride.model(self.getUuid(), cir.getReturnValue()));
    }
}
