package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import org.junit.jupiter.api.Test;

/** What an Inspect costs mid-haggle (Q4; HE-12), and where DR22's fake half begins. */
class InspectRulesTest {

    @Test
    void aLook_costsAPointOfPatience_andIsntARound() {
        Visit visit = Haggles.seller(400, 800, 3, 20);
        Haggle haggle = Haggles.opened(visit);
        int offers = haggle.offers().size();
        Response response = HaggleRules.inspected(visit, haggle);
        assertEquals(Response.Kind.COUNTER, response.kind(), "the haggle goes on");
        assertEquals(2, visit.patience());
        assertEquals(20, visit.mood(), "mood stays");
        assertEquals(800, haggle.tablePrice(), "the table stays");
        assertEquals(offers, haggle.offers().size(), "no offer in the history");
        assertEquals(VisitStatus.HAGGLING, visit.status());
    }

    @Test
    void he12_theLookThatTakesTheLastPoint_endsTheHaggle_withItsLesson() {
        Visit visit = Haggles.seller(400, 800, 1, 20);
        Haggle haggle = Haggles.opened(visit);
        Response response = HaggleRules.inspected(visit, haggle);
        assertEquals(Response.Kind.WALK, response.kind());
        assertEquals(LineId.LESSON_INSPECTED, response.lessonLineId());
        assertEquals(0, visit.patience());
        assertEquals(VisitStatus.LEFT, visit.status());
    }

    /**
     * HE-12, through the view: Inspect warns that a look will end the haggle exactly when the rule ends it, at every
     * patience a customer can have (Phase 15a: the screen once worked it out itself).
     */
    @Test
    void he12_theViewSaysALookEndsTheHaggle_exactlyWhenTheRuleEndsIt() {
        int maxPatience = 0;
        for (CustomerTypeDef type : Haggles.PACK.customerTypes()) {
            maxPatience = Math.max(maxPatience, Haggles.PACK.personality(type.personalityId()).patienceStart());
        }
        assertTrue(maxPatience >= 2, "some customer starts with more than one point");
        for (int patience = 1; patience <= maxPatience; patience++) {
            Visit visit = Haggles.seller(400, 800, patience, 20);
            Haggle haggle = Haggles.opened(visit);
            HaggleView view = HaggleView.of(visit, haggle, Haggles.PACK.customerType(Packs.WALK_IN_SELLER),
                    Haggles.emotional(), Haggles.PACK.item(Packs.BRASS_LAMP), visit.brings().condition(), 700,
                    Haggles.STEPS, 10_000);
            Response look = HaggleRules.inspected(visit, haggle);
            assertEquals(look.kind() == Response.Kind.WALK, view.lookEndsHaggle(), "patience " + patience);
            assertEquals(patience == 1, view.lookEndsHaggle(), "a look costs one point: only the last ends it");
        }
    }

    @Test
    void dr22_aKnownFakeSoldAboveItsScrapValue_isBadFaith_atOrBelowIsFair() {
        assertTrue(BadFaith.soldKnownFake(true, 150, 151));
        assertFalse(BadFaith.soldKnownFake(true, 150, 150), "at its worth is fair");
        assertFalse(BadFaith.soldKnownFake(true, 150, 100));
        assertFalse(BadFaith.soldKnownFake(false, 150, 700), "unknowing: Q5's, at day end (Phase 19)");
    }
}
