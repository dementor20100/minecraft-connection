package com.example.mcwebsocket;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class WorldDataCollector {

    public static String collectData(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            return "{}";
        }

        JsonObject root = new JsonObject();
        root.add("player", collectPlayer(player));
        root.add("blocks", collectBlocks(client.world, player, 16));
        root.add("entities", collectEntities(client.world, player, 32));
        root.add("inventory", collectInventory(player));

        return new GsonBuilder().setPrettyPrinting().create().toJson(root);
    }

    private static JsonObject collectPlayer(ClientPlayerEntity player) {
        JsonObject obj = new JsonObject();
        obj.addProperty("x", round2(player.getX()));
        obj.addProperty("y", round2(player.getY()));
        obj.addProperty("z", round2(player.getZ()));
        return obj;
    }

    private static JsonArray collectBlocks(World world, ClientPlayerEntity player, int radius) {
        JsonArray blocks = new JsonArray();
        BlockPos center = player.getBlockPos();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = center.add(x, y, z);
                    BlockState state = world.getBlockState(pos);

                    if (state.isAir()) {
                        continue;
                    }

                    JsonObject block = new JsonObject();
                    block.addProperty("x", pos.getX());
                    block.addProperty("y", pos.getY());
                    block.addProperty("z", pos.getZ());
                    block.addProperty("id", Registries.BLOCK.getId(state.getBlock()).toString());
                    blocks.add(block);
                }
            }
        }

        return blocks;
    }

    private static JsonArray collectEntities(World world, ClientPlayerEntity player, int radius) {
        JsonArray entities = new JsonArray();
        Box box = player.getBoundingBox().expand(radius);
        List<Entity> nearby = world.getOtherEntities(player, box);

        for (Entity entity : nearby) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", Registries.ENTITY_TYPE.getId(entity.getType()).toString());
            obj.addProperty("x", round2(entity.getX()));
            obj.addProperty("y", round2(entity.getY()));
            obj.addProperty("z", round2(entity.getZ()));

            String name = "";
            if (entity.hasCustomName()) {
                name = entity.getCustomName().getString();
            }
            obj.addProperty("name", name);

            entities.add(obj);
        }

        return entities;
    }

    private static JsonArray collectInventory(ClientPlayerEntity player) {
        JsonArray inventory = new JsonArray();

        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isEmpty()) {
                continue;
            }

            JsonObject item = new JsonObject();
            item.addProperty("slot", i);
            item.addProperty("id", Registries.ITEM.getId(stack.getItem()).toString());
            item.addProperty("count", stack.getCount());
            item.add("nbt", collectItemComponents(stack));

            inventory.add(item);
        }

        return inventory;
    }

    private static JsonObject collectItemComponents(ItemStack stack) {
        JsonObject nbt = new JsonObject();

        // Custom name
        Text customName = stack.get(DataComponentTypes.CUSTOM_NAME);
        if (customName != null) {
            nbt.addProperty("CustomName", customName.getString());
        }

        // Enchantments
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        if (enchantments != null && !enchantments.isEmpty()) {
            JsonObject enchObj = new JsonObject();
            for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
                int level = enchantments.getLevel(entry);
                entry.getKey().ifPresent(key ->
                    enchObj.addProperty(key.getValue().toString(), level)
                );
            }
            nbt.add("Enchantments", enchObj);
        }

        // Damage
        Integer damage = stack.get(DataComponentTypes.DAMAGE);
        if (damage != null && damage > 0) {
            nbt.addProperty("Damage", damage);
        }

        // Max damage (durability info)
        Integer maxDamage = stack.get(DataComponentTypes.MAX_DAMAGE);
        if (maxDamage != null) {
            nbt.addProperty("MaxDamage", maxDamage);
        }

        return nbt;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
