package org.firstinspires.ftc.teamcode.opmodes;

public class util {
    public static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
