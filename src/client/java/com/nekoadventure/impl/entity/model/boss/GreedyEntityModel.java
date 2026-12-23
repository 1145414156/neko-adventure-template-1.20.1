package com.nekoadventure.impl.entity.model.boss;

import com.nekoadventure.impl.entity.animation.boss.GreedyEntityModelAnimation;
import com.nekoadventure.impl.entity.boss.GreedyEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class GreedyEntityModel extends SinglePartEntityModel<GreedyEntity> {
	private final ModelPart main;
	private final ModelPart Waist;
	private final ModelPart Head;
	private final ModelPart Body;
	private final ModelPart Right_Arm;
	private final ModelPart Right_Arm_Up;
	private final ModelPart Left_Arm;
	private final ModelPart Left_Arm_Up;
	private final ModelPart Right_Leg;
	private final ModelPart Right_Leg_down;
	private final ModelPart Left_Leg;
	private final ModelPart Left_Leg_down;
	private final ModelPart layer;
	private final ModelPart wing_right;
	private final ModelPart wing_right1;
	private final ModelPart wing_left;
	private final ModelPart wing_left1;
	private final ModelPart weapon;
	public GreedyEntityModel(ModelPart root) {
		this.main = root.getChild("main");
		this.Waist = this.main.getChild("Waist");
		this.Head = this.Waist.getChild("Head");
		this.Body = this.Waist.getChild("Body");
		this.Right_Arm = this.Waist.getChild("Right_Arm");
		this.Right_Arm_Up = this.Right_Arm.getChild("Right_Arm_Up");
		this.Left_Arm = this.Waist.getChild("Left_Arm");
		this.Left_Arm_Up = this.Left_Arm.getChild("Left_Arm_Up");
		this.Right_Leg = this.main.getChild("Right_Leg");
		this.Right_Leg_down = this.Right_Leg.getChild("Right_Leg_down");
		this.Left_Leg = this.main.getChild("Left_Leg");
		this.Left_Leg_down = this.Left_Leg.getChild("Left_Leg_down");
		this.layer = this.main.getChild("layer");
		this.wing_right = this.main.getChild("wing_right");
		this.wing_right1 = this.wing_right.getChild("wing_right1");
		this.wing_left = this.main.getChild("wing_left");
		this.wing_left1 = this.wing_left.getChild("wing_left1");
		this.weapon = this.main.getChild("weapon");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

		ModelPartData Waist = main.addChild("Waist", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -12.0F, 0.0F));

		ModelPartData Head = Waist.addChild("Head", ModelPartBuilder.create().uv(0, 120).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new Dilation(0.0F))
				.uv(32, 120).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new Dilation(0.5F))
				.uv(140, 66).cuboid(-4.5F, 0.5F, 2.5F, 9.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -12.0F, 0.0F));

		ModelPartData Hat_Layer_r1 = Head.addChild("Hat_Layer_r1", ModelPartBuilder.create().uv(140, 16).cuboid(-1.0F, -6.0F, -3.0F, 1.0F, 7.0F, 9.0F, new Dilation(0.0F)), ModelTransform.of(-7.0F, -2.0F, 0.0F, 0.0F, -1.3526F, 0.0F));

		ModelPartData Hat_Layer_r2 = Head.addChild("Hat_Layer_r2", ModelPartBuilder.create().uv(140, 0).cuboid(0.0F, -6.0F, -3.0F, 1.0F, 7.0F, 9.0F, new Dilation(0.0F)), ModelTransform.of(7.0F, -2.0F, 0.0F, 0.0F, 1.3526F, 0.0F));

		ModelPartData Hat_Layer_r3 = Head.addChild("Hat_Layer_r3", ModelPartBuilder.create().uv(140, 45).cuboid(-1.0F, -4.0F, -3.0F, 2.0F, 4.0F, 9.0F, new Dilation(0.0F)), ModelTransform.of(2.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.6109F));

		ModelPartData Hat_Layer_r4 = Head.addChild("Hat_Layer_r4", ModelPartBuilder.create().uv(140, 32).cuboid(-1.0F, -4.0F, -3.0F, 2.0F, 4.0F, 9.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.6109F));

		ModelPartData Hat_Layer_r5 = Head.addChild("Hat_Layer_r5", ModelPartBuilder.create().uv(132, 162).cuboid(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 10.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

		ModelPartData Body = Waist.addChild("Body", ModelPartBuilder.create().uv(4, 136).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new Dilation(0.0F))
				.uv(0, 164).cuboid(-4.0F, 0.0F, -2.25F, 8.0F, 12.0F, 5.0F, new Dilation(0.25F)), ModelTransform.pivot(0.0F, -12.0F, 0.0F));

		ModelPartData Right_Arm = Waist.addChild("Right_Arm", ModelPartBuilder.create().uv(160, 0).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(132, 150).cuboid(-3.25F, -2.5F, -2.25F, 4.0F, 7.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(-5.0F, -10.0F, 0.0F));

		ModelPartData Right_Arm_Up = Right_Arm.addChild("Right_Arm_Up", ModelPartBuilder.create().uv(160, 20).cuboid(-1.75F, 0.0F, -1.25F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(150, 150).cuboid(-2.0F, 0.5F, -1.5F, 4.0F, 7.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(-1.25F, 4.0F, -0.75F));

		ModelPartData Right_Arm_Layer_r1 = Right_Arm_Up.addChild("Right_Arm_Layer_r1", ModelPartBuilder.create().uv(120, 161).cuboid(0.0F, -2.0F, -1.0F, 1.0F, 9.0F, 5.0F, new Dilation(0.0F)), ModelTransform.of(-3.5F, 2.5F, -0.75F, 0.0F, -0.7418F, 0.0F));

		ModelPartData Left_Arm = Waist.addChild("Left_Arm", ModelPartBuilder.create().uv(40, 161).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(4, 152).cuboid(-0.75F, -2.5F, -2.25F, 4.0F, 7.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(5.0F, -10.0F, 0.0F));

		ModelPartData Left_Arm_Up = Left_Arm.addChild("Left_Arm_Up", ModelPartBuilder.create().uv(56, 161).cuboid(-2.25F, 0.0F, -1.25F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(22, 152).cuboid(-2.0F, 0.5F, -1.5F, 4.0F, 7.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(1.25F, 4.0F, -0.75F));

		ModelPartData Left_Arm_Layer_r1 = Left_Arm_Up.addChild("Left_Arm_Layer_r1", ModelPartBuilder.create().uv(52, 136).cuboid(-1.0F, -2.0F, -1.0F, 1.0F, 9.0F, 5.0F, new Dilation(0.0F)), ModelTransform.of(3.5F, 2.5F, -0.75F, 0.0F, 0.7418F, 0.0F));

		ModelPartData Right_Leg = main.addChild("Right_Leg", ModelPartBuilder.create().uv(160, 10).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(52, 150).cuboid(-2.75F, 0.25F, -2.25F, 5.0F, 6.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(-1.9F, -12.0F, 0.0F));

		ModelPartData Right_Leg_down = Right_Leg.addChild("Right_Leg_down", ModelPartBuilder.create().uv(72, 161).cuboid(-2.0F, 0.0F, -1.5F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(72, 150).cuboid(-2.75F, 0.25F, -1.75F, 5.0F, 6.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 6.0F, -0.5F));

		ModelPartData Left_Leg = main.addChild("Left_Leg", ModelPartBuilder.create().uv(88, 161).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(92, 150).cuboid(-2.25F, 0.25F, -2.25F, 5.0F, 6.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(1.9F, -12.0F, 0.0F));

		ModelPartData Left_Leg_down = Left_Leg.addChild("Left_Leg_down", ModelPartBuilder.create().uv(104, 161).cuboid(-2.0F, 0.0F, -1.5F, 4.0F, 6.0F, 4.0F, new Dilation(0.0F))
				.uv(112, 150).cuboid(-2.25F, 0.25F, -1.75F, 5.0F, 6.0F, 5.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 6.0F, -0.5F));

		ModelPartData layer = main.addChild("layer", ModelPartBuilder.create().uv(40, 152).cuboid(-1.5F, -8.0F, -1.0F, 3.0F, 8.0F, 0.0F, new Dilation(0.0F))
				.uv(140, 58).cuboid(-6.0F, -8.0F, 0.0F, 12.0F, 8.0F, 0.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -33.0F, 0.0F));

		ModelPartData wing_right = main.addChild("wing_right", ModelPartBuilder.create().uv(66, 0).cuboid(-36.0F, -39.0F, 3.0F, 36.0F, 37.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

		ModelPartData cube_r1 = wing_right.addChild("cube_r1", ModelPartBuilder.create().uv(0, 0).cuboid(-31.0F, -46.0F, -1.0F, 32.0F, 59.0F, 1.0F, new Dilation(0.0F)), ModelTransform.of(-1.0F, -15.0F, 4.0F, 0.0F, 0.2182F, 0.0F));

		ModelPartData wing_right1 = wing_right.addChild("wing_right1", ModelPartBuilder.create(), ModelTransform.pivot(-8.5F, -38.0F, 3.0F));

		ModelPartData cube_r2 = wing_right1.addChild("cube_r2", ModelPartBuilder.create().uv(66, 76).cuboid(-34.4869F, -12.7395F, 0.0F, 36.0F, 37.0F, 0.0F, new Dilation(0.0F)), ModelTransform.of(-0.1325F, -0.5228F, 0.25F, 0.0F, 0.0F, 0.5672F));

		ModelPartData wing_left = main.addChild("wing_left", ModelPartBuilder.create().uv(66, 38).cuboid(0.0F, -39.0F, 3.0F, 36.0F, 37.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

		ModelPartData cube_r3 = wing_left.addChild("cube_r3", ModelPartBuilder.create().uv(0, 60).cuboid(-1.0F, -46.0F, -1.0F, 32.0F, 59.0F, 1.0F, new Dilation(0.0F)), ModelTransform.of(1.0F, -15.0F, 4.0F, 0.0F, -0.2182F, 0.0F));

		ModelPartData wing_left1 = wing_left.addChild("wing_left1", ModelPartBuilder.create(), ModelTransform.pivot(14.6325F, -31.5227F, 3.25F));

		ModelPartData cube_r4 = wing_left1.addChild("cube_r4", ModelPartBuilder.create().uv(138, 76).cuboid(-1.3126F, -12.3423F, -1.0F, 36.0F, 37.0F, 0.0F, new Dilation(0.0F)), ModelTransform.of(-6.3825F, -7.2273F, 1.0F, 0.0F, 0.0F, -0.5672F));

		ModelPartData weapon = main.addChild("weapon", ModelPartBuilder.create(), ModelTransform.of(-14.7974F, -30.9908F, 0.1973F, 1.5727F, 0.0436F, -1.5271F));

		ModelPartData cube_r5 = weapon.addChild("cube_r5", ModelPartBuilder.create().uv(138, 113).cuboid(-1.0F, -24.0F, -1.0F, 36.0F, 37.0F, 0.0F, new Dilation(0.0F)), ModelTransform.of(-7.8789F, -4.1032F, -1.6303F, -0.1128F, -0.1863F, -0.6884F));
		return TexturedModelData.of(modelData, 256, 256);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
		main.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart getPart() {
		return this.main;
	}

	@Override
	public void setAngles(GreedyEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		this.Head.yaw = headYaw * (float) (Math.PI / 180.0);
		this.Head.pitch = -headPitch * (float) (Math.PI / 180.0);

		this.animateMovement(GreedyEntityModelAnimation.walk0, limbAngle, limbDistance, 2.0F, 2.5F);
		this.updateAnimation(entity.SPAWN_ANI, GreedyEntityModelAnimation.on_summon, animationProgress, 1.0F);
		this.updateAnimation(entity.BREAK_GROUND_ANI, GreedyEntityModelAnimation.break_ground, animationProgress, 1.0F);
		this.updateAnimation(entity.PIERCE_ANI, GreedyEntityModelAnimation.pierce, animationProgress, 1.0F);
		this.updateAnimation(entity.HIT_ANI, GreedyEntityModelAnimation.hit, animationProgress, 1.0F);
		this.updateAnimation(entity.SUPPRESS_ANI, GreedyEntityModelAnimation.suppress, animationProgress, 1.0F);
		this.updateAnimation(entity.PRESS_ANI, GreedyEntityModelAnimation.press, animationProgress, 1.0F);
		this.updateAnimation(entity.SWORD_STAB_ANI, GreedyEntityModelAnimation.sword_stab, animationProgress, 1.0F);
		this.updateAnimation(entity.SWORD_SHOCK_ANI, GreedyEntityModelAnimation.sword_shock, animationProgress, 1.0F);
		this.updateAnimation(entity.HOLY_1_ANI, GreedyEntityModelAnimation.holy2, animationProgress, 1.0F);
		this.updateAnimation(entity.LOOT_ANI, GreedyEntityModelAnimation.loot, animationProgress, 1.0F);
		this.updateAnimation(entity.STATUE_ANI, GreedyEntityModelAnimation.statue, animationProgress, 1.0F);
		this.updateAnimation(entity.IDLE1_ANI, GreedyEntityModelAnimation.idle1, animationProgress, 1.0F);
		this.updateAnimation(entity.IDLE2_ANI, GreedyEntityModelAnimation.idle2, animationProgress, 1.0F);
		this.updateAnimation(entity.IDLE3_ANI, GreedyEntityModelAnimation.idle3, animationProgress, 1.0F);
		this.updateAnimation(entity.DEATH_ANI, GreedyEntityModelAnimation.on_death, animationProgress, 1.0F);


	}
}