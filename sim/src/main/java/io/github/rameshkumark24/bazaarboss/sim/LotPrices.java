package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the morning's lots go for when only the rivals bid (KNOWN ISSUES K26; Phase 20): the price the player has to
 * beat, as a share of what the lot is worth, for small, middling and big lots. A lot nobody bids on is a wasted
 * morning.
 */
final class LotPrices {

    /** Mornings in the committed report. */
    static final int LOTS = 4_000;
    /** Worth below this is a small lot, and below the next a middling one, ₹. */
    private static final long[] BANDS = {2_500, 5_000, Long.MAX_VALUE};
    private static final String[] NAMES = {"under 2500", "2500 to 4999", "5000 and up"};

    /** The lots of one size. */
    static final class Band {
        final String name;
        int lots;
        int unsold;
        long worth;
        long soldWorth;
        long price;

        private Band(String name) {
            this.name = name;
        }

        /** What the sold ones went for, in percent of their worth. */
        long pricePercent() {
            return soldWorth == 0 ? 0 : price * 100 / soldWorth;
        }
    }

    private final List<Band> bands;

    private LotPrices(List<Band> bands) {
        this.bands = Collections.unmodifiableList(bands);
    }

    static LotPrices run(ContentPack pack, int lots) {
        List<Band> bands = new ArrayList<>();
        for (String name : NAMES) {
            bands.add(new Band(name));
        }
        for (long seed = 1; seed <= lots; seed++) {
            Rng rng = Rng.seeded(seed);
            Lot lot = LotFactory.make(pack, Long.MAX_VALUE / Bp.WHOLE, rng);
            long worth = 0;
            for (OfferedItem item : lot.items()) {
                worth += VisitFactory.worth(pack.item(item.itemDefId()), item.condition(), pack.tuning());
            }
            Auction auction = AuctionRules.open(seed, lot, pack, rng);
            while (auction.status().running()) {
                AuctionRules.tick(auction, AuctionRules.MAX_STEP_MS, pack, rng);
            }
            int i = 0;
            while (worth >= BANDS[i]) {
                i++;
            }
            Band band = bands.get(i);
            band.lots++;
            band.worth += worth;
            if (Auction.NOBODY.equals(auction.leader())) {
                band.unsold++;
            } else {
                band.soldWorth += worth;
                band.price += auction.currentBid();
            }
        }
        return new LotPrices(bands);
    }

    List<Band> bands() {
        return bands;
    }

    int unsold() {
        int unsold = 0;
        for (Band band : bands) {
            unsold += band.unsold;
        }
        return unsold;
    }

    /** The committed report: whole numbers only. */
    String csv() {
        StringBuilder csv = new StringBuilder("lot_worth,lots,unsold,mean_worth,mean_price,price_pct_of_worth\n");
        for (Band band : bands) {
            int sold = band.lots - band.unsold;
            csv.append(band.name).append(',').append(band.lots).append(',').append(band.unsold).append(',')
                    .append(band.worth / Math.max(1, band.lots)).append(',').append(band.price / Math.max(1, sold))
                    .append(',').append(band.pricePercent()).append('\n');
        }
        return csv.toString();
    }

    /** What the run says of it, in one line. */
    String verdict() {
        StringBuilder line = new StringBuilder("Lots with only the rivals bidding: " + unsold() + " unsold; the rest went for");
        for (Band band : bands) {
            line.append(' ').append(band.pricePercent()).append("% (").append(band.name).append("),");
        }
        line.setLength(line.length() - 1);
        return line.append(" of their worth.").toString();
    }
}
