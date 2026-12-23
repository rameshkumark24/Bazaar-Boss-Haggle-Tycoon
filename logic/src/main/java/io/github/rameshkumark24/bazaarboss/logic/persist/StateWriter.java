package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonWriter;
import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.day.Kanakku;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLot;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.player.Loan;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * Writes the state as the save's JSON (TRD §4.5). Every key is a string literal, written in a fixed order, and
 * never through reflection: renaming a Java field changes nothing on disk, and R8 can't either (SV-1).
 */
final class StateWriter {

    private StateWriter() {
    }

    static String write(GameState state) {
        StringWriter out = new StringWriter();
        JsonWriter json = new JsonWriter(out);
        json.setOutputType(JsonWriter.OutputType.json);
        try {
            json.object();
            json.set("formatVersion", SaveFormat.CURRENT);
            json.set("writtenBy", state.writtenBy());
            json.set("contentVersion", state.contentVersion());
            json.set("createdAtUtcMs", state.createdAtUtcMs());
            json.set("nextId", state.nextId());
            json.array("rng").value(state.rng().s0()).value(state.rng().s1()).pop();
            player(json, state.player());
            json.array("godown");
            for (OwnedItem item : state.godown().items()) {
                ownedItem(json, item);
            }
            json.pop();
            day(json, state.day());
            records(json, state.records());
            stats(json, state.stats());
            strings(json, "hintsSeen", state.hintsSeen());
            json.array("owed");
            for (OwedResult owed : state.owed()) {
                json.object().set("kind", owed.kind().id());
                if (owed.kind() == OwedResult.Kind.DEAL) {
                    json.set("dealSeq", owed.dealSeq());
                } else if (owed.kind() == OwedResult.Kind.AUCTION) {
                    json.set("lotSeq", owed.lotSeq());
                } else if (owed.kind() == OwedResult.Kind.LESSON) {
                    json.set("visitId", owed.visitId());
                    json.set("lessonLineId", owed.lessonLineId());
                    json.set("reputationDelta", owed.reputationDelta());
                    nullableString(json, "reputationReasonId", owed.reputationReasonId());
                }
                json.pop();
            }
            json.pop();
            json.pop();
            json.close();
        } catch (IOException e) {
            throw new IllegalStateException("a StringWriter doesn't fail", e);
        }
        return out.toString();
    }

    private static void player(JsonWriter json, PlayerState player) throws IOException {
        json.object("player");
        json.set("cash", player.cash());
        json.set("reputation", player.reputation());
        json.set("tierId", player.tierId());
        json.set("dayNumber", player.dayNumber());
        json.set("goalProgress", player.goalProgress());
        loan(json, player.loan());
        json.set("periyappaGiftGiven", player.periyappaGiftGiven());
        json.pop();
    }

    private static void loan(JsonWriter json, Loan loan) throws IOException {
        if (loan == null) {
            json.json("loan", "null");
            return;
        }
        json.object("loan");
        json.set("principal", loan.principal());
        json.set("repaid", loan.repaid());
        json.set("repayShareBp", loan.repayShareBp());
        json.set("takenOnDay", loan.takenOnDay());
        json.pop();
    }

    private static void day(JsonWriter json, DayState day) throws IOException {
        json.object("day");
        json.set("phase", day.phase().id());
        auction(json, day.auction());
        json.set("auctionDone", day.auctionDone());
        reveal(json, day.reveal());
        json.array("visits");
        for (Visit visit : day.visits()) {
            visit(json, visit);
        }
        json.pop();
        haggle(json, day.haggle());
        json.array("deals");
        for (DealRecord deal : day.deals()) {
            deal(json, null, deal);
        }
        json.pop();
        json.set("bohniDone", day.bohniDone());
        strings(json, "toCome", day.toCome());
        kanakku(json, day.kanakku());
        json.set("cheapSellersToday", day.cheapSellersToday());
        json.set("cheapSellersNext", day.cheapSellersNext());
        starterLot(json, day.starterLot());
        json.pop();
    }

    /** The welcome-back lot, waiting to be taken (TRD §4.5; Phase 20a), or null. */
    private static void starterLot(JsonWriter json, StarterLot lot) throws IOException {
        if (lot == null) {
            json.json("starterLot", "null");
            return;
        }
        json.object("starterLot");
        json.array("items");
        for (OfferedItem item : lot.items()) {
            offeredItem(json, null, item);
        }
        json.pop();
        json.set("price", lot.price());
        json.set("seen", lot.seen());
        json.pop();
    }

    private static void visit(JsonWriter json, Visit visit) throws IOException {
        json.object();
        json.set("id", visit.id());
        json.set("customerTypeId", visit.customerTypeId());
        nullableString(json, "regularId", visit.regularId());
        json.set("direction", visit.direction().id());
        nullableLong(json, "wantsItemId", visit.wantsItemId());
        OfferedItem brings = visit.brings();
        if (brings == null) {
            json.json("brings", "null");
        } else {
            offeredItem(json, "brings", brings);
        }
        json.set("walkAway", visit.walkAway());
        json.set("openingPrice", visit.openingPrice());
        json.set("patience", visit.patience());
        json.set("patienceMax", visit.patienceMax());
        json.set("mood", visit.mood());
        json.set("status", visit.status().id());
        json.set("calledBack", visit.calledBack());
        json.pop();
    }

    /** An item someone offers: a seller's, or one in an auction's lot. {@code name} is null inside an array. */
    private static void offeredItem(JsonWriter json, String name, OfferedItem item) throws IOException {
        if (name == null) {
            json.object();
        } else {
            json.object(name);
        }
        json.set("itemDefId", item.itemDefId());
        json.set("condition", item.condition());
        nullableString(json, "giveawayClueId", item.giveawayClueId());
        strings(json, "cluesSeen", item.cluesSeen());
        json.pop();
    }

    /** The morning's auction (TRD §4.5; Phase 17), or null. */
    private static void auction(JsonWriter json, Auction auction) throws IOException {
        if (auction == null) {
            json.json("auction", "null");
            return;
        }
        json.object("auction");
        json.set("lotSeq", auction.lotSeq());
        json.set("special", auction.special());
        json.array("lot");
        for (OfferedItem item : auction.lot().items()) {
            offeredItem(json, null, item);
        }
        json.pop();
        json.array("peekIndices");
        for (int index : auction.lot().peekIndices()) {
            json.value(index);
        }
        json.pop();
        json.array("rivals");
        for (RivalState rival : auction.rivals()) {
            json.object();
            json.set("rivalDefId", rival.rivalDefId());
            json.set("budget", rival.budget());
            json.set("estimate", rival.estimate());
            json.set("out", rival.out());
            json.pop();
        }
        json.pop();
        json.set("openingBid", auction.openingBid());
        json.set("currentBid", auction.currentBid());
        json.set("leader", auction.leader());
        json.set("peekRemainingMs", auction.peekRemainingMs());
        json.set("countdownMs", auction.countdownMs());
        json.set("status", auction.status().id());
        json.set("paused", auction.paused());
        json.pop();
    }

    /** The finished day's accounts (TRD §4.5; Phase 19), or null outside the evening. */
    private static void kanakku(JsonWriter json, Kanakku kanakku) throws IOException {
        if (kanakku == null) {
            json.json("kanakku", "null");
            return;
        }
        json.object("kanakku");
        json.set("open", kanakku.isOpen());
        json.set("foundOutChange", kanakku.foundOutChange());
        json.array("deals");
        for (DealRecord deal : kanakku.deals()) {
            deal(json, null, deal);
        }
        json.pop();
        json.pop();
    }

    /** The won lot coming out of its bag (TRD §4.5; Phase 18), or null. */
    private static void reveal(JsonWriter json, Reveal reveal) throws IOException {
        if (reveal == null) {
            json.json("reveal", "null");
            return;
        }
        json.object("reveal");
        json.set("lotSeq", reveal.lotSeq());
        json.array("itemIds");
        for (long id : reveal.itemIds()) {
            json.value(id);
        }
        json.pop();
        json.pop();
    }

    private static void ownedItem(JsonWriter json, OwnedItem item) throws IOException {
        json.object();
        json.set("id", item.id());
        json.set("itemDefId", item.itemDefId());
        json.set("condition", item.condition());
        nullableString(json, "giveawayClueId", item.giveawayClueId());
        strings(json, "cluesSeen", item.cluesSeen());
        json.set("paid", item.paid());
        json.set("acquiredDay", item.acquiredDay());
        if (item.displaySlot() == null) {
            json.json("displaySlot", "null");
        } else {
            json.set("displaySlot", item.displaySlot().intValue());
        }
        nullableLong(json, "reservedByVisit", item.reservedByVisit());
        json.pop();
    }

    private static void haggle(JsonWriter json, Haggle haggle) throws IOException {
        if (haggle == null) {
            json.json("haggle", "null");
            return;
        }
        json.object("haggle");
        json.set("visitId", haggle.visitId());
        json.set("round", haggle.round());
        json.array("offers");
        for (Offer offer : haggle.offers()) {
            json.object();
            json.set("by", offer.by().id());
            json.set("price", offer.price());
            json.set("moodAfter", offer.moodAfter());
            json.set("reasonId", offer.reasonId());
            json.pop();
        }
        json.pop();
        json.set("lastPriceUsed", haggle.lastPriceUsed());
        json.pop();
    }

    /** A deal record, in a list (name null) or under a name. */
    private static void deal(JsonWriter json, String name, DealRecord deal) throws IOException {
        if (name == null) {
            json.object();
        } else {
            json.object(name);
        }
        json.set("seq", deal.seq());
        json.set("visitId", deal.visitId());
        json.set("itemDefId", deal.itemDefId());
        json.set("direction", deal.direction().id());
        json.set("price", deal.price());
        json.set("costBasis", deal.costBasis());
        nullableLong(json, "profit", deal.profit());
        json.set("reputationDelta", deal.reputationDelta());
        nullableString(json, "reputationReasonId", deal.reputationReasonId());
        json.set("walkAway", deal.walkAway());
        json.set("marketPrice", deal.marketPrice());
        json.set("knownFake", deal.knownFake());
        json.set("unknownFake", deal.unknownFake());
        json.set("loanRepaid", deal.loanRepaid());
        json.set("day", deal.day());
        json.pop();
    }

    private static void records(JsonWriter json, Records records) throws IOException {
        json.object("records");
        if (records.bestDealEver() == null) {
            json.json("bestDealEver", "null");
        } else {
            deal(json, "bestDealEver", records.bestDealEver());
        }
        strings(json, "discovered", records.discovered());
        json.object("regulars");
        for (Map.Entry<String, RegularMemory> regular : records.regulars().entrySet()) {
            regular(json, regular.getKey(), regular.getValue());
        }
        json.pop();
        json.set("lastSpecialEpochDay", records.lastSpecialEpochDay());
        json.set("maxEpochDaySeen", records.maxEpochDaySeen());
        nullableString(json, "pendingTeaserId", records.pendingTeaserId());
        json.pop();
    }

    /** A regular's last deal (TRD §4.5; Phase 20a). */
    private static void regular(JsonWriter json, String id, RegularMemory memory) throws IOException {
        json.object(id);
        json.set("itemDefId", memory.itemDefId());
        json.set("price", memory.price());
        json.set("theyBought", memory.theyBought());
        json.set("soldFake", memory.soldFake());
        json.set("day", memory.day());
        json.pop();
    }

    private static void stats(JsonWriter json, Stats stats) throws IOException {
        json.object("stats");
        json.set("firstPlayedEpochDay", stats.firstPlayedEpochDay());
        json.set("lastPlayedEpochDay", stats.lastPlayedEpochDay());
        json.set("daysPlayed", stats.daysPlayed());
        json.set("gameDaysStarted", stats.gameDaysStarted());
        json.set("gameDaysFinished", stats.gameDaysFinished());
        json.set("haggles", stats.haggles());
        json.set("deals", stats.deals());
        json.set("playTimeMs", stats.playTimeMs());
        nullableLong(json, "playTimeToShopMs", stats.playTimeToShopMs());
        json.pop();
    }

    private static void strings(JsonWriter json, String key, List<String> values) throws IOException {
        json.array(key);
        for (String value : values) {
            json.value(value);
        }
        json.pop();
    }

    private static void nullableString(JsonWriter json, String key, String value) throws IOException {
        if (value == null) {
            json.json(key, "null");
        } else {
            json.set(key, value);
        }
    }

    private static void nullableLong(JsonWriter json, String key, Long value) throws IOException {
        if (value == null) {
            json.json(key, "null");
        } else {
            json.set(key, value.longValue());
        }
    }
}
