package dev.freshersforge.goal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.freshersforge.goal.GoalModels.CoachPlan;
import dev.freshersforge.goal.GoalModels.CreateGoalRequest;
import dev.freshersforge.goal.GoalModels.Goal;
import dev.freshersforge.goal.GoalModels.PlanStep;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {
    @Mock
    private GoalRepository goals;

    @Mock
    private CoachService coach;

    @InjectMocks
    private GoalService service;

    @Test
    void trimsGoalFieldsAndUsesDefaultWeeklyHours() {
        List<PlanStep> steps = List.of(new PlanStep("Build", "Build a small example."));
        Goal saved = new Goal(7, "Ship an API", "Java", 5, null, List.of());
        when(coach.createPlan("Java", 5)).thenReturn(new CoachPlan("starter", "Ready", steps));
        when(goals.create("Ship an API", "Java", 5, steps)).thenReturn(7L);
        when(goals.findById(7)).thenReturn(Optional.of(saved));

        Goal result = service.createGoal(new CreateGoalRequest(" Ship an API ", " Java ", null));

        assertEquals(saved, result);
        verify(goals).create("Ship an API", "Java", 5, steps);
    }

    @Test
    void rejectsBlankGoalFieldsBeforeGeneratingAPlan() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createGoal(new CreateGoalRequest("  ", "Java", 5)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(coach, never()).createPlan(anyString(), anyInt());
        verify(goals, never()).create(anyString(), anyString(), anyInt(), anyList());
    }

    @Test
    void rejectsWeeklyHoursOutsideSupportedRange() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createGoal(new CreateGoalRequest("Learn", "Java", 41)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(coach, never()).createPlan(anyString(), anyInt());
    }
}
