package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class flyWheel {

    private static flyWheel instance;

    // Target velocity
    public static final double TARGET_VELOCITY = 1500;

    // Hardware
    public MotorEx flywheel;

    // PIDF controller (your custom)
    private Controller controller;

    // Inputs
    private final HardwareMap hardwareMap;
    private final Gamepad gamepad1;

    // State
    private boolean shooterOn = false;
    private boolean prevRB = false;

    // Telemetry
    public TelemetryManager telemetryM;

    // Measured
    public double curvelo;
    public double power;

    private flyWheel(HardwareMap hardwareMap, Gamepad gamepad1) {
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;
    }

    public void init() {
        flywheel = new MotorEx(hardwareMap, "flywheel");

        controller = new Controller(
                0.1,    // Kp
                0.0,    // Ki
                0.05,   // Kd
                0.01,   // Kf
                1.0,    // baseSpeed
                0       // errorTolerance
        );

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    public void shootAuto() {
        flywheel.set(1);
    }

    public void stop() {
        flywheel.stopMotor();
    }

    public void loop() {

        if (gamepad1.right_bumper && !prevRB) {
            shooterOn = !shooterOn;
        }
        prevRB = gamepad1.right_bumper;

        curvelo = flywheel.getVelocity();

        if (shooterOn) {
            power = controller.Calculate(TARGET_VELOCITY, curvelo);
            flywheel.set(-power);
        } else {
            flywheel.stopMotor();
        }

        telemetryM.debug("curvelo", curvelo);
        telemetryM.debug("shooterOn", shooterOn);
        telemetryM.update();
    }


    public static flyWheel getInstance(HardwareMap hardwareMap, Gamepad gamepad1) {
        if (instance == null) {
            instance = new flyWheel(hardwareMap, gamepad1);
        }
        return instance;
    }

    public static flyWheel getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "flyWheel subsystem not initialized. Call getInstance(hardwareMap, gamepad1) first."
            );
        }
        return instance;
    }
}
