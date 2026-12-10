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

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class SkyEvents {
    //? >=1.21.4 <1.21.9 {
    /*public static final Event<SunriseSunsetAfter> SUNRISE_SUNSET_AFTER = EventFactory.createArrayBacked(SunriseSunsetAfter.class, callbacks -> (bufferSource) -> {
        for (final SunriseSunsetAfter sunriseSunsetAfter : callbacks) {
            sunriseSunsetAfter.accept(bufferSource);
        }
    });

    @FunctionalInterface
    public interface SunriseSunsetAfter {
        void accept(final net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource);
    }*///?}

    public static final Event<Celestial> CELESTIAL = EventFactory.createArrayBacked(Celestial.class, callbacks -> (type) -> {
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

    public static final Event<SkyDisc> SKY_DISC = EventFactory.createArrayBacked(SkyDisc.class, callbacks -> (type) -> {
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
        OCCLUDER,
        BOTTOM
    }
}
