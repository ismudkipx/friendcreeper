package com.smalldaydc.friendcreeper.mixin;

import com.smalldaydc.friendcreeper.FriendCreeperMod;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    /**
     * For tamed creepers, replace each gunpowder stack with at most one
     * poppy. The vanilla drop probability is preserved (a rolled count of
     * 0 stays empty and is not dropped); when something would drop, it is
     * always exactly one poppy regardless of looting. Non-gunpowder drops
     * (e.g. music discs from skeleton kills) pass through unchanged.
     */
    @ModifyArg(method = "dropFromLootTable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"),
            index = 2)
    private Consumer<ItemStack> friendcreeper$swapGunpowderForPoppy(Consumer<ItemStack> drop) {
        if (!((Object) this instanceof Creeper creeper) || !((ITamedCreeper) creeper).friendcreeper$isTamed()) {
            return drop;
        }
        return stack -> drop.accept(stack.is(Items.GUNPOWDER)
                ? new ItemStack(Items.POPPY, Math.min(1, stack.getCount())) : stack);
    }

    /**
     * Tell the owner their creeper was killed. Self-destruction never reaches
     * here — {@code Creeper.explodeCreeper} discards the entity instead of
     * calling {@code die} — so that path is announced separately.
     */
    @Inject(method = "die", at = @At("HEAD"))
    private void friendcreeper$sendDeathMessageToOwner(DamageSource source, CallbackInfo ci) {
        if (!((Object) this instanceof Creeper creeper)) return;
        FriendCreeperMod.sendDeathMessageToOwner(
                creeper, creeper.getCombatTracker().getDeathMessage());
    }
}
