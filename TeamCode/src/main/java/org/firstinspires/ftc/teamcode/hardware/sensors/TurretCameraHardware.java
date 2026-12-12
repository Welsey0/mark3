package org.firstinspires.ftc.teamcode.hardware.sensors;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.robot.Constants;

import java.util.List;

public class TurretCameraHardware {
    public Limelight3A limelight;

    public void init(HardwareMap map) {
        limelight = map.get(Limelight3A.class, Constants.Sensors.TURRET_CAMERA_NAME);
        limelight.setPollRateHz(Constants.Sensors.TURRET_POLL_RATE);
        limelight.pipelineSwitch(0);
        limelight.start();
    }
    private LLResultTypes.FiducialResult getTag(int targetId) {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {return null;}

        List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
        if (tags == null || tags.isEmpty()) {return null;}

        if (targetId == -1) {return tags.get(0);}

        for (LLResultTypes.FiducialResult tag : tags) {
            if (tag.getFiducialId() == targetId) {
                return tag;
            }
        }
        return null;
    }
    public double[] getXZMeters(int targetId) {
        LLResultTypes.FiducialResult tag = getTag(targetId);
        if (tag == null) {return null;}

        Pose3D pose = tag.getRobotPoseTargetSpace();
        return new double[]{Math.abs(pose.getPosition().x), Math.abs(pose.getPosition().z)};
    }

    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }
}
