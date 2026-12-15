package com.remoteplayer.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Invoker("startAttack")
    boolean remoteplayer$startAttack();

    @Invoker("continueAttack")
    void remoteplayer$continueAttack(boolean leftClick);

    @Invoker("startUseItem")
    void remoteplayer$startUseItem();

    //? if <26.1 {
    @Invoker("pickBlock")
    void remoteplayer$pickBlock();
    //?}

    @Accessor("rightClickDelay")
    int remoteplayer$getRightClickDelay();

    @Accessor("rightClickDelay")
    void remoteplayer$setRightClickDelay(int delay);

    @Accessor("missTime")
    void remoteplayer$setMissTime(int missTime);
}
