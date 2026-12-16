package com.jarwin.resourcemanager;

import com.google.gson.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public enum Configuration {
    INSTANCE;
    private static final Logger LOGGER = LoggerFactory.getLogger("ResourceManager Configuration");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_NAME = "resourcemanager-client.json";
    private final List<ConfigValue<?>> values = new ArrayList<>();
    public final ConfigValue<Boolean> showOverlay = bool("showOverlay", () -> true).comment("Show or hide the overlay when ResourceManager highlighting is enabled.").build();
    public final ConfigValue<Integer> radius = integer("radius", () -> 2).comment("The radius area (in chunks in each direction) that will be searched.").comment("A radius of 1 is a 3x3 area; a radius of 2 is a 5x5 area.").build();
    public final ConfigValue<Boolean> lavaActive = bool("lavaActive", () -> false).comment("Automatically add lava to the scan list when highlighting is enabled.").build();
    Configuration() {}
    public void load() {
        JsonObject rootData;
        try {
            var configPath = ResourceManager.XPLAT.configPath().get().resolve(CONFIG_FILE_NAME);
            if (Files.notExists(configPath.getParent())) Files.createDirectories(configPath.getParent());
            if (Files.notExists(configPath)) save();
            rootData = GSON.fromJson(Files.readString(configPath), JsonObject.class);
        } catch (Exception e) { LOGGER.error("Failed to load configuration file", e); rootData = new JsonObject(); }
        for (ConfigValue<?> value : values) value.read(rootData);
    }
    private void save() {
        JsonObject root = new JsonObject();
        for (ConfigValue<?> value : values) value.write(root);
        try {
            var configPath = ResourceManager.XPLAT.configPath().get().resolve(CONFIG_FILE_NAME);
            if (Files.notExists(configPath.getParent())) Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(root));
        } catch (Exception e) { LOGGER.error("Failed to save configuration file: {}", e.getMessage()); }
    }
    private ValueBuilder<Boolean> bool(String name, Supplier<Boolean> def) { return new ValueBuilder<>(name, def, JsonElement::getAsBoolean, JsonPrimitive::new); }
    private ValueBuilder<Integer> integer(String name, Supplier<Integer> def) { return new ValueBuilder<>(name, def, JsonElement::getAsInt, JsonPrimitive::new); }
    public static class ConfigValue<T> {
        private final Configuration parent; private T value; private final String name; private final List<String> comment; private final Supplier<T> defaultValue; private final Function<JsonElement,T> reader; private final Function<T,JsonElement> writer;
        public ConfigValue(Configuration parent,String name,Supplier<T> defaultValue,List<String> comment,Function<JsonElement,T> reader,Function<T,JsonElement> writer) { this.parent=parent;this.name=name;this.defaultValue=defaultValue;this.comment=comment;this.reader=reader;this.writer=writer; }
        public T get() { if(value==null)value=defaultValue.get(); return value; }
        public void set(T value) { this.value=value;parent.save(); }
        public void write(JsonObject root) { JsonObject obj=new JsonObject(); if(!comment.isEmpty()){JsonArray comments=new JsonArray();for(String line:comment)comments.add(new JsonPrimitive(line));obj.add("comments",comments);}obj.add("value",writer.apply(get()));root.add(name,obj); }
        public void read(JsonObject root) { if(root.has(name)){JsonObject obj=root.get(name).getAsJsonObject();if(obj.has("value"))value=reader.apply(obj.get("value"));} }
    }
    private class ValueBuilder<T> {
        private final String name;private final Supplier<T> defaultValue;private final List<String> comment=new ArrayList<>();private final Function<JsonElement,T> reader;private final Function<T,JsonElement> writer;
        ValueBuilder(String name,Supplier<T> defaultValue,Function<JsonElement,T> reader,Function<T,JsonElement> writer){this.name=name;this.defaultValue=defaultValue;this.reader=reader;this.writer=writer;}
        ValueBuilder<T> comment(String value){comment.add(value);return this;}
        ConfigValue<T> build(){ConfigValue<T> value=new ConfigValue<>(Configuration.this,name,defaultValue,comment,reader,writer);values.add(value);return value;}
    }
}
