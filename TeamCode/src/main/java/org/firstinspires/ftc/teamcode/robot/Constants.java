package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;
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
@Config
public final class Constants {
    private Constants() {}

    @Config
    public static class Drive {
        public static String FRONT_LEFT = "FL";
        public static String BACK_LEFT = "BL";
        public static String FRONT_RIGHT = "FR";
        public static String BACK_RIGHT = "BR";

        // TeleOp tuning
        public static double TELEOP_POWER_SCALE = 1.0;
        public static double ROTATION_POWER_SCALE = 1.0;
        public static double SLOW_MODE_SCALE = 0.35;
        public static double JOYSTICK_DEADZONE = 0.05;
        public static double FORWARD_INPUT_SIGN = -1.0;
        public static double STRAFE_INPUT_SIGN = 1.0;
        public static double TURN_INPUT_SIGN = 1.0;
        public static boolean FIELD_CENTRIC_ENABLED = false;
        public static double HEADING_OFFSET_RADIANS = 0.0;
        public static boolean ZERO_POWER_BRAKE = true;
        public static boolean FRONT_LEFT_REVERSED = true;
        public static boolean BACK_LEFT_REVERSED = true;
        public static boolean FRONT_RIGHT_REVERSED = false;
        public static boolean BACK_RIGHT_REVERSED = true;
        public static AutoDriveSubsystem.MotionProfile MOTION_PROFILE = new AutoDriveSubsystem.MotionProfile(800, 800);
    }
    @Config
    public static class Shooter {
        public enum Configuration {
            SINGLE_WHEEL,
            DOUBLE_WHEEL,
            TWIN_SINGLE_WHEEL
        }

        public static Configuration CONFIGURATION = Configuration.DOUBLE_WHEEL;
        public static String TOP = "shooterTop";
        public static String BOTTOM = "shooterBottom";
        public static boolean TOP_REVERSED = false;
        public static boolean BOTTOM_REVERSED = false;
        public static boolean ZERO_POWER_BRAKE = false;
        public static double INPUT_SIGN = 1.0;
        public static double POWER_SCALE = 1.0;
    }
    @Config
    public static class Turret {
        public enum Configuration {
            MOTOR,
            SERVO,
            CRSERVO
        }

        public static Configuration CONFIGURATION = Configuration.CRSERVO;
        public static String[] MOTORS = {"shooter"};
        public static String[] ROTATIONACTUATORS = {"turretRotationLeft", "turretRotationRight"};
        public static String PRESET_SERVO = "turretPreset";

        public static boolean MOTOR_REVERSED = true;
        public static boolean[] ROTATIONACTUATOR_REVERSED = {false, true};
        public static boolean ZERO_POWER_BRAKE = false;
        public static double POWER_SCALE = 1.0;

        public static double PRESET_POLLEN_POS = 0;
        public static double PRESET_NECTAR_POS = 1;

        public static double kP = 0.002;
        public static double kI = 0.0;
        public static double kD = 0.0001;
        public static double kF = 0.00035;

        public static double TICKS_PER_REV = 28.0;
        public static double VELOCITY_TOLERANCE_RPM = 50.0;
        public static double MAX_SHOOTER_RPM = 6000.0;
        public static double DEFAULT_ROTATION = 0.2;
    }
    @Config
    public static class Sensors {

        public final static String TURRET_CAMERA_NAME = "limelight";
        public final static int TURRET_POLL_RATE = 100;
        public static String IMU_NAME = "imu";
        public static RevHubOrientationOnRobot HUB_ORIENTATION = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP
        );

        public static String PINPOINT_NAME = "pinpoint";
        public static double PINPOINT_X_OFFSET = 62.0469;
        public static double PINPOINT_Y_OFFSET = -157.9680;
        public static GoBildaPinpointDriver.GoBildaOdometryPods PINPOINT_ENCODER_RESOLUTION = GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD;
        public static GoBildaPinpointDriver.EncoderDirection PINPOINT_X_ENCODER_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        public static GoBildaPinpointDriver.EncoderDirection PINPOINT_Y_ENCODER_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    }
    @Config
    public static class Intake {
        public enum Configuration {
            MOTOR,
            SERVO
        }

        public static Configuration CONFIGURATION = Configuration.MOTOR;
        public static String[] ACTUATORS = new String[]{"intake1", "intake2"};
        public static boolean ACTUATOR_REVERSED = false;
        public static boolean ZERO_POWER_BRAKE = false;
        public static double INTAKE_POWER = 1.0;
    }
    @Config
    public static class Kicker {
        public enum Configuration {
            MOTOR,
            SERVO
        }

        public static Configuration CONFIGURATION = Configuration.MOTOR;
        public static String[] ACTUATORS = new String[]{"kicker"};
        public static boolean ACTUATOR_REVERSED = true;
        public static boolean ZERO_POWER_BRAKE = false;
        public static double INTAKE_POWER = 1.0;
    }
}