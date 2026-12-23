package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.player.LowCashView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the stall shows now (PRD F6; TRD §5.2's StallView): the top bar, the goal bar, "Found X of 40" (F4 AC4),
 * the display, and, by the day's phase, "Open the stall", the customers waiting, or "Day N done". It carries the turn it answers (IN-1).
 * Never a customer's prices (DR7).
 */
public final class StallStep {

    private final TurnRef turn;
    private final long cash;
    private final int reputation;
    private final int dayNumber;
    private final DayPhase phase;
    private final GoalView goal;
    private final List<Waiting> waiting;
    private final boolean haggling;
    private final boolean covered;
    private final boolean kanakkuOpen;
    private final Says says;
    private final Stock stock;
    private final Offers offers;

    /**
     * @param covered whether another screen is over the stall: a haggle, the auction, or a won lot (Phase 18)
     */
    StallStep(TurnRef turn, long cash, int reputation, int dayNumber, DayPhase phase, GoalView goal, Stock stock,
            List<Waiting> waiting, boolean haggling, boolean covered, boolean kanakkuOpen, Says says, Offers offers) {
        this.turn = turn;
        this.cash = cash;
        this.reputation = reputation;
        this.dayNumber = dayNumber;
        this.phase = phase;
        this.goal = goal;
        this.stock = stock;
        this.waiting = Collections.unmodifiableList(waiting);
        this.haggling = haggling;
        this.covered = covered;
        this.kanakkuOpen = kanakkuOpen;
        this.says = says;
        this.offers = offers;
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    public int reputation() {
        return reputation;
    }

    public int dayNumber() {
        return dayNumber;
    }

    /** The morning ("Open the stall"), trading (customers waiting), or the evening ("Day N done"). */
    public DayPhase phase() {
        return phase;
    }

    /** Before the stall opens: outside logic, the phase is read through these, never DayPhase (LLD §2.3). */
    public boolean morning() {
        return phase == DayPhase.MORNING;
    }

    /** Customers are waiting, or being served. */
    public boolean trading() {
        return phase == DayPhase.TRADING;
    }

    /** The day is done, until "Start Day N+1". */
    public boolean evening() {
        return phase == DayPhase.EVENING;
    }

    public GoalView goal() {
        return goal;
    }

    /** Whether the stall is a shop now (F7 AC3): its next goal is no longer the shop. */
    public boolean shop() {
        return goal.kind() != GoalView.Kind.SHOP;
    }

    /** Each display slot, in order: its item, or empty. */
    public List<Slot> slots() {
        return stock.slots;
    }

    /** The items in the godown and not on display, oldest first: what an empty slot can take (F6 AC2). */
    public List<Item> offDisplay() {
        return stock.offDisplay;
    }

    /** Those of them an empty slot can take: not one a waiting customer has asked for (HE-7). */
    public List<Item> canPutOn() {
        List<Item> free = new ArrayList<>();
        for (Item item : stock.offDisplay) {
            if (!item.spokenFor()) {
                free.add(item);
            }
        }
        return free;
    }

    /** The customers waiting, in the order they came. */
    public List<Waiting> waiting() {
        return waiting;
    }

    /** Whether a haggle is open or its result is owed: the game is on the haggle screen, not the stall. */
    public boolean haggling() {
        return haggling;
    }

    /** The day has just ended, or a restart came back to it: the kanakku shows over the stall (F10; Phase 19). */
    public boolean kanakkuOpen() {
        return kanakkuOpen;
    }

    /** The morning's auction is still to come: "Go to the auction" beside "Open the stall" (PRD F5; Phase 17). */
    public boolean auctionAvailable() {
        return offers.auctionAvailable;
    }

    /** This morning's auction is over: "Next auction: tomorrow morning" (APP-FLOW row 5, its empty state). */
    public boolean auctionDone() {
        return offers.auctionDone;
    }

    /** Today's special (F6 AC1, AC4): what it is, and whether it can be claimed now. */
    public SpecialView special() {
        return offers.special;
    }

    /** The welcome-back lot, waiting to be taken, or null (F6 AC6; DR28). */
    public StarterLotView starterLot() {
        return offers.starterLot;
    }

    /** The low-cash card while the player is broke, or null (F11 AC1, AC5): "Periyappa can help". */
    public LowCashView lowCash() {
        return offers.lowCash;
    }

    /** What's still to pay back of Periyappa's loan, ₹: 0 with none open (DR3). */
    public long loanLeft() {
        return offers.loanLeft;
    }

    /** "Close for the day" is there: trading, between customers (DR40). */
    public boolean canClose() {
        return phase == DayPhase.TRADING && !covered;
    }

    /** A line to show once, its id in strings.csv, or null: a customer who left as they were served (HE-7). */
    public String noticeLineId() {
        return says.noticeLineId;
    }

    /** The first-time hint to show until its "Got it", its id in strings.csv, or null (F1; EF-1; Phase 22). */
    public String hintId() {
        return says.hintId;
    }

    /** How many kinds of item the player has seen: the X of "Found X of 40" (F4 AC4). */
    public int found() {
        return stock.found;
    }

    /** How many kinds there are: the 40 (F4). */
    public int foundOf() {
        return stock.foundOf;
    }

    /** How many items the player holds, on display or not: the stall's way into the godown says it (F9; Phase 18). */
    public int held() {
        return stock.held;
    }

    /** How many the godown takes before it's full (PRD §7.6). */
    public int godownLimit() {
        return stock.limit;
    }

    /** What the stall says once: a notice, which leaves by itself, and a first-time hint, which stays until "Got it". */
    static final class Says {
        private final String noticeLineId;
        private final String hintId;

        /** Either may be null. */
        Says(String noticeLineId, String hintId) {
            this.noticeLineId = noticeLineId;
            this.hintId = hintId;
        }
    }

    /** What the player has: the display, the rest of the godown, and the counts the stall shows of them. */
    static final class Stock {
        private final List<Slot> slots;
        private final List<Item> offDisplay;
        private final int held;
        private final int limit;
        private final int found;
        private final int foundOf;

        Stock(List<Slot> slots, List<Item> offDisplay, int held, int limit, int found, int foundOf) {
            this.slots = Collections.unmodifiableList(slots);
            this.offDisplay = Collections.unmodifiableList(offDisplay);
            this.held = held;
            this.limit = limit;
            this.found = found;
            this.foundOf = foundOf;
        }
    }

    /** What the stall has going besides its customers: the auctions, today's special, and the ways back in or out. */
    static final class Offers {
        private final boolean auctionAvailable;
        private final boolean auctionDone;
        private final SpecialView special;
        private final StarterLotView starterLot;
        private final LowCashView lowCash;
        private final long loanLeft;

        /**
         * @param starterLot the welcome-back lot, or null
         * @param lowCash the ways out while the player is broke, or null (F11)
         * @param loanLeft what's still to pay back of Periyappa's loan, ₹, or 0
         */
        Offers(boolean auctionAvailable, boolean auctionDone, SpecialView special, StarterLotView starterLot,
                LowCashView lowCash, long loanLeft) {
            this.auctionAvailable = auctionAvailable;
            this.auctionDone = auctionDone;
            this.special = special;
            this.starterLot = starterLot;
            this.lowCash = lowCash;
            this.loanLeft = loanLeft;
        }
    }

    /** One display slot. */
    public static final class Slot {
        private final int slot;
        private final Item item;

        Slot(int slot, Item item) {
            this.slot = slot;
            this.item = item;
        }

        public int slot() {
            return slot;
        }

        /** Its item, or null: "Empty". */
        public Item item() {
            return item;
        }
    }

    /** One of the player's items, as the stall shows it. */
    public static final class Item {
        private final long itemId;
        private final String itemDefId;
        private final String itemLineId;
        private final String artKit;
        private final int condition;
        private final boolean spokenFor;

        Item(long itemId, String itemDefId, String itemLineId, String artKit, int condition, boolean spokenFor) {
            this.itemId = itemId;
            this.itemDefId = itemDefId;
            this.itemLineId = itemLineId;
            this.artKit = artKit;
            this.condition = condition;
            this.spokenFor = spokenFor;
        }

        public long itemId() {
            return itemId;
        }

        public String itemDefId() {
            return itemDefId;
        }

        /** Its name, as a line ID. */
        public String itemLineId() {
            return itemLineId;
        }

        /** How it's drawn, {@code shape:material} (DESIGN §2.7, 14). */
        public String artKit() {
            return artKit;
        }

        public int condition() {
            return condition;
        }

        /** A customer waiting wants it: it can't be moved or taken off until they're served. */
        public boolean spokenFor() {
            return spokenFor;
        }
    }

    /** A customer waiting at the stall: who, buying or selling, and the item. Never their prices (DR7). */
    public static final class Waiting {
        private final long visitId;
        private final NextCustomerView who;
        private final String itemDefId;
        private final String itemLineId;
        private final String artKit;

        Waiting(long visitId, NextCustomerView who, String itemDefId, String itemLineId, String artKit) {
            this.visitId = visitId;
            this.who = who;
            this.itemDefId = itemDefId;
            this.itemLineId = itemLineId;
            this.artKit = artKit;
        }

        public long visitId() {
            return visitId;
        }

        public NextCustomerView who() {
            return who;
        }

        /** What they bring to sell, or the item of the player's they want. */
        public String itemDefId() {
            return itemDefId;
        }

        /** That item's name, as a line ID; null if what they wanted has gone (HE-7, settled as they're served). */
        public String itemLineId() {
            return itemLineId;
        }

        /** How that item is drawn, {@code shape:material}; null with {@link #itemLineId()}. */
        public String artKit() {
            return artKit;
        }
    }
}
