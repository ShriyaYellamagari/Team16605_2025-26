//Pedropathing
import ShooterTuner.Companion.targetVel
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import dev.nextftc.bindings.button
import dev.nextftc.control.KineticState
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.impl.MotorEx
import dev.nextftc.hardware.powerable.SetPower
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake
import org.firstinspires.ftc.teamcode.subsystems.Outtake.outtake1
import org.firstinspires.ftc.teamcode.subsystems.Outtake.outtake2
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear


@TeleOp(name = "TeleOp Program")
class TeleOpProgram : NextFTCOpMode() {

    val joinedTelemetry = JoinedTelemetry(PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder)


    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Outtake),
            BulkReadComponent,
            BindingsComponent
        )
    }

    override fun onStartButtonPressed() {
        val driverControlled = PedroDriverControlled(
            -Gamepads.gamepad1.leftStickY,
            -Gamepads.gamepad1.leftStickX,
            -Gamepads.gamepad1.rightStickX
        )
        driverControlled()


        //------ INTAKE - DPAD U+D (changees power) ------
        Gamepads.gamepad1.dpadUp whenBecomesTrue {
            intake.power = (intake.power + 0.1).coerceAtMost(1.0)
            //SetPower(intake,((intake.power + 0.1).coerceAtMost(1.0)) )
        }
        Gamepads.gamepad1.dpadDown whenBecomesTrue {
            intake.power = (intake.power - 0.1).coerceAtLeast(0.0)
        }


        //------ OUTTAKE - DPAD R+L (changes power) ------
        Gamepads.gamepad1.dpadRight whenBecomesTrue {
            outtake1.power = (outtake1.power + 0.005).coerceAtMost(1.0)
            outtake2.power = (outtake2.power + 0.005).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadLeft whenBecomesTrue {
            outtake1.power = (outtake1.power - 0.005).coerceAtLeast(0.0)
            outtake2.power = (outtake2.power - 0.005).coerceAtLeast(0.0)
        }


        //------ INTAKE - BUMPERS (hold) ------
        Gamepads.gamepad1.rightBumper whenBecomesTrue Intake.intakeOn whenBecomesFalse Intake.intakeStop
        Gamepads.gamepad1.leftBumper whenBecomesTrue Intake.intakeReverse whenBecomesFalse Intake.intakeStop
        Gamepads.gamepad1.y whenBecomesTrue Intake.intakeHalfReverse whenBecomesFalse Intake.intakeStop


        //------ OUTTAKE - BUTTON X ------
        button { gamepad1.x }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }

        //------ OUTTAKE - BUTTON START------
        button { gamepad1.start }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeHalfOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }


        //------ INTAKE - BUTTON B ------
        button { gamepad1.b }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeOn() }
            .whenBecomesFalse { Intake.intakeStop() }


        //------ INTAKE - BUTTON A ------
        button { gamepad1.a }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeHalfOn() }
            .whenBecomesFalse { Intake.intakeStop() }

        //------ INTAKE - BUTTON A ------
        button { gamepad1.a }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeHalfOn() }
            .whenBecomesFalse { Intake.intakeStop() }

    }

    override fun onUpdate() {
        telemetry.addData("Intake Power", intake.power)
        telemetry.addData("Outtake1 power", outtake1.power)
        telemetry.addData("Outtake1 power", outtake2.power)


//        telemetry.addData("x", getPose().getX())
//        telemetry.addData("y", getPose().getY())
//        telemetry.addData("heading", getPose().getHeading())
        telemetry.update()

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
}