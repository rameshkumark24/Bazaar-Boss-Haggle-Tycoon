package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;
import io.github.rameshkumark24.bazaarboss.logic.content.CategoryDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ComeBackTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Rarity;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The one parser for content (LLD §5): the game reads the built pack with it, and the validator checks the
 * sources with it, so they can't disagree. The sources are content/items.json, customers.json, rivals.json
 * (Phase 17), teasers.json (Phase 19), specials.json (Phase 20a), market.json and tuning.json; {@link #assemble}
 * joins their top-level keys into the pack document that tools:buildContent writes to
 * assets/content/pack.json, and {@link #read} reads that. Keys are exact, as in the save.
 */
public final class ContentPackReader {

    static final String[] PACK_KEYS = {"contentVersion", "bazaarSteps", "tuning", "categories", "clues", "items",
        "personalities", "customerTypes", "rivals", "teasers", "specials", "regulars"};

    private ContentPackReader() {
    }

    /** The pack from its seven sources, as the validator and the tests read it. */
    public static ContentPack fromSources(String items, String customers, String rivals, String teasers,
            String specials, String market, String tuning)
            throws ContentFormatException {
        return read(assemble(items, customers, rivals, teasers, specials, market, tuning));
    }

    /**
     * The pack document: the seven sources' top-level keys in one object, in the order {@link #PACK_KEYS} names
     * them. A key in two sources, or in none, is refused.
     */
    public static String assemble(String items, String customers, String rivals, String teasers,
            String specials, String market, String tuning)
            throws ContentFormatException {
        JsonValue pack = new JsonValue(JsonValue.ValueType.object);
        JsonValue[] sources = {parse(items, "items.json"), parse(customers, "customers.json"),
            parse(rivals, "rivals.json"), parse(teasers, "teasers.json"), parse(specials, "specials.json"),
            parse(market, "market.json"), parse(tuning, "tuning.json")};
        String[] names = {"items.json", "customers.json", "rivals.json", "teasers.json", "specials.json", "market.json",
            "tuning.json"};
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
            List<ClueDef> clues = new ArrayList<>();
            Map<String, ClueDef> cluesById = new HashMap<>();
            for (JsonValue clue = pack.array("clues").child(); clue != null; clue = clue.next()) {
                ClueDef def = clue(clue);
                if (cluesById.put(def.id(), def) != null) {
                    throw new ContentFormatException("two clues share the id " + def.id());
                }
                clues.add(def);
            }
            List<ItemDef> items = new ArrayList<>();
            for (JsonValue item = pack.array("items").child(); item != null; item = item.next()) {
                items.add(item(item, cluesById));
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
            List<RivalDef> rivals = new ArrayList<>();
            for (JsonValue rival = pack.array("rivals").child(); rival != null; rival = rival.next()) {
                rivals.add(rival(rival));
            }
            List<TeaserDef> teasers = new ArrayList<>();
            for (JsonValue teaser = pack.array("teasers").child(); teaser != null; teaser = teaser.next()) {
                teasers.add(teaser(teaser));
            }
            List<SpecialDef> specials = new ArrayList<>();
            for (JsonValue special = pack.array("specials").child(); special != null; special = special.next()) {
                specials.add(special(special));
            }
            List<RegularDef> regulars = new ArrayList<>();
            for (JsonValue regular = pack.array("regulars").child(); regular != null; regular = regular.next()) {
                regulars.add(regular(regular));
            }
            return new ContentPack(pack.intValue("contentVersion"), categories, clues, items, personalities, types,
                    rivals, teasers, specials, regulars, steps(pack.array("bazaarSteps")),
                    tuning(pack.object("tuning")));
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

    private static ClueDef clue(JsonValue value) throws SaveFormatException {
        JsonFields clue = JsonFields.of(value, "a clue", "id", "kind", "genuineLineId", "fakeLineId");
        String where = "clue " + clue.string("id");
        ClueDef.Kind kind = ClueDef.Kind.fromId(clue.string("kind"));
        if (kind == null) {
            throw new SaveFormatException(where + ": a clue's kind is weight, marks or wear, not " + clue.string("kind"));
        }
        return withWhere(where, () -> new ClueDef(clue.string("id"), kind, clue.string("genuineLineId"),
                clue.string("fakeLineId")));
    }

    private static ItemDef item(JsonValue value, Map<String, ClueDef> cluesById) throws SaveFormatException {
        JsonFields item = JsonFields.of(value, "an item", "id", "categoryId", "nameLineId", "rarity", "baseValue",
                "scrapValue", "conditionMin", "conditionMax", "fakeChanceBp", "clues", "artKit");
        String where = "item " + item.string("id");
        Rarity rarity = Rarity.fromId(item.string("rarity"));
        if (rarity == null) {
            throw new SaveFormatException(where + ": an item is common, uncommon or rare, not " + item.string("rarity"));
        }
        List<ClueDef> clues = new ArrayList<>();
        for (String clueId : JsonFields.strings(item.array("clues"), where + "'s clues")) {
            ClueDef clue = cluesById.get(clueId);
            if (clue == null) {
                throw new SaveFormatException(where + " names no known clue, " + clueId);
            }
            clues.add(clue);
        }
        return withWhere(where, () -> new ItemDef(item.string("id"), item.string("categoryId"),
                item.string("nameLineId"), item.longValue("baseValue"), item.longValue("scrapValue"),
                item.intValue("conditionMin"), item.intValue("conditionMax"), item.intValue("fakeChanceBp"), rarity,
                clues, item.string("artKit")));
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

    private static TeaserDef teaser(JsonValue value) throws SaveFormatException {
        JsonFields teaser = JsonFields.of(value, "a teaser", "id", "lineId", "customerTypeId", "wantsCategoryId",
                "bringsItemId");
        return new TeaserDef(teaser.string("id"), teaser.string("lineId"), teaser.string("customerTypeId"),
                teaser.nullableString("wantsCategoryId"), teaser.nullableString("bringsItemId"));
    }

    private static SpecialDef special(JsonValue value) throws SaveFormatException {
        JsonFields special = JsonFields.of(value, "a special", "id", "lineId", "lotCategoryId", "customerTypeId",
                "bringsItemId");
        return withWhere("special " + special.string("id"), () -> new SpecialDef(special.string("id"),
                special.string("lineId"), special.nullableString("lotCategoryId"),
                special.nullableString("customerTypeId"), special.nullableString("bringsItemId")));
    }

    private static RegularDef regular(JsonValue value) throws SaveFormatException {
        JsonFields regular = JsonFields.of(value, "a regular", "id", "customerTypeId", "nameLineId");
        return withWhere("regular " + regular.string("id"), () -> new RegularDef(regular.string("id"),
                regular.string("customerTypeId"), regular.string("nameLineId")));
    }

    private static RivalDef rival(JsonValue value) throws SaveFormatException {
        JsonFields rival = JsonFields.of(value, "a rival", "id", "nameLineId", "gender", "budgetMin", "budgetMax",
                "riskBp", "favouriteCategoryIds");
        Gender gender = Gender.fromId(rival.string("gender"));
        if (gender == null) {
            throw new SaveFormatException(rival.where("gender") + " is \"" + rival.string("gender") + "\", not m or f");
        }
        List<String> favourites = new ArrayList<>();
        for (JsonValue id = rival.array("favouriteCategoryIds").child(); id != null; id = id.next()) {
            if (!id.isString()) {
                throw new SaveFormatException(rival.where("favouriteCategoryIds") + " holds something that isn't an id");
            }
            favourites.add(id.asString());
        }
        return withWhere("rival " + rival.string("id"), () -> new RivalDef(rival.string("id"),
                rival.string("nameLineId"), gender, rival.longValue("budgetMin"), rival.longValue("budgetMax"),
                rival.intValue("riskBp"), favourites));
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
                "walkAwaySpreadBp", "rarityWeights", "godownLimit", "reputation", "goal", "stall", "auction", "floor",
                "comeBack");
        JsonFields comeBack = JsonFields.of(tuning.object("comeBack"), "tuning.comeBack", "welcomeGapDays",
                "starterItems", "starterPriceBp", "visitorOffBp", "regularEveryDays");
        JsonFields floor = JsonFields.of(tuning.object("floor"), "tuning.floor", "brokeBelow", "loan", "repayShareBp");
        JsonFields stall = JsonFields.of(tuning.object("stall"), "tuning.stall", "displaySlots", "shopDisplaySlots",
                "customersMin", "customersMax", "waitingAtOnce");
        JsonFields goal = JsonFields.of(tuning.object("goal"), "tuning.goal", "shopTarget", "giftHeadStartBp");
        JsonFields auction = JsonFields.of(tuning.object("auction"), "tuning.auction", "peekMs", "countdownMs",
                "lotMin", "lotMax", "peekShown", "bidSteps", "openingBp", "estimateErrorBp", "favouriteBp",
                "rivalWaitMinMs", "rivalWaitMaxMs");
        int[] bidStepInts = ints(auction.array("bidSteps"), "auction.bidSteps");
        long[] bidSteps = new long[bidStepInts.length];
        for (int i = 0; i < bidSteps.length; i++) {
            bidSteps[i] = bidStepInts[i];
        }
        JsonFields reputation = JsonFields.of(tuning.object("reputation"), "tuning.reputation", "start", "fairDeal",
                "badFaith", "patienceStep", "markupSwingBp");
        int[] conditionBp = ints(tuning.array("conditionBp"), "conditionBp");
        int[] rarityWeights = ints(tuning.array("rarityWeights"), "rarityWeights");
        return withWhere("tuning", () -> new Tuning(tuning.longValue("startingCash"), conditionBp,
                tuning.intValue("scrapMarginBp"), tuning.intValue("bohniBp"), tuning.intValue("walkAwaySpreadBp"),
                rarityWeights, tuning.intValue("godownLimit"),
                new Tuning.Reputation(reputation.intValue("start"), reputation.intValue("fairDeal"),
                        reputation.intValue("badFaith"), reputation.intValue("patienceStep"),
                        reputation.intValue("markupSwingBp")),
                new Tuning.Goal(goal.longValue("shopTarget"), goal.intValue("giftHeadStartBp")),
                new Tuning.Stall(stall.intValue("displaySlots"), stall.intValue("shopDisplaySlots"),
                        stall.intValue("customersMin"),
                        stall.intValue("customersMax"), stall.intValue("waitingAtOnce")),
                new Tuning.Auction(auction.intValue("peekMs"), auction.intValue("countdownMs"),
                        auction.intValue("lotMin"), auction.intValue("lotMax"), auction.intValue("peekShown"), bidSteps,
                        auction.intValue("openingBp"), auction.intValue("estimateErrorBp"),
                        auction.intValue("favouriteBp"), auction.intValue("rivalWaitMinMs"),
                        auction.intValue("rivalWaitMaxMs")),
                new Tuning.Floor(floor.longValue("brokeBelow"), floor.longValue("loan"),
                        floor.intValue("repayShareBp")),
                new ComeBackTuning(comeBack.intValue("welcomeGapDays"), comeBack.intValue("starterItems"),
                        comeBack.intValue("starterPriceBp"), comeBack.intValue("visitorOffBp"),
                        comeBack.intValue("regularEveryDays"))));
    }

    /** A tuning list of whole numbers, such as conditionBp. */
    private static int[] ints(JsonValue list, String name) throws SaveFormatException {
        int[] values = new int[list.size];
        int i = 0;
        for (JsonValue value = list.child(); value != null; value = value.next()) {
            if (!value.isLong()) {
                throw new SaveFormatException("a tuning " + name + " isn't a whole number");
            }
            values[i++] = JsonFields.checkedInt(value.asLong(), "tuning's " + name);
        }
        return values;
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
