package com.nekoadventure.impl.entity.model.boss;

import com.nekoadventure.impl.entity.animation.boss.HorusEyeEntityModelAnimation;
import com.nekoadventure.impl.entity.boss.HorusEyeEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

public class HorusEyeEntityModel extends SinglePartEntityModel<HorusEyeEntity> {
	private final ModelPart main;
	private final ModelPart head;
	private final ModelPart bone;
	private final ModelPart bone5;
	private final ModelPart bone3;
	private final ModelPart bone6;
	private final ModelPart bone2;
	private final ModelPart bone7;
	private final ModelPart bone4;
	private final ModelPart bone8;
	private final ModelPart inner_down;
	private final ModelPart inner_up;
	private final ModelPart inner_down_right;
	private final ModelPart down_right3;
	private final ModelPart inner_up_right4;
	private final ModelPart inner_down_left;
	private final ModelPart down_left3;
	private final ModelPart inner_up_left4;
	private final ModelPart inner_up_right;
	private final ModelPart inner_up_right2;
	private final ModelPart inner_up_right3;
	private final ModelPart inner_up_left;
	private final ModelPart inner_up_left2;
	private final ModelPart inner_up_left3;
	private final ModelPart bone9;
	private final ModelPart bone11;
	private final ModelPart bone13;
	private final ModelPart bone14;
	private final ModelPart bone25;
	private final ModelPart bone28;
	private final ModelPart bone26;
	private final ModelPart bone27;
	private final ModelPart bone10;
	private final ModelPart bone12;
	private final ModelPart bone15;
	private final ModelPart bone16;
	private final ModelPart bone17;
	private final ModelPart bone19;
	private final ModelPart bone18;
	private final ModelPart bone20;
	private final ModelPart bone21;
	private final ModelPart bone24;
	private final ModelPart bone22;
	private final ModelPart bone23;
	public HorusEyeEntityModel(ModelPart root) {
		this.main = root.getChild("main");
		this.head = this.main.getChild("head");
		this.bone = this.main.getChild("bone");
		this.bone5 = this.main.getChild("bone5");
		this.bone3 = this.main.getChild("bone3");
		this.bone6 = this.main.getChild("bone6");
		this.bone2 = this.main.getChild("bone2");
		this.bone7 = this.main.getChild("bone7");
		this.bone4 = this.main.getChild("bone4");
		this.bone8 = this.main.getChild("bone8");
		this.inner_down = this.main.getChild("inner_down");
		this.inner_up = this.main.getChild("inner_up");
		this.inner_down_right = this.main.getChild("inner_down_right");
		this.down_right3 = this.inner_down_right.getChild("down_right3");
		this.inner_up_right4 = this.inner_down_right.getChild("inner_up_right4");
		this.inner_down_left = this.main.getChild("inner_down_left");
		this.down_left3 = this.inner_down_left.getChild("down_left3");
		this.inner_up_left4 = this.inner_down_left.getChild("inner_up_left4");
		this.inner_up_right = this.main.getChild("inner_up_right");
		this.inner_up_right2 = this.inner_up_right.getChild("inner_up_right2");
		this.inner_up_right3 = this.inner_up_right.getChild("inner_up_right3");
		this.inner_up_left = this.main.getChild("inner_up_left");
		this.inner_up_left2 = this.inner_up_left.getChild("inner_up_left2");
		this.inner_up_left3 = this.inner_up_left.getChild("inner_up_left3");
		this.bone9 = this.main.getChild("bone9");
		this.bone11 = this.main.getChild("bone11");
		this.bone13 = this.main.getChild("bone13");
		this.bone14 = this.main.getChild("bone14");
		this.bone25 = this.main.getChild("bone25");
		this.bone28 = this.main.getChild("bone28");
		this.bone26 = this.main.getChild("bone26");
		this.bone27 = this.main.getChild("bone27");
		this.bone10 = this.main.getChild("bone10");
		this.bone12 = this.main.getChild("bone12");
		this.bone15 = this.main.getChild("bone15");
		this.bone16 = this.main.getChild("bone16");
		this.bone17 = this.main.getChild("bone17");
		this.bone19 = this.main.getChild("bone19");
		this.bone18 = this.main.getChild("bone18");
		this.bone20 = this.main.getChild("bone20");
		this.bone21 = this.main.getChild("bone21");
		this.bone24 = this.main.getChild("bone24");
		this.bone22 = this.main.getChild("bone22");
		this.bone23 = this.main.getChild("bone23");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(11.8333F, 3.3333F, 0.3333F));

		ModelPartData head = main.addChild("head", ModelPartBuilder.create().uv(36, 60).cuboid(-2.0F, -6.0F, -1.0F, 4.0F, 12.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-12.3333F, -5.3333F, 0.1667F));

		ModelPartData bone = main.addChild("bone", ModelPartBuilder.create().uv(0, 52).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(12.6667F, 6.4885F, 0.1667F, 0.0F, 0.0F, 1.0472F));

		ModelPartData bone5 = main.addChild("bone5", ModelPartBuilder.create().uv(56, 52).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-37.3333F, 6.4885F, 0.1667F, 0.0F, 0.0F, -1.0472F));

		ModelPartData bone3 = main.addChild("bone3", ModelPartBuilder.create().uv(28, 56).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(12.6667F, -19.1551F, 0.1667F, 0.0F, 0.0F, -1.0472F));

		ModelPartData bone6 = main.addChild("bone6", ModelPartBuilder.create().uv(56, 56).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-37.3333F, -19.1551F, 0.1667F, 0.0F, 0.0F, 1.0472F));

		ModelPartData bone2 = main.addChild("bone2", ModelPartBuilder.create().uv(0, 16).cuboid(-14.0F, -1.0F, -1.0F, 28.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(11.6667F, 16.4167F, 0.1667F, 0.0F, 0.0F, 2.8362F));

		ModelPartData bone7 = main.addChild("bone7", ModelPartBuilder.create().uv(0, 24).cuboid(-14.0F, -1.0F, -1.0F, 28.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-36.3333F, 16.4167F, 0.1667F, 0.0F, 0.0F, -2.8362F));

		ModelPartData bone4 = main.addChild("bone4", ModelPartBuilder.create(), ModelTransform.of(11.6667F, -29.0833F, 0.1667F, 0.0F, 0.0F, -2.8362F));

		ModelPartData cube_r1 = bone4.addChild("cube_r1", ModelPartBuilder.create().uv(0, 20).cuboid(-14.6014F, -2.9074F, -1.0F, 28.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2182F));

		ModelPartData bone8 = main.addChild("bone8", ModelPartBuilder.create(), ModelTransform.of(-36.3333F, -29.0833F, 0.1667F, 0.0F, 0.0F, 2.8362F));

		ModelPartData cube_r2 = bone8.addChild("cube_r2", ModelPartBuilder.create().uv(0, 28).cuboid(-13.3986F, -2.9074F, -1.0F, 28.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2182F));

		ModelPartData inner_down = main.addChild("inner_down", ModelPartBuilder.create().uv(28, 52).cuboid(-6.0F, -2.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-12.3333F, 4.6667F, 0.1667F));

		ModelPartData inner_up = main.addChild("inner_up", ModelPartBuilder.create().uv(0, 56).cuboid(-6.0F, 0.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-12.3333F, -14.3333F, 0.1667F));

		ModelPartData inner_down_right = main.addChild("inner_down_right", ModelPartBuilder.create(), ModelTransform.pivot(-1.8333F, 11.4167F, 0.1667F));

		ModelPartData down_right3 = inner_down_right.addChild("down_right3", ModelPartBuilder.create().uv(0, 48).cuboid(-6.0F, -2.0F, -1.0F, 19.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(13.0F, -14.75F, 0.0F));

		ModelPartData inner_up_right4 = inner_down_right.addChild("inner_up_right4", ModelPartBuilder.create(), ModelTransform.of(0.4657F, -7.1518F, 0.0F, 0.0F, 0.0F, -1.2217F));

		ModelPartData cube_r3 = inner_up_right4.addChild("cube_r3", ModelPartBuilder.create().uv(60, 16).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7418F));

		ModelPartData inner_down_left = main.addChild("inner_down_left", ModelPartBuilder.create(), ModelTransform.pivot(-22.8333F, 11.4167F, 0.1667F));

		ModelPartData down_left3 = inner_down_left.addChild("down_left3", ModelPartBuilder.create().uv(50, 32).cuboid(-13.0F, -2.0F, -1.0F, 19.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-13.0F, -14.75F, 0.0F));

		ModelPartData inner_up_left4 = inner_down_left.addChild("inner_up_left4", ModelPartBuilder.create(), ModelTransform.of(-0.4657F, -7.1518F, 0.0F, 0.0F, 0.0F, 1.2217F));

		ModelPartData cube_r4 = inner_up_left4.addChild("cube_r4", ModelPartBuilder.create().uv(60, 20).cuboid(-6.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7418F));

		ModelPartData inner_up_right = main.addChild("inner_up_right", ModelPartBuilder.create(), ModelTransform.pivot(-1.8333F, -25.0833F, 0.1667F));

		ModelPartData inner_up_right2 = inner_up_right.addChild("inner_up_right2", ModelPartBuilder.create(), ModelTransform.of(7.0F, 9.0F, 0.0F, 0.0F, 0.0F, 1.2217F));

		ModelPartData cube_r5 = inner_up_right2.addChild("cube_r5", ModelPartBuilder.create().uv(0, 60).cuboid(-11.0603F, 3.2238F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0908F));

		ModelPartData inner_up_right3 = inner_up_right.addChild("inner_up_right3", ModelPartBuilder.create().uv(42, 48).cuboid(-6.0F, 0.0F, -1.0F, 19.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(13.0F, 14.75F, 0.0F));

		ModelPartData inner_up_left = main.addChild("inner_up_left", ModelPartBuilder.create(), ModelTransform.pivot(-22.8333F, -25.0833F, 0.1667F));

		ModelPartData inner_up_left2 = inner_up_left.addChild("inner_up_left2", ModelPartBuilder.create(), ModelTransform.of(-7.0F, 9.0F, 0.0F, 0.0F, 0.0F, -1.2217F));

		ModelPartData cube_r6 = inner_up_left2.addChild("cube_r6", ModelPartBuilder.create().uv(60, 24).cuboid(-0.9397F, 3.2238F, -1.0F, 12.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0908F));

		ModelPartData inner_up_left3 = inner_up_left.addChild("inner_up_left3", ModelPartBuilder.create().uv(50, 36).cuboid(-13.0F, 0.0F, -1.0F, 19.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-13.0F, 14.75F, 0.0F));

		ModelPartData bone9 = main.addChild("bone9", ModelPartBuilder.create().uv(60, 28).cuboid(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(29.5F, 2.0F, 0.0F));

		ModelPartData bone11 = main.addChild("bone11", ModelPartBuilder.create().uv(0, 64).cuboid(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-54.1667F, 2.0F, 0.0F));

		ModelPartData bone13 = main.addChild("bone13", ModelPartBuilder.create().uv(50, 40).cuboid(-7.5F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-66.1667F, -7.0F, 0.0F));

		ModelPartData bone14 = main.addChild("bone14", ModelPartBuilder.create().uv(50, 44).cuboid(-7.5F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(43.5F, -7.0F, 0.0F));

		ModelPartData bone25 = main.addChild("bone25", ModelPartBuilder.create().uv(0, 0).cuboid(-18.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(53.8405F, -23.8233F, 0.0F, 0.0F, 0.0F, -0.1745F));

		ModelPartData bone28 = main.addChild("bone28", ModelPartBuilder.create().uv(0, 12).cuboid(-18.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-78.5071F, -23.8233F, 0.0F, 0.0F, 0.0F, 0.1745F));

		ModelPartData bone26 = main.addChild("bone26", ModelPartBuilder.create().uv(0, 4).cuboid(-18.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(53.8405F, 14.1566F, 0.0F, 0.0F, 0.0F, 0.1745F));

		ModelPartData bone27 = main.addChild("bone27", ModelPartBuilder.create().uv(0, 8).cuboid(-18.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-78.5071F, 14.1566F, 0.0F, 0.0F, 0.0F, -0.1745F));

		ModelPartData bone10 = main.addChild("bone10", ModelPartBuilder.create().uv(56, 60).cuboid(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(29.5F, -14.0F, 0.0F));

		ModelPartData bone12 = main.addChild("bone12", ModelPartBuilder.create().uv(56, 64).cuboid(-3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-54.1667F, -14.0F, 0.0F));

		ModelPartData bone15 = main.addChild("bone15", ModelPartBuilder.create().uv(28, 60).cuboid(-1.0F, -10.5F, -1.0F, 2.0F, 21.0F, 2.0F, new Dilation(0.0F)), ModelTransform.pivot(-11.8333F, -47.8333F, -0.3333F));

		ModelPartData bone16 = main.addChild("bone16", ModelPartBuilder.create().uv(48, 60).cuboid(-1.0F, -6.5F, -1.0F, 2.0F, 13.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-11.8333F, -42.8333F, -0.3333F, 0.0F, 0.0F, 1.5708F));

		ModelPartData bone17 = main.addChild("bone17", ModelPartBuilder.create(), ModelTransform.pivot(12.8811F, -41.1683F, 0.0F));

		ModelPartData cube_r7 = bone17.addChild("cube_r7", ModelPartBuilder.create().uv(18, 64).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-1.8811F, 5.1683F, 0.0F, 0.0F, 0.0F, 0.3491F));

		ModelPartData bone19 = main.addChild("bone19", ModelPartBuilder.create(), ModelTransform.pivot(12.8811F, 28.5016F, 0.0F));

		ModelPartData cube_r8 = bone19.addChild("cube_r8", ModelPartBuilder.create().uv(8, 68).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-1.8811F, -5.1683F, 0.0F, 0.0F, 0.0F, -0.3491F));

		ModelPartData bone18 = main.addChild("bone18", ModelPartBuilder.create(), ModelTransform.pivot(-37.5478F, -41.1683F, 0.0F));

		ModelPartData cube_r9 = bone18.addChild("cube_r9", ModelPartBuilder.create().uv(0, 68).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.8811F, 5.1683F, 0.0F, 0.0F, 0.0F, -0.3491F));

		ModelPartData bone20 = main.addChild("bone20", ModelPartBuilder.create(), ModelTransform.pivot(-37.5478F, 28.5016F, 0.0F));

		ModelPartData cube_r10 = bone20.addChild("cube_r10", ModelPartBuilder.create().uv(56, 68).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.8811F, -5.1683F, 0.0F, 0.0F, 0.0F, 0.3491F));

		ModelPartData bone21 = main.addChild("bone21", ModelPartBuilder.create(), ModelTransform.pivot(35.0347F, -34.2489F, 0.0F));

		ModelPartData cube_r11 = bone21.addChild("cube_r11", ModelPartBuilder.create().uv(0, 32).cuboid(-1.0F, -2.0F, -1.0F, 23.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-10.0347F, 3.2489F, 0.0F, 0.0F, 0.0F, -0.2182F));

		ModelPartData bone24 = main.addChild("bone24", ModelPartBuilder.create(), ModelTransform.pivot(-59.7013F, -34.2489F, 0.0F));

		ModelPartData cube_r12 = bone24.addChild("cube_r12", ModelPartBuilder.create().uv(0, 44).cuboid(-22.0F, -2.0F, -1.0F, 23.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(10.0347F, 3.2489F, 0.0F, 0.0F, 0.0F, 0.2182F));

		ModelPartData bone22 = main.addChild("bone22", ModelPartBuilder.create(), ModelTransform.pivot(35.0347F, 23.5822F, 0.0F));

		ModelPartData cube_r13 = bone22.addChild("cube_r13", ModelPartBuilder.create().uv(0, 36).cuboid(-1.0F, 0.0F, -1.0F, 23.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-10.0347F, -3.2489F, 0.0F, 0.0F, 0.0F, 0.2182F));

		ModelPartData bone23 = main.addChild("bone23", ModelPartBuilder.create(), ModelTransform.pivot(-59.7013F, 23.5822F, 0.0F));

		ModelPartData cube_r14 = bone23.addChild("cube_r14", ModelPartBuilder.create().uv(0, 40).cuboid(-22.0F, 0.0F, -1.0F, 23.0F, 2.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(10.0347F, -3.2489F, 0.0F, 0.0F, 0.0F, -0.2182F));
		return TexturedModelData.of(modelData, 128, 128);
	}

	@Override
	public ModelPart getPart() {
		return this.main;
	}

	@Override
	public void setAngles(HorusEyeEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		this.updateAnimation(entity.ON_SUMMON_ANI, HorusEyeEntityModelAnimation.on_summon, animationProgress, 1.0F);
		this.updateAnimation(entity.BULLET_ANI, HorusEyeEntityModelAnimation.bullet, animationProgress, 1.0F);
		this.updateAnimation(entity.LASER_ANI, HorusEyeEntityModelAnimation.laser, animationProgress, 1.0F);
		this.updateAnimation(entity.SUMMON_SKILL_ANI, HorusEyeEntityModelAnimation.summon, animationProgress, 1.0F);
		this.updateAnimation(entity.PILLAR_ANI, HorusEyeEntityModelAnimation.pillar, animationProgress, 1.0F);
		this.updateAnimation(entity.DIVINE_AUTHORITY_ANI, HorusEyeEntityModelAnimation.divine_authority, animationProgress, 1.0F);
		this.updateAnimation(entity.OTHER_BULLET_ANI, HorusEyeEntityModelAnimation.other_bullet, animationProgress, 1.0F);
		this.updateAnimation(entity.HOLY_LASER_ANI, HorusEyeEntityModelAnimation.holy_laser, animationProgress, 1.0F);
	}
}