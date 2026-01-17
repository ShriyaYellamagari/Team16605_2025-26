package org.firstinspires.ftc.teamcode.opModes.teleOp

import android.util.Log
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.follower.Follower
import com.pedropathing.geometry.Pose
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.bindings.BindingManager
import dev.nextftc.bindings.button
import dev.nextftc.control.KineticState
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.core.units.rad
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.extensions.pedro.TurnTo
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM

@TeleOp(name = "TeleOpBlue")
open class TeleOpBlue : NextFTCOpMode() {

    val joinedTelemetry = JoinedTelemetry(
        PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder
    )

    private lateinit var elapsedtime: ElapsedTime
    private lateinit var follower: Follower

    val gamepad1a = button { gamepad1.a }
    val gamepad1b = button { gamepad1.b }
    val gamepad1start = button { gamepad1.start }
    val gamepad1x = button { gamepad1.x }
    val gamepad1y = button { gamepad1.y }
    val gamepad1back = button { gamepad1.back }
    val gamepad1_rightBumper = button { gamepad1.right_bumper }
    val gamepad1_leftBumper = button { gamepad1.left_bumper }
    val gamepad1_rightTrigger = button { gamepad1.right_trigger > 0.5 }
    val gamepad1_leftTrigger = button { gamepad1.left_trigger < 0.5 }

    open val goalPos = Poses.blueGOAL


    init {
        Shooter.controller.goal = KineticState(velocity = 0.0)
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent,
            BindingsComponent
        )
    }


    override fun onStartButtonPressed() {
        BindingManager.update()
        val driverControlled = PedroDriverControlled(
            {-Gamepads.gamepad1.leftStickY.get()*0.8},
            -Gamepads.gamepad1.leftStickX,
            -Gamepads.gamepad1.rightStickX
        )
        driverControlled()

        gamepad1x
            .whenBecomesTrue{Commands.shootSequence(follower.pose.distanceFrom(goalPos)).schedule() }
        

        //------ SHOOTER - TRIGGERS (CLOSE) ------
        gamepad1_rightTrigger whenBecomesTrue {
            shooterRPM += 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM)
        }
        gamepad1_leftTrigger whenBecomesTrue {
            shooterRPM -= 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM)
        }

        gamepad1back
            .whenBecomesTrue { Shooter.controller.goal = KineticState(velocity = 0.0) }

        //--------- INTAKE -----------

        gamepad1_rightBumper
            .whenBecomesTrue { Intake.intakeOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1_leftBumper
            .whenBecomesTrue { Intake.intakeHalfReverse() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1a
            .whenBecomesTrue { Intake.intakeHalfOnTeleOp() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1y
            .whenBecomesTrue { Intake.intakeReverse() }
            .whenBecomesFalse { Intake.intakeStop() }


        gamepad1start
            .toggleOnBecomesTrue()
            .whenBecomesTrue{
                TurnTo(Poses.getAngle(follower.pose, goalPos).rad).schedule()
            }
            .whenBecomesFalse{
                follower.breakFollowing()
                follower.startTeleopDrive(true)
            }


/*
        // Shoot from 30 inches away
        Shooter.shootDist(30.0)

        // Or dynamically calculate distance and shoot
        val distanceToTarget = calculateDistance() // your distance sensor/vision
        Shooter.shootDist(distanceToTarget)
 */


        //------ INTAKE - DPAD U+D (changes power) ------
        Gamepads.gamepad1.dpadUp whenBecomesTrue {
            intake.power = (intake.power + 0.1).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadDown whenBecomesTrue {
            intake.power = (intake.power - 0.1).coerceAtLeast(0.0)
        }
    }

    override fun onInit() {
        follower = PedroComponent.follower
        follower.pose = Poses.B1_startEdge
        Shooter.controller.goal = KineticState(velocity = 0.0)
        elapsedtime = ElapsedTime()
        elapsedtime.reset()
    }

    override fun onUpdate() {
        BindingManager.update()
        joinedTelemetry.addData("Intake Power", intake.power)
        joinedTelemetry.addData("shooterRPM", shooterRPM)
        joinedTelemetry.addLine()

        //joinedTelemetry.addData("rpm goal", Shooter.controller.goal)
        joinedTelemetry.addData("Loop Times", elapsedtime.milliseconds())

        joinedTelemetry.addData("x", follower.pose.x)
        joinedTelemetry.addData("y", follower.pose.y)
        joinedTelemetry.addData("heading", follower.pose.heading)
        joinedTelemetry.addData("distance", follower.pose.distanceFrom(goalPos))
        Log.d("Distance", follower.pose.distanceFrom(goalPos).toString())
        Log.d("Loop Time", elapsedtime.milliseconds().toString())
        joinedTelemetry.addLine()
        elapsedtime.reset()

        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", Shooter.controller.goal.velocity)
        joinedTelemetry.update()
    }


    override fun onStop() {
        BindingManager.reset()
    }
}