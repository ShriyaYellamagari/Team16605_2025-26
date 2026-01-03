package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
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

@Autonomous(name = "B1_preload", group = "Autonomous")
class B1_preload: OpMode() {

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B1_start
    private val shootPose = Poses.B1_shoot
    private val endPose = Poses.B1_end

    // -------------------- PATH INITIALIZING --------------------
    private var startShoot: PathChain? = null
    private var shootToEnd: PathChain? = null


    fun buildPaths() {
        startShoot = follower.pathBuilder()
            .addPath(BezierLine(startPose, shootPose))
            .setLinearHeadingInterpolation(startPose.heading, shootPose.heading)
            .setHeadingConstraint(Math.toRadians(2.0))
            .setTranslationalConstraint(0.0)
            .setVelocityConstraint(1.0)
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
                    follower.followPath(shootToEnd, true)
                    setPathState(2) //resets timer and makes new state
                }

            2 ->
                if (!follower.isBusy()) {
                    setPathState(-1)
                }

        }
    }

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