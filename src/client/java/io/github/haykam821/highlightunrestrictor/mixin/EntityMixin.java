package io.github.haykam821.highlightunrestrictor.mixin;

import io.github.haykam821.highlightunrestrictor.HighlightUnrestrictorConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(Entity.class)
public abstract class EntityMixin {
    private static final Map<UUID, Integer> HIGHLIGHT_COLORS = new HashMap<>();

    private static void updateHighlightColor(PlayerEntity player) {
        Integer color = findLeatherColor(player);
        if (color != null) {
            HIGHLIGHT_COLORS.put(player.getUuid(), color);
        }
    }

    private static Integer findLeatherColor(PlayerEntity player) {
        for (ItemStack armor : player.getArmorItems()) {
            if (!(armor.getItem() instanceof ArmorItem)) continue;
            if (!armor.contains(DataComponentTypes.DYED_COLOR)) continue;

            int color = DyedColorComponent.getColor(armor, DyedColorComponent.DEFAULT_COLOR);
            return color & 0xFFFFFF;
        }

        return null;
    }

    private static boolean shouldHideMatching(PlayerEntity player) {
        PlayerEntity local = MinecraftClient.getInstance().player;
        if (local == null) return false;

        Integer localColor = HIGHLIGHT_COLORS.get(local.getUuid());
        Integer targetColor = HIGHLIGHT_COLORS.get(player.getUuid());

        if (localColor == null || targetColor == null) {
            return false;
        }

        return player == local || localColor.equals(targetColor);
    }

    @Inject(method = {"isGlowing", "method_5851"}, at = @At("HEAD"), cancellable = true)
    private void highlightUnrestrictor$alwaysGlow(CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof PlayerEntity player)) {
            return;
        }

        updateHighlightColor(player);

        if (HighlightUnrestrictorConfig.get().ignoresMatchingColors() && shouldHideMatching(player)) {
            cir.setReturnValue(false);
            return;
        }

        cir.setReturnValue(true);
    }

    @Inject(method = {"getTeamColorValue", "method_22861"}, at = @At("HEAD"), cancellable = true)
    private void highlightUnrestrictor$colorFromLeather(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof PlayerEntity player)) {
            return;
        }

        updateHighlightColor(player);

        Integer color = HIGHLIGHT_COLORS.get(player.getUuid());
        if (color != null) {
            cir.setReturnValue(color);
        }
    }
}
