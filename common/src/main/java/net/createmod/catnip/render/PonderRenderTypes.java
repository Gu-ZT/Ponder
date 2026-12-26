package net.createmod.catnip.render;

import java.util.function.BiFunction;

import net.createmod.ponder.enums.PonderSpecialTextures;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public abstract class PonderRenderTypes {
	private static final RenderType OUTLINE_SOLID = RenderTypes.entitySolid(PonderSpecialTextures.BLANK.getLocation());

	private static final BiFunction<Identifier, Boolean, RenderType> OUTLINE_TRANSLUCENT = Util.memoize((texture, cull) ->
		cull ? RenderTypes.entityTranslucentCull(texture) : RenderTypes.entityTranslucent(texture)
	);

	public static RenderType outlineSolid() {
		return OUTLINE_SOLID;
	}

	public static RenderType outlineTranslucent(Identifier texture, boolean cull) {
		return OUTLINE_TRANSLUCENT.apply(texture, cull);
	}

	public static RenderType fluid() {
		return RenderTypes.translucentMovingBlock();
	}
}
