package com.example.phq9assessment.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class MotionCaptureService {
    
    private final Gson gson = new Gson();
    
    public MotionAnalysisResult analyzeMotion(String motionDataJson) {
        if (motionDataJson == null || motionDataJson.trim().isEmpty()) {
            return null;
        }
        
        try {
            JsonObject data = gson.fromJson(motionDataJson, JsonObject.class);
            String actionType = data.get("actionType").getAsString();
            boolean actionCompleted = data.get("actionCompleted").getAsBoolean();
            double reactionTime = data.get("reactionTime").getAsDouble();
            JsonArray posesData = data.getAsJsonArray("poses");
            
            double fluidityScore = calculateFluidityScore(posesData);
            double accuracyScore = calculateAccuracyScore(actionType, posesData, actionCompleted);
            double stabilityScore = calculateStabilityScore(posesData);
            
            double overallScore = (fluidityScore * 0.3 + accuracyScore * 0.4 + stabilityScore * 0.3);
            
            String performanceLevel = "良好";
            if (overallScore >= 0.8) {
                performanceLevel = "优秀";
            } else if (overallScore >= 0.6) {
                performanceLevel = "良好";
            } else if (overallScore >= 0.4) {
                performanceLevel = "中等";
            } else {
                performanceLevel = "需要改善";
            }
            
            String cognitiveAssessment = assessCognitiveState(reactionTime, overallScore);
            
            Map<String, Double> features = new HashMap<>();
            features.put("fluidityScore", fluidityScore);
            features.put("accuracyScore", accuracyScore);
            features.put("stabilityScore", stabilityScore);
            features.put("reactionTime", reactionTime);
            
            MotionAnalysisResult result = new MotionAnalysisResult();
            result.setActionType(actionType);
            result.setActionCompleted(actionCompleted);
            result.setReactionTime(reactionTime);
            result.setFluidityScore(fluidityScore);
            result.setAccuracyScore(accuracyScore);
            result.setStabilityScore(stabilityScore);
            result.setOverallScore(overallScore);
            result.setPerformanceLevel(performanceLevel);
            result.setCognitiveAssessment(cognitiveAssessment);
            result.setFeatures(features);
            
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private double calculateFluidityScore(JsonArray posesData) {
        if (posesData == null || posesData.size() < 2) {
            return 0.5;
        }
        
        double totalMovement = 0.0;
        int frameCount = posesData.size();
        
        for (int i = 1; i < frameCount; i++) {
            JsonObject prevPose = posesData.get(i - 1).getAsJsonObject();
            JsonObject currPose = posesData.get(i).getAsJsonObject();
            
            double movement = calculatePoseDistance(prevPose, currPose);
            totalMovement += movement;
        }
        
        double avgMovement = totalMovement / (frameCount - 1);
        double fluidityScore = 1.0 - Math.min(avgMovement / 100.0, 1.0);
        
        return Math.max(0.0, Math.min(1.0, fluidityScore));
    }
    
    private double calculateAccuracyScore(String actionType, JsonArray posesData, boolean completed) {
        if (!completed) {
            return 0.3;
        }
        
        if (posesData == null || posesData.size() == 0) {
            return 0.5;
        }
        
        JsonObject lastPose = posesData.get(posesData.size() - 1).getAsJsonObject();
        
        double accuracy = 0.5;
        switch (actionType) {
            case "raise_hand":
                accuracy = checkRaiseHandAccuracy(lastPose);
                break;
            case "touch_nose":
                accuracy = checkTouchNoseAccuracy(lastPose);
                break;
            case "wave":
                accuracy = checkWaveAccuracy(posesData);
                break;
            case "nod":
                accuracy = checkNodAccuracy(posesData);
                break;
            default:
                accuracy = 0.5;
        }
        
        return accuracy;
    }
    
    private double calculateStabilityScore(JsonArray posesData) {
        if (posesData == null || posesData.size() < 5) {
            return 0.5;
        }
        
        double totalJitter = 0.0;
        int sampleCount = Math.min(10, posesData.size() - 2);
        
        for (int i = 1; i < sampleCount; i++) {
            JsonObject prevPose = posesData.get(i - 1).getAsJsonObject();
            JsonObject currPose = posesData.get(i).getAsJsonObject();
            JsonObject nextPose = posesData.get(i + 1).getAsJsonObject();
            
            double jitter = calculatePoseJitter(prevPose, currPose, nextPose);
            totalJitter += jitter;
        }
        
        double avgJitter = totalJitter / sampleCount;
        double stabilityScore = 1.0 - Math.min(avgJitter / 50.0, 1.0);
        
        return Math.max(0.0, Math.min(1.0, stabilityScore));
    }
    
    private double calculatePoseDistance(JsonObject pose1, JsonObject pose2) {
        JsonArray keypoints1 = pose1.getAsJsonArray("keypoints");
        JsonArray keypoints2 = pose2.getAsJsonArray("keypoints");
        
        if (keypoints1 == null || keypoints2 == null) {
            return 0.0;
        }
        
        double totalDist = 0.0;
        int count = Math.min(keypoints1.size(), keypoints2.size());
        
        for (int i = 0; i < count; i++) {
            JsonObject kp1 = keypoints1.get(i).getAsJsonObject();
            JsonObject kp2 = keypoints2.get(i).getAsJsonObject();
            
            double x1 = kp1.get("x").getAsDouble();
            double y1 = kp1.get("y").getAsDouble();
            double x2 = kp2.get("x").getAsDouble();
            double y2 = kp2.get("y").getAsDouble();
            
            double dist = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
            totalDist += dist;
        }
        
        return totalDist / count;
    }
    
    private double calculatePoseJitter(JsonObject prev, JsonObject curr, JsonObject next) {
        double dist1 = calculatePoseDistance(prev, curr);
        double dist2 = calculatePoseDistance(curr, next);
        return Math.abs(dist2 - dist1);
    }
    
    private double checkRaiseHandAccuracy(JsonObject pose) {
        JsonArray keypoints = pose.getAsJsonArray("keypoints");
        if (keypoints == null || keypoints.size() < 16) {
            return 0.5;
        }
        
        JsonObject leftWrist = keypoints.get(9).getAsJsonObject();
        JsonObject rightWrist = keypoints.get(10).getAsJsonObject();
        JsonObject nose = keypoints.get(0).getAsJsonObject();
        
        double leftWristY = leftWrist.get("y").getAsDouble();
        double rightWristY = rightWrist.get("y").getAsDouble();
        double noseY = nose.get("y").getAsDouble();
        
        boolean leftHandRaised = leftWristY < noseY;
        boolean rightHandRaised = rightWristY < noseY;
        
        if (leftHandRaised || rightHandRaised) {
            return 0.9;
        }
        
        return 0.4;
    }
    
    private double checkTouchNoseAccuracy(JsonObject pose) {
        JsonArray keypoints = pose.getAsJsonArray("keypoints");
        if (keypoints == null || keypoints.size() < 16) {
            return 0.5;
        }
        
        JsonObject nose = keypoints.get(0).getAsJsonObject();
        JsonObject leftWrist = keypoints.get(9).getAsJsonObject();
        JsonObject rightWrist = keypoints.get(10).getAsJsonObject();
        
        double noseX = nose.get("x").getAsDouble();
        double noseY = nose.get("y").getAsDouble();
        double leftWristX = leftWrist.get("x").getAsDouble();
        double leftWristY = leftWrist.get("y").getAsDouble();
        double rightWristX = rightWrist.get("x").getAsDouble();
        double rightWristY = rightWrist.get("y").getAsDouble();
        
        double leftDist = Math.sqrt(Math.pow(noseX - leftWristX, 2) + Math.pow(noseY - leftWristY, 2));
        double rightDist = Math.sqrt(Math.pow(noseX - rightWristX, 2) + Math.pow(noseY - rightWristY, 2));
        
        double minDist = Math.min(leftDist, rightDist);
        
        if (minDist < 50) {
            return 0.95;
        } else if (minDist < 100) {
            return 0.7;
        } else if (minDist < 150) {
            return 0.5;
        }
        
        return 0.3;
    }
    
    private double checkWaveAccuracy(JsonArray posesData) {
        if (posesData.size() < 10) {
            return 0.4;
        }
        
        int waveCount = 0;
        double prevWristX = 0;
        boolean movingRight = false;
        
        for (int i = 0; i < posesData.size(); i++) {
            JsonObject pose = posesData.get(i).getAsJsonObject();
            JsonArray keypoints = pose.getAsJsonArray("keypoints");
            
            if (keypoints != null && keypoints.size() > 10) {
                JsonObject rightWrist = keypoints.get(10).getAsJsonObject();
                double wristX = rightWrist.get("x").getAsDouble();
                
                if (i > 0) {
                    boolean nowMovingRight = wristX > prevWristX;
                    if (nowMovingRight != movingRight) {
                        waveCount++;
                    }
                    movingRight = nowMovingRight;
                }
                
                prevWristX = wristX;
            }
        }
        
        if (waveCount >= 4) {
            return 0.9;
        } else if (waveCount >= 2) {
            return 0.6;
        }
        
        return 0.3;
    }
    
    private double checkNodAccuracy(JsonArray posesData) {
        if (posesData.size() < 10) {
            return 0.4;
        }
        
        int nodCount = 0;
        double prevNoseY = 0;
        boolean movingDown = false;
        
        for (int i = 0; i < posesData.size(); i++) {
            JsonObject pose = posesData.get(i).getAsJsonObject();
            JsonArray keypoints = pose.getAsJsonArray("keypoints");
            
            if (keypoints != null && keypoints.size() > 0) {
                JsonObject nose = keypoints.get(0).getAsJsonObject();
                double noseY = nose.get("y").getAsDouble();
                
                if (i > 0) {
                    boolean nowMovingDown = noseY > prevNoseY;
                    if (nowMovingDown != movingDown && Math.abs(noseY - prevNoseY) > 5) {
                        nodCount++;
                    }
                    movingDown = nowMovingDown;
                }
                
                prevNoseY = noseY;
            }
        }
        
        if (nodCount >= 4) {
            return 0.9;
        } else if (nodCount >= 2) {
            return 0.6;
        }
        
        return 0.3;
    }
    
    private String assessCognitiveState(double reactionTime, double overallScore) {
        StringBuilder assessment = new StringBuilder();
        
        if (reactionTime < 1.0) {
            assessment.append("反应速度快；");
        } else if (reactionTime < 3.0) {
            assessment.append("反应速度正常；");
        } else if (reactionTime < 5.0) {
            assessment.append("反应速度较慢；");
        } else {
            assessment.append("反应速度明显迟缓；");
        }
        
        if (overallScore >= 0.8) {
            assessment.append("动作协调性优秀，精神状态良好");
        } else if (overallScore >= 0.6) {
            assessment.append("动作协调性良好，精神状态稳定");
        } else if (overallScore >= 0.4) {
            assessment.append("动作协调性一般，可能存在轻度注意力或运动障碍");
        } else {
            assessment.append("动作协调性较差，建议关注运动功能和认知状态");
        }
        
        return assessment.toString();
    }
    
    public static class MotionAnalysisResult {
        private String actionType;
        private boolean actionCompleted;
        private double reactionTime;
        private double fluidityScore;
        private double accuracyScore;
        private double stabilityScore;
        private double overallScore;
        private String performanceLevel;
        private String cognitiveAssessment;
        private Map<String, Double> features;
        
        public String getActionType() {
            return actionType;
        }
        
        public void setActionType(String actionType) {
            this.actionType = actionType;
        }
        
        public boolean isActionCompleted() {
            return actionCompleted;
        }
        
        public void setActionCompleted(boolean actionCompleted) {
            this.actionCompleted = actionCompleted;
        }
        
        public double getReactionTime() {
            return reactionTime;
        }
        
        public void setReactionTime(double reactionTime) {
            this.reactionTime = reactionTime;
        }
        
        public double getFluidityScore() {
            return fluidityScore;
        }
        
        public void setFluidityScore(double fluidityScore) {
            this.fluidityScore = fluidityScore;
        }
        
        public double getAccuracyScore() {
            return accuracyScore;
        }
        
        public void setAccuracyScore(double accuracyScore) {
            this.accuracyScore = accuracyScore;
        }
        
        public double getStabilityScore() {
            return stabilityScore;
        }
        
        public void setStabilityScore(double stabilityScore) {
            this.stabilityScore = stabilityScore;
        }
        
        public double getOverallScore() {
            return overallScore;
        }
        
        public void setOverallScore(double overallScore) {
            this.overallScore = overallScore;
        }
        
        public String getPerformanceLevel() {
            return performanceLevel;
        }
        
        public void setPerformanceLevel(String performanceLevel) {
            this.performanceLevel = performanceLevel;
        }
        
        public String getCognitiveAssessment() {
            return cognitiveAssessment;
        }
        
        public void setCognitiveAssessment(String cognitiveAssessment) {
            this.cognitiveAssessment = cognitiveAssessment;
        }
        
        public Map<String, Double> getFeatures() {
            return features;
        }
        
        public void setFeatures(Map<String, Double> features) {
            this.features = features;
        }
    }
}
