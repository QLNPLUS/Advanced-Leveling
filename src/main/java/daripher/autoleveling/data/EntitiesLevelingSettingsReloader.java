package daripher.autoleveling.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import daripher.autoleveling.settings.EntityLevelingSettings;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public class EntitiesLevelingSettingsReloader
    extends SimplePreparableReloadListener<Map<ResourceLocation, JsonElement>> {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final String DIRECTORY = "leveling_settings/entities";
  private static final Map<ResourceLocation, EntityLevelingSettings> SETTINGS = new HashMap<>();

  @Nullable
  public static EntityLevelingSettings get(EntityType<?> entityType) {
    return SETTINGS.get(BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
  }

  @Override
  protected Map<ResourceLocation, JsonElement> prepare(
      @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
    Map<ResourceLocation, JsonElement> jsonElements = new HashMap<>();
    FileToIdConverter converter = FileToIdConverter.json(DIRECTORY);
    for (Map.Entry<ResourceLocation, Resource> entry :
        resourceManager
            .listResources(DIRECTORY, id -> id.getPath().endsWith(".json"))
            .entrySet()) {
      try (var reader = entry.getValue().openAsReader()) {
        jsonElements.put(converter.fileToId(entry.getKey()), JsonParser.parseReader(reader));
      } catch (Exception exception) {
        LOGGER.error("Couldn't read leveling settings {}", entry.getKey(), exception);
      }
    }
    return jsonElements;
  }

  @Override
  protected void apply(
      Map<ResourceLocation, JsonElement> jsonElements,
      @NotNull ResourceManager resourceManager,
      @NotNull ProfilerFiller profilerFiller) {
    SETTINGS.clear();
    jsonElements.forEach(this::loadSettings);
  }

  private void loadSettings(ResourceLocation fileId, JsonElement jsonElement) {
    try {
      JsonObject jsonObject = jsonElement.getAsJsonObject();
      EntityLevelingSettings settings = EntityLevelingSettings.load(jsonObject);
      SETTINGS.put(fileId, settings);
      LOGGER.info("Loaded leveling settings {}", fileId);
    } catch (Exception exception) {
      LOGGER.error("Couldn't load leveling settings {}", fileId);
      exception.printStackTrace();
    }
  }
}
