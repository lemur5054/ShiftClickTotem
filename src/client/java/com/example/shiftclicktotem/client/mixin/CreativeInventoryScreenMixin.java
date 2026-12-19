
package com.example.shiftclicktotem.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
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
            int button,
            ContainerInput containerInput,
            CallbackInfo ci
    ) {
        if (containerInput != ContainerInput.QUICK_MOVE || slot == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        // Only handle slots wrapped for the Creative Inventory tab.
        if (!(slot instanceof CreativeSlotWrapperAccessor accessor)) {
            return;
        }

        // Get the actual underlying player inventory slot.
        Slot target = accessor.shiftclicktotem$getTarget();

        if (target.index < InventoryMenu.INV_SLOT_START
                || target.index >= InventoryMenu.SHIELD_SLOT) {
            return;
        }

        if (!target.hasItem() || !target.getItem().is(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        InventoryMenu inventoryMenu = minecraft.player.inventoryMenu;

        // Preserve vanilla behaviour if the offhand is occupied.
        if (inventoryMenu.getSlot(InventoryMenu.SHIELD_SLOT).hasItem()) {
            return;
        }

        // Perform the offhand swap through the real inventory menu.
        inventoryMenu.clicked(
                target.index,
                40,
                ContainerInput.SWAP,
                minecraft.player
        );

        inventoryMenu.broadcastChanges();

        ci.cancel();
    }
}
