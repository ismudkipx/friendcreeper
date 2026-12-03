package com.smalldaydc.friendcreeper.client.mixin;

import com.smalldaydc.friendcreeper.FriendCreeperConfig;
import com.smalldaydc.friendcreeper.FriendCreeperMod;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(CreeperRenderer.class)
public class MixinCreeperEntityRenderer {

    @Unique private static final ResourceLocation HAPPY_TEXTURE = ResourceLocation.fromNamespaceAndPath("friendcreeper", "textures/entity/creeper/happy.png");
    @Unique private static final ResourceLocation SAD_TEXTURE = ResourceLocation.fromNamespaceAndPath("friendcreeper", "textures/entity/creeper/sad.png");

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/monster/Creeper;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void friendcreeper$getTexture(Creeper creeper, CallbackInfoReturnable<ResourceLocation> cir) {
        ITamedCreeper tamed = (ITamedCreeper) creeper;
        FriendCreeperConfig config = FriendCreeperConfig.get();
        if (!config.tamedCreeperTexture || !tamed.friendcreeper$isTamed() || tamed.friendcreeper$hasTarget()) return;

        boolean sad = FriendCreeperMod.isLowHealth(creeper) || (config.scaredFace && tamed.friendcreeper$isFleeing());
        cir.setReturnValue(sad ? SAD_TEXTURE : HAPPY_TEXTURE);
    }
}
