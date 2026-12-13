package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.entity.EntityCockatrice;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;

public class CockatriceAIFollowOwner extends FollowOwnerGoal {
    EntityCockatrice cockatrice;

    public CockatriceAIFollowOwner(EntityCockatrice cockatrice, double speed, float minDist, float maxDist) {
        // Port: the "canFly" flag (true) moved to TamableAnimal#canFlyToOwner, which EntityCockatrice overrides
        super(cockatrice, speed, minDist, maxDist);
        this.cockatrice = cockatrice;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && cockatrice.getCommand() == 2;
    }
}
