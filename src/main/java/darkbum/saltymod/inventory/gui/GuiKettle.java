package darkbum.saltymod.inventory.gui;

import darkbum.saltymod.inventory.container.ContainerKettle;
import darkbum.saltymod.tileentity.TileEntityKettle;
import net.minecraft.entity.player.InventoryPlayer;

import java.util.Collections;

public class GuiKettle extends GuiLockedOutputMachine<TileEntityKettle> {

    private static final int TANK_X = 12;
    private static final int TANK_Y = 17;
    private static final int TANK_W = 14;
    private static final int TANK_H = 52;

    public GuiKettle(InventoryPlayer inventoryPlayer, TileEntityKettle tile) {
        super(new ContainerKettle(inventoryPlayer, tile), tile, "kettle", ContainerKettle.SLOT_OUTPUT, 81, 50, 129);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);

        int height = tile.getFluidAmountScale(TANK_H);
        if (height > 0) {
            int left = guiLeft + TANK_X;
            int bottom = guiTop + TANK_Y + TANK_H;
            drawRect(left, bottom - height, left + TANK_W, bottom, 0xFF3F76E4);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);

        if (mouseX >= guiLeft + TANK_X && mouseX < guiLeft + TANK_X + TANK_W
            && mouseY >= guiTop + TANK_Y && mouseY < guiTop + TANK_Y + TANK_H) {
            drawHoveringText(
                Collections.singletonList(tile.getFluidAmount() + " / " + TileEntityKettle.TANK_CAPACITY + " mB"),
                mouseX,
                mouseY,
                fontRendererObj
            );
        }
    }
}
