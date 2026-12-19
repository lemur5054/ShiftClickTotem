
package com.example.shiftclicktotem.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class InventoryScreenMixin {

    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Inject(
            method = "slotClicked",
            at = @At("HEAD"),
            cancellable = true
    )
    private void shiftClickTotem(
            Slot slot,
            int slotId,
            int button,
            ContainerInput containerInput,
            CallbackInfo ci
    ) {
        if (containerInput != ContainerInput.QUICK_MOVE) {
            return;
        }

        if (!(menu instanceof InventoryMenu)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        if (slot == null || slot.index < InventoryMenu.INV_SLOT_START
                || slot.index >= InventoryMenu.SHIELD_SLOT) {
            return;
        }

        if (!slot.hasItem() || !slot.getItem().is(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        // If the offhand is occupied, let vanilla handle the shift-click.
        if (menu.slots.get(InventoryMenu.SHIELD_SLOT).hasItem()) {
            return;
        }

        // Send a normal server-synchronised offhand swap.
        minecraft.gameMode.handleContainerInput(
                menu.containerId,
                slot.index,
                40,
                ContainerInput.SWAP,
                minecraft.player
        );

        ci.cancel();
    }
}
