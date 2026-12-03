package com.smalldaydc.friendcreeper.goal;

import com.smalldaydc.friendcreeper.FriendCreeperConfig;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Creeper;

public class CreeperAvoidCatGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
    private final ITamedCreeper creeper;

    public CreeperAvoidCatGoal(Creeper creeper, Class<T> catType) {
        super(creeper, catType, 6.0F, 1.0, 1.2);
        this.creeper = (ITamedCreeper) creeper;
    }

    @Override
    public boolean canUse() {
        if (creeper.friendcreeper$isTamed() && !FriendCreeperConfig.get().afraidOfCats) return false;
        return super.canUse();
    }

    @Override
    public void start() {
        super.start();
        creeper.friendcreeper$setFleeing(true);
    }

    @Override
    public void stop() {
        super.stop();
        // While sitting, the creeper checks for nearby cats before clearing its fleeing state.
        if (!creeper.friendcreeper$isSitting()) creeper.friendcreeper$setFleeing(false);
    }
}
