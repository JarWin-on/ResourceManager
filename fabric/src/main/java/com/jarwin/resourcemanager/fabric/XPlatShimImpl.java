package com.jarwin.resourcemanager.fabric;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import com.jarwin.resourcemanager.utils.XPlatShim;

import java.nio.file.Path;
import java.util.function.Supplier;

public class XPlatShimImpl implements XPlatShim {
    private final Supplier<Path> configPath = () -> FabricLoader.getInstance().getConfigDir().resolve("resourcemanager");

    @Override
    public TagKey<Block> oreTag() {
        return ConventionalBlockTags.ORES;
    }

    @Override
    public Supplier<Path> configPath() {
        return configPath;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
