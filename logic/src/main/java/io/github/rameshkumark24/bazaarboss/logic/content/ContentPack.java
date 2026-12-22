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
    private final BazaarSteps steps;
    private final Tuning tuning;
    private final Map<String, CategoryDef> categoriesById = new HashMap<>();
    private final Map<String, ItemDef> itemsById = new HashMap<>();
    private final Map<String, PersonalityDef> personalitiesById = new HashMap<>();
    private final Map<String, CustomerTypeDef> customerTypesById = new HashMap<>();
    private final Map<String, RivalDef> rivalsById = new HashMap<>();

    public ContentPack(int contentVersion, List<CategoryDef> categories, List<ClueDef> clues, List<ItemDef> items,
            List<PersonalityDef> personalities, List<CustomerTypeDef> customerTypes, List<RivalDef> rivals,
            BazaarSteps steps, Tuning tuning) {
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
        this.steps = steps;
        this.tuning = tuning;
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
        Check.arg(!sellers().isEmpty(), "no customer type sells, and a game opens with a walk-in seller (PRD F1):"
                + " give one \"sells\": true");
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
