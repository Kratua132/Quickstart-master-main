package org.firstinspires.ftc.teamcode.opmodes;


import com.arcrobotics.ftclib.controller.PIDController;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp
public class TestTagCam extends OpMode {
    AprilTagWebcam aprilTagWebcam = new AprilTagWebcam();
    MotorEx turret;

    private PIDController pidController;
    public double turretPower = 0.0;
    public double Tx = 0.0;

    public double Kp = 0.01;
    public double Ki = 0.0;
    public double Kd = 0.0;

    // Manual exposure settings
    private static final int     EXPOSURE_MS_STEP = 1;
    private static final int     GAIN_STEP = 5;
    private int     exposureMS = 1;
    private int     gain = 100;

    @Override
    public void init() {
        aprilTagWebcam.init(hardwareMap, telemetry);
        turret = new MotorEx(hardwareMap, "turret");

        pidController = new PIDController(Kp, Ki, Kd);

        // Wait for the camera to be open
        // and then set the exposure

    }

    @Override
    public void loop() {

        // Gamepad controls for PID tuning
        if (gamepad1.dpad_up) { Kp += 0.001; }
        if (gamepad1.dpad_down) { Kp -= 0.001; }
        if (gamepad1.dpad_left) { Ki -= 0.001; }
        if (gamepad1.dpad_right) { Ki += 0.001; }

        // Gamepad controls for exposure and gain
        if (gamepad1.y) { gain += GAIN_STEP; }
        if (gamepad1.a) { gain -= GAIN_STEP; }
        if (gamepad1.b) { exposureMS += EXPOSURE_MS_STEP; }
        if (gamepad1.x) { exposureMS -= EXPOSURE_MS_STEP; }

        // Clamp the values to valid ranges
        exposureMS = Math.max(1, exposureMS); // Prevent exposure from going below 1
        gain = Math.max(0, gain); // Prevent gain from being negative

        // Set the updated exposure and gain values
        aprilTagWebcam.setManualExposure(exposureMS, gain);


        aprilTagWebcam.update();
        AprilTagDetection targetTag = aprilTagWebcam.getTagBySpecificId(20);

        if (targetTag != null) {
            aprilTagWebcam.displayDetectionTelemetry(targetTag);
            Tx = aprilTagWebcam.Xaxis;
            double pidOut = pidController.calculate(Tx, 0);
            turretPower = Range.clip(pidOut, -0.3, 0.3);
            turret.set(turretPower);
        } else {
            turret.set(0);
        }

        pidController.setPID(Kp, Ki, Kd);

        telemetry.addData("Kp", Kp);
        telemetry.addData("Ki", Ki);

        telemetry.addData("Exposure (ms)", exposureMS);
        telemetry.addData("Gain", gain);

        telemetry.addData("Tx", Tx);
        telemetry.addData("pid", turretPower);
        telemetry.addData("Turret power", turret.motor.getPower());

        telemetry.update();
    }

    @Override
    public void stop() {
        turret.set(0);
        aprilTagWebcam.stop();
    }
}
