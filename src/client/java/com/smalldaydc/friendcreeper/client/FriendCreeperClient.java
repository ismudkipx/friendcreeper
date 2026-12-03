package com.smalldaydc.friendcreeper.client;

import com.smalldaydc.friendcreeper.ITamedCreeper;
import com.smalldaydc.friendcreeper.client.render.CreeperFishFeature;
import com.smalldaydc.friendcreeper.client.render.CreeperPoppyFeature;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

@Environment(EnvType.CLIENT)
public class FriendCreeperClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Prevent item use when right-clicking owned tamed Creeper
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            if (!world.isClientSide()) return InteractionResultHolder.pass(held);
            Minecraft client = Minecraft.getInstance();
            if (!(client.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Creeper creeper)) {
                return InteractionResultHolder.pass(held);
            }

            ITamedCreeper tc = (ITamedCreeper)(Object) creeper;
            if (!tc.friendcreeper$isTamed()) return InteractionResultHolder.pass(held);

            UUID ownerUUID = tc.friendcreeper$getOwnerUUID();
            if (ownerUUID == null || !ownerUUID.equals(player.getUUID())) return InteractionResultHolder.pass(held);

            return InteractionResultHolder.fail(held);
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
            (entityType, entityRenderer, registrationHelper, context) -> {
                if (entityType == EntityType.CREEPER && entityRenderer instanceof CreeperRenderer) {
                    registrationHelper.register(
                        new CreeperPoppyFeature(
                            (CreeperRenderer) entityRenderer
                        )
                    );
                    registrationHelper.register(
                        new CreeperFishFeature(
                            (CreeperRenderer) entityRenderer
                        )
                    );
                }
            }
        );
    }
}
