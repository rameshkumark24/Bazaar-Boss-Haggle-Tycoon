package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the auction screen shows while it runs (TRD §5.2's PeekView and AuctionView; LLD §2.3): during the peek, the
 * items it shows and its time left; then the price, who leads, the countdown, and each bid button with what it
 * bids or why it can't (DR17, HE-4, HE-8). The hidden items, the rivals' budgets and their estimates aren't here:
 * the screen can't show what the player mustn't see (PRD §7.8; DR19).
 */
public final class AuctionView {

    /** Who leads: nobody before the first bid, the player, or a rival. */
    public enum Leader {
        NOBODY,
        PLAYER,
        RIVAL
    }

    private final AuctionStatus status;
    private final boolean special;
    private final boolean paused;
    private final int lotSize;
    private final List<Item> shown;
    private final int peekRemainingMs;
    private final int peekMs;
    private final List<Rival> rivals;
    private final Leader leader;
    private final String leaderNameLineId;
    private final Said said;
    private final long price;
    private final int countdownMs;
    private final int countdownFullMs;
    private final List<Bid> bids;
    private final long cash;

    private AuctionView(Auction auction, ContentPack pack, long cash, int godownCount) {
        AuctionTuning tuning = pack.tuning().auction();
        this.status = auction.status();
        this.special = auction.special();
        this.paused = auction.paused();
        this.lotSize = auction.lot().size();
        List<Item> items = new ArrayList<>();
        // Only the peek shows anything of the lot, and only while it runs (F5; HE-11).
        if (status == AuctionStatus.PEEK) {
            for (OfferedItem item : auction.lot().peeked()) {
                items.add(Item.of(item, pack));
            }
        }
        this.shown = Collections.unmodifiableList(items);
        this.peekRemainingMs = auction.peekRemainingMs();
        this.peekMs = tuning.peekMs();
        List<Rival> faces = new ArrayList<>();
        for (RivalState state : auction.rivals()) {
            RivalDef def = pack.rival(state.rivalDefId());
            faces.add(new Rival(def.id(), def.nameLineId(), def.gender() == Gender.FEMALE,
                    def.id().equals(auction.leader()), state.out()));
        }
        this.rivals = Collections.unmodifiableList(faces);
        if (Auction.NOBODY.equals(auction.leader())) {
            this.leader = Leader.NOBODY;
            this.leaderNameLineId = null;
        } else if (auction.playerLeads()) {
            this.leader = Leader.PLAYER;
            this.leaderNameLineId = null;
        } else {
            this.leader = Leader.RIVAL;
            this.leaderNameLineId = pack.rival(auction.leader()).nameLineId();
        }
        this.said = RivalWords.bidding(auction, pack);
        this.price = auction.currentBid();
        this.countdownMs = auction.countdownMs();
        this.countdownFullMs = tuning.countdownMs();
        List<Bid> buttons = new ArrayList<>();
        for (int i = 0; i < tuning.bidStepCount(); i++) {
            long amount = AuctionRules.bidAmount(auction, tuning, i);
            buttons.add(new Bid(amount, AuctionRules.refusal(auction, amount, cash, godownCount, pack.tuning())));
        }
        this.bids = Collections.unmodifiableList(buttons);
        this.cash = cash;
    }

    public static AuctionView of(Auction auction, ContentPack pack, long cash, int godownCount) {
        return new AuctionView(auction, pack, cash, godownCount);
    }

    /** {@link AuctionStatus#PEEK} or {@link AuctionStatus#BIDDING}. */
    public AuctionStatus status() {
        return status;
    }

    public boolean peeking() {
        return status == AuctionStatus.PEEK;
    }

    /** Today's special lot: leaving it loses it for the day, and the confirmation says so (HE-13; DR26). */
    public boolean special() {
        return special;
    }

    /** Paused: the screen covers the lot (HE-11) and nothing moves (F5 AC8). */
    public boolean paused() {
        return paused;
    }

    /** How many items are in the bag: everyone sees that, the hidden ones as bags. */
    public int lotSize() {
        return lotSize;
    }

    /** The peek's items, while it runs; empty after (F5: a 10-second peek). */
    public List<Item> shown() {
        return shown;
    }

    public int peekRemainingMs() {
        return peekRemainingMs;
    }

    public int peekMs() {
        return peekMs;
    }

    /** The two rivals, in their order: their name, their face's gender, whether they lead or have stopped. */
    public List<Rival> rivals() {
        return rivals;
    }

    public Leader leader() {
        return leader;
    }

    /** The leading rival's name line; null when nobody or the player leads. */
    public String leaderNameLineId() {
        return leaderNameLineId;
    }

    /** What the rival who acted last says: their bid, or that they've stopped; null when none has (Phase 27). */
    public Said said() {
        return said;
    }

    /** The price now: the opening bid until someone bids. */
    public long price() {
        return price;
    }

    public int countdownMs() {
        return countdownMs;
    }

    /** The countdown in full, as it starts again at every bid (F5 AC2): for its bar. */
    public int countdownFullMs() {
        return countdownFullMs;
    }

    /** The bid buttons, smallest first (APP-FLOW §2.2). */
    public List<Bid> bids() {
        return bids;
    }

    public long cash() {
        return cash;
    }

    /** An item the peek shows. */
    public static final class Item {
        private final String itemDefId;
        private final String itemLineId;
        private final String artKit;
        private final int condition;

        private Item(String itemDefId, String itemLineId, String artKit, int condition) {
            this.itemDefId = itemDefId;
            this.itemLineId = itemLineId;
            this.artKit = artKit;
            this.condition = condition;
        }

        static Item of(OfferedItem item, ContentPack pack) {
            ItemDef def = pack.item(item.itemDefId());
            return new Item(def.id(), def.nameLineId(), def.artKit(), item.condition());
        }

        public String itemDefId() {
            return itemDefId;
        }

        public String itemLineId() {
            return itemLineId;
        }

        public String artKit() {
            return artKit;
        }

        public int condition() {
            return condition;
        }
    }

    /** A rival as the screen shows them. */
    public static final class Rival {
        private final String rivalDefId;
        private final String nameLineId;
        private final boolean woman;
        private final boolean leads;
        private final boolean out;

        Rival(String rivalDefId, String nameLineId, boolean woman, boolean leads, boolean out) {
            this.rivalDefId = rivalDefId;
            this.nameLineId = nameLineId;
            this.woman = woman;
            this.leads = leads;
            this.out = out;
        }

        /** Their content id: with their gender, it picks their face, the same every morning. */
        public String rivalDefId() {
            return rivalDefId;
        }

        public String nameLineId() {
            return nameLineId;
        }

        public boolean woman() {
            return woman;
        }

        public boolean leads() {
            return leads;
        }

        /** They've stopped bidding: the price passed what they'll pay. */
        public boolean out() {
            return out;
        }
    }

    /** What a rival says: whose words, which line, and the price it can name (F5; Phase 27). */
    public static final class Said {
        private final String speakerNameLineId;
        private final String lineId;
        private final long price;

        Said(String speakerNameLineId, String lineId, long price) {
            this.speakerNameLineId = speakerNameLineId;
            this.lineId = lineId;
            this.price = price;
        }

        /** Who says it: their name's line. */
        public String speakerNameLineId() {
            return speakerNameLineId;
        }

        public String lineId() {
            return lineId;
        }

        /** The price now, which is the bid's own when they've just bid: a bid's line names it. */
        public long price() {
            return price;
        }
    }

    /** A bid button: what it bids, and why it can't now, or null when it can. */
    public static final class Bid {
        private final long amount;
        private final Rejected refusal;

        Bid(long amount, Rejected refusal) {
            this.amount = amount;
            this.refusal = refusal;
        }

        public long amount() {
            return amount;
        }

        /**
         * Null when it can bid. {@link Rejected#LEADING}: "You lead". {@link Rejected#OVER_CASH}: "Not enough
         * cash". {@link Rejected#GODOWN_FULL}: "Godown full". {@link Rejected#NOT_AVAILABLE}: the peek, or paused.
         */
        public Rejected refusal() {
            return refusal;
        }
    }
}
