package com.example.chestbuttons;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class ChestButtonsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GenericContainerScreen gcs)) return;

            GenericContainerScreenHandler handler = gcs.getScreenHandler();
            int rows = handler.getRows();
            int bgHeight = 114 + rows * 18;
            int x = (screen.width - 176) / 2 + 176 + 4;
            int y = (screen.height - bgHeight) / 2;

            var buttons = Screens.getButtons(screen);
            buttons.add(ButtonWidget.builder(Text.literal("Взять все"),
                    b -> takeAll(client, handler)).dimensions(x, y, 80, 20).build());
            buttons.add(ButtonWidget.builder(Text.literal("Сложить все"),
                    b -> putAll(client, handler)).dimensions(x, y + 24, 80, 20).build());
            buttons.add(ButtonWidget.builder(Text.literal("Выкинуть все"),
                    b -> dropAll(client, handler)).dimensions(x, y + 48, 80, 20).build());
        });
    }

    // Из сундука в инвентарь
    private static void takeAll(MinecraftClient mc, GenericContainerScreenHandler h) {
        int size = h.getRows() * 9;
        for (int i = 0; i < size; i++) {
            if (!h.getSlot(i).getStack().isEmpty()) click(mc, h, i, 0, SlotActionType.QUICK_MOVE);
        }
    }

    // Из инвентаря в сундук
    private static void putAll(MinecraftClient mc, GenericContainerScreenHandler h) {
        int size = h.getRows() * 9;
        for (int i = size; i < h.slots.size(); i++) {
            if (!h.getSlot(i).getStack().isEmpty()) click(mc, h, i, 0, SlotActionType.QUICK_MOVE);
        }
    }

    // Выбросить на землю всё содержимое сундука
    private static void dropAll(MinecraftClient mc, GenericContainerScreenHandler h) {
        int size = h.getRows() * 9;
        for (int i = 0; i < size; i++) {
            if (!h.getSlot(i).getStack().isEmpty()) click(mc, h, i, 1, SlotActionType.THROW);
        }
    }

    private static void click(MinecraftClient mc, GenericContainerScreenHandler h,
                              int slot, int button, SlotActionType type) {
        mc.interactionManager.clickSlot(h.syncId, slot, button, type, mc.player);
    }
              }
