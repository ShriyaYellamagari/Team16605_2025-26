package org.firstinspires.ftc.teamcode.opModes.auto

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.controller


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
            InstantCommand { controller.goal = KineticState(velocity = vel) },
            Delay(timeSec),
            InstantCommand { controller.goal = KineticState(velocity = 0.0) }
        )
    }

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(shootPreload,true),
            //runToRPM(shooterRPM,5000.0),
            Commands.shootSequence(shooterRPM),

            FollowPath(tape1,true),

            ParallelGroup(
                FollowPath(pickup1, true, 0.7),
                Intake.intakeOn
            ),

            FollowPath(shootPickup1,true),
            //runToRPM(shooterRPM,5000.0),
            Commands.shootSequence(shooterRPM),


            FollowPath(leave,true)
        )

    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        follower = PedroComponent.follower
        buildPaths()
    }

    override fun onStartButtonPressed() {
        autonomousRoutine()
    }


    override fun onUpdate() {

        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.pose.x)
        telemetry.addData("y", follower.pose.y)
        telemetry.addData("heading", follower.pose.heading)
        telemetry.update()
    }
}