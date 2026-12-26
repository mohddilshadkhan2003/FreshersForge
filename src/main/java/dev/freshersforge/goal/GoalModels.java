package dev.freshersforge.goal;

import java.time.LocalDateTime;
import java.util.List;

public final class GoalModels {
    private GoalModels() {}

    public record CreateGoalRequest(String title, String focus, Integer hoursPerWeek) {}
    public record Goal(long id, String title, String focus, int hoursPerWeek,
                       LocalDateTime createdAt, List<Step> steps) {}
    public record Step(long id, long goalId, String title, String detail,
                       String status, int position) {}
    public record CoachPlan(String mode, String message, List<PlanStep> steps) {}
    public record PlanStep(String title, String detail) {}
    public record NextAction(Step step, String rationale) {}
}
