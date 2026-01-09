package org.firstinspires.ftc.teamcode.opModes.teleOp

import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.bindings.BindingManager
import dev.nextftc.bindings.button
import dev.nextftc.control.KineticState
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter

@TeleOp(name = "TeleOp Program")
class TeleOpProgram : NextFTCOpMode() {

    val joinedTelemetry = JoinedTelemetry(
        PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder
    )

    private lateinit var elapsedtime: ElapsedTime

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
    var shooterRPM_far = 4000.0
    var shooterRPM_close = 2105.0
    val resetShooter_far = shooterRPM_far
    val resetShooter_close = shooterRPM_close

    //private lateinit var follower: Follower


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
        val driverControlled = PedroDriverControlled(
            {-Gamepads.gamepad1.leftStickY.get()*0.8},
            -Gamepads.gamepad1.leftStickX,
            -Gamepads.gamepad1.rightStickX
        )
        driverControlled()


        gamepad1x
            //.toggleOnBecomesTrue()
            .whenBecomesTrue(Commands.shootSequence(shooterRPM_far) )
        // .whenBecomesFalse (Commands.shootSequenceOff())


        gamepad1back
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Commands.shootSequenceOn(shooterRPM_close) }
            .whenBecomesFalse { Commands.shootSequenceOff() }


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
            shooterRPM_close = shooterRPM_close + 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_close)
        }
        gamepad1_leftTrigger whenBecomesTrue {
            shooterRPM_close = shooterRPM_close - 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_close)
        }


        //--------- INTAKE ------------
        gamepad1_rightBumper
            .whenBecomesTrue { Intake.intakeOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1_leftBumper
            .whenBecomesTrue { Intake.intakeReverse() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1b
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1a
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeHalfOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        gamepad1y
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeHalfReverse() }
            .whenBecomesFalse { Intake.intakeStop() }


        //------ INTAKE - DPAD U+D (changes power) ------
        Gamepads.gamepad1.dpadUp whenBecomesTrue {
            Intake.intake.power = (Intake.intake.power + 0.1).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadDown whenBecomesTrue {
            Intake.intake.power = (Intake.intake.power - 0.1).coerceAtLeast(0.0)
        }
    }
    override fun onInit() {
        Shooter.controller.goal = KineticState(velocity = 0.0)
        elapsedtime = ElapsedTime()
        elapsedtime.reset()

    }

    override fun onUpdate() {

        BindingManager.update()
        telemetry.addData("Intake Power", Intake.intake.power)

        //telemetry.addData("Outtake Power", outtake.power)

        telemetry.addData("shooterRPM_far", shooterRPM_far)
        //telemetry.addData("shooterRPM close", shooterRPM_close)

        telemetry.addData("rpm goal", Shooter.controller.goal)

        telemetry.addData("Loop Times", elapsedtime.milliseconds())


        telemetry.update()

        elapsedtime.reset()


//        telemetry.addData("x", follower.getPose().getX())
//        telemetry.addData("y", follower.getPose().getY())
//        telemetry.addData("heading", follower.getPose().getHeading())

        /*
        Shooter.controller.goal = KineticState(velocity=targetVel)
        joinedTelemetry.addData("Power", Shooter.shooter.power)
        joinedTelemetry.addData("Raw Power", Shooter.leadMotor.power)
        joinedTelemetry.addData("TimeStamp", System.nanoTime())
        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", targetVel)
        joinedTelemetry.addData("KV", Shooter.FeedForward.kV)
        joinedTelemetry.update()
         */
    }

    override fun onStop() {
        BindingManager.reset()
    }
}