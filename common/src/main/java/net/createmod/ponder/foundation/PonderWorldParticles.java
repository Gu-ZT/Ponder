package net.createmod.ponder.foundation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ElderGuardianParticleGroup;
import net.minecraft.client.particle.ItemPickupParticleGroup;
import net.minecraft.client.particle.NoRenderParticleGroup;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;

public class PonderWorldParticles {

	private static final List<ParticleRenderType> RENDER_ORDER = List.of(
		ParticleRenderType.SINGLE_QUADS,
		ParticleRenderType.ITEM_PICKUP,
		ParticleRenderType.ELDER_GUARDIANS
	);

	private final ParticlesRenderState particlesRenderState = new ParticlesRenderState();
	private final Map<ParticleRenderType, ParticleGroup<?>> particles = new IdentityHashMap<>();
	private final Queue<Particle> particlesToAdd = new ArrayDeque<>();
	private final Object2IntOpenHashMap<ParticleLimit> trackedParticleCounts = new Object2IntOpenHashMap<>();
	private final ParticleEngine particleEngine = Minecraft.getInstance().particleEngine;

	PonderLevel world;

	public PonderWorldParticles(PonderLevel world) {
		this.world = world;
	}

	public void addParticle(Particle effect) {
		Optional<ParticleLimit> optional = effect.getParticleLimit();
		if (optional.isPresent()) {
			if (this.hasSpaceInParticleLimit(optional.get())) {
				this.particlesToAdd.add(effect);
				this.updateCount(optional.get(), 1);
			}
		} else {
			this.particlesToAdd.add(effect);
		}
	}

	public void tick() {
		this.particles.forEach((renderType, particleGroup) -> particleGroup.tickParticles());

		Particle particle;
		if (!this.particlesToAdd.isEmpty()) {
			while ((particle = this.particlesToAdd.poll()) != null) {
				if (!this.particles.computeIfAbsent(particle.getGroup(), this::createParticleGroup).add(particle)) {
					particle.getParticleLimit().ifPresent(limit -> this.updateCount(limit, -1));
				}
			}
		}
	}

	private ParticleGroup<?> createParticleGroup(ParticleRenderType type) {
		if (type == ParticleRenderType.ITEM_PICKUP) {
			return new ItemPickupParticleGroup(this.particleEngine);
		} else if (type == ParticleRenderType.ELDER_GUARDIANS) {
			return new ElderGuardianParticleGroup(this.particleEngine);
		} else if (type == ParticleRenderType.NO_RENDER) {
			return new NoRenderParticleGroup(this.particleEngine);
		} else {
			return new QuadParticleGroup(this.particleEngine, type);
		}
	}

	public void extract(ParticlesRenderState state, Frustum frustum, Camera camera, float partialTickTime) {
		for (ParticleRenderType particleType : RENDER_ORDER) {
			ParticleGroup<?> group = this.particles.get(particleType);
			if (group != null && !group.isEmpty()) {
				state.add(group.extractRenderState(frustum, camera, partialTickTime));
			}
		}
		for (Map.Entry<ParticleRenderType, ParticleGroup<?>> entry : this.particles.entrySet()) {
			ParticleRenderType type = entry.getKey();
			if (type == ParticleRenderType.NO_RENDER || RENDER_ORDER.contains(type)) {
				continue;
			}
			ParticleGroup<?> group = entry.getValue();
			if (group != null && !group.isEmpty()) {
				state.add(group.extractRenderState(frustum, camera, partialTickTime));
			}
		}
	}

	public void renderParticles(PoseStack poseStack, SubmitNodeCollector queue, Camera camera,
								CameraRenderState cameraRenderState, float partialTick) {
		extract(particlesRenderState, ParticlesFrustum.INSTANCE, camera, partialTick);
		for (ParticleGroupRenderState groupState : particlesRenderState.particles) {
			if (groupState instanceof QuadParticleRenderState quadState) {
				if (quadState.isEmpty()) {
					continue;
				}
				for (SingleQuadParticle.Layer layer : quadState.layers()) {
					ParticleQuadRecorder recorder = new ParticleQuadRecorder();
					quadState.buildLayer(layer, recorder);
					List<ParticleVertex> vertices = recorder.finish();
					if (vertices.isEmpty()) {
						continue;
					}
					RenderType renderType = layer.translucent()
						? RenderTypes.entityTranslucent(layer.textureAtlasLocation())
						: RenderTypes.entityCutout(layer.textureAtlasLocation());
					queue.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
						Matrix4f mat = pose.pose();
						Matrix3f normalMat = pose.normal();
						Vector4f pos = new Vector4f();
						Vector3f normal = new Vector3f(0f, 1f, 0f).mul(normalMat);
						if (normal.lengthSquared() > 1e-6f) {
							normal.normalize();
						} else {
							normal.set(0f, 1f, 0f);
						}
						for (ParticleVertex v : vertices) {
							pos.set(v.x, v.y, v.z, 1.0f).mul(mat);
							consumer.addVertex(pos.x(), pos.y(), pos.z())
								.setColor(v.color)
								.setUv(v.u, v.v)
								.setOverlay(OverlayTexture.NO_OVERLAY)
								.setLight(v.light)
								.setNormal(normal.x(), normal.y(), normal.z());
						}
					});
				}
			} else {
				groupState.submit(queue, cameraRenderState);
			}
		}
		particlesRenderState.reset();
	}

	protected void updateCount(ParticleLimit limit, int count) {
		this.trackedParticleCounts.addTo(limit, count);
	}

	private boolean hasSpaceInParticleLimit(ParticleLimit limit) {
		return this.trackedParticleCounts.getInt(limit) < limit.limit();
	}

	public void clearEffects() {
		this.particles.clear();
		this.particlesToAdd.clear();
		this.trackedParticleCounts.clear();
	}

	public static class ParticlesFrustum extends Frustum {
		public static final Frustum INSTANCE = new ParticlesFrustum();

		private ParticlesFrustum() {
			super(new Matrix4f(), new Matrix4f());
		}

		@Override
		public boolean pointInFrustum(double x, double y, double z) {
			return true;
		}
	}

	private static final class ParticleVertex {
		final float x, y, z;
		float u, v;
		int color = 0xFFFFFFFF;
		int light = LightCoordsUtil.FULL_BRIGHT;

		ParticleVertex(float x, float y, float z) {
			this.x = x;
			this.y = y;
			this.z = z;
		}
	}

	private static final class ParticleQuadRecorder implements VertexConsumer {
		private final List<ParticleVertex> vertices = new ArrayList<>();
		private ParticleVertex current;

		private void commitCurrent() {
			if (current != null) {
				vertices.add(current);
				current = null;
			}
		}

		List<ParticleVertex> finish() {
			commitCurrent();
			return List.copyOf(vertices);
		}

		@Override
		public VertexConsumer addVertex(float x, float y, float z) {
			commitCurrent();
			current = new ParticleVertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer setColor(int r, int g, int b, int a) {
			if (current != null) {
				current.color = ARGB.color(a, r, g, b);
			}
			return this;
		}

		@Override
		public VertexConsumer setColor(int color) {
			if (current != null) {
				current.color = color;
			}
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v) {
			if (current != null) {
				current.u = u;
				current.v = v;
			}
			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v) {
			if (current != null) {
				current.light = (u & 0xFFFF) | ((v & 0xFFFF) << 16);
			}
			return this;
		}

		@Override
		public VertexConsumer setUv3(float u, float v) {
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z) {
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width) {
			return this;
		}
	}

}
