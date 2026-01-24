package org.firstinspires.ftc.teamcode.subsystems

import android.util.Log
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.ParallelDeadlineGroup
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.commands.groups.ParallelRaceGroup
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.units.rad
import dev.nextftc.extensions.pedro.TurnTo
import dev.nextftc.hardware.controllable.RunToVelocity
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shootDist
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shootDistMK

object Commands {
    fun shootSequenceOn(dist: Double) = // for use in teleop
        SequentialGroup(
            ParallelDeadlineGroup(Delay(2.0), shootDist(dist)),
            Intake.intakeOn
    )

    fun shootSequenceOnMK(dist: Double) = // for use in teleop
        SequentialGroup(
            ParallelDeadlineGroup(Delay(2.0), shootDistMK(dist)),
            Intake.intakeOn
        )
    fun shootSequenceOnTeleOp(vel: Double) = // for use in teleop
        SequentialGroup(
            ParallelDeadlineGroup(Delay(2.0),RunToVelocity(Shooter.controller, vel, tolerance = KineticState(velocity = 30.0))),
            Intake.intakeOn // al
        )

    fun shootSequenceOff() =
        ParallelGroup(
            InstantCommand({ Shooter.controller.goal= KineticState(velocity=0.0)}),
            Intake.intakeStop
            )

    fun shootSequence(dist: Double, time: Double = 4.0) = // for use in teleop
        SequentialGroup(
            shootSequenceOn(dist),
            Delay(time), // How long to shoot for
            shootSequenceOff()
        )

    fun shootSequenceMK(dist: Double, time: Double = 4.0) = // for use in Auto far
        SequentialGroup(
            shootSequenceOnMK(dist),
            Delay(time), // How long to shoot for
            shootSequenceOff()
        )

    fun shootSequenceTeleOp(vel: Double, time: Double = 4.0) = // for use in auto
        SequentialGroup(
            shootSequenceOnTeleOp(vel),
            Delay(time), // How long to shoot for
            shootSequenceOff()
        )

    /*fun autoTurn(heading: () -> Double) = // for use in auto
        SequentialGroup(
            InstantCommand{ TurnTo(Poses.getAngleBlue(heading.invoke()).rad).schedule()}
        )*/
}











