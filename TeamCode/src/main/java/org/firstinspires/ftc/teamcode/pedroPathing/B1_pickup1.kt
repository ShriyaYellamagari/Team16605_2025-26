package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.commands.utility.LambdaCommand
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
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.controller
import kotlin.math.abs


@Autonomous(name = "B1_pickup1")
class B1_pickup1 : NextFTCOpMode() {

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
    private val endPose = Poses.B1_end

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var shootPreload: PathChain
    private lateinit var tape1: PathChain
    private lateinit var pickup1: PathChain
    private lateinit var shootPickup1: PathChain
    private lateinit var leave: PathChain

    val shooterRPM = 1950.0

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

        leave = follower.pathBuilder()
            .addPath(BezierLine(shootPose, endPose))
            .setLinearHeadingInterpolation(shootPose.heading,endPose.heading)
            .build()
    }

    fun runToRPM(vel: Double, timeSec: Double): Command {
        return SequentialGroup(
            InstantCommand { Shooter.controller.goal = KineticState(velocity = vel) },
            Delay(timeSec),
            InstantCommand { Shooter.controller.goal = KineticState(velocity = 0.0) }
        )
    }
/*
    val shooterOn = LambdaCommand()
        .setStart {
            Shooter.controller.goal = KineticState(velocity = 3000.0)
        }
        .setIsDone {abs(shooter.velocity-controller.goal)<5 } // Returns if the commmand has finished
        .requires(this)
        .setInterruptible(true)

 */

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(shootPreload,true),
            runToRPM(shooterRPM,5000.0),

            FollowPath(tape1,true),

            ParallelGroup(
                FollowPath(pickup1, true, 0.7),
                Intake.intakeOn
            ),

            FollowPath(shootPickup1,true),
            runToRPM(shooterRPM,5000.0),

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