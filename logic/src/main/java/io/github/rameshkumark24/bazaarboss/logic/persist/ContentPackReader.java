package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;
import io.github.rameshkumark24.bazaarboss.logic.content.CategoryDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The one parser for content (LLD §5): the game reads the built pack with it, and the validator checks the
 * sources with it, so they can't disagree. The sources are content/items.json, customers.json, market.json and
 * tuning.json; {@link #assemble} joins their top-level keys into the pack document that tools:buildContent
 * writes to assets/content/pack.json, and {@link #read} reads that. Keys are exact, as in the save.
 */
public final class ContentPackReader {

    static final String[] PACK_KEYS = {"contentVersion", "bazaarSteps", "tuning", "categories", "items",
        "personalities", "customerTypes"};

    private ContentPackReader() {
    }

    /** The pack from its four sources, as the validator and the tests read it. */
    public static ContentPack fromSources(String items, String customers, String market, String tuning)
            throws ContentFormatException {
        return read(assemble(items, customers, market, tuning));
    }

    /**
     * The pack document: the four sources' top-level keys in one object, in the order {@link #PACK_KEYS} names
     * them. A key in two sources, or in none, is refused.
     */
    public static String assemble(String items, String customers, String market, String tuning)
            throws ContentFormatException {
        JsonValue pack = new JsonValue(JsonValue.ValueType.object);
        JsonValue[] sources = {parse(items, "items.json"), parse(customers, "customers.json"),
            parse(market, "market.json"), parse(tuning, "tuning.json")};
        String[] names = {"items.json", "customers.json", "market.json", "tuning.json"};
        for (String key : PACK_KEYS) {
            JsonValue found = null;
            for (int i = 0; i < sources.length; i++) {
                JsonValue value = sources[i].get(key);
                if (value != null) {
                    if (found != null) {
                        throw new ContentFormatException("\"" + key + "\" is in two sources, one of them " + names[i]);
                    }
                    found = value;
                }
            }
            if (found == null) {
                throw new ContentFormatException("no source has \"" + key + "\"");
            }
            found.remove();
            pack.addChild(key, found);
        }
        for (int i = 0; i < sources.length; i++) {
            if (sources[i].child() != null) {
                throw new ContentFormatException(names[i] + " has an unknown \"" + sources[i].child().name() + "\"");
            }
        }
        return pack.toJson(JsonWriter.OutputType.json);
    }

    /** The pack from the built document: assets/content/pack.json. */
    public static ContentPack read(String packJson) throws ContentFormatException {
        try {
            JsonFields pack = JsonFields.of(parse(packJson, "pack.json"), "pack", PACK_KEYS);
            List<CategoryDef> categories = new ArrayList<>();
            for (JsonValue category = pack.array("categories").child(); category != null; category = category.next()) {
                categories.add(category(category));
            }
            List<ItemDef> items = new ArrayList<>();
            for (JsonValue item = pack.array("items").child(); item != null; item = item.next()) {
                items.add(item(item));
            }
            List<PersonalityDef> personalities = new ArrayList<>();
            for (JsonValue personality = pack.array("personalities").child(); personality != null;
                    personality = personality.next()) {
                personalities.add(personality(personality));
            }
            List<CustomerTypeDef> types = new ArrayList<>();
            for (JsonValue type = pack.array("customerTypes").child(); type != null; type = type.next()) {
                types.add(customerType(type));
            }
            return new ContentPack(pack.intValue("contentVersion"), categories, items, personalities, types,
                    steps(pack.array("bazaarSteps")), tuning(pack.object("tuning")));
        } catch (SaveFormatException e) {
            throw new ContentFormatException(e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            // The domain's own checks: a range, a reference, a duplicate. Content is data, so it's reported.
            throw new ContentFormatException(e.getMessage(), e);
        }
    }

    /**
     * The game's read of assets/content/pack.json. tools:buildContent wrote it after the validator passed it,
     * so a pack that doesn't read here is a bug, not a state to handle (LLD §4.2).
     */
    public static ContentPack readBuilt(String packJson) {
        try {
            return read(packJson);
        } catch (ContentFormatException e) {
            throw new IllegalStateException("the built content pack doesn't read: " + e.getMessage(), e);
        }
    }

    /** The game's read of assets/strings/&lt;voice&gt;.json: as {@link #readBuilt}, one that doesn't read is a bug. */
    public static Map<String, String> readBuiltStrings(String json) {
        try {
            return readStrings(json);
        } catch (ContentFormatException e) {
            throw new IllegalStateException("a built strings table doesn't read: " + e.getMessage(), e);
        }
    }

    /**
     * One voice's lines, from assets/strings/&lt;voice&gt;.json, which tools:buildContent writes: each line ID
     * with its text, in strings.csv's order.
     */
    public static Map<String, String> readStrings(String json) throws ContentFormatException {
        Map<String, String> lines = new LinkedHashMap<>();
        for (JsonValue line = parse(json, "a strings table").child(); line != null; line = line.next()) {
            if (!line.isString()) {
                throw new ContentFormatException("the line " + line.name() + " isn't text");
            }
            if (lines.put(line.name(), line.asString()) != null) {
                throw new ContentFormatException("the line " + line.name() + " is in the table twice");
            }
        }
        return lines;
    }

    private static CategoryDef category(JsonValue value) throws SaveFormatException {
        JsonFields category = JsonFields.of(value, "a category", "id", "nameLineId");
        return withWhere("category " + category.string("id"),
                () -> new CategoryDef(category.string("id"), category.string("nameLineId")));
    }

    private static ItemDef item(JsonValue value) throws SaveFormatException {
        JsonFields item = JsonFields.of(value, "an item", "id", "categoryId", "nameLineId", "baseValue", "scrapValue",
                "conditionMin", "conditionMax", "fakeChanceBp");
        String where = "item " + item.string("id");
        return withWhere(where, () -> new ItemDef(item.string("id"), item.string("categoryId"),
                item.string("nameLineId"), item.longValue("baseValue"), item.longValue("scrapValue"),
                item.intValue("conditionMin"), item.intValue("conditionMax"), item.intValue("fakeChanceBp")));
    }

    private static PersonalityDef personality(JsonValue value) throws SaveFormatException {
        JsonFields personality = JsonFields.of(value, "a personality", "id", "patienceStart", "params");
        SortedMap<String, Integer> params = new TreeMap<>();
        for (JsonValue param = personality.object("params").child(); param != null; param = param.next()) {
            if (!param.isLong()) {
                throw new SaveFormatException("personality " + personality.string("id") + "'s " + param.name()
                        + " isn't a whole number");
            }
            params.put(param.name(), JsonFields.checkedInt(param.asLong(),
                    "personality " + personality.string("id") + "'s " + param.name()));
        }
        return withWhere("personality " + personality.string("id"),
                () -> new PersonalityDef(personality.string("id"), personality.intValue("patienceStart"), params));
    }

    private static CustomerTypeDef customerType(JsonValue value) throws SaveFormatException {
        JsonFields type = JsonFields.of(value, "a customer type", "id", "personalityId", "nameLineId", "buys",
                "sells", "gender", "favouriteCategoryIds", "verdictBuyLineId", "verdictSellLineId");
        Gender gender = Gender.fromId(type.string("gender"));
        if (gender == null) {
            throw new SaveFormatException(type.where("gender") + " is \"" + type.string("gender") + "\", not m or f");
        }
        List<String> favourites = new ArrayList<>();
        for (JsonValue id = type.array("favouriteCategoryIds").child(); id != null; id = id.next()) {
            if (!id.isString()) {
                throw new SaveFormatException(type.where("favouriteCategoryIds") + " holds something that isn't an id");
            }
            favourites.add(id.asString());
        }
        return withWhere("customer type " + type.string("id"), () -> new CustomerTypeDef(type.string("id"),
                type.string("personalityId"), type.string("nameLineId"), type.bool("buys"), type.bool("sells"),
                gender, favourites, type.nullableString("verdictBuyLineId"), type.nullableString("verdictSellLineId")));
    }

    private static BazaarSteps steps(JsonValue list) throws SaveFormatException {
        List<Long> pairs = new ArrayList<>();
        for (JsonValue pair = list.child(); pair != null; pair = pair.next()) {
            if (!pair.isArray() || pair.size != 2 || !pair.get(0).isLong() || !pair.get(1).isLong()) {
                throw new SaveFormatException("a bazaar step isn't a pair of whole numbers, [from, step]");
            }
            pairs.add(pair.get(0).asLong());
            pairs.add(pair.get(1).asLong());
        }
        long[] flat = new long[pairs.size()];
        for (int i = 0; i < flat.length; i++) {
            flat[i] = pairs.get(i);
        }
        return withWhere("the bazaar steps", () -> BazaarSteps.of(flat));
    }

    private static Tuning tuning(JsonValue value) throws SaveFormatException {
        JsonFields tuning = JsonFields.of(value, "tuning", "startingCash", "conditionBp", "scrapMarginBp", "bohniBp",
                "walkAwaySpreadBp", "reputation", "goal", "stall");
        JsonFields stall = JsonFields.of(tuning.object("stall"), "tuning.stall", "displaySlots", "customersMin",
                "customersMax", "waitingAtOnce");
        JsonFields goal = JsonFields.of(tuning.object("goal"), "tuning.goal", "shopTarget", "giftHeadStartBp");
        JsonFields reputation = JsonFields.of(tuning.object("reputation"), "tuning.reputation", "start", "fairDeal",
                "badFaith", "patienceStep", "markupSwingBp");
        JsonValue list = tuning.array("conditionBp");
        int[] conditionBp = new int[list.size];
        int i = 0;
        for (JsonValue bp = list.child(); bp != null; bp = bp.next()) {
            if (!bp.isLong()) {
                throw new SaveFormatException("a tuning conditionBp isn't a whole number");
            }
            conditionBp[i++] = JsonFields.checkedInt(bp.asLong(), "tuning's conditionBp");
        }
        return withWhere("tuning", () -> new Tuning(tuning.longValue("startingCash"), conditionBp,
                tuning.intValue("scrapMarginBp"), tuning.intValue("bohniBp"), tuning.intValue("walkAwaySpreadBp"),
                new Tuning.Reputation(reputation.intValue("start"), reputation.intValue("fairDeal"),
                        reputation.intValue("badFaith"), reputation.intValue("patienceStep"),
                        reputation.intValue("markupSwingBp")),
                new Tuning.Goal(goal.longValue("shopTarget"), goal.intValue("giftHeadStartBp")),
                new Tuning.Stall(stall.intValue("displaySlots"), stall.intValue("customersMin"),
                        stall.intValue("customersMax"), stall.intValue("waitingAtOnce"))));
    }

    private static JsonValue parse(String json, String name) throws ContentFormatException {
        try {
            JsonValue value = new JsonReader().parse(json);
            if (value == null || !value.isObject()) {
                throw new ContentFormatException(name + " isn't a JSON object");
            }
            return value;
        } catch (SerializationException e) {
            throw new ContentFormatException(name + " isn't valid JSON: " + e.getMessage(), e);
        }
    }

    /** A domain check that failed, with where it failed in front. */
    private static <T> T withWhere(String where, Builder<T> builder) throws SaveFormatException {
        try {
            return builder.build();
        } catch (IllegalArgumentException e) {
            throw new SaveFormatException(where + ": " + e.getMessage(), e);
        }
    }

    private interface Builder<T> {
        T build() throws SaveFormatException;
    }
}
