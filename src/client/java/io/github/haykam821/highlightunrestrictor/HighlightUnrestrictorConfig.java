package io.github.haykam821.highlightunrestrictor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HighlightUnrestrictorConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("highlightunrestrictor.json");

    private static HighlightUnrestrictorConfig instance = new HighlightUnrestrictorConfig();

    private boolean ignoreMatchingColors = true;

    public static HighlightUnrestrictorConfig get() {
        return instance;
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(PATH)) {
            HighlightUnrestrictorConfig loaded = GSON.fromJson(reader, HighlightUnrestrictorConfig.class);
            if (loaded != null) {
                instance = loaded;
            }
        } catch (IOException | JsonSyntaxException exception) {
            // Ignore malformed config and keep defaults.
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException exception) {
            // Ignore failures to avoid crashing the client.
        }
    }

    public boolean ignoresMatchingColors() {
        return this.ignoreMatchingColors;
    }

    public void setIgnoreMatchingColors(boolean ignoreMatchingColors) {
        this.ignoreMatchingColors = ignoreMatchingColors;
    }
}
