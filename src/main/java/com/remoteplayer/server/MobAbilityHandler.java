package com.remoteplayer.server;

import com.remoteplayer.util.EntityCompat;
import com.remoteplayer.util.ParticleCompat;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.2 {
import net.minecraft.world.entity.EntitySpawnReason;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
//? if >=26.3 {
/*import net.minecraft.world.entity.monster.Enderman;
*///?} else {
import net.minecraft.world.entity.monster.EnderMan;
//?}
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
//? if >=1.21 {
import net.minecraft.world.entity.monster.breeze.Breeze;
//?}
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.20.5 {
import net.minecraft.world.item.alchemy.PotionContents;
//?} else {
/*import net.minecraft.world.item.alchemy.PotionUtils;
*///?}
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

//? if >=1.21.11 {
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
//?} else {
/*import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
*///?}

//? if >=1.21.5 && <1.21.11 {
/*import net.minecraft.world.entity.projectile.ThrownSplashPotion;
*///?} elif <1.21.5 {
/*import net.minecraft.world.entity.projectile.ThrownPotion;
*///?}

//? if >=1.21 && <1.21.11 {
/*import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
*///?}

/**
 * Executes authentic right-click special abilities for every Minecraft mob that has one.
 */
public final class MobAbilityHandler {
    private MobAbilityHandler() {
    }

    public static int triggerAbility(ServerLevel level, LivingEntity living, boolean sneaking) {
        Vec3 eyePos = living.getEyePosition();
        Vec3 look = living.getLookAngle().normalize();

        // 1. Ghast -> Explosive Large Fireball
        if (living instanceof Ghast ghast) {
            Vec3 spawn = eyePos.add(look.scale(2.2D));
            Vec3 accel = look.scale(0.15D);
            //? if >=1.21 {
            LargeFireball fireball = new LargeFireball(level, ghast, accel, ghast.getExplosionPower());
            //?} else {
            /*LargeFireball fireball = new LargeFireball(level, ghast, accel.x, accel.y, accel.z, ghast.getExplosionPower());
            *///?}
            fireball.setPos(spawn.x, spawn.y, spawn.z);
            level.addFreshEntity(fireball);
            level.playSound(null, living.getX(), living.getY(), living.getZ(),
                    SoundEvents.GHAST_SHOOT, living.getSoundSource(), 2.0F, 1.0F);
            return 24;
        }

        // 2. Blaze -> Small Fireball
        if (living instanceof Blaze blaze) {
            Vec3 spawn = eyePos.add(look.scale(1.2D));
            Vec3 accel = look.scale(0.25D);
            //? if >=1.21 {
            SmallFireball fireball = new SmallFireball(level, blaze, accel);
            //?} else {
            /*SmallFireball fireball = new SmallFireball(level, blaze, accel.x, accel.y, accel.z);
            *///?}
            fireball.setPos(spawn.x, spawn.y, spawn.z);
            level.addFreshEntity(fireball);
            level.playSound(null, living.getX(), living.getY(), living.getZ(),
                    SoundEvents.BLAZE_SHOOT, living.getSoundSource(), 1.2F, 1.0F);
            return 12;
        }

        // 3. Witch -> Splash Potion (Harming / Poison / Slowness; Shift = Heal self)
        if (living instanceof Witch witch) {
            if (sneaking) {
                witch.heal(6.0F);
                ParticleCompat.send(level, ParticleTypes.HEART, witch.getX(), witch.getY() + 1.5D, witch.getZ(), 5, 0.3D, 0.3D, 0.3D, 0.05D);
                level.playSound(null, witch.getX(), witch.getY(), witch.getZ(),
                        SoundEvents.WITCH_DRINK, witch.getSoundSource(), 1.0F, 1.0F);
                return 25;
            }
            var potionType = switch (level.getRandom().nextInt(3)) {
                case 0 -> Potions.HARMING;
                case 1 -> Potions.POISON;
                default -> Potions.SLOWNESS;
            };
            //? if >=1.20.5 {
            ItemStack potionStack = PotionContents.createItemStack(Items.SPLASH_POTION, potionType);
            //?} else {
            /*ItemStack potionStack = PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potionType);
            *///?}
            //? if >=1.21.5 {
            ThrownSplashPotion potion = new ThrownSplashPotion(level, witch, potionStack);
            //?} elif >=1.21.2 {
            /*ThrownPotion potion = new ThrownPotion(level, witch, potionStack);
            *///?} else {
            /*ThrownPotion potion = new ThrownPotion(level, witch);
            potion.setItem(potionStack);
            *///?}
            potion.setPos(eyePos.x, eyePos.y - 0.1D, eyePos.z);
            potion.shoot(look.x, look.y + 0.12D, look.z, 1.15F, 2.0F);
            level.addFreshEntity(potion);
            level.playSound(null, witch.getX(), witch.getY(), witch.getZ(),
                    SoundEvents.WITCH_THROW, witch.getSoundSource(), 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            return 18;
        }

        // 4. Warden -> Sonic Boom beam (18 blocks)
        if (living instanceof Warden warden) {
            level.playSound(null, warden.getX(), warden.getY(), warden.getZ(),
                    SoundEvents.WARDEN_SONIC_BOOM, warden.getSoundSource(), 3.0F, 1.0F);
            for (int step = 1; step <= 18; step++) {
                Vec3 p = eyePos.add(look.scale(step));
                ParticleCompat.send(level, ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                AABB hitBox = new AABB(p.x - 1.2D, p.y - 1.2D, p.z - 1.2D, p.x + 1.2D, p.y + 1.2D, p.z + 1.2D);
                for (Entity e : level.getEntities(warden, hitBox, ent -> ent instanceof LivingEntity && ent.isAlive())) {
                    e.hurt(level.damageSources().sonicBoom(warden), 10.0F);
                    e.setDeltaMovement(e.getDeltaMovement().add(look.x * 1.4D, 0.5D, look.z * 1.4D));
                }
            }
            return 40;
        }

        // 5. Wither -> Wither Skull (Shift = Blue Dangerous Skull)
        if (living instanceof WitherBoss wither) {
            Vec3 spawn = eyePos.add(look.scale(1.8D));
            Vec3 accel = look.scale(0.25D);
            //? if >=1.21 {
            WitherSkull skull = new WitherSkull(level, wither, accel);
            //?} else {
            /*WitherSkull skull = new WitherSkull(level, wither, accel.x, accel.y, accel.z);
            *///?}
            skull.setPos(spawn.x, spawn.y, spawn.z);
            if (sneaking) {
                skull.setDangerous(true);
            }
            level.addFreshEntity(skull);
            level.playSound(null, wither.getX(), wither.getY(), wither.getZ(),
                    SoundEvents.WITHER_SHOOT, wither.getSoundSource(), 1.5F, 1.0F);
            return 14;
        }

        // 6. Ender Dragon -> Dragon Fireball
        if (living instanceof EnderDragon dragon) {
            Vec3 spawn = eyePos.add(look.scale(3.0D));
            Vec3 accel = look.scale(0.25D);
            //? if >=1.21 {
            DragonFireball fireball = new DragonFireball(level, dragon, accel);
            //?} else {
            /*DragonFireball fireball = new DragonFireball(level, dragon, accel.x, accel.y, accel.z);
            *///?}
            fireball.setPos(spawn.x, spawn.y, spawn.z);
            level.addFreshEntity(fireball);
            level.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(),
                    SoundEvents.ENDER_DRAGON_SHOOT, dragon.getSoundSource(), 2.5F, 1.0F);
            return 25;
        }

        //? if >=1.21 {
        // 7. Breeze -> Wind Charge
        if (living instanceof Breeze breeze) {
            BreezeWindCharge charge = new BreezeWindCharge(breeze, level);
            charge.setPos(eyePos.x + look.x * 0.8D, eyePos.y + look.y * 0.8D, eyePos.z + look.z * 0.8D);
            charge.shoot(look.x, look.y, look.z, 1.4F, 1.0F);
            level.addFreshEntity(charge);
            level.playSound(null, breeze.getX(), breeze.getY(), breeze.getZ(),
                    SoundEvents.BREEZE_SHOOT, breeze.getSoundSource(), 1.5F, 1.0F);
            return 14;
        }
        //?}

        // 8. Evoker -> Normal Right-Click: Line of 8 Evoker Fangs; Shift + Right-Click: Summon 3 Vexes
        if (living instanceof Evoker evoker) {
            if (sneaking) {
                for (int i = 0; i < 3; i++) {
                    //? if >=26.2 {
                    /*Vex vex = net.minecraft.world.entity.EntityTypes.VEX.create(level, EntitySpawnReason.MOB_SUMMONED);
                    *///?} elif >=1.21.2 {
                    Vex vex = EntityType.VEX.create(level, EntitySpawnReason.MOB_SUMMONED);
                    //?} else {
                    /*Vex vex = EntityType.VEX.create(level);
                    *///?}
                    if (vex != null) {
                        double ox = (level.getRandom().nextDouble() - 0.5D) * 2.5D;
                        double oz = (level.getRandom().nextDouble() - 0.5D) * 2.5D;
                        vex.setPos(evoker.getX() + ox, evoker.getY() + 1.2D, evoker.getZ() + oz);
                        vex.setOwner(evoker);
                        vex.setLimitedLife(20 * (30 + level.getRandom().nextInt(30)));
                        level.addFreshEntity(vex);
                    }
                }
                level.playSound(null, evoker.getX(), evoker.getY(), evoker.getZ(),
                        SoundEvents.EVOKER_PREPARE_SUMMON, evoker.getSoundSource(), 1.2F, 1.0F);
                return 50;
            }
            float yawRad = (float) Math.atan2(look.z, look.x);
            for (int i = 1; i <= 8; i++) {
                double fx = evoker.getX() + Math.cos(yawRad) * (i * 1.25D);
                double fz = evoker.getZ() + Math.sin(yawRad) * (i * 1.25D);
                EvokerFangs fangs = new EvokerFangs(level, fx, evoker.getY(), fz, yawRad, i * 2, evoker);
                level.addFreshEntity(fangs);
            }
            level.playSound(null, evoker.getX(), evoker.getY(), evoker.getZ(),
                    SoundEvents.EVOKER_CAST_SPELL, evoker.getSoundSource(), 1.2F, 1.0F);
            return 30;
        }

        // 9. Shulker -> Homing Shulker Bullet
        if (living instanceof Shulker shulker) {
            LivingEntity target = findTargetInSight(level, shulker, 24.0D);
            if (target != null) {
                ShulkerBullet bullet = new ShulkerBullet(level, shulker, target, Direction.Axis.Y);
                level.addFreshEntity(bullet);
                level.playSound(null, shulker.getX(), shulker.getY(), shulker.getZ(),
                        SoundEvents.SHULKER_SHOOT, shulker.getSoundSource(), 1.5F, 1.0F);
                return 20;
            }
        }

        // 10. Skeleton / Stray / Bogged / Pillager / Illusioner / Piglin -> Arrow
        if (living instanceof AbstractSkeleton || living instanceof Pillager || living instanceof Illusioner || living instanceof Piglin) {
            ItemStack arrowItem = new ItemStack(Items.ARROW);
            if (living instanceof Stray) {
                //? if >=1.20.5 {
                arrowItem = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.SLOWNESS);
                //?} else {
                /*arrowItem = PotionUtils.setPotion(new ItemStack(Items.TIPPED_ARROW), Potions.SLOWNESS);
                *///?}
            }
            //? if >=1.21 {
            else if (living instanceof Bogged) {
                arrowItem = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON);
            }
            //?}
            //? if >=1.21 {
            Arrow arrow = new Arrow(level, living, arrowItem, new ItemStack(Items.BOW));
            //?} elif >=1.20.5 {
            /*Arrow arrow = new Arrow(level, living, arrowItem);
            *///?} else {
            /*Arrow arrow = EntityType.ARROW.create(level);
            if (arrow == null) {
                return 14;
            }
            arrow.setOwner(living);
            arrow.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
            arrow.setEffectsFromItem(arrowItem);
            *///?}
            arrow.shoot(look.x, look.y + 0.04D, look.z, 1.8F, 1.5F);
            level.addFreshEntity(arrow);
            level.playSound(null, living.getX(), living.getY(), living.getZ(),
                    SoundEvents.SKELETON_SHOOT, living.getSoundSource(), 1.0F, 1.0F);
            return 14;
        }

        // 11. Drowned -> Thrown Trident
        if (living instanceof Drowned drowned) {
            ThrownTrident trident = new ThrownTrident(level, drowned, new ItemStack(Items.TRIDENT));
            trident.shoot(look.x, look.y + 0.05D, look.z, 1.8F, 1.5F);
            level.addFreshEntity(trident);
            level.playSound(null, drowned.getX(), drowned.getY(), drowned.getZ(),
                    SoundEvents.DROWNED_SHOOT, drowned.getSoundSource(), 1.0F, 1.0F);
            return 20;
        }

        // 12. Snow Golem -> Snowball
        if (living instanceof SnowGolem snowGolem) {
            //? if >=1.21.2 {
            Snowball snowball = new Snowball(level, snowGolem, new ItemStack(Items.SNOWBALL));
            //?} else {
            /*Snowball snowball = new Snowball(level, snowGolem);
            *///?}
            snowball.shoot(look.x, look.y + 0.05D, look.z, 1.6F, 2.0F);
            level.addFreshEntity(snowball);
            level.playSound(null, snowGolem.getX(), snowGolem.getY(), snowGolem.getZ(),
                    SoundEvents.SNOW_GOLEM_SHOOT, snowGolem.getSoundSource(), 1.0F, 1.0F);
            return 8;
        }

        // 13. Llama -> Llama Spit
        if (living instanceof Llama llama) {
            LlamaSpit spit = new LlamaSpit(level, llama);
            spit.shoot(look.x, look.y + 0.08D, look.z, 1.5F, 2.0F);
            level.addFreshEntity(spit);
            level.playSound(null, llama.getX(), llama.getY(), llama.getZ(),
                    SoundEvents.LLAMA_SPIT, llama.getSoundSource(), 1.0F, 1.0F);
            return 14;
        }

        // 14. Creeper -> Ignite fuse & explode
        if (living instanceof Creeper creeper) {
            creeper.ignite();
            return 20;
        }

        // 15. Enderman -> Teleport to looked-at block (up to 32 blocks)
        //? if >=26.3 {
        /*if (living instanceof Enderman enderman) {
        *///?} else {
        if (living instanceof EnderMan enderman) {
        //?}
            Vec3 endPos = eyePos.add(look.scale(32.0D));
            HitResult hit = level.clip(new ClipContext(
                    eyePos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, enderman
            ));
            Vec3 dest = hit.getLocation();
            ParticleCompat.send(level, ParticleTypes.PORTAL, enderman.getX(), enderman.getY() + 1.0D, enderman.getZ(), 20, 0.4D, 0.8D, 0.4D, 0.1D);
            enderman.teleportTo(dest.x, dest.y + 0.5D, dest.z);
            ParticleCompat.send(level, ParticleTypes.PORTAL, dest.x, dest.y + 1.0D, dest.z, 20, 0.4D, 0.8D, 0.4D, 0.1D);
            level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, enderman.getSoundSource(), 1.0F, 1.0F);
            return 16;
        }

        // 16. Guardian / Elder Guardian -> Laser Beam
        if (living instanceof Guardian guardian) {
            LivingEntity target = findTargetInSight(level, guardian, 16.0D);
            Vec3 end = target != null ? target.getEyePosition() : eyePos.add(look.scale(16.0D));
            Vec3 diff = end.subtract(eyePos);
            int steps = Math.max(4, (int) (diff.length() * 2));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = eyePos.add(diff.scale((double) i / steps));
                ParticleCompat.send(level, ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            if (target != null) {
                target.hurt(level.damageSources().indirectMagic(guardian, guardian), 8.0F);
            }
            level.playSound(null, guardian.getX(), guardian.getY(), guardian.getZ(),
                    SoundEvents.GUARDIAN_ATTACK, guardian.getSoundSource(), 1.2F, 1.0F);
            return 22;
        }

        // 17. Iron Golem -> Heavy Uppercut Toss
        if (living instanceof IronGolem golem) {
            EntityCompat.swing(golem, InteractionHand.MAIN_HAND);
            LivingEntity target = findTargetInSight(level, golem, 4.0D);
            if (target != null) {
                target.hurt(level.damageSources().mobAttack(golem), 14.0F);
                target.setDeltaMovement(target.getDeltaMovement().add(look.x * 0.4D, 0.8D, look.z * 0.4D));
                level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                        SoundEvents.IRON_GOLEM_ATTACK, golem.getSoundSource(), 1.2F, 1.0F);
            }
            return 18;
        }

        // 18. Ravager -> Roar Shockwave
        if (living instanceof Ravager ravager) {
            ParticleCompat.send(level, ParticleTypes.POOF, ravager.getX(), ravager.getY() + 1.0D, ravager.getZ(), 25, 1.5D, 0.6D, 1.5D, 0.1D);
            level.playSound(null, ravager.getX(), ravager.getY(), ravager.getZ(),
                    SoundEvents.RAVAGER_ROAR, ravager.getSoundSource(), 2.0F, 1.0F);
            AABB area = ravager.getBoundingBox().inflate(4.5D);
            for (Entity e : level.getEntities(ravager, area, ent -> ent instanceof LivingEntity && ent.isAlive())) {
                Vec3 push = e.position().subtract(ravager.position()).normalize();
                e.hurt(level.damageSources().mobAttack(ravager), 6.0F);
                e.setDeltaMovement(push.x * 1.4D, 0.55D, push.z * 1.4D);
            }
            return 30;
        }

        // 19. Goat -> Ram Charge Dash
        if (living instanceof Goat goat) {
            goat.setDeltaMovement(look.x * 1.2D, 0.35D, look.z * 1.2D);
            LivingEntity target = findTargetInSight(level, goat, 3.5D);
            if (target != null) {
                target.hurt(level.damageSources().mobAttack(goat), 4.0F);
                target.setDeltaMovement(look.x * 1.5D, 0.45D, look.z * 1.5D);
            }
            level.playSound(null, goat.getX(), goat.getY(), goat.getZ(),
                    SoundEvents.GOAT_RAM_IMPACT, goat.getSoundSource(), 1.2F, 1.0F);
            return 22;
        }

        // 20. Pufferfish -> Puff Up & Poison nearby
        if (living instanceof Pufferfish puffer) {
            puffer.setPuffState(2);
            level.playSound(null, puffer.getX(), puffer.getY(), puffer.getZ(),
                    SoundEvents.PUFFER_FISH_BLOW_UP, puffer.getSoundSource(), 1.0F, 1.0F);
            for (Entity e : level.getEntities(puffer, puffer.getBoundingBox().inflate(3.0D), ent -> ent instanceof LivingEntity && ent.isAlive())) {
                ((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                e.hurt(level.damageSources().mobAttack(puffer), 2.0F);
            }
            return 20;
        }

        // 21. Spider -> Leap Lunge
        if (living instanceof Spider spider) {
            spider.setDeltaMovement(look.x * 0.95D, Math.max(0.45D, look.y * 0.6D + 0.35D), look.z * 0.95D);
            level.playSound(null, spider.getX(), spider.getY(), spider.getZ(),
                    SoundEvents.SPIDER_AMBIENT, spider.getSoundSource(), 1.0F, 1.2F);
            return 16;
        }

        // 22. Bee -> Poison Sting Dash
        if (living instanceof Bee bee) {
            bee.setDeltaMovement(look.x * 0.85D, look.y * 0.85D, look.z * 0.85D);
            LivingEntity target = findTargetInSight(level, bee, 3.0D);
            if (target != null) {
                target.hurt(level.damageSources().mobAttack(bee), 3.0F);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                level.playSound(null, bee.getX(), bee.getY(), bee.getZ(),
                        SoundEvents.BEE_STING, bee.getSoundSource(), 1.0F, 1.0F);
            }
            return 16;
        }

        if (living instanceof Mob mob) {
            mob.playAmbientSound();
        }
        return 15;
    }

    private static LivingEntity findTargetInSight(ServerLevel level, LivingEntity source, double range) {
        Vec3 eyePos = source.getEyePosition();
        Vec3 look = source.getLookAngle().normalize();
        Vec3 reachEnd = eyePos.add(look.scale(range));

        AABB box = source.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5D);
        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (Entity candidate : level.getEntities(source, box, e -> e instanceof LivingEntity && e.isAlive() && e != source)) {
            if (candidate.getBoundingBox().inflate(0.6D).clip(eyePos, reachEnd).isPresent()) {
                double distSq = eyePos.distanceToSqr(candidate.position());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    best = (LivingEntity) candidate;
                }
            }
        }
        return best;
    }
}
