package com.Maxwell.damage_indicator.Misc;

import com.Maxwell.damage_indicator.Config.ModConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class ModConfigScreen extends Screen {

    private final Screen parent;

    private EditBox offsetXBox;
    private EditBox offsetYBox;
    private EditBox offsetZBox;
    private int label2DY;
    private int label3DY;


    public ModConfigScreen(Screen parent) {
        super(Component.literal("Damage Indicator Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        int widgetWidth = 150;
        int widgetHeight = 20;
        int spacing = 5;

        int yPos = this.height / 4 - 20;
        this.label2DY = yPos;
        yPos += widgetHeight;

        this.addRenderableWidget(CycleButton.onOffBuilder(ModConfig.Client.ENABLE_2D_DAMAGE_INDICATOR.get())
                .create(this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                        Component.literal("Enable 2D"),
                        (button, value) -> ModConfig.Client.ENABLE_2D_DAMAGE_INDICATOR.set(value)
                ));
        yPos += widgetHeight + spacing;

        this.addRenderableWidget(createDoubleSlider(
                this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                Component.literal("Distance"),
                ModConfig.Client.DAMAGE_2D_INDICATOR_DISTANCE,
                0.0, 150.0
        ));
        yPos += widgetHeight + spacing;

        this.addRenderableWidget(createDoubleSlider(
                this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                Component.literal("Size"),
                ModConfig.Client.DAMAGE_2D_INDICATOR_SIZE,
                0.0, 60.0
        ));
        yPos += widgetHeight + spacing * 2;
        this.label3DY = yPos;
        yPos += widgetHeight;

        this.addRenderableWidget(CycleButton.onOffBuilder(ModConfig.Client.ENABLE_3D_DAMAGE_INDICATOR.get())
                .create(this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                        Component.literal("Enable 3D"),
                        (button, value) -> ModConfig.Client.ENABLE_3D_DAMAGE_INDICATOR.set(value)
                ));
        yPos += widgetHeight + spacing;

        this.addRenderableWidget(createDoubleSlider(
                this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                Component.literal("Distance"),
                ModConfig.Client.DAMAGE_3D_INDICATOR_DISTANCE,
                0.0, 10.0
        ));
        yPos += widgetHeight + spacing;

        this.addRenderableWidget(createDoubleSlider(
                this.width / 2 - widgetWidth / 2, yPos, widgetWidth, widgetHeight,
                Component.literal("Size"),
                ModConfig.Client.DAMAGE_3D_INDICATOR_SIZE,
                0.1, 5.0
        ));
        yPos += widgetHeight + spacing;
        int smallBoxWidth = (widgetWidth - spacing * 2) / 3;
        int xPos = this.width / 2 - widgetWidth / 2;
        this.offsetXBox = new EditBox(this.font, xPos, yPos, smallBoxWidth, widgetHeight, Component.literal("X Offset"));
        this.offsetXBox.setValue(String.valueOf(ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_X.get()));
        this.addRenderableWidget(this.offsetXBox);
        xPos += smallBoxWidth + spacing;
        this.offsetYBox = new EditBox(this.font, xPos, yPos, smallBoxWidth, widgetHeight, Component.literal("Y Offset"));
        this.offsetYBox.setValue(String.valueOf(ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Y.get()));
        this.addRenderableWidget(this.offsetYBox);
        xPos += smallBoxWidth + spacing;
        this.offsetZBox = new EditBox(this.font, xPos, yPos, smallBoxWidth, widgetHeight, Component.literal("Z Offset"));
        this.offsetZBox.setValue(String.valueOf(ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Z.get()));
        this.addRenderableWidget(this.offsetZBox);
        yPos += widgetHeight + spacing * 4;
        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(this.width / 2 - 100, yPos, 200, 20)
                .build());
    }

    private AbstractSliderButton createDoubleSlider(int x, int y, int width, int height, Component prefix, ForgeConfigSpec.DoubleValue configValue, double min, double max) {
        double currentValue = configValue.get();
        double normalizedValue = Mth.clamp((currentValue - min) / (max - min), 0.0, 1.0);

        return new AbstractSliderButton(x, y, width, height, prefix, normalizedValue) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                double value = min + this.value * (max - min);
                setMessage(prefix.copy().append(Component.literal(": " + String.format("%.2f", value))));
            }

            @Override
            protected void applyValue() {
                double value = min + this.value * (max - min);
                configValue.set(value);
            }
        };
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "--- 2D Indicator ---", this.width / 2, this.label2DY, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "--- 3D Indicator ---", this.width / 2, this.label3DY, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "Offset (X, Y, Z)", this.width / 2, this.offsetYBox.getY() - 10, 0xA0A0A0);

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        tryParseAndSet(this.offsetXBox, ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_X);
        tryParseAndSet(this.offsetYBox, ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Y);
        tryParseAndSet(this.offsetZBox, ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Z);

        ModConfig.Client.SPEC.save();
        this.minecraft.setScreen(this.parent);
    }

    private void tryParseAndSet(EditBox box, ForgeConfigSpec.DoubleValue configValue) {
        try {
            double value = Double.parseDouble(box.getValue());
            configValue.set(value);
        } catch (NumberFormatException e) {
        }
    }
}