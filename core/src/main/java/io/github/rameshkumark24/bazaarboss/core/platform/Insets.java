package io.github.rameshkumark24.bazaarboss.core.platform;

/** The edges the game mustn't draw controls under, in screen pixels (DV-3; DESIGN §10, question 8). */
public final class Insets {

    public static final Insets NONE = new Insets(0, 0, 0, 0);

    public final int top;
    public final int bottom;
    public final int left;
    public final int right;

    public Insets(int top, int bottom, int left, int right) {
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Insets)) {
            return false;
        }
        Insets that = (Insets) other;
        return top == that.top && bottom == that.bottom && left == that.left && right == that.right;
    }

    @Override
    public int hashCode() {
        return ((top * 31 + bottom) * 31 + left) * 31 + right;
    }

    @Override
    public String toString() {
        return "insets top " + top + ", bottom " + bottom + ", left " + left + ", right " + right;
    }
}
