package io.github.haykam821.highlightunrestrictor.mixin;

import io.github.haykam821.highlightunrestrictor.HighlightUnrestrictorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(Entity.class)
public abstract class EntityMixin {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };
    private static final Map<UUID, Integer> HIGHLIGHT_COLORS = new HashMap<>();

    private static void updateHighlightColor(Player player) {
        Integer color = findLeatherColor(player);
        if (color != null) {
            HIGHLIGHT_COLORS.put(player.getUUID(), color);
        }
    }

    private static Integer findLeatherColor(Player player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            if (!armor.has(DataComponents.EQUIPPABLE)) continue;
            DyedItemColor dyed = armor.get(DataComponents.DYED_COLOR);
            if (dyed == null) continue;

            return dyed.rgb() & 0xFFFFFF;
        }

        return null;
    }

    private static boolean shouldHideMatching(Player player) {
        Player local = Minecraft.getInstance().player;
        if (local == null) return false;

        Integer localColor = HIGHLIGHT_COLORS.get(local.getUUID());
        Integer targetColor = HIGHLIGHT_COLORS.get(player.getUUID());

        if (localColor == null || targetColor == null) {
            return false;
        }

        return player == local || localColor.equals(targetColor);
    }

    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void highlightUnrestrictor$alwaysGlow(CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }

        updateHighlightColor(player);

        if (HighlightUnrestrictorConfig.get().ignoresMatchingColors() && shouldHideMatching(player)) {
            cir.setReturnValue(false);
            return;
        }

        cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void highlightUnrestrictor$colorFromLeather(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof Player player)) {
            return;
        }

        updateHighlightColor(player);

        Integer color = HIGHLIGHT_COLORS.get(player.getUUID());
        if (color != null) {
            cir.setReturnValue(color);
        }
    }
}
