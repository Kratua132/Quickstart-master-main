package org.firstinspires.ftc.teamcode.opmodes;

import android.provider.Settings;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.bylazar.graph.GraphPluginConfig;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Configurable
public class flyWheel {

    private static flyWheel instance;

    public static double TARGET_VELOCITY = -1000;

    public static double Kp = 0.1;
    public static double Ki = 0.0;
    public static double Kd = 0.0;
    public static double Kf = 0.01;


    DcMotorEx flywheel;
    public Controller controller = new Controller(
            Kp,
            Ki,
            Kd,
            Kf,
            0,
            5
    );

//    private Controller controller;

    private final HardwareMap hardwareMap;
    private final Gamepad gamepad1;

    private boolean shooterOn = false;
    private boolean prevRB = false;

    public TelemetryManager telemetryM;
    public double curvelo;
    public double power;

    private flyWheel(HardwareMap hardwareMap, Gamepad gamepad1) {
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;
    }

    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
    }

    public void shootAuto() {
        flywheel.setVelocity(-1000);
    }

    public void stop() {
        flywheel.setPower(0);
    }

    public void loop() {

        if (gamepad1.right_bumper && !prevRB) {
            shooterOn = !shooterOn;
        }
        prevRB = gamepad1.right_bumper;

        curvelo = flywheel.getVelocity();

        if (shooterOn) {
            power = controller.Calculate(TARGET_VELOCITY, curvelo);
            flywheel.setPower(power);
        } else {
            flywheel.setPower(0);
        }


        telemetryM.addData("curvelo", curvelo);
        telemetryM.addData("Target Vel", TARGET_VELOCITY);
        telemetryM.addData("shooterOn", shooterOn);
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
