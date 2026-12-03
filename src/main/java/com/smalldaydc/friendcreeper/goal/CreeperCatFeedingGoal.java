package com.smalldaydc.friendcreeper.goal;

import com.smalldaydc.friendcreeper.FriendCreeperMod;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;

abstract class CreeperCatFeedingGoal<T extends Entity> extends Goal {
    protected final Creeper creeper;
    protected final ITamedCreeper tamed;
    protected T target;
    private int updateCountdownTicks;

    CreeperCatFeedingGoal(Creeper creeper) {
        this.creeper = creeper;
        this.tamed = (ITamedCreeper) creeper;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity enemy = creeper.getTarget();
        return target != null && target.isAlive() && tamed.friendcreeper$isTamed()
                && !tamed.friendcreeper$isSitting() && (enemy == null || !enemy.isAlive());
    }

    @Override
    public void start() {
        updateCountdownTicks = 0;
    }

    @Override
    public void tick() {
        if (target == null || !target.isAlive()) return;
        creeper.getLookControl().setLookAt(target, 10.0f, creeper.getMaxHeadXRot());
        if (--updateCountdownTicks <= 0 || creeper.getNavigation().isDone()) {
            updateCountdownTicks = adjustedTickDelay(10);
            if (!creeper.getNavigation().moveTo(target, FriendCreeperMod.INTERACTION_MOVE_SPEED)) {
                target = null;
                return;
            }
        }
        if (FriendCreeperMod.isWithinInteractionReach(creeper, target)) interact();
    }

    protected abstract void interact();

    @Override
    public void stop() {
        target = null;
        creeper.getNavigation().stop();
    }
}
