/**
 * Skyboxify
 * A skybox mod that allows you to use OptiFine skies in Fabric 1.21+
 * <p>
 * Copyright (C) 2025-2026 lowercasebtw
 * Copyright (C) 2025-2026 Contributors to the project retain their copyright
 * <p>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 * <p>
 * "MINECRAFT" LINKING EXCEPTION TO THE GPL
 */

package btw.lowercase.skyboxify.skybox.impl;

import btw.lowercase.skyboxify.skybox.impl.components.*;
import btw.lowercase.skyboxify.skybox.renderer.Geometry;
import btw.lowercase.skyboxify.skybox.renderer.RenderUniforms;
import btw.lowercase.skyboxify.skybox.renderer.SkyboxRenderer;
import btw.lowercase.skyboxify.skybox.state.SkyboxRenderState;
import btw.lowercase.skyboxify.utils.CommonUtils;
import btw.lowercase.skyboxify.utils.Id;
import btw.lowercase.skyboxify.utils.ParserCodecs;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class SkyLayer {
    private static final Matrix4f DEFAULT_ROTATION = new Matrix4f().rotate(CommonUtils.rotationQuaternion(CommonUtils.Y_AXIS, -90.0F));
    private static final float MIN_ALPHA_ALLOWED = 1.0E-4F;

    public static final Codec<SkyLayer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Id.CODEC.fieldOf("properties").forGetter(SkyLayer::properties),
            Id.CODEC.fieldOf("texture").forGetter(SkyLayer::texture),
            Biomes.CODEC.optionalFieldOf("biomes", Biomes.DEFAULT).forGetter(SkyLayer::biomes),
            Weather.CODEC.optionalFieldOf("weather", Weather.CLEAR).forGetter(SkyLayer::weather),
            Range.CODEC.listOf().optionalFieldOf("heights", ImmutableList.of()).forGetter(SkyLayer::heights),
            Blend.CODEC.optionalFieldOf("blend", Blend.ADD).forGetter(SkyLayer::blend),
            Fade.CODEC.optionalFieldOf("fade", Fade.DEFAULT).forGetter(SkyLayer::fade),
            ParserCodecs.AXIS.optionalFieldOf("axis", CommonUtils.X_AXIS).forGetter(SkyLayer::axis),
            Loop.CODEC.optionalFieldOf("loop", Loop.DEFAULT).forGetter(SkyLayer::loop),
            Codec.BOOL.optionalFieldOf("rotate", true).forGetter(SkyLayer::rotate),
            Codec.FLOAT.optionalFieldOf("speed", 1.0F).forGetter(SkyLayer::speed),
            Codec.INT.optionalFieldOf("transition", 20).forGetter(SkyLayer::transition)
    ).apply(instance, SkyLayer::new));

    private final Id properties;
    private final Id texture;
    private final Biomes biomes;
    private final Weather weather;
    private final List<Range> heights;
    private final Blend blend;
    private final Fade fade;
    private final Vector3f axis;
    private final Loop loop;
    private final boolean rotate;
    private final float speed;
    private final int transition;

    private float alpha = -1.0F;

    public SkyLayer(
            final Id properties,
            final Id texture,
            final Biomes biomes,
            final Weather weather,
            final List<Range> heights,
            final Blend blend,
            final Fade fade,
            final Vector3f axis,
            final Loop loop,
            final boolean rotate,
            final float speed,
            final int transition
    ) {
        this.properties = properties;
        this.texture = texture;
        this.biomes = biomes;
        this.weather = weather;
        this.heights = heights;
        this.blend = blend;
        this.fade = fade;
        this.axis = axis;
        this.loop = loop;
        this.rotate = rotate;
        this.speed = speed;
        this.transition = transition;
    }

    public void submit(final SkyboxRenderer renderer, final SkyboxRenderState state) {
        final float finalAlpha = this.getFinalAlpha(state);
        if (this.isActive(state) && finalAlpha >= MIN_ALPHA_ALLOWED) {
            Matrix4f rotationMatrix;
            if (this.rotate) {
                rotationMatrix = DEFAULT_ROTATION.rotate(state.rotationQuaternion(this.axis, this.speed), new Matrix4f());
            } else {
                rotationMatrix = DEFAULT_ROTATION;
            }

            final SkyboxRenderer.Pipeline pipeline = new SkyboxRenderer.Pipeline(this.blend.getBlendFunction());
            final RenderUniforms uniforms = new RenderUniforms(rotationMatrix, this.blend.getShaderColor(finalAlpha));
            renderer.submit(pipeline, Geometry.DEFAULT, uniforms, this.texture);
        }
    }

    public void tick(final Skybox skybox, final ClientWorld world) {
        if (skybox.isActive()) {
            if (this.biomes.locations().isEmpty() && this.heights.isEmpty()) {
                this.alpha = 1.0F;
            } else if (this.alpha == -1.0F) {
                this.alpha = this.getConditionCheck(world) ? 1.0F : 0.0F;
            } else {
                this.alpha = CommonUtils.calculateConditionAlphaValue(1.0F, 0.0F, this.alpha, this.transition, this.getConditionCheck(world));
            }
        } else {
            this.alpha = -1.0F;
        }
    }

    private float getFinalAlpha(final SkyboxRenderState state) {
        final float weatherAlpha = this.weather.getAlpha(state.rainLevel(), state.thunderLevel());
        final float fadeAlpha = this.fade.getAlpha(state.clampedDayTime());
        return Math.clamp(this.alpha * weatherAlpha * fadeAlpha, 0.0F, 1.0F);
    }

    private boolean getConditionCheck(final ClientWorld world) {
        final Entity cameraEntity = Minecraft.getInstance().getCamera();
        final BlockPos blockPos = cameraEntity != null ? new BlockPos(cameraEntity) : null;
        if (blockPos == null) {
            return false;
        } else if (!this.biomes.locations().isEmpty() && !this.biomes.contains(world.getBiome(blockPos))) {
            return false;
        } else {
            return this.heights == null || this.heights.isEmpty() || Range.contains(this.heights, blockPos.getY());
        }
    }

    public boolean isActive(final SkyboxRenderState state) {
        if (!this.fade.alwaysOn() && CommonUtils.isInTimeInterval(state.clampedDayTime(), this.fade.endOut(), this.fade.startIn())) {
            return false;
        } else if (this.loop.ranges() != null) {
            long adjustedTime = state.dayTime() - (long) this.fade.startIn();
            while (adjustedTime < 0L) {
                adjustedTime += 24000L * this.loop.days();
            }

            final int daysPassed = (int) (adjustedTime / 24000L);
            final int currentDay = daysPassed % this.loop.days();
            return this.loop.ranges().isEmpty() || Range.contains(this.loop.ranges(), currentDay);
        } else {
            return true;
        }
    }

    public Id properties() {
        return this.properties;
    }

    public Id texture() {
        return this.texture;
    }

    public Biomes biomes() {
        return this.biomes;
    }

    public Weather weather() {
        return this.weather;
    }

    public List<Range> heights() {
        return this.heights;
    }

    public Blend blend() {
        return this.blend;
    }

    public Fade fade() {
        return this.fade;
    }

    public Vector3f axis() {
        return this.axis;
    }

    public Loop loop() {
        return this.loop;
    }

    public boolean rotate() {
        return this.rotate;
    }

    public float speed() {
        return this.speed;
    }

    public int transition() {
        return this.transition;
    }
}
