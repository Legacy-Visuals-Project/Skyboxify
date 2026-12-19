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

package btw.lowercase.skyboxify.mixins;

import btw.lowercase.skyboxify.api.SkyboxifyImpl;
import btw.lowercase.skyboxify.skybox.SkyEvents;
import btw.lowercase.skyboxify.skybox.renderer.SkyExtractor;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer_SkyEvents {
    @Shadow
    private ClientWorld world;

    @Unique
    private SkyExtractor skyboxify$extractor = null;

    // Setup Renderer
    @Inject(method = "renderSky", at = @At("HEAD"))
    private void skyboxify$setup(final float tickDelta, final int anaglyphRenderPass, final CallbackInfo ci) {
        if (this.skyboxify$extractor == null) {
            this.skyboxify$extractor = new SkyExtractor(Minecraft.getInstance().getRenderTarget());
        }

        SkyEvents.EXTRACTION.invoker().accept(this.skyboxify$extractor, this.world, tickDelta);
    }

    // Top Disc
    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/VertexBuffer;draw(I)V", ordinal = 0))
    private boolean skyboxify$skyDiscEvent$top$vbo(final VertexBuffer instance, final int mode) {
        return SkyEvents.SKY_DISC.invoker().accept(SkyEvents.DiscType.TOP);
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V", ordinal = 0))
    private boolean skyboxify$skyDiscEvent$top(final int list) {
        return SkyEvents.SKY_DISC.invoker().accept(SkyEvents.DiscType.TOP);
    }

    // Render Skyboxes & Modify Sun/Moon/Stars
    @Inject(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/world/WorldRenderer;renderEndSky()V", shift = At.Shift.AFTER))
    private void skyboxify$renderEndSkybox(final float tickDelta, final int anaglyphRenderPass, final CallbackInfo ci) {
        SkyEvents.END_SKY_AFTER.invoker().accept(this.skyboxify$extractor);
    }

    @Unique
    private boolean skyboxify$renderSunMoonStars = true;

    @Inject(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;blendFuncSeparate(Lnet/minecraft/client/render/platform/GlStateManager$SourceFactor;Lnet/minecraft/client/render/platform/GlStateManager$DestFactor;Lnet/minecraft/client/render/platform/GlStateManager$SourceFactor;Lnet/minecraft/client/render/platform/GlStateManager$DestFactor;)V", ordinal = 1))
    private void skyboxify$renderSkyboxes(final float tickDelta, final int anaglyphRenderPass, final CallbackInfo ci) {
        this.skyboxify$renderSunMoonStars = SkyEvents.SUN_MOON_STARS.invoker().accept(this.skyboxify$extractor, this.world.dimension.getType() == DimensionType.NETHER);
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;end()V", ordinal = 1))
    private boolean skyboxify$toggleSun(final Tesselator instance) {
        final boolean shouldRender = SkyEvents.CELESTIAL.invoker().accept(SkyEvents.CelestialType.SUN) && this.skyboxify$renderSunMoonStars;
        if (!shouldRender) {
            instance.getBuffer().end();
        }

        return shouldRender;
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;end()V", ordinal = 2))
    private boolean skyboxify$toggleMoon(final Tesselator instance) {
        final boolean shouldRender = SkyEvents.CELESTIAL.invoker().accept(SkyEvents.CelestialType.MOON) && this.skyboxify$renderSunMoonStars;
        if (!shouldRender) {
            instance.getBuffer().end();
        }

        return shouldRender;
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/VertexBuffer;draw(I)V", ordinal = 1))
    private boolean skyboxify$toggleStars$vbo(final VertexBuffer instance, final int mode) {
        return SkyEvents.CELESTIAL.invoker().accept(SkyEvents.CelestialType.STARS) && this.skyboxify$renderSunMoonStars;
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V", ordinal = 1))
    private boolean skyboxify$toggleStars(final int list) {
        return SkyEvents.CELESTIAL.invoker().accept(SkyEvents.CelestialType.STARS) && this.skyboxify$renderSunMoonStars;
    }

    // Void Disc
    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/VertexBuffer;draw(I)V", ordinal = 2))
    private boolean skyboxify$skyDiscEvent$void$vbo(final VertexBuffer instance, final int mode) {
        return SkyEvents.SKY_DISC.invoker().accept(SkyEvents.DiscType.BOTTOM);
    }

    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V", ordinal = 2))
    private boolean skyboxify$skyDiscEvent$void(final int list) {
        return SkyEvents.SKY_DISC.invoker().accept(SkyEvents.DiscType.BOTTOM);
    }

    // Bottom Blue
    @WrapWithCondition(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V", ordinal = 3))
    private boolean skyboxify$skyDiscEvent$bottom(final int list) {
        return SkyEvents.SKY_DISC.invoker().accept(SkyEvents.DiscType.VOID);
    }

    // Nether Tweak/Patch
    @WrapOperation(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/dimension/Dimension;isNatural()Z"))
    private boolean skyboxify$allowNetherSky(final Dimension instance, final Operation<Boolean> original) {
        if (SkyboxifyImpl.skyboxManager().isEnabled() && this.world.dimension.getType() == DimensionType.NETHER) {
            return true;
        } else {
            return original.call(instance);
        }
    }
}
