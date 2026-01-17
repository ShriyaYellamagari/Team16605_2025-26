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
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.commands.utility.LambdaCommand
import dev.nextftc.extensions.pedro.PedroComponent


@Configurable
object Shooter : Subsystem {


    val leadMotor = MotorEx("motor1").brakeMode()

    val followerMotor = MotorEx("motor2").brakeMode().reversed()

    val shooter = VoltageCompensatingMotor(MotorGroup(leadMotor, followerMotor), PedroComponent.follower.drivetrain::getVoltage)


    val gear = 1.0 //3.61 * 5.23
    val nom = 12.0
    val rpm = 5960.0
    val kVGuess = (12/nom)*(1/(rpm/gear)) // v*min/rot

    var shooterRPM = 2500.0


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

//cant do a distance of 49.48656197076203
    //TODO: dist (in) to vel (rpm)
    val dist = mapOf(
        //close triangle
        55.41401712241588 to 2120.0,
        55.51166746358164 to 2120.0,
       // 57.341905446012404 to 2120.0,
        57.35398428964198 to 2121.0,
       // 59.59258018713158 to 2123.0,
        59.797773953381416 to 2123.0,
        61.7740110464184 to 2124.0,
        //63.612405303125826 to 2124.0,
        63.621340951130215 to 2124.0,
        66.27877734919471 to 2124.0,
        66.43491717070643 to 2124.0,
        //66.50644644160147 to 2124.0,
        66.54665727471027 to 2124.0,
        68.27821828335122 to 2108.0,
        73.66955975105805 to 2110.0,
        75.52631470565512 to 2110.0,
        77.26500530204068 to 2107.0,
        79.20787819750717 to 2107.0,
        82.23625623844467 to 2101.0,


        //far triangle
        //124.57637320045204 to
    )

    val interp = SplineInterpolator()


    val vel = interp.interpolate(
        dist.keys.toDoubleArray(),
        dist.values.toDoubleArray()
    )



    fun shootDist(targetDist: Double) =  RunToVelocity(controller,

        /*if(vel.isValidPoint(targetDist)) {
            vel.value(targetDist)
        }
        else if(targetDist<=dist.keys.elementAt(0)){
            1900.0
        }
        else{
            2400.0
        }*/
        shooterRPM

        , 30.0)


//    Shooter.shootDist(30.0)
//    // Or dynamically calculate distance and shoot
//    val distanceToTarget = calculateDistance() // your distance sensor/vision
//    Shooter.shootDist(distanceToTarget)
}