package velrondevs.endersolutions.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import velrondevs.endersolutions.container.ContainerEnderItemStorage;

public class GuiEnderItemStorage extends AbstractContainerScreen<ContainerEnderItemStorage> {

    private static final Identifier DISPENSER = Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");
    private static final Identifier GENERIC_54 = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public GuiEnderItemStorage(ContainerEnderItemStorage container, Inventory playerInv, Component title) {
        super(container, playerInv, title, 176, container.chestInv.getSize() == 2 ? 222 : 166);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title.getVisualOrderText(), 8, 6, 0xFF404040, false);
        graphics.text(font, playerInventoryTitle.getVisualOrderText(), 8, imageHeight - 94, 0xFF404040, false);
        menu.chestInv.freq.ownerName().ifPresent(name -> {
            graphics.text(font, name.getVisualOrderText(), 170 - font.width(name), 6, 0xFF404040, false);
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics, mouseX, mouseY, partialTicks);
        Identifier texture = menu.chestInv.getSize() == 0 ? DISPENSER : GENERIC_54;
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        switch (menu.chestInv.getSize()) {
            case 0:
            case 2:
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
                break;
            case 1:
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, imageWidth, 71, 256, 256);
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + 71, 0, 126, imageWidth, 96, 256, 256);
                break;
        }
    }
}
