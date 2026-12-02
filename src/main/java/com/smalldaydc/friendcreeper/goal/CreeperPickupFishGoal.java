package com.smalldaydc.friendcreeper.goal;

import com.smalldaydc.friendcreeper.FriendCreeperMod;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

public class CreeperPickupFishGoal extends CreeperCatFeedingGoal<ItemEntity> {

    private static final double FISH_SEARCH_RANGE = 10.0;

    public CreeperPickupFishGoal(Creeper creeper) {
        super(creeper);
    }

    @Override
    public boolean canUse() {
        if (!tamed.friendcreeper$getHeldFish().isEmpty()) return false;
        if (!FriendCreeperMod.canStartFeedingOwnerCat(creeper)) return false;

        List<ItemEntity> fish = findNearbyFish();
        if (fish.isEmpty() || FriendCreeperMod.findNearestReachableHurtOwnerCat(creeper) == null) return false;
        target = FriendCreeperMod.findNearestReachable(creeper, fish);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && tamed.friendcreeper$getHeldFish().isEmpty();
    }

    @Override
    protected void interact() {
        ItemStack fish = target.getItem();
        tamed.friendcreeper$setHeldFish(fish.copyWithCount(1));
        if (fish.getCount() <= 1) {
            target.discard();
        } else {
            target.setItem(fish.copyWithCount(fish.getCount() - 1));
        }
        target = null;
    }

    private List<ItemEntity> findNearbyFish() {
        AABB searchBox = creeper.getBoundingBox().inflate(FISH_SEARCH_RANGE);
        return creeper.level().getEntitiesOfClass(
                ItemEntity.class, searchBox,
                item -> item.isAlive()
                        && (item.getItem().is(Items.COD) || item.getItem().is(Items.SALMON)));
    }
}
