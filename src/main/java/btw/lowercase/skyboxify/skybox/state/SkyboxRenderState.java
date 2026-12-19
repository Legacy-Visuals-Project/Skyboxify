package btw.lowercase.skyboxify.skybox.state;

import btw.lowercase.skyboxify.utils.CommonUtils;
import net.minecraft.client.world.ClientWorld;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SkyboxRenderState {
    public long dayTime;
    public float skyAngle;
    public float thunderLevel;
    public float rainLevel;
    public int dimension;

    public void extract(final ClientWorld world, final float tickDelta) {
        this.dayTime = world.getTimeOfDay();
        this.skyAngle = world.getTimeOfDay(tickDelta);

        this.thunderLevel = world.getThunder(tickDelta);
        this.rainLevel = world.getRain(tickDelta);
        if (this.rainLevel > 0.0F) {
            this.thunderLevel /= this.rainLevel;
        }

        this.dimension =
                //? >=1.12.2 {
                world.dimension.getType().getId();
        //?} else {
        /*world.dimension.getId();
         *///?}
    }

    public Quaternionf rotationQuaternion(final Vector3f axis, final float speed) {
        float angleDayStart = 0.0F;
        if (speed != (float) Math.round(speed)) {
            final long currentWorldDay = (this.dayTime + 18000L) / 24000L;
            final float currentAngle = (float) currentWorldDay * (speed % 1.0F);
            angleDayStart = currentAngle % 1.0F;
        }

        return CommonUtils.rotationQuaternion(axis, 360.0F * (angleDayStart + this.skyAngle * speed));
    }
}