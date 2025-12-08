package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "Red Auto", group = "Autonomous")
@Configurable // Panels
public class RedAuto extends OpMode {

    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class

    // Timers from OldBlueAuto
    private Timer pathTimer, actionTimer, opmodeTimer;

    // Commented out hardware from OldBlueAuto for later use
    // Feeder feeder;
    // flyWheel flywheel;
    // Intake intake;

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(122.7128027681661, 122.53287197231833, Math.toRadians(45)));
        follower.setMaxPower(0.9);


        paths = new Paths(follower); // Build paths

        // Initialize timers
        pathTimer = new Timer();
        actionTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();

        // Initialize hardware (commented out)
        // flywheel = flyWheel.getInstance(hardwareMap, gamepad1);
        // feeder = Feeder.getInstance(hardwareMap);
        // intake = Intake.getInstance(hardwareMap);
        // flywheel.init();
        // intake.init();
        // feeder.init();

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);
    }

    @Override
    public void start() {
        // This is from OldBlueAuto, starts the state machine
        opmodeTimer.resetTimer();
        setPathState(0);
    }

    @Override
    public void loop() {
        follower.update(); // Update Pedro Pathing
        autonomousPathUpdate(); // Update autonomous state machine

        // Log values to Panels and Driver Station
        panelsTelemetry.debug("Path State", pathState);
        panelsTelemetry.debug("X", follower.getPose().getX());
        panelsTelemetry.debug("Y", follower.getPose().getY());
        panelsTelemetry.debug("Heading", follower.getPose().getHeading());
        panelsTelemetry.update(telemetry);
    }


    public static class Paths {

        public PathChain Score;
        public PathChain Pickup1;
        public PathChain Score1;
        public PathChain PreparePickup2;
        public PathChain Pickup2;
        public PathChain SCorePickup2;
        public PathChain PreparePickup3;
        public PathChain Pickup3;
        public PathChain ScorePickup3;

        public Paths(Follower follower) {
            Score = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(122.713, 122.533), new Pose(85.000, 83.500))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(45), Math.toRadians(45))
                    .build();

            Pickup1 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(85.000, 83.500), new Pose(129.644, 83.056))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            Score1 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(129.644, 83.056), new Pose(85.000, 83.500))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(0), Math.toRadians(45))
                    .build();

            PreparePickup2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(85.000, 83.500), new Pose(98.248, 59.972))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(45), Math.toRadians(0))
                    .build();

            Pickup2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(98.248, 59.972), new Pose(130.382, 59.418))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            SCorePickup2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(130.382, 59.418), new Pose(85.000, 83.500))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(0), Math.toRadians(45))
                    .build();

            PreparePickup3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(85.000, 83.500), new Pose(98.064, 35.594))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(45), Math.toRadians(0))
                    .build();

            Pickup3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(98.064, 35.594), new Pose(130.013, 35.225))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            ScorePickup3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(130.013, 35.225), new Pose(85.000, 83.500))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(0), Math.toRadians(45))
                    .build();
        }
    }

    // Helper method from OldBlueAuto
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    public void autonomousPathUpdate() {
        // This is the state machine logic from OldBlueAuto, adapted for the new path names
        switch (pathState) {
            // start scoring preload, prepare the flywheel
            case 0:
                follower.followPath(paths.Score, true);
                // flywheel.shootAuto();
                setPathState(1);
                break;


            // At scoring point, fire the preload
            // ( feed the ball into the prepared flywheel )
            case 1:
                if(!follower.isBusy()) {
                    // intake.feedBall();

                    follower.followPath(paths.Pickup1, true);
                    setPathState(2);
                }
                break;

            // wait feeder done -> intake first ball set -> go score1 pose;
            case 2:
                if (!follower.isBusy()){
                    // feeder.stop();
                    // intake.run(1.0);
                    follower.followPath(paths.Score1, true);
                    setPathState(3);
                }
                break;

            // score first ball set, prepare for pickup2
            case 3:
                if(!follower.isBusy()) {

                    // feeder.run(0.8);
                    // intake.stop();

                    follower.followPath(paths.PreparePickup2, true);
                    setPathState(4);
                }
                break;

            // pickup2
            case 4:
                if(!follower.isBusy()) {

                    // flywheel.stop();
                    // intake.run(1.0);
                    follower.followPath(paths.Pickup2, true);
                    setPathState(5);
                }
                break;

            // pickup2 -> scorePose
            case 5:
                if(!follower.isBusy()) {

                    // intake.stop();
                    // flywheel.shootAuto();

                    follower.followPath(paths.SCorePickup2, true);
                    setPathState(6);
                }
                break;

            // score2 -> prepare for pickup3;
            case 6:
                if(!follower.isBusy()) {

                    // feeder.run(0.8);

                    follower.followPath(paths.PreparePickup3, true);
                    setPathState(7);
                }
                break;

            // pickup3
            case 7:
                if(!follower.isBusy()) {
                    // feeder.stop();
                    // flywheel.stop();
                    // intake.run(1.0);

                    follower.followPath(paths.Pickup3, true);
                    setPathState(8);
                }
                break;

            // pickup3 -> scorePose
            case 8:
                if(!follower.isBusy()) {

                    // intake.stop();
                    // flywheel.shootAuto();

                    follower.followPath(paths.ScorePickup3, true);
                    setPathState(9);
                }
                break;

            // Finished
            case 9:
                if(!follower.isBusy()) {
                    // feeder.run(0.8);
                    setPathState(-1);
                }
                break;

            case -1:
                break;
        }
    }
}
