package com.example.phq9assessment.model;

// 用于封装测评结果
public class AssessmentResult {
    private int totalScore;
    private String level;       // 评估等级：minimal, mild, moderate... (用于CSS类名)
    private String levelText;   // 评估等级的中文显示 (用于页面文本)
    private String suggestion;  // 建议
    private boolean highRisk;   // 是否为高风险（针对第9题）

    // Getters and Setters
    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLevelText() {
        return levelText;
    }

    public void setLevelText(String levelText) {
        this.levelText = levelText;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public boolean isHighRisk() {
        return highRisk;
    }

    public void setHighRisk(boolean highRisk) {
        this.highRisk = highRisk;
    }
}