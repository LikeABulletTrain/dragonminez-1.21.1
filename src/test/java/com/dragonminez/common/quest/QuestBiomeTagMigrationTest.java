package com.dragonminez.common.quest;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class QuestBiomeTagMigrationTest {
    @TempDir Path directory;

    @Test
    void repairsSchemaWrappedQuestsInsideTheValidatedMigrationTransaction() throws Exception {
        var kind = com.dragonminez.common.config.schema.ContentSchema.Kind.QUEST;
        var flat = JsonParser.parseString("""
                {"defaultsVersion":"2.2.1","custom":{"keep":42},
                 "objectives":[{"type":"BIOME","biome":"#neoforge:is_snowy"}]}
                """).getAsJsonObject();
        String original = com.dragonminez.common.config.schema.ContentSchema.encode(kind, flat).toString();
        Path file = directory.resolve("wrapped.json");
        Files.writeString(file, original);
        com.dragonminez.common.config.schema.ContentMigration.begin();
        var loaded = com.dragonminez.common.config.schema.ContentMigration.load(file, kind, json -> {});
        assertEquals("#c:is_snowy", loaded.getAsJsonArray("objectives").get(0).getAsJsonObject().get("biome").getAsString());
        assertEquals(original, Files.readString(file));
        com.dragonminez.common.config.schema.ContentMigration.commitPending();
        assertEquals(original, Files.readString(directory.resolve("oldBackup/wrapped.json.legacy.bak")));
        var again = com.dragonminez.common.config.schema.ContentMigration.load(file, kind, json -> {});
        assertEquals(loaded, again);
        assertEquals(42, again.getAsJsonObject("custom").get("keep").getAsInt());
        com.dragonminez.common.config.schema.ContentMigration.commitPending();
        try (var backups = Files.list(directory.resolve("oldBackup"))) { assertEquals(1, backups.count()); }
    }

    @Test
    void repairsCurrentCustomQuestsAndNestedConditionsWithExactBackup() throws Exception {
        Path file = directory.resolve("custom.json");
        String original = """
                {"defaultsVersion":"2.2.1","custom":{"keep":42},
                 "objectives":[{"type":"BIOME","biome":"#neoforge:is_snowy"}],
                 "requirements":{"conditions":[{"type":"BIOME","biome":"#neoforge:is_snowy"}]}}
                """;
        Files.writeString(file, original);
        var repaired = QuestBiomeTagMigration.read(file);
        assertEquals("#c:is_snowy", repaired.getAsJsonArray("objectives").get(0).getAsJsonObject().get("biome").getAsString());
        assertEquals("#c:is_snowy", repaired.getAsJsonObject("requirements").getAsJsonArray("conditions").get(0).getAsJsonObject().get("biome").getAsString());
        assertEquals(42, repaired.getAsJsonObject("custom").get("keep").getAsInt());
        assertEquals("2.2.1", repaired.get("defaultsVersion").getAsString());
        assertEquals(original, Files.readString(directory.resolve("custom.json.snowy-biome.bak")));
        assertEquals(repaired, JsonParser.parseString(Files.readString(file)));
        QuestBiomeTagMigration.read(file);
        try (var files = Files.list(directory)) { assertEquals(2, files.count()); }
    }

    @Test
    void preservesUnrelatedTagsAndMalformedFiles() throws Exception {
        Path unchanged = directory.resolve("unchanged.json");
        String original = "{\"type\":\"BIOME\",\"biome\":\"#example:is_snowy\",\"note\":\"#neoforge:is_snowy\"}";
        Files.writeString(unchanged, original);
        QuestBiomeTagMigration.read(unchanged);
        assertEquals(original, Files.readString(unchanged));
        Path malformed = directory.resolve("broken.json");
        Files.writeString(malformed, "{not-json");
        assertThrows(com.google.gson.JsonParseException.class, () -> QuestBiomeTagMigration.read(malformed));
        assertEquals("{not-json", Files.readString(malformed));
        try (var files = Files.list(directory)) { assertEquals(2, files.count()); }
    }
}
