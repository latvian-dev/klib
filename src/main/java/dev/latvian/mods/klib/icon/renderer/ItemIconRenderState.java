package dev.latvian.mods.klib.icon.renderer;

import com.mojang.math.Axis;
import dev.latvian.mods.klib.icon.ItemIcon;
import dev.latvian.mods.klib.render.SubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.jspecify.annotations.Nullable;

public class ItemIconRenderState extends IconRenderState {
	private static final Matrix3f NORMAL_MATRIX = new Matrix3f();

	static {
		NORMAL_MATRIX.rotate(Axis.ZP.rotationDegrees(45F));
		NORMAL_MATRIX.rotate(Axis.YP.rotationDegrees(157.5F));
	}

	public static void draw(ItemIcon icon, IconGuiExtractContext ctx) {
		ctx.graphics().fakeItem(icon.stack(), ctx.x() - 8, ctx.y() - 8);
	}

	public ItemStackRenderState stackRenderState;

	public static IconRenderState extract(Minecraft mc, ItemStack stack, ItemIconRenderState state, @Nullable ItemOwner itemOwner) {
		if (stack.isEmpty()) {
			return null;
		}

		if (state.stackRenderState == null) {
			state.stackRenderState = new ItemStackRenderState();
		}

		mc.getItemModelResolver().updateForTopItem(state.stackRenderState, stack, ItemDisplayContext.GUI, mc.level, itemOwner, 0);

		if (state.stackRenderState.isEmpty()) {
			return null;
		}

		return state;
	}

	@Nullable
	public static IconRenderState extract(ItemIcon icon, ItemIconRenderState state, IconWorldExactContext ctx) {
		return extract(ctx.mc(), icon.stack(), state, ctx.itemOwner());
	}

	@Override
	public void submitIcon(SubmitContext ctx) {
		var ms = ctx.poseStack();
		ms.pushPose();
		ms.scale(1F, 1F, 0.125F);
		ms.last().normal().set(NORMAL_MATRIX);
		stackRenderState.submit(ms, ctx.collector(), light, overlay, outlineColor);
		ms.popPose();
	}
}
