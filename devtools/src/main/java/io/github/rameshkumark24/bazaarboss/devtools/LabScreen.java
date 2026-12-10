package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.MoodFace;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleLab;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.List;
import java.util.Map;

/**
 * The haggle lab's screen (PRD F2 AC9, F3 AC3): pick a customer type, the way they trade, an item, a habit and
 * a seed, then play, and read each round with the customer's face, mood and patience; or count a week of the
 * game's customers by personality, women and men. It shows the walk-away price, which a player never sees (DR7):
 * debug builds and the desktop window only.
 */
final class LabScreen extends DevScreen {

    private static final float FACE = 48;

    private final ContentPack pack;
    private final DevFaces faces;
    private final List<String> types;
    private final List<String> items;
    private final List<String> habits;
    private final GameButton typeButton;
    private final GameButton wayButton;
    private final GameButton itemButton;
    private final GameButton habitButton;
    private final GameButton seedButton;
    private final Table results = new Table();
    private int type;
    private int item;
    private int habit;
    private boolean theySell;
    private long seed = 1;

    LabScreen(DevContext game) {
        super(game, "Haggle lab");
        pack = game.pack();
        faces = new DevFaces(styles.density);
        types = HaggleLab.typeIds(pack);
        items = HaggleLab.itemIds(pack);
        habits = HaggleLab.habitIds();
        theySell = HaggleLab.theySell(pack, types.get(0));
        typeButton = picker(() -> {
            type = (type + 1) % types.size();
            theySell = HaggleLab.theySell(pack, types.get(type));
        });
        wayButton = picker(() -> theySell = !theySell);
        itemButton = picker(() -> item = (item + 1) % items.size());
        habitButton = picker(() -> habit = (habit + 1) % habits.size());
        seedButton = picker(() -> seed++);
        body.add(wrapped("Only this lab shows the walk-away price: a player never sees it (DR7). Tap a choice to"
                + " change it.", Type.CAPTION, Palette.TEXT_MUTED)).growX().left().row();
        for (GameButton choice : new GameButton[] {typeButton, wayButton, itemButton, habitButton, seedButton}) {
            body.add(choice).left().padTop(Space.S8).row();
        }
        Table actions = new Table();
        actions.add(GameButton.labelled(styles, GameButton.Kind.PRIMARY, "Play").onTap(this::play))
                .padRight(Space.GAP);
        actions.add(GameButton.labelled(styles, GameButton.Kind.SECONDARY, "Count a week").onTap(this::week));
        body.add(actions).left().padTop(Space.S16).row();
        results.top().left();
        body.add(results).growX().left().padTop(Space.S16).row();
        showChoices();
    }

    @Override
    void left() {
        faces.dispose();
    }

    private GameButton picker(Runnable next) {
        return GameButton.labelled(styles, GameButton.Kind.SECONDARY, "").onTap(() -> {
            next.run();
            showChoices();
        });
    }

    private void showChoices() {
        String typeId = types.get(type);
        boolean both = HaggleLab.theySell(pack, typeId) && HaggleLab.theyBuy(pack, typeId);
        typeButton.setText("Customer: " + typeId + " (" + HaggleLab.personalityOf(pack, typeId) + ")");
        wayButton.setText(theySell ? "They sell: you buy" : "They buy: you sell");
        wayButton.setDisabled(!both);
        itemButton.setText("Item: " + Strings.text(HaggleLab.itemLineId(pack, items.get(item))));
        habitButton.setText("Habit: " + habits.get(habit));
        seedButton.setText("Seed: " + seed);
    }

    private void play() {
        clearResults();
        HaggleLab.Run run = HaggleLab.play(pack, types.get(type), theySell, items.get(item), habits.get(habit), seed);
        HaggleView opening = run.opening();
        line(Strings.text(opening.customerLineId()) + " over " + Strings.text(opening.itemLineId()) + ", worth "
                + rupees(run.worth()) + ". Walk-away price: " + rupees(run.walkAway()) + ".", Type.BODY, Palette.TEXT);
        round("Opens at " + rupees(opening.priceOnTable()), said(opening), opening);
        int number = 1;
        for (HaggleLab.Round round : run.rounds()) {
            String answer;
            if (round.answer() == HaggleLab.Answer.DEAL) {
                answer = "Deal at " + rupees(round.price()) + ".";
            } else if (round.answer() == HaggleLab.Answer.WALK) {
                answer = "No deal. " + Strings.text(round.lessonLineId());
            } else {
                answer = said(round.after());
            }
            round(number++ + ". " + move(round), answer, round.after());
        }
        String end;
        if (run.deal()) {
            long under = theySell ? run.worth() - run.dealPrice() : run.dealPrice() - run.worth();
            end = "Deal at " + rupees(run.dealPrice()) + ": " + rupees(Math.abs(under))
                    + (under >= 0 ? " better" : " worse") + " than its worth, for you.";
        } else {
            end = "No deal.";
        }
        if (run.badFaith()) {
            end += " In bad faith: it costs reputation (DR22).";
        }
        line(end, Type.LABEL, Palette.TEXT);
    }

    private void week() {
        clearResults();
        HaggleLab.Week week = HaggleLab.week(pack, seed);
        line("A week from seed " + seed + ": " + week.customers() + " customers, the player taking each price the"
                + " cash covers.", Type.BODY, Palette.TEXT);
        for (Map.Entry<String, Integer> count : week.byPersonality().entrySet()) {
            line(count.getKey() + ": " + count.getValue(), Type.BODY, Palette.TEXT);
        }
        line("Women " + week.women() + ", men " + week.men() + ".", Type.BODY, Palette.TEXT);
        line(week.metEveryone() ? "Every personality, and women as well as men (F3 AC3)."
                : "Missing: " + joined(week.missing()) + " (BUILD-PLAN K16).", Type.LABEL, Palette.TEXT);
    }

    private void clearResults() {
        results.clearChildren();
        // The images just cleared were the only ones showing these textures.
        faces.dispose();
    }

    /** A round: the customer's face as it left them, what happened, and their mood and patience. */
    private void round(String what, String answer, HaggleView after) {
        Image face = new Image(new TextureRegionDrawable(faces.face(seed, after.customerIsWoman(),
                MoodFace.moodOf(after.moodWordId()), FACE)));
        Table text = new Table();
        text.add(wrapped(what, Type.LABEL, Palette.TEXT)).growX().left().row();
        text.add(wrapped(answer, Type.BODY, Palette.TEXT_MUTED)).growX().left().row();
        text.add(wrapped(Strings.text(after.aboutCustomer(after.moodWordId())) + ", patience " + after.patience()
                + " of " + after.patienceMax(), Type.CAPTION, Palette.TEXT_MUTED)).growX().left();
        results.add(face).size(FACE).top().padTop(Space.ROW).padRight(Space.S12);
        results.add(text).growX().top().left().padTop(Space.ROW).row();
    }

    private void line(String text, Type type, Color color) {
        results.add(wrapped(text, type, color)).colspan(2).growX().left().padTop(Space.ROW).row();
    }

    private static String move(HaggleLab.Round round) {
        Habit.Move.Kind kind = round.move();
        switch (kind) {
            case OFFER:
                return "Offer " + rupees(round.offered());
            case ACCEPT:
                return "Accept";
            case LAST_PRICE:
                return "Last price?";
            default:
                return "Walk away";
        }
    }

    /** The customer's last line, as the haggle screen shows it. */
    private static String said(HaggleView view) {
        List<HaggleView.Line> lines = view.offers();
        for (int i = lines.size() - 1; i >= 0; i--) {
            HaggleView.Line line = lines.get(i);
            if (!line.byPlayer()) {
                return "“" + Strings.price(view.aboutCustomer(line.reasonId()), line.price()) + "”";
            }
        }
        return "";
    }

    /** "a, b": String.join is Android 8's, past the Android 7 floor. */
    private static String joined(List<String> words) {
        StringBuilder text = new StringBuilder();
        for (String word : words) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(word);
        }
        return text.toString();
    }

    private static String rupees(long amount) {
        return IndianNumberFormat.rupees(amount);
    }
}
