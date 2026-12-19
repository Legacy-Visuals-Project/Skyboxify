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

import btw.lowercase.skyboxify.skybox.renderer.SkyExtractor;
import net.minecraft.client.world.ClientWorld;
import net.ornithemc.osl.core.api.events.Event;

public final class SkyEvents {
    public static final Event<Extraction> EXTRACTION = Event.of(callbacks -> (renderer, world, tickDelta) -> {
        for (final Extraction extraction : callbacks) {
            extraction.accept(renderer, world, tickDelta);
        }
    });

    @FunctionalInterface
    public interface Extraction {
        void accept(final SkyExtractor renderer, final ClientWorld world, final float tickDelta);
    }

    public static final Event<EndSky> END_SKY_AFTER = Event.of(callbacks -> (renderer) -> {
        for (final EndSky endSky : callbacks) {
            endSky.accept(renderer);
        }
    });

    @FunctionalInterface
    public interface EndSky {
        void accept(final SkyExtractor renderer);
    }

    public static final Event<SunMoonStars> SUN_MOON_STARS = Event.of(callbacks -> (renderer, client) -> {
        for (final SunMoonStars sunMoonStars : callbacks) {
            if (!sunMoonStars.accept(renderer, client)) {
                return false;
            }
        }

        return true;
    });

    @FunctionalInterface
    public interface SunMoonStars {
        boolean accept(final SkyExtractor renderer, final boolean isInNether);
    }

    public static final Event<Celestial> CELESTIAL = Event.of(callbacks -> (type) -> {
        for (final Celestial celestial : callbacks) {
            if (!celestial.accept(type)) {
                return false;
            }
        }

        return true;
    });

    @FunctionalInterface
    public interface Celestial {
        boolean accept(final CelestialType type);
    }

    public enum CelestialType {
        SUN,
        MOON,
        STARS
    }

    public static final Event<SkyDisc> SKY_DISC = Event.of(callbacks -> (type) -> {
        for (final SkyDisc skyDisc : callbacks) {
            if (!skyDisc.accept(type)) {
                return false;
            }
        }

        return true;
    });

    @FunctionalInterface
    public interface SkyDisc {
        boolean accept(final DiscType type);
    }

    public enum DiscType {
        TOP,
        VOID,
        BOTTOM
    }
}