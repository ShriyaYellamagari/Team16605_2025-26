package org.firstinspires.ftc.teamcode.OpModes

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotorEx


@TeleOp(name = "TeleOp shooter")
class shootertest : LinearOpMode(){
    override fun runOpMode() {
        val motor1 = hardwareMap.get(DcMotorEx::class.java, "motor1")
        val motor2 = hardwareMap.get(DcMotorEx::class.java, "motor2")
        val intake = hardwareMap.get(DcMotorEx::class.java, "intake")

        var outtakeOn = false
        var intakeOn = false
        var xPressed = false
        var rightBumperPressed = false


        waitForStart()
        while (opModeIsActive()) {
            motor1.power = gamepad1.right_trigger.toDouble()
            motor2.power = -gamepad1.right_trigger.toDouble()
            intake.power = -gamepad1.left_trigger.toDouble()

            /*
            if (gamepad1.x && !xPressed) {
                outtakeOn = !outtakeOn
                xPressed = true
            } else if (!gamepad1.x) {
                xPressed = false
            }

            // Toggle intake with right bumper
            if (gamepad1.right_bumper && !rightBumperPressed) {
                intakeOn = !intakeOn
                rightBumperPressed = true
            } else if (!gamepad1.right_bumper) {
                rightBumperPressed = false
            }

            // Set motor powers
            if (outtakeOn) {
                motor1.power = 1.0
                motor2.power = -1.0
            } else {
                motor1.power = 0.0
                motor2.power = 0.0
            }

            if (intakeOn) {
                intake.power = -1.0
            } else {
                intake.power = 0.0
            }

            telemetry.addData("Outtake", if (outtakeOn) "ON" else "OFF")
            telemetry.addData("Intake", if (intakeOn) "ON" else "OFF")
            telemetry.addData("Outtake power", motor1.power)
            telemetry.addData("Intake power", intake.power)
            telemetry.update()
             */

        }
    }
}