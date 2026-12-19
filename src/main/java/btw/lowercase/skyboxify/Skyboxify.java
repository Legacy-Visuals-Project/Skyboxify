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

package btw.lowercase.skyboxify;

import btw.lowercase.skyboxify.api.SkyboxifyApi;
import btw.lowercase.skyboxify.api.SkyboxifyImpl;
import btw.lowercase.skyboxify.config.SkyboxifyConfig;
import btw.lowercase.skyboxify.skybox.SkyEvents;
import btw.lowercase.skyboxify.skybox.SkyboxManager;
import btw.lowercase.skyboxify.utils.CommonUtils;
import btw.lowercase.skyboxify.utils.Id;
import net.minecraft.client.render.platform.GlStateManager;
import net.ornithemc.osl.lifecycle.api.client.ClientWorldEvents;

public final class Skyboxify {
    public static Id locationOrNull(final String path) {
        return Id.fromNamespaceAndPath(SkyboxifyInfo.MOD_ID, path);
    }

    public static void initialize() {
        final SkyboxifyApi impl = SkyboxifyImpl.getInstance();
        impl.getConfig().load();

        final SkyboxManager skyboxManager = impl.getSkyboxManager();
        final SkyboxifyConfig config = impl.getConfig();
        ClientWorldEvents.TICK_END.register(skyboxManager::tick);

        SkyEvents.SKY_DISC.register(it -> !config.enabled.isEnabled() || config.renderSky.isEnabled());

        SkyEvents.CELESTIAL.register(type -> {
            if (config.enabled.isEnabled()) {
                if (!config.renderSunMoon.isEnabled() && (type == SkyEvents.CelestialType.SUN || type == SkyEvents.CelestialType.MOON)) {
                    return false;
                }

                if (skyboxManager.isEnabled() && type == SkyEvents.CelestialType.STARS) {
                    return config.renderStars.isEnabled();
                }
            }

            return true;
        });

        SkyEvents.EXTRACTION.register((renderer, level, tickDelta) -> {
            if (skyboxManager.isEnabled()) {
                final int dimensionId =
                        //? >=1.12.2 {
                        level.dimension.getType().getId();
                //?} else {
                /*level.dimension.getId();
                 *///?}
                skyboxManager.extract(renderer, level, dimensionId == CommonUtils.END ? 0.0F : tickDelta);
            }
        });

        SkyEvents.END_SKY_AFTER.register((renderer) -> {
            if (skyboxManager.isEnabled()) {
                renderer.endFrame();

                // Restore
                GlStateManager.depthMask(true);
            }
        });

        SkyEvents.SUN_MOON_STARS.register((renderer, isInNether) -> {
            if (skyboxManager.isEnabled()) {
                renderer.endFrame();
                if (isInNether) {
                    return false;
                } else {
                    // Restore
                    GlStateManager.enableBlend();
                    GlStateManager.depthMask(false);
                }
            }

            return true;
        });
    }
}
