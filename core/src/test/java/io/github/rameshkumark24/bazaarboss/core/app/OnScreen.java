package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Genie;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import java.util.List;

/** What {@link WholeApp} finds among the actors on screen, as a player would: the words, the genies, and what to tap. */
final class OnScreen {

    private OnScreen() {
    }

    static void read(Actor actor, List<String> words) {
        if (!actor.isVisible()) {
            return;
        }
        if (actor instanceof GameButton) {
            GameButton button = (GameButton) actor;
            words.add(button.accessibleName());
            // The line under its label, where it has one (Phase 30i).
            if (button.getChildren().size > 1) {
                read(button.getChildren().get(1), words);
            }
        } else if (actor instanceof DfLabel) {
            words.add(((DfLabel) actor).getText().toString());
        } else if (actor instanceof Group) {
            for (Actor child : ((Group) actor).getChildren()) {
                read(child, words);
            }
        }
    }

    static void tapOn(Actor found) {
        for (InputEvent.Type type : new InputEvent.Type[] {InputEvent.Type.touchDown, InputEvent.Type.touchUp}) {
            InputEvent event = new InputEvent();
            event.setType(type);
            event.setTouchFocus(false);
            found.fire(event);
        }
    }

    static void find(Actor actor, List<Genie> genies) {
        if (actor.isVisible() && actor instanceof Genie) {
            genies.add((Genie) actor);
        } else if (actor.isVisible() && actor instanceof Group) {
            for (Actor child : ((Group) actor).getChildren()) {
                find(child, genies);
            }
        }
    }

    static void collect(Actor actor, List<DfLabel> labels) {
        if (actor instanceof DfLabel) {
            labels.add((DfLabel) actor);
        } else if (actor instanceof Group && actor.isVisible()) {
            for (Actor child : ((Group) actor).getChildren()) {
                collect(child, labels);
            }
        }
    }

    static boolean taps(Actor actor) {
        for (EventListener listener : actor.getListeners()) {
            if (listener instanceof TapListener) {
                return true;
            }
        }
        return false;
    }

    static Actor saying(Actor in, String says) {
        if (in instanceof GameButton ? ((GameButton) in).accessibleName().equals(says)
                : in instanceof DfLabel && ((DfLabel) in).getText().toString().equals(says)) {
            return in;
        }
        if (in instanceof Group) {
            for (Actor child : ((Group) in).getChildren()) {
                Actor found = saying(child, says);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
