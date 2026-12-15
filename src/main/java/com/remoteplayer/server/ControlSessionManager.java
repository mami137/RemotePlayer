package com.remoteplayer.server;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.util.PlayerMessages;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
//? if >=1.20.2 {
import com.remoteplayer.mixin.ChunkMapAccessor;
//?}
import com.remoteplayer.network.InputState;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.DirectWorldActionC2SPacket;
import com.remoteplayer.network.packet.RemoteActionC2SPacket;
import com.remoteplayer.network.packet.SyncControlStatePacket;
import com.remoteplayer.network.packet.TargetHotbarSyncS2CPacket;
import com.remoteplayer.network.packet.TargetInputS2CPacket;
import com.remoteplayer.network.packet.TargetTelemetryPacket;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.ChatFormatting;
//? if <1.20.5 {
/*import net.minecraft.SharedConstants;
*///?}
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.remoteplayer.util.EntityCompat;
import com.remoteplayer.util.ParticleCompat;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
//? if >=1.21.11 {
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
//?} else {
/*import net.minecraft.world.entity.boss.EnderDragonPart;
*///?}
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Authoritative server-side manager for active remote control sessions (Players and Mobs),
 * 1-hop direct world/item action execution, Target-bound container menus, flight sync, and shields.
 */
public final class ControlSessionManager {
    private static final Map<UUID, ControlSession> BY_CONTROLLER = new ConcurrentHashMap<>();
    private static final Map<UUID, ControlSession> BY_TARGET = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<TabletTier, Long>> COOLDOWNS = new ConcurrentHashMap<>();

    private ControlSessionManager() {
    }

    public static void registerEvents() {
        TickEvent.SERVER_POST.register(ControlSessionManager::onServerTick);

        PlayerEvent.PLAYER_QUIT.register(player ->
                stopSessionFor(player.getUUID(), player.level().getServer(), "message.remoteplayer.partner_disconnected")
        );

        PlayerEvent.CHANGE_DIMENSION.register((player, oldLevel, newLevel) ->
                stopSessionFor(player.getUUID(), player.level().getServer(), "message.remoteplayer.dimension_changed")
        );

        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player && hasActiveShield(player.getUUID())) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (entity != null && entity.level().getServer() != null) {
                boolean isPlayer = entity instanceof ServerPlayer;
                String reason = isPlayer
                        ? "message.remoteplayer.partner_died"
                        : "message.remoteplayer.mob_died";
                stopSessionFor(entity.getUUID(), entity.level().getServer(), reason);

                if (!isPlayer) {
                    removeDeadMobFromAllTablets(entity.level().getServer(), entity.getUUID());
                }
            }
            return EventResult.pass();
        });

        InteractionEvent.INTERACT_ENTITY.register((player, entity, hand) -> {
            if (!player.isShiftKeyDown()) {
                return EventResult.pass();
            }
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof ControlTabletItem tabletItem)) {
                return EventResult.pass();
            }
            if (entity instanceof EnderDragonPart part && part.parentMob != null) {
                if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
                    tabletItem.linkLivingEntity(serverPlayer, hand, part.parentMob);
                }
                return EventResult.interruptTrue();
            }
            return EventResult.pass();
        });

        //? if >=26.2 {
        /*BlockEvent.BREAK.register((level, pos, state, player) -> {
            if (level instanceof ServerLevel serverLevel && isBlockProtectedByShield(serverLevel, pos)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
        *///?} else {
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level instanceof ServerLevel serverLevel && isBlockProtectedByShield(serverLevel, pos)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
        //?}

        BlockEvent.PLACE.register((level, pos, state, placer) -> {
            if (level instanceof ServerLevel serverLevel && isBlockProtectedByShield(serverLevel, pos)) {
                return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });

        LifecycleEvent.SERVER_STOPPING.register(server -> {
            BY_CONTROLLER.clear();
            BY_TARGET.clear();
            COOLDOWNS.clear();
        });
    }

    private static boolean checkCooldownBlocked(ServerPlayer controller, TabletTier tier, ModConfig.TierSettings settings) {
        if (!settings.hasCooldown()) {
            return false;
        }
        Map<TabletTier, Long> map = COOLDOWNS.get(controller.getUUID());
        if (map == null) {
            return false;
        }
        Long until = map.get(tier);
        if (until == null) {
            return false;
        }
        long remainingMs = until - System.currentTimeMillis();
        if (remainingMs <= 0) {
            map.remove(tier);
            return false;
        }
        long totalSec = (remainingMs + 999L) / 1000L;
        long mins = totalSec / 60L;
        long secs = totalSec % 60L;
        String formatted = mins > 0 ? (mins + "m " + secs + "s") : (secs + "s");
        PlayerMessages.sendOverlay(
                controller,
                Component.translatable("message.remoteplayer.on_cooldown", formatted).withStyle(ChatFormatting.RED)
        );
        return true;
    }

    private static void applyCooldown(ServerPlayer controller, TabletTier tier, ModConfig.TierSettings settings, ItemStack tabletStack) {
        if (!settings.hasCooldown()) {
            return;
        }
        long until = System.currentTimeMillis() + (settings.cooldownSeconds * 1000L);
        COOLDOWNS.computeIfAbsent(controller.getUUID(), k -> new ConcurrentHashMap<>()).put(tier, until);

        if (!tabletStack.isEmpty()) {
            //? if >=1.21.2 {
            controller.getCooldowns().addCooldown(tabletStack, settings.cooldownTicks());
            //?} else {
            /*controller.getCooldowns().addCooldown(tabletStack.getItem(), settings.cooldownTicks());
            *///?}
        }
    }

    public static void startSession(ServerPlayer controller, ServerPlayer target, TabletTier tier, ItemStack tabletStack) {
        if (controller.getUUID().equals(target.getUUID())) {
            return;
        }
        if (!ModConfigManager.get().general.allowControllingPlayers) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.player_control_disabled").withStyle(ChatFormatting.RED)
            );
            return;
        }
        ModConfig.TierSettings resolvedSettings = TabletDataStorage.resolveSettings(tabletStack, tier).copy();
        if (checkCooldownBlocked(controller, tier, resolvedSettings)) {
            return;
        }
        if (!controller.isAlive() || !target.isAlive()) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.target_unavailable").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (!controller.level().dimension().equals(target.level().dimension())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.different_dimension").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (BY_TARGET.containsKey(target.getUUID())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.target_already_controlled").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (BY_TARGET.containsKey(controller.getUUID())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.cannot_control_while_controlled").withStyle(ChatFormatting.RED)
            );
            return;
        }

        if (BY_CONTROLLER.containsKey(controller.getUUID())) {
            stopSessionFor(controller.getUUID(), controller.level().getServer(), "message.remoteplayer.disconnected");
        }

        ChunkPos targetChunk = target.chunkPosition();
        ControlSession session = new ControlSession(
                controller.getUUID(),
                target.getUUID(),
                target.level().dimension(),
                targetChunk,
                false,
                false,
                false,
                tier,
                resolvedSettings,
                tabletStack.copy(),
                controller.position(),
                target.position()
        );

        BY_CONTROLLER.put(controller.getUUID(), session);
        BY_TARGET.put(target.getUUID(), session);

        syncChunksAroundEntity(controller, target);

        int targetHotbarSlot = getSelectedHotbarSlot(target);

        ModNetworking.sendToPlayer(controller, new SyncControlStatePacket(
                SyncControlStatePacket.Role.CONTROLLER,
                target.getUUID(),
                target.getScoreboardName(),
                target.getId(),
                target.getYRot(),
                target.getXRot(),
                targetHotbarSlot
        ));

        ModNetworking.sendToPlayer(target, new SyncControlStatePacket(
                SyncControlStatePacket.Role.TARGET,
                controller.getUUID(),
                controller.getScoreboardName(),
                controller.getId(),
                target.getYRot(),
                target.getXRot(),
                targetHotbarSlot
        ));

        sendTelemetry(controller, target, target.getFoodData().getFoodLevel(), session.teleportSeq);
        forceSendHotbarSync(controller, target, session);

        RemotePlayerMod.LOGGER.info("Started player remote control session: {} -> {}",
                controller.getScoreboardName(), target.getScoreboardName());
    }

    public static void startMobSession(ServerPlayer controller, LivingEntity targetMob, TabletTier tier, ItemStack tabletStack) {
        if (!ModConfigManager.get().general.allowControllingMobs) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.mob_control_disabled").withStyle(ChatFormatting.RED)
            );
            return;
        }
        ModConfig.TierSettings resolvedSettings = TabletDataStorage.resolveSettings(tabletStack, tier).copy();
        if (checkCooldownBlocked(controller, tier, resolvedSettings)) {
            return;
        }
        if (!controller.isAlive() || !targetMob.isAlive() || targetMob.isRemoved()) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.target_unavailable").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (!controller.level().dimension().equals(targetMob.level().dimension())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.different_dimension").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (BY_TARGET.containsKey(targetMob.getUUID())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.target_already_controlled").withStyle(ChatFormatting.RED)
            );
            return;
        }
        if (BY_TARGET.containsKey(controller.getUUID())) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.cannot_control_while_controlled").withStyle(ChatFormatting.RED)
            );
            return;
        }

        if (BY_CONTROLLER.containsKey(controller.getUUID())) {
            stopSessionFor(controller.getUUID(), controller.level().getServer(), "message.remoteplayer.disconnected");
        }

        ChunkPos targetChunk = targetMob.chunkPosition();
        boolean originalNoGravity = targetMob.isNoGravity();
        boolean flyingMob = isFlyingMob(targetMob);
        if (flyingMob) {
            targetMob.setNoGravity(true);
        }
        if (targetMob instanceof WitherBoss wither) {
            wither.setAlternativeTarget(0, 0);
            wither.setAlternativeTarget(1, 0);
            wither.setAlternativeTarget(2, 0);
        }

        ControlSession session = new ControlSession(
                controller.getUUID(),
                targetMob.getUUID(),
                targetMob.level().dimension(),
                targetChunk,
                true,
                originalNoGravity,
                flyingMob,
                tier,
                resolvedSettings,
                tabletStack.copy(),
                controller.position(),
                targetMob.position()
        );

        BY_CONTROLLER.put(controller.getUUID(), session);
        BY_TARGET.put(targetMob.getUUID(), session);

        syncChunksAroundEntity(controller, targetMob);

        ModNetworking.sendToPlayer(controller, new SyncControlStatePacket(
                SyncControlStatePacket.Role.CONTROLLER,
                targetMob.getUUID(),
                targetMob.getDisplayName().getString(),
                targetMob.getId(),
                targetMob.getYRot(),
                targetMob.getXRot(),
                0
        ));

        sendTelemetry(controller, targetMob, -1, session.teleportSeq);

        RemotePlayerMod.LOGGER.info("Started mob remote control session: {} -> {}",
                controller.getScoreboardName(), targetMob.getDisplayName().getString());
    }

    public static boolean hasAnyActiveSessions() {
        return !BY_CONTROLLER.isEmpty();
    }

    public static ServerPlayer getControllerOfTarget(ServerPlayer target) {
        ControlSession session = BY_TARGET.get(target.getUUID());
        if (session == null || target.level().getServer() == null) {
            return null;
        }
        return target.level().getServer().getPlayerList().getPlayer(session.controllerId);
    }

    public static boolean isMobControlled(UUID entityId) {
        ControlSession session = BY_TARGET.get(entityId);
        return session != null && session.isMob;
    }

    public static boolean isAnyControlled(UUID entityId) {
        return BY_TARGET.containsKey(entityId);
    }

    public static Entity getControlledEntity(ServerPlayer controller) {
        ControlSession session = BY_CONTROLLER.get(controller.getUUID());
        if (session == null) {
            return null;
        }
        MinecraftServer server = controller.level().getServer();
        if (server == null) {
            return null;
        }
        if (!session.isMob) {
            ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
            if (target != null && target.level().dimension().equals(controller.level().dimension())) {
                return target;
            }
            return null;
        }
        ServerLevel level = server.getLevel(session.dimension);
        if (level == null || !controller.level().dimension().equals(session.dimension)) {
            return null;
        }
        Entity entity = level.getEntity(session.targetId);
        return (entity != null && entity.isAlive() && !entity.isRemoved()) ? entity : null;
    }

    private static boolean isFlyingMob(LivingEntity living) {
        return living instanceof WitherBoss
                || living instanceof Ghast
                || living instanceof Blaze
                || living instanceof Phantom
                || living instanceof EnderDragon
                || living instanceof Vex
                || living instanceof Allay
                || living instanceof Bat
                || EntityCompat.isFlyingAnimal(living)
                || living.isNoGravity();
    }

    public static boolean isControlling(UUID controllerId, UUID targetId) {
        ControlSession session = BY_CONTROLLER.get(controllerId);
        return session != null && session.targetId.equals(targetId);
    }

    /**
     * Synchronizes the ServerPlayer's authoritative server coordinates, flight state, rotation, crouch, and hotbar slot
     * directly from the Controller's validated 0 ms prediction.
     */
    private static void syncServerPlayerState(
            ControlSession session,
            ServerPlayer target,
            boolean hasPos,
            double predX,
            double predY,
            double predZ,
            boolean predOnGround,
            boolean predFlying,
            float yRot,
            float xRot,
            int selectedSlot,
            boolean sneaking
    ) {
        ServerLevel level = (ServerLevel) target.level();
        float clampedPitch = Mth.clamp(xRot, -90.0F, 90.0F);

        // Keep server flight ability locked to Controller's flight toggle so gravity never pulls Target down mid-flight
        if (hasPos && target.getAbilities().mayfly && target.getAbilities().flying != predFlying) {
            target.getAbilities().flying = predFlying;
            target.onUpdateAbilities();
        }

        if (hasPos) {
            Vec3 desired = new Vec3(predX, predY, predZ);
            Vec3 delta = desired.subtract(target.position());
            double distSq = delta.lengthSqr();
            if (distSq > 1.0E-6D && distSq < 100.0D && !isPositionInsideActiveShield(level, desired, target)) {
                if (level.noCollision(target, target.getBoundingBox().move(delta))) {
                    target.setPos(predX, predY, predZ);
                } else {
                    target.move(MoverType.SELF, delta);
                }
                target.connection.resetPosition();
            }
            target.setOnGround(predOnGround);
            if (predOnGround || target.getAbilities().flying) {
                target.resetFallDistance();
            }
            session.lastControlledServerPos = target.position();
            level.getChunkSource().move(target);
            ServerPlayer controllerPlayer = level.getServer().getPlayerList().getPlayer(session.controllerId);
            if (controllerPlayer != null && controllerPlayer.level() == level) {
                level.getChunkSource().move(controllerPlayer);
            }
        }

        target.setYRot(yRot);
        target.setXRot(clampedPitch);
        target.setYHeadRot(yRot);
        target.yBodyRot = yRot;
        target.setShiftKeyDown(sneaking);
        boolean shouldCrouch = sneaking && !target.getAbilities().flying && !target.isSwimming() && !target.isPassenger();
        if (shouldCrouch) {
            target.setPose(Pose.CROUCHING);
        } else if (target.getPose() == Pose.CROUCHING) {
            target.setPose(Pose.STANDING);
        }

        int clampedSlot = Mth.clamp(selectedSlot, 0, 8);
        if (getSelectedHotbarSlot(target) != clampedSlot) {
            setSelectedHotbarSlot(target, clampedSlot);
        }
    }

    /**
     * Opens any world container (Crafting Table, Chest, Furnace, Anvil, Enchanting Table, Ender Chest, etc.)
     * on the Controller's screen while binding 100% of its player-inventory slots, XP, and validity to the Target.
     */
    private static void openTargetBoundBlockMenu(
            ServerPlayer controller,
            ServerPlayer target,
            ServerLevel level,
            BlockPos hitPos
    ) {
        BlockState clickedState = level.getBlockState(hitPos);
        if (clickedState.getBlock() instanceof EnderChestBlock) {
            controller.openMenu(new SimpleMenuProvider(
                    (syncId, ignoredControllerInv, viewer) ->
                            ChestMenu.threeRows(syncId, target.getInventory(), target.getEnderChestInventory()),
                    Component.translatable("container.enderchest")
            ));
            return;
        }

        MenuProvider provider = clickedState.getMenuProvider(level, hitPos);
        if (provider == null && level.getBlockEntity(hitPos) instanceof MenuProvider beProvider) {
            provider = beProvider;
        }
        if (provider != null) {
            final MenuProvider finalProvider = provider;
            controller.openMenu(new SimpleMenuProvider(
                    (syncId, ignoredControllerInv, viewer) ->
                            finalProvider.createMenu(syncId, target.getInventory(), target),
                    finalProvider.getDisplayName()
            ));
        }
    }

    public static void handleControlledChat(ServerPlayer controller, String rawMessage) {
        ControlSession session = BY_CONTROLLER.get(controller.getUUID());
        if (session == null) {
            return;
        }
        MinecraftServer server = controller.level().getServer();
        if (server == null) {
            return;
        }
        //? if >=1.20.5 {
        String cleaned = StringUtil.filterText(rawMessage == null ? "" : rawMessage.trim());
        //?} else {
        /*String cleaned = SharedConstants.filterText(rawMessage == null ? "" : rawMessage.trim());
        *///?}
        if (cleaned.isEmpty()) {
            return;
        }

        // Execute slash commands (/msg, /me, /say, /tp, /gamemode, /give, /kill, etc.) as the controlled Target!
        if (cleaned.startsWith("/")) {
            String rawCmd = cleaned.substring(1);
            if (!ModConfigManager.get().general.forwardChatAsTarget) {
                try {
                    server.getCommands().getDispatcher().execute(rawCmd, controller.createCommandSourceStack());
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    controller.sendSystemMessage(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
                }
                return;
            }

            CommandSource feedbackToController = new CommandSource() {
                @Override
                public void sendSystemMessage(Component component) {
                    controller.sendSystemMessage(component);
                }

                @Override
                public boolean acceptsSuccess() {
                    return true;
                }

                @Override
                public boolean acceptsFailure() {
                    return true;
                }

                @Override
                public boolean shouldInformAdmins() {
                    return true;
                }
            };

            CommandSourceStack controllerStack = controller.createCommandSourceStack();
            if (session.isMob) {
                ServerLevel level = server.getLevel(session.dimension);
                if (level != null) {
                    Entity mob = level.getEntity(session.targetId);
                    if (mob != null && mob.isAlive()) {
                        CommandSourceStack mobStack = controllerStack
                                .withLevel(level)
                                .withPosition(mob.position())
                                .withRotation(mob.getRotationVector())
                                .withEntity(mob)
                                .withSource(feedbackToController);
                        try {
                            server.getCommands().getDispatcher().execute(rawCmd, mobStack);
                        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                            controller.sendSystemMessage(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
                        }
                        if (mob instanceof LivingEntity livingMob && livingMob.isAlive()) {
                            detectExternalServerTeleport(session, livingMob);
                            sendTelemetry(controller, livingMob, -1, session.teleportSeq);
                        }
                    }
                }
            } else {
                ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
                if (target != null && target.isAlive() && target.level() instanceof ServerLevel targetLevel) {
                    CommandSourceStack targetStack = controllerStack
                            .withLevel(targetLevel)
                            .withPosition(target.position())
                            .withRotation(target.getRotationVector())
                            .withEntity(target)
                            .withSource(feedbackToController);
                    try {
                        server.getCommands().getDispatcher().execute(rawCmd, targetStack);
                    } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                        controller.sendSystemMessage(Component.literal(e.getMessage()).withStyle(ChatFormatting.RED));
                    }
                    if (target.isAlive() && BY_CONTROLLER.containsKey(controller.getUUID())) {
                        detectExternalServerTeleport(session, target);
                        target.inventoryMenu.broadcastChanges();
                        forceSendHotbarSync(controller, target, session);
                        sendTelemetry(controller, target, target.getFoodData().getFoodLevel(), session.teleportSeq);
                    }
                }
            }
            return;
        }

        String sanitized = StringUtil.trimChatMessage(cleaned);
        if (sanitized.isEmpty()) {
            return;
        }

        Component speakerName = null;
        if (!ModConfigManager.get().general.forwardChatAsTarget) {
            speakerName = controller.getDisplayName();
        } else if (session.isMob) {
            ServerLevel level = server.getLevel(session.dimension);
            if (level != null) {
                Entity mob = level.getEntity(session.targetId);
                if (mob != null && mob.isAlive()) {
                    speakerName = mob.getDisplayName();
                }
            }
        } else {
            ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
            if (target != null && target.isAlive()) {
                speakerName = target.getDisplayName();
            }
        }

        if (speakerName != null) {
            Component chatLine = Component.translatable("chat.type.text", speakerName, Component.literal(sanitized));
            server.getPlayerList().broadcastSystemMessage(chatLine, false);
        }
    }

    public static void handleDirectWorldAction(ServerPlayer controller, DirectWorldActionC2SPacket packet) {
        ControlSession session = BY_CONTROLLER.get(controller.getUUID());
        if (session == null || session.isMob) {
            return;
        }
        session.lastAckedActionSeq = Math.max(session.lastAckedActionSeq, packet.actionSeq());
        MinecraftServer server = controller.level().getServer();
        if (server == null) {
            return;
        }
        ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
        if (target == null || !target.isAlive() || !(target.level() instanceof ServerLevel level)) {
            stopSessionFor(controller.getUUID(), server, "message.remoteplayer.partner_disconnected");
            return;
        }

        syncServerPlayerState(
                session,
                target,
                packet.hasPos(),
                packet.predX(),
                packet.predY(),
                packet.predZ(),
                packet.predOnGround(),
                packet.predFlying(),
                packet.yRot(),
                packet.xRot(),
                packet.hotbarSlot(),
                packet.sneaking()
        );

        switch (packet.actionType()) {
            case START_BREAK_BLOCK -> {
                BlockPos pos = packet.blockPos();
                if (pos == null || target.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 36.0D) {
                    return;
                }
                if (session.miningPos != null && !session.miningPos.equals(pos)) {
                    level.destroyBlockProgress(target.getId(), session.miningPos, -1);
                }
                EntityCompat.swing(target, InteractionHand.MAIN_HAND, true);
                BlockState state = level.getBlockState(pos);
                if (!state.isAir()) {
                    state.attack(level, pos, target);
                    float instProgress = state.getDestroyProgress(target, level, pos);
                    if (target.isCreative() || instProgress >= 1.0F) {
                        executeAuthoritativeBreak(controller, target, level, session, pos);
                    } else {
                        session.miningPos = pos.immutable();
                        level.destroyBlockProgress(target.getId(), pos, 0);
                    }
                }
            }
            case ABORT_BREAK_BLOCK -> {
                if (packet.blockPos() != null) {
                    level.destroyBlockProgress(target.getId(), packet.blockPos(), -1);
                }
                if (session.miningPos != null) {
                    level.destroyBlockProgress(target.getId(), session.miningPos, -1);
                    session.miningPos = null;
                }
            }
            case CREATIVE_BREAK_BLOCK, FINISH_BREAK_BLOCK -> {
                BlockPos pos = packet.blockPos();
                if (pos == null || target.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 36.0D) {
                    if (pos != null) {
                        controller.connection.send(new ClientboundBlockUpdatePacket(level, pos));
                    }
                    forceSendHotbarSync(controller, target, session);
                    return;
                }
                executeAuthoritativeBreak(controller, target, level, session, pos);
            }
            case USE_ON_BLOCK -> {
                BlockHitResult hit = packet.blockHitResult();
                if (hit == null) {
                    return;
                }
                BlockPos hitPos = hit.getBlockPos();
                if (target.getEyePosition().distanceToSqr(Vec3.atCenterOf(hitPos)) > 49.0D) {
                    controller.connection.send(new ClientboundBlockUpdatePacket(level, hitPos));
                    controller.connection.send(new ClientboundBlockUpdatePacket(level, hitPos.relative(hit.getDirection())));
                    forceSendHotbarSync(controller, target, session);
                    return;
                }

                InteractionHand[] handOrder = packet.hand() == InteractionHand.OFF_HAND
                        ? new InteractionHand[]{InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND}
                        : new InteractionHand[]{InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND};

                boolean handled = false;
                for (InteractionHand h : handOrder) {
                    ItemStack stack = target.getItemInHand(h);
                    InteractionResult res = target.gameMode.useItemOn(target, level, stack, h, hit);
                    if (res.consumesAction()) {
                        EntityCompat.swing(target, h, true);
                        handled = true;
                        break;
                    }
                }

                // Redirect any opened container menu (Crafting Table, Chest, Furnace, Anvil, etc.)
                // onto Controller's screen while keeping Target's inventory bound!
                if (target.containerMenu != target.inventoryMenu) {
                    target.closeContainer();
                    openTargetBoundBlockMenu(controller, target, level, hitPos);
                }

                // Vanilla fallthrough: if looking at a block while holding food / bow / ender pearl, use item in hand
                if (!handled) {
                    for (InteractionHand h : handOrder) {
                        ItemStack stack = target.getItemInHand(h);
                        if (!stack.isEmpty()) {
                            InteractionResult itemRes = target.gameMode.useItem(target, level, stack, h);
                            if (itemRes.consumesAction()) {
                                EntityCompat.swing(target, h, true);
                                break;
                            }
                        }
                    }
                }

                controller.connection.send(new ClientboundBlockUpdatePacket(level, hitPos));
                controller.connection.send(new ClientboundBlockUpdatePacket(level, hitPos.relative(hit.getDirection())));
                target.inventoryMenu.broadcastChanges();
                forceSendHotbarSync(controller, target, session);
            }
            case USE_ITEM -> {
                for (InteractionHand h : new InteractionHand[]{InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND}) {
                    ItemStack stack = target.getItemInHand(h);
                    if (!stack.isEmpty()) {
                        InteractionResult res = target.gameMode.useItem(target, level, stack, h);
                        if (res.consumesAction()) {
                            EntityCompat.swing(target, h, true);
                            break;
                        }
                    }
                }
                target.inventoryMenu.broadcastChanges();
                forceSendHotbarSync(controller, target, session);
            }
            case RELEASE_USE_ITEM -> {
                if (target.isUsingItem()) {
                    target.releaseUsingItem();
                    target.inventoryMenu.broadcastChanges();
                    forceSendHotbarSync(controller, target, session);
                }
            }
            case ATTACK_ENTITY -> {
                Entity victim = level.getEntity(packet.targetEntityId());
                EntityCompat.swing(target, InteractionHand.MAIN_HAND, true);
                if (victim != null && victim.isAlive() && victim != target && target.distanceToSqr(victim) <= 36.0D) {
                    target.attack(victim);
                    target.inventoryMenu.broadcastChanges();
                    forceSendHotbarSync(controller, target, session);
                }
            }
            case INTERACT_ENTITY -> {
                Entity entity = level.getEntity(packet.targetEntityId());
                if (entity != null && entity.isAlive() && entity != target && target.distanceToSqr(entity) <= 36.0D) {
                    //? if >=26.1 {
                    /*InteractionResult res = target.interactOn(entity, packet.hand(), Vec3.ZERO);
                    *///?} else {
                    InteractionResult res = target.interactOn(entity, packet.hand());
                    //?}
                    if (target.containerMenu != target.inventoryMenu) {
                        target.closeContainer();
                        if (entity instanceof MenuProvider entityProvider) {
                            controller.openMenu(new SimpleMenuProvider(
                                    (syncId, ignoredControllerInv, viewer) ->
                                            entityProvider.createMenu(syncId, target.getInventory(), target),
                                    entityProvider.getDisplayName()
                            ));
                        }
                    }
                    if (res.consumesAction()) {
                        EntityCompat.swing(target, packet.hand(), true);
                    }
                    target.inventoryMenu.broadcastChanges();
                    forceSendHotbarSync(controller, target, session);
                }
            }
            case PICK_BLOCK -> {
                handleServerPickBlock(controller, target, level, session, packet.blockPos(), packet.targetEntityId());
            }
        }
    }

    private static void executeAuthoritativeBreak(
            ServerPlayer controller,
            ServerPlayer target,
            ServerLevel level,
            ControlSession session,
            BlockPos pos
    ) {
        level.destroyBlockProgress(target.getId(), pos, -1);
        session.miningPos = null;
        if (!level.getBlockState(pos).isAir()) {
            target.gameMode.destroyBlock(pos);
        }
        controller.connection.send(new ClientboundBlockUpdatePacket(level, pos));
        target.inventoryMenu.broadcastChanges();
        forceSendHotbarSync(controller, target, session);
    }

    private static void handleServerPickBlock(
            ServerPlayer controller,
            ServerPlayer target,
            ServerLevel level,
            ControlSession session,
            BlockPos blockPos,
            int entityId
    ) {
        ItemStack picked = ItemStack.EMPTY;
        if (entityId >= 0) {
            Entity entity = level.getEntity(entityId);
            if (entity != null) {
                ItemStack res = entity.getPickResult();
                if (res != null) {
                    picked = res.copy();
                }
            }
        } else if (blockPos != null && level.isLoaded(blockPos)) {
            BlockState state = level.getBlockState(blockPos);
            if (!state.isAir()) {
                picked = new ItemStack(state.getBlock().asItem());
            }
        }
        if (picked == null || picked.isEmpty()) {
            return;
        }

        var inv = target.getInventory();
        int matchingSlot = inv.findSlotMatchingItem(picked);
        if (matchingSlot >= 0 && matchingSlot < 9) {
            setSelectedHotbarSlot(target, matchingSlot);
        } else if (matchingSlot >= 9) {
            int currentHotbar = getSelectedHotbarSlot(target);
            ItemStack inHotbar = inv.getItem(currentHotbar);
            inv.setItem(currentHotbar, inv.getItem(matchingSlot));
            inv.setItem(matchingSlot, inHotbar);
        } else if (target.isCreative()) {
            int currentHotbar = getSelectedHotbarSlot(target);
            inv.setItem(currentHotbar, picked);
        }

        target.inventoryMenu.broadcastChanges();
        forceSendHotbarSync(controller, target, session);
    }

    public static void handleRemoteAction(ServerPlayer controller, RemoteActionC2SPacket.Action action, int actionSeq) {
        ControlSession session = BY_CONTROLLER.get(controller.getUUID());
        if (session == null || session.isMob) {
            return;
        }
        session.lastAckedActionSeq = Math.max(session.lastAckedActionSeq, actionSeq);
        MinecraftServer server = controller.level().getServer();
        if (server == null) {
            return;
        }
        ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
        if (target == null || !target.isAlive()) {
            stopSessionFor(controller.getUUID(), server, "message.remoteplayer.partner_disconnected");
            return;
        }

        switch (action) {
            case OPEN_INVENTORY -> {
                TargetInventoryContainer container = new TargetInventoryContainer(target);
                boolean canTransfer = session.resolvedSettings.allowSelfInventoryTransfer;
                controller.openMenu(new SimpleMenuProvider(
                        (containerId, playerInventory, viewer) ->
                                new TargetInventoryMenu(containerId, playerInventory, container, target, canTransfer),
                        Component.translatable("screen.remoteplayer.target_inventory", target.getScoreboardName())
                ));
            }
            case DROP_ONE, DROP_STACK -> {
                if (!target.getMainHandItem().isEmpty()) {
                    //? if >=26.1 {
                    /*target.drop(action == RemoteActionC2SPacket.Action.DROP_STACK);
                    *///?} else {
                    int selSlot = getSelectedHotbarSlot(target);
                    ItemStack removed = target.getInventory().removeItem(
                            selSlot,
                            action == RemoteActionC2SPacket.Action.DROP_STACK ? 64 : 1
                    );
                    if (!removed.isEmpty()) {
                        target.drop(removed, false, true);
                    }
                    //?}
                    EntityCompat.swing(target, InteractionHand.MAIN_HAND, true);
                    target.inventoryMenu.sendAllDataToRemote();
                    target.inventoryMenu.broadcastChanges();
                    forceSendHotbarSync(controller, target, session);
                }
            }
            case SWAP_OFFHAND -> {
                ItemStack main = target.getItemInHand(InteractionHand.MAIN_HAND);
                ItemStack off = target.getItemInHand(InteractionHand.OFF_HAND);
                target.setItemInHand(InteractionHand.MAIN_HAND, off);
                target.setItemInHand(InteractionHand.OFF_HAND, main);
                target.stopUsingItem();
                target.inventoryMenu.sendAllDataToRemote();
                target.inventoryMenu.broadcastChanges();
                forceSendHotbarSync(controller, target, session);
            }
        }
    }

    public static void relayInput(ServerPlayer controller, InputState input) {
        ControlSession session = BY_CONTROLLER.get(controller.getUUID());
        if (session == null) {
            return;
        }
        MinecraftServer server = controller.level().getServer();
        if (server == null) {
            return;
        }

        if (session.isMob) {
            session.latestInput = input;
            ServerLevel level = server.getLevel(session.dimension);
            if (level != null) {
                Entity entity = level.getEntity(session.targetId);
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    float yaw = input.yRot();
                    float pitch = Mth.clamp(input.xRot(), -90.0F, 90.0F);
                    living.setYRot(yaw);
                    living.setXRot(pitch);
                    living.setYHeadRot(yaw);
                    living.yBodyRot = yaw;

                    if (input.attackHeld() && session.attackCooldown == 0) {
                        EntityCompat.swing(living, InteractionHand.MAIN_HAND);
                        performMobMeleeAttack(level, living);
                        session.attackCooldown = 8;
                    }
                    if (input.useHeld() && session.abilityCooldown == 0 && ModConfigManager.get().general.allowMobSpecialAbilities) {
                        session.abilityCooldown = MobAbilityHandler.triggerAbility(level, living, input.shift());
                    }
                }
            }
            return;
        }

        ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
        if (target == null || !target.isAlive()) {
            stopSessionFor(controller.getUUID(), server, "message.remoteplayer.partner_disconnected");
            return;
        }

        boolean slotChanged = getSelectedHotbarSlot(target) != Mth.clamp(input.selectedHotbarSlot(), 0, 8);
        syncServerPlayerState(
                session,
                target,
                input.hasPrediction(),
                input.predX(),
                input.predY(),
                input.predZ(),
                input.predOnGround(),
                input.predFlying(),
                input.yRot(),
                input.xRot(),
                input.selectedHotbarSlot(),
                input.shift()
        );
        if (slotChanged) {
            forceSendHotbarSync(controller, target, session);
        }

        ModNetworking.sendToPlayer(target, new TargetInputS2CPacket(input));
    }

    public static void stopSessionFor(UUID entityId, MinecraftServer server, String reasonKey) {
        ControlSession session = BY_CONTROLLER.get(entityId);
        if (session == null) {
            session = BY_TARGET.get(entityId);
        }
        if (session == null) {
            return;
        }

        ServerPlayer controller = server != null ? server.getPlayerList().getPlayer(session.controllerId) : null;
        // Close any open Target-bound container BEFORE removing the session so crafting-grid items return to Target!
        if (controller != null && controller.containerMenu != controller.inventoryMenu) {
            controller.closeContainer();
        }

        BY_CONTROLLER.remove(session.controllerId);
        BY_TARGET.remove(session.targetId);

        if (server == null) {
            return;
        }

        if (controller != null) {
            applyCooldown(controller, session.tier, session.resolvedSettings, session.tabletSnapshot);

            if (controller.level() instanceof ServerLevel controllerLevel) {
                controllerLevel.getChunkSource().move(controller);
                //? if >=1.20.2 {
                ((ChunkMapAccessor) (Object) controllerLevel.getChunkSource().chunkMap).remoteplayer$updateChunkTracking(controller);
                //?}
            }
            ModNetworking.sendToPlayer(controller, SyncControlStatePacket.inactive());
            PlayerMessages.sendOverlay(controller, Component.translatable(reasonKey).withStyle(ChatFormatting.YELLOW));
        }

        if (session.isMob) {
            ServerLevel level = server.getLevel(session.dimension);
            if (level != null) {
                Entity mobEntity = level.getEntity(session.targetId);
                if (mobEntity != null) {
                    mobEntity.setNoGravity(session.originalNoGravity);
                }
            }
        } else {
            ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
            if (target != null) {
                if (session.miningPos != null && target.level() instanceof ServerLevel targetLevel) {
                    targetLevel.destroyBlockProgress(target.getId(), session.miningPos, -1);
                }
                if (target.isUsingItem()) {
                    target.releaseUsingItem();
                }
                target.connection.teleport(target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
                ModNetworking.sendToPlayer(target, SyncControlStatePacket.inactive());
                PlayerMessages.sendOverlay(
                        target,
                        Component.translatable("message.remoteplayer.control_released").withStyle(ChatFormatting.GREEN)
                );
            }
        }

        RemotePlayerMod.LOGGER.info("Ended remote control session ({} -> {})", session.controllerId, session.targetId);
    }

    private static void onServerTick(MinecraftServer server) {
        if (BY_CONTROLLER.isEmpty()) {
            return;
        }

        List<ControlSession> snapshot = new ArrayList<>(BY_CONTROLLER.values());
        for (ControlSession session : snapshot) {
            ServerPlayer controller = server.getPlayerList().getPlayer(session.controllerId);
            if (controller == null || !controller.isAlive()) {
                stopSessionFor(session.controllerId, server, "message.remoteplayer.partner_disconnected");
                continue;
            }

            if (session.remainingTicks > 0) {
                session.remainingTicks--;
                if (session.remainingTicks == 0) {
                    stopSessionFor(session.controllerId, server, "message.remoteplayer.time_expired");
                    continue;
                }
                if (session.remainingTicks % 20 == 0) {
                    int secsLeft = session.remainingTicks / 20;
                    PlayerMessages.sendOverlay(
                            controller,
                            Component.translatable("message.remoteplayer.time_remaining", secsLeft)
                                    .withStyle(secsLeft <= 3 ? ChatFormatting.RED : ChatFormatting.AQUA)
                    );
                }
            }

            if (session.shieldRemainingTicks != 0) {
                tickProtectiveShield(controller, session);
                if (session.shieldRemainingTicks > 0) {
                    session.shieldRemainingTicks--;
                }
            }

            if (session.isMob) {
                tickMobSession(server, controller, session);
            } else {
                tickPlayerSession(server, controller, session);
            }
        }
    }

    private static void detectExternalServerTeleport(ControlSession session, LivingEntity entity) {
        if (session.lastControlledServerPos != null) {
            double jumpSq = entity.position().distanceToSqr(session.lastControlledServerPos);
            if (jumpSq > 1.25D) {
                session.teleportSeq++;
                session.lastControlledServerPos = entity.position();
            }
        } else {
            session.lastControlledServerPos = entity.position();
        }
    }

    private static void tickPlayerSession(MinecraftServer server, ServerPlayer controller, ControlSession session) {
        ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
        if (target == null || !target.isAlive()) {
            stopSessionFor(session.controllerId, server, "message.remoteplayer.partner_disconnected");
            return;
        }
        if (!controller.level().dimension().equals(target.level().dimension())) {
            stopSessionFor(session.controllerId, server, "message.remoteplayer.dimension_changed");
            return;
        }

        detectExternalServerTeleport(session, target);
        syncChunksAroundEntity(controller, target);

        ChunkPos currentTargetChunk = target.chunkPosition();
        session.lastSyncedChunk = currentTargetChunk;

        sendTelemetry(controller, target, target.getFoodData().getFoodLevel(), session.teleportSeq);
        sendHotbarSyncIfChanged(controller, target, session);
    }

    private static void tickMobSession(MinecraftServer server, ServerPlayer controller, ControlSession session) {
        ServerLevel level = server.getLevel(session.dimension);
        if (level == null || !controller.level().dimension().equals(session.dimension)) {
            stopSessionFor(session.controllerId, server, "message.remoteplayer.dimension_changed");
            return;
        }

        Entity entity = level.getEntity(session.targetId);
        if (!(entity instanceof LivingEntity targetMob) || !targetMob.isAlive() || targetMob.isRemoved()) {
            stopSessionFor(session.controllerId, server, "message.remoteplayer.mob_died");
            return;
        }

        detectExternalServerTeleport(session, targetMob);
        applyMobInput(level, targetMob, session);

        syncChunksAroundEntity(controller, targetMob);
        session.lastSyncedChunk = targetMob.chunkPosition();

        sendTelemetry(controller, targetMob, -1, session.teleportSeq);
    }

    private static void applyMobInput(ServerLevel level, LivingEntity living, ControlSession session) {
        InputState input = session.latestInput;

        if (living instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        if (living instanceof WitherBoss wither) {
            wither.setAlternativeTarget(0, 0);
            wither.setAlternativeTarget(1, 0);
            wither.setAlternativeTarget(2, 0);
        }

        float yaw = input.yRot();
        float pitch = Mth.clamp(input.xRot(), -90.0F, 90.0F);
        living.setYRot(yaw);
        living.setXRot(pitch);
        living.setYHeadRot(yaw);
        living.yBodyRot = yaw;

        double baseSpeed = living.getAttribute(Attributes.MOVEMENT_SPEED) != null
                ? living.getAttributeValue(Attributes.MOVEMENT_SPEED)
                : 0.25D;

        double speed;
        if (session.isFlyingMob) {
            double flyBase = Mth.clamp(baseSpeed * 0.72D, 0.18D, 0.32D);
            speed = input.sprint() ? flyBase * 1.30D : flyBase;
        } else {
            double walkBase = Mth.clamp(baseSpeed * 0.80D, 0.12D, 0.26D);
            speed = input.sprint() ? Mth.clamp(walkBase * 1.30D, 0.16D, 0.34D) : walkBase;
        }

        float forward = input.forwardImpulse();
        float strafe = input.leftImpulse();

        double yawRad = Math.toRadians(yaw);
        double sin = Math.sin(yawRad);
        double cos = Math.cos(yawRad);

        double moveX = (-sin * forward + cos * strafe);
        double moveZ = (cos * forward + sin * strafe);
        double horizLen = Math.hypot(moveX, moveZ);
        if (horizLen > 1.0E-4D) {
            moveX = (moveX / horizLen) * speed;
            moveZ = (moveZ / horizLen) * speed;
        } else {
            moveX = 0.0D;
            moveZ = 0.0D;
        }

        Vec3 currentVel = living.getDeltaMovement();
        double moveY;
        if (session.isFlyingMob) {
            living.setNoGravity(true);
            living.resetFallDistance();
            double verticalSpeed = speed * 0.65D;
            moveY = (input.jump() ? verticalSpeed : 0.0D) - (input.shift() ? verticalSpeed : 0.0D);
        } else if (living.isInWater()) {
            moveY = input.jump() ? 0.20D : (input.shift() ? -0.18D : currentVel.y * 0.85D);
        } else {
            moveY = currentVel.y;
            if (input.jump() && living.onGround()) {
                moveY = 0.42D;
            }
        }

        if (living instanceof EnderDragon dragon) {
            if (dragon.getPhaseManager().getCurrentPhase().getPhase() != EnderDragonPhase.HOVERING) {
                dragon.getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
            }
            dragon.setDeltaMovement(Vec3.ZERO);
            dragon.setYRot(yaw);
            dragon.setXRot(pitch);
            dragon.setYHeadRot(yaw);
            dragon.yBodyRot = yaw;
            if (input.hasPrediction()) {
                Vec3 delta = new Vec3(input.predX(), input.predY(), input.predZ()).subtract(dragon.position());
                if (delta.lengthSqr() < 100.0D && !isPositionInsideActiveShield(level, dragon.position().add(delta), dragon)) {
                    dragon.move(MoverType.SELF, delta);
                }
            } else {
                dragon.move(MoverType.SELF, new Vec3(moveX * 2.0D, moveY * 1.15D, moveZ * 2.0D));
            }
        } else if (input.hasPrediction()) {
            if (session.isFlyingMob) {
                living.setNoGravity(true);
                living.resetFallDistance();
            }
            Vec3 desired = new Vec3(input.predX(), input.predY(), input.predZ());
            Vec3 delta = desired.subtract(living.position());
            if (delta.lengthSqr() > 1.0E-6D && delta.lengthSqr() < 100.0D && !isPositionInsideActiveShield(level, desired, living)) {
                living.move(MoverType.SELF, delta);
            }
            living.setDeltaMovement(Vec3.ZERO);
            living.setOnGround(input.predOnGround());
            if (!input.predOnGround() && input.predVy() > 0.0F) {
                living.resetFallDistance();
            }
        } else if (session.isFlyingMob) {
            living.setNoGravity(true);
            living.resetFallDistance();
            living.setDeltaMovement(moveX, moveY, moveZ);
            EntityCompat.markVelocityChanged(living);
        } else {
            living.setDeltaMovement(moveX, moveY, moveZ);
        }
        living.setSprinting(input.sprint() && forward > 0f);
        session.lastControlledServerPos = living.position();

        if (session.attackCooldown > 0) {
            session.attackCooldown--;
        }
        if (session.abilityCooldown > 0) {
            session.abilityCooldown--;
        }

        if (input.attackHeld() && session.attackCooldown == 0) {
            EntityCompat.swing(living, InteractionHand.MAIN_HAND);
            performMobMeleeAttack(level, living);
            session.attackCooldown = 8;
        }

        if (input.useHeld() && session.abilityCooldown == 0 && ModConfigManager.get().general.allowMobSpecialAbilities) {
            Vec3 beforeAbility = living.position();
            session.abilityCooldown = MobAbilityHandler.triggerAbility(level, living, input.shift());
            if (living.position().distanceToSqr(beforeAbility) > 1.0D) {
                session.teleportSeq++;
                session.lastControlledServerPos = living.position();
            }
        }
    }

    private static void performMobMeleeAttack(ServerLevel level, LivingEntity attacker) {
        Vec3 eyePos = attacker.getEyePosition();
        Vec3 lookVec = attacker.getLookAngle();
        Vec3 reachEnd = eyePos.add(lookVec.scale(3.6D));

        AABB searchBox = attacker.getBoundingBox().expandTowards(lookVec.scale(3.6D)).inflate(1.0D);
        LivingEntity bestTarget = null;
        double bestDistSq = Double.MAX_VALUE;

        for (Entity candidate : level.getEntities(attacker, searchBox, e -> e instanceof LivingEntity && e.isAlive() && e != attacker)) {
            if (candidate.getBoundingBox().inflate(0.35D).clip(eyePos, reachEnd).isPresent()) {
                double distSq = eyePos.distanceToSqr(candidate.position());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestTarget = (LivingEntity) candidate;
                }
            }
        }

        if (bestTarget != null) {
            if (attacker instanceof Mob mob) {
                //? if >=1.21.2 {
                mob.doHurtTarget(level, bestTarget);
                //?} else {
                /*mob.doHurtTarget(bestTarget);
                *///?}
            } else {
                bestTarget.hurt(level.damageSources().mobAttack(attacker), 3.0F);
            }
        }
    }

    public static boolean hasActiveShield(UUID controllerId) {
        ControlSession session = BY_CONTROLLER.get(controllerId);
        return session != null && session.shieldRemainingTicks != 0;
    }

    private static boolean isPositionInsideActiveShield(ServerLevel level, Vec3 pos, Entity movingEntity) {
        if (BY_CONTROLLER.isEmpty() || !ModConfigManager.get().general.shieldRepelEntities) {
            return false;
        }
        MinecraftServer server = level.getServer();
        double repelRadius = ModConfigManager.get().general.shieldRadius;
        double radiusSq = repelRadius * repelRadius;
        for (ControlSession s : BY_CONTROLLER.values()) {
            if (s.shieldRemainingTicks == 0
                    || movingEntity.getUUID().equals(s.controllerId)
                    || movingEntity.getUUID().equals(s.targetId)) {
                continue;
            }
            ServerPlayer shielded = server.getPlayerList().getPlayer(s.controllerId);
            if (shielded != null && shielded.level().dimension().equals(level.dimension())) {
                double dx = pos.x - s.shieldAnchorPos.x;
                double dy = (pos.y + movingEntity.getBbHeight() * 0.5D) - (s.shieldAnchorPos.y + 1.0D);
                double dz = pos.z - s.shieldAnchorPos.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void removeDeadMobFromAllTablets(MinecraftServer server, UUID deadMobUuid) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean changed = false;
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.getItem() instanceof ControlTabletItem && TabletDataStorage.removePlayer(stack, deadMobUuid)) {
                    changed = true;
                }
            }
            ItemStack carried = player.containerMenu.getCarried();
            if (carried.getItem() instanceof ControlTabletItem && TabletDataStorage.removePlayer(carried, deadMobUuid)) {
                changed = true;
            }
            if (changed) {
                player.inventoryMenu.broadcastChanges();
            }
        }
    }

    public static boolean isBlockProtectedByShield(ServerLevel level, BlockPos pos) {
        if (BY_CONTROLLER.isEmpty() || !ModConfigManager.get().general.shieldBlockProtection) {
            return false;
        }
        MinecraftServer server = level.getServer();
        double bx = pos.getX() + 0.5D;
        double by = pos.getY() + 0.5D;
        double bz = pos.getZ() + 0.5D;
        double repelRadius = ModConfigManager.get().general.shieldRadius;
        double radiusSq = repelRadius * repelRadius;

        for (ControlSession session : BY_CONTROLLER.values()) {
            if (session.shieldRemainingTicks == 0) {
                continue;
            }
            ServerPlayer controller = server.getPlayerList().getPlayer(session.controllerId);
            if (controller != null && controller.level().dimension().equals(level.dimension())) {
                double dx = bx - controller.getX();
                double dy = by - (controller.getY() + 1.0D);
                double dz = bz - controller.getZ();
                if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void tickProtectiveShield(ServerPlayer controller, ControlSession session) {
        if (!(controller.level() instanceof ServerLevel level)) {
            return;
        }
        session.shieldTickCounter++;

        controller.setDeltaMovement(Vec3.ZERO);
        if (controller.position().distanceToSqr(session.shieldAnchorPos) > 0.04D) {
            controller.teleportTo(session.shieldAnchorPos.x, session.shieldAnchorPos.y, session.shieldAnchorPos.z);
        }

        double cx = session.shieldAnchorPos.x;
        double cy = session.shieldAnchorPos.y + 1.0D;
        double cz = session.shieldAnchorPos.z;
        double repelRadius = ModConfigManager.get().general.shieldRadius;
        double visualRadius = Math.max(1.2D, repelRadius - 1.2D);

        if (session.shieldTickCounter % 2 == 0) {
            //? if >=1.21.2 {
            DustParticleOptions blueDust = new DustParticleOptions(0x22A8FF, 1.15F);
            //?} else {
            /*DustParticleOptions blueDust = new DustParticleOptions(new org.joml.Vector3f(0.13F, 0.66F, 1.0F), 1.15F);
            *///?}
            int points = 40;
            double goldenAngle = Math.PI * (3.0D - Math.sqrt(5.0D));
            double phase = session.shieldTickCounter * 0.08D;

            for (int i = 0; i < points; i++) {
                double yNorm = 1.0D - ((i + 0.5D) / points) * 2.0D;
                double rAtY = Math.sqrt(Math.max(0.0D, 1.0D - yNorm * yNorm));
                double theta = goldenAngle * i + phase;

                double px = cx + Math.cos(theta) * rAtY * visualRadius;
                double py = cy + yNorm * visualRadius;
                double pz = cz + Math.sin(theta) * rAtY * visualRadius;

                ParticleCompat.send(level, blueDust, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }

        if (!ModConfigManager.get().general.shieldRepelEntities) {
            return;
        }

        AABB shieldBox = new AABB(
                cx - repelRadius, cy - repelRadius, cz - repelRadius,
                cx + repelRadius, cy + repelRadius, cz + repelRadius
        );
        Vec3 center = new Vec3(cx, cy, cz);

        for (Entity entity : level.getEntities(controller, shieldBox, e ->
                (e instanceof LivingEntity || e instanceof Projectile)
                        && e.isAlive()
                        && e != controller
                        && !e.getUUID().equals(session.targetId)
                        && !(e instanceof Projectile proj && proj.getOwner() != null && proj.getOwner().getUUID().equals(session.targetId)))) {
            Vec3 delta = entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D).subtract(center);
            double dist = delta.length();
            if (dist <= repelRadius + (entity.getBbWidth() * 0.5D)) {
                Vec3 dir = dist > 0.05D ? delta.normalize() : new Vec3(1.0D, 0.2D, 0.0D);
                if (entity instanceof Mob mob) {
                    mob.getNavigation().stop();
                }
                if (dist < Math.max(1.2D, repelRadius - 0.8D)) {
                    double pushDist = repelRadius + (entity.getBbWidth() * 0.5D);
                    entity.setPos(cx + dir.x * pushDist, Math.max(cy - 1.0D, cy + dir.y * pushDist), cz + dir.z * pushDist);
                }
                entity.setDeltaMovement(dir.x * 1.8D, Math.max(0.55D, dir.y * 0.7D), dir.z * 1.8D);
                EntityCompat.markVelocityChanged(entity);

                if (session.shieldTickCounter % 4 == 0) {
                    ParticleCompat.send(level, ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getY() + 0.8D, entity.getZ(),
                            6, 0.2D, 0.2D, 0.2D, 0.05D);
                    level.playSound(null, cx, cy, cz, SoundEvents.SHIELD_BLOCK, controller.getSoundSource(), 0.7F, 1.3F);
                }
            }
        }
    }

    private static void syncChunksAroundEntity(ServerPlayer controller, Entity target) {
        if (!(controller.level() instanceof ServerLevel level)) {
            return;
        }
        if (target instanceof ServerPlayer targetPlayer && targetPlayer.level() == level) {
            level.getChunkSource().move(targetPlayer);
        }
        level.getChunkSource().move(controller);
        //? if >=1.20.2 {
        ((ChunkMapAccessor) (Object) level.getChunkSource().chunkMap).remoteplayer$updateChunkTracking(controller);
        //?}
    }

    public static void syncHotbarForTarget(ServerPlayer target) {
        ControlSession session = BY_TARGET.get(target.getUUID());
        if (session == null || session.isMob) {
            return;
        }
        MinecraftServer server = target.level().getServer();
        if (server == null) {
            return;
        }
        ServerPlayer controller = server.getPlayerList().getPlayer(session.controllerId);
        if (controller != null) {
            forceSendHotbarSync(controller, target, session);
        }
    }

    private static int computeHotbarFingerprint(ServerPlayer target) {
        int hash = getSelectedHotbarSlot(target);
        for (int i = 0; i < 9; i++) {
            ItemStack s = target.getInventory().getItem(i);
            hash = 31 * hash + (s.isEmpty() ? 0 : Objects.hash(s.getItem(), s.getCount(), s.getDamageValue()));
        }
        ItemStack off = target.getOffhandItem();
        hash = 31 * hash + (off.isEmpty() ? 0 : Objects.hash(off.getItem(), off.getCount(), off.getDamageValue()));
        return hash;
    }

    private static void sendHotbarSyncIfChanged(ServerPlayer controller, ServerPlayer target, ControlSession session) {
        int fp = computeHotbarFingerprint(target);
        if (fp != session.lastHotbarFingerprint) {
            forceSendHotbarSync(controller, target, session);
        }
    }

    private static void forceSendHotbarSync(ServerPlayer controller, ServerPlayer target, ControlSession session) {
        session.lastHotbarFingerprint = computeHotbarFingerprint(target);
        List<ItemStack> hotbar = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            hotbar.add(target.getInventory().getItem(i).copy());
        }
        ItemStack offhand = target.getOffhandItem().copy();
        ModNetworking.sendToPlayer(controller, new TargetHotbarSyncS2CPacket(
                hotbar,
                offhand,
                getSelectedHotbarSlot(target),
                session.lastAckedActionSeq
        ));
    }

    private static void sendTelemetry(ServerPlayer controller, LivingEntity target, int foodLevel, int teleportSeq) {
        boolean isCreative = target instanceof ServerPlayer sp && sp.isCreative();
        boolean isFlying = (target instanceof ServerPlayer sp && sp.getAbilities().flying)
                || (!(target instanceof ServerPlayer) && isFlyingMob(target));
        boolean mayFly = target instanceof ServerPlayer sp && sp.getAbilities().mayfly;
        ModNetworking.sendToPlayer(controller, new TargetTelemetryPacket(
                target.getX(),
                target.getY(),
                target.getZ(),
                target.getHealth(),
                target.getMaxHealth(),
                target.getAbsorptionAmount(),
                target.getArmorValue(),
                target.getAirSupply(),
                target.getMaxAirSupply(),
                foodLevel,
                target.getId(),
                isCreative,
                isFlying,
                mayFly,
                teleportSeq
        ));
    }

    private static int getSelectedHotbarSlot(ServerPlayer player) {
        //? if >=1.21.5 {
        return player.getInventory().getSelectedSlot();
        //?} else {
        /*return player.getInventory().selected;
        *///?}
    }

    private static void setSelectedHotbarSlot(ServerPlayer player, int slot) {
        //? if >=1.21.5 {
        player.getInventory().setSelectedSlot(slot);
        //?} else {
        /*player.getInventory().selected = slot;
        *///?}
    }

    private static final class ControlSession {
        final UUID controllerId;
        final UUID targetId;
        final ResourceKey<Level> dimension;
        final boolean isMob;
        final boolean originalNoGravity;
        final boolean isFlyingMob;
        final TabletTier tier;
        final ModConfig.TierSettings resolvedSettings;
        final ItemStack tabletSnapshot;
        final Vec3 shieldAnchorPos;
        int remainingTicks;
        int shieldRemainingTicks;
        int shieldTickCounter;
        ChunkPos lastSyncedChunk;
        InputState latestInput = InputState.EMPTY;
        int attackCooldown;
        int abilityCooldown;
        BlockPos miningPos;
        int lastHotbarFingerprint = Integer.MIN_VALUE;
        int lastAckedActionSeq = 0;
        Vec3 lastControlledServerPos;
        int teleportSeq = 0;

        private ControlSession(
                UUID controllerId,
                UUID targetId,
                ResourceKey<Level> dimension,
                ChunkPos initialChunk,
                boolean isMob,
                boolean originalNoGravity,
                boolean isFlyingMob,
                TabletTier tier,
                ModConfig.TierSettings resolvedSettings,
                ItemStack tabletSnapshot,
                Vec3 shieldAnchorPos,
                Vec3 initialTargetPos
        ) {
            this.controllerId = controllerId;
            this.targetId = targetId;
            this.dimension = dimension;
            this.lastSyncedChunk = initialChunk;
            this.isMob = isMob;
            this.originalNoGravity = originalNoGravity;
            this.isFlyingMob = isFlyingMob;
            this.tier = tier;
            this.resolvedSettings = resolvedSettings;
            this.tabletSnapshot = tabletSnapshot;
            this.shieldAnchorPos = shieldAnchorPos;
            this.remainingTicks = resolvedSettings.durationTicks();
            this.shieldRemainingTicks = resolvedSettings.shieldTicks();
            this.lastControlledServerPos = initialTargetPos;
        }
    }
}
