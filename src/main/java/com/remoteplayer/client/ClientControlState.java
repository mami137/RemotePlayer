package com.remoteplayer.client;

import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.network.InputState;
import com.remoteplayer.util.EntityCompat;
import com.remoteplayer.util.PlayerMessages;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.ControllerInputC2SPacket;
import com.remoteplayer.network.packet.DirectWorldActionC2SPacket;
import com.remoteplayer.network.packet.DisconnectControlPacket;
import com.remoteplayer.network.packet.SyncControlStatePacket;
import com.remoteplayer.network.packet.TargetHotbarSyncS2CPacket;
import com.remoteplayer.network.packet.TargetTelemetryPacket;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
//?}
//? if >=1.21.2 {
import net.minecraft.world.item.component.UseCooldown;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
//? if >=1.21 {
import net.minecraft.world.item.WindChargeItem;
//?}
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side controller & target state holder, camera hijack manager,
 * and 0 ms local movement, block-placement, block-breaking, item-use, and inventory prediction engine.
 */
public final class ClientControlState {
    public static final int LOCAL_PREDICTED_BREAKER_ID = -777777;

    private static SyncControlStatePacket.Role role = SyncControlStatePacket.Role.NONE;
    private static UUID partnerUuid;
    private static String partnerName = "";
    private static int partnerEntityId = -1;

    // Live telemetry for Controller HUD & flight state
    private static double targetX;
    private static double targetY;
    private static double targetZ;
    private static float targetHealth = 20f;
    private static float targetMaxHealth = 20f;
    private static float targetAbsorption = 0f;
    private static int targetArmor = 0;
    private static int targetAirSupply = 300;
    private static int targetMaxAirSupply = 300;
    private static int targetFoodLevel = 20;
    private static boolean targetCreative = false;
    private static boolean targetFlying = false;
    private static boolean targetMayfly = false;
    private static int lastTeleportSeq = 0;
    private static boolean hasReceivedInitialTelemetry = false;
    private static final ItemStack[] targetHotbar = new ItemStack[9];
    private static ItemStack targetOffhand = ItemStack.EMPTY;

    static {
        Arrays.fill(targetHotbar, ItemStack.EMPTY);
    }

    // Captured Controller input state
    private static float capturedForward;
    private static float capturedLeft;
    private static boolean capturedJump;
    private static boolean capturedShift;
    private static boolean capturedSprint;
    private static float controllerYaw;
    private static float controllerPitch;
    private static int controllerHotbarSlot;
    private static boolean capturedAttack;
    private static boolean capturedUse;
    private static boolean prevControllerUseHeld;
    private static int localRightClickDelay;
    private static long lastFastInputSendMs;

    // Vanilla first-person item equip / slot-switch animation & local item cooldowns (Ender Pearl, Wind Charge)
    private static int itemSwapTicker = 20;
    private static int clientActionSeq = 0;
    private static int lastAckedServerSeq = 0;
    private static final Map<Item, CooldownEntry> LOCAL_ITEM_COOLDOWNS = new HashMap<>();
    private static final Map<BlockPos, PendingBlockPrediction> PENDING_PREDICTED_BLOCKS = new HashMap<>();
    private static final List<PredictedSoundEntry> RECENT_PREDICTED_SOUNDS = new ArrayList<>();
    private static final Map<BlockPos, Long> RECENT_PREDICTED_BREAKS = new HashMap<>();

    private record PredictedSoundEntry(SoundEvent sound, double x, double y, double z, long createdAtMs) {
    }

    private static final class PendingBlockPrediction {
        final int actionSeq;
        BlockState latestServerState;
        final long createdAtMs;

        PendingBlockPrediction(int actionSeq, BlockState initialServerState) {
            this.actionSeq = actionSeq;
            this.latestServerState = initialServerState;
            this.createdAtMs = System.currentTimeMillis();
        }
    }

    private static final class CooldownEntry {
        int remainingTicks;
        final int totalTicks;

        CooldownEntry(int totalTicks) {
            this.remainingTicks = totalTicks;
            this.totalTicks = Math.max(1, totalTicks);
        }
    }

    // 0ms Local Block Breaking Crack, Sound & Instant Break Prediction state
    private static BlockPos localDestroyPos;
    private static boolean sentServerStartBreak;
    private static float localDestroyProgress;
    private static float localDestroyTicks;
    private static int localDestroyDelay;

    // 0ms Client-Side Movement Prediction state (Controller side)
    private static boolean predictionInitialized;
    private static boolean hasPrediction;
    private static double predX;
    private static double predY;
    private static double predZ;
    private static Vec3 predictedVelocity = Vec3.ZERO;
    private static boolean predictedOnGround = true;
    private static boolean predictedPlayerFlying;
    private static boolean prevPredictedJump;
    private static int jumpTriggerTicks;
    private static int noJumpDelayTicks;

    // Incoming remote input applied on Target client
    private static InputState incomingTargetInput = InputState.EMPTY;

    private ClientControlState() {
    }

    public static void registerEvents() {
        ClientTickEvent.CLIENT_PRE.register(ClientControlState::onClientTickPre);
        ClientTickEvent.CLIENT_POST.register(ClientControlState::onClientTickPost);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> {
            reset();
            ModConfigManager.restoreLocalConfigOnDisconnect();
        });
    }

    public static int getPartnerEntityId() {
        return partnerEntityId;
    }

    /**
     * Called by ClientLevelMixin#setServerVerifiedBlockState: buffers any incoming server block state
     * generated BEFORE our latest 0 ms predicted block action at this BlockPos was acknowledged,
     * eliminating fast block-place disappear-then-reappear flicker.
     */
    public static boolean shouldBufferServerBlockUpdate(BlockPos pos, BlockState incomingServerState) {
        if (!isControlling() || PENDING_PREDICTED_BLOCKS.isEmpty()) {
            return false;
        }
        PendingBlockPrediction entry = PENDING_PREDICTED_BLOCKS.get(pos);
        if (entry == null) {
            return false;
        }
        if (entry.actionSeq > lastAckedServerSeq) {
            entry.latestServerState = incomingServerState;
            return true;
        }
        PENDING_PREDICTED_BLOCKS.remove(pos);
        return false;
    }

    public static boolean shouldSuppressServerSoundEcho(SoundEvent incomingSound, double x, double y, double z) {
        if (RECENT_PREDICTED_SOUNDS.isEmpty() || incomingSound == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        Iterator<PredictedSoundEntry> it = RECENT_PREDICTED_SOUNDS.iterator();
        while (it.hasNext()) {
            PredictedSoundEntry entry = it.next();
            if (now - entry.createdAtMs > 1500L) {
                it.remove();
                continue;
            }
            if (entry.sound == incomingSound
                    || entry.sound.equals(incomingSound)
                    || java.util.Objects.equals(
                    BuiltInRegistries.SOUND_EVENT.getKey(entry.sound),
                    BuiltInRegistries.SOUND_EVENT.getKey(incomingSound)
            )) {
                double dx = x - entry.x;
                double dy = y - entry.y;
                double dz = z - entry.z;
                if (dx * dx + dy * dy + dz * dz <= 36.0D) {
                    it.remove();
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean shouldSuppressServerBreakEventEcho(BlockPos pos) {
        if (RECENT_PREDICTED_BREAKS.isEmpty() || pos == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        RECENT_PREDICTED_BREAKS.entrySet().removeIf(e -> now - e.getValue() > 1500L);
        return RECENT_PREDICTED_BREAKS.containsKey(pos);
    }

    private static void playPredictedLocalBlockSound(
            Minecraft mc,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            BlockPos pos
    ) {
        RECENT_PREDICTED_SOUNDS.add(new PredictedSoundEntry(
                sound,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                System.currentTimeMillis()
        ));
        mc.getSoundManager().play(new SimpleSoundInstance(
                sound,
                source,
                volume,
                pitch,
                SoundInstance.createUnseededRandom(),
                pos
        ));
    }

    private static void registerLocalBlockPrediction(BlockPos pos, BlockState previousServerState) {
        int seq = ++clientActionSeq;
        PENDING_PREDICTED_BLOCKS.put(pos.immutable(), new PendingBlockPrediction(seq, previousServerState));
    }

    private static void reconcilePredictedBlocksUpTo(int ackSeq) {
        if (PENDING_PREDICTED_BLOCKS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Iterator<Map.Entry<BlockPos, PendingBlockPrediction>> it = PENDING_PREDICTED_BLOCKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, PendingBlockPrediction> mapEntry = it.next();
            PendingBlockPrediction pred = mapEntry.getValue();
            if (pred.actionSeq <= ackSeq) {
                it.remove();
                if (mc.level != null && pred.latestServerState != null) {
                    BlockPos pos = mapEntry.getKey();
                    if (mc.level.getBlockState(pos) != pred.latestServerState) {
                        mc.level.setBlock(pos, pred.latestServerState, 19);
                    }
                }
            }
        }
    }

    private static void expireStalePredictedBlocks(Minecraft mc) {
        if (PENDING_PREDICTED_BLOCKS.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<BlockPos, PendingBlockPrediction>> it = PENDING_PREDICTED_BLOCKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, PendingBlockPrediction> mapEntry = it.next();
            PendingBlockPrediction pred = mapEntry.getValue();
            if (now - pred.createdAtMs > 1500L) {
                it.remove();
                if (mc.level != null && pred.latestServerState != null) {
                    BlockPos pos = mapEntry.getKey();
                    if (mc.level.getBlockState(pos) != pred.latestServerState) {
                        mc.level.setBlock(pos, pred.latestServerState, 19);
                    }
                }
            }
        }
    }

    public static void triggerControllerArmSwing() {
        triggerControllerArmSwing(InteractionHand.MAIN_HAND);
    }

    /**
     * Swings ONLY the controlled Target entity's arm (NEVER mc.player!), keeping the Controller's
     * shielded real body 100% still while ItemInHandRendererMixin renders the first-person swing.
     */
    public static void triggerControllerArmSwing(InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() instanceof LivingEntity camLiving && camLiving != mc.player) {
            EntityCompat.swing(camLiving, hand);
        }
    }

    public static float getTargetItemSwapScale() {
        float delay = 5.0F;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() instanceof RemotePlayer remotePlayer) {
            delay = Math.max(5.0F, remotePlayer.getCurrentItemAttackStrengthDelay());
        }
        return Mth.clamp((itemSwapTicker + 1.0F) / delay, 0.0F, 1.0F);
    }

    public static float getLocalItemCooldownPercent(Item item) {
        if (item == null) {
            return 0.0F;
        }
        CooldownEntry entry = LOCAL_ITEM_COOLDOWNS.get(item);
        if (entry == null || entry.remainingTicks <= 0) {
            return 0.0F;
        }
        return Mth.clamp((float) entry.remainingTicks / (float) entry.totalTicks, 0.0F, 1.0F);
    }

    private static boolean isItemOnLocalCooldown(Item item) {
        return getLocalItemCooldownPercent(item) > 0.0F;
    }

    private static void setLocalItemCooldown(Item item, int ticks) {
        if (item != null && ticks > 0) {
            LOCAL_ITEM_COOLDOWNS.put(item, new CooldownEntry(ticks));
        }
    }

    private static void tickLocalItemCooldowns() {
        if (LOCAL_ITEM_COOLDOWNS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Item, CooldownEntry>> it = LOCAL_ITEM_COOLDOWNS.entrySet().iterator();
        while (it.hasNext()) {
            CooldownEntry entry = it.next().getValue();
            entry.remainingTicks--;
            if (entry.remainingTicks <= 0) {
                it.remove();
            }
        }
    }

    public static int predictDropItem(boolean dropFullStack) {
        if (!isControlling() || isControllingMob()) {
            return clientActionSeq;
        }
        int seq = ++clientActionSeq;
        int slot = getControllerHotbarSlot();
        ItemStack stack = getTargetHotbarItem(slot);
        if (!stack.isEmpty()) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            if (dropFullStack || stack.getCount() <= 1) {
                targetHotbar[slot] = ItemStack.EMPTY;
            } else {
                ItemStack copy = stack.copy();
                copy.shrink(1);
                targetHotbar[slot] = copy;
            }
        }
        return seq;
    }

    public static int predictSwapOffhand() {
        if (!isControlling() || isControllingMob()) {
            return clientActionSeq;
        }
        int seq = ++clientActionSeq;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() instanceof RemotePlayer rp && rp.isUsingItem()) {
            rp.stopUsingItem();
        }
        int slot = getControllerHotbarSlot();
        ItemStack main = getTargetHotbarItem(slot);
        ItemStack off = getTargetOffHandItem();
        targetHotbar[slot] = off.isEmpty() ? ItemStack.EMPTY : off.copy();
        targetOffhand = main.isEmpty() ? ItemStack.EMPTY : main.copy();
        itemSwapTicker = 0;
        return seq;
    }

    public static void handleControllerAttackClick() {
        if (!isControlling()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ClientScreenHooks.currentScreen(mc) != null) {
            return;
        }
        if (isControllingMob()) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            return;
        }

        EntityHitResult entityHit = raycastEntityFromCameraTarget(mc);
        BlockHitResult blockHit = raycastBlockFromCameraTarget(mc);

        if (entityHit != null && isEntityCloserThanBlock(mc, entityHit, blockHit)) {
            clearLocalBlockBreakOverlay(mc, true);
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            itemSwapTicker = 0;
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.ATTACK_ENTITY,
                    InteractionHand.MAIN_HAND,
                    null,
                    Direction.UP,
                    null,
                    entityHit.getEntity().getId()
            );
            return;
        }

        if (blockHit != null) {
            // Mining is advanced exactly once per tick in onClientTickPost (same tick, still 0 ms);
            // calling it here too doubled the first tick's progress and could double-trigger effects.
            localDestroyDelay = 0;
            expireStalePredictedBlocks(mc);
        } else {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            itemSwapTicker = 0;
        }
    }

    public static void handleControllerUseClick() {
        if (!isControlling()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ClientScreenHooks.currentScreen(mc) != null) {
            return;
        }
        if (isControllingMob()) {
            return;
        }
        performControllerRightClick(mc);
    }

    public static void handleControllerPickBlock() {
        if (!isControlling() || isControllingMob()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ClientScreenHooks.currentScreen(mc) != null) {
            return;
        }

        EntityHitResult entityHit = raycastEntityFromCameraTarget(mc);
        BlockHitResult blockHit = raycastBlockFromCameraTarget(mc);

        if (entityHit != null && isEntityCloserThanBlock(mc, entityHit, blockHit)) {
            ItemStack picked = entityHit.getEntity().getPickResult();
            trySelectMatchingHotbarLocally(picked);
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.PICK_BLOCK,
                    InteractionHand.MAIN_HAND,
                    null,
                    Direction.UP,
                    null,
                    entityHit.getEntity().getId()
            );
        } else if (blockHit != null) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = mc.level.getBlockState(pos);
            if (!state.isAir()) {
                ItemStack picked = new ItemStack(state.getBlock().asItem());
                trySelectMatchingHotbarLocally(picked);
                sendDirectWorldAction(
                        DirectWorldActionC2SPacket.ActionType.PICK_BLOCK,
                        InteractionHand.MAIN_HAND,
                        pos,
                        Direction.UP,
                        null,
                        -1
                );
            }
        }
    }

    private static void trySelectMatchingHotbarLocally(ItemStack picked) {
        if (picked == null || picked.isEmpty()) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack s = getTargetHotbarItem(i);
            //? if >=1.20.5 {
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, picked)) {
            //?} else {
            /*if (!s.isEmpty() && ItemStack.isSameItemSameTags(s, picked)) {
            *///?}
                if (controllerHotbarSlot != i) {
                    controllerHotbarSlot = i;
                    itemSwapTicker = 0;
                }
                return;
            }
        }
    }

    private static void performControllerRightClick(Minecraft mc) {
        if (!(mc.getCameraEntity() instanceof RemotePlayer remotePlayer) || mc.level == null) {
            return;
        }
        if (remotePlayer.isUsingItem()) {
            return;
        }

        localRightClickDelay = 4;
        syncRemotePlayerHandsAndLook(remotePlayer);

        EntityHitResult entityHit = raycastEntityFromCameraTarget(mc);
        BlockHitResult blockHit = raycastBlockFromCameraTarget(mc);

        // 1. Entity right-click interaction
        if (entityHit != null && isEntityCloserThanBlock(mc, entityHit, blockHit)) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.INTERACT_ENTITY,
                    InteractionHand.MAIN_HAND,
                    null,
                    Direction.UP,
                    null,
                    entityHit.getEntity().getId()
            );
            return;
        }

        // 2. Block placement & block interaction (0 ms optimistic local placement!)
        if (blockHit != null) {
            BlockPos clickedPos = blockHit.getBlockPos();
            BlockState clickedState = mc.level.getBlockState(clickedPos);
            boolean interactiveBlock = !capturedShift && isInteractiveBlockWhenNotSneaking(clickedState, clickedPos, mc.level);

            if (!interactiveBlock) {
                for (InteractionHand hand : new InteractionHand[]{InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND}) {
                    ItemStack held = hand == InteractionHand.MAIN_HAND ? getTargetMainHandItem() : getTargetOffHandItem();
                    if (!held.isEmpty() && held.getItem() instanceof BlockItem blockItem) {
                        ItemStack simStack = held.copy();
                        remotePlayer.setItemInHand(hand, simStack);
                        BlockPlaceContext placeCtx = new BlockPlaceContext(new UseOnContext(remotePlayer, hand, blockHit));
                        if (placeCtx.canPlace()) {
                            BlockPos placePos = placeCtx.getClickedPos();
                            BlockState stateForPlacement = blockItem.getBlock().getStateForPlacement(placeCtx);
                            if (stateForPlacement != null
                                    && stateForPlacement.canSurvive(mc.level, placePos)
                                    && mc.level.isUnobstructed(stateForPlacement, placePos, CollisionContext.of(remotePlayer))) {
                                BlockState prevServerState = mc.level.getBlockState(placePos);
                                RECENT_PREDICTED_BREAKS.remove(placePos);
                                registerLocalBlockPrediction(placePos, prevServerState);
                                mc.level.setBlock(placePos, stateForPlacement, 11);
                                SoundType soundType = stateForPlacement.getSoundType();
                                playPredictedLocalBlockSound(
                                        mc,
                                        soundType.getPlaceSound(),
                                        SoundSource.BLOCKS,
                                        (soundType.getVolume() + 1.0F) / 2.0F,
                                        soundType.getPitch() * 0.8F,
                                        placePos
                                );
                                triggerControllerArmSwing(hand);

                                if (!targetCreative) {
                                    decrementLocalHeldStack(hand, false);
                                }

                                sendDirectWorldAction(
                                        DirectWorldActionC2SPacket.ActionType.USE_ON_BLOCK,
                                        hand,
                                        placePos,
                                        blockHit.getDirection(),
                                        blockHit,
                                        -1
                                );
                                return;
                            }
                        }
                        break;
                    }
                }
            }

            if (interactiveBlock) {
                triggerControllerArmSwing(InteractionHand.MAIN_HAND);
            } else {
                // Looking at a non-interactive block while holding Ender Pearl / Food / Bow / Shield -> run 0ms item animation too!
                predictLocalItemUseAnimations(mc, remotePlayer, true);
            }

            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.USE_ON_BLOCK,
                    InteractionHand.MAIN_HAND,
                    clickedPos,
                    blockHit.getDirection(),
                    blockHit,
                    -1
            );
            return;
        }

        // 3. Use item in air (Ender Pearl, Snowball, Egg, Splash Potion, Wind Charge, Bow, Food, Potion, Shield, Fishing Rod)
        if (!getTargetMainHandItem().isEmpty() || !getTargetOffHandItem().isEmpty()) {
            predictLocalItemUseAnimations(mc, remotePlayer, false);
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.USE_ITEM,
                    InteractionHand.MAIN_HAND,
                    null,
                    Direction.UP,
                    null,
                    -1
            );
        }
    }

    /**
     * Triggers authentic 0 ms first-person animations, sounds, cooldowns, and continuous eating/drawing states
     * for Ender Pearls, Throwables, Fishing Rods, Food, Potions, Bows, Crossbows, Tridents, and Shields.
     */
    private static void predictLocalItemUseAnimations(Minecraft mc, RemotePlayer remotePlayer, boolean lookingAtBlock) {
        for (InteractionHand hand : new InteractionHand[]{InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND}) {
            ItemStack stack = hand == InteractionHand.MAIN_HAND ? getTargetMainHandItem() : getTargetOffHandItem();
            if (stack.isEmpty() || stack.getItem() instanceof BlockItem) {
                continue;
            }
            Item item = stack.getItem();
            if (isItemOnLocalCooldown(item)) {
                return;
            }

            // Firework rockets boost Elytra in air, or launch on blocks
            if (item instanceof FireworkRocketItem && (lookingAtBlock || remotePlayer.isFallFlying())) {
                triggerControllerArmSwing(hand);
                if (!targetCreative) {
                    decrementLocalHeldStack(hand);
                }
                return;
            }

            // Instant throwables & castables (Ender Pearl, Snowball, Egg, Splash/Lingering Potion, XP Bottle, Wind Charge, Eye of Ender, Fishing Rod)
            SoundEvent throwSound = resolveThrowableSound(item);
            if (throwSound != null || item instanceof FishingRodItem || item instanceof EnderEyeItem) {
                triggerControllerArmSwing(hand);
                if (throwSound != null && mc.level != null) {
                    playPredictedLocalBlockSound(
                            mc,
                            throwSound,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (mc.level.getRandom().nextFloat() * 0.4F + 0.8F),
                            remotePlayer.blockPosition()
                    );
                }

                int cooldownTicks = resolveDefaultCooldownTicks(stack);
                if (cooldownTicks > 0) {
                    setLocalItemCooldown(item, cooldownTicks);
                }
                if (!targetCreative && !(item instanceof FishingRodItem)) {
                    decrementLocalHeldStack(hand);
                }
                return;
            }

            // Continuous use items (Food, Drinkable Potions, Milk, Honey, Bow, Crossbow, Trident, Shield, Spyglass, Goat Horn)
            //? if >=1.21 {
            int useDuration = stack.getUseDuration(remotePlayer);
            //?} else {
            /*int useDuration = stack.getUseDuration();
            *///?}
            if (useDuration > 0) {
                //? if >=1.20.5 {
                FoodProperties food = stack.get(DataComponents.FOOD);
                if (food != null && !food.canAlwaysEat() && !targetCreative && targetFoodLevel >= 20) {
                    continue;
                }
                //?}
                remotePlayer.setItemInHand(hand, stack);
                remotePlayer.startUsingItem(hand);
                return;
            }
        }
    }

    private static SoundEvent resolveThrowableSound(Item item) {
        if (item instanceof EnderpearlItem) {
            return SoundEvents.ENDER_PEARL_THROW;
        }
        if (item instanceof SnowballItem) {
            return SoundEvents.SNOWBALL_THROW;
        }
        if (item instanceof EggItem) {
            return SoundEvents.EGG_THROW;
        }
        if (item instanceof ThrowablePotionItem || item instanceof ExperienceBottleItem) {
            return SoundEvents.SPLASH_POTION_THROW;
        }
        //? if >=1.21 {
        if (item instanceof WindChargeItem) {
            return SoundEvents.WIND_CHARGE_THROW;
        }
        //?}
        return null;
    }

    private static int resolveDefaultCooldownTicks(ItemStack stack) {
        //? if >=1.21.2 {
        UseCooldown cd = stack.get(DataComponents.USE_COOLDOWN);
        if (cd != null && cd.seconds() > 0.0F) {
            return Mth.ceil(cd.seconds() * 20.0F);
        }
        //?}
        if (stack.getItem() instanceof EnderpearlItem) {
            return 20;
        }
        //? if >=1.21 {
        if (stack.getItem() instanceof WindChargeItem) {
            return 10;
        }
        //?}
        return 0;
    }

    private static void decrementLocalHeldStack(InteractionHand hand) {
        decrementLocalHeldStack(hand, true);
    }

    private static void decrementLocalHeldStack(InteractionHand hand, boolean incrementSeq) {
        if (incrementSeq) {
            ++clientActionSeq;
        }
        if (hand == InteractionHand.MAIN_HAND) {
            int slot = getControllerHotbarSlot();
            ItemStack cur = getTargetHotbarItem(slot);
            if (!cur.isEmpty()) {
                if (cur.getCount() <= 1) {
                    targetHotbar[slot] = ItemStack.EMPTY;
                } else {
                    ItemStack next = cur.copy();
                    next.shrink(1);
                    targetHotbar[slot] = next;
                }
            }
        } else {
            ItemStack cur = getTargetOffHandItem();
            if (!cur.isEmpty()) {
                if (cur.getCount() <= 1) {
                    targetOffhand = ItemStack.EMPTY;
                } else {
                    ItemStack next = cur.copy();
                    next.shrink(1);
                    targetOffhand = next;
                }
            }
        }
    }

    private static boolean isInteractiveBlockWhenNotSneaking(BlockState state, BlockPos pos, Level level) {
        if (level.getBlockEntity(pos) instanceof MenuProvider) {
            return true;
        }
        Block block = state.getBlock();
        return block instanceof DoorBlock
                || block instanceof TrapDoorBlock
                || block instanceof FenceGateBlock
                || block instanceof ButtonBlock
                || block instanceof LeverBlock
                || block instanceof CraftingTableBlock
                || block instanceof EnderChestBlock
                || block instanceof AnvilBlock
                || block instanceof BedBlock
                || block instanceof DiodeBlock
                || block instanceof NoteBlock
                || block instanceof SignBlock;
    }

    private static void syncRemotePlayerHandsAndLook(RemotePlayer remotePlayer) {
        int slot = getControllerHotbarSlot();
        //? if >=1.21.5 {
        remotePlayer.getInventory().setSelectedSlot(slot);
        //?} else {
        /*remotePlayer.getInventory().selected = slot;
        *///?}
        ItemStack mainTarget = getTargetMainHandItem();
        ItemStack offTarget = getTargetOffHandItem();
        remotePlayer.getInventory().setItem(slot, mainTarget);

        // Preserve active useItem reference while eating/drawing bow unless the item type actually changed
        if (!remotePlayer.isUsingItem()) {
            remotePlayer.setItemInHand(InteractionHand.MAIN_HAND, mainTarget);
            remotePlayer.setItemInHand(InteractionHand.OFF_HAND, offTarget);
        } else {
            InteractionHand activeHand = remotePlayer.getUsedItemHand();
            ItemStack desiredActive = activeHand == InteractionHand.MAIN_HAND ? mainTarget : offTarget;
            //? if >=1.20.5 {
            if (desiredActive.isEmpty() || !ItemStack.isSameItemSameComponents(remotePlayer.getUseItem(), desiredActive)) {
            //?} else {
            /*if (desiredActive.isEmpty() || !ItemStack.isSameItemSameTags(remotePlayer.getUseItem(), desiredActive)) {
            *///?}
                remotePlayer.stopUsingItem();
                remotePlayer.setItemInHand(InteractionHand.MAIN_HAND, mainTarget);
                remotePlayer.setItemInHand(InteractionHand.OFF_HAND, offTarget);
            }
        }

        remotePlayer.setYRot(controllerYaw);
        remotePlayer.setXRot(Mth.clamp(controllerPitch, -90.0F, 90.0F));
        remotePlayer.setYHeadRot(controllerYaw);
        remotePlayer.setShiftKeyDown(capturedShift);
    }

    private static void sendDirectWorldAction(
            DirectWorldActionC2SPacket.ActionType type,
            InteractionHand hand,
            BlockPos pos,
            Direction face,
            BlockHitResult hitResult,
            int entityId
    ) {
        ModNetworking.sendToServer(new DirectWorldActionC2SPacket(
                type,
                clientActionSeq,
                hasPrediction,
                predX,
                predY,
                predZ,
                predictedOnGround,
                predictedPlayerFlying,
                controllerYaw,
                Mth.clamp(controllerPitch, -90.0F, 90.0F),
                getControllerHotbarSlot(),
                capturedShift,
                hand,
                pos,
                face,
                hitResult,
                entityId
        ));
    }

    public static boolean isControlling() {
        return role == SyncControlStatePacket.Role.CONTROLLER;
    }

    public static boolean isControllingMob() {
        return isControlling() && targetFoodLevel < 0;
    }

    public static boolean isTargetCreative() {
        return isControlling() && targetCreative;
    }

    public static int getControllerHotbarSlot() {
        return Mth.clamp(controllerHotbarSlot, 0, 8);
    }

    public static float getControllerYaw() {
        return controllerYaw;
    }

    public static float getControllerPitch() {
        return controllerPitch;
    }

    public static ItemStack getTargetHotbarItem(int slot) {
        if (slot < 0 || slot >= 9) {
            return ItemStack.EMPTY;
        }
        return targetHotbar[slot] != null ? targetHotbar[slot] : ItemStack.EMPTY;
    }

    public static ItemStack getTargetMainHandItem() {
        ItemStack synced = getTargetHotbarItem(controllerHotbarSlot);
        if (!synced.isEmpty()) {
            return synced;
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getTargetOffHandItem() {
        if (targetOffhand != null && !targetOffhand.isEmpty()) {
            return targetOffhand;
        }
        return ItemStack.EMPTY;
    }

    public static void applyHotbarSync(TargetHotbarSyncS2CPacket packet) {
        if (!isControlling()) {
            return;
        }
        if (packet.ackActionSeq() > lastAckedServerSeq) {
            lastAckedServerSeq = packet.ackActionSeq();
            reconcilePredictedBlocksUpTo(lastAckedServerSeq);
        }
        // Ignore stale in-flight hotbar syncs sent before our latest optimistic block-place/drop/swap action
        if (packet.ackActionSeq() < clientActionSeq) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            targetHotbar[i] = i < packet.hotbar().size() ? packet.hotbar().get(i) : ItemStack.EMPTY;
        }
        targetOffhand = packet.offhand() != null ? packet.offhand() : ItemStack.EMPTY;
    }

    public static boolean isControlled() {
        return role == SyncControlStatePacket.Role.TARGET;
    }

    public static String getPartnerName() {
        return partnerName;
    }

    public static double getTargetX() {
        return hasPrediction ? predX : targetX;
    }

    public static double getTargetY() {
        return hasPrediction ? predY : targetY;
    }

    public static double getTargetZ() {
        return hasPrediction ? predZ : targetZ;
    }

    public static float getTargetHealth() {
        return targetHealth;
    }

    public static float getTargetMaxHealth() {
        return targetMaxHealth;
    }

    public static float getTargetAbsorption() {
        return targetAbsorption;
    }

    public static int getTargetArmor() {
        return targetArmor;
    }

    public static int getTargetAirSupply() {
        return targetAirSupply;
    }

    public static int getTargetMaxAirSupply() {
        return targetMaxAirSupply;
    }

    public static int getTargetFoodLevel() {
        return targetFoodLevel;
    }

    public static InputState getIncomingTargetInput() {
        return incomingTargetInput;
    }

    public static void onAuthoritativeSnap(Vec3 snappedPos) {
        predX = snappedPos.x;
        predY = snappedPos.y;
        predZ = snappedPos.z;
        predictedVelocity = Vec3.ZERO;
        predictionInitialized = false;
    }

    public static void predictControlledPlayerStep(RemotePlayer player) {
        //? if >=1.21.5 {
        player.getInterpolation().cancel();
        //?}
        if (!player.level().hasChunkAt(player.blockPosition())) {
            return;
        }

        syncRemotePlayerHandsAndLook(player);

        Minecraft mc = Minecraft.getInstance();
        if (!predictionInitialized) {
            predictedVelocity = Vec3.ZERO;
            predictedOnGround = player.onGround();
            predictedPlayerFlying = targetFlying;
            predictionInitialized = true;
        } else if (player.hurtTime >= 9) {
            predictedVelocity = player.getDeltaMovement();
            predictedOnGround = player.onGround();
        } else {
            player.setDeltaMovement(predictedVelocity);
            player.setOnGround(predictedOnGround);
        }

        float rawFwd = 0.0F;
        float rawLeft = 0.0F;
        boolean jump = false;
        boolean shift = false;
        boolean sprint = false;
        if (ClientScreenHooks.currentScreen(mc) == null) {
            rawFwd = (mc.options.keyUp.isDown() ? 1.0F : 0.0F) - (mc.options.keyDown.isDown() ? 1.0F : 0.0F);
            rawLeft = (mc.options.keyLeft.isDown() ? 1.0F : 0.0F) - (mc.options.keyRight.isDown() ? 1.0F : 0.0F);
            if (rawFwd != 0.0F && rawLeft != 0.0F) {
                rawFwd *= 0.70710677F;
                rawLeft *= 0.70710677F;
            }
            jump = mc.options.keyJump.isDown();
            shift = mc.options.keyShift.isDown();
            sprint = mc.options.keySprint.isDown();
        }
        capturedForward = rawFwd;
        capturedLeft = rawLeft;
        capturedJump = jump;
        capturedShift = shift;
        capturedSprint = sprint;

        if (jumpTriggerTicks > 0) {
            jumpTriggerTicks--;
        }
        if (!targetMayfly && !player.isSpectator()) {
            predictedPlayerFlying = false;
        } else if (jump && !prevPredictedJump && !player.onClimbable() && !player.isPassenger() && !player.isInWater()) {
            if (jumpTriggerTicks == 0) {
                jumpTriggerTicks = 7;
            } else {
                predictedPlayerFlying = !predictedPlayerFlying;
                if (predictedPlayerFlying) {
                    Vec3 dv = player.getDeltaMovement();
                    player.setDeltaMovement(dv.x, Math.max(0.0D, dv.y * 0.3D), dv.z);
                }
                jumpTriggerTicks = 0;
            }
        }
        prevPredictedJump = jump;

        float yaw = controllerYaw;
        float pitch = Mth.clamp(controllerPitch, -90.0F, 90.0F);
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.yBodyRot = yaw;

        player.getAbilities().flying = predictedPlayerFlying;
        player.getAbilities().mayfly = targetMayfly;

        boolean crouching = shift && !predictedPlayerFlying && !player.isSwimming() && !player.isPassenger();
        player.setShiftKeyDown(shift);
        if (crouching) {
            player.setPose(Pose.CROUCHING);
        } else if (player.getPose() == Pose.CROUCHING) {
            player.setPose(Pose.STANDING);
        }

        boolean canSprint = targetFoodLevel > 6 || targetMayfly;
        boolean shouldSprint = sprint && rawFwd > 0.0F && !crouching && !player.isUsingItem() && canSprint && !player.horizontalCollision;
        player.setSprinting(shouldSprint);

        float inputScale = 0.98F;
        if (crouching) {
            inputScale *= 0.3F;
        }
        if (player.isUsingItem() && !player.isPassenger()) {
            inputScale *= 0.2F;
        }
        float xxa = rawLeft * inputScale;
        float zza = rawFwd * inputScale;
        player.xxa = xxa;
        player.zza = zza;
        player.setJumping(jump);

        if (predictedPlayerFlying) {
            int flyVertical = (jump ? 1 : 0) - (shift ? 1 : 0);
            if (flyVertical != 0) {
                Vec3 dv = player.getDeltaMovement();
                double flyAccel = player.getAbilities().getFlyingSpeed() * 3.0F * flyVertical;
                player.setDeltaMovement(dv.x, dv.y + flyAccel, dv.z);
            }
            player.resetFallDistance();
            noJumpDelayTicks = 0;
        } else {
            if (noJumpDelayTicks > 0) {
                noJumpDelayTicks--;
            }
            if (jump) {
                if (player.isInWater() || player.isInLava()) {
                    player.setDeltaMovement(player.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
                } else if (player.onGround() && noJumpDelayTicks == 0) {
                    player.jumpFromGround();
                    noJumpDelayTicks = 10;
                }
            } else {
                noJumpDelayTicks = 0;
            }
        }

        player.noPhysics = player.isSpectator();
        player.travel(new Vec3(xxa, 0.0D, zza));

        if (predictedPlayerFlying && player.onGround() && !player.isSpectator()) {
            predictedPlayerFlying = false;
            player.getAbilities().flying = false;
        }

        predictedVelocity = player.getDeltaMovement();
        predictedOnGround = player.onGround();
        predX = player.getX();
        predY = player.getY();
        predZ = player.getZ();
        hasPrediction = true;
    }

    public static void predictControlledMobStep(LivingEntity mob) {
        //? if >=1.21.5 {
        mob.getInterpolation().cancel();
        //?}
        if (!mob.level().hasChunkAt(mob.blockPosition())) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (!predictionInitialized) {
            predictedVelocity = Vec3.ZERO;
            predictedOnGround = mob.onGround();
            predictionInitialized = true;
        } else if (mob.hurtTime >= 9) {
            predictedVelocity = mob.getDeltaMovement();
            predictedOnGround = mob.onGround();
        } else {
            mob.setDeltaMovement(predictedVelocity);
            mob.setOnGround(predictedOnGround);
        }

        float rawFwd = 0.0F;
        float rawLeft = 0.0F;
        boolean jump = false;
        boolean shift = false;
        boolean sprint = false;
        if (ClientScreenHooks.currentScreen(mc) == null) {
            rawFwd = (mc.options.keyUp.isDown() ? 1.0F : 0.0F) - (mc.options.keyDown.isDown() ? 1.0F : 0.0F);
            rawLeft = (mc.options.keyLeft.isDown() ? 1.0F : 0.0F) - (mc.options.keyRight.isDown() ? 1.0F : 0.0F);
            if (rawFwd != 0.0F && rawLeft != 0.0F) {
                rawFwd *= 0.70710677F;
                rawLeft *= 0.70710677F;
            }
            jump = mc.options.keyJump.isDown();
            shift = mc.options.keyShift.isDown();
            sprint = mc.options.keySprint.isDown();
        }
        capturedForward = rawFwd;
        capturedLeft = rawLeft;
        capturedJump = jump;
        capturedShift = shift;
        capturedSprint = sprint;

        float yaw = controllerYaw;
        float pitch = Mth.clamp(controllerPitch, -90.0F, 90.0F);
        mob.setYRot(yaw);
        mob.setXRot(pitch);
        mob.setYHeadRot(yaw);
        mob.yBodyRot = yaw;
        mob.noPhysics = false;

        double baseSpeed = mob.getAttribute(Attributes.MOVEMENT_SPEED) != null
                ? mob.getAttributeValue(Attributes.MOVEMENT_SPEED)
                : 0.25D;

        boolean flyingMob = targetFlying || mob instanceof EnderDragon || mob.isNoGravity();
        double speed;
        if (flyingMob) {
            double flyBase = Mth.clamp(baseSpeed * 0.72D, 0.18D, 0.32D);
            speed = sprint ? flyBase * 1.30D : flyBase;
        } else {
            double walkBase = Mth.clamp(baseSpeed * 0.80D, 0.12D, 0.26D);
            speed = sprint ? Mth.clamp(walkBase * 1.30D, 0.16D, 0.34D) : walkBase;
        }

        double yawRad = Math.toRadians(yaw);
        double sin = Math.sin(yawRad);
        double cos = Math.cos(yawRad);
        double moveX = (-sin * rawFwd + cos * rawLeft);
        double moveZ = (cos * rawFwd + sin * rawLeft);
        double horizLen = Math.hypot(moveX, moveZ);
        if (horizLen > 1.0E-4D) {
            moveX = (moveX / horizLen) * speed;
            moveZ = (moveZ / horizLen) * speed;
        } else {
            moveX = 0.0D;
            moveZ = 0.0D;
        }

        if (noJumpDelayTicks > 0) {
            noJumpDelayTicks--;
        }

        Vec3 currentVel = mob.getDeltaMovement();
        double moveY;
        if (flyingMob) {
            mob.resetFallDistance();
            double verticalSpeed = speed * 0.65D;
            double desiredVy = (jump ? verticalSpeed : 0.0D) - (shift ? verticalSpeed : 0.0D);
            moveY = Mth.lerp(0.45D, currentVel.y, desiredVy);
            if (Math.abs(moveY) < 1.0E-4D) {
                moveY = 0.0D;
            }
        } else if (mob.isInWater()) {
            moveY = jump ? 0.20D : (shift ? -0.18D : currentVel.y * 0.85D - 0.02D);
        } else {
            if (jump && mob.onGround() && noJumpDelayTicks == 0) {
                moveY = 0.42D;
                noJumpDelayTicks = 10;
            } else {
                if (!jump) {
                    noJumpDelayTicks = 0;
                }
                double baseVy = (mob.onGround() && currentVel.y < 0.0D) ? 0.0D : currentVel.y;
                moveY = (baseVy - 0.08D) * 0.98D;
            }
        }

        if (mob instanceof EnderDragon) {
            mob.setDeltaMovement(0.0D, moveY, 0.0D);
            mob.move(MoverType.SELF, new Vec3(moveX * 2.0D, moveY * 1.15D, moveZ * 2.0D));
        } else {
            mob.setDeltaMovement(moveX, moveY, moveZ);
            mob.move(MoverType.SELF, mob.getDeltaMovement());
        }
        mob.setSprinting(sprint && rawFwd > 0.0F);

        predictedVelocity = mob.getDeltaMovement();
        predictedOnGround = mob.onGround();
        predX = mob.getX();
        predY = mob.getY();
        predZ = mob.getZ();
        hasPrediction = true;
    }

    public static void reconcileTargetAfterAiStep(LocalPlayer player) {
        if (!isControlled() || !incomingTargetInput.hasPrediction()) {
            return;
        }
        if (player.getAbilities().mayfly) {
            player.getAbilities().flying = incomingTargetInput.predFlying();
        }
        Vec3 desiredPos = new Vec3(
                incomingTargetInput.predX(),
                incomingTargetInput.predY(),
                incomingTargetInput.predZ()
        );
        Vec3 delta = desiredPos.subtract(player.position());
        double errSq = delta.lengthSqr();

        if (errSq > 0.0009D && errSq < 100.0D) {
            if (player.level().noCollision(player, player.getBoundingBox().move(delta))) {
                player.setPos(desiredPos.x, desiredPos.y, desiredPos.z);
            } else {
                player.move(MoverType.SELF, delta);
            }
            player.setDeltaMovement(
                    incomingTargetInput.predVx(),
                    incomingTargetInput.predVy(),
                    incomingTargetInput.predVz()
            );
            player.setOnGround(incomingTargetInput.predOnGround());
        }
    }

    private static BlockHitResult raycastBlockFromCameraTarget(Minecraft mc) {
        if (mc.level == null) {
            return null;
        }
        Entity cam = mc.getCameraEntity();
        if (!(cam instanceof LivingEntity living)) {
            return null;
        }
        double reach = targetCreative ? 5.0D : 4.5D;
        Vec3 eyePos = living.getEyePosition();
        Vec3 lookVec = Vec3.directionFromRotation(Mth.clamp(controllerPitch, -90.0F, 90.0F), controllerYaw);
        Vec3 endPos = eyePos.add(lookVec.scale(reach));
        BlockHitResult result = mc.level.clip(new ClipContext(
                eyePos, endPos, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, living
        ));
        return result.getType() == HitResult.Type.BLOCK ? result : null;
    }

    private static EntityHitResult raycastEntityFromCameraTarget(Minecraft mc) {
        if (mc.level == null) {
            return null;
        }
        Entity cam = mc.getCameraEntity();
        if (!(cam instanceof LivingEntity living)) {
            return null;
        }
        double reach = targetCreative ? 5.0D : 3.0D;
        Vec3 eyePos = living.getEyePosition();
        Vec3 lookVec = Vec3.directionFromRotation(Mth.clamp(controllerPitch, -90.0F, 90.0F), controllerYaw);
        Vec3 endPos = eyePos.add(lookVec.scale(reach));
        AABB searchBox = living.getBoundingBox().expandTowards(lookVec.scale(reach)).inflate(1.0D);
        return ProjectileUtil.getEntityHitResult(
                living,
                eyePos,
                endPos,
                searchBox,
                e -> !e.isSpectator() && e.isPickable() && e != living && e != mc.player,
                reach * reach
        );
    }

    private static boolean isEntityCloserThanBlock(Minecraft mc, EntityHitResult entityHit, BlockHitResult blockHit) {
        if (entityHit == null) {
            return false;
        }
        if (blockHit == null) {
            return true;
        }
        Entity cam = mc.getCameraEntity();
        if (cam == null) {
            return true;
        }
        Vec3 eye = cam.getEyePosition();
        return eye.distanceToSqr(entityHit.getLocation()) < eye.distanceToSqr(blockHit.getLocation());
    }

    private static void clearLocalBlockBreakOverlay(Minecraft mc, boolean notifyServerAbort) {
        if (localDestroyPos != null) {
            if (mc.level != null) {
                mc.level.destroyBlockProgress(LOCAL_PREDICTED_BREAKER_ID, localDestroyPos, -1);
            }
            if (notifyServerAbort && sentServerStartBreak && isControlling() && !isControllingMob()) {
                sendDirectWorldAction(
                        DirectWorldActionC2SPacket.ActionType.ABORT_BREAK_BLOCK,
                        InteractionHand.MAIN_HAND,
                        localDestroyPos,
                        Direction.UP,
                        null,
                        -1
                );
            }
        }
        localDestroyPos = null;
        sentServerStartBreak = false;
        localDestroyProgress = 0.0F;
        localDestroyTicks = 0.0F;
    }

    private static void tickLocalMiningPrediction(Minecraft mc) {
        if (!isControlling() || isControllingMob() || mc.level == null || mc.player == null) {
            clearLocalBlockBreakOverlay(mc, false);
            return;
        }

        if (ClientScreenHooks.currentScreen(mc) != null || !capturedAttack) {
            clearLocalBlockBreakOverlay(mc, true);
            localDestroyDelay = 0;
            return;
        }

        if (!(mc.getCameraEntity() instanceof RemotePlayer remotePlayer)) {
            clearLocalBlockBreakOverlay(mc, false);
            return;
        }

        EntityHitResult entityHit = raycastEntityFromCameraTarget(mc);
        BlockHitResult hit = raycastBlockFromCameraTarget(mc);
        if (hit == null || (entityHit != null && isEntityCloserThanBlock(mc, entityHit, hit))) {
            clearLocalBlockBreakOverlay(mc, true);
            return;
        }

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        BlockState state = mc.level.getBlockState(pos);
        if (state.isAir()) {
            clearLocalBlockBreakOverlay(mc, false);
            return;
        }

        //? if >=26.3 {
        /*if (!remotePlayer.isSwinging() || remotePlayer.getSwingAnimation(0.0F) >= 0.5F) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
        }
        mc.level.addBreakingBlockEffects(pos, face, false);
        *///?} elif >=1.21.9 {
        if (!remotePlayer.swinging || remotePlayer.swingTime >= 3) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
        }
        mc.level.addBreakingBlockEffect(pos, face);
        //?} else {
        /*if (!remotePlayer.swinging || remotePlayer.swingTime >= 3) {
            triggerControllerArmSwing(InteractionHand.MAIN_HAND);
        }
        mc.particleEngine.crack(pos, face);
        *///?}

        if (localDestroyDelay > 0) {
            localDestroyDelay--;
            return;
        }

        if (targetCreative) {
            clearLocalBlockBreakOverlay(mc, false);
            BlockPos brokenPos = pos.immutable();
            registerLocalBlockPrediction(brokenPos, state);
            RECENT_PREDICTED_BREAKS.put(brokenPos, System.currentTimeMillis());
            SoundType soundType = state.getSoundType();
            playPredictedLocalBlockSound(
                    mc,
                    soundType.getBreakSound(),
                    SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F,
                    soundType.getPitch() * 0.8F,
                    brokenPos
            );
            mc.level.addDestroyBlockEffect(brokenPos, state);
            mc.level.removeBlock(brokenPos, false);
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.CREATIVE_BREAK_BLOCK,
                    InteractionHand.MAIN_HAND,
                    brokenPos,
                    face,
                    null,
                    -1
            );
            localDestroyDelay = 5;
            return;
        }

        syncRemotePlayerHandsAndLook(remotePlayer);

        if (localDestroyPos == null || !localDestroyPos.equals(pos)) {
            clearLocalBlockBreakOverlay(mc, true);
            localDestroyPos = pos.immutable();
            sentServerStartBreak = true;
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.START_BREAK_BLOCK,
                    InteractionHand.MAIN_HAND,
                    localDestroyPos,
                    face,
                    null,
                    -1
            );
        }

        float deltaProgress = state.getDestroyProgress(remotePlayer, mc.level, pos);
        localDestroyProgress += deltaProgress;

        if (localDestroyTicks % 4.0F == 0.0F && localDestroyProgress < 1.0F) {
            SoundType soundType = state.getSoundType();
            mc.getSoundManager().play(new SimpleSoundInstance(
                    soundType.getHitSound(),
                    SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 8.0F,
                    soundType.getPitch() * 0.5F,
                    SoundInstance.createUnseededRandom(),
                    pos
            ));
        }
        localDestroyTicks += 1.0F;

        if (localDestroyProgress >= 1.0F) {
            BlockPos brokenPos = pos.immutable();
            registerLocalBlockPrediction(brokenPos, state);
            RECENT_PREDICTED_BREAKS.put(brokenPos, System.currentTimeMillis());
            SoundType soundType = state.getSoundType();
            playPredictedLocalBlockSound(
                    mc,
                    soundType.getBreakSound(),
                    SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F,
                    soundType.getPitch() * 0.8F,
                    brokenPos
            );
            mc.level.destroyBlockProgress(LOCAL_PREDICTED_BREAKER_ID, brokenPos, -1);
            mc.level.addDestroyBlockEffect(brokenPos, state);
            mc.level.removeBlock(brokenPos, false);
            sendDirectWorldAction(
                    DirectWorldActionC2SPacket.ActionType.FINISH_BREAK_BLOCK,
                    InteractionHand.MAIN_HAND,
                    brokenPos,
                    face,
                    null,
                    -1
            );
            localDestroyPos = null;
            sentServerStartBreak = false;
            localDestroyProgress = 0.0F;
            localDestroyTicks = 0.0F;
            localDestroyDelay = 5;
        } else {
            int stage = Mth.clamp((int) (localDestroyProgress * 10.0F), 0, 9);
            mc.level.destroyBlockProgress(LOCAL_PREDICTED_BREAKER_ID, pos, stage);
        }
    }

    public static void applySyncPacket(SyncControlStatePacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (packet.role() == SyncControlStatePacket.Role.NONE) {
            reset();
            return;
        }

        role = packet.role();
        partnerUuid = packet.partnerUuid();
        partnerName = packet.partnerName();
        partnerEntityId = packet.partnerEntityId();

        if (role == SyncControlStatePacket.Role.CONTROLLER) {
            controllerYaw = packet.initialYaw();
            controllerPitch = packet.initialPitch();
            controllerHotbarSlot = Mth.clamp(packet.initialHotbarSlot(), 0, 8);
            itemSwapTicker = 20;
            clientActionSeq = 0;
            lastAckedServerSeq = 0;
            PENDING_PREDICTED_BLOCKS.clear();
            localRightClickDelay = 0;
            prevControllerUseHeld = false;
            hasReceivedInitialTelemetry = false;
            LOCAL_ITEM_COOLDOWNS.clear();
            predictionInitialized = false;
            hasPrediction = false;
            predictedVelocity = Vec3.ZERO;
            attachCameraToTarget(mc);
        } else if (role == SyncControlStatePacket.Role.TARGET) {
            incomingTargetInput = new InputState(
                    0f, 0f, false, false, false,
                    packet.initialYaw(), packet.initialPitch(),
                    Mth.clamp(packet.initialHotbarSlot(), 0, 8),
                    false, false, false
            );
            if (mc.player != null) {
                PlayerMessages.sendOverlay(
                        mc.player,
                        Component.translatable("message.remoteplayer.controlled_by", partnerName)
                                .withStyle(ChatFormatting.RED)
                );
            }
        }
    }

    public static void applyTelemetry(TargetTelemetryPacket packet) {
        if (!isControlling()) {
            return;
        }
        targetX = packet.x();
        targetY = packet.y();
        targetZ = packet.z();
        targetHealth = packet.health();
        targetMaxHealth = Math.max(1f, packet.maxHealth());
        targetAbsorption = Math.max(0f, packet.absorption());
        targetArmor = Math.max(0, packet.armorValue());
        targetAirSupply = packet.airSupply();
        targetMaxAirSupply = Math.max(1, packet.maxAirSupply());
        targetFoodLevel = packet.foodLevel();
        targetCreative = packet.creative();
        targetFlying = packet.flying();
        targetMayfly = packet.mayfly();
        partnerEntityId = packet.targetEntityId();

        Minecraft mc = Minecraft.getInstance();
        if (!hasReceivedInitialTelemetry) {
            hasReceivedInitialTelemetry = true;
            lastTeleportSeq = packet.teleportSeq();
            if (!predictionInitialized) {
                predictedPlayerFlying = packet.flying();
            }
        } else if (packet.teleportSeq() != lastTeleportSeq) {
            // Deterministic external server teleport (Ender Pearl landing, Chorus Fruit, /tp, Enderman teleport, Shield push)
            lastTeleportSeq = packet.teleportSeq();
            Vec3 snapped = new Vec3(packet.x(), packet.y(), packet.z());
            Entity cam = mc.getCameraEntity();
            if (cam != null && cam != mc.player) {
                cam.setPos(snapped.x, snapped.y, snapped.z);
                cam.setOldPosAndRot();
            }
            onAuthoritativeSnap(snapped);
        }

        if (mc.getCameraEntity() == null || mc.getCameraEntity() == mc.player) {
            attachCameraToTarget(mc);
        }
    }

    public static void applyRemoteInput(InputState input) {
        if (isControlled()) {
            incomingTargetInput = input;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.setYRot(input.yRot());
                mc.player.setXRot(Mth.clamp(input.xRot(), -90.0F, 90.0F));
                mc.player.yRotO = input.yRot();
                mc.player.xRotO = mc.player.getXRot();
                mc.player.setYHeadRot(input.yRot());
            }
        }
    }

    public static void pollFrameMovementChanges() {
        if (!isControlling()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || ClientScreenHooks.currentScreen(mc) != null) {
            return;
        }
        float fwd = (mc.options.keyUp.isDown() ? 1.0F : 0.0F) - (mc.options.keyDown.isDown() ? 1.0F : 0.0F);
        float left = (mc.options.keyLeft.isDown() ? 1.0F : 0.0F) - (mc.options.keyRight.isDown() ? 1.0F : 0.0F);
        if (fwd != 0.0F && left != 0.0F) {
            fwd *= 0.70710677F;
            left *= 0.70710677F;
        }
        boolean jump = mc.options.keyJump.isDown();
        boolean shift = mc.options.keyShift.isDown();
        boolean sprint = mc.options.keySprint.isDown();
        captureControllerMovement(fwd, left, jump, shift, sprint);
    }

    public static void captureControllerMovement(float forward, float left, boolean jump, boolean shift, boolean sprint) {
        boolean changed = forward != capturedForward
                || left != capturedLeft
                || jump != capturedJump
                || shift != capturedShift
                || sprint != capturedSprint;
        capturedForward = forward;
        capturedLeft = left;
        capturedJump = jump;
        capturedShift = shift;
        capturedSprint = sprint;
        if (changed) {
            sendImmediateControllerInput();
        }
    }

    public static void captureControllerActions(boolean attackHeld, boolean useHeld, boolean urgentFlush) {
        boolean changed = attackHeld != capturedAttack || useHeld != capturedUse;
        capturedAttack = attackHeld;
        capturedUse = useHeld;
        if (urgentFlush || changed) {
            sendImmediateControllerInput();
        }
    }

    private static InputState buildCurrentInputState(boolean noScreenOpen) {
        if (!noScreenOpen) {
            return new InputState(
                    0f, 0f, false, false, false,
                    controllerYaw, controllerPitch, controllerHotbarSlot,
                    false, false, false,
                    hasPrediction,
                    predX, predY, predZ,
                    (float) predictedVelocity.x, (float) predictedVelocity.y, (float) predictedVelocity.z,
                    predictedOnGround,
                    predictedPlayerFlying
            );
        }
        return new InputState(
                capturedForward,
                capturedLeft,
                capturedJump,
                capturedShift,
                capturedSprint,
                controllerYaw,
                controllerPitch,
                controllerHotbarSlot,
                capturedAttack,
                capturedUse,
                false,
                hasPrediction,
                predX, predY, predZ,
                (float) predictedVelocity.x, (float) predictedVelocity.y, (float) predictedVelocity.z,
                predictedOnGround,
                predictedPlayerFlying
        );
    }

    private static void sendImmediateControllerInput() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || ClientScreenHooks.currentScreen(mc) != null || !isControlling()) {
            return;
        }
        lastFastInputSendMs = System.currentTimeMillis();
        ModNetworking.sendToServer(new ControllerInputC2SPacket(buildCurrentInputState(true)));
    }

    public static void setControllerHotbarSlot(int slot) {
        int clamped = Mth.clamp(slot, 0, 8);
        if (clamped != controllerHotbarSlot) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getCameraEntity() instanceof RemotePlayer rp && rp.isUsingItem()) {
                rp.stopUsingItem();
            }
            controllerHotbarSlot = clamped;
            itemSwapTicker = 0;
            sendImmediateControllerInput();
        }
    }

    public static void scrollControllerHotbar(double scrollDelta) {
        int prev = controllerHotbarSlot;
        if (scrollDelta > 0) {
            controllerHotbarSlot = (controllerHotbarSlot + 8) % 9;
        } else if (scrollDelta < 0) {
            controllerHotbarSlot = (controllerHotbarSlot + 1) % 9;
        }
        if (controllerHotbarSlot != prev) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getCameraEntity() instanceof RemotePlayer rp && rp.isUsingItem()) {
                rp.stopUsingItem();
            }
            itemSwapTicker = 0;
            sendImmediateControllerInput();
        }
    }

    public static void applyControllerMouseDelta(double dx, double dy) {
        controllerYaw = (controllerYaw + (float) (dx * 0.15D)) % 360.0F;
        controllerPitch = Mth.clamp(controllerPitch + (float) (dy * 0.15D), -90.0F, 90.0F);

        long now = System.currentTimeMillis();
        if (now - lastFastInputSendMs >= 33L) {
            sendImmediateControllerInput();
        }
    }

    public static void reset() {
        Minecraft mc = Minecraft.getInstance();
        clearLocalBlockBreakOverlay(mc, false);
        Entity cam = mc.getCameraEntity();
        if (cam instanceof RemotePlayer remotePlayer) {
            remotePlayer.stopUsingItem();
            remotePlayer.noPhysics = true;
            remotePlayer.getAbilities().flying = false;
        }
        if (mc.player != null && cam != mc.player) {
            mc.setCameraEntity(mc.player);
        }

        role = SyncControlStatePacket.Role.NONE;
        partnerUuid = null;
        partnerName = "";
        partnerEntityId = -1;
        capturedForward = 0f;
        capturedLeft = 0f;
        capturedJump = false;
        capturedShift = false;
        capturedSprint = false;
        capturedAttack = false;
        capturedUse = false;
        prevControllerUseHeld = false;
        localRightClickDelay = 0;
        itemSwapTicker = 20;
        clientActionSeq = 0;
        lastAckedServerSeq = 0;
        PENDING_PREDICTED_BLOCKS.clear();
        RECENT_PREDICTED_SOUNDS.clear();
        RECENT_PREDICTED_BREAKS.clear();
        LOCAL_ITEM_COOLDOWNS.clear();
        hasReceivedInitialTelemetry = false;
        lastTeleportSeq = 0;
        localDestroyDelay = 0;
        predictionInitialized = false;
        hasPrediction = false;
        predictedVelocity = Vec3.ZERO;
        predictedOnGround = true;
        predictedPlayerFlying = false;
        prevPredictedJump = false;
        jumpTriggerTicks = 0;
        noJumpDelayTicks = 0;
        Arrays.fill(targetHotbar, ItemStack.EMPTY);
        targetOffhand = ItemStack.EMPTY;
        targetAbsorption = 0f;
        targetArmor = 0;
        targetAirSupply = 300;
        targetMaxAirSupply = 300;
        targetFoodLevel = 20;
        targetCreative = false;
        targetFlying = false;
        targetMayfly = false;
        incomingTargetInput = InputState.EMPTY;
    }

    private static void attachCameraToTarget(Minecraft mc) {
        if (mc.level == null) {
            return;
        }
        Entity targetEntity = partnerEntityId >= 0 ? mc.level.getEntity(partnerEntityId) : null;
        if (targetEntity == null && partnerUuid != null) {
            targetEntity = mc.level.getPlayerByUUID(partnerUuid);
        }
        if (targetEntity != null && mc.getCameraEntity() != targetEntity) {
            predictionInitialized = false;
            hasPrediction = false;
            mc.setCameraEntity(targetEntity);
        }
    }

    private static void onClientTickPre(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (isControlling()) {
            itemSwapTicker++;
            tickLocalItemCooldowns();
            if (localRightClickDelay > 0) {
                localRightClickDelay--;
            }
        } else if (isControlled()) {
            applyTargetTick(mc.player, incomingTargetInput);
        }
    }

    private static void onClientTickPost(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            if (role != SyncControlStatePacket.Role.NONE) {
                reset();
            }
            return;
        }

        if (!isControlling() && !isControlled()) {
            while (ModKeybinds.OPEN_CONFIG_KEY.consumeClick()) {
                if (ClientScreenHooks.currentScreen(mc) == null) {
                    ClientScreenHooks.openConfigScreen(null);
                }
            }
            return;
        }

        if (isControlling()) {
            while (ModKeybinds.DISCONNECT_KEY.consumeClick()) {
                ModNetworking.sendToServer(new DisconnectControlPacket());
                return;
            }

            if (mc.getCameraEntity() == null || mc.getCameraEntity() == mc.player || mc.getCameraEntity().isRemoved()) {
                attachCameraToTarget(mc);
            }

            boolean noScreenOpen = ClientScreenHooks.currentScreen(mc) == null;

            if (!isControllingMob()) {
                if (noScreenOpen && capturedUse) {
                    if (localRightClickDelay == 0
                            && mc.getCameraEntity() instanceof RemotePlayer rp
                            && !rp.isUsingItem()) {
                        performControllerRightClick(mc);
                    }
                } else if (prevControllerUseHeld) {
                    localRightClickDelay = 0;
                    if (mc.getCameraEntity() instanceof RemotePlayer rp && rp.isUsingItem()) {
                        rp.releaseUsingItem();
                    }
                    sendDirectWorldAction(
                            DirectWorldActionC2SPacket.ActionType.RELEASE_USE_ITEM,
                            InteractionHand.MAIN_HAND,
                            null,
                            Direction.UP,
                            null,
                            -1
                    );
                }
                prevControllerUseHeld = noScreenOpen && capturedUse;
            }

            tickLocalMiningPrediction(mc);
            expireStalePredictedBlocks(mc);

            InputState packetState = buildCurrentInputState(noScreenOpen);

            boolean movingNow = hasPrediction && (Math.abs(capturedForward) > 0.001F
                    || Math.abs(capturedLeft) > 0.001F
                    || capturedJump
                    || capturedShift
                    || predictedPlayerFlying
                    || predictedVelocity.horizontalDistanceSqr() > 1.0E-4D
                    || !predictedOnGround);
            long now = System.currentTimeMillis();
            if (movingNow || !noScreenOpen || (now - lastFastInputSendMs >= 45L)) {
                lastFastInputSendMs = now;
                ModNetworking.sendToServer(new ControllerInputC2SPacket(packetState));
            }
        }
    }

    private static void applyTargetTick(LocalPlayer player, InputState input) {
        player.setYRot(input.yRot());
        player.setXRot(Mth.clamp(input.xRot(), -90.0F, 90.0F));
        player.yRotO = input.yRot();
        player.xRotO = player.getXRot();
        player.setYHeadRot(input.yRot());

        if (player.getAbilities().mayfly && input.hasPrediction()) {
            player.getAbilities().flying = input.predFlying();
        }
        player.setSprinting(input.sprint() && input.forwardImpulse() > 0f);
        int slot = Mth.clamp(input.selectedHotbarSlot(), 0, 8);
        //? if >=1.21.5 {
        player.getInventory().setSelectedSlot(slot);
        //?} else {
        /*player.getInventory().selected = slot;
        *///?}
    }
}
