# XenoNPC guide for the extended DragonMineZ API

## Status and versions

Implementation guide only: no XenoPixels bridge/editor code or dependency jars were changed for this document. DMZ feature source is lueefr Hotfix 37 (`9c41c0cf42508b616659332cf7133daddc35a4f4`), integrated with our NeoForge/Ragnarok compatibility layer. Credit: [lueefr](https://github.com/lueefr/dragonminez), GPL-3.0; retain original DragonMineZ and Ragnarok notices.

XenoPixels reference: `C:/Users/Admin/.grok/worktrees/dragonminez/XenoPixelsNetwork_qwen`, inspected 2026-12-14. That worktree has unrelated uncommitted changes and remains untouched. Source evidence is distinct from runtime verification. Before implementation, recheck the current editor and exact released DMZ jar with javap; this worktree is pinned to an older DMZ dependency.

Update `libs/dragonminez-2.2.1.jar` and `dragonminez_sha256` together only in a later authorized XenoPixels change. Compile and server/client runtime must use the same DMZ feature release; the fixes-only jar does not expose these APIs. An audit script still expecting 2.1.3 is stale relative to the repository AGENTS contract; do not downgrade to satisfy it.

Use the feature release tagged `1.21.1-v2.2.1-lueefr-hotfix-37` from this fork. The mod version and jar filename remain 2.2.1, so record the release tag and SHA-256 when pinning the dependency. Its network revision 25 requires matching feature jars on client and server; the fixes-only tag is a separate build.

## Verified editor and bridge ownership

- Native editor: `net.bullettrain.xenopixelsmod.client.npc.XenoNpcEditorScreen`; its page routing includes DMZ, skills, techniques, forms, attacks and appearance.
- Appearance editor: `XenoNpcAppearanceScreen`, currently divided into Body, Face and Hair / Aura.
- Existing native profile: `compat.npc.NpcDmzAppearance`, schema 4, with OFF/OVERLAY/FULL rendering modes. Combat/form state is owned separately by `NpcCombatProfile`.
- Existing quest bridge: `npc.dialog.DmzNpcQuestBridge.open(ServerPlayer, Entity, String npcId)`. It expects a native DMZ NPC id, not a quest id.
- Published XenoPixels entry points include `api.dmz.DmzAccess`, `DmzAppearance`, `DmzForms` and `DmzSync`. External addons must use published `api/**` and `AddonNetwork`, not internal editor/profile classes.
- Preserve native XenoNPC entities and data ownership. DMZ CustomNpcRegistry is a different NPC backend; expose explicit import/reference actions rather than replacing or double-spawning native NPCs.

## Creator controls and feature mapping

These are proposed controls and bridge responsibilities, not claims that the existing editor already implements them.

| API family | Creator controls | Authority and integration |
|---|---|---|
| Content completion | Conditions: completion-id selector, count field, preview; dialogue reward: Record completion | Operate on the interacting ServerPlayer. NPCs are not fake players. Persist through DMZ completion APIs and consume events without replaying rewards on reload. |
| Form access / variants / use history | Forms: registered form/group selectors, availability preview, activation rules and refusal preview | Use DMZ checks and live definitions. Separate purchase, unlock and use conditions; NPC activation needs a verified native-NPC adapter when the DMZ method requires player StatsData. |
| Hair / appearance / composition | Appearance: body/face/hair/aura selectors, colors, textures, composition rules and preview; body/cape controls where supported | Extend the native appearance model additively. Player-only renderer/body APIs require a dedicated NPC rendering adapter; do not advertise direct support until verified. Keep cosmetics separate from gameplay armor. |
| Custom NPC registry / visuals / services | Services: registered DMZ definition selector; dialogue, skill, shop and quest action editors | Validate identifiers on the server. Preserve the selected native or DMZ backend. Route quest opening to the NPC that actually owns the service and recheck prices, range and permissions when executing. |
| Conditions / properties / rewards | Rules: Add condition, property/operator/value inputs; Add reward/action; validation and target preview | Registered/allow-listed definitions only. Distinguish NPC-local state from interacting-player and world state. DMZ performs gameplay validation and rewards. |
| Runtime meters / dynamic values / event rules | Runtime: meter and event selectors, bounded numeric fields, expression editor, read-only live values | Use the imported typed expression/event system. Expose validated edits and transactions, not direct client mutation of stats. |
| Attack state / reaction windows | Combat: attack-phase selector, timing/cost fields, response policies and action preview | Server owns timing, target validity, resource costs, cooldowns and collision. Use native NPC attack execution and verify the DMZ API supports that actor type. |
| Lua bindings / programs | Scripts: bounded server-script presets, binding/reference browser, validation and diagnostics | Keep the existing XenoNPC script engine separate from DMZ Lua. No client-side script execution or command-permission elevation. Integrate only documented server bindings with their existing budgets. |
| Translations | All pages: translation-key picker, localized preview and literal-label option where available | Resolve locale on the receiving client; do not reference client language classes from common/server data. |

## Coverage rules: all APIs, appropriate controls

The inventory below is exhaustive for the pinned source public API directory. Read/query helpers should normally back previews, selectors or diagnostics; they do not each need a mutation button. Events are subscription hooks. For each method, implementation must record one status: direct binding, bridge required, player-only, server-global, or diagnostics-only, with a verified actor type and source/artifact reference. No API may silently disappear from the implementation checklist.

Global wishes, worldgen, global overcharge limits and server Lua policies are not per-NPC fields. Present read-only context or a separately permissioned server-settings entry. Do not claim an NPC-local override unless the compiled API actually provides one.

## Public API inventory

Signatures below are taken from the pinned source. For release consumption, verify them against the integrated jar and update this table if adaptation changes a signature. Methods inherited from Minecraft/NeoForge are not redefined here.

### `com.dragonminez.api.content.ContentCompletedEvent`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/content/ContentCompletedEvent.java)

- `public ServerPlayer getPlayer()`
- `public String getContentId()`
- `public String getKind()`
- `public int getTimesCompleted()`
- `public boolean isFirstCompletion()`

### `com.dragonminez.api.content.ContentCompletionApi`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/content/ContentCompletionApi.java)

- `public static int complete(ServerPlayer player, String contentId, String kind)`
- `public static void afterCommit(ServerPlayer player,net.neoforged.bus.api.Event event)`
- `public static boolean hasCompleted(ServerPlayer player, String contentId)`
- `public static String questContentId(String questKey)`
- `public static void questCompleted(ServerPlayer player, String questKey)`

### `com.dragonminez.api.content.ContentProgress`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/content/ContentProgress.java)

- `public static String requireId(String id)`
- `public boolean hasCompleted(String id)`
- `public int count(String id)`
- `public long revision()`
- `public Map<String, Integer> snapshot()`
- `public CompoundTag save()`
- `public void load(CompoundTag tag)`
- `public void copyFrom(ContentProgress other)`

### `com.dragonminez.api.forms.FormAccess`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormAccess.java)

- `public static List<Component> missing(StatsData data, String group, String form, boolean stack)`
- `public static boolean allow(StatsData data, String group, String form, boolean stack, boolean forced)`
- `public static Component name(StatsData data, String ref)`
- `public static Integer color(StatsData data,String ref)`
- `public static Integer colorForKey(StatsData data,String key)`
- `public static boolean isMasteryNotice(Component message)`
- `public static Component coloredNames(Component message,StatsData data)`
- `public static Component join(List<Component> lines)`
- `public static void notice(ServerPlayer player,Component reason,Integer color)`

### `com.dragonminez.api.forms.FormCompositionResolver`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormCompositionResolver.java)

- `public record Multipliers(double str, double skp, double stm, double def, double vit, double pwr, double ene, double speed)`
- `public Multipliers multiply(Multipliers b)`
- `public Multipliers add(Multipliers b)`
- `public Multipliers requirePositive()`
- `public Multipliers requireNonnegative()`
- `public double score()`
- `public record Definition(String id, String baseForm, String inheritsMultipliersFrom, Multipliers multipliers, String mode)`
- `public record PlayerState(long revision, String current, String currentAnchor, Set<String> unlocked, Map<String, Multipliers> masteryAdjustedLocalMultipliers)`
- `public synchronized void reload(Collection<Definition> definitions)`
- `public void updatePlayer(UUID player, PlayerState state)`
- `public void removePlayer(UUID player)`
- `public Multipliers resolve(UUID player, String formId)`

### `com.dragonminez.api.forms.FormCompositionRuntime`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormCompositionRuntime.java)

- `public static boolean usesCurrent(StatsData data, String group, String form)`
- `public static boolean isComposed(FormConfig.FormData form)`
- `public double multiplier(StatsData data, String group, FormConfig.FormData form, String stat)`
- `public static Definition definition(String group, FormConfig.FormData form)`

### `com.dragonminez.api.forms.FormHair`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormHair.java)

- `public static Map<String,FormConfig.FormData> editable(String race)`
- `public static FormConfig.FormData get(String race,String id)`
- `public static net.minecraft.network.chat.Component name(String race,String id)`

### `com.dragonminez.api.forms.FormHistory`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormHistory.java)

- `public int count(String race,String form)`
- `public boolean used(String race,String form)`
- `public boolean first(String race,String form)`
- `public long revision()`
- `public boolean update(String channel,String race,String form)`
- `public void resume(String channel,String race,String form)`
- `public CompoundTag save()`
- `public void load(CompoundTag tag)`
- `public void copyFrom(FormHistory other)`

### `com.dragonminez.api.forms.FormUseTracker`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormUseTracker.java)

- `public static void tick(PlayerTickEvent.Post event)`
- `public static void update(ServerPlayer player,StatsData data)`

### `com.dragonminez.api.forms.FormUsedEvent`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormUsedEvent.java)

- `public ServerPlayer getPlayer()`
- `public String getForm()`
- `public boolean isFirst()`

### `com.dragonminez.api.forms.FormVariants`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormVariants.java)

- `public record Ref(String group,String form)`
- `public String key()`
- `public static Ref resolve(StatsData data,String group,String form)`
- `public static Ref slot(StatsData data,String group,String form)`
- `public static boolean hidden(StatsData data,String group,String form)`
- `public static boolean blocked(StatsData data,String group,String form)`
- `public static boolean granted(StatsData data,String group,String form)`
- `public static FormConfig.FormData data(StatsData data,String group,String form,boolean stack)`
- `public static FormConfig.FormData project(StatsData data,String group,FormConfig.FormData source,boolean stack)`

### `com.dragonminez.api.forms.FormVisuals`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/FormVisuals.java)

- `public static void registerPart(String id,Set<String> bones)`
- `public static Map<String,Set<String>> parts()`
- `public static void validate(JsonObject visual)`
- `public static JsonObject resolve(StatsData data)`
- `public static boolean flag(StatsData data,String name,boolean fallback)`
- `public static boolean sealed(StatsData data)`
- `public static float[] color(StatsData data,String name,float[] fallback)`
- `public static float[] rgb(String color)`
- `public static JsonElement part(StatsData data,String bone)`
- `public static float[] pose(JsonObject value,Map<String,Double> numbers)`

### `com.dragonminez.api.forms.VisualValue`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/forms/VisualValue.java)

- `public static void validate(JsonElement value)`
- `public static double evaluate(JsonElement value, Map<String,Double> numbers, double fallback, double minimum, double maximum)`

### `com.dragonminez.api.lang.ConfigTranslations`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/lang/ConfigTranslations.java)

- `public synchronized void reload(Path languageDirectory) throws IOException`
- `public static String requireLocale(String locale)`
- `public static Map<String, String> parse(String json)`
- `public synchronized void replaceRemote(Map<String, Map<String, String>> translations)`
- `public void clearRemote()`
- `public void recordMissing(String locale,String key)`
- `public Map<String,Set<String>> missingSnapshot()`
- `public long revision()`
- `public Map<String, Map<String, String>> localSnapshot()`
- `public String find(String locale, String key)`
- `public String translate(String locale, String key)`
- `public static net.minecraft.network.chat.MutableComponent text(String key)`

### `com.dragonminez.api.npc.CustomNpcApi`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/npc/CustomNpcApi.java)

- `public static CustomNpcEntity spawn(ServerLevel level, String id, double x, double y, double z, float yaw)`

### `com.dragonminez.api.npc.CustomNpcHair`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/npc/CustomNpcHair.java)

- `public static String normalizeCode(String code)`
- `public static CustomHair resolveCode(String code, String hairType)`

### `com.dragonminez.api.npc.CustomNpcRegistry`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/npc/CustomNpcRegistry.java)

- `public record Trade(String item, int count, int price)`
- `public record Offers(List<String> skills, List<String> quests, List<Trade> shop)`
- `public record Definition(String id, String baseTexture, Map<String, String> armor, String hairType, @com.google.gson.annotations.SerializedName(value="forcedHairCode", alternate={"hairCode"})`
- `public record Placement(String npc, String dimension, double x, double y, double z, float yaw)`
- `public static String toJson(Definition definition)`
- `public static Definition fromJson(String json)`
- `public long revision()`
- `public synchronized void reload(Path configRoot) throws IOException`
- `public Optional<Definition> get(String id)`
- `public Map<String, Definition> definitions()`
- `public Map<String, Placement> placements()`

### `com.dragonminez.api.npc.CustomNpcServices`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/npc/CustomNpcServices.java)

- `public static boolean purchase(ServerPlayer player, CustomNpcEntity npc, int offerIndex)`

### `com.dragonminez.api.npc.CustomNpcVisuals`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/npc/CustomNpcVisuals.java)

- `public record Base(ResourceLocation model, ResourceLocation texture)`
- `public static void register(String id, String model, String texture)`
- `public static Base get(String id)`
- `public static ResourceLocation texture(String name)`
- `public static Map<String, Base> bases()`

### `com.dragonminez.api.rules.Conditions`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/rules/Conditions.java)

- `public record Context(StatsData data, String form)`
- `public static boolean ready()`
- `public static void finishRegistration()`
- `public static void register(String key, Type type)`
- `public void validate(JsonElement value)`
- `public boolean test(Context context, JsonElement value)`
- `public Component describe(JsonElement value)`
- `public Component describe(Context context, JsonElement value)`
- `public static void validate(JsonObject conditions)`
- `public static boolean test(Context context, JsonObject conditions)`
- `public static Component describe(Context context,JsonObject conditions)`
- `public static List<Component> missing(Context context, JsonObject conditions)`
- `public static double mastery(StatsData data,String ref)`
- `public static String[] form(String ref)`
- `public static void id(String id)`
- `public static void positive(double value)`

### `com.dragonminez.api.rules.PropertyCondition`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/rules/PropertyCondition.java)

- `public static void validate(JsonElement value)`
- `public static net.minecraft.network.chat.Component describe(JsonElement condition)`
- `public static boolean test(Conditions.Context context,JsonElement condition)`

### `com.dragonminez.api.rules.Rewards`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/rules/Rewards.java)

- `public ServerPlayer getPlayer()`
- `public String getContent()`
- `public JsonObject getReward()`
- `public static void register(String key,Type type)`
- `public void validate(JsonElement v)`
- `public void apply(ServerPlayer p,StatsData d,JsonElement v)`
- `public static void validate(JsonObject reward)`
- `public static void apply(ServerPlayer player,StatsData data,String content,List<JsonObject> rewards)`

### `com.dragonminez.api.runtime.AttackState`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/runtime/AttackState.java)

- `public Phase phase()`
- `public String technique()`
- `public void start(String id)`
- `public void release(String id, double percent, int duration, int rest)`
- `public void cancel()`
- `public boolean tick(boolean charging, String id, double percent)`
- `public Map<String, Double> numbers()`
- `public void view(Map<String, Double> values)`

### `com.dragonminez.api.runtime.DynamicValue`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/runtime/DynamicValue.java)

- `public double evaluate(Map<String, Double> context)`
- `public Set<String> dependencies()`

### `com.dragonminez.api.runtime.EventRules`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/runtime/EventRules.java)

- `public record Context(String event, Map<String, Double> values, Map<String, Boolean> flags)`
- `public Map<String, Set<String>> sources()`
- `public MeterState.Definition definition(String id)`
- `public Set<String> meters()`
- `public boolean empty()`
- `public MeterState create()`
- `public static EventRules compile(JsonObject json, Compiler compiler)`
- `public void dispatch(MeterState state, Context event)`
- `public record Change(String meter, boolean additive, double value)`
- `public void adjust(MeterState state, List<Change> actions)`

### `com.dragonminez.api.runtime.MeterState`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/runtime/MeterState.java)

- `public record Definition(double initial, double minimum, double maximum, double decay, Scope scope)`
- `public double value(String id)`
- `public void set(String id, double value)`
- `public void add(String id, double amount)`
- `public void reset(Scope scope)`
- `public Map<String, Double> snapshot()`
- `public void tick()`
- `public void restore(Map<String, Double> snapshot)`
- `public JsonObject save()`
- `public void load(JsonObject saved)`

### `com.dragonminez.api.runtime.ReactionWindow`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/runtime/ReactionWindow.java)

- `public void clear()`
- `public boolean attempt(UUID projectile, String rule, long tick, int interval)`

### `com.dragonminez.api.script.LuaBindings`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/script/LuaBindings.java)

- `public static String declarations()`
- `public static Path write(Path directory) throws IOException`
- `public static void main(String[] args) throws IOException`

### `com.dragonminez.api.script.LuaProgram`

[Source](https://github.com/lueefr/dragonminez/blob/9c41c0cf42508b616659332cf7133daddc35a4f4/src/main/java/com/dragonminez/api/script/LuaProgram.java)

- `public record Change(String meter, boolean additive, double value)`
- `public record Batch(List<Change> meters, List<com.google.gson.JsonObject> rewards)`
- `public List<com.google.gson.JsonObject> content()`
- `public List<Change> evaluate(String event, Map<String, Double> values)`
- `public Batch evaluateBatch(String event, Map<String, Double> values)`
- `public Batch evaluateBatch(String event, Map<String, Double> values, Map<String, Boolean> flags)`
- `public void onCall(LuaFunction function)`
- `public void onCall(LuaClosure closure, Varargs args, LuaValue[] stack)`
- `public void onReturn()`
- `public void onInstruction(int pc, Varargs args, int top)`

## Bridge data flow and implementation order

1. Pin and verify the integrated DMZ jar and checksum; inspect bytecode and optional-mod classloading on client and dedicated server.
2. Extend the maintained XenoPixels public DMZ facade where capabilities are absent. Keep GPL-derived implementations in the existing separate GPL module; the proprietary main mod calls supported APIs and must not receive copied Ragnarok implementations.
3. Extend native NPC profile serialization with versioned additive fields, conservative defaults and unknown-field preservation. Keep existing schemas and packet IDs readable.
4. Add creator controls using the current EditorRow/page system and appearance editor patterns. Preserve existing buttons, navigation, GUI scaling, focus, narration and translated labels.
5. Save as a validated server request: check editor permission, NPC identity/ownership, field whitelist, ranges, namespaced IDs and current definitions; apply transactionally, then acknowledge and refresh. Rejected edits retain prior state.
6. Bind native spawn/load/tick/interact/combat events to the appropriate adapter. Completion, wishes and player progression act on real players; never turn an NPC into a synthetic player for convenience.
7. Test create, edit, cancel, save, reopen, clone, export/import, chunk reload and server restart. Verify multiplayer synchronization, permission rejection and DMZ-absent handling if optional.

## Acceptance checklist

- Every API/type above is assigned a status and an editor/bridge owner, including read-only/event/global APIs.
- Controls use live registered choices; invalid values cannot corrupt an NPC or grant player progression.
- NPC appearance, forms, techniques, services, rules, meters and scripts persist and synchronize through their owners.
- Existing native NPCs and DMZ/player saves keep working after migration; malformed files are preserved with actionable diagnostics.
- Build/test, server distribution, standalone API example addon, and fresh dedicated-server/client evidence are required for the later XenoPixels implementation. Compilation alone does not prove gameplay or rendering.
- This task creates the guide only; none of those XenoNPC runtime acceptance checks are claimed as completed.
