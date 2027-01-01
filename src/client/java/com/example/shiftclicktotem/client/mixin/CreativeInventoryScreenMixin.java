
package com.example.shiftclicktotem.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {

    @Inject(
            method = "slotClicked",
            at = @At("HEAD"),
            cancellable = true
    )
    private void shiftClickTotemCreative(
            Slot slot,
            int slotId,
            int buttonNum,
            ClickType clickType,
            CallbackInfo ci
    ) {
        if (clickType != ClickType.QUICK_MOVE || slot == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        if (!(slot instanceof CreativeSlotWrapperAccessor accessor)) {
            return;
        }

        Slot target = accessor.shiftclicktotem$getTarget();

        if (target.index < InventoryMenu.INV_SLOT_START
                || target.index >= InventoryMenu.SHIELD_SLOT) {
            return;
        }

        if (!target.hasItem() || !target.getItem().is(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        InventoryMenu inventoryMenu = minecraft.player.inventoryMenu;

        if (inventoryMenu.getSlot(InventoryMenu.SHIELD_SLOT).hasItem()) {
            return;
        }

        minecraft.gameMode.handleInventoryMouseClick(
                inventoryMenu.containerId,
                target.index,
                40,
                ClickType.SWAP,
                minecraft.player
        );

        ci.cancel();
    }
}
