package com.smalldaydc.friendcreeper.client.mixin;

import com.smalldaydc.friendcreeper.FriendCreeperConfig;
import com.smalldaydc.friendcreeper.FriendCreeperMod;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import com.smalldaydc.friendcreeper.client.IFriendCreeperRenderState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(CreeperRenderer.class)
public class MixinCreeperEntityRenderer {

    // Built lazily on first render — constructing an ItemStack at class-init time
    // throws "Components not bound yet" because item components aren't bound when
    // entity renderers are created during resource reload.
    @Unique private static ItemStack friendcreeper$poppyStack;
    @Unique private static ItemStack friendcreeper$witherRoseStack;

    @Unique
    private static ItemStack friendcreeper$poppyStack() {
        if (friendcreeper$poppyStack == null) {
            friendcreeper$poppyStack = new ItemStack(Items.POPPY);
        }
        return friendcreeper$poppyStack;
    }

    @Unique
    private static ItemStack friendcreeper$witherRoseStack() {
        if (friendcreeper$witherRoseStack == null) {
            friendcreeper$witherRoseStack = new ItemStack(Items.WITHER_ROSE);
        }
        return friendcreeper$witherRoseStack;
    }

    @Unique private static final Identifier HAPPY_TEXTURE = Identifier.fromNamespaceAndPath("friendcreeper", "textures/entity/creeper/happy.png");
    @Unique private static final Identifier SAD_TEXTURE = Identifier.fromNamespaceAndPath("friendcreeper", "textures/entity/creeper/sad.png");

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void friendcreeper$updateRenderState(Creeper entity,
                                                    CreeperRenderState state,
                                                    float tickDelta,
                                                    CallbackInfo ci) {
        ITamedCreeper tc = (ITamedCreeper) (Object) entity;
        IFriendCreeperRenderState fcState = (IFriendCreeperRenderState) state;
        boolean tamed = tc.friendcreeper$isTamed();
        fcState.friendcreeper$setTamed(tamed);
        fcState.friendcreeper$setSitting(tc.friendcreeper$isSitting());

        boolean lowHealth = FriendCreeperMod.isLowHealth(entity);
        fcState.friendcreeper$setLowHealth(lowHealth);
        fcState.friendcreeper$setHasTarget(tc.friendcreeper$hasTarget());
        fcState.friendcreeper$setFleeing(tc.friendcreeper$isFleeing());

        if (!tamed) {
            fcState.friendcreeper$getPoppyRenderState().clear();
            fcState.friendcreeper$getFishRenderState().clear();
            return;
        }

        FriendCreeperConfig config = FriendCreeperConfig.get();
        if (config.renderPoppy) {
            ItemStack flower = config.witherRoseOnLowHealth && lowHealth
                    ? friendcreeper$witherRoseStack() : friendcreeper$poppyStack();
            Minecraft.getInstance().getItemModelResolver().updateForNonLiving(
                    fcState.friendcreeper$getPoppyRenderState(), flower, ItemDisplayContext.GROUND, entity);
        } else {
            fcState.friendcreeper$getPoppyRenderState().clear();
        }

        ItemStack fish = tc.friendcreeper$getHeldFish();
        if (fish.isEmpty()) {
            fcState.friendcreeper$getFishRenderState().clear();
        } else {
            Minecraft.getInstance().getItemModelResolver().updateForNonLiving(
                    fcState.friendcreeper$getFishRenderState(), fish, ItemDisplayContext.GROUND, entity);
        }
    }

    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true)
    private void friendcreeper$getTexture(CreeperRenderState state,
                                           CallbackInfoReturnable<Identifier> cir) {
        IFriendCreeperRenderState fcState = (IFriendCreeperRenderState) state;
        if (!fcState.friendcreeper$isTamed()) return;
        if (!FriendCreeperConfig.get().tamedCreeperTexture) return;
        // Revert to vanilla face when targeting an enemy
        if (fcState.friendcreeper$hasTarget()) return;

        // Show sad face when fleeing from cats (if enabled)
        if (fcState.friendcreeper$isFleeing() && FriendCreeperConfig.get().scaredFace) {
            cir.setReturnValue(SAD_TEXTURE);
            return;
        }

        cir.setReturnValue(fcState.friendcreeper$isLowHealth() ? SAD_TEXTURE : HAPPY_TEXTURE);
    }
}
