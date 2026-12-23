package com.nekoadventure.impl.ui;

import com.nekoadventure.impl.block.blockentity.maze.StoredMobBlockEntity;
import com.nekoadventure.impl.network.maze.ClientStoredMobBlockNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**这个类由AI完成
**/
public class StoredMobBlockInputScreen extends Screen {
    private static final int PANEL_W = 380;
    private static final int PANEL_H = 270;
    private static final int MAX_VISIBLE = 5;

    private final BlockPos pos;
    private final List<StoredMobBlockEntity.MobSpawnEntry> entries = new ArrayList<>();
    private final List<ButtonWidget> listButtons = new ArrayList<>();
    private TextFieldWidget groupField, probField;
    private int scrollOffset = 0;
    private String errorMessage = "";

    public StoredMobBlockInputScreen(BlockPos pos, List<StoredMobBlockEntity.MobSpawnEntry> initial) {
        super(Text.literal("怪物储存方块"));
        this.pos = pos;
        this.entries.addAll(initial);
    }

    public void updateEntries(List<StoredMobBlockEntity.MobSpawnEntry> newEntries) {
        this.entries.clear();
        this.entries.addAll(newEntries);
        this.scrollOffset = 0;
        rebuildList();
    }

    @Override
    protected void init() {
        int panelX = (width - PANEL_W) / 2;
        int panelY = (height - PANEL_H) / 2;

        groupField = new TextFieldWidget(textRenderer, panelX + 20, panelY + 20, PANEL_W - 140, 20,
                Text.literal("组群"));
        groupField.setMaxLength(1024);
        groupField.setPlaceholder(Text.literal("id=1-3{nbt},id=*-1-*+2"));
        addDrawableChild(groupField);

        probField = new TextFieldWidget(textRenderer, panelX + PANEL_W - 110, panelY + 20, 80, 20,
                Text.literal("概率"));
        probField.setMaxLength(3);
        probField.setPlaceholder(Text.literal("1~100"));
        addDrawableChild(probField);

        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> onAdd())
                .dimensions(panelX + PANEL_W - 25, panelY + 20, 20, 20).build());

        rebuildList();

        addDrawableChild(ButtonWidget.builder(Text.literal("确认"), b -> {
            ClientStoredMobBlockNetworking.sendConfirm(pos);
            close();
        }).dimensions(width / 2 - 62, panelY + PANEL_H - 30, 60, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("取消"), b -> close())
                .dimensions(width / 2 + 2, panelY + PANEL_H - 30, 60, 20).build());
    }

    private void rebuildList() {
        for (ButtonWidget b : listButtons) remove(b);
        listButtons.clear();

        int panelX = (width - PANEL_W) / 2;
        int panelY = (height - PANEL_H) / 2;
        int listY = panelY + 54;

        int end = Math.min(entries.size(), scrollOffset + MAX_VISIBLE);
        for (int i = scrollOffset; i < end; i++) {
            int index = i;
            ButtonWidget b = ButtonWidget.builder(Text.literal(formatEntry(entries.get(i))),
                            btn -> onRemove(index))
                    .dimensions(panelX + 20, listY + (i - scrollOffset) * 22, PANEL_W - 40, 20)
                    .build();
            addDrawableChild(b);
            listButtons.add(b);
        }

        if (entries.size() > MAX_VISIBLE) {
            if (scrollOffset > 0) {
                ButtonWidget up = ButtonWidget.builder(Text.literal("↑"),
                                b -> { scrollOffset--; rebuildList(); })
                        .dimensions(panelX + PANEL_W - 18, listY, 16, 16).build();
                addDrawableChild(up);
                listButtons.add(up);
            }
            if (scrollOffset + MAX_VISIBLE < entries.size()) {
                ButtonWidget down = ButtonWidget.builder(Text.literal("↓"),
                                b -> { scrollOffset++; rebuildList(); })
                        .dimensions(panelX + PANEL_W - 18, listY + (MAX_VISIBLE - 1) * 22, 16, 16).build();
                addDrawableChild(down);
                listButtons.add(down);
            }
        }
    }

    private String formatEntry(StoredMobBlockEntity.MobSpawnEntry entry) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (var e : entry.mobs().entrySet()) {
            if (!first) sb.append(", ");
            first = false;
            Identifier id = Registries.ENTITY_TYPE.getId(e.getKey());
            StoredMobBlockEntity.MobData data = e.getValue();
            sb.append(id.getPath());
            String minExpr = data.min().expression();
            String maxExpr = data.max().expression();
            if (minExpr.equals(maxExpr)) {
                sb.append("×").append(minExpr);
            } else {
                sb.append("×").append(minExpr).append("-").append(maxExpr);
            }
            if (data.nbt() != null) sb.append("{nbt}");
        }
        return sb.append("  |  ").append(entry.probability()).append("%").toString();
    }

    private void onAdd() {
        String groupStr = groupField.getText().trim();
        String probStr = probField.getText().trim();
        if (groupStr.isEmpty() || probStr.isEmpty()) {
            errorMessage = "组群和概率不能为空";
            return;
        }

        int probability;
        try {
            probability = Integer.parseInt(probStr);
        } catch (NumberFormatException e) {
            errorMessage = "概率必须为整数";
            return;
        }
        if (probability < 1 || probability > 100) {
            errorMessage = "概率范围 1~100";
            return;
        }

        Map<EntityType<?>, StoredMobBlockEntity.MobData> mobs;
        try {
            mobs = parseGroup(groupStr);
        } catch (Exception e) {
            errorMessage = e.getMessage();
            return;
        }
        if (mobs.isEmpty()) {
            errorMessage = "组群不能为空";
            return;
        }

        int total = 0;
        for (var e : entries) total += e.probability();
        if (total + probability > 100) {
            errorMessage = "总概率超过 100（当前 " + total + "%）";
            return;
        }

        ClientStoredMobBlockNetworking.sendAdd(pos, mobs, probability);
        groupField.setText("");
        probField.setText("");
        errorMessage = "";
    }
    private static Map<EntityType<?>, StoredMobBlockEntity.MobData> parseGroup(String groupStr) {
        Map<EntityType<?>, StoredMobBlockEntity.MobData> result = new LinkedHashMap<>();
        for (String rawPart : splitTopLevel(groupStr)) {
            String part = rawPart.trim();
            if (part.isEmpty()) continue;
            String mainPart = part;
            String nbtPart = null;
            int braceStart = part.indexOf('{');
            if (braceStart >= 0) {
                mainPart = part.substring(0, braceStart).trim();
                nbtPart = part.substring(braceStart).trim();
            }

            String[] kv = mainPart.split("=", 2);
            if (kv.length != 2) throw new IllegalArgumentException("格式应为 id=min-max{nbt}/id=*-1-*+2,例如:zombie=1-3{IsBaby:1b}");

            String idStr = kv[0].trim();
            if (!idStr.contains(":")) idStr = "minecraft:" + idStr;
            Identifier id = new Identifier(idStr);
            if (!Registries.ENTITY_TYPE.containsId(id))
                throw new IllegalArgumentException("未知实体: " + id);

            String countPart = kv[1].trim();
            StoredMobBlockEntity.MobCount[] bounds = parseCountBounds(countPart);
            StoredMobBlockEntity.MobCount minCount = bounds[0];
            StoredMobBlockEntity.MobCount maxCount = bounds[1];
            if (minCount.isLiteral() && maxCount.isLiteral()
                    && maxCount.resolve(1) < minCount.resolve(1))
                throw new IllegalArgumentException("最大数量必须 >= 最小数量");

            NbtCompound nbt = null;
            if (nbtPart != null) {
                try {
                    nbt = StringNbtReader.parse(nbtPart);
                } catch (Exception e) {
                    throw new IllegalArgumentException("无效 NBT: " + e.getMessage());
                }
            }

            result.put(Registries.ENTITY_TYPE.get(id),
                    new StoredMobBlockEntity.MobData(minCount, maxCount, nbt));
        }
        return result;
    }
    private static StoredMobBlockEntity.MobCount[] parseCountBounds(String countPart) {
        String s = countPart.replace(" ", "");
        if (s.isEmpty()) throw new IllegalArgumentException("数量不能为空");
        int i = 0;
        if (s.charAt(0) == '*') {
            i = 1;
            if (i < s.length() && "+-*/".indexOf(s.charAt(i)) >= 0) {
                int j = i + 1;
                while (j < s.length() && Character.isDigit(s.charAt(j))) j++;
                if (j == i + 1)
                    throw new IllegalArgumentException("楼层表达式缺少数字: " + countPart);
                i = j;
            }
        } else {
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            if (i == 0)
                throw new IllegalArgumentException("数量必须为整数或楼层表达式(*): " + countPart);
        }
        StoredMobBlockEntity.MobCount min = StoredMobBlockEntity.MobCount.parse(s.substring(0, i));
        if (i == s.length()) return new StoredMobBlockEntity.MobCount[]{min, min};
        if (s.charAt(i) != '-')
            throw new IllegalArgumentException("数量格式错误: " + countPart);
        StoredMobBlockEntity.MobCount max = StoredMobBlockEntity.MobCount.parse(s.substring(i + 1));
        return new StoredMobBlockEntity.MobCount[]{min, max};
    }
    private static List<String> splitTopLevel(String s) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        boolean inString = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inString) {
                sb.append(c);
                if (c == '"' && s.charAt(i - 1) != '\\') inString = false;
            } else if (c == '"') {
                inString = true;
                sb.append(c);
            } else if (c == '{' || c == '[') {
                depth++;
                sb.append(c);
            } else if (c == '}' || c == ']') {
                depth--;
                sb.append(c);
            } else if (c == ',' && depth == 0) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        if (!sb.isEmpty()) result.add(sb.toString());
        return result;
    }

    private void onRemove(int index) {
        ClientStoredMobBlockNetworking.sendRemove(pos, index);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
                && getFocused() == probField) {
            onAdd();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        super.render(context, mouseX, mouseY, delta);

        int panelX = (width - PANEL_W) / 2;
        int panelY = (height - PANEL_H) / 2;

        context.drawCenteredTextWithShadow(textRenderer, this.title, width / 2, panelY + 4, 0xFFFFFF);
        context.drawText(textRenderer, "格式: id=min-max{nbt}  数量*可表示楼层,可接+-*/ (如*-1)",
                panelX + 20, panelY + 42, 0xAAAAAA, false);

        int total = 0;
        for (var e : entries) total += e.probability();
        int color = total == 100 ? 0x55FF55 : (total > 100 ? 0xFF5555 : 0xFFFF55);
        context.drawText(textRenderer, "当前总概率: " + total + "%",
                panelX + 20, panelY + PANEL_H - 52, color, false);
        if (total < 100) {
            context.drawText(textRenderer,
                    "剩余 " + (100 - total) + "% 将为「无怪物」",
                    panelX + 20, panelY + PANEL_H - 40, 0x888888, false);
        }
        if (!errorMessage.isEmpty()) {
            context.drawText(textRenderer, errorMessage,
                    panelX + 20, panelY + PANEL_H - 64, 0xFF5555, false);
        }
    }
}