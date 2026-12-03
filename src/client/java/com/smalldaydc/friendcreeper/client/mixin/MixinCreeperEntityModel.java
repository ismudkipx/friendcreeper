package com.smalldaydc.friendcreeper.client.mixin;

import com.smalldaydc.friendcreeper.ITamedCreeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(CreeperModel.class)
public class MixinCreeperEntityModel {

    @Unique private static final float SIT_ANGLE = 0.8f;  // leg fold, radians from vertical
    @Unique private static final float SINK      = 2.5f;  // head/body drop for a settled look

    // Rotating a leg SIT_ANGLE around its hip pivot swings its near (body-side) edge away from
    // the body's flat face by 2*cos(SIT_ANGLE) =~ 1.39px, opening a wedge-shaped gap right at
    // the seam. Pulling the pivot Z_EMBED toward the body's center puts that edge back inside
    // the body volume instead. The minimum needed is 2 - 2*cos(SIT_ANGLE) =~ 0.61; 0.7 leaves a
    // small safety margin without approaching ~1.5, which is wide enough overlap to z-fight
    // against the body's own face (tested and reverted).
    @Unique private static final float Z_EMBED = 0.7f;

    // CreeperModel doesn't keep "body" as a field, so look it up once per model instance.
    // Must not be static: multiple CreeperModel instances exist (main model, charged layer,
    // and new copies after resource reloads), and a static cache would move the wrong body.
    @Unique private ModelPart friendcreeper$body;

    @Unique private boolean friendcreeper$wasSitting;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void friendcreeper$cacheBody(ModelPart root, CallbackInfo ci) {
        friendcreeper$body = root.getChild("body");
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void friendcreeper$applySitPose(Entity entity, float limbSwing, float limbSwingAmount,
                                            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        boolean sitting = entity instanceof ITamedCreeper tamed && tamed.friendcreeper$isSitting();
        if (!sitting && !friendcreeper$wasSitting) return;
        friendcreeper$wasSitting = sitting;

        CreeperEntityModelAccessor acc = (CreeperEntityModelAccessor)(Object) this;
        ModelPart head       = acc.friendcreeper$getHead();
        ModelPart body       = friendcreeper$body;
        ModelPart leftFront  = acc.friendcreeper$getLeftFrontLeg();
        ModelPart rightFront = acc.friendcreeper$getRightFrontLeg();
        ModelPart leftHind   = acc.friendcreeper$getLeftHindLeg();
        ModelPart rightHind  = acc.friendcreeper$getRightHindLeg();

        // The renderer reuses the model. Vanilla animates leg angles but leaves these pivots in place.
        float sink = sitting ? SINK : 0;
        float embed = sitting ? Z_EMBED : 0;
        head.y = head.getInitialPose().y + sink;
        body.y = body.getInitialPose().y + sink;
        leftFront.z = leftFront.getInitialPose().z + embed;
        rightFront.z = rightFront.getInitialPose().z + embed;
        leftHind.z = leftHind.getInitialPose().z - embed;
        rightHind.z = rightHind.getInitialPose().z - embed;
        if (!sitting) return;
        leftFront.xRot  = -SIT_ANGLE;
        rightFront.xRot = -SIT_ANGLE;
        leftHind.xRot   =  SIT_ANGLE;
        rightHind.xRot  =  SIT_ANGLE;
    }
}
