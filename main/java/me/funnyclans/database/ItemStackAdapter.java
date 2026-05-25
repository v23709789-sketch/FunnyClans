package me.funnyclans.database;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.Map;

public class ItemStackAdapter implements JsonSerializer<ItemStack>, JsonDeserializer<ItemStack> {

    @Override
    public JsonElement serialize(ItemStack item, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();
        if (item != null) {
            jsonObject.add("itemStack", jsonSerializationContext.serialize(item.serialize()));
        }
        return jsonObject;
    }

    @Override
    public ItemStack deserialize(JsonElement json, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        if (jsonObject.has("itemStack")) {
            JsonElement itemDataElement = jsonObject.get("itemStack");
            if (itemDataElement.isJsonObject()) {
                Map<String, Object> itemData = jsonDeserializationContext.deserialize(itemDataElement, Map.class);
                return ItemStack.deserialize(itemData);
            }
        }
        return null;
    }
}