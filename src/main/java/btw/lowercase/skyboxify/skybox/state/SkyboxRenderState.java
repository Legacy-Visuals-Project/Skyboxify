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

package btw.lowercase.skyboxify.skybox.state;

import com.mojang.math.Axis;
import java.lang.Math;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//? >=1.21.11 {
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.*;
//? } else {
/*import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
*///? }

//? >=1.21.10
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

public class SkyboxRenderState {
    //? >=1.21.10
    public static final RenderStateDataKey<SkyboxRenderState> STATE = RenderStateDataKey.create(() -> "Skybox Render State");

    private long dayTime;
    private float skyAngle;
    private float thunderLevel;
    private float rainLevel;
    private ResourceKey<Level> dimension;

    public void extract(final ClientLevel level, final Camera camera, final float tickDelta) {
        //~ if >=26.1 'getDayTime' -> 'getDefaultClockTime'
        this.dayTime = level.getDefaultClockTime();

        this.skyAngle = this.calculateSkyAngle(level, camera, tickDelta);
        this.thunderLevel = level.getThunderLevel(tickDelta);
        this.rainLevel = level.getRainLevel(tickDelta);
        if (this.rainLevel > 0.0F) {
            this.thunderLevel /= this.rainLevel;
        }

        this.dimension = level.dimension();
    }

    public long dayTime() {
        return this.dayTime;
    }

    public int clampedDayTime() {
        return (int) (this.dayTime % 24000L);
    }

    public float thunderLevel() {
        return this.thunderLevel;
    }

    public float rainLevel() {
        return this.rainLevel;
    }

    public ResourceKey<Level> dimension() {
        return this.dimension;
    }

    public Quaternionf rotationQuaternion(final Vector3f axis, final float speed) {
        float angleDayStart = 0.0F;
        if (speed != (float) Math.round(speed)) {
            final long currentWorldDay = (this.dayTime + 18000L) / 24000L;
            final float currentAngle = (float) currentWorldDay * (speed % 1.0F);
            angleDayStart = currentAngle % 1.0F;
        }

        return Axis.of(axis).rotationDegrees(360.0F * (angleDayStart + this.skyAngle * speed));
    }

    private float calculateSkyAngle(final ClientLevel level, final Camera camera, final float tickDelta) {
        //? if >=1.21.11 {
        return camera.attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, tickDelta) / 360.0F;
        //? } else {
        /*// Patch matching <=1.13.2 to interpolate for 60fps (getTimeOfDay is bugged in 1.14-1.21.10 to not interpolate)
        final double time = (level.dimensionType().fixedTime().orElse(level.dayTime()) % 24000L) + tickDelta;
        final double timeFrac = Mth.frac(time / 24000.0 - 0.25);
        return (float) (timeFrac * 2.0 + (0.5 - Math.cos(timeFrac * Math.PI) / 2.0)) / 3.0F;
        *///? }
    }
}
