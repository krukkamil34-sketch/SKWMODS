package pl.visuals.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Pozycja okna kontenera (zmienia sie np. po otwarciu ksiazki przepisow). */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
    @Accessor("leftPos")
    int visuals$left();

    @Accessor("topPos")
    int visuals$top();
}
