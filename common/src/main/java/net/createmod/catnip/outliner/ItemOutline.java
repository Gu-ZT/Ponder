package net.createmod.catnip.outliner;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.render.SubmitNodeSuperRenderTypeBuffer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ItemOutline extends Outline {
	protected final Vec3 pos;
	protected final ItemStack stack;

	public ItemOutline(Vec3 pos, ItemStack stack) {
		this.pos = pos;
		this.stack = stack;
	}

	@Override
	public void render(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, float pt) {
		if (stack.isEmpty())
			return;
		if (!(buffer instanceof SubmitNodeSuperRenderTypeBuffer submitBuffer))
			return;

		ItemStackRenderState renderState = new ItemStackRenderState();
		Minecraft.getInstance()
			.getItemModelResolver()
			.updateForTopItem(renderState, stack, ItemDisplayContext.FIXED, null, null, 0);
		if (renderState.isEmpty())
			return;

		ms.pushPose();
		ms.translate(pos.x - camera.x, pos.y - camera.y, pos.z - camera.z);
		renderState.submit(ms, submitBuffer.getCollector(), params.lightmap, OverlayTexture.NO_OVERLAY, 0);
		ms.popPose();
	}
}
