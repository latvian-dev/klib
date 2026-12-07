package dev.latvian.mods.klib.icon.renderer;

import dev.latvian.mods.klib.math.Identity;
import dev.latvian.mods.klib.render.SubmitContext;
import dev.latvian.mods.klib.render.Submittable;
import org.joml.Quaternionfc;

public class LevelIconRenderState implements Submittable {
	public IconRenderState icon = null;
	public double x;
	public double y;
	public double z;
	public Quaternionfc rotation = Identity.QUATERNION;
	public float scale = 1F;

	@Override
	public void submit(SubmitContext ctx) {
		if (icon != null) {
			ctx.push(x, y, z);
			ctx.rotate(rotation);
			ctx.scale(scale);
			icon.submitIcon(ctx);
			ctx.pop();
		}
	}
}
