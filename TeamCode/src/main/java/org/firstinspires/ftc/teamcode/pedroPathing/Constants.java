package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.localization.constants.ThreeWheelIMUConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.ThreeWheelConstants;
import com.qualcomm.robotcore.hardware.PIDCoefficients;


public class Constants {
    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(7)
            .forwardZeroPowerAcceleration(-112.26554700003054)
            .lateralZeroPowerAcceleration(-63.27113898312176)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.3, 0, 0.032, 0.005))
            .headingPIDFCoefficients(new PIDFCoefficients(0.35, 0.15, 0.12, 0.05))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.02, 0, 0.004, 0.6, 0.01))
            .centripetalScaling(0.0003);

    public static PathConstraints pathConstraints = new PathConstraints(0.99, 100, 0.8, 1);

    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)
            .rightFrontMotorName("Front_Right")
            .rightRearMotorName("Back_Right")
            .leftRearMotorName("Back_Left")
            .leftFrontMotorName("Front_Left")
            .leftFrontMotorDirection(DcMotorEx.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorEx.Direction.FORWARD)
            .rightFrontMotorDirection(DcMotorEx.Direction.REVERSE)
            .rightRearMotorDirection(DcMotorEx.Direction.REVERSE)
            .xVelocity(65.72007442247113)
            .yVelocity(49.17777491456734);

    public static ThreeWheelIMUConstants localizerConstants = new ThreeWheelIMUConstants()
            .forwardTicksToInches(0.00296830299772)
            .strafeTicksToInches(0.00296830299772)
            .turnTicksToInches(0.00296830299772)
            .leftPodY(5.5)
            .rightPodY(-5.5)
            .strafePodX(-4.5)
            .leftEncoder_HardwareMapName("Back_Right")
            .rightEncoder_HardwareMapName("Front_Right")
            .strafeEncoder_HardwareMapName("Back_Left")
            .leftEncoderDirection(Encoder.FORWARD)
            .rightEncoderDirection(Encoder.REVERSE)
            .strafeEncoderDirection(Encoder.REVERSE)
            .IMU_HardwareMapName("imu")
            .IMU_Orientation(new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.RIGHT, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .threeWheelIMULocalizer(localizerConstants)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .build();
    }


}
