package com.remoteplayer.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.20.5 {
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
*///?}

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record TabletData(List<LinkedPlayer> players, int configGen) {
    public static final TabletData EMPTY = new TabletData(List.of(), 0);

    public TabletData(List<LinkedPlayer> players) {
        this(players, 0);
    }

    public static final Codec<TabletData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    LinkedPlayer.CODEC.listOf()
                            .optionalFieldOf("players", List.of())
                            .forGetter(TabletData::players),
                    Codec.INT
                            .optionalFieldOf("config_gen", 0)
                            .forGetter(TabletData::configGen)
            ).apply(instance, TabletData::new)
    );

    //? if >=1.20.5 {
    public static final StreamCodec<ByteBuf, TabletData> STREAM_CODEC = StreamCodec.composite(
            LinkedPlayer.STREAM_CODEC.apply(ByteBufCodecs.list()),
            TabletData::players,
            ByteBufCodecs.VAR_INT,
            TabletData::configGen,
            TabletData::new
    );
    //?}

    public TabletData {
        players = List.copyOf(players);
    }

    public int size() {
        return players.size();
    }

    public TabletData withConfigGen(int newGen) {
        if (this.configGen == newGen) {
            return this;
        }
        return new TabletData(this.players, newGen);
    }

    public boolean contains(UUID uuid) {
        for (LinkedPlayer player : players) {
            if (player.uuid().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public AddOutcome withAdded(UUID uuid, String baseName, boolean mob, String entityTypeId) {
        if (contains(uuid)) {
            return new AddOutcome(this, baseName, false);
        }

        List<LinkedPlayer> updated = new ArrayList<>(players);
        String finalName = baseName;

        if (mob) {
            boolean hasExact = false;
            int exactIndex = -1;
            Set<Integer> usedNumbers = new HashSet<>();
            String prefix = baseName + " ";

            for (int i = 0; i < updated.size(); i++) {
                LinkedPlayer entry = updated.get(i);
                if (!entry.mob()) {
                    continue;
                }
                if (entry.username().equals(baseName)) {
                    hasExact = true;
                    exactIndex = i;
                } else if (entry.username().startsWith(prefix)) {
                    String suffix = entry.username().substring(prefix.length());
                    try {
                        int num = Integer.parseInt(suffix);
                        if (num >= 1) {
                            usedNumbers.add(num);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            if (hasExact || !usedNumbers.isEmpty()) {
                if (hasExact && exactIndex >= 0) {
                    LinkedPlayer first = updated.get(exactIndex);
                    int firstNum = 1;
                    while (usedNumbers.contains(firstNum)) {
                        firstNum++;
                    }
                    updated.set(exactIndex, new LinkedPlayer(first.uuid(), baseName + " " + firstNum, true, first.entityTypeId()));
                    usedNumbers.add(firstNum);
                }

                int nextNum = 1;
                while (usedNumbers.contains(nextNum)) {
                    nextNum++;
                }
                finalName = baseName + " " + nextNum;
            }
        }

        updated.add(new LinkedPlayer(uuid, finalName, mob, entityTypeId));
        return new AddOutcome(new TabletData(updated, this.configGen), finalName, true);
    }

    public TabletData withRemoved(UUID uuid) {
        if (!contains(uuid)) {
            return this;
        }
        List<LinkedPlayer> updated = new ArrayList<>(players.size() - 1);
        for (LinkedPlayer player : players) {
            if (!player.uuid().equals(uuid)) {
                updated.add(player);
            }
        }
        return new TabletData(updated, this.configGen);
    }

    public record AddOutcome(TabletData data, String assignedName, boolean added) {
    }

    //? if <1.20.5 {
    /*public CompoundTag toNbt() {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        for (LinkedPlayer player : players) {
            list.add(player.toNbt());
        }
        root.put("players", list);
        root.putInt("config_gen", configGen);
        return root;
    }

    public static TabletData fromNbt(CompoundTag root) {
        if (root == null) {
            return EMPTY;
        }
        int gen = root.contains("config_gen") ? root.getInt("config_gen") : 0;
        if (!root.contains("players", Tag.TAG_LIST)) {
            return new TabletData(List.of(), gen);
        }
        ListTag list = root.getList("players", Tag.TAG_COMPOUND);
        List<LinkedPlayer> result = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            LinkedPlayer entry = LinkedPlayer.fromNbt(list.getCompound(i));
            if (entry != null) {
                result.add(entry);
            }
        }
        return new TabletData(result, gen);
    }
    *///?}
}
