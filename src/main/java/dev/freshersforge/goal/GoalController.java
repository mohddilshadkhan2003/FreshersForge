package dev.freshersforge.goal;

import dev.freshersforge.goal.GoalModels.CoachPlan;
import dev.freshersforge.goal.GoalModels.CreateGoalRequest;
import dev.freshersforge.goal.GoalModels.Goal;
import dev.freshersforge.goal.GoalModels.NextAction;
import dev.freshersforge.goal.GoalModels.Step;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class GoalController {
    private final GoalRepository goals;
    private final CoachService coach;
    private final JdbcTemplate jdbc;

    public GoalController(GoalRepository goals, CoachService coach, JdbcTemplate jdbc) {
        this.goals = goals;
        this.coach = coach;
        this.jdbc = jdbc;
    }

    @GetMapping("/goals")
    public List<Goal> listGoals() {
        return goals.findAll();
    }

    @PostMapping("/goals")
    public Goal createGoal(@RequestBody CreateGoalRequest request) {
        String title = clean(request.title());
        String focus = clean(request.focus());
        if (title.isBlank() || focus.isBlank() || title.length() > 100 || focus.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Add a title (up to 100 characters) and a learning focus (up to 120 characters).");
        }
        int hours = request.hoursPerWeek() == null ? 5 : request.hoursPerWeek();
        if (hours < 1 || hours > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weekly hours must be between 1 and 40.");
        }
        CoachPlan plan = coach.createPlan(focus, hours);
        long id = goals.create(title, focus, hours, plan.steps());
        return goals.findById(id).orElseThrow(() ->
                new IllegalStateException("The new learning goal could not be loaded."));
    }

    @PatchMapping("/goals/{goalId}/steps/{stepId}/complete")
    public Step completeStep(@PathVariable long goalId, @PathVariable long stepId) {
        if (goals.completeStep(goalId, stepId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found or already completed.");
        }
        return goals.findStep(goalId, stepId).orElseThrow(() ->
                new IllegalStateException("The completed step could not be loaded."));
    }

    @GetMapping("/goals/{goalId}/next")
    public NextAction nextAction(@PathVariable long goalId) {
        if (goals.findById(goalId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning goal not found.");
        }
        Step next = goals.findNextStep(goalId).orElse(null);
        String reason = next == null
                ? "You finished every step in this roadmap. Review your work and choose a new stretch goal."
                : "This is the next unfinished step in your roadmap. Complete it to move your learning forward.";
        return new NextAction(next, reason);
    }

    @GetMapping("/health")
    public java.util.Map<String, String> health() {
        jdbc.queryForObject("SELECT 1", Integer.class);
        return java.util.Map.of("status", "ok", "service", "FreshersForge");
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
