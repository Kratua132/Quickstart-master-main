package org.firstinspires.ftc.teamcode.opmodes;
import com.arcrobotics.ftclib.drivebase.MecanumDrive;
import com.arcrobotics.ftclib.hardware.motors.Motor;
import com.arcrobotics.ftclib.hardware.motors.MotorEx;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.pedropathing.geometry.Pose;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;


public class Drive {
    private MotorEx FL, FR, RL, RR;
    public Follower follower;
    public MecanumDrive mecanum;
    public final HardwareMap hardwareMap;
    private final Gamepad gamepad1;

    private static Drive instance;

    public Drive(HardwareMap hardwareMap, Gamepad gamepad1) {
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;
    }

    public void init() {
        IMU imu = hardwareMap.get(IMU.class, "imu");
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));
        imu.initialize(parameters);

        FL = new MotorEx(hardwareMap, Constants.driveConstants.leftFrontMotorName);
        FR = new MotorEx(hardwareMap, Constants.driveConstants.rightFrontMotorName);
        RL = new MotorEx(hardwareMap, Constants.driveConstants.leftRearMotorName);
        RR = new MotorEx(hardwareMap, Constants.driveConstants.rightRearMotorName);

        FL.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        FR.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        RL.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        RR.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);

        FR.setInverted(true);
        RR.setInverted(true);

        mecanum = new MecanumDrive(FL, FR, RL, RR);

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose());
    }

    public void start() {
        follower.startTeleOpDrive();
    }

    public void loop() {
        follower.setTeleOpDrive(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x * 0.5,
                true
        );
        if (gamepad1.share) {
            resetHeading();
        }

        follower.update();
    }

    public void stop() {
        FL.stopMotor();
        RL.stopMotor();
        FR.stopMotor();
        RR.stopMotor();
    }

    public void resetHeading() {
        follower.setPose(follower.getPose().setHeading(0));
    }

    public static Drive getInstance(HardwareMap hardwareMap, Gamepad gamepad1) {
        if (instance == null) {
            instance = new Drive(hardwareMap, gamepad1);
        }
        return instance;
    }

    public Drive getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DriveSubsystem not initialized. Call getInstance(telemetry, hardwareMap, gamepad1) first.");
        }
        return instance;
    }
}
