package com.smalldaydc.friendcreeper.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.smalldaydc.friendcreeper.FriendCreeperConfig;
import com.smalldaydc.friendcreeper.FriendCreeperMod;
import com.smalldaydc.friendcreeper.ITamedCreeper;
import com.smalldaydc.friendcreeper.client.mixin.CreeperEntityModelAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public class CreeperPoppyFeature extends RenderLayer<Creeper, CreeperModel<Creeper>> {

    private static final ItemStack POPPY = new ItemStack(Items.POPPY);
    private static final ItemStack WITHER_ROSE = new ItemStack(Items.WITHER_ROSE);

    // Head cube is 8px tall; head top = -8/16 relative to head pivot in render space
    private static final float HEAD_TOP_OFFSET = -8.0f / 16.0f;

    // ItemDisplayContext.GROUND applies item/generated's ground transform
    // (translation [0,2,0], scale 0.5) on top of ours, lifting the flower by 0.5 * 2/16
    private static final float GROUND_TRANSFORM_LIFT = 0.5f * (2.0f / 16.0f);

    // Sitting exactly on the head's top face leaves the stem's bottom row coplanar with it,
    // which loses the depth test at grazing angles. An eighth of a flower texture row (the
    // flower spans 0.25 blocks over 16 rows) clears that without opening a visible gap.
    private static final float CONTACT_MARGIN = (0.25f / 16.0f) / 8.0f;

    public CreeperPoppyFeature(
            RenderLayerParent<Creeper, CreeperModel<Creeper>> context) {
        super(context);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource buffers, int light, Creeper creeper,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ITamedCreeper tamed = (ITamedCreeper) creeper;
        FriendCreeperConfig config = FriendCreeperConfig.get();
        if (!tamed.friendcreeper$isTamed() || !config.renderPoppy) return;
        ItemStack stack = config.witherRoseOnLowHealth && FriendCreeperMod.isLowHealth(creeper) ? WITHER_ROSE : POPPY;

        // Get the head model part to render in its local coordinate space
        CreeperEntityModelAccessor modelAcc = (CreeperEntityModelAccessor)(Object) getParentModel();
        ModelPart head = modelAcc.friendcreeper$getHead();

        matrices.pushPose();
        // Follow the head's pivot position and all rotations (yaw + pitch)
        head.translateAndRotate(matrices);
        // Translate to the top of the head in head's local space, flush with the surface
        matrices.translate(0.0, HEAD_TOP_OFFSET - GROUND_TRANSFORM_LIFT - CONTACT_MARGIN, 0.0);
        matrices.mulPose(Axis.ZP.rotationDegrees(180f));
        matrices.scale(0.5f, 0.5f, 0.5f);

        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, light,
                OverlayTexture.NO_OVERLAY, matrices, buffers, creeper.level(), creeper.getId());

        matrices.popPose();
    }
}
