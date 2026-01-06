package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake
import org.firstinspires.ftc.teamcode.subsystems.Shooter


@Autonomous(name = "B1_pickup2")
class B1_pickup2 : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent
        )
    }

    private lateinit var follower: Follower
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B1_start
    private val shootPose = Poses.B1_shoot
    private val tape1Pose = Poses.B1_tape1
    private val pickup1Pose = Poses.B1_pickup1
    private val tape2Pose = Poses.B1_tape2
    private val pickup2Pose = Poses.B1_pickup2
    private val gateAlignPose = Poses.gateAlign
    private val gatePushPose = Poses.gatePush
    private val endPose = Poses.B1_end

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var shootPreload: PathChain
    private lateinit var tape1: PathChain
    private lateinit var pickup1: PathChain
    private lateinit var shootPickup1: PathChain

    private lateinit var tape2: PathChain
    private lateinit var pickup2: PathChain
    private lateinit var gate: PathChain

    private lateinit var shootPickup2: PathChain
    private lateinit var leave: PathChain


    fun buildPaths() {
        shootPreload = follower.pathBuilder()
            .addPath(BezierLine(startPose,shootPose))
            .setLinearHeadingInterpolation(startPose.heading,shootPose.heading)
            .build()

        tape1 = follower.pathBuilder()
            .addPath(BezierLine(shootPose,tape1Pose))
            .setLinearHeadingInterpolation(shootPose.heading,tape1Pose.heading)
            .build()

        pickup1 = follower.pathBuilder()
            .addPath(BezierLine(tape1Pose,pickup1Pose))
            .setConstantHeadingInterpolation(tape1Pose.heading)
            .build()

        shootPickup1 = follower.pathBuilder()
            .addPath(BezierLine(pickup1Pose,shootPose))
            .setLinearHeadingInterpolation(pickup1Pose.heading,shootPose.heading)
            .build()

        tape2 = follower.pathBuilder()
            .addPath(BezierLine(shootPose,tape2Pose))
            .setLinearHeadingInterpolation(shootPose.heading,tape2Pose.heading)
            .build()

        pickup2 = follower.pathBuilder()
            .addPath(BezierLine(tape2Pose,pickup2Pose))
            .setConstantHeadingInterpolation(tape2Pose.heading)
            .build()

        gate = follower.pathBuilder()
            .addPath(BezierLine(pickup2Pose,gateAlignPose))
            .setConstantHeadingInterpolation(pickup2Pose.heading)
            .setTranslationalConstraint(0.0)

            .addPath(BezierLine(gateAlignPose,gatePushPose))
            .setConstantHeadingInterpolation(gateAlignPose.heading)
            //.setTranslationalConstraint(0.0)

            .build()

        shootPickup2 = follower.pathBuilder()
            .addPath(BezierLine(gatePushPose,shootPose))
            .setLinearHeadingInterpolation(gatePushPose.heading,shootPose.heading)
            .build()

        leave = follower.pathBuilder()
            .addPath(BezierLine(shootPose, endPose))
            .setLinearHeadingInterpolation(shootPose.heading,endPose.heading)
            .build()
    }

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(shootPreload,true),
            RunToVelocity(Shooter.controller, 5000.0),

            FollowPath(tape1,true),

            ParallelGroup(
                FollowPath(pickup1, true, 0.7),
                Intake.intakeOn
            ),

            FollowPath(shootPickup1,true),
            RunToVelocity(Shooter.controller, 5000.0),

            FollowPath(tape2,true),

            ParallelGroup(
                FollowPath(pickup2, true, 0.7),
                Intake.intakeOn
            ),

            FollowPath(gate,true),
            Delay(0.5),

            FollowPath(shootPickup2,true),
            RunToVelocity(Shooter.controller, 5000.0),

            FollowPath(leave,true)
        )

    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        buildPaths()
    }

    override fun onStartButtonPressed() {
        autonomousRoutine()
    }

    override fun onUpdate() {
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.getPose().getX())
        telemetry.addData("y", follower.getPose().getY())
        telemetry.addData("heading", follower.getPose().getHeading())
        telemetry.update()
    }
}