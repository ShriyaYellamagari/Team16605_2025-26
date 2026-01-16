package org.firstinspires.ftc.teamcode.opModes.teleOp

import ShooterTuner.Companion.targetVel
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.follower.Follower
import com.pedropathing.geometry.Pose
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.bindings.BindingManager
import dev.nextftc.bindings.button
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.core.units.rad
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.extensions.pedro.TurnTo
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_close
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_far

@TeleOp(name = "TeleOp ")
class TeleOp : NextFTCOpMode() {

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

    val resetShooter_far = shooterRPM_far
    val resetShooter_close = shooterRPM_close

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

        gamepad1b
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequence(shooterRPM_far) )
           // .whenBecomesFalse (Commands.shootSequenceOff())

        gamepad1x
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequence(shooterRPM_close) )
        // .whenBecomesFalse (Commands.shootSequenceOff())


        //------ SHOOTER - DPAD R+L (FAR) ------
        Gamepads.gamepad1.dpadRight whenBecomesTrue {
            shooterRPM_far += 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_far)
        }
        Gamepads.gamepad1.dpadLeft whenBecomesTrue {
            shooterRPM_far -= 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_far)
        }

        //------ SHOOTER - TRIGGERS (CLOSE) ------
        gamepad1_rightTrigger whenBecomesTrue {
            shooterRPM_close += 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_close)
        }
        gamepad1_leftTrigger whenBecomesTrue {
            shooterRPM_close -= 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_close)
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


        //val stupidCommand = InstantCommand{}
        gamepad1start
            .toggleOnBecomesTrue()
            .whenBecomesTrue{
                TurnTo(Poses.getAngleBlue(follower.pose).rad).schedule()
            }
            .whenBecomesFalse{
                follower.breakFollowing()
                follower.startTeleopDrive(true)
            }

        /*.whenBecomesTrue{
            //follower.turnTo(Poses.getAngleBlue(follower.pose))
            follower.turnTo(Poses.getAngleBlue(follower.pose))
        }*/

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
        telemetry.addData("Intake Power", intake.power)
        telemetry.addData("shooterRPM_far", shooterRPM_far)
        telemetry.addData("shooterRPM close", shooterRPM_close)
        telemetry.addLine()

        //telemetry.addData("rpm goal", Shooter.controller.goal)
        //telemetry.addData("Loop Times", elapsedtime.milliseconds())

        telemetry.addData("x", follower.getPose().getX())
        telemetry.addData("y", follower.getPose().getY())
        telemetry.addData("heading", follower.getPose().getHeading())
        telemetry.addLine()

        telemetry.update()
        elapsedtime.reset()

        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", Shooter.controller.goal.velocity)
        joinedTelemetry.update()
    }


    override fun onStop() {
        BindingManager.reset()
    }
}