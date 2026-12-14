package org.firstinspires.ftc.teamcode.supersystems;

import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.framework.Supersystem;
import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;

public final class AutonomousSupersystem implements Supersystem {

    private final RobotContext robot;
    private final ElapsedTime taskTimer = new ElapsedTime();

    public Pose2D target;
    public double timeForTask = -1;
    public String[] dfActive = new String[] {};

    public AutonomousSupersystem(RobotContext robotContext) {
        this.robot = robotContext;
    }

    public void resetTaskTimer() {
        taskTimer.reset();
    }

    public enum Decisions {
        nothing,
        next,
        abortToPark
    }

    // Move Intent here (top-level inside AutonomousSupersystem) so Java 8 allows it
    public enum Intent {
        abortToPark,
        nothing
    }

    public final DecisionFactors decisionFactors = new DecisionFactors();

    public Decisions makeDecisions() {
        boolean isCompleted = false;
        boolean isTimedOut = false;
        Intent deadlineIntent = Intent.nothing;

        for (String factor : dfActive) {
            switch (factor) {
                case "completed":
                    isCompleted = decisionFactors.completed();
                    break;
                case "timeToTask":
                    isTimedOut = decisionFactors.timeToTask();
                    break;
                case "deadline":
                    deadlineIntent = decisionFactors.deadline();
                    break;
            }
        }

        if (deadlineIntent == Intent.abortToPark) {
            return Decisions.abortToPark;
        }
        if (isCompleted || isTimedOut) {
            return Decisions.next;
        }
        return Decisions.nothing;
    }

    public class DecisionFactors {
        public boolean completed() {
            return robot != null && robot.autodrive != null && robot.autodrive.isFinished();
        }

        public boolean timeToTask() {
            return timeForTask > 0 && taskTimer.seconds() >= timeForTask;
        }

        public Intent deadline() {
            return Intent.nothing;
        }
    }

    public void drive() {
        if (robot != null && robot.drive != null && robot.autodrive != null && robot.position != null) {
            robot.drive.driveWithHeading(
                    -robot.autodrive.lr,
                    robot.autodrive.fb,
                    -robot.autodrive.r,
                    0
            );
        }
    }

    public final Navigation navigation = new Navigation();

    public class Navigation {
        public Pose2D shootingPosition() {
            return new Pose2D(DistanceUnit.MM, 12.0, -24.0, AngleUnit.RADIANS, 1);
        }

        public void buildPath() {
            if (target == null || robot == null || robot.position == null || robot.autodrive == null) {
                return;
            }
            AutoDriveSubsystem.Point start = new AutoDriveSubsystem.Point(robot.position.getX(), robot.position.getY());
            AutoDriveSubsystem.Point end = new AutoDriveSubsystem.Point(target.getX(DistanceUnit.MM), target.getY(DistanceUnit.MM));
            AutoDriveSubsystem.Point control1 = new AutoDriveSubsystem.Point(target.getX(DistanceUnit.MM)/3,target.getY(DistanceUnit.MM)/3);
            AutoDriveSubsystem.Point control2 = new AutoDriveSubsystem.Point(target.getX(DistanceUnit.MM)*2/3,target.getY(DistanceUnit.MM)*2/3);
            robot.autodrive.followPath(
                    new AutoDriveSubsystem.Path(start, control1, control2, end),
                    Constants.Drive.MOTION_PROFILE,
                    target.getHeading(AngleUnit.RADIANS)
            );
        }
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}
