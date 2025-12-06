package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Intake {
    private static Intake instance;
    private MotorEx intakeMotor;
    public final HardwareMap hardwareMap;

    public Intake(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;
    }


    public void init() {
        intakeMotor = new MotorEx(hardwareMap, "intakeMotor");

//        feedMotor.setInverted(true);
    }

    public void run(double power) {
        intakeMotor.set(power);
    }
    public void stop() {intakeMotor.stopMotor();}

    public static Intake getInstance(HardwareMap hardwareMap) {
        if (instance == null) {
            instance = new Intake(hardwareMap);
        }
        return instance;
    }

    public static Intake getInstance() {
        if (instance == null) {
            throw new IllegalStateException("error");
        }
        return instance;
    }
}
