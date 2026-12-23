package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The read-only content (TRD §4.4). List order is the canonical order; the maps are for lookups only, never
 * iterated, so nothing depends on hash order (TRD §4.3).
 */
public final class ContentPack {

    private static final Pattern ID = Pattern.compile("[a-z][a-z0-9_]{1,39}");
    /** How many rivals bid at each auction in v1 (PRD §7.6). */
    public static final int RIVALS_PER_AUCTION = 2;

    private final int contentVersion;
    private final List<CategoryDef> categories;
    private final List<ClueDef> clues;
    private final List<ItemDef> items;
    private final List<PersonalityDef> personalities;
    private final List<CustomerTypeDef> customerTypes;
    private final List<RivalDef> rivals;
    private final List<TeaserDef> teasers;
    private final List<SpecialDef> specials;
    private final List<RegularDef> regulars;
    private final BazaarSteps steps;
    private final Tuning tuning;
    private final Map<String, CategoryDef> categoriesById = new HashMap<>();
    private final Map<String, ItemDef> itemsById = new HashMap<>();
    private final Map<String, PersonalityDef> personalitiesById = new HashMap<>();
    private final Map<String, CustomerTypeDef> customerTypesById = new HashMap<>();
    private final Map<String, RivalDef> rivalsById = new HashMap<>();
    private final Map<String, TeaserDef> teasersById = new HashMap<>();
    private final Map<String, RegularDef> regularsById = new HashMap<>();

    public ContentPack(int contentVersion, List<CategoryDef> categories, List<ClueDef> clues, List<ItemDef> items,
            List<PersonalityDef> personalities, List<CustomerTypeDef> customerTypes, List<RivalDef> rivals,
            List<TeaserDef> teasers, List<SpecialDef> specials, List<RegularDef> regulars, BazaarSteps steps,
            Tuning tuning) {
        Check.arg(contentVersion >= 1, "the content version starts at 1");
        Check.arg(!categories.isEmpty() && !items.isEmpty() && !personalities.isEmpty() && !customerTypes.isEmpty(),
                "a pack's lists are never empty");
        Check.arg(rivals.size() >= RIVALS_PER_AUCTION, "an auction has " + RIVALS_PER_AUCTION
                + " rivals (PRD §7.6), and the pack has " + rivals.size());
        this.contentVersion = contentVersion;
        this.categories = Collections.unmodifiableList(new ArrayList<>(categories));
        this.clues = Collections.unmodifiableList(new ArrayList<>(clues));
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.personalities = Collections.unmodifiableList(new ArrayList<>(personalities));
        this.customerTypes = Collections.unmodifiableList(new ArrayList<>(customerTypes));
        this.rivals = Collections.unmodifiableList(new ArrayList<>(rivals));
        this.teasers = Collections.unmodifiableList(new ArrayList<>(teasers));
        this.specials = Collections.unmodifiableList(new ArrayList<>(specials));
        this.regulars = Collections.unmodifiableList(new ArrayList<>(regulars));
        this.steps = steps;
        this.tuning = tuning;
        indexItems();
        indexPeople();
        Check.arg(!sellers().isEmpty(), "no customer type sells, and a game opens with a walk-in seller (PRD F1):"
                + " give one \"sells\": true");
        checkTeasers();
        checkSpecials();
        checkRegulars();
    }

    /** The categories, the clues and the items by ID: each ID once, each item's own in the pack, and no clue unused. */
    private void indexItems() {
        for (CategoryDef category : categories) {
            Check.arg(categoriesById.put(category.id(), category) == null, "two categories share the id " + category.id());
        }
        Map<String, ClueDef> cluesById = new HashMap<>();
        for (ClueDef clue : clues) {
            Check.arg(cluesById.put(clue.id(), clue) == null, "two clues share the id " + clue.id());
        }
        Set<String> cluesUsed = new HashSet<>();
        for (ItemDef item : items) {
            Check.arg(itemsById.put(item.id(), item) == null, "two items share the id " + item.id());
            for (ClueDef clue : item.clues()) {
                Check.arg(cluesById.get(clue.id()) == clue, "item " + item.id() + " has a clue not in the pack, " + clue.id());
                cluesUsed.add(clue.id());
            }
            Check.arg(categoriesById.containsKey(item.categoryId()), "item " + item.id() + " names no known category, "
                    + item.categoryId());
        }
        for (ClueDef clue : clues) {
            Check.arg(cluesUsed.contains(clue.id()), "no item has the clue " + clue.id() + ": use it, or take it out");
        }
    }

    /** The personalities, the customer types and the rivals by ID: each ID once, and what each names is in the pack. */
    private void indexPeople() {
        for (PersonalityDef personality : personalities) {
            Check.arg(personalitiesById.put(personality.id(), personality) == null, "two personalities share " + personality.id());
        }
        for (CustomerTypeDef type : customerTypes) {
            Check.arg(customerTypesById.put(type.id(), type) == null, "two customer types share " + type.id());
            Check.arg(personalitiesById.containsKey(type.personalityId()), type.id() + " names no known personality");
            for (String categoryId : type.favouriteCategoryIds()) {
                Check.arg(categoriesById.containsKey(categoryId), type.id() + " loves no known category, " + categoryId);
            }
        }
        for (RivalDef rival : rivals) {
            Check.arg(rivalsById.put(rival.id(), rival) == null, "two rivals share " + rival.id());
            for (String categoryId : rival.favouriteCategoryIds()) {
                Check.arg(categoriesById.containsKey(categoryId), rival.id() + " loves no known category, " + categoryId);
            }
        }
    }

    /**
     * Each teaser can come true (DR27): its customer trades the way it says, and what it names is in the pack. One at
     * least brings something, since a player with nothing to sell can be promised only a seller.
     */
    private void checkTeasers() {
        boolean brings = false;
        for (TeaserDef teaser : teasers) {
            Check.arg(teasersById.put(teaser.id(), teaser) == null, "two teasers share the id " + teaser.id());
            CustomerTypeDef type = customerTypesById.get(teaser.customerTypeId());
            Check.arg(type != null, "teaser " + teaser.id() + " names no known customer type, " + teaser.customerTypeId());
            if (teaser.wants()) {
                Check.arg(type.buys(), "teaser " + teaser.id() + " has " + type.id() + " buying, and they only sell");
                Check.arg(categoriesById.containsKey(teaser.wantsCategoryId()), "teaser " + teaser.id()
                        + " wants no known category, " + teaser.wantsCategoryId());
            } else {
                Check.arg(type.sells(), "teaser " + teaser.id() + " has " + type.id() + " selling, and they only buy");
                Check.arg(itemsById.containsKey(teaser.bringsItemId()), "teaser " + teaser.id()
                        + " brings no known item, " + teaser.bringsItemId());
                brings = true;
            }
        }
        Check.arg(brings, "no teaser brings an item, and the first evening may have nothing to sell (DR27)");
    }

    /** Each special can happen whatever the player has (DR26): its lot has items to hold, or its visitor sells. */
    private void checkSpecials() {
        Check.arg(!specials.isEmpty(), "each calendar day has a special (F6 AC4), and the pack has none");
        Set<String> ids = new HashSet<>();
        for (SpecialDef special : specials) {
            Check.arg(ids.add(special.id()), "two specials share the id " + special.id());
            if (special.lot()) {
                Check.arg(!itemsOf(special.lotCategoryId()).isEmpty(), "special " + special.id()
                        + " is a lot of a category with no items, " + special.lotCategoryId());
            } else {
                CustomerTypeDef type = customerTypesById.get(special.customerTypeId());
                Check.arg(type != null, "special " + special.id() + " names no known customer type, "
                        + special.customerTypeId());
                Check.arg(type.sells(), "special " + special.id() + " has " + type.id()
                        + " selling, and they only buy");
                Check.arg(itemsById.containsKey(special.bringsItemId()), "special " + special.id()
                        + " brings no known item, " + special.bringsItemId());
            }
        }
    }

    /** At most one regular of a customer type: the first of that type who comes is them (F3). */
    private void checkRegulars() {
        Set<String> types = new HashSet<>();
        for (RegularDef regular : regulars) {
            Check.arg(regularsById.put(regular.id(), regular) == null, "two regulars share the id " + regular.id());
            Check.arg(customerTypesById.containsKey(regular.customerTypeId()), "regular " + regular.id()
                    + " names no known customer type, " + regular.customerTypeId());
            Check.arg(types.add(regular.customerTypeId()), "two regulars are of the type " + regular.customerTypeId());
        }
    }

    /** A permanent content id: lowercase, 2–40 characters (TRD §4.2). */
    public static boolean isValidId(String id) {
        return id != null && ID.matcher(id).matches();
    }

    public int contentVersion() {
        return contentVersion;
    }

    public List<CategoryDef> categories() {
        return categories;
    }

    /** The clue pool, in content's order; each item names 2–3 of them (Phase 15). */
    public List<ClueDef> clues() {
        return clues;
    }

    public List<ItemDef> items() {
        return items;
    }

    public List<PersonalityDef> personalities() {
        return personalities;
    }

    public List<CustomerTypeDef> customerTypes() {
        return customerTypes;
    }

    /** The rival dealers, in content order (PRD F5). */
    public List<RivalDef> rivals() {
        return rivals;
    }

    public RivalDef rival(String id) {
        RivalDef rival = rivalsById.get(id);
        Check.arg(rival != null, "no rival " + id + " in this pack");
        return rival;
    }

    public boolean hasRival(String id) {
        return rivalsById.containsKey(id);
    }

    /** Tomorrow's teasers, in content order (DR27). */
    public List<TeaserDef> teasers() {
        return teasers;
    }

    /** The teaser with this id, or null: none is pending, or this pack no longer has it. */
    public TeaserDef teaser(String id) {
        return id == null ? null : teasersById.get(id);
    }

    /** What a calendar day can bring, in the order the days bring them (DR26). */
    public List<SpecialDef> specials() {
        return specials;
    }

    /** The customers who come back and remember (F3), in content order. */
    public List<RegularDef> regulars() {
        return regulars;
    }

    /** The regular with this id, or null: it's nobody's, or this pack doesn't have them. */
    public RegularDef regular(String id) {
        return id == null ? null : regularsById.get(id);
    }

    /** The items of this category, in content order: what a themed lot is drawn from. */
    public List<ItemDef> itemsOf(String categoryId) {
        List<ItemDef> of = new ArrayList<>();
        for (ItemDef item : items) {
            if (item.categoryId().equals(categoryId)) {
                of.add(item);
            }
        }
        return of;
    }

    public BazaarSteps steps() {
        return steps;
    }

    public Tuning tuning() {
        return tuning;
    }

    public CategoryDef category(String id) {
        CategoryDef category = categoriesById.get(id);
        Check.state(category != null, "no category " + id + " in content version " + contentVersion);
        return category;
    }

    public ItemDef item(String id) {
        ItemDef item = itemsById.get(id);
        Check.state(item != null, "no item " + id + " in content version " + contentVersion);
        return item;
    }

    public PersonalityDef personality(String id) {
        PersonalityDef personality = personalitiesById.get(id);
        Check.state(personality != null, "no personality " + id + " in content version " + contentVersion);
        return personality;
    }

    public CustomerTypeDef customerType(String id) {
        CustomerTypeDef type = customerTypesById.get(id);
        Check.state(type != null, "no customer type " + id + " in content version " + contentVersion);
        return type;
    }

    /** Whether this pack knows an item: a save naming one it doesn't is from newer content. */
    public boolean hasItem(String id) {
        return itemsById.containsKey(id);
    }

    public boolean hasCustomerType(String id) {
        return customerTypesById.containsKey(id);
    }

    /** The customer types who walk in to sell, in the pack's order. */
    public List<CustomerTypeDef> sellers() {
        List<CustomerTypeDef> sellers = new ArrayList<>();
        for (CustomerTypeDef type : customerTypes) {
            if (type.sells()) {
                sellers.add(type);
            }
        }
        return sellers;
    }

    /** The customer types who come to buy from the player, in the pack's order. May be empty. */
    public List<CustomerTypeDef> buyers() {
        List<CustomerTypeDef> buyers = new ArrayList<>();
        for (CustomerTypeDef type : customerTypes) {
            if (type.buys()) {
                buyers.add(type);
            }
        }
        return buyers;
    }
}
