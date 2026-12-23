package com.nekoadventure.impl.entity.model.missile;

import com.nekoadventure.impl.entity.missile.MissileEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class TornadoModel extends SinglePartEntityModel<MissileEntity> {
	private final ModelPart main;
	private final ModelPart ring4;
	private final ModelPart ring5;
	private final ModelPart ring6;
	private final ModelPart ring7;
	private final ModelPart ring8;
	public TornadoModel(ModelPart root) {
		this.main = root.getChild("main");
		this.ring4 = this.main.getChild("ring4");
		this.ring5 = this.main.getChild("ring5");
		this.ring6 = this.main.getChild("ring6");
		this.ring7 = this.main.getChild("ring7");
		this.ring8 = this.main.getChild("ring8");
	}
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData main = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

		ModelPartData ring4 = main.addChild("ring4", ModelPartBuilder.create().uv(0, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, -0.5236F, 0.0F));

		ModelPartData ring5 = main.addChild("ring5", ModelPartBuilder.create().uv(2, 2).cuboid(-1.5F, -3.0F, 0.5F, 3.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(2, 2).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(2, 3).cuboid(-1.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(2, 3).cuboid(0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -3.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

		ModelPartData ring6 = main.addChild("ring6", ModelPartBuilder.create().uv(4, 2).cuboid(-2.0F, -3.0F, 1.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(4, 2).cuboid(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(4, 3).cuboid(-2.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F, new Dilation(0.0F))
		.uv(4, 3).cuboid(1.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -6.0F, 0.0F, 0.0F, -1.0472F, 0.0F));

		ModelPartData ring7 = main.addChild("ring7", ModelPartBuilder.create().uv(1, 10).cuboid(-3.0F, -3.0F, 2.0F, 6.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(1, 10).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(1, 6).cuboid(-3.0F, -3.0F, -2.0F, 1.0F, 3.0F, 4.0F, new Dilation(0.0F))
		.uv(1, 6).cuboid(2.0F, -3.0F, -2.0F, 1.0F, 3.0F, 4.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -9.0F, 0.0F, 0.0F, -1.309F, 0.0F));

		ModelPartData ring8 = main.addChild("ring8", ModelPartBuilder.create().uv(5, 8).cuboid(0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(5, 8).cuboid(-4.0F, -3.0F, 3.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(5, 8).cuboid(0.0F, -3.0F, -4.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(5, 8).cuboid(-4.0F, -3.0F, -4.0F, 4.0F, 3.0F, 1.0F, new Dilation(0.0F))
		.uv(1, 4).cuboid(-4.0F, -3.0F, -3.0F, 1.0F, 3.0F, 6.0F, new Dilation(0.0F))
		.uv(1, 4).cuboid(3.0F, -3.0F, -3.0F, 1.0F, 3.0F, 6.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, -12.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
		return TexturedModelData.of(modelData, 16, 16);
	}
	@Override
	public ModelPart getPart() {
		return this.main;
	}
	@Override
	public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
		main.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
	}
	@Override
	public void setAngles(MissileEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

	}
}