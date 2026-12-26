package dev.freshersforge.goal;

import dev.freshersforge.goal.GoalModels.Goal;
import dev.freshersforge.goal.GoalModels.PlanStep;
import dev.freshersforge.goal.GoalModels.Step;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class GoalRepository {
    private final JdbcTemplate jdbc;

    public GoalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Goal> findAll() {
        return jdbc.query("""
                SELECT id, title, focus, hours_per_week, created_at
                FROM learning_goals ORDER BY created_at DESC, id DESC
                """, (rs, row) -> new Goal(
                rs.getLong("id"), rs.getString("title"), rs.getString("focus"),
                rs.getInt("hours_per_week"), rs.getTimestamp("created_at").toLocalDateTime(),
                findSteps(rs.getLong("id"))));
    }

    public Optional<Goal> findById(long id) {
        return jdbc.query("""
                SELECT id, title, focus, hours_per_week, created_at
                FROM learning_goals WHERE id = ?
                """, (rs, row) -> new Goal(
                rs.getLong("id"), rs.getString("title"), rs.getString("focus"),
                rs.getInt("hours_per_week"), rs.getTimestamp("created_at").toLocalDateTime(),
                findSteps(rs.getLong("id"))), id).stream().findFirst();
    }

    @Transactional
    public long create(String title, String focus, int hoursPerWeek, List<PlanStep> steps) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO learning_goals (title, focus, hours_per_week) VALUES (?, ?, ?)",
                    new String[]{"id"});
            statement.setString(1, title);
            statement.setString(2, focus);
            statement.setInt(3, hoursPerWeek);
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("The database did not return an ID for the new goal.");
        }
        long goalId = key.longValue();
        for (int i = 0; i < steps.size(); i++) {
            PlanStep step = steps.get(i);
            jdbc.update("""
                    INSERT INTO learning_steps (goal_id, title, detail, status, position)
                    VALUES (?, ?, ?, 'TODO', ?)
                    """, goalId, step.title(), step.detail(), i + 1);
        }
        return goalId;
    }

    public Optional<Step> findStep(long goalId, long stepId) {
        return jdbc.query("""
                SELECT id, goal_id, title, detail, status, position
                FROM learning_steps WHERE goal_id = ? AND id = ?
                """, (rs, row) -> mapStep(rs.getLong("id"), rs.getLong("goal_id"),
                rs.getString("title"), rs.getString("detail"), rs.getString("status"),
                rs.getInt("position")), goalId, stepId).stream().findFirst();
    }

    public int completeStep(long goalId, long stepId) {
        return jdbc.update("""
                UPDATE learning_steps SET status = 'DONE'
                WHERE goal_id = ? AND id = ? AND status = 'TODO'
                """, goalId, stepId);
    }

    public Optional<Step> findNextStep(long goalId) {
        return jdbc.query("""
                SELECT id, goal_id, title, detail, status, position
                FROM learning_steps WHERE goal_id = ? AND status = 'TODO'
                ORDER BY position LIMIT 1
                """, (rs, row) -> mapStep(rs.getLong("id"), rs.getLong("goal_id"),
                rs.getString("title"), rs.getString("detail"), rs.getString("status"),
                rs.getInt("position")), goalId).stream().findFirst();
    }

    private List<Step> findSteps(long goalId) {
        return jdbc.query("""
                SELECT id, goal_id, title, detail, status, position
                FROM learning_steps WHERE goal_id = ? ORDER BY position
                """, (rs, row) -> mapStep(rs.getLong("id"), rs.getLong("goal_id"),
                rs.getString("title"), rs.getString("detail"), rs.getString("status"),
                rs.getInt("position")), goalId);
    }

    private Step mapStep(long id, long goalId, String title, String detail, String status, int position) {
        return new Step(id, goalId, title, detail, status, position);
    }
}
