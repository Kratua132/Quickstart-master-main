package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


@TeleOp(name = "TeleMain")
public class Tele extends OpMode {
    Drive drive;
//    Feeder feeder;
    Intake intake;
    flyWheel flywheel;

    @Override
    public void init() {
        drive = Drive.getInstance(hardwareMap, gamepad1);
//        feeder = Feeder.getInstance(hardwareMap);
        intake = Intake.getInstance(hardwareMap, gamepad1);
        flywheel = flyWheel.getInstance(hardwareMap, gamepad1);

        drive.init();
//        feeder.init();
        intake.init();
        flywheel.init();

    }

    @Override
    public void start() {
        drive.start();
    }

    @Override
    public void loop() {
        drive.loop();
        flywheel.loop();
        intake.loop();
        telemetry.addData("veloc", flywheel.curvelo);
        telemetry.addData("Target velo", flywheel.TARGET_VELOCITY);
        telemetry.addData("pow", flywheel.power);
        telemetry.update();
    }
}
