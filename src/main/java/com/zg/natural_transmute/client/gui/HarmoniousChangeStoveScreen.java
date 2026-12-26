package com.zg.natural_transmute.client.gui;

import com.zg.natural_transmute.NaturalTransmute;
import com.zg.natural_transmute.client.inventory.HarmoniousChangeStoveMenu;
import com.zg.natural_transmute.common.blocks.entity.HarmoniousChangeStoveBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HarmoniousChangeStoveScreen extends AbstractContainerScreen<HarmoniousChangeStoveMenu> {

    private static final ResourceLocation TEXTURE = NaturalTransmute.prefix("textures/gui/harmonious_change_stove_gui.png");

    public HarmoniousChangeStoveScreen(HarmoniousChangeStoveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 178;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBg(guiGraphics, partialTick, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        guiGraphics.blit(TEXTURE, left, top, 0, 0, this.imageWidth, this.imageHeight);

        if (this.menu.getCurrentState() == HarmoniousChangeStoveBlockEntity.WORKING_STATE) {
            guiGraphics.blit(TEXTURE, left + 87, top + 32, 176, 0, 18, 19);
        }

        int progress = Mth.ceil(this.menu.getHarmoniousChangeTime() * 33.0F);
        if (progress > 0) {
            guiGraphics.blit(TEXTURE, left + 38, top + 46, 194, 0, progress, 6);
        }

        int fuel = Mth.clamp(this.menu.getFuelRemain(), 0, 8) * 4;
        if (fuel > 0) {
            guiGraphics.blit(TEXTURE, left + 113, top + 40 - fuel, 176, 52 - fuel, 4, fuel);
        }
    }

}