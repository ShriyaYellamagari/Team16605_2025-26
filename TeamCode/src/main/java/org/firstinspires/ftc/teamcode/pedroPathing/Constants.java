package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.PinpointConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
public class Constants {

    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(24.6/2.205)
            .forwardZeroPowerAcceleration(-41.62415658653302)
            .lateralZeroPowerAcceleration(-56.56586226364213)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.075,0,0.008,0.028))
            .headingPIDFCoefficients(new PIDFCoefficients(1.2,0,0.07,0.0039))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.03,0,0.00005,0.6,0.02))
            .centripetalScaling(0.00041)
            //.turnHeadingErrorThreshold(Math.toRadians(10.0))
            //.holdPointHeadingScaling(1.0)
            ;

    /*
            .mass(24/2.205)
            .forwardZeroPowerAcceleration(-48.54149398185433)
            .lateralZeroPowerAcceleration(-64.51153016163259)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.08,0,0.01,0.04))
            .headingPIDFCoefficients(new PIDFCoefficients(2.5,0,0.13,0.05))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.03,0,0.00001,0.6,0.01))
            .centripetalScaling(0.000001)
            //.turnHeadingErrorThreshold(Math.toRadians(10.0))
            .holdPointHeadingScaling(1.0)
            ;
     */

    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1.0)
            .rightFrontMotorName("front_Right")
            .rightRearMotorName("rear_Right")
            .leftRearMotorName("rear_Left")
            .leftFrontMotorName("front_Left")
            .leftFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .xVelocity(69.07104011595719)
            .yVelocity(52.15486253152682)
            .useVoltageCompensation(true)
            .useBrakeModeInTeleOp(true)
            ;


    /*
            .maxPower(1.0)
            .rightFrontMotorName("front_Right")
            .rightRearMotorName("rear_Right")
            .leftRearMotorName("rear_Left")
            .leftFrontMotorName("front_Left")
            .leftFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .leftRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .useVoltageCompensation(true)
            .useBrakeModeInTeleOp(true)
            .xVelocity(67.97881647545523)
            .yVelocity(49.623122808501485)
            ;
     */

    public static PinpointConstants localizerConstants = new PinpointConstants()
            .forwardPodY(0.375)
            .strafePodX(4.05)
            .distanceUnit(DistanceUnit.INCH)
            .hardwareMapName("pinpoint")
            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            ;

    /*
            .forwardPodY(0.375)
            .strafePodX(4.05)
            .distanceUnit(DistanceUnit.INCH)
            .hardwareMapName("pinpoint")
            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            ;
     */


    public static PathConstraints pathConstraints = new PathConstraints(
            0.99,
            100,
            1.15,
            1.0
    );

            /*
            0.99,
            100,
            1.1,
            1
             */


    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .pinpointLocalizer(localizerConstants)
                .build();
    }
}


