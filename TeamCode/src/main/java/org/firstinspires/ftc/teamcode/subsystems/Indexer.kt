package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.hardware.rev.RevColorSensorV3
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.ColorSensor
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DigitalChannel
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.ftc.ActiveOpMode
import dev.nextftc.hardware.impl.CRServoEx
import dev.nextftc.hardware.impl.ServoEx
import dev.nextftc.hardware.positionable.SetPosition
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower
import kotlin.collections.get


object Indexer : Subsystem {

    val indexer = CRServoEx("indexer")
    lateinit var sensorPurple: DigitalChannel
    lateinit var sensorGreen: DigitalChannel

    var slotNumber = 0 //tracks which slot (0, 1, 2)

    private const val ROTATE_POWER = 0.7  // Adjust later
    private const val ROTATION_TIME = 1000.0  // Time for 1/3 rotation - ADJUST

    private val timer = ElapsedTime()
    private var isRotating = false

    override fun initialize() {
        //sensorPurple = ActiveOpMode.hardwareMap.get(DigitalChannel::class.java, "sensorPurple")
        //sensorGreen = ActiveOpMode.hardwareMap.get(DigitalChannel::class.java, "sensorGreen")
        indexer.power = 0.0
    }


    // Move 120 degrees
    fun moveSlot() {
        if (isRotating) return  // Prevent multiple calls while rotating

        slotNumber = (slotNumber + 1) % 3  // Cycles 0 to 1 to 2 to 0

        //start rotation
        indexer.power = ROTATE_POWER
        isRotating = true
        timer.reset()
    }


    fun update() {
        if (isRotating && timer.milliseconds() >= ROTATION_TIME) {
            indexer.power = 0.0
            isRotating = false
        }
    }

}
