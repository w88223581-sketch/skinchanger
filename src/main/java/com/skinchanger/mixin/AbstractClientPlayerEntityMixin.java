package com.skinchanger.mixin;

import com.skinchanger.Config;
import com.skinchanger.SkinManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void skinchanger$override(CallbackInfoReturnable<SkinTextures> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (mc.player == null || !self.getUuid().equals(mc.player.getUuid())) return;

        SkinTextures original = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(
                SkinManager.hasSkin() ? SkinManager.SKIN_ID : original.texture(),
                original.textureUrl(),
                original.capeTexture(),
                original.elytraTexture(),
                Config.slim ? SkinTextures.Model.SLIM : SkinTextures.Model.WIDE,
                original.secure()
        ));
    }
}
