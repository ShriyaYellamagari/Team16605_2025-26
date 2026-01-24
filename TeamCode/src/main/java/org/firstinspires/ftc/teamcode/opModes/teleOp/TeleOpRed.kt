package org.firstinspires.ftc.teamcode.opModes.teleOp

import android.util.Log
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.field.PanelsField
import com.bylazar.field.Style
import ShooterTuner.Companion.targetVel
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import com.qualcomm.robotcore.util.MovingStatistics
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
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_close
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_far

//import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_close
//import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_far

@TeleOp(name = "TeleOpRed")
@Configurable
open class TeleOpRed : NextFTCOpMode() {

    val panelsField = PanelsField.field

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

    open val goalPos = Poses.redGOAL

    val stats = MovingStatistics(100)

    init {
        Shooter.controller.goal = KineticState(velocity = 0.0)
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent,
            BindingsComponent
        )
    }

    var loop = 0

    override fun onStartButtonPressed() {
        /*if(loop==0){
            loop++
            return
        }*/
        BindingManager.update()

        val driverControlled = PedroDriverControlled(
            {-Gamepads.gamepad1.leftStickY.get()*0.8},
            -Gamepads.gamepad1.leftStickX,
            -Gamepads.gamepad1.rightStickX
        )
        driverControlled()

        //gamepad1x
        //    .whenBecomesTrue{Commands.shootSequence(follower.pose.distanceFrom(goalPos)).schedule() }
        gamepad1x
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequenceTeleOp(shooterRPM_close) )
        // .whenBecomesFalse (Commands.shootSequenceOff())

        gamepad1b
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequenceTeleOp(shooterRPM) )


        //------ SHOOTER - TRIGGERS (CLOSE) ------
        gamepad1_rightTrigger whenBecomesTrue {
            shooterRPM += 2.5
            Shooter.controller.goal = KineticState(velocity = shooterRPM)
        }
        gamepad1_leftTrigger whenBecomesTrue {
            shooterRPM -= 2.5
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
            .whenBecomesTrue { Intake.intakeHalfOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1y
            .whenBecomesTrue { Intake.intakeReverse() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1start
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequenceTeleOp(shooterRPM_far) )

        /*
        gamepad1start
            .toggleOnBecomesTrue()
            //.whenBecomesTrue{
            //    TurnTo(Poses.getAngle(follower.pose, goalPos).rad).schedule()
            //}
            .whenBecomesFalse{
                follower.breakFollowing()
                follower.startTeleopDrive(true)
            }
        */

        /*
                // Shoot from 30 inches away
                Shooter.shootDist(30.0)

                // Or dynamically calculate distance and shoot
                val distanceToTarget = calculateDistance() // your distance sensor/vision
                Shooter.shootDist(distanceToTarget)
         */


        //------ INTAKE - DPAD U+D (changes power) ------
        Gamepads.gamepad1.dpadUp whenBecomesTrue {
            intake.power = (intake.power + 0.05).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadDown whenBecomesTrue {
            intake.power = (intake.power - 0.05).coerceAtLeast(0.0)
        }
    }

    override fun onInit() {
        panelsField.setOffsets(PanelsField.presets.PEDRO_PATHING)
        follower = PedroComponent.follower
        //follower.pose = Poses.autoEnd
        Shooter.controller.goal = KineticState(velocity = 0.0)
        elapsedtime = ElapsedTime()
        elapsedtime.reset()
    }

    override fun onUpdate() {
        BindingManager.update()
        joinedTelemetry.addData("Q3-TeleOp-Red", "")
        joinedTelemetry.addData("Intake Power", intake.power)
        joinedTelemetry.addData("shooterRPM", shooterRPM)
        //telemetry.addData("shooterRPM_far", shooterRPM_far)
        //telemetry.addData("shooterRPM close", shooterRPM_close)
        joinedTelemetry.addLine()

        stats.add(elapsedtime.milliseconds())

        //joinedTelemetry.addData("rpm goal", Shooter.controller.goal)
        joinedTelemetry.addData("x", follower.pose.x)
        joinedTelemetry.addData("y", follower.pose.y)
        joinedTelemetry.addData("heading", follower.pose.heading)
        joinedTelemetry.addData("distance", follower.pose.distanceFrom(goalPos))
        Log.d("Distance", follower.pose.distanceFrom(goalPos).toString())
        Log.d("Loop Time", stats.mean.toString())
        joinedTelemetry.addLine()
        elapsedtime.reset()

        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", Shooter.controller.goal.velocity)
        joinedTelemetry.update()

        panelsField.setStyle(
            Style(
                "", "#3F51B5", 0.75
            ))
        panelsField.moveCursor(follower.pose.x, follower.pose.y)
        panelsField.circle(10.0)

        val v = follower.pose.headingAsUnitVector
        v.magnitude = v.magnitude * 10.0
        val x1 = follower.pose.x + v.xComponent / 2
        val y1 = follower.pose.y + v.yComponent / 2
        val x2 = follower.pose.x + v.xComponent
        val y2 = follower.pose.y + v.yComponent


        panelsField.moveCursor(x1, y1)
        panelsField.line(x2, y2)

        panelsField.update()
    }


    override fun onStop() {
        BindingManager.reset()
    }
}