package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the haggle screen may show, and nothing more (TRD §5.2). It has no walk-away field, so no screen can
 * leak one (DR7): the type is the rule. The screen renders the flags here and never works a rule out again.
 */
public final class HaggleView {

    /** One offer in the history, with its reason (F2 AC2). */
    public static final class Line {
        private final boolean byPlayer;
        private final long price;
        private final String reasonId;
        private final String lineId;

        Line(boolean byPlayer, long price, String reasonId, String lineId) {
            this.byPlayer = byPlayer;
            this.price = price;
            this.reasonId = reasonId;
            this.lineId = lineId;
        }

        public boolean byPlayer() {
            return byPlayer;
        }

        public long price() {
            return price;
        }

        /** Why, as the rules gave it: the same for every personality. */
        public String reasonId() {
            return reasonId;
        }

        /**
         * The row of strings.csv that says it: in this personality's words when the customer speaks (F3; Phase 26),
         * and this customer's variant (CL-1).
         */
        public String lineId() {
            return lineId;
        }
    }

    /**
     * How the player's last offer landed, as the line beside the customer's mood says it (DR10; PRD F23): "A fair
     * move. She's listening." What moves or sounds on a screen follows this, so neither tells more than the words do.
     */
    public enum Landed {
        /** Their mood lifted. */
        WELL,
        /** No word of a change: a first offer they're weighing, or nothing offered. */
        UNMOVED,
        /** It dropped: an insult, a step too small to count, or one round too many for someone in a hurry. */
        BADLY;

        private static Landed of(String reasonId) {
            switch (reasonId) {
                case LineId.REASON_FAIR_MOVE:
                    return WELL;
                case LineId.REASON_INSULT:
                case LineId.REASON_INSULT_LOVED:
                case LineId.REASON_CREEP:
                case LineId.REASON_HURRY:
                    return BADLY;
                default:
                    return UNMOVED;
            }
        }
    }

    /** A quick-offer chip: "−10%" makes its offer in one tap, or it's greyed out (F2 AC10). */
    public static final class Quick {
        private final int percent;
        private final long price;
        private final boolean enabled;

        Quick(int percent, long price, boolean enabled) {
            this.percent = percent;
            this.price = price;
            this.enabled = enabled;
        }

        /** −10 or −25 when buying; +10 or +25 when selling. */
        public int percent() {
            return percent;
        }

        public long price() {
            return price;
        }

        public boolean enabled() {
            return enabled;
        }
    }

    /**
     * Selling, the slider's highest stop before the player's first price: this share of the buyer's offer. An
     * ask this far above is an insult to every personality, so the range never hides a sensible price.
     */
    static final int FIRST_ASK_MAX_BP = 20_000;

    private final long visitId;
    private final Side side;
    private final Meeting meeting;
    private final String itemDefId;
    private final String itemLineId;
    private final int condition;
    private final long marketPrice;
    private final long priceOnTable;
    private final int mood;
    private final String moodWordId;
    private final int patience;
    private final int patienceMax;
    private final List<Line> offers;
    private final List<Quick> quick;
    private final long offerMin;
    private final long offerMax;
    private final long maxAffordable;
    private final boolean lastPriceAvailable;
    private final long firmPrice;
    private final boolean calledBack;
    private final InspectView inspect;
    private final boolean lookEndsHaggle;
    private final boolean godownFull;
    private final long paid;
    private final long fairFrom;
    private final long startingOffer;

    private HaggleView(Visit visit, Haggle haggle, Meeting meeting, PersonalityDef personality, Goods goods,
            BazaarSteps steps, List<Quick> quick, long offerMin, long offerMax, long maxAffordable,
            boolean godownFull) {
        this.visitId = visit.id();
        this.side = Side.of(visit.direction());
        this.meeting = meeting;
        this.itemDefId = goods.item.id();
        this.itemLineId = goods.item.nameLineId();
        this.condition = goods.inspect.condition();
        this.inspect = goods.inspect;
        this.marketPrice = goods.marketPrice;
        this.paid = goods.paid;
        this.priceOnTable = haggle.tablePrice();
        this.mood = visit.mood();
        this.moodWordId = HaggleRules.moodWordId(personality, visit.mood());
        this.patience = visit.patience();
        this.patienceMax = visit.patienceMax();
        List<Line> lines = new ArrayList<>();
        List<String> words = Dialogue.lines(haggle, personality);
        for (int i = 0; i < words.size(); i++) {
            Offer offer = haggle.offers().get(i);
            lines.add(new Line(offer.by() == Party.PLAYER, offer.price(), offer.reasonId(),
                    meeting.gender().variant(words.get(i))));
        }
        this.offers = Collections.unmodifiableList(lines);
        this.quick = Collections.unmodifiableList(quick);
        this.offerMin = offerMin;
        this.offerMax = offerMax;
        this.maxAffordable = maxAffordable;
        this.lastPriceAvailable = !haggle.lastPriceUsed();
        long firm = -1;
        for (Offer offer : haggle.offers()) {
            if (LineId.REASON_LAST_PRICE.equals(offer.reasonId())) {
                firm = offer.price();
            }
        }
        this.firmPrice = firm;
        this.calledBack = visit.calledBack();
        this.lookEndsHaggle = HaggleRules.inspectEndsHaggle(visit.patience());
        this.godownFull = godownFull;
        this.fairFrom = BadFaith.fairFrom(visit, haggle, personality, goods.loved, marketPrice, steps);
        this.startingOffer = offerMin > offerMax ? 0 : haggle.lastPlayerOffer() >= 0 ? haggle.lastPlayerOffer()
                : FirstOffer.suggested(visit, haggle.tablePrice(), marketPrice, fairFrom, steps, offerMin, offerMax);
    }

    /**
     * The same, for an item in this condition with nothing inspected yet: the haggle lab's and the rule tests',
     * whose customers play no Inspect.
     */
    public static HaggleView of(Visit visit, Haggle haggle, CustomerTypeDef type, PersonalityDef personality,
            ItemDef item, int condition, long marketPrice, BazaarSteps steps, long cash) {
        return of(visit, haggle, Meeting.of(type, visit.id()), personality, Goods.brought(item, InspectView.of(item,
                condition, null, Collections.<String>emptyList(), HaggleRules.INSPECT_PATIENCE), marketPrice,
                type.loves(item.categoryId())), steps, cash, false);
    }

    /**
     * The view of a haggle in progress over these goods, with this customer, for a player holding this much cash.
     * Buying, the slider runs from the player's last offer to a step below the table, within their cash, down
     * to the bazaar grid, so every stop is a price the rules take (K8). Selling, from a step above the table to the
     * player's last price, or before their first, to {@link #FIRST_ASK_MAX_BP} of the table, and always as far as the
     * market price (Phase 30b).
     *
     * @param meeting who it's with: a regular's name, face and what they bring up (F3; Phase 20a)
     * @param godownFull the godown is at its limit: buying, no price can be offered or taken (HE-8)
     */
    public static HaggleView of(Visit visit, Haggle haggle, Meeting meeting, PersonalityDef personality, Goods goods,
            BazaarSteps steps, long cash, boolean godownFull) {
        boolean noRoom = HaggleRules.refuseBuying(visit, godownFull) != null;
        Side side = Side.of(visit.direction());
        long table = haggle.tablePrice();
        long last = haggle.lastPlayerOffer();
        long offerMin;
        long offerMax;
        if (side == Side.BUYING) {
            offerMin = Math.max(1, last);
            offerMax = Math.min(steps.previous(table), steps.floor(cash));
        } else {
            offerMin = steps.next(table);
            offerMax = last >= 0 ? last : Math.max(steps.floor(Money.applyBp(table, FIRST_ASK_MAX_BP)),
                    steps.ceil(goods.marketPrice));
        }
        List<Quick> quick = QuickButtons.of(side, table, last, cash, steps);
        if (noRoom) {
            offerMax = offerMin - 1;
            quick = resting(quick);
        }
        return new HaggleView(visit, haggle, meeting, personality, goods, steps, quick, offerMin, offerMax, cash,
                noRoom);
    }

    /** The chips at their prices, none of them tappable. */
    private static List<Quick> resting(List<Quick> chips) {
        List<Quick> resting = new ArrayList<>();
        for (Quick chip : chips) {
            resting.add(new Quick(chip.percent(), chip.price(), false));
        }
        return resting;
    }

    public long visitId() {
        return visitId;
    }

    public String customerLineId() {
        return meeting.nameLineId();
    }

    /**
     * The row of strings.csv that holds this customer's variant of a line about them, {@code <id>.m} or
     * {@code <id>.f} (CL-1): the mood word, and the screen's own "He asks". The screen asks this, so it never
     * handles a gender itself. An offer's line comes resolved ({@link Line#lineId}).
     */
    public String aboutCustomer(String lineId) {
        return meeting.gender().variant(lineId);
    }

    /**
     * The seed the customer's face is drawn from: their visit's in this game, so they keep their face through the
     * haggle and a restart, or a regular's own, the same each time they come (K20). Never the personality's: no look
     * can tie one to a community (F3 AC4; DESIGN §2.7).
     */
    public long lookSeed() {
        return meeting.lookSeed();
    }

    /**
     * The last deal's item, as a line ID, which a regular's first line names as {item} (F3 AC2); null for anyone the
     * player hasn't dealt with.
     */
    public String rememberedItemLineId() {
        return meeting.rememberedItemLineId();
    }

    /** Whether the face kit draws a woman. Lines about the customer still come through {@link #aboutCustomer}. */
    public boolean customerIsWoman() {
        return meeting.gender() == Gender.FEMALE;
    }

    /** Whether the player is buying from a seller; otherwise they're selling to a buyer. */
    public boolean buying() {
        return side == Side.BUYING;
    }

    public String itemDefId() {
        return itemDefId;
    }

    public String itemLineId() {
        return itemLineId;
    }

    /** How the item is drawn, {@code shape:material} (DESIGN §2.7, 14). */
    public String artKit() {
        return inspect.artKit();
    }

    /** The item's condition, 1 to 5, which the screen names in words (PRD F2). */
    public int condition() {
        return condition;
    }

    /**
     * What the item is worth in its condition, ₹ (PRD F2, Phase 12a): buying below it, or selling above it, is a
     * profit. Never the customer's walk-away price, which is drawn either side of their usual share of it (DR6,
     * DR7). A genuine one's until the player finds a fake's giveaway; then its scrap value (Phase 15).
     */
    public long marketPrice() {
        return marketPrice;
    }

    /**
     * What the player paid for the item they're selling, ₹: 0 for a gift (PRD F2; Phase 30b). −1 while they're buying:
     * there's nothing to say. Only the player's own screen shows it: no customer ever learns it (PRD §7.8).
     */
    public long paid() {
        return paid;
    }

    /**
     * The price that neither gains nor loses, ₹ (PRD F23; Phase 30e): buying, what the item is worth; selling, what
     * the player paid for it. Buying below it, or selling above it, is a gain.
     */
    public long evenPrice() {
        return buying() ? marketPrice : paid;
    }

    /** What this price would gain the player, ₹, below 0 when it loses: how the offer slider says it (F23). */
    public long gain(long offer) {
        return buying() ? Money.subtract(evenPrice(), offer) : Money.subtract(offer, evenPrice());
    }

    /**
     * Whether the player has found the item a fake (PRD F4): the haggle marks it "Fake", and its market price is
     * its scrap value. Never true before a found clue gives it away.
     */
    public boolean knownFake() {
        return inspect.knownFake();
    }

    /** What Inspect shows of the item: its condition, and its clues found so far (F4 AC1). */
    public InspectView inspect() {
        return inspect;
    }

    /**
     * Whether "Inspect"'s "Look closer" can find another clue (Q4). It costs a point of patience, so the last
     * point makes the customer leave (HE-12): the screen says what it costs, and how much is left.
     */
    public boolean inspectAvailable() {
        return inspect.moreToFind() && patience > 0;
    }

    /**
     * Whether the next look takes the customer's last point of patience, so they leave (HE-12): Inspect says so
     * before the tap. {@link HaggleRules#inspectEndsHaggle} decides it, as it does the look.
     */
    public boolean lookEndsHaggle() {
        return lookEndsHaggle;
    }

    public long priceOnTable() {
        return priceOnTable;
    }

    /** −100 to 100, for the face. */
    public int mood() {
        return mood;
    }

    public String moodWordId() {
        return moodWordId;
    }

    public int patience() {
        return patience;
    }

    public int patienceMax() {
        return patienceMax;
    }

    public List<Line> offers() {
        return offers;
    }

    /** How the offer they've just answered landed: UNMOVED when what they said last answers something else. */
    public Landed landed() {
        int answered = offers.size() - 2;
        return answered >= 0 && offers.get(answered).byPlayer() ? Landed.of(offers.get(answered).reasonId())
                : Landed.UNMOVED;
    }

    public List<Quick> quick() {
        return quick;
    }

    /**
     * Whether Accept can be tapped: buying, the price on the table is within the player's cash (DR2), and the godown
     * has room (HE-8).
     */
    public boolean acceptAvailable() {
        return side == Side.SELLING || (priceOnTable <= maxAffordable && !godownFull);
    }

    /** "Godown full" (HE-8): the player is buying, and has no room. They can look, ask and walk away, not buy. */
    public boolean godownFull() {
        return godownFull;
    }

    /** Whether any offer is possible: the slider's range isn't empty. */
    public boolean offerAvailable() {
        return offerMin <= offerMax;
    }

    /**
     * The slider's lowest stop. Buying, the player's own last offer, since offers only rise; selling, a step
     * above the buyer's price.
     */
    public long offerMin() {
        return offerMin;
    }

    /**
     * The slider's highest stop, always on the bazaar grid. Buying, a step below the table, and never above cash
     * (F2 AC3; DR2): ₹2,045 on a ₹10 grid is ₹2,040. Selling, the player's own last price, since it only comes
     * down.
     */
    public long offerMax() {
        return offerMax;
    }

    /**
     * Where the slider starts (PRD F2): at the player's last price, since it only moves toward the deal; before their
     * first, at a price that doesn't lose against the market ({@link FirstOffer}; Phase 30b). 0 when no offer is
     * possible.
     */
    public long startingOffer() {
        return startingOffer;
    }

    /**
     * Whether offering this would cost the player reputation (DR22): a lowball, to a collector, on something they love.
     * The genie says so before it's offered (PRD F22; Phase 30b).
     */
    public boolean lowball(long offer) {
        return offer < fairFrom;
    }

    public long maxAffordable() {
        return maxAffordable;
    }

    /** Whether the "Last price?" chip works: once per haggle, then greyed out (DR13; F2 AC6). */
    public boolean lastPriceAvailable() {
        return lastPriceAvailable;
    }

    /** The firm price "Last price?" got, or −1 before it's asked (DR13; TRD §5.2). */
    public long firmPrice() {
        return firmPrice;
    }

    /** Whether the customer has called the player back, so a second walk-away is final (DR14; F2 AC7). */
    public boolean calledBack() {
        return calledBack;
    }
}
