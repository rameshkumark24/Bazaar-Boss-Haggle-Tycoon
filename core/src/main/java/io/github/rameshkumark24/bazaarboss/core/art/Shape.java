package io.github.rameshkumark24.bazaarboss.core.art;

/** A filled area for {@link Canvas}, in its units, measured from the top left with y going down. */
public interface Shape {

    /**
     * The signed distance from this point to the edge: negative inside, positive outside. It must be exact
     * within {@code near} of the edge; further away, any value with the right sign and at least {@code near} in
     * size will do, since only the last pixel before an edge is shaded. {@code near} is a pixel or so, in units.
     */
    float distance(float x, float y, float near);

    float left();

    float top();

    float right();

    float bottom();
}
