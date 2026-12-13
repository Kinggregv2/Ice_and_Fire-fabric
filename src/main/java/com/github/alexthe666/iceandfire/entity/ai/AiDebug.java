package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.mixin.MobGoalSelectorAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Class to easily list the current tasks/goals of entities and identify potential issues
 */
public class AiDebug {
    private static final List<Mob> entities = new ArrayList<>();
    private static final Logger LOGGER = LogManager.getLogger();

    private AiDebug() {
        //Hides default constructor.
    }

    public static boolean isEnabled() {
        return IceAndFire.VERSION.equals("0.0NONE");
    }

    public static void logData() {
        List<Mob> entitiesCopy = new ArrayList<>(entities);
        for (Mob entity : entitiesCopy) {
            if (!entity.isAlive()) {
                entities.remove(entity);
                continue;
            }
            // Port: goal selectors are protected in 26.3 (accessor mixin), GoalSelector#getRunningGoals was removed
            GoalSelector goalSelector = ((MobGoalSelectorAccessor) entity).iceandfire$getGoalSelector();
            GoalSelector targetSelector = ((MobGoalSelectorAccessor) entity).iceandfire$getTargetSelector();
            if (goalSelector != null) {
                List<String> goals = goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).map(goal -> goal.getGoal().toString()).collect(Collectors.toList());
                if (!goals.isEmpty())
                    LOGGER.debug("{} - GOALS: {}", entity, goals);
            }
            if (targetSelector != null) {
                List<String> targets = targetSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).map(goal -> goal.getGoal().toString()).collect(Collectors.toList());
                if (!targets.isEmpty())
                    LOGGER.debug("{} - TARGET: {}", entity, targets);
            }

        }
    }

    public static boolean contains(Mob entity) {
        return entities.contains(entity);
    }

    public static void addEntity(Mob entity) {
        if (entities.contains(entity)) {
            entities.remove(entity);
        } else {
            entities.add(entity);
        }
    }


}
