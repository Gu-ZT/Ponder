package net.createmod.catnip.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

public class StitchedSprite {
	private static final Map<Identifier, List<StitchedSprite>> ALL = new HashMap<>();

	protected final Identifier atlasLocation;
	protected final Identifier location;
	@Nullable
	protected TextureAtlasSprite sprite;

	public StitchedSprite(Identifier atlas, Identifier location) {
		this.atlasLocation = atlas;
		this.location = location;
		ALL.computeIfAbsent(atlasLocation, $ -> new ArrayList<>()).add(this);
	}

	public StitchedSprite(Identifier location) {
		this(TextureAtlas.LOCATION_BLOCKS, location);
	}

	public static void onTextureStitchPost(TextureAtlas atlas) {
		afterAtlasStitch(atlas);
	}

	public static void afterAtlasStitch(TextureAtlas atlas) {
		Identifier atlasId = atlas.location();
		List<StitchedSprite> sprites = ALL.get(atlasId);
		if (sprites != null) {
			for (StitchedSprite sprite : sprites) {
				sprite.loadSprite(atlas);
			}
		}
	}

	protected void loadSprite(TextureAtlas atlas) {
		sprite = atlas.getSprite(location);
	}

	public Identifier getAtlasLocation() {
		return atlasLocation;
	}

	public Identifier getAtlasIdentifier() {
		return atlasLocation;
	}

	public Identifier getLocation() {
		return location;
	}

	public Identifier getId() {
		return location;
	}

	public TextureAtlasSprite get() {
		if (sprite == null) {
			Minecraft mc = Minecraft.getInstance();
			if (mc != null && mc.getAtlasManager() != null) {
				TextureAtlas atlas = mc.getAtlasManager().getAtlasOrThrow(atlasLocation);
				loadSprite(atlas);
			}
		}
		return sprite;
	}
}
