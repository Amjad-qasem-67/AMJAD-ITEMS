package com.amjad.items.gui;

import com.amjad.items.util.ItemsConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Recipe;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class AmjadItemsScreen extends Screen {
    private final Screen parent;
    private final List<Item> allItems = new ArrayList<>();
    private final List<Item> shownItems = new ArrayList<>();
    private String search = "";
    private Item selected;
    private int scroll = 0;
    private int recipeCount = 0;
    private boolean recipeMode = false;
    private static final int GRID_X = 16;
    private static final int GRID_Y = 100;
    private static final int CELL = 34;

    public AmjadItemsScreen(Screen parent) {
        super(new LiteralText("AMJAD ITEMS"));
        this.parent = parent;
        this.search = ItemsConfig.lastSearch;
    }

    @Override
    protected void init() {
        allItems.clear();
        for (Item item : Registry.ITEM) {
            if (item != null && item != net.minecraft.item.Items.AIR) allItems.add(item);
        }
        allItems.sort(Comparator.comparing(item -> item.getName().getString().toLowerCase(Locale.ROOT)));
        if (selected == null && !allItems.isEmpty()) selected = allItems.get(0);
        addButton(new ButtonWidget(width - 116, 8, 108, 20, new LiteralText("VIEW: " + (ItemsConfig.compactMode ? "COMPACT" : "GRID")), b -> {
            ItemsConfig.compactMode = !ItemsConfig.compactMode;
            ItemsConfig.save();
            b.setMessage(new LiteralText("VIEW: " + (ItemsConfig.compactMode ? "COMPACT" : "GRID")));
        }));
        addButton(new ButtonWidget(width - 116, 32, 108, 20, new LiteralText(ItemsConfig.favoritesOnly ? "ALL ITEMS" : "FAVORITES"), b -> {
            ItemsConfig.favoritesOnly = !ItemsConfig.favoritesOnly;
            scroll = 0;
            refreshItems();
            b.setMessage(new LiteralText(ItemsConfig.favoritesOnly ? "ALL ITEMS" : "FAVORITES"));
        }));
        addButton(new ButtonWidget(width - 116, 56, 108, 20, new LiteralText("RECIPES"), b -> {
            recipeMode = !recipeMode;
            updateRecipeCount();
            b.setMessage(new LiteralText(recipeMode ? "ITEMS" : "RECIPES"));
        }));
        addButton(new ButtonWidget(8, height - 28, 92, 20, new LiteralText("BACK"), b -> closeScreen()));
        addButton(new ButtonWidget(106, height - 28, 118, 20, new LiteralText("CLEAR SEARCH"), b -> {
            search = "";
            scroll = 0;
            ItemsConfig.lastSearch = "";
            ItemsConfig.save();
            refreshItems();
        }));
        refreshItems();
    }

    private void refreshItems() {
        shownItems.clear();
        String q = search.toLowerCase(Locale.ROOT).trim();
        for (Item item : allItems) {
            Identifier id = Registry.ITEM.getId(item);
            if (ItemsConfig.favoritesOnly && !ItemsConfig.isFavorite(id)) continue;
            String name = item.getName().getString().toLowerCase(Locale.ROOT);
            if (q.isEmpty() || name.contains(q) || id.toString().toLowerCase(Locale.ROOT).contains(q)) shownItems.add(item);
        }
        int capacity = visibleCapacity();
        if (scroll > Math.max(0, shownItems.size() - capacity)) scroll = Math.max(0, shownItems.size() - capacity);
    }

    private int visibleCapacity() {
        int panelX = Math.max(250, width - 226);
        int cols = Math.max(1, (panelX - 24) / CELL);
        int rows = Math.max(1, (height - GRID_Y - 48) / CELL);
        return cols * rows;
    }

    private void updateRecipeCount() {
        recipeCount = 0;
        if (client == null || client.world == null || selected == null) return;
        for (Recipe<?> recipe : client.world.getRecipeManager().values()) {
            if (recipe.getOutput().getItem() == selected) recipeCount++;
        }
    }

    private void drawText(MatrixStack matrices, TextRenderer renderer, String value, int x, int y, int color) {
        renderer.draw(matrices, value, (float) x, (float) y, color);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        fill(matrices, 0, 0, width, height, 0xF20B0B12);
        fill(matrices, 0, 0, width, 84, 0xFF151020);
        fill(matrices, 0, 82, width, 85, 0xFF7138C8);
        drawText(matrices, textRenderer, "AMJAD ITEMS", 18, 12, 0xFFFFFFFF);
        drawText(matrices, textRenderer, "ITEM ENCYCLOPEDIA  |  RECIPE EXPLORER", 18, 30, 0xFFB9A7D9);
        drawText(matrices, textRenderer, "SEARCH: " + (search.isEmpty() ? "type to filter items..." : search + "_"), 18, 59, 0xFFE9DDFB);
        refreshItems();

        int panelX = Math.max(250, width - 226);
        fill(matrices, panelX, 92, width - 12, height - 38, 0xCC171321);
        fill(matrices, panelX, 92, width - 12, 95, 0xFF4C267C);
        if (selected != null) {
            Identifier id = Registry.ITEM.getId(selected);
            ItemStack stack = new ItemStack(selected);
            client.getItemRenderer().renderInGui(stack, panelX + 14, 112);
            drawText(matrices, textRenderer, selected.getName().getString(), panelX + 48, 116, 0xFFFFFFFF);
            drawText(matrices, textRenderer, id.toString(), panelX + 14, 148, 0xFFBFA8E8);
            drawText(matrices, textRenderer, "Max stack: " + selected.getMaxCount(), panelX + 14, 168, 0xFFE0D8EC);
            drawText(matrices, textRenderer, "Durability: " + selected.getMaxDamage(), panelX + 14, 188, 0xFFE0D8EC);
            boolean favorite = ItemsConfig.isFavorite(id);
            drawText(matrices, textRenderer, "Favorite: " + (favorite ? "YES" : "NO") + "  [F]", panelX + 14, 214, favorite ? 0xFFFFD86B : 0xFFB9A7D9);
            if (recipeMode) {
                updateRecipeCount();
                drawText(matrices, textRenderer, "Loaded output recipes: " + recipeCount, panelX + 14, 244, 0xFFBFA8E8);
                drawText(matrices, textRenderer, "Recipes from installed content", panelX + 14, 264, 0xFFD9D0E8);
                drawText(matrices, textRenderer, "are scanned while a world is open.", panelX + 14, 280, 0xFFD9D0E8);
            } else {
                drawText(matrices, textRenderer, "Click an item to inspect it.", panelX + 14, 244, 0xFFBFA8E8);
                drawText(matrices, textRenderer, "Press F to toggle favorite.", panelX + 14, 264, 0xFFD9D0E8);
                drawText(matrices, textRenderer, "Type to search by name or ID.", panelX + 14, 280, 0xFFD9D0E8);
            }
        }

        int cols = Math.max(1, (panelX - 24) / CELL);
        int rows = Math.max(1, (height - GRID_Y - 48) / CELL);
        int capacity = cols * rows;
        for (int i = 0; i < capacity && i + scroll < shownItems.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int x = GRID_X + col * CELL;
            int y = GRID_Y + row * CELL;
            Item item = shownItems.get(i + scroll);
            fill(matrices, x, y, x + 30, y + 30, item == selected ? 0xFF59318C : 0xAA211A2D);
            client.getItemRenderer().renderInGui(new ItemStack(item), x + 7, y + 7);
            if (ItemsConfig.isFavorite(Registry.ITEM.getId(item))) fill(matrices, x + 25, y + 3, x + 28, y + 6, 0xFFFFD65A);
            if (mouseX >= x && mouseX < x + 30 && mouseY >= y && mouseY < y + 30) {
                fill(matrices, x, y, x + 30, y + 1, 0xFFB77BFF);
                drawText(matrices, textRenderer, item.getName().getString(), x, y - 11, 0xFFFFFFFF);
            }
        }
        drawText(matrices, textRenderer, "ITEMS: " + shownItems.size() + "  |  WHEEL: SCROLL  |  O: OPEN", 244, height - 22, 0xFF9F91B5);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseY >= GRID_Y && mouseY < height - 36) {
            int panelX = Math.max(250, width - 226);
            int cols = Math.max(1, (panelX - 24) / CELL);
            int col = ((int) mouseX - GRID_X) / CELL;
            int row = ((int) mouseY - GRID_Y) / CELL;
            if (mouseX >= GRID_X && mouseX < panelX - 10 && col >= 0 && row >= 0) {
                int index = scroll + row * cols + col;
                if (index >= 0 && index < shownItems.size()) {
                    selected = shownItems.get(index);
                    updateRecipeCount();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = Math.max(0, Math.min(Math.max(0, shownItems.size() - visibleCapacity()), scroll + (amount > 0 ? -3 : 3)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 70 && selected != null) {
            ItemsConfig.toggleFavorite(Registry.ITEM.getId(selected));
            refreshItems();
            return true;
        }
        if (keyCode == 259 && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            ItemsConfig.lastSearch = search;
            ItemsConfig.save();
            refreshItems();
            return true;
        }
        if (keyCode == 256) {
            closeScreen();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!Character.isISOControl(chr) && search.length() < 48) {
            search += chr;
            scroll = 0;
            ItemsConfig.lastSearch = search;
            ItemsConfig.save();
            refreshItems();
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    private void closeScreen() {
        ItemsConfig.save();
        if (client != null) client.openScreen(parent);
    }
}
