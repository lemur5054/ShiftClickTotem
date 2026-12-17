package com.example.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public class TotemShiftClickMixin {

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void onQuickMoveStack(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        // Check if the clicked slot is in the main inventory or hotbar (slots 9-44)
        if (index >= 9 && index <= 44) {
            InventoryMenu menu = (InventoryMenu) (Object) this;
            Slot slot = menu.getSlot(index);
            ItemStack stack = slot.getItem();

            // Check if it's a Totem of Undying
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                Slot offhandSlot = menu.getSlot(45);

                // If offhand is empty, move the totem there
                if (offhandSlot.getItem().isEmpty()) {
                    offhandSlot.set(stack.copy());
                    stack.setCount(0); // Remove from original slot

                    // Return empty to signal the move was handled
                    cir.setReturnValue(ItemStack.EMPTY);
                }
            }
        }
    }
}