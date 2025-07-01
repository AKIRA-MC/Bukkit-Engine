package fr.akiramc.bukkit.server.cosmetic.animation.action;

import com.google.gson.*;

import java.lang.reflect.Type;

public class AnimationActionSerializer implements JsonDeserializer<AnimationAction> {

    private final Gson gson = new GsonBuilder().disableHtmlEscaping().serializeNulls().create();

    @Override
    public AnimationAction deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {

        JsonObject jsonObject = jsonElement.getAsJsonObject();
        String actionType = jsonObject.get("actionType").getAsString();

        AnimationActionType armorStandActionType = AnimationActionType.valueOf(actionType);
        return gson.fromJson(jsonElement, armorStandActionType.getClazz());
    }

}
