package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.hardware.impl.CRServoEx
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower

object Intake : Subsystem {

    val intake = CRServoEx("intake")
    private const val intakePower = 1.0

    val intakeOn = SetPower(intake, -intakePower).requires(this)
    val intakeReverse = SetPower(intake, intakePower).requires(this)
    val intakeStop = SetPower(intake, 0.0).requires(this)

    override fun initialize() {
        intakeStop.schedule()
    }

}
