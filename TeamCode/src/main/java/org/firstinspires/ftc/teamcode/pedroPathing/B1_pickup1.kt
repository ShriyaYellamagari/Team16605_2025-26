package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierCurve
import com.pedropathing.geometry.BezierLine
import com.pedropathing.geometry.Pose
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake
import org.firstinspires.ftc.vision.VisionPortal
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor

@Autonomous(name = "B1_pickup1", group = "Autonomous")
class B1_pickup1: OpMode() {

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B1_start
    private val shootPose = Poses.B1_shoot
    private val tape1Pose = Poses.B1_tape1
    private val pickup1Pose = Poses.B1_pickup1
    private val endPose = Poses.B1_end

    // -------------------- PATH INITIALIZING --------------------
    private var startShoot: PathChain? = null

    private var tape1: PathChain? = null

    private var pickup1: PathChain? = null

    private var shootPickup1 : PathChain? = null

    private var shootToEnd: PathChain? = null


    fun buildPaths() {
        startShoot = follower.pathBuilder()
            .addPath(BezierLine(startPose, shootPose))
            .setLinearHeadingInterpolation(startPose.heading, shootPose.heading)
            .setHeadingConstraint(Math.toRadians(2.0))
            .setTranslationalConstraint(0.0)
            .setVelocityConstraint(1.0)
            .build()

        tape1 = follower.pathBuilder()
            .addPath(BezierLine(shootPose, tape1Pose))
            .setLinearHeadingInterpolation(shootPose.heading, tape1Pose.heading)
            .setHeadingConstraint(Math.toRadians(2.0))
            .setTranslationalConstraint(0.0)
            .setVelocityConstraint(1.0)
            .build()

        pickup1 = follower.pathBuilder()
            .addPath(BezierLine(tape1Pose, pickup1Pose))
            .setConstantHeadingInterpolation(pickup1Pose.heading)
            .setTranslationalConstraint(0.0)
            .setVelocityConstraint(1.0)
            .build()

        shootPickup1 = follower.pathBuilder()
            .addPath(BezierCurve(
                pickup1Pose,
                Pose(47.0, 42.0, 0.0),  // CONTROL POINT - CHANGE HEADING
                shootPose
            ))
            .setLinearHeadingInterpolation(pickup1Pose.heading, shootPose.heading)
            .setHeadingConstraint(Math.toRadians(2.0))
            .setTranslationalConstraint(0.0)
            .build()

        shootToEnd = follower.pathBuilder()
            .addPath(BezierLine(shootPose, endPose))
            .setLinearHeadingInterpolation(shootPose.heading, endPose.heading)
            .setTranslationalConstraint(0.0)
            .build()
    }

    // -------------------- MANAGING PATH STATES --------------------

    fun autonomousPathUpdate() {
        when (pathState) {
            0 -> {
                follower.followPath(startShoot)
                setPathState(1)
            }
            1 ->
                if (!follower.isBusy()) {

                    follower.followPath(tape1, true)
                    setPathState(2)
                }
            2 ->
                if (!follower.isBusy()) {

                    follower.followPath(pickup1, true)
                    setPathState(3)
                }
            3 ->
                if (!follower.isBusy()) {
                    follower.followPath(shootPickup1, true)
                    setPathState(4)
                }
            4 ->
                if (!follower.isBusy()) {
                    follower.followPath(shootToEnd, true)
                    setPathState(5)
                }
            5 ->
                if (!follower.isBusy()) {
                    setPathState(-1)
                }


        }
    }

    /** These change the states of the paths and actions. It will also reset the timers of the individual switches  */
    fun setPathState(pState: Int) {
        pathState = pState
        pathTimer.resetTimer()
    }


    // -------------------- INIT AND LOOP METHODS --------------------

    override fun init() {
        pathTimer = Timer()
        opModeTimer = Timer()
        opModeTimer.resetTimer()

        follower = Constants.createFollower(hardwareMap)
        buildPaths()
        follower.setStartingPose(startPose)

        // TODO add in any other init mechanisms
    }


    override fun start() {
        opModeTimer.resetTimer()
        setPathState(0)
    }

    override fun loop() {
        // These loop the movements of the robot, MUST be called continuously in order to work
        follower.update()
        autonomousPathUpdate()

        // Feedback to Driver Hub for debugging
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.getPose().getX())
        telemetry.addData("y", follower.getPose().getY())
        telemetry.addData("heading", follower.getPose().getHeading())
        telemetry.update()
    }
}