package com.remoteplayer.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;

//? if fabric && >=1.21.2 && <1.21.5 {
/*import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
*///?}

/**
 * Bridges {@code ServerLevel#sendParticles} across 1.21.2 - 1.21.4 where Fabric Intermediary
 * changed the 9-argument {@code sendParticles} method ID from {@code method_14199} (1.21.2-1.21.3)
 * to {@code method_65096} (1.21.4) without changing parameter types.
 */
public final class ParticleCompat {
    //? if fabric && >=1.21.2 && <1.21.5 {
    /*private static final MethodHandle SEND_PARTICLES_MH = resolveSendParticlesHandle();

    private static MethodHandle resolveSendParticlesHandle() {
        try {
            for (Method m : ServerLevel.class.getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 9
                        && ParticleOptions.class.isAssignableFrom(p[0])
                        && p[1] == double.class
                        && p[2] == double.class
                        && p[3] == double.class
                        && p[4] == int.class
                        && p[5] == double.class
                        && p[6] == double.class
                        && p[7] == double.class
                        && p[8] == double.class) {
                    return MethodHandles.publicLookup().unreflect(m);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
    *///?}

    private ParticleCompat() {
    }

    public static <T extends ParticleOptions> void send(
            ServerLevel level,
            T particle,
            double x,
            double y,
            double z,
            int count,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        //? if fabric && >=1.21.2 && <1.21.5 {
        /*if (SEND_PARTICLES_MH != null) {
            try {
                SEND_PARTICLES_MH.invoke(level, particle, x, y, z, count, dx, dy, dz, speed);
            } catch (Throwable ignored) {
            }
        }
        *///?} else {
        level.sendParticles(particle, x, y, z, count, dx, dy, dz, speed);
        //?}
    }
}
