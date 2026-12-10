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

package btw.lowercase.skyboxify.skybox;

import btw.lowercase.skyboxify.api.SkyboxifyApi;
import btw.lowercase.skyboxify.skybox.impl.SkyLayer;
import btw.lowercase.skyboxify.skybox.impl.Skybox;
import btw.lowercase.skyboxify.skybox.renderer.SkyboxRenderer;
import btw.lowercase.skyboxify.skybox.state.SkyboxRenderState;
import com.google.common.base.Preconditions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SkyboxManager {
    private final List<Skybox> loadedSkies = new ArrayList<>();
    private final List<Skybox> activeSkies = new CopyOnWriteArrayList<>();
    private final SkyboxifyApi api;

    public SkyboxManager(final SkyboxifyApi api) {
        this.api = api;
    }

    public void addSkybox(final Skybox skybox) {
        this.loadedSkies.add(Preconditions.checkNotNull(skybox, "Skybox was null"));
        this.registerTextures(skybox);
    }

    @SuppressWarnings("PointlessBooleanExpression")
    private void registerTextures(final Skybox skybox) {
        //~ if >= 26.3 'false' -> 'true'
        final boolean preloadTextures = this.api.getConfig().preloadTextures || true;
        if (preloadTextures) {
            final TextureManager textureManager = Minecraft.getInstance().getTextureManager();
            for (final SkyLayer skyLayer : skybox.layers()) {
                textureManager.getTexture(skyLayer.texture());
            }
        }
    }

    public void clearSkyboxes() {
        this.loadedSkies.forEach(this::releaseTextures);
        this.loadedSkies.clear();
        this.activeSkies.clear();
    }

    private void releaseTextures(final Skybox skybox) {
        final TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        for (final SkyLayer layer : skybox.layers()) {
            textureManager.release(layer.texture());
        }
    }

    public void render(
            final SkyboxRenderer renderer,
            final SkyboxRenderState state
            //? >=26.3
            , final com.mojang.renderpearl.api.commands.RenderPass pass
    ) {
        for (final Skybox skybox : this.activeSkies) {
            skybox.submit(renderer, state);
        }

        renderer.endFrame(
                //? >=26.3
                pass
        );
    }

    public void tick() {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            this.tick(level);
        }
    }

    public void tick(final ClientLevel level) {
        for (final Skybox skybox : this.loadedSkies) {
            skybox.tick(level);
        }

        this.activeSkies.removeIf(optiFineSkybox -> !optiFineSkybox.isActive());
        for (final Skybox skybox : this.loadedSkies) {
            if (!this.activeSkies.contains(skybox) && skybox.isActive()) {
                this.activeSkies.add(skybox);
            }
        }
    }

    public boolean isEnabled() {
        return this.api.getConfig().enabled && !this.activeSkies.isEmpty();
    }

    public List<Skybox> getLoadedSkies() {
        return this.loadedSkies;
    }
}