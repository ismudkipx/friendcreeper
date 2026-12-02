package com.smalldaydc.friendcreeper.goal;

import com.smalldaydc.friendcreeper.FriendCreeperMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class CreeperFeedCatGoal extends CreeperCatFeedingGoal<Cat> {

    public CreeperFeedCatGoal(Creeper creeper) {
        super(creeper);
    }

    @Override
    public boolean canUse() {
        if (tamed.friendcreeper$getHeldFish().isEmpty()) return false;
        if (!FriendCreeperMod.canStartFeedingOwnerCat(creeper)) return false;

        target = FriendCreeperMod.findNearestReachableHurtOwnerCat(creeper);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !tamed.friendcreeper$getHeldFish().isEmpty()
                && target.getHealth() < target.getMaxHealth();
    }

    @Override
    protected void interact() {
        if (!creeper.hasLineOfSight(target)) return;
        ItemStack fish = tamed.friendcreeper$getHeldFish();
        // Heal using the food's nutrition value, matching vanilla Cat.mobInteract logic
        FoodProperties food = fish.get(DataComponents.FOOD);
        target.heal(food != null ? (float) food.nutrition() : 1.0f);
        tamed.friendcreeper$setHeldFish(ItemStack.EMPTY);

        target.playSound(SoundEvents.CAT_EAT, 1.0f, 1.0f);
        if (creeper.level() instanceof ServerLevel sw) {
            sw.sendParticles(ParticleTypes.HEART,
                    target.getX(), target.getY(0.5), target.getZ(),
                    3, 0.3, 0.3, 0.3, 0.05);
        }

        target = null;
    }
}
