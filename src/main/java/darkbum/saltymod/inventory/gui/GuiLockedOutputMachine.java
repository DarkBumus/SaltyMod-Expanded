package darkbum.saltymod.inventory.gui;

import darkbum.saltymod.tileentity.TileEntityProcessingMachine;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collections;

public abstract class GuiLockedOutputMachine<T extends TileEntityProcessingMachine> extends GuiContainer {

    protected final T tile;
    private final String name;
    private final ResourceLocation texture;
    private final int outputSlot;
    private final int progressX;
    private final int heaterX;
    private final int lockX;

    protected GuiLockedOutputMachine(Container container, T tile, String name, int outputSlot, int progressX, int heaterX, int lockX) {
        super(container);
        this.tile = tile;
        this.name = name;
        this.texture = new ResourceLocation("saltymod", "textures/gui/container/" + name + ".png");
        this.outputSlot = outputSlot;
        this.progressX = progressX;
        this.heaterX = heaterX;
        this.lockX = lockX;
    }

    private boolean isOutputLocked() {
        Slot slot = inventorySlots.getSlot(outputSlot);
        return slot != null && slot.getHasStack() && !slot.canTakeStack(mc.thePlayer);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("container." + name);
        fontRendererObj.drawString(title, xSize / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(texture);
        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;

        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);

        if (tile.isRunning()) {
            drawTexturedModalRect(x + progressX, y + 25, 176, 14, tile.getProgressScale(24) + 1, 17);
        }

        if (tile.isHeated()) {
            drawTexturedModalRect(x + heaterX, y + 54, 176, 0, 14, 14);
        }

        if (isOutputLocked()) {
            drawTexturedModalRect(x + lockX, y + 22, 176, 31, 7, 7);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;

        if (isOutputLocked()
            && mouseX >= x + lockX && mouseX < x + lockX + 7
            && mouseY >= y + 22 && mouseY < y + 29) {

            drawHoveringText(
                Collections.singletonList(I18n.format("container." + name + ".output_locked")),
                mouseX,
                mouseY,
                fontRendererObj
            );
        }
    }
}
