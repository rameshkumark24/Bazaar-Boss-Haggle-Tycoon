package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * DR1: one currency, cash, earned only by playing. Wallet is the only class that changes it (LLD §2.4), and its
 * methods are named for game events: there's no plain "add" a purchase or an ad could call (DR36).
 */
class Dr01OneCurrencyTest {

    /** Every way cash can move. A new one is a new game event: add it here, and to DR1's review. */
    private static final Set<String> CASH_EVENTS = new TreeSet<>(Arrays.asList("payForPurchase"));

    @Test
    void dr01_onlyTheWalletChangesCash_throughMethodsNamedForGameEvents() {
        Set<String> changes = new TreeSet<>();
        for (Method method : Wallet.class.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && method.getReturnType() == Outcome.class) {
                changes.add(method.getName());
            }
        }
        assertEquals(CASH_EVENTS, changes);
    }

    @Test
    void dr01_playerStateHasNoWayToSetCash() {
        for (Method method : PlayerState.class.getDeclaredMethods()) {
            assertFalse(Modifier.isPublic(method.getModifiers()) && method.getParameterCount() > 0,
                    "PlayerState." + method.getName() + " takes arguments: cash changes only through Wallet");
        }
        for (Field field : PlayerState.class.getDeclaredFields()) {
            assertFalse(Modifier.isPublic(field.getModifiers()), "PlayerState." + field.getName() + " is public");
        }
    }
}
