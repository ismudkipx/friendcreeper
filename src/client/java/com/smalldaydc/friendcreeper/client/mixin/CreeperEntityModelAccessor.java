package com.smalldaydc.friendcreeper.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(CreeperModel.class)
public interface CreeperEntityModelAccessor {
    @Accessor("head") ModelPart friendcreeper$getHead();
    @Accessor("rightFrontLeg") ModelPart friendcreeper$getRightFrontLeg();
    @Accessor("leftFrontLeg") ModelPart friendcreeper$getLeftFrontLeg();
    @Accessor("rightHindLeg") ModelPart friendcreeper$getRightHindLeg();
    @Accessor("leftHindLeg") ModelPart friendcreeper$getLeftHindLeg();
}
