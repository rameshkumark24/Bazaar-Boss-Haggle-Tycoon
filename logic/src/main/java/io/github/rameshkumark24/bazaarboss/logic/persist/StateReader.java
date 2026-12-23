package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonValue;
import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.day.Kanakku;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLot;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Party;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.Loan;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the save's JSON back into the state (TRD §4.5), with the same literal keys {@link StateWriter} writes.
 * Every object must hold exactly its keys, and every value its type (SV-1). A value the entities refuse, such
 * as negative cash, makes the save unreadable, never a crash.
 */
final class StateReader {

    private StateReader() {
    }

    static GameState read(JsonValue root) throws SaveFormatException {
        JsonFields f = JsonFields.of(root, "the save", "formatVersion", "writtenBy", "contentVersion",
                "createdAtUtcMs", "nextId", "rng", "player", "godown", "day", "records", "stats", "hintsSeen", "owed");
        int format = f.intValue("formatVersion");
        if (format != SaveFormat.CURRENT) {
            throw new SaveFormatException("format " + format + " needs a migration this build doesn't have");
        }
        JsonValue rng = f.array("rng");
        if (rng.size != 2 || !rng.get(0).isLong() || !rng.get(1).isLong()) {
            throw new SaveFormatException("the save's rng isn't two whole numbers");
        }
        try {
            return new GameState(f.intValue("writtenBy"), f.intValue("contentVersion"), f.longValue("createdAtUtcMs"),
                    f.longValue("nextId"), Rng.restore(rng.get(0).asLong(), rng.get(1).asLong()),
                    player(f.object("player")), godown(f.array("godown")), day(f.object("day")),
                    records(f.object("records")),
                    stats(f.object("stats")), JsonFields.strings(f.array("hintsSeen"), "hintsSeen"), owed(f.array("owed")));
        } catch (IllegalArgumentException e) {
            throw new SaveFormatException("a value is out of range: " + e.getMessage(), e);
        }
    }

    private static PlayerState player(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "player", "cash", "reputation", "tierId", "dayNumber", "goalProgress",
                "loan", "periyappaGiftGiven");
        JsonValue loan = f.nullableObject("loan");
        return new PlayerState(f.longValue("cash"), f.intValue("reputation"), f.string("tierId"), f.intValue("dayNumber"),
                f.longValue("goalProgress"), f.bool("periyappaGiftGiven"), loan == null ? null : loan(loan));
    }

    /** Periyappa's loan (DR3; Phase 20). */
    private static Loan loan(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "player.loan", "principal", "repaid", "repayShareBp", "takenOnDay");
        return new Loan(f.longValue("principal"), f.longValue("repaid"), f.intValue("repayShareBp"),
                f.intValue("takenOnDay"));
    }

    private static DayState day(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "day", "phase", "auction", "auctionDone", "reveal", "visits", "haggle",
                "deals", "bohniDone", "toCome", "kanakku", "cheapSellersToday", "cheapSellersNext", "starterLot");
        JsonValue auction = f.nullableObject("auction");
        JsonValue reveal = f.nullableObject("reveal");
        List<Visit> visits = new ArrayList<>();
        for (JsonValue visit = f.array("visits").child(); visit != null; visit = visit.next()) {
            visits.add(visit(visit));
        }
        JsonValue haggle = f.nullableObject("haggle");
        List<DealRecord> deals = deals(f.array("deals"), "day.deals");
        DayPhase phase = DayPhase.fromId(f.string("phase"));
        if (phase == null) {
            throw new SaveFormatException("day.phase is unknown: " + f.string("phase"));
        }
        return new DayState(phase, auction == null ? null : auction(auction), f.bool("auctionDone"),
                reveal == null ? null : reveal(reveal), visits, haggle == null ? null : haggle(haggle), deals,
                f.bool("bohniDone"), JsonFields.strings(f.array("toCome"), "day.toCome"),
                kanakku(f.nullableObject("kanakku")), f.bool("cheapSellersToday"), f.bool("cheapSellersNext"),
                starterLot(f.nullableObject("starterLot")));
    }

    /** The welcome-back lot, waiting to be taken (DR28; Phase 20a), or null. */
    private static StarterLot starterLot(JsonValue value) throws SaveFormatException {
        if (value == null) {
            return null;
        }
        JsonFields f = JsonFields.of(value, "day.starterLot", "items", "price", "seen");
        return new StarterLot(offeredItems(f.array("items")), f.longValue("price"), f.bool("seen"));
    }

    private static List<OfferedItem> offeredItems(JsonValue list) throws SaveFormatException {
        List<OfferedItem> items = new ArrayList<>();
        for (JsonValue item = list.child(); item != null; item = item.next()) {
            items.add(offeredItem(item));
        }
        return items;
    }

    private static List<DealRecord> deals(JsonValue list, String where) throws SaveFormatException {
        List<DealRecord> deals = new ArrayList<>();
        for (JsonValue deal = list.child(); deal != null; deal = deal.next()) {
            deals.add(deal(deal, where));
        }
        return deals;
    }

    /** The finished day's accounts, in the evening (F10; Phase 19), or null. */
    private static Kanakku kanakku(JsonValue value) throws SaveFormatException {
        if (value == null) {
            return null;
        }
        JsonFields f = JsonFields.of(value, "day.kanakku", "open", "foundOutChange", "deals");
        return new Kanakku(deals(f.array("deals"), "day.kanakku.deals"), f.intValue("foundOutChange"), f.bool("open"));
    }

    private static Visit visit(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "a visit", "id", "customerTypeId", "regularId", "direction", "wantsItemId",
                "brings", "walkAway", "openingPrice", "patience", "patienceMax", "mood", "status", "calledBack");
        Direction direction = Direction.fromId(f.string("direction"));
        VisitStatus status = VisitStatus.fromId(f.string("status"));
        if (direction == null || status == null) {
            throw new SaveFormatException("a visit's direction or status is unknown");
        }
        JsonValue brings = f.nullableObject("brings");
        return new Visit(f.longValue("id"), f.string("customerTypeId"), f.nullableString("regularId"), direction,
                f.nullableLong("wantsItemId"), brings == null ? null : offeredItem(brings), f.longValue("walkAway"),
                f.longValue("openingPrice"), f.intValue("patience"), f.intValue("patienceMax"), f.intValue("mood"),
                status, f.bool("calledBack"));
    }

    /** The morning's auction (TRD §4.5; Phase 17). */
    private static Auction auction(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "day.auction", "lotSeq", "special", "lot", "peekIndices", "rivals",
                "openingBid", "currentBid", "leader", "peekRemainingMs", "countdownMs", "status", "paused");
        List<Integer> peek = new ArrayList<>();
        for (JsonValue index = f.array("peekIndices").child(); index != null; index = index.next()) {
            if (!index.isLong()) {
                throw new SaveFormatException("day.auction.peekIndices holds something that isn't a whole number");
            }
            peek.add(JsonFields.checkedInt(index.asLong(), "a peek index"));
        }
        List<RivalState> rivals = new ArrayList<>();
        for (JsonValue rival = f.array("rivals").child(); rival != null; rival = rival.next()) {
            JsonFields r = JsonFields.of(rival, "an auction's rival", "rivalDefId", "budget", "estimate", "out");
            rivals.add(new RivalState(r.string("rivalDefId"), r.longValue("budget"), r.longValue("estimate"),
                    r.bool("out")));
        }
        AuctionStatus status = AuctionStatus.fromId(f.string("status"));
        if (status == null) {
            throw new SaveFormatException("day.auction.status is unknown: " + f.string("status"));
        }
        return new Auction(f.longValue("lotSeq"), f.bool("special"), new Lot(offeredItems(f.array("lot")), peek),
                rivals, f.longValue("openingBid"), f.longValue("currentBid"), f.string("leader"),
                f.intValue("peekRemainingMs"), f.intValue("countdownMs"), status, f.bool("paused"));
    }

    /** A won lot coming out of its bag (TRD §4.5; Phase 18): the items out so far, by their godown ids. */
    private static Reveal reveal(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "day.reveal", "lotSeq", "itemIds");
        List<Long> ids = new ArrayList<>();
        for (JsonValue id = f.array("itemIds").child(); id != null; id = id.next()) {
            if (!id.isLong()) {
                throw new SaveFormatException("day.reveal.itemIds holds something that isn't a whole number");
            }
            ids.add(id.asLong());
        }
        return new Reveal(f.longValue("lotSeq"), ids);
    }

    private static OfferedItem offeredItem(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "an offered item", "itemDefId", "condition", "giveawayClueId",
                "cluesSeen");
        return new OfferedItem(f.string("itemDefId"), f.intValue("condition"), f.nullableString("giveawayClueId"),
                JsonFields.strings(f.array("cluesSeen"), "cluesSeen"));
    }

    private static Godown godown(JsonValue list) throws SaveFormatException {
        List<OwnedItem> items = new ArrayList<>();
        for (JsonValue value = list.child(); value != null; value = value.next()) {
            JsonFields f = JsonFields.of(value, "a godown item", "id", "itemDefId", "condition", "giveawayClueId",
                    "cluesSeen", "paid", "acquiredDay", "displaySlot", "reservedByVisit");
            items.add(new OwnedItem(f.longValue("id"), f.string("itemDefId"), f.intValue("condition"),
                    f.nullableString("giveawayClueId"),
                    JsonFields.strings(f.array("cluesSeen"), "cluesSeen"), f.longValue("paid"), f.intValue("acquiredDay"),
                    displaySlot(f), f.nullableLong("reservedByVisit")));
        }
        return new Godown(items);
    }

    /** The item's display slot, or null; whether the stall has that slot is the repairs' to check (SV-3). */
    private static Integer displaySlot(JsonFields f) throws SaveFormatException {
        Long slot = f.nullableLong("displaySlot");
        if (slot == null) {
            return null;
        }
        if (slot < 0 || slot > Integer.MAX_VALUE) {
            throw new SaveFormatException("a godown item's displaySlot is " + slot + ": slots count from 0");
        }
        return (int) (long) slot;
    }

    private static Haggle haggle(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "day.haggle", "visitId", "round", "offers", "lastPriceUsed");
        List<Offer> offers = new ArrayList<>();
        for (JsonValue offer = f.array("offers").child(); offer != null; offer = offer.next()) {
            JsonFields o = JsonFields.of(offer, "an offer", "by", "price", "moodAfter", "reasonId");
            Party by = Party.fromId(o.string("by"));
            if (by == null) {
                throw new SaveFormatException("an offer's party is unknown: " + o.string("by"));
            }
            offers.add(new Offer(by, o.longValue("price"), o.intValue("moodAfter"), o.string("reasonId")));
        }
        return new Haggle(f.longValue("visitId"), f.intValue("round"), offers, f.bool("lastPriceUsed"));
    }

    private static DealRecord deal(JsonValue value, String where) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, where, "seq", "visitId", "itemDefId", "direction", "price", "costBasis",
                "profit", "reputationDelta", "reputationReasonId", "walkAway", "marketPrice", "knownFake", "unknownFake",
                "loanRepaid", "day");
        Direction direction = Direction.fromId(f.string("direction"));
        if (direction == null) {
            throw new SaveFormatException(where + ": the direction is unknown");
        }
        return new DealRecord(f.longValue("seq"), f.longValue("visitId"), f.string("itemDefId"), direction,
                f.longValue("price"), f.longValue("costBasis"), f.nullableLong("profit"), f.intValue("reputationDelta"),
                f.nullableString("reputationReasonId"), f.longValue("walkAway"), f.longValue("marketPrice"),
                f.bool("knownFake"), f.bool("unknownFake"), f.longValue("loanRepaid"), f.intValue("day"));
    }

    private static Records records(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "records", "bestDealEver", "discovered", "regulars", "lastSpecialEpochDay",
                "maxEpochDaySeen", "pendingTeaserId");
        Map<String, RegularMemory> regulars = new HashMap<>();
        for (JsonValue regular = f.object("regulars").child(); regular != null; regular = regular.next()) {
            if (regulars.put(regular.name(), regular(regular)) != null) {
                throw new SaveFormatException("records.regulars names " + regular.name() + " twice");
            }
        }
        JsonValue best = f.nullableObject("bestDealEver");
        return new Records(best == null ? null : deal(best, "records.bestDealEver"),
                JsonFields.strings(f.array("discovered"), "discovered"), regulars,
                f.longValue("lastSpecialEpochDay"), f.longValue("maxEpochDaySeen"),
                f.nullableString("pendingTeaserId"));
    }

    /** A regular's last deal (F3 AC2; Phase 20a). */
    private static RegularMemory regular(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "a regular's last deal", "itemDefId", "price", "theyBought", "soldFake",
                "day");
        return new RegularMemory(f.string("itemDefId"), f.longValue("price"), f.bool("theyBought"),
                f.bool("soldFake"), f.intValue("day"));
    }

    private static Stats stats(JsonValue value) throws SaveFormatException {
        JsonFields f = JsonFields.of(value, "stats", "firstPlayedEpochDay", "lastPlayedEpochDay", "daysPlayed",
                "gameDaysStarted", "gameDaysFinished", "haggles", "deals", "playTimeMs", "playTimeToShopMs");
        return new Stats(f.longValue("firstPlayedEpochDay"), f.longValue("lastPlayedEpochDay"), f.intValue("daysPlayed"),
                f.intValue("gameDaysStarted"), f.intValue("gameDaysFinished"), f.intValue("haggles"),
                f.intValue("deals"), f.longValue("playTimeMs"), f.nullableLong("playTimeToShopMs"));
    }

    private static List<OwedResult> owed(JsonValue list) throws SaveFormatException {
        List<OwedResult> owed = new ArrayList<>();
        for (JsonValue value = list.child(); value != null; value = value.next()) {
            JsonValue kind = value.isObject() ? value.get("kind") : null;
            OwedResult.Kind which = kind != null && kind.isString() ? OwedResult.Kind.fromId(kind.asString()) : null;
            if (which == OwedResult.Kind.AUCTION) {
                owed.add(OwedResult.auction(JsonFields.of(value, "an owed auction result", "kind", "lotSeq")
                        .longValue("lotSeq")));
            } else if (which == OwedResult.Kind.DEAL) {
                owed.add(OwedResult.deal(JsonFields.of(value, "an owed deal", "kind", "dealSeq").longValue("dealSeq")));
            } else if (which == OwedResult.Kind.LESSON) {
                JsonFields f = JsonFields.of(value, "an owed Lesson", "kind", "visitId", "lessonLineId",
                        "reputationDelta", "reputationReasonId");
                owed.add(OwedResult.lesson(f.longValue("visitId"), f.string("lessonLineId"),
                        f.intValue("reputationDelta"), f.nullableString("reputationReasonId")));
            } else if (which == OwedResult.Kind.TIER_UP) {
                JsonFields.of(value, "an owed tier-up", "kind");
                owed.add(OwedResult.tierUp());
            } else {
                throw new SaveFormatException("an owed result of an unknown kind");
            }
        }
        return owed;
    }
}
