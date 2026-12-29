package com.elementalmastery.client.screen;

import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.client.ClientElementalData;
import com.elementalmastery.client.ModKeyBindings;
import com.elementalmastery.element.ElementPower;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.C2SUnlockPowerPacket;
import com.elementalmastery.network.ModMessages;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ElementalTreeScreen extends Screen {

    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 210;
    private static final int NODE_WIDTH = 160;
    private static final int NODE_HEIGHT = 26;

    private int left;
    private int top;
    private final List<NodeButton> nodes = new ArrayList<>();

    public ElementalTreeScreen() {
        super(Component.translatable("screen.elementalmastery.tree"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        nodes.clear();
        for (int tier = 1; tier <= 3; tier++) {
            int y = top + 56 + (tier - 1) * 46;
            NodeButton node = new NodeButton(left + (PANEL_WIDTH - NODE_WIDTH) / 2, y, tier);
            nodes.add(node);
            addRenderableWidget(node);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        IElementalData data = ClientElementalData.get();
        ElementType element = data.getElement();
        int color = 0xFF000000 | element.getColor();
        int center = left + PANEL_WIDTH / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0101018);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, color);
        graphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 30, 0x40000000 | element.getColor());

        graphics.pose().pushPose();
        graphics.pose().translate(center, top + 9, 0);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawCenteredString(font, element.getDisplayName(), 0, 0, element.getColor());
        graphics.pose().popPose();

        graphics.drawCenteredString(font,
                Component.translatable("screen.elementalmastery.kills", data.getKills()),
                center, top + 38, 0xFFFFFF);

        // Linhas entre os nós: acendem quando o nó anterior está desbloqueado
        for (int i = 0; i < 2; i++) {
            ElementPower from = ElementPower.of(element, i + 1);
            int lineColor = from != null && data.isUnlocked(from) ? color : 0xFF555555;
            int y = top + 56 + i * 46 + NODE_HEIGHT;
            graphics.fill(center - 1, y, center + 1, y + 46 - NODE_HEIGHT, lineColor);
        }

        graphics.drawCenteredString(font,
                Component.translatable("screen.elementalmastery.keys",
                        ModKeyBindings.POWER_1.getTranslatedKeyMessage(),
                        ModKeyBindings.POWER_2.getTranslatedKeyMessage(),
                        ModKeyBindings.POWER_3.getTranslatedKeyMessage()),
                center, top + PANEL_HEIGHT - 14, 0x999999);

        super.render(graphics, mouseX, mouseY, partialTick);

        for (NodeButton node : nodes) {
            if (node.isMouseOver(mouseX, mouseY)) {
                renderNodeTooltip(graphics, node.tier, mouseX, mouseY);
            }
        }
    }

    private void renderNodeTooltip(GuiGraphics graphics, int tier, int mouseX, int mouseY) {
        ElementPower power = ElementPower.of(ClientElementalData.get().getElement(), tier);
        if (power == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        lines.add(power.getDisplayName().copy().withStyle(ChatFormatting.WHITE));
        lines.add(power.getDescription().copy().withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("screen.elementalmastery.requires", power.getRequiredKills())
                .withStyle(ChatFormatting.YELLOW));
        if (tier > 1) {
            lines.add(Component.translatable("screen.elementalmastery.requires_previous", tier - 1)
                    .withStyle(ChatFormatting.YELLOW));
        }
        lines.add(Component.translatable("screen.elementalmastery.cooldown", power.getCooldownTicks() / 20)
                .withStyle(ChatFormatting.AQUA));
        graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.OPEN_TREE.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class NodeButton extends AbstractButton {

        private final int tier;

        NodeButton(int x, int y, int tier) {
            super(x, y, NODE_WIDTH, NODE_HEIGHT, Component.empty());
            this.tier = tier;
        }

        @Override
        public void onPress() {
            IElementalData data = ClientElementalData.get();
            ElementPower power = ElementPower.of(data.getElement(), tier);
            if (power != null && data.canUnlock(power)) {
                ModMessages.sendToServer(new C2SUnlockPowerPacket(tier));
            }
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            IElementalData data = ClientElementalData.get();
            ElementPower power = ElementPower.of(data.getElement(), tier);
            if (power == null) {
                return;
            }
            int fill;
            int border;
            int text;
            if (data.isUnlocked(power)) {
                fill = 0xFF1E5E2A;
                border = 0xFFFFCC33;
                text = 0xFFDD55;
            } else if (data.canUnlock(power)) {
                // Amarelo a pulsar
                boolean bright = (System.currentTimeMillis() / 400) % 2 == 0;
                fill = bright ? 0xFF8A7A00 : 0xFF6B5F00;
                border = 0xFFFFFF55;
                text = 0xFFFF88;
            } else {
                fill = 0xFF3A3A3A;
                border = 0xFF666666;
                text = 0x999999;
            }
            graphics.fill(getX(), getY(), getX() + width, getY() + height, fill);
            graphics.renderOutline(getX(), getY(), width, height, isHoveredOrFocused() ? 0xFFFFFFFF : border);
            graphics.drawCenteredString(font, power.getDisplayName(),
                    getX() + width / 2, getY() + (height - 8) / 2, text);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            ElementPower power = ElementPower.of(ClientElementalData.get().getElement(), tier);
            if (power != null) {
                output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE, power.getDisplayName());
            }
        }
    }
}
