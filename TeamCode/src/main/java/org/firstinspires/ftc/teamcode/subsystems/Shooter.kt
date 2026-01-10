package org.firstinspires.ftc.teamcode.subsystems

import com.bylazar.configurables.annotations.Configurable
import dev.nextftc.control.KineticState
import dev.nextftc.control.builder.controlSystem
import dev.nextftc.control.feedback.PIDCoefficients
import dev.nextftc.control.feedforward.BasicFeedforward
import dev.nextftc.control.feedforward.BasicFeedforwardParameters
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.functionalInterfaces.ConfiguratorMarker
import dev.nextftc.hardware.controllable.MotorGroup
import dev.nextftc.hardware.controllable.RunToVelocity
import dev.nextftc.hardware.impl.MotorEx
import dev.nextftc.hardware.impl.VoltageCompensatingMotor
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower
import org.apache.commons.math3.analysis.interpolation.SplineInterpolator
import org.firstinspires.ftc.teamcode.subsystems.Shooter.kVGuess
import kotlin.math.abs
import android.util.Log
import dev.nextftc.core.commands.utility.LambdaCommand


@Configurable
object Shooter : Subsystem {


    val leadMotor = MotorEx("motor1").brakeMode()

    val followerMotor = MotorEx("motor2").brakeMode().reversed()

    val shooter = VoltageCompensatingMotor(MotorGroup(leadMotor, followerMotor))


    val gear = 1.0 //3.61 * 5.23
    val nom = 12.0
    val rpm = 5960.0
    val kVGuess = (12/nom)*(1/(rpm/gear)) // v*min/rot

    var shooterRPM_far = 2500.0

    var shooterRPM_farauto = 2250.0
    var shooterRPM_close = 2105.0

    @JvmField
    var PID = PIDCoefficients(0.0025) // TODO: Make it oscillate around the target vel
    // Increase if recover after shooting is too slow. Decrease of overshoots the recovery.

    @JvmField
    var FeedForward = BasicFeedforwardParameters(kV = 0.000188, kS = 0.07) //kv = 0.000188... ks = 0.07, kp = 0.0025


    var controller = controlSystem {
        velPid(PID).basicFF(FeedForward)
    }

    override fun initialize() {
        controller.goal = KineticState(0.0, 0.0, 0.0)
    }




    /*fun shooterOn(vel: Double) = LambdaCommand() //sets velocity of the shooter
        .setStart {
            controller.goal = KineticState(velocity = vel)
        }
        .setIsDone {abs(shooter.velocity - controller.goal.velocity) < 5 } // Returns if the commmand has finished
        .requires(this)
        .setInterruptible(true)*/


    override fun periodic() {
        if(abs(controller.goal.velocity-0.0)<1e-4)
            shooter.power = 0.0
        else
            shooter.power = controller.calculate(KineticState(velocity = shooter.velocity*60/(28*gear)))
        /*controller = controlSystem {
            velPid(PID).basicFF(FeedForward)
        }*/
        Log.d("Shooter Goal", controller.goal.velocity.toString())
        Log.d("Shooter Vel", (shooter.velocity*60.0/(28.0*gear)).toString())
    }


    //TODO: dist (in) to vel (rpm)
    val dist = mapOf(
        0.0 to 0.0,
        1.0 to 1.0
    )
    val interp = SplineInterpolator()

    //val vel = interp.interpolate(dist.keys.toDoubleArray(),
    // dist.values.toDoubleArray())

    //val shootDist = {targetDist: Double -> RunToVelocity(controller, vel.value(targetDist), 5.0) }
}