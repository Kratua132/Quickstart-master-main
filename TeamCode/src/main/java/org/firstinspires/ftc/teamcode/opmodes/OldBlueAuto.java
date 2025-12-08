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

@Autonomous(name = "Blue Auto Test", group = "Autonomous")
@Configurable
public class OldBlueAuto extends OpMode {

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
        follower.setStartingPose(new Pose(20, 122, Math.toRadians(145)));
        follower.setMaxPower(0.9); // Set max power to 90% to slow down the robot

        paths = new Paths(follower); // Build paths

        // Initialize timers
        pathTimer = new Timer();
        actionTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();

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

        private final Pose startPose = new Pose(20, 122, Math.toRadians(145)); // Start Pose of our robot.
        private final Pose scorePose = new Pose(60, 83.5, Math.toRadians(135)); // Scoring Pose of our robot.
        private final Pose pickup1Pose = new Pose(18, 83.5, Math.toRadians(180)); // Highest (First Set) of Artifacts from the Spike Mark.
        private final Pose pickup2Pose = new Pose(15.0460644684867, 60.2300194457227, Math.toRadians(180)); // Middle (Second Set) of Artifacts from the Spike Mark.
        private final Pose pickup3Pose = new Pose(13.826113295366154, 35.62767078779174, Math.toRadians(180)); // Lowest (Third Set) of Artifacts from the Spike Mark.
        private final Pose prepare2 = new Pose(42.69829105921901, 60.026694250202624, Math.toRadians(180));
        private final Pose prepare3 = new Pose(42.7, 35, Math.toRadians(180));
        private PathChain scorePreload;
        private PathChain grabPickup1, scorePickup1, grabPickup2, scorePickup2, grabPickup3, scorePickup3, preparePickup2, preparePickup3;

        public Paths(Follower follower) {
            // Define all paths
            scorePreload = follower.pathBuilder()
                    .addPath(new BezierLine(startPose, scorePose))
                    .setLinearHeadingInterpolation(startPose.getHeading(), scorePose.getHeading())
                    .build();

            grabPickup1 = follower.pathBuilder()
                    .addPath(new BezierLine(scorePose, pickup1Pose))
                    .setLinearHeadingInterpolation(scorePose.getHeading(), pickup1Pose.getHeading())
                    .build();

            scorePickup1 = follower.pathBuilder()
                    .addPath(new BezierLine(pickup1Pose, scorePose))
                    .setLinearHeadingInterpolation(pickup1Pose.getHeading(), scorePose.getHeading())
                    .build();

            preparePickup2 = follower.pathBuilder()
                    .addPath(new BezierLine(scorePose, prepare2))
                    .setLinearHeadingInterpolation(scorePose.getHeading(), prepare2.getHeading())
                    .build();

            grabPickup2 = follower.pathBuilder()
                    .addPath(new BezierLine(prepare2, pickup2Pose))
                    .setLinearHeadingInterpolation(prepare2.getHeading(), pickup2Pose.getHeading())
                    .build();

            scorePickup2 = follower.pathBuilder()
                    .addPath(new BezierLine(pickup2Pose, scorePose))
                    .setLinearHeadingInterpolation(pickup2Pose.getHeading(), scorePose.getHeading())
                    .build();

            preparePickup3 = follower.pathBuilder()
                    .addPath(new BezierLine(scorePose, prepare3))
                    .setLinearHeadingInterpolation(scorePose.getHeading(), prepare3.getHeading())
                    .build();

            grabPickup3 = follower.pathBuilder()
                    .addPath(new BezierLine(prepare3, pickup3Pose))
                    .setLinearHeadingInterpolation(prepare3.getHeading(), pickup3Pose.getHeading())
                    .build();

            scorePickup3 = follower.pathBuilder()
                    .addPath(new BezierLine(pickup3Pose, scorePose))
                    .setLinearHeadingInterpolation(pickup3Pose.getHeading(), scorePose.getHeading())
                    .build();
        }
    }

    // Helper method from OldBlueAuto
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    public void autonomousPathUpdate() {
        switch (pathState) {
            // Start scoring preload, prepare the flywheel
            case 0:
                follower.followPath(paths.scorePreload, true);  // Follow the scoring path
                setPathState(1);  // Move to next state after path is completed
                break;

            // At scoring point, fire the preload
            case 1:
                if (!follower.isBusy()) {  // Wait until path is done
                    follower.followPath(paths.grabPickup1, true);  // Go to pickup 1
                    setPathState(2);
                }
                break;

            // Wait for the feeder to finish and then proceed with the pickup and score
            case 2:
                if (!follower.isBusy()) {
                    follower.followPath(paths.scorePickup1, true);  // Return to scoring position
                    setPathState(3);
                }
                break;

            // After scoring, prepare for next pickup
            case 3:
                if (!follower.isBusy()) {
                    follower.followPath(paths.preparePickup2, true);  // Move to prepare for next pickup
                    setPathState(4);
                }
                break;

            // Pickup 2 and proceed with next actions
            case 4:
                if (!follower.isBusy()) {
                    follower.followPath(paths.grabPickup2, true);
                    setPathState(5);
                }
                break;

            // Score after pickup 2
            case 5:
                if (!follower.isBusy()) {
                    follower.followPath(paths.scorePickup2, true);
                    setPathState(6);
                }
                break;

            // Prepare for pickup 3
            case 6:
                if (!follower.isBusy()) {
                    follower.followPath(paths.preparePickup3, true);
                    setPathState(7);
                }
                break;

            // Pickup 3 and proceed
            case 7:
                if (!follower.isBusy()) {
                    follower.followPath(paths.grabPickup3, true);
                    setPathState(8);
                }
                break;

            // Score after pickup 3
            case 8:
                if (!follower.isBusy()) {
                    follower.followPath(paths.scorePickup3, true);
                    setPathState(9);
                }
                break;

            // Finished
            case 9:
                if (!follower.isBusy()) {
                    setPathState(-1);  // End state, no further actions
                }
                break;

            case -1:
                break;  // End of the autonomous routine
        }
    }
}
