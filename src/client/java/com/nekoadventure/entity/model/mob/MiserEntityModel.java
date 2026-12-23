package com.nekoadventure.entity.model.mob;

import com.nekoadventure.entity.animation.mob.MiserEntityModelAnimation;
import com.nekoadventure.entity.animation.mob.ScarabBeetleModelAnimation;
import com.nekoadventure.entity.mob.MiserEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

public class MiserEntityModel extends SinglePartEntityModel<MiserEntity> {
	private final ModelPart main;
	private final ModelPart Body;
	private final ModelPart Head;
	private final ModelPart RightArm;
	private final ModelPart LeftArm;
	private final ModelPart RightLeg;
	private final ModelPart LeftLeg;
	public MiserEntityModel(ModelPart root) {
		this.main = root.getChild("main");
		this.Body = this.main.getChild("Body");
		this.Head = this.main.getChild("Head");
		this.RightArm = this.main.getChild("RightArm");
		this.LeftArm = this.main.getChild("LeftArm");
		this.RightLeg = this.main.getChild("RightLeg");
		this.LeftLeg = this.main.getChild("LeftLeg");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

		ModelPartData Body = main.addChild("Body", ModelPartBuilder.create().uv(16, 16).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -24.0F, 0.0F));

		ModelPartData cube_r1 = Body.addChild("cube_r1", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(2.0F, 5.0F, 4.0F, 0.2336F, 0.7883F, -0.1837F));

		ModelPartData cube_r2 = Body.addChild("cube_r2", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, 7.0F, 4.0F, 0.6699F, 0.7883F, -0.1837F));

		ModelPartData cube_r3 = Body.addChild("cube_r3", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, 11.0F, 4.0F, 0.9804F, 0.1208F, 0.466F));

		ModelPartData cube_r4 = Body.addChild("cube_r4", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, 11.0F, 1.0F, 0.9804F, 0.1208F, 0.466F));

		ModelPartData cube_r5 = Body.addChild("cube_r5", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 4.0F, 0.0F, 0.5534F, 0.8637F, -0.3418F));

		ModelPartData cube_r6 = Body.addChild("cube_r6", ModelPartBuilder.create().uv(4, 34).cuboid(1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-3.0F, 4.0F, 0.0F, 0.9252F, 0.4064F, 0.2571F));

		ModelPartData cube_r7 = Body.addChild("cube_r7", ModelPartBuilder.create().uv(0, 32).cuboid(-1.0F, -4.0F, -1.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 7.0F, 0.0F, 0.8816F, 0.4064F, 0.2571F));

		ModelPartData Head = main.addChild("Head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, -24.0F, 0.0F));

		ModelPartData cube_r8 = Head.addChild("cube_r8", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(2.0F, -1.0F, -3.0F, 0.1706F, 1.4929F, -1.4377F));

		ModelPartData cube_r9 = Head.addChild("cube_r9", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(-1.0F, 1.0F, -3.0F, 0.8427F, 0.856F, -0.1267F));

		ModelPartData cube_r10 = Head.addChild("cube_r10", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(-1.0F, -3.0F, -1.0F, 1.3663F, 0.856F, -0.1267F));

		ModelPartData cube_r11 = Head.addChild("cube_r11", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(-3.0F, 0.0F, -1.0F, 1.4268F, 0.3828F, -0.0255F));

		ModelPartData cube_r12 = Head.addChild("cube_r12", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, -2.0F, 1.0F, 1.5361F, 0.4064F, 0.2571F));

		ModelPartData cube_r13 = Head.addChild("cube_r13", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(-2.0F, 0.0F, -1.0F, 0.8816F, 0.4064F, 0.2571F));

		ModelPartData cube_r14 = Head.addChild("cube_r14", ModelPartBuilder.create().uv(1, 33).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 3.0F, new Dilation(0.0F)), ModelTransform.of(3.0F, -6.0F, -2.0F, 0.8816F, 0.4064F, 0.2571F));

		ModelPartData RightArm = main.addChild("RightArm", ModelPartBuilder.create().uv(40, 16).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(-5.0F, -22.0F, 0.0F));

		ModelPartData cube_r15 = RightArm.addChild("cube_r15", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-2.25F, 2.15F, -3.0F, -0.9453F, 0.5246F, -0.2839F));

		ModelPartData cube_r16 = RightArm.addChild("cube_r16", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-2.25F, -0.75F, 0.0F, -0.9453F, 0.5246F, -0.2839F));

		ModelPartData cube_r17 = RightArm.addChild("cube_r17", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-1.25F, -2.0F, 0.0F, -2.4289F, 0.5246F, -0.2839F));

		ModelPartData cube_r18 = RightArm.addChild("cube_r18", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-1.25F, 7.0F, 0.0F, -2.3243F, 0.6825F, -0.1005F));

		ModelPartData cube_r19 = RightArm.addChild("cube_r19", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-1.25F, 6.0F, -1.0F, 2.6499F, 0.6825F, -0.1005F));

		ModelPartData LeftArm = main.addChild("LeftArm", ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F)).mirrored(false), ModelTransform.pivot(5.0F, -22.0F, 0.0F));

		ModelPartData RightLeg = main.addChild("RightLeg", ModelPartBuilder.create().uv(0, 16).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F)), ModelTransform.pivot(-1.9F, -12.0F, 0.0F));

		ModelPartData LeftLeg = main.addChild("LeftLeg", ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F)).mirrored(false), ModelTransform.pivot(1.9F, -12.0F, 0.0F));

		ModelPartData cube_r20 = LeftLeg.addChild("cube_r20", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.35F, 2.25F, -1.0F, 1.7754F, 1.2885F, -0.2398F));

		ModelPartData cube_r21 = LeftLeg.addChild("cube_r21", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-0.4F, 3.5F, -2.0F, 2.3862F, 1.2885F, -0.2398F));

		ModelPartData cube_r22 = LeftLeg.addChild("cube_r22", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(-0.4F, 7.5F, -2.0F, 1.9507F, 0.9921F, -0.7125F));

		ModelPartData cube_r23 = LeftLeg.addChild("cube_r23", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.6F, 7.5F, -2.0F, 2.4743F, 0.9921F, -0.7125F));

		ModelPartData cube_r24 = LeftLeg.addChild("cube_r24", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.6F, 4.25F, -2.0F, -2.6302F, 1.0557F, 0.6154F));

		ModelPartData cube_r25 = LeftLeg.addChild("cube_r25", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.6F, 9.0F, -1.0F, -2.1502F, 1.0557F, 0.6154F));

		ModelPartData cube_r26 = LeftLeg.addChild("cube_r26", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.6F, 4.0F, -1.0F, -2.6302F, 1.0557F, 0.6154F));

		ModelPartData cube_r27 = LeftLeg.addChild("cube_r27", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.6F, 0.0F, 0.0F, 2.8903F, 1.1113F, -0.2364F));

		ModelPartData cube_r28 = LeftLeg.addChild("cube_r28", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.85F, 3.0F, 2.0F, 2.999F, 0.6825F, -0.1005F));

		ModelPartData cube_r29 = LeftLeg.addChild("cube_r29", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.85F, 8.0F, 2.0F, 2.3445F, 0.6825F, -0.1005F));

		ModelPartData cube_r30 = LeftLeg.addChild("cube_r30", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.85F, 6.0F, 2.0F, -2.717F, 0.6825F, -0.1005F));

		ModelPartData cube_r31 = LeftLeg.addChild("cube_r31", ModelPartBuilder.create().uv(2, 34).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(1.85F, 1.0F, -1.0F, 2.6499F, 0.6825F, -0.1005F));
		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public ModelPart getPart() {
		return this.main;
	}

	@Override
	public void setAngles(MiserEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);
		this.animateMovement(MiserEntityModelAnimation.walk,limbAngle,limbDistance,2f,2.5f);
		this.Head.yaw = headYaw * (float) (Math.PI / 180.0);
		this.Head.pitch = headPitch * (float) (Math.PI / 180.0);
	}
}