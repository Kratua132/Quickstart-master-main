package org.firstinspires.ftc.teamcode.opmodes;

import com.arcrobotics.ftclib.hardware.motors.Motor;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Intake {
    private static Intake instance;
    private MotorEx intakeMotor1;
//    private Servo Feeder;
    private Gamepad gamepad1;
    private boolean intakeOn = false;
    private boolean FeederOn = false;
    private boolean prevB = false;

    private boolean prevLB = false;

    public final HardwareMap hardwareMap;

    public Intake(HardwareMap hardwareMap, Gamepad gamepad1) {

        this.gamepad1 = gamepad1;

        this.hardwareMap = hardwareMap;
    }


    public void init() {
        intakeMotor1 = new MotorEx(hardwareMap, "intakeMotor1");
//        Feeder = hardwareMap.get(Servo.class, "Feeder");
//        intakeMotor.setInverted(true);
    }

    public void loop() {
        if (gamepad1.left_bumper && !prevLB) {
            intakeOn = !intakeOn;
        }
//        if (gamepad1.b && !prevB) {
//            FeederOn = !FeederOn;
//
//        }
        prevB = gamepad1.b;
        prevLB = gamepad1.left_bumper;

        if (intakeOn) {
            intakeMotor1.set(1);
        } else {
            intakeMotor1.set(0);
        }

//        if (FeederOn) {
//            Feeder.setPosition(1);
//        } else {
//            Feeder.setPosition(0);
//        }
    }
    public void run(double power) {
        intakeMotor1.set(power);

    }
    public void stop() {
        intakeMotor1.stopMotor();

    }

    public static Intake getInstance(HardwareMap hardwareMap, Gamepad gamepad1) {
        if (instance == null) {
            instance = new Intake(hardwareMap, gamepad1);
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
