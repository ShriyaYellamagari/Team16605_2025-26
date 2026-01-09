package org.firstinspires.ftc.teamcode.opModes.test

import android.util.Log
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.ftc.NextFTCOpMode
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity


@Autonomous(name = "shooterTest_rpm")
class ShooterTestRPM : NextFTCOpMode() {
    init {
        addComponents(
            SubsystemComponent(Shooter),
            BulkReadComponent
        )
    }

    private val autonomousRoutine: Command
        get() = SequentialGroup(
            /*InstantCommand { Shooter.controller.goal = KineticState(velocity = 400.0) },
            Delay(2.0),
            InstantCommand { Shooter.controller.goal = KineticState(velocity = 0.0) },

             */
            RunToVelocity(Shooter.controller, 3000.0),
                    Delay(2.0)

            )

    override fun onStartButtonPressed() {
        autonomousRoutine()
    }

    override fun onInit() {
        Shooter.controller.goal = KineticState(velocity = 0.0)
    }

    override fun onUpdate() {
        Log.d("rpm goal", Shooter.controller.goal.toString())
        //telemetry.addData("rpm goal", Shooter.controller.goal)
    }

}