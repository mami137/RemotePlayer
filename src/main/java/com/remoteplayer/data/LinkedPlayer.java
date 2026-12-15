package com.remoteplayer.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.20.5 {
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import java.util.UUID;

public record LinkedPlayer(UUID uuid, String username, boolean mob, String entityTypeId) {
    public static final Codec<LinkedPlayer> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("uuid").forGetter(LinkedPlayer::uuid),
                    Codec.STRING.fieldOf("username").forGetter(LinkedPlayer::username),
                    Codec.BOOL.optionalFieldOf("mob", false).forGetter(LinkedPlayer::mob),
                    Codec.STRING.optionalFieldOf("entity_type", "").forGetter(LinkedPlayer::entityTypeId)
            ).apply(instance, LinkedPlayer::new)
    );

    //? if >=1.20.5 {
    public static final StreamCodec<ByteBuf, LinkedPlayer> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, LinkedPlayer::uuid,
            ByteBufCodecs.STRING_UTF8, LinkedPlayer::username,
            ByteBufCodecs.BOOL, LinkedPlayer::mob,
            ByteBufCodecs.STRING_UTF8, LinkedPlayer::entityTypeId,
            LinkedPlayer::new
    );
    //?}

    public LinkedPlayer(UUID uuid, String username) {
        this(uuid, username, false, "");
    }

    public LinkedPlayer {
        Objects.requireNonNull(uuid, "uuid must not be null");
        Objects.requireNonNull(username, "username must not be null");
        entityTypeId = entityTypeId != null ? entityTypeId : "";
    }

    public void writeToBuf(FriendlyByteBuf buf) {
        buf.writeUUID(uuid);
        buf.writeUtf(username, 64);
        buf.writeBoolean(mob);
        buf.writeUtf(entityTypeId, 128);
    }

    public static LinkedPlayer readFromBuf(FriendlyByteBuf buf) {
        return new LinkedPlayer(buf.readUUID(), buf.readUtf(64), buf.readBoolean(), buf.readUtf(128));
    }

    //? if <1.20.5 {
    /*public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("uuid", uuid);
        tag.putString("username", username);
        tag.putBoolean("mob", mob);
        tag.putString("entity_type", entityTypeId);
        return tag;
    }

    public static LinkedPlayer fromNbt(CompoundTag tag) {
        if (!tag.hasUUID("uuid")) {
            return null;
        }
        return new LinkedPlayer(
                tag.getUUID("uuid"),
                tag.getString("username"),
                tag.getBoolean("mob"),
                tag.getString("entity_type")
        );
    }
    *///?}
}
