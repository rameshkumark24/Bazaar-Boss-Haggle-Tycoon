package io.github.rameshkumark24.bazaarboss.core.art;

/** A filled area for {@link Canvas}, in its units, measured from the top left with y going down. */
public interface Shape {

    /** The signed distance from this point to the edge: negative inside, positive outside. */
    float distance(float x, float y);

    float left();

    float top();

    float right();

    float bottom();
}
