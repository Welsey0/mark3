package org.firstinspires.ftc.teamcode.robot;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;

/**
 * Central repository for all robot constants.
 * <p>
 * Keep robot configuration in one place so tuning and maintenance are easy.
 * If a value changes on the robot, this is the place to update it.
 */
@Configurable
public final class Constants {
    private Constants() {}

    @Configurable
    public static final class Drive {
        public static final String FRONT_LEFT = "FL";
        public static final String BACK_LEFT = "BL";
        public static final String FRONT_RIGHT = "FR";
        public static final String BACK_RIGHT = "BR";

        // TeleOp tuning
        public static final double TELEOP_POWER_SCALE = 1.0;
        public static final double ROTATION_POWER_SCALE = 1.0;
        public static final double SLOW_MODE_SCALE = 0.35;
        public static final double JOYSTICK_DEADZONE = 0.05;
        public static final double FORWARD_INPUT_SIGN = -1.0;
        public static final double STRAFE_INPUT_SIGN = 1.0;
        public static final double TURN_INPUT_SIGN = 1.0;
        public static final boolean FIELD_CENTRIC_ENABLED = false;
        public static final double HEADING_OFFSET_RADIANS = 0.0;
        public static final boolean ZERO_POWER_BRAKE = true;
        public static final boolean FRONT_LEFT_REVERSED = true;
        public static final boolean BACK_LEFT_REVERSED = true;
        public static final boolean FRONT_RIGHT_REVERSED = false;
        public static final boolean BACK_RIGHT_REVERSED = true;
        public static final AutoDriveSubsystem.MotionProfile MOTION_PROFILE = new AutoDriveSubsystem.MotionProfile(800, 800);
    }
    @Configurable
    public static final class Shooter {
        public enum Configuration {
            SINGLE_WHEEL,
            DOUBLE_WHEEL,
            TWIN_SINGLE_WHEEL
        }

        public static final Configuration CONFIGURATION = Configuration.DOUBLE_WHEEL;
        public static final String TOP = "shooterTop";
        public static final String BOTTOM = "shooterBottom";
        public static final boolean TOP_REVERSED = false;
        public static final boolean BOTTOM_REVERSED = false;
        public static final boolean ZERO_POWER_BRAKE = false;
        public static final double INPUT_SIGN = 1.0;
        public static final double POWER_SCALE = 1.0;
    }
    @Configurable
    public static class Turret {
        public enum Configuration {
            MOTOR,
            SERVO,
            CRSERVO
        }

        public static final Configuration CONFIGURATION = Configuration.CRSERVO;
        public static final String[] MOTORS = {"shooter"};
        public static final String[] ROTATIONACTUATORS = {"turretRotationLeft", "turretRotationRight"};
        public static final String PRESET_SERVO = "turretPreset";

        public static final boolean MOTOR_REVERSED = false;
        public static final boolean ROTATIONACTUATOR_REVERSED = false;
        public static final boolean ZERO_POWER_BRAKE = false;
        public static final double POWER_SCALE = 1.0;

        public static final double PRESET_POLLEN_POS = 0.2;
        public static final double PRESET_NECTAR_POS = 0.8;

        public static double kP = 0.002;
        public static double kI = 0.0;
        public static double kD = 0.0001;
        public static double kF = 0.00035;

        public static double TICKS_PER_REV = 28.0;
        public static double VELOCITY_TOLERANCE_RPM = 50.0;
        public static double MAX_SHOOTER_RPM = 6000.0;
    }
    @Configurable
    public static final class Sensors {

        public final static String TURRET_CAMERA_NAME = "limelight";
        public final static int TURRET_POLL_RATE = 100;
        public static final String IMU_NAME = "imu";
        public static final RevHubOrientationOnRobot HUB_ORIENTATION = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP
        );

        public static final String PINPOINT_NAME = "pinpoint";
        public static final double PINPOINT_X_OFFSET = 62.0469;
        public static final double PINPOINT_Y_OFFSET = -157.9680;
        public static final GoBildaPinpointDriver.GoBildaOdometryPods PINPOINT_ENCODER_RESOLUTION = GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD;
        public static final GoBildaPinpointDriver.EncoderDirection PINPOINT_X_ENCODER_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        public static final GoBildaPinpointDriver.EncoderDirection PINPOINT_Y_ENCODER_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    }
    @Configurable
    public static final class Intake {
        public enum Configuration {
            MOTOR,
            SERVO
        }

        public static final Configuration CONFIGURATION = Configuration.MOTOR;
        public static final String[] ACTUATORS = new String[]{"intake1", "intake2"};
        public static final boolean ACTUATOR_REVERSED = false;
        public static final boolean ZERO_POWER_BRAKE = false;
        public static final double INTAKE_POWER = 1.0;
    }
}