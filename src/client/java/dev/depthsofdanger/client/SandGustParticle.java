package dev.depthsofdanger.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A grain of blown sand: fast, nearly horizontal, short-lived. */
public class SandGustParticle extends SingleQuadParticle {
	protected SandGustParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, SpriteSet sprites) {
		super(level, x, y, z, xa, ya, za, sprites.get(level.getRandom()));
		this.xd = xa;
		this.yd = ya;
		this.zd = za;
		this.friction = 0.99F;
		this.gravity = 0.02F;
		this.lifetime = 30 + this.random.nextInt(25);
		this.hasPhysics = true;
		this.quadSize *= 0.6F + this.random.nextFloat() * 0.8F;
		float shade = 0.85F + this.random.nextFloat() * 0.15F;
		this.setColor(0.86F * shade, 0.72F * shade, 0.5F * shade);
		this.alpha = 0.85F;
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
			double xAux, double yAux, double zAux, RandomSource random) {
			return new SandGustParticle(level, x, y, z, xAux, yAux, zAux, this.sprites);
		}
	}
}
