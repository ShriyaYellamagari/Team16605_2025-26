package org.firstinspires.ftc.teamcode.subsystems

import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.hardware.controllable.MotorGroup
import dev.nextftc.hardware.impl.CRServoEx
import dev.nextftc.hardware.impl.MotorEx
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower

object Outtake : Subsystem {
    var outtakePower = 1.0
    private const val outtakeHalf = 0.5
    val outtake = MotorGroup(
        MotorEx("motor1"),
        MotorEx("motor2").reversed()
    )

    val outtakeOn = SetPower(outtake, outtakePower).requires(this)
    val outtakeHalfOn = SetPower(outtake, outtakeHalf).requires(this)
    val outtakeStop = SetPower(outtake, 0.0).requires(this)
}