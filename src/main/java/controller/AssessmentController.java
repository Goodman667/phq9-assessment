package com.example.phq9assessment.controller;

import com.example.phq9assessment.model.AssessmentResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AssessmentController {

    @GetMapping("/")
    public String showForm(Model model) {
        // 每次访问首页时，都确保是全新的表单
        return "index";
    }

    @PostMapping("/submit")
    public String handleSubmit(
            @RequestParam("q1") int q1, @RequestParam("q2") int q2,
            @RequestParam("q3") int q3, @RequestParam("q4") int q4,
            @RequestParam("q5") int q5, @RequestParam("q6") int q6,
            @RequestParam("q7") int q7, @RequestParam("q8") int q8,
            @RequestParam("q9") int q9,
            Model model) {

        // 1. 计算总分
        int totalScore = q1 + q2 + q3 + q4 + q5 + q6 + q7 + q8 + q9;

        // 2. 判断风险等级
        String level = "minimal"; // 默认为最小风险
        if (totalScore >= 5 && totalScore <= 9) {
            level = "mild";
        } else if (totalScore >= 10 && totalScore <= 14) {
            level = "moderate";
        } else if (totalScore >= 15 && totalScore <= 19) {
            level = "moderately-severe";
        } else if (totalScore >= 20) {
            level = "severe";
        }

        // 映射等级到中文显示
        String levelText;
        switch(level) {
            case "minimal": levelText = "无抑郁症状"; break;
            case "mild": levelText = "轻度抑郁"; break;
            case "moderate": levelText = "中度抑郁"; break;
            case "moderately-severe": levelText = "中重度抑郁"; break;
            case "severe": levelText = "重度抑郁"; break;
            default: levelText = "未知"; break;
        }

        // 3. 智能生成个性化建议
        StringBuilder suggestionBuilder = new StringBuilder();
        suggestionBuilder.append("根据您的具体回答，我们为您生成了以下个性化建议：\n\n");

        // 根据特定高分项添加针对性建议
        if (q1 >= 2 || q2 >= 2) {
            suggestionBuilder.append("• 【情绪与动力】您在情绪或做事的动力上遇到较多挑战。尝试进行一些能带来即时成就感的微小活动，如整理书桌、完成一个小任务。规律的日照和轻运动也很有帮助。\n");
        }
        if (q3 >= 2 || q4 >= 2) {
            suggestionBuilder.append("• 【精力与睡眠】您似乎感到精力不济或有睡眠困扰。建议您建立固定的睡前放松程序，如洗个热水澡、听一些舒缓的音乐，并避免睡前使用电子产品。\n");
        }
        if (q5 >= 2) {
            suggestionBuilder.append("• 【食欲变化】食欲的改变是情绪状态的直接反映。尽量保持规律的饮食，即使没有胃口，也吃一些清淡、易消化的食物。可以尝试少量多餐。\n");
        }
        if (q6 >= 2) {
            suggestionBuilder.append("• 【自我评价】请记住，您当前的感受是疾病的一部分，而不是您本身的事实。尝试对自己宽容一些，避免自我批评。与信任的朋友或家人聊一聊可能会让您感觉好一些。\n");
        }
        if (q7 >= 2) {
            suggestionBuilder.append("• 【专注力】专注力下降是常见症状。在做重要事情时，可以尝试“番茄工作法”（工作25分钟，休息5分钟），将大任务分解成小步骤来完成。\n");
        }

        // 根据总体风险等级给出总体建议
        if (totalScore <= 4) {
            suggestionBuilder.append("\n🎉 您的整体状态很健康！继续保持积极的生活方式和乐观的心态。");
        } else if (totalScore <= 14) {
            suggestionBuilder.append("\n💡 您的状况值得关注。除了上述建议，建议您主动学习更多关于情绪管理的知识，并考虑与专业心理咨询师进行一次交流，获得更深入的指导。");
        } else {
            suggestionBuilder.append("\n🚨 您的状况需要专业支持。我们强烈建议您尽快寻求心理医生或精神科医生的帮助，进行专业的诊断和治疗。这不是个人意志能轻易解决的，寻求医疗帮助是明智且必要的。");
        }

        // 4. 检查高风险项（问题9）
        boolean highRisk = (q9 > 0);

        // 5. 创建结果对象
        AssessmentResult result = new AssessmentResult();
        result.setTotalScore(totalScore);
        result.setLevel(level);
        result.setLevelText(levelText);
        result.setSuggestion(suggestionBuilder.toString());
        result.setHighRisk(highRisk);

        // 6. 将结果传递给前端
        model.addAttribute("result", result);

        // 返回到index页面，但这次会显示结果
        return "index";
    }
}