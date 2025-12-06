package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.controller.PIDController;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.bylazar.telemetry.TelemetryManager;



public class flyWheel {
    public TelemetryManager telemetryM;

    public double power;

    public double curvelo;
    int velocity = 1500;
    Controller controller;
    public MotorEx flywheel;
    private static flyWheel instance;
    private final HardwareMap hardwareMap;
    private final Gamepad gamepad1;
    boolean shooterOn = false;
    boolean prevRB = false;


    public flyWheel(HardwareMap hardwareMap, Gamepad gamepad1) {
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;

    }

    public void init() {
//        flywheel = hardwareMap.get(MotorEx.class, "flywheel");
        flywheel = new MotorEx(hardwareMap, "flywheel");

        controller = new Controller(0.1, 0, 0.05, 0.01, 1, 0);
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
            flywheel.set(shooterOn ? -1 : 0);
        }
        curvelo = flywheel.getVelocity();
        prevRB = gamepad1.right_bumper;

        telemetryM.debug("curvelo", curvelo);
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
            throw new IllegalStateException("FlywheelSubsystem not initialized. Call getInstance(hardwareMap) first.");
        }
        return instance;
    }

}
