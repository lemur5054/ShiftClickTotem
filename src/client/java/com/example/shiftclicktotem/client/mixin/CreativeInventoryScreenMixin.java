
package com.example.shiftclicktotem.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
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
            SlotWidget slotWidget,
            int slotId,
            int button,
            ContainerInput containerInput,
            CallbackInfo ci
    ) {
        if (containerInput != ContainerInput.QUICK_MOVE || slotWidget == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        Slot slot = slotWidget.slot();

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
