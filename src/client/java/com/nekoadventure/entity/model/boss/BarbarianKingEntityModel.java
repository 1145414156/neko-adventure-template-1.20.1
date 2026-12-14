package com.nekoadventure.entity.model.boss;

import com.nekoadventure.entity.animation.boss.BarbarianKingEntityModelAnimation;
import com.nekoadventure.entity.boss.BarbarianKingEntity;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;


public class BarbarianKingEntityModel extends SinglePartEntityModel<BarbarianKingEntity> {
	private final ModelPart main;
	private final ModelPart a;
	private final ModelPart body;
	private final ModelPart chest;
	private final ModelPart right_hand;
	private final ModelPart right_hand1;
	private final ModelPart left_hand;
	private final ModelPart left_hand1;
	private final ModelPart head;
	private final ModelPart leg;
	private final ModelPart left_leg;
	private final ModelPart right_leg;
	public BarbarianKingEntityModel(ModelPart root) {
		this.main = root.getChild("main");
		this.a = this.main.getChild("a");
		this.body = this.a.getChild("body");
		this.chest = this.body.getChild("chest");
		this.right_hand = this.chest.getChild("right_hand");
		this.right_hand1 = this.right_hand.getChild("right_hand1");
		this.left_hand = this.chest.getChild("left_hand");
		this.left_hand1 = this.left_hand.getChild("left_hand1");
		this.head = this.chest.getChild("head");
		this.leg = this.a.getChild("leg");
		this.left_leg = this.leg.getChild("left_leg");
		this.right_leg = this.leg.getChild("right_leg");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -1.7192F, -1.4989F));

		ModelPartData a = main.addChild("a", ModelPartBuilder.create(), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		ModelPartData body = a.addChild("body", ModelPartBuilder.create().uv(101, 0).cuboid(-13.0F, -15.2631F, -6.4002F, 26.0F, 15.0F, 14.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 9.3498F, -1.5202F, -0.0436F, 0.0F, 0.0F));

		ModelPartData chest = body.addChild("chest", ModelPartBuilder.create().uv(1, 0).cuboid(-14.0F, -18.0F, -10.0F, 28.0F, 19.0F, 20.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -16.2631F, 0.5998F, -0.1309F, 0.0F, 0.0F));

		ModelPartData cube_r1 = chest.addChild("cube_r1", ModelPartBuilder.create().uv(160, 37).cuboid(-15.0F, -3.0F, -10.0F, 29.0F, 4.0F, 13.0F, new Dilation(0.0F)), ModelTransform.of(0.501F, -15.35F, 7.4999F, -0.0436F, 0.0F, 0.0F));

		ModelPartData cube_r2 = chest.addChild("cube_r2", ModelPartBuilder.create().uv(160, 37).cuboid(-15.0F, -3.0F, -10.0F, 29.0F, 4.0F, 13.0F, new Dilation(0.0F)), ModelTransform.of(0.5F, -18.1F, 0.25F, 0.3054F, 0.0F, 0.0F));

		ModelPartData right_hand = chest.addChild("right_hand", ModelPartBuilder.create().uv(56, 85).cuboid(-13.0F, -2.0F, -7.0F, 13.0F, 23.0F, 14.0F, new Dilation(0.0F)), ModelTransform.of(-14.0F, -11.0F, 0.0F, -0.3927F, 0.0F, 0.0F));

		ModelPartData right_hand1 = right_hand.addChild("right_hand1", ModelPartBuilder.create().uv(40, 39).cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 7.0F, 8.0F, new Dilation(0.0F))
				.uv(0, 39).cuboid(-5.0F, 7.0F, -5.0F, 10.0F, 14.0F, 10.0F, new Dilation(0.0F)), ModelTransform.of(-6.0F, 21.0F, 0.0F, 1.0472F, 0.0F, 0.0F));

		ModelPartData left_hand = chest.addChild("left_hand", ModelPartBuilder.create().uv(184, 0).cuboid(0.0F, -2.0F, -7.0F, 13.0F, 23.0F, 14.0F, new Dilation(0.0F)), ModelTransform.of(14.0F, -11.0F, 0.0F, -0.3927F, 0.0F, 0.0F));

		ModelPartData left_hand1 = left_hand.addChild("left_hand1", ModelPartBuilder.create().uv(176, 71).cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 7.0F, 8.0F, new Dilation(0.0F))
				.uv(104, 61).cuboid(-5.0F, 7.0F, -5.0F, 10.0F, 14.0F, 10.0F, new Dilation(0.0F)), ModelTransform.of(6.0F, 21.0F, 0.0F, 1.0472F, 0.0F, 0.0F));

		ModelPartData head = chest.addChild("head", ModelPartBuilder.create().uv(56, 61).cuboid(-6.0F, -6.0F, -5.0F, 12.0F, 11.0F, 12.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -19.0F, 7.0F));

		ModelPartData leg = a.addChild("leg", ModelPartBuilder.create().uv(161, 54).cuboid(-12.0F, 1.0F, -6.0F, 24.0F, 5.0F, 12.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 8.0998F, -1.5202F));

		ModelPartData left_leg = leg.addChild("left_leg", ModelPartBuilder.create().uv(24, 65).cuboid(-3.5F, 0.0F, -4.0F, 8.0F, 17.0F, 8.0F, new Dilation(0.0F)), ModelTransform.pivot(-8.0F, 1.0F, 0.0F));

		ModelPartData right_leg = leg.addChild("right_leg", ModelPartBuilder.create().uv(24, 65).cuboid(-4.5F, 0.0F, -4.0F, 8.0F, 17.0F, 8.0F, new Dilation(0.0F)), ModelTransform.pivot(8.0F, 1.0F, 0.0F));
		return TexturedModelData.of(modelData, 256, 256);
	}

	@Override
	public ModelPart getPart() {
		return this.main;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
		matrices.push();
		matrices.scale(1.0F, 1.5F, 1.0F);
		matrices.translate(0.0F, -0.5F, 0.0F);
		main.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
		matrices.pop();
	}
	@Override
	public void setAngles(BarbarianKingEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		this.head.yaw = headYaw * (float) (Math.PI / 180.0);
		this.head.pitch = -headPitch * (float) (Math.PI / 180.0);

		this.animateMovement(BarbarianKingEntityModelAnimation.walk,limbAngle,limbDistance,2f,2.5f);
		this.updateAnimation(entity.SPAWN_ANI, BarbarianKingEntityModelAnimation.on_spawn,animationProgress,1.0f);
		this.updateAnimation(entity.SUMMON_SKILL_ANI, BarbarianKingEntityModelAnimation.summon,animationProgress,1.0f);
		this.updateAnimation(entity.DASH_SKILL_ANI, BarbarianKingEntityModelAnimation.dash,animationProgress,1.0f);
		this.updateAnimation(entity.QUAKE_SKILL_ANI, BarbarianKingEntityModelAnimation.quake,animationProgress,1.0f);
		this.updateAnimation(entity.SHAKE_SKILL_ANI, BarbarianKingEntityModelAnimation.shake,animationProgress,1.0f);
		this.updateAnimation(entity.JUMP_SKILL_ANI, BarbarianKingEntityModelAnimation.jump,animationProgress,1.0f);
		this.updateAnimation(entity.HIT_SKILL_ANI, BarbarianKingEntityModelAnimation.hit,animationProgress,1.0f);
		this.updateAnimation(entity.ATTACK_SKILL_ANI,entity.age%40-20<0?BarbarianKingEntityModelAnimation.attack1:BarbarianKingEntityModelAnimation.attack2,animationProgress,1.0f);
	}
}