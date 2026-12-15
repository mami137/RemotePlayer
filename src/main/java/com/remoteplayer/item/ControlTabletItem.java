package com.remoteplayer.item;

import com.remoteplayer.client.ClientScreenHooks;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.data.TabletData;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.util.PlayerMessages;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
//?} else {
/*import java.util.List;
*///?}
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}

/**
 * Tiered Control Tablet item.
 * - Shift + Right-click a player or mob to link it strictly to this physical tablet.
 * - Right-click air or block to open TabletScreen.
 */
public class ControlTabletItem extends Item {
    private final TabletTier tier;

    public ControlTabletItem(TabletTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public TabletTier getTier() {
        return tier;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        TabletDataStorage.setConfigGeneration(stack, ModConfigManager.get().currentGeneration);
        TabletDataStorage.syncStackDurabilityComponent(stack, this.tier);
        return stack;
    }

    //? if >=1.21.5 {
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        TabletDataStorage.syncStackDurabilityComponent(stack, this.tier);
    }
    //?} else {
    /*@Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide()) {
            TabletDataStorage.syncStackDurabilityComponent(stack, this.tier);
        }
    }
    *///?}

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand usedHand) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (interactionTarget.getUUID().equals(player.getUUID())) {
            return InteractionResult.PASS;
        }

        if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            linkLivingEntity(serverPlayer, usedHand, interactionTarget);
        }

        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return InteractionResult.sidedSuccess(player.level().isClientSide());
        *///?}
    }

    public void linkLivingEntity(ServerPlayer serverPlayer, InteractionHand usedHand, LivingEntity interactionTarget) {
        ItemStack actualStack = serverPlayer.getItemInHand(usedHand);
        boolean isMob = !(interactionTarget instanceof Player);
        ModConfig.GeneralSettings general = ModConfigManager.get().general;
        if (isMob && !general.allowControllingMobs) {
            PlayerMessages.sendOverlay(
                    serverPlayer,
                    Component.translatable("message.remoteplayer.mob_control_disabled").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (!isMob && !general.allowControllingPlayers) {
            PlayerMessages.sendOverlay(
                    serverPlayer,
                    Component.translatable("message.remoteplayer.player_control_disabled").withStyle(ChatFormatting.RED)
            );
            return;
        }

        ModConfig.TierSettings settings = TabletDataStorage.resolveSettings(actualStack, this.tier);
        TabletDataStorage.syncStackDurabilityComponent(actualStack, this.tier);

        String targetName = interactionTarget instanceof ServerPlayer targetServerPlayer
                ? targetServerPlayer.getScoreboardName()
                : interactionTarget.getDisplayName().getString();
        String entityTypeId = isMob
                ? BuiltInRegistries.ENTITY_TYPE.getKey(interactionTarget.getType()).toString()
                : "";

        TabletDataStorage.AddResult result = TabletDataStorage.addPlayer(
                actualStack,
                interactionTarget.getUUID(),
                targetName,
                isMob,
                entityTypeId,
                settings.maxTargets
        );

        switch (result.status()) {
            case ADDED -> {
                PlayerMessages.sendOverlay(
                        serverPlayer,
                        Component.translatable("message.remoteplayer.player_linked", result.assignedName())
                                .withStyle(ChatFormatting.GREEN)
                );
                if (settings.hasDurability()) {
                    //? if >=1.20.5 {
                    EquipmentSlot slot = usedHand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    actualStack.hurtAndBreak(1, serverPlayer, slot);
                    //?} else {
                    /*actualStack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(usedHand));
                    *///?}
                }
            }
            case ALREADY_LINKED -> PlayerMessages.sendOverlay(
                    serverPlayer,
                    Component.translatable("message.remoteplayer.player_already_linked", targetName)
                            .withStyle(ChatFormatting.YELLOW)
            );
            case FULL -> PlayerMessages.sendOverlay(
                    serverPlayer,
                    Component.translatable("message.remoteplayer.tablet_full", settings.maxTargets)
                            .withStyle(ChatFormatting.RED)
            );
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide()) {
            InteractionHand hand = context.getHand();
            EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientScreenHooks.openTabletScreen(hand));
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        *///?}
    }

    //? if >=1.21.2 {
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientScreenHooks.openTabletScreen(usedHand));
        }
        return InteractionResult.SUCCESS;
    }
    //?} else {
    /*@Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide()) {
            EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientScreenHooks.openTabletScreen(usedHand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
    *///?}

    //? if >=1.21.5 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        addTooltipLines(stack, tooltipAdder);
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
    }
    //?} elif >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        addTooltipLines(stack, tooltip::add);
        super.appendHoverText(stack, context, tooltip, flag);
    }
    *///?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        addTooltipLines(stack, tooltip::add);
        super.appendHoverText(stack, level, tooltip, flag);
    }
    *///?}

    private void addTooltipLines(ItemStack stack, java.util.function.Consumer<Component> out) {
        TabletData data = TabletDataStorage.get(stack);
        ModConfig.TierSettings settings = TabletDataStorage.resolveSettings(stack, this.tier);

        if (settings.hasTargetLimit()) {
            out.accept(Component.translatable("tooltip.remoteplayer.linked_limited", data.size(), settings.maxTargets)
                    .withStyle(ChatFormatting.GRAY));
        } else {
            out.accept(Component.translatable("tooltip.remoteplayer.linked_unlimited", data.size())
                    .withStyle(ChatFormatting.AQUA));
        }

        if (settings.hasDurationLimit()) {
            out.accept(Component.translatable("tooltip.remoteplayer.duration_limited", settings.durationSeconds)
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            out.accept(Component.translatable("tooltip.remoteplayer.duration_unlimited")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        if (settings.hasCooldown()) {
            out.accept(Component.translatable("tooltip.remoteplayer.cooldown_limited", settings.formattedCooldown())
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            out.accept(Component.translatable("tooltip.remoteplayer.cooldown_none")
                    .withStyle(ChatFormatting.GREEN));
        }
    }
}
