package com.divineprotection.client.render;

import com.divineprotection.ability.DragonAbility;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The Ender Dragon's wings, shrunk onto a player. Uses the dragon's own texture at run time. */
public final class DragonWingsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
    private static final float SCALE = 0.3F;

    private final ModelPart root = createWings().bakeRoot();

    public DragonWingsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    /** Same boxes and texture positions as the wings of the vanilla dragon model. */
    private static LayerDefinition createWings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition left = root.addOrReplaceChild("left_wing", CubeListBuilder.create().mirror()
                .addBox("bone", 0.0F, -4.0F, -4.0F, 56, 8, 8, 112, 88)
                .addBox("skin", 0.0F, 0.0F, 2.0F, 56, 0, 56, -56, 88), PartPose.ZERO);
        left.addOrReplaceChild("tip", CubeListBuilder.create().mirror()
                .addBox("bone", 0.0F, -2.0F, -2.0F, 56, 4, 4, 112, 136)
                .addBox("skin", 0.0F, 0.0F, 2.0F, 56, 0, 56, -56, 144), PartPose.offset(56.0F, 0.0F, 0.0F));
        PartDefinition right = root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .addBox("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8, 112, 88)
                .addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56, -56, 88), PartPose.ZERO);
        right.addOrReplaceChild("tip", CubeListBuilder.create()
                .addBox("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4, 112, 136)
                .addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56, -56, 144), PartPose.offset(-56.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        if (player.isInvisible() || !DragonAbility.wingsOpen(player)) {
            return;
        }
        boolean gliding = player.isFallFlying();
        float beat = Mth.sin(age * (gliding ? 0.25F : 0.08F));
        // Angles in radians for one side; the other side mirrors them.
        float raise = gliding ? 0.15F + beat * 0.25F : -0.35F + beat * 0.06F;
        float sweep = gliding ? 0.2F : 0.75F;
        float tipDroop = gliding ? 0.15F - beat * 0.2F : 1.1F;

        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int side = -1; side <= 1; side += 2) {
            ModelPart wing = root.getChild(side > 0 ? "left_wing" : "right_wing");
            wing.getChild("tip").yRot = -side * tipDroop;

            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(side * 2.0F / 16.0F, 3.0F / 16.0F, 2.5F / 16.0F);
            // Positive "raise" lifts the tips and positive "sweep" angles them backwards.
            pose.mulPose(Axis.ZP.rotation(-side * raise));
            pose.mulPose(Axis.YP.rotation(-side * sweep));
            // Stand the flat wing upright so that its skin hangs down behind the back.
            pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pose.scale(SCALE, SCALE, SCALE);
            wing.render(pose, consumer, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
}
