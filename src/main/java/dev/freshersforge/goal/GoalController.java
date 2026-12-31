package dev.freshersforge.goal;

import dev.freshersforge.goal.GoalModels.CreateGoalRequest;
import dev.freshersforge.goal.GoalModels.Goal;
import dev.freshersforge.goal.GoalModels.NextAction;
import dev.freshersforge.goal.GoalModels.Step;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GoalController {
    private final GoalService goals;

    public GoalController(GoalService goals) {
        this.goals = goals;
    }

    @GetMapping("/goals")
    public List<Goal> listGoals() {
        return goals.listGoals();
    }

    @PostMapping("/goals")
    public Goal createGoal(@RequestBody CreateGoalRequest request) {
        return goals.createGoal(request);
    }

    @PatchMapping("/goals/{goalId}/steps/{stepId}/complete")
    public Step completeStep(@PathVariable long goalId, @PathVariable long stepId) {
        return goals.completeStep(goalId, stepId);
    }

    @GetMapping("/goals/{goalId}/next")
    public NextAction nextAction(@PathVariable long goalId) {
        return goals.nextAction(goalId);
    }
}
