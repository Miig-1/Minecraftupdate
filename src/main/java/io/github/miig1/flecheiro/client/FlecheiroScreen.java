package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.FlecheiroMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class FlecheiroScreen extends AbstractContainerScreen<FlecheiroMenu> {
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");

    public FlecheiroScreen(FlecheiroMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor g) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y + 2, x + imageWidth, y + imageHeight - 2, 0xFF000000);
        g.fill(x + 2, y, x + imageWidth - 2, y + imageHeight, 0xFF000000);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 3, y + 3, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);
        for (Slot s : menu.slots) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, x + s.x - 1, y + s.y - 1, 18, 18);
        }
        g.fill(x + 76, y + 41, x + 96, y + 45, 0xFF8B8B8B);
        for (int i = 0; i < 6; i++) g.fill(x + 96 + i, y + 37 + i, x + 97 + i, y + 49 - i, 0xFF8B8B8B);
        super.extractContents(g);
    }
}
