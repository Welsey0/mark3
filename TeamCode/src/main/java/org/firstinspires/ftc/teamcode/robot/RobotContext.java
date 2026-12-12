package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.framework.Subsystem;
import org.firstinspires.ftc.teamcode.framework.Supersystem;
import org.firstinspires.ftc.teamcode.hardware.movement.DriveHardware;
import org.firstinspires.ftc.teamcode.hardware.movement.IntakeHardware;
import org.firstinspires.ftc.teamcode.hardware.movement.ShooterHardware;
import org.firstinspires.ftc.teamcode.hardware.movement.TurretHardware;
import org.firstinspires.ftc.teamcode.hardware.sensors.IMUHardware;
import org.firstinspires.ftc.teamcode.hardware.sensors.PinpointHardware;
import org.firstinspires.ftc.teamcode.hardware.sensors.TurretCameraHardware;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.LimelightSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.PositionSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TelemetrySubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;
import org.firstinspires.ftc.teamcode.hardware.movement.KickerHardware;
import org.firstinspires.ftc.teamcode.subsystems.KickerSubsystem;

import java.util.ArrayList;
import java.util.List;

public final class RobotContext {
    public final List<Subsystem> subsystems;
    public final TelemetrySubsystem telemetrySubsystem;
    public final DriveSubsystem drive;
    public final PositionSubsystem position;
    public final ShooterSubsystem shooter;
    public final IntakeSubsystem intake;
    public final AutoDriveSubsystem autodrive;
    public final TurretSubsystem turret;
    public final LimelightSubsystem limelight;
    public final KickerSubsystem kicker;
    public final List<Supersystem> supersystems;

    private RobotContext(Builder builder) {
        this.subsystems = new ArrayList<>(builder.subsystems);
        this.telemetrySubsystem = builder.telemetrySubsystem;
        this.drive = builder.drive;
        this.position = builder.position;
        this.shooter = builder.shooter;
        this.intake = builder.intake;
        this.autodrive = builder.autodrive;
        this.turret = builder.turret;
        this.limelight = builder.limelight;
        this.kicker = builder.kicker;
        this.supersystems = new ArrayList<>(builder.supersystems);
        this.subsystems.add(telemetrySubsystem);
    }

    public static Builder builder(HardwareMap hardwareMap, Telemetry telemetry) {
        return new Builder(hardwareMap, telemetry);
    }

    public void init() {
        for (Subsystem subsystem : subsystems) {
            subsystem.init();
        }
        for (Supersystem supersystem : supersystems) {
            supersystem.init();
        }
    }

    public void periodic() {
        for (Subsystem subsystem : subsystems) {
            if (subsystem != telemetrySubsystem) {
                subsystem.periodic();
            }
        }
        for (Supersystem supersystem : supersystems) {
            supersystem.periodic();
        }
        telemetrySubsystem.periodic();
    }

    public void stop() {
        for (int i = subsystems.size() - 1; i >= 0; i--) {
            subsystems.get(i).stop();
        }
        for (int i = supersystems.size() - 1; i >= 0; i--) {
            supersystems.get(i).stop();
        }
    }

    public DriveSubsystem drive() {
        return drive;
    }

    public PositionSubsystem position() {
        return position;
    }

    public ShooterSubsystem shooter() {
        return shooter;
    }

    public IntakeSubsystem intake() {
        return intake;
    }

    public TurretSubsystem turret() {
        return turret;
    }

    public AutoDriveSubsystem autonomous() {
        return autodrive;
    }

    public LimelightSubsystem limelight() { return limelight; }

    public KickerSubsystem kicker() { return kicker; }

    public List<Supersystem> supersystems() {
        return new ArrayList<>(supersystems);
    }

    public static final class Builder {
        private final HardwareMap hardwareMap;
        private final TelemetrySubsystem telemetrySubsystem;
        private final List<Subsystem> subsystems = new ArrayList<>();
        private DriveSubsystem drive;
        private PositionSubsystem position;
        private ShooterSubsystem shooter;
        private IntakeSubsystem intake;
        private TurretSubsystem turret;
        private LimelightSubsystem limelight;
        private AutoDriveSubsystem autodrive;
        private KickerSubsystem kicker;
        private final List<Supersystem> supersystems = new ArrayList<>();
        private boolean includeAutonomousSupersystem = false;

        private Builder(HardwareMap hardwareMap, Telemetry telemetry) {
            if (hardwareMap == null) {
                throw new RobotInitializationException("RobotContext", "HardwareMap is null");
            }
            this.hardwareMap = hardwareMap;
            telemetrySubsystem = new TelemetrySubsystem(telemetry);
        }

        public Builder withDrive() {
            requireUnset(drive, "DriveSubsystem");
            DriveHardware hardware = new DriveHardware();
            initialize("DriveSubsystem", hardware);
            drive = new DriveSubsystem(hardware);
            telemetrySubsystem.addSource(drive);
            subsystems.add(drive);
            return this;
        }

        public Builder withPosition(boolean useImu, boolean usePinpoint) {
            requireUnset(position, "PositionSubsystem");
            if (!useImu && !usePinpoint) {
                throw new RobotInitializationException(
                        "PositionSubsystem", "at least one position sensor must be selected");
            }
            IMUHardware imu = useImu ? initialize("IMUHardware", new IMUHardware()) : null;
            PinpointHardware pinpoint =
                    usePinpoint ? initialize("PinpointHardware", new PinpointHardware()) : null;
            position = new PositionSubsystem(imu, pinpoint);
            telemetrySubsystem.addSource(position);
            subsystems.add(position);
            return this;
        }

        public Builder withShooter() {
            return withShooter(
                    Constants.Shooter.CONFIGURATION,
                    Constants.Shooter.TOP,
                    Constants.Shooter.BOTTOM);
        }

        public Builder withShooter(
                Constants.Shooter.Configuration configuration,
                String primaryMotorName,
                String secondaryMotorName) {
            requireUnset(shooter, "ShooterSubsystem");
            ShooterHardware hardware = new ShooterHardware(
                    configuration, primaryMotorName, secondaryMotorName);
            initialize("ShooterSubsystem", hardware);
            shooter = new ShooterSubsystem(hardware);
            subsystems.add(shooter);
            return this;
        }

        public Builder withIntake() {
            return withIntake(
                    Constants.Intake.CONFIGURATION,
                    Constants.Intake.ACTUATORS);
        }

        public Builder withIntake(
                Constants.Intake.Configuration configuration,
                String[] actuatorNames) {
            requireUnset(intake, "IntakeSubsystem");
            IntakeHardware hardware = new IntakeHardware(configuration, actuatorNames);
            initialize("IntakeSubsystem", hardware);
            intake = new IntakeSubsystem(hardware);
            telemetrySubsystem.addSource(intake);
            subsystems.add(intake);
            return this;
        }

        public Builder withKicker() {
            return withKicker(
                    Constants.Kicker.CONFIGURATION,
                    Constants.Kicker.ACTUATORS);
        }

        public Builder withKicker(
                Constants.Kicker.Configuration configuration,
                String[] actuatorNames) {
            requireUnset(kicker, "KickerSubsystem");
            KickerHardware hardware = new KickerHardware(configuration, actuatorNames);
            initialize("KickerSubsystem", hardware);
            kicker = new KickerSubsystem(hardware);
            telemetrySubsystem.addSource(kicker);
            subsystems.add(kicker);
            return this;
        }


        public Builder withTurret() {
            return withTurret(
                    Constants.Turret.CONFIGURATION,
                    Constants.Turret.MOTORS,
                    Constants.Turret.ROTATIONACTUATORS,
                    Constants.Turret.PRESET_SERVO);
        }

        public Builder withTurret(
                Constants.Turret.Configuration configuration,
                String[] motorNames,
                String[] rotationActuators) {
            return withTurret(configuration, motorNames, rotationActuators, null);
        }

        public Builder withTurret(
                Constants.Turret.Configuration configuration,
                String[] motorNames,
                String[] rotationActuators,
                String presetServoName) {
            requireUnset(turret, "TurretSubsystem");
            TurretHardware hardware = new TurretHardware(
                    configuration, motorNames, rotationActuators, presetServoName);
            initialize("TurretSubsystem", hardware);
            turret = new TurretSubsystem(hardware);
            telemetrySubsystem.addSource(turret);
            subsystems.add(turret);
            return this;
        }

        public Builder withAutonomousSupersystem() {
            requireDependency(autodrive, "AutonomousSupersystem", "AutoDriveSubsystem");
            if (includeAutonomousSupersystem) {
                throw new RobotInitializationException("AutonomousSupersystem", "selected more than once");
            }
            includeAutonomousSupersystem = true;
            return this;
        }

        public Builder withAutoDrive() {
            requireUnset(autodrive, "AutoDriveSubsystem");
            requireDependency(drive, "AutoDriveSubsystem", "DriveSubsystem");
            requireDependency(position, "AutoDriveSubsystem", "PositionSubsystem");
            autodrive = new AutoDriveSubsystem(drive, position);
            telemetrySubsystem.addSource(autodrive);
            subsystems.add(autodrive);
            return this;
        }

        public Builder withSupersystem(Supersystem supersystem) {
            if (supersystem == null) {
                throw new RobotInitializationException("RobotContext", "supersystem cannot be null");
            }
            supersystems.add(supersystem);
            return this;
        }

        public RobotContext build() {
            if (subsystems.isEmpty()) {
                throw new RobotInitializationException(
                        "RobotContext", "no subsystems were selected for this opmode");
            }
            RobotContext context = new RobotContext(this);
            if (includeAutonomousSupersystem) {
                context.supersystems.add(new AutonomousSupersystem(context));
            }
            return context;
        }

        private <T> T initialize(String name, T hardware) {
            try {
                if (hardware instanceof org.firstinspires.ftc.teamcode.framework.Hardware) {
                    ((org.firstinspires.ftc.teamcode.framework.Hardware) hardware).init(hardwareMap);
                }
                return hardware;
            } catch (RobotInitializationException exception) {
                throw exception;
            } catch (RuntimeException exception) {
                throw new RobotInitializationException(name, exception.getMessage(), exception);
            }
        }

        private static void requireDependency(
                Object dependency, String subsystem, String dependencyName) {
            if (dependency == null) {
                throw new RobotInitializationException(
                        subsystem, dependencyName + " must be selected first");
            }
        }

        private static void requireUnset(Object value, String name) {
            if (value != null) {
                throw new RobotInitializationException(name, "selected more than once");
            }
        }
    }
}
