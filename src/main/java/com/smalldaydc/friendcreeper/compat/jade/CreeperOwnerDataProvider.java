package com.smalldaydc.friendcreeper.compat.jade;

import com.smalldaydc.friendcreeper.ITamedCreeper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.world.entity.monster.Creeper;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

import java.util.UUID;

public enum CreeperOwnerDataProvider implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final String TAG_OWNER_NAME = "FriendCreeperOwnerName";

    @Override
    public boolean shouldRequestData(EntityAccessor accessor) {
        return accessor.getEntity() instanceof Creeper creeper
                && ((ITamedCreeper) creeper).friendcreeper$isTamed();
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        Creeper creeper = (Creeper) accessor.getEntity();
        UUID ownerUUID = ((ITamedCreeper) creeper).friendcreeper$getOwnerUUID();
        if (ownerUUID == null) return;

        MinecraftServer server = creeper.level().getServer();
        if (server == null) return;

        // Try online player first
        ServerPlayer player = server.getPlayerList().getPlayer(ownerUUID);
        if (player != null) {
            data.putString(TAG_OWNER_NAME, player.getName().getString());
            return;
        }

        GameProfileCache cache = server.getProfileCache();
        if (cache != null) {
            cache.get(ownerUUID).ifPresent(profile -> data.putString(TAG_OWNER_NAME, profile.getName()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return FriendCreeperJadePlugin.CREEPER_OWNER;
    }
}
