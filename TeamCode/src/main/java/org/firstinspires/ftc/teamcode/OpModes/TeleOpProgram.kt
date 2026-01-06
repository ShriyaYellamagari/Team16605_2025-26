//Pedropathing
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.bindings.BindingManager
import dev.nextftc.bindings.button
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.delays.WaitUntil
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.commands.utility.LambdaCommand
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import dev.nextftc.hardware.powerable.SetPower
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake
import org.firstinspires.ftc.teamcode.subsystems.Outtake.outtake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooter
import kotlin.math.abs

@TeleOp(name = "TeleOp Program")
class TeleOpProgram : NextFTCOpMode() {

    val joinedTelemetry = JoinedTelemetry(PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder)

    private lateinit var elapsedtime: ElapsedTime

    val gamepad1a = button { gamepad1.a }
    val gamepad1b = button { gamepad1.b }
    val gamepad1start = button { gamepad1.start }
    val gamepad1x = button { gamepad1.x }
    val gamepad1y = button { gamepad1.y }
    val gamepad1back = button { gamepad1.back }

    val gamepad1_rightBumper = button { gamepad1.right_bumper }

    val gamepad1_leftBumper = button { gamepad1.left_bumper }

    val gamepad1_rightTrigger = button { gamepad1.right_trigger > 0.5}

    val gamepad1_leftTrigger = button { gamepad1.left_trigger  < 0.5}



    var shooterRPM_far = 2105.0
    var shooterRPM_close = 1700.0
    val resetShooter_far = shooterRPM_far
    val resetShooter_close = shooterRPM_close

    //private lateinit var follower: Follower

/*
    val shooterOn = LambdaCommand()
        .setStart {
            Shooter.controller.goal = KineticState(velocity = 3000.0)
        }
        .setIsDone {abs(shooter.velocity - controller.goal) < 5 } // Returns if the commmand has finished
        .requires(this)
        .setInterruptible(true)

 */

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake,Shooter),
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

        gamepad1x
            .toggleOnBecomesTrue()
            .whenBecomesTrue {
                shooterRPM_far = resetShooter_far
                Shooter.controller.goal = KineticState(velocity = shooterRPM_far)

                //WaitUntil { abs(shootervelocity - shooter.goal) < 5 }

            }
            .whenBecomesFalse { Shooter.controller.goal = KineticState(velocity = 0.0) }

        gamepad1back
            .toggleOnBecomesTrue()
            .whenBecomesTrue {
                shooterRPM_close = resetShooter_close
                Shooter.controller.goal = KineticState(velocity = shooterRPM_close)
            }
            .whenBecomesFalse { Shooter.controller.goal = KineticState(velocity = 0.0) }


        //------ SHOOTER - DPAD R+L (FAR) ------
        Gamepads.gamepad1.dpadRight whenBecomesTrue {
            shooterRPM_far = shooterRPM_far + 10.0
            Shooter.controller.goal = KineticState(velocity = shooterRPM_far)
        }
        Gamepads.gamepad1.dpadLeft whenBecomesTrue {
            shooterRPM_far = shooterRPM_far - 10.0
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
            .whenBecomesTrue {Intake.intakeReverse() }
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
            intake.power = (intake.power + 0.1).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadDown whenBecomesTrue {
            intake.power = (intake.power - 0.1).coerceAtLeast(0.0)
        }



        //------ OUTTAKE ------

        /*gamepad1x
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }

        gamepad1start
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeHalfOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }


        //------ OUTTAKE - DPAD R+L (changes power) ------
        Gamepads.gamepad1.dpadRight whenBecomesTrue {
            outtake.power = (outtake.power + 0.01).coerceAtMost(1.0)
        }
        Gamepads.gamepad1.dpadLeft whenBecomesTrue {
            outtake.power = (outtake.power - 0.01).coerceAtLeast(0.0)
        }
         */
    }


    override fun onInit() {
        elapsedtime = ElapsedTime()
        elapsedtime.reset()
        Shooter.controller.goal = KineticState(velocity = 0.0)
    }

    override fun onUpdate() {

        BindingManager.update()
        telemetry.addData("Intake Power", intake.power)

        //telemetry.addData("Outtake Power", outtake.power)

        telemetry.addData("shooterRPM_far", shooterRPM_far)
        //telemetry.addData("shooterRPM close", shooterRPM_close)

        telemetry.addData("rpm goal", Shooter.controller.goal)

        telemetry.addData("Loop Times", elapsedtime.milliseconds());

        telemetry.update()

        elapsedtime.reset();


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