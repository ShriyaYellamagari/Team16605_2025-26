package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.geometry.Pose
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake

@Autonomous(name = "B1_nextftc")
class B1_nextftc : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Outtake),
            BulkReadComponent,
            BindingsComponent
        )
    }

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Pose(56.75, 8.75, Math.toRadians(-90.0))
    private val shootPose = Pose(56.75, 16.0, Math.toRadians(-70.0))
    private val tape1Pose = Pose(42.0, 36.0, Math.toRadians(180.0))
    private val pickup1Pose = Pose(20.0, 36.0, Math.toRadians(180.0))

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var startShoot: PathChain
    private lateinit var pickup1: PathChain
    private lateinit var shootPickup1: PathChain

    private fun buildPaths() {
        startShoot = follower.pathBuilder()
            .addPath(BezierLine(startPose, shootPose))
            .setLinearHeadingInterpolation(startPose.heading, shootPose.heading)
            .setVelocityConstraint(2.0)
            .setHeadingConstraint(Math.toRadians(3.0))
            .build()

        pickup1 = follower.pathBuilder()
            .addPath(BezierLine(shootPose, tape1Pose))
            .setLinearHeadingInterpolation(shootPose.heading, tape1Pose.heading)
            .addPath(BezierLine(tape1Pose, pickup1Pose))
            .setConstantHeadingInterpolation(pickup1Pose.heading)
            .build()

        shootPickup1 = follower.pathBuilder()
            .addPath(BezierLine(pickup1Pose, shootPose))
            .setConstantHeadingInterpolation(shootPose.heading)
            .build()
    }

    // -------------------- MANAGING PATH STATES --------------------
    private fun autonomousPathUpdate() {
        when (pathState) {
            0 -> {
                //follower.followPath(startShoot)
                FollowPath(startShoot, true, 0.6)
                setPathState(1)
            }

            1 -> {
                if (!follower.isBusy) {
                    FollowPath(pickup1, true, 0.8)
                    setPathState(2)
                }
            }

            2 -> {
                if (!follower.isBusy) {
                    FollowPath(shootPickup1, true, 0.8)
                    setPathState(3)
                }
            }

            3 -> {
                if (!follower.isBusy) {
                    setPathState(-1)
                }
            }
        }
    }

    private fun setPathState(pState: Int) {
        pathState = pState
        pathTimer.resetTimer()
    }

    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        pathTimer = Timer()
        opModeTimer = Timer()
        opModeTimer.resetTimer()

        follower = Constants.createFollower(hardwareMap)

        buildPaths()
        follower.setStartingPose(startPose)

    }

    override fun onStartButtonPressed() {
        opModeTimer.resetTimer()
        setPathState(0)
    }

    fun onLoop() {
        follower.update()
        autonomousPathUpdate()

        // Telemetry feedback
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.pose.x)
        telemetry.addData("y", follower.pose.y)
        telemetry.addData("heading", follower.pose.heading)
        telemetry.update()
    }
}