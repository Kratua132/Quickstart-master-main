package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.controller.PIDController;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotorEx;

public class flyWheel {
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
//        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel = new MotorEx(hardwareMap, "flywheel");

    }

    public void loop() {
        if (gamepad1.right_bumper && !prevRB) {
            shooterOn = !shooterOn;
            flywheel.set(shooterOn ? 1 : 0);
        }
        prevRB = gamepad1.right_bumper;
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
