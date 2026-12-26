package simplylegacy.crafting.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerPlayer.class)
public interface ServerPlayerAccessor {
    @Accessor("containerCounter")
    int simplylegacy$containerCounter();

    @Invoker("nextContainerCounter")
    void simplylegacy$nextContainerCounter();

    @Invoker("initMenu")
    void simplylegacy$initMenu(AbstractContainerMenu menu);
}
