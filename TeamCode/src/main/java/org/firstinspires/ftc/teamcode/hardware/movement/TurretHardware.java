package org.firstinspires.ftc.teamcode.hardware.movement;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import java.util.ArrayList;
import java.util.List;
import org.firstinspires.ftc.teamcode.framework.Hardware;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.robot.Constants;

public class TurretHardware implements Hardware {
    private final List<DcMotor> motors = new ArrayList<>();
    private final List<DcMotor> rotationMotors = new ArrayList<>();
    private final List<Servo> rotationServos = new ArrayList<>();
    private Servo presetServo;

    private final Constants.Turret.Configuration configuration;
    private final String[] motorNames;
    private final String[] rotationActuators;
    private final String presetServoName;

    public TurretHardware() {
        this(
                Constants.Turret.CONFIGURATION,
                Constants.Turret.MOTORS,
                Constants.Turret.ROTATIONACTUATORS,
                Constants.Turret.PRESET_SERVO
        );
    }

    public TurretHardware(
            Constants.Turret.Configuration configuration,
            String[] motorNames,
            String[] rotationActuators) {
        this(configuration, motorNames, rotationActuators, null);
    }

    public TurretHardware(
            Constants.Turret.Configuration configuration,
            String[] motorNames,
            String[] rotationActuators,
            String presetServoName) {
        if (configuration == null || motorNames == null || rotationActuators == null) {
            throw new IllegalArgumentException(
                    "turret configuration, motor names, and rotation actuator names are required");
        }

        this.configuration = configuration;
        this.motorNames = motorNames;
        this.rotationActuators = rotationActuators;
        this.presetServoName = presetServoName;
    }

    @Override
    public void init(HardwareMap hardwareMap) {
        motors.clear();
        rotationMotors.clear();
        rotationServos.clear();
        presetServo = null;

        try {
            for (String motorName : motorNames) {
                DcMotor motor = hardwareMap.dcMotor.get(motorName);
                motor.setDirection(
                        Constants.Turret.MOTOR_REVERSED
                                ? DcMotor.Direction.REVERSE
                                : DcMotor.Direction.FORWARD
                );
                motor.setZeroPowerBehavior(
                        Constants.Turret.ZERO_POWER_BRAKE
                                ? DcMotor.ZeroPowerBehavior.BRAKE
                                : DcMotor.ZeroPowerBehavior.FLOAT
                );
                motors.add(motor);
            }

            for (String actuator : rotationActuators) {
                if (configuration == Constants.Turret.Configuration.MOTOR) {
                    DcMotor rotationMotor = hardwareMap.dcMotor.get(actuator);
                    rotationMotor.setDirection(
                            Constants.Turret.ROTATIONACTUATOR_REVERSED
                                    ? DcMotor.Direction.REVERSE
                                    : DcMotor.Direction.FORWARD
                    );
                    rotationMotor.setZeroPowerBehavior(
                            Constants.Turret.ZERO_POWER_BRAKE
                                    ? DcMotor.ZeroPowerBehavior.BRAKE
                                    : DcMotor.ZeroPowerBehavior.FLOAT
                    );
                    rotationMotors.add(rotationMotor);
                } else {
                    Servo rotationServo = hardwareMap.servo.get(actuator);
                    if (Constants.Turret.ROTATIONACTUATOR_REVERSED) {
                        rotationServo.setDirection(Servo.Direction.REVERSE);
                    }
                    rotationServos.add(rotationServo);
                }
            }

            if (presetServoName != null && !presetServoName.isEmpty()) {
                presetServo = hardwareMap.servo.get(presetServoName);
            }
        } catch (RuntimeException exception) {
            throw new RobotInitializationException(
                    "TurretHardware",
                    "check the configured turret motor, rotation actuator, and preset servo names",
                    exception);
        }
    }

    /**
     * Set the power of the main turret motors.
     * @param power the power to set, in the range [-1, 1]
     */
    public void setPower(double power) {
        double scaledPower = power * Constants.Turret.POWER_SCALE;
        for (DcMotor motor : motors) {
            motor.setPower(scaledPower);
        }
    }

    /**
     * Set the power or position of the turret rotation actuators.
     * @param value power [-1, 1] for motors, or position [0, 1] for standard servos
     */
    public void setRotationPower(double value) {
        if (configuration == Constants.Turret.Configuration.MOTOR) {
            double scaledPower = value * Constants.Turret.POWER_SCALE;
            for (DcMotor motor : rotationMotors) {
                motor.setPower(scaledPower);
            }
        } else {
            for (Servo servo : rotationServos) {
                servo.setPosition(value);
            }
        }
    }

    /**
     * Set the position of the optional preset servo.
     * @param position target servo position in the range [0, 1]
     */
    public void setPresetPosition(double position) {
        if (presetServo != null) {
            presetServo.setPosition(position);
        }
    }

    @Override
    public void stop() {
        setPower(0);
        if (configuration == Constants.Turret.Configuration.MOTOR) {
            setRotationPower(0);
        }
    }
}
