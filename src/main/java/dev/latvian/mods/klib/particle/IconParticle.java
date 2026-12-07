package dev.latvian.mods.klib.particle;

import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.icon.renderer.IconRenderer;
import dev.latvian.mods.klib.icon.renderer.IconWorldExactContext;
import dev.latvian.mods.klib.icon.renderer.LevelIconRenderState;
import dev.latvian.mods.klib.math.KMath;
import dev.latvian.mods.klib.render.Submittable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class IconParticle extends CustomParticle {
	private final IconParticleOptions options;
	private final LevelIconRenderState state;

	public IconParticle(IconParticleOptions options, ClientLevel level, double x, double y, double z, double vx, double vy, double vz, RandomSource random) {
		super(level, x, y, z);
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.options = options;
		setLifetime(Math.max(1, Math.abs(options.lifespan())));
		this.gravity = options.gravity();
		this.state = new LevelIconRenderState();
	}

	@Override
	@Nullable
	public Submittable extract(Frustum frustum, Camera camera, Vec3 cameraPos, float delta) {
		if (options.icon() == Icon.EMPTY) {
			return null;
		}

		var iconState = IconRenderer.extract(options.icon(), new IconWorldExactContext(
			Minecraft.getInstance(),
			cameraPos,
			delta,
			255,
			null
		));

		if (iconState == null) {
			return null;
		}

		iconState.light = getLightCoords(delta);
		iconState.outlineColor = options.outlineColor().argb();

		state.icon = iconState;
		state.x = KMath.lerp(delta, xo, x);
		state.y = KMath.lerp(delta, yo, y);
		state.z = KMath.lerp(delta, zo, z);
		state.rotation = camera.rotation();
		state.scale = options.scale();
		return state;
	}
}
