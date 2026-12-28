package ru.greyalien;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;

public class GuiShop extends GuiScreen {
    private static final int COLS = 9;
    private static final int ROWS = 5;
    private final List<ItemStack> shown = new ArrayList<>();
    private GuiTextField search;
    private int page;

    @Override
    public void initGui() {
        String old = search == null ? "" : search.getText();
        search = new GuiTextField(0, fontRenderer, width / 2 - 81, height / 2 - 70, 162, 14);
        search.setText(old);
        search.setFocused(true);
        buttonList.clear();
        buttonList.add(new GuiButton(1, width / 2 - 81, height / 2 + 50, 30, 20, "<"));
        buttonList.add(new GuiButton(2, width / 2 + 51, height / 2 + 50, 30, 20, ">"));
        filter();
    }

    private void filter() {
        shown.clear();
        String text = search.getText().toLowerCase();
        for (ItemStack s : Shop.stock()) {
            if (s.getDisplayName().toLowerCase().contains(text)) {
                shown.add(s);
            }
        }
        page = 0;
    }

    private int pages() {
        return Math.max(1, (shown.size() + COLS * ROWS - 1) / (COLS * ROWS));
    }

    private void turn(int delta) {
        page = (page + delta + pages()) % pages();
    }

    private ItemStack at(int mouseX, int mouseY) {
        int x = mouseX - (width / 2 - 81);
        int y = mouseY - (height / 2 - 48);
        if (x < 0 || y < 0 || x >= COLS * 18 || y >= ROWS * 18) {
            return ItemStack.EMPTY;
        }
        int i = page * COLS * ROWS + y / 18 * COLS + x / 18;
        return i < shown.size() ? shown.get(i) : ItemStack.EMPTY;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        int left = width / 2 - 81;
        int top = height / 2 - 48;
        int crystals = 0;
        for (ItemStack s : mc.player.inventory.mainInventory) {
            if (s.getItem() == Registry.CRYSTAL) {
                crystals += s.getCount();
            }
        }
        drawCenteredString(fontRenderer, I18n.format("greyalien.shop", crystals), width / 2, height / 2 - 86, 0x55FFCC);
        search.drawTextBox();
        drawCenteredString(fontRenderer, (page + 1) + " / " + pages(), width / 2, height / 2 + 56, 0xFFFFFF);
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < COLS * ROWS; i++) {
            int x = left + i % COLS * 18;
            int y = top + i / COLS * 18;
            drawRect(x, y, x + 17, y + 17, 0x60FFFFFF);
            int n = page * COLS * ROWS + i;
            if (n < shown.size()) {
                itemRender.renderItemAndEffectIntoGUI(shown.get(n), x, y);
            }
        }
        RenderHelper.disableStandardItemLighting();
        super.drawScreen(mouseX, mouseY, partial);
        ItemStack hover = at(mouseX, mouseY);
        if (!hover.isEmpty()) {
            List<String> tip = new ArrayList<>();
            tip.add(hover.getDisplayName());
            tip.add(I18n.format("greyalien.price", Shop.price(hover)));
            drawHoveringText(tip, mouseX, mouseY);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);
        ItemStack stack = at(mouseX, mouseY);
        if (button == 0 && !stack.isEmpty()) {
            GreyAlien.NET.sendToServer(new PacketBuy(stack));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        turn(button.id == 1 ? -1 : 1);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            turn(wheel > 0 ? -1 : 1);
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key != 1 && search.textboxKeyTyped(c, key)) {
            filter();
        } else {
            super.keyTyped(c, key);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
