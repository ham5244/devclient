package com.client.gui;

import com.client.core.ConfigManager;
import com.client.module.Category;
import com.client.module.Module;
import com.client.module.ModuleManager;
import com.client.setting.*;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Sidebar of categories with a grid or list of module cards. Right-click a card for settings. */
public final class ClickGui extends Screen {
    private static final int BG = 0xF206090C, SIDE = 0xF2040608, CARD = 0xFF101418, HOVER = 0xFF171D23;
    private static final int TEXT = 0xFFE8EEF2, DIM = 0xFF7D8890, OFF = 0xFF2A3138;
    private static final int[] ACCENTS = {0xFF35D0F5, 0xFF9B7BFF, 0xFF4BE38A, 0xFFFF8A4C, 0xFFFF5C8A};
    private static final int SIDE_W = 92, CARD_H = 34, GAP = 5, ROW_H = 18;

    // Remembered between openings
    private static Category category = Category.MOVEMENT;
    private static boolean list, enabledOnly;

    private final ModuleManager modules;
    private final ConfigManager config;
    private final Map<Module, Float> anim = new HashMap<>();
    private String search = "";
    private Module open;
    private KeybindSetting listening;
    private NumberSetting dragging;
    private double scroll;
    private int accent;

    public ClickGui(ModuleManager modules, ConfigManager config) {
        super(Component.literal("Dev Client"));
        this.modules = modules;
        this.config = config;
        accent = ACCENTS[0];
        if (config.layout().has("accent")) accent = config.layout().get("accent").getAsInt();
    }

    // Layout in scaled GUI pixels, shared by drawing and clicking
    private int px() { return Math.max(4, (width - 620) / 2); }
    private int py() { return Math.max(4, (height - 360) / 2); }
    private int pw() { return width - px() * 2; }
    private int ph() { return height - py() * 2; }
    private int gridX() { return px() + SIDE_W + 8; }
    private int gridY() { return py() + 48; }
    private int gridW() { return pw() - SIDE_W - 16; }
    private int gridH() { return ph() - 54; }
    private int columns() { return list ? 1 : Math.max(1, gridW() / 125); }
    private int cardW() { return (gridW() - GAP * (columns() - 1)) / columns(); }

    private int[] card(int i) {
        return new int[] {gridX() + (i % columns()) * (cardW() + GAP),
                gridY() + (i / columns()) * (CARD_H + GAP) - (int) scroll};
    }

    /** Searching looks through every category. */
    private List<Module> visible() {
        String q = search.toLowerCase(Locale.ROOT);
        return modules.all().stream()
                .filter(m -> q.isEmpty() ? m.category() == category : m.name().toLowerCase(Locale.ROOT).contains(q))
                .filter(m -> !enabledOnly || m.isEnabled())
                .toList();
    }

    private List<Category> categories() {
        return Arrays.stream(Category.values()).filter(c -> !modules.in(c).isEmpty()).toList();
    }

    private List<Setting<?>> rows() {
        List<Setting<?>> rows = new ArrayList<>(open.settings());
        rows.add(open.keybind());
        return rows;
    }

    private int panelW() { return 170; }
    private int panelH() { return 26 + rows().size() * ROW_H; }
    private int panelX() { return px() + pw() - panelW() - 8; }
    private int panelY() { return gridY(); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private String fit(String s, int max) {
        if (font.width(s) <= max) return s;
        while (!s.isEmpty() && font.width(s + "...") > max) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private void toggleSwitch(GuiGraphicsExtractor g, int x, int y, float t) {
        Draw.round(g, x, y, 22, 12, 6, Draw.mix(OFF, accent, t));
        Draw.round(g, x + 2 + Math.round(10 * t), y + 2, 8, 8, 4, 0xFFFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int x = px(), y = py();
        Draw.round(g, x, y, pw(), ph(), 10, BG);
        Draw.round(g, x, y, SIDE_W, ph(), 10, SIDE);
        g.text(font, "Dev Client", x + 12, y + 14, accent, false);
        Draw.round(g, x + 12, y + 28, 10, 10, 5, accent);
        g.text(font, "Accent", x + 26, y + 29, DIM, false);

        int cy = y + 48;
        for (Category c : categories()) {
            boolean sel = c == category && search.isEmpty();
            if (sel) {
                Draw.round(g, x + 7, cy, SIDE_W - 14, 18, 7, Draw.mix(SIDE, accent, 0.18f));
                g.fill(x + 2, cy + 3, x + 4, cy + 15, accent);
            }
            g.text(font, c.label(), x + 16, cy + 5, sel ? TEXT : DIM, false);
            cy += 22;
        }

        g.text(font, search.isEmpty() ? category.label() : "Search", gridX(), y + 10, TEXT, false);
        Draw.round(g, gridX(), y + 24, 82, 16, 8, CARD);
        toggleSwitch(g, gridX() + 3, y + 26, enabledOnly ? 1 : 0);
        g.text(font, "Enabled", gridX() + 30, y + 28, DIM, false);
        Draw.round(g, gridX() + 88, y + 24, 36, 16, 8, CARD);
        g.text(font, list ? "List" : "Grid", gridX() + 96, y + 28, TEXT, false);
        Draw.round(g, gridX() + 130, y + 24, gridW() - 130, 16, 8, CARD);
        g.text(font, search.isEmpty() ? "Type to search" : fit(search, gridW() - 146),
                gridX() + 138, y + 28, search.isEmpty() ? DIM : TEXT, false);

        g.enableScissor(gridX(), gridY(), gridX() + gridW(), gridY() + gridH());
        List<Module> shown = visible();
        for (int i = 0; i < shown.size(); i++) {
            Module m = shown.get(i);
            int[] p = card(i);
            float t = anim.getOrDefault(m, m.isEnabled() ? 1f : 0f);
            t += ((m.isEnabled() ? 1f : 0f) - t) * 0.25f;
            anim.put(m, t);
            boolean hover = in(mx, my, p[0], p[1], cardW(), CARD_H);
            Draw.round(g, p[0], p[1], cardW(), CARD_H, 9, Draw.mix(hover ? HOVER : CARD, accent, t * 0.14f));
            if (t > 0.05f) g.fill(p[0] + cardW() / 2, p[1] + CARD_H - 1,
                    p[0] + cardW() - 10, p[1] + CARD_H, Draw.mix(CARD, accent, t));
            g.text(font, fit(m.name(), cardW() - 40), p[0] + 8, p[1] + 7, TEXT, false);
            g.text(font, fit(m.description(), cardW() - 40), p[0] + 8, p[1] + 20, DIM, false);
            toggleSwitch(g, p[0] + cardW() - 29, p[1] + 11, t);
        }
        if (shown.isEmpty()) g.text(font, "Nothing to show", gridX() + 4, gridY() + 6, DIM, false);
        g.disableScissor();

        if (open != null) drawPanel(g);
    }

    private void drawPanel(GuiGraphicsExtractor g) {
        int x = panelX(), y = panelY();
        Draw.round(g, x - 1, y - 1, panelW() + 2, panelH() + 2, 9, Draw.mix(CARD, accent, 0.5f));
        Draw.round(g, x, y, panelW(), panelH(), 8, 0xFF0B0F13);
        g.text(font, open.name(), x + 8, y + 8, accent, false);
        g.text(font, "x", x + panelW() - 14, y + 8, DIM, false);
        int ry = y + 24;
        for (Setting<?> s : rows()) {
            g.text(font, s.name(), x + 8, ry + 4, TEXT, false);
            if (s instanceof BooleanSetting b) {
                toggleSwitch(g, x + panelW() - 30, ry + 2, b.get() ? 1 : 0);
            } else if (s instanceof NumberSetting n) {
                float f = (float) ((n.get() - n.min()) / (n.max() - n.min()));
                g.fill(x + 70, ry + 8, x + 130, ry + 10, OFF);
                g.fill(x + 70, ry + 8, x + 70 + (int) (60 * f), ry + 10, accent);
                g.text(font, String.format(Locale.ROOT, "%.2f", n.get()), x + 135, ry + 5, DIM, false);
            } else {
                String value = s.toJson().getAsString().replace("key.keyboard.", "");
                if (s == listening) value = "press a key";
                else if (value.isEmpty()) value = "none";
                g.text(font, value, x + panelW() - 8 - font.width(value), ry + 4, DIM, false);
            }
            ry += ROW_H;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button(); // 0 left, 1 right
        int x = px(), y = py();

        if (open != null && in(mx, my, panelX(), panelY(), panelW(), panelH())) {
            clickPanel(mx, my);
            return true;
        }
        listening = null;

        if (in(mx, my, x + 8, y + 24, 70, 18)) {
            int next = 0;
            for (int i = 0; i < ACCENTS.length; i++) if (ACCENTS[i] == accent) next = (i + 1) % ACCENTS.length;
            accent = ACCENTS[next];
            config.layout().addProperty("accent", accent);
            return true;
        }
        int cy = y + 48;
        for (Category c : categories()) {
            if (in(mx, my, x, cy, SIDE_W, 18)) {
                category = c;
                search = "";
                scroll = 0;
                open = null;
                return true;
            }
            cy += 22;
        }
        if (in(mx, my, gridX(), y + 24, 82, 16)) {
            enabledOnly = !enabledOnly;
            scroll = 0;
            return true;
        }
        if (in(mx, my, gridX() + 88, y + 24, 36, 16)) {
            list = !list;
            scroll = 0;
            return true;
        }
        if (in(mx, my, gridX(), gridY(), gridW(), gridH())) {
            List<Module> shown = visible();
            for (int i = 0; i < shown.size(); i++) {
                int[] p = card(i);
                if (!in(mx, my, p[0], p[1], cardW(), CARD_H)) continue;
                if (button == 1) open = shown.get(i);
                else if (button == 0) shown.get(i).toggle();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void clickPanel(double mx, double my) {
        if (my < panelY() + 24) {
            if (mx > panelX() + panelW() - 20) open = null;
            return;
        }
        int i = (int) (my - panelY() - 24) / ROW_H;
        List<Setting<?>> rows = rows();
        if (i >= rows.size()) return;
        Setting<?> s = rows.get(i);
        listening = null;
        if (s instanceof BooleanSetting b) b.set(!b.get());
        else if (s instanceof ModeSetting m) m.cycle();
        else if (s instanceof KeybindSetting k) listening = k;
        else if (s instanceof NumberSetting n) {
            dragging = n;
            slide(mx);
        }
    }

    private void slide(double mx) {
        double f = Math.max(0, Math.min(1, (mx - panelX() - 70) / 60.0));
        dragging.set(dragging.min() + f * (dragging.max() - dragging.min()));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == null) return false;
        slide(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int rowCount = (visible().size() + columns() - 1) / columns();
        double max = Math.max(0, rowCount * (CARD_H + GAP) - gridH());
        scroll = Math.max(0, Math.min(max, scroll - sy * 20));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        String key = InputConstants.getKey(event).getName();
        if (listening != null) {
            boolean clear = key.equals("key.keyboard.escape") || key.equals("key.keyboard.backspace");
            listening.set(clear ? "" : key);
            listening = null;
            return true;
        }
        if (key.equals("key.keyboard.backspace")) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        if (key.equals("key.keyboard.right.shift")) {
            onClose();
            return true;
        }
        return super.keyPressed(event); // Escape closes
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (listening == null && search.length() < 32) {
            search += Character.toString(event.codepoint());
            scroll = 0;
        }
        return true;
    }

    @Override
    public void removed() { config.save("default"); }

    @Override
    public boolean isPauseScreen() { return false; }
}
