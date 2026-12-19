// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.utils.either;

import java.util.NoSuchElementException;
import java.util.function.Function;

/**
 * Discriminated union that holds either a <em>left</em> value of type {@code A} or a
 * <em>right</em> value of type {@code B}, never both.
 *
 * <p>The base class is the neutral case: {@link #isLeft()} and {@link #isRight()} both return
 * {@code false}, and the accessors throw {@link NoSuchElementException}. Concrete subclasses
 * {@link Left} and {@link Right} override the corresponding side.</p>
 *
 * @param <A> type of the left value
 * @param <B> type of the right value
 */
public abstract class Either<A, B> {

    /**
     * Tells whether this instance holds a left value.
     *
     * @return {@code true} for {@link Left}; {@code false} otherwise
     */
    public boolean isLeft() {
        return false;
    }

    /**
     * Tells whether this instance holds a right value.
     *
     * @return {@code true} for {@link Right}; {@code false} otherwise
     */
    public boolean isRight() {
        return false;
    }

    /**
     * Returns the left value.
     *
     * @return the left value, never {@code null} for {@link Left}
     * @throws NoSuchElementException if this instance does not hold a left value
     */
    public A getLeft() {
        throw new NoSuchElementException();
    }

    /**
     * Returns the right value.
     *
     * @return the right value, never {@code null} for {@link Right}
     * @throws NoSuchElementException if this instance does not hold a right value
     */
    public B getRight() {
        throw new NoSuchElementException();
    }

    /**
     * Returns a projection that operates on the left value, allowing {@code map}/{@code flatMap}
     * without an explicit type test.
     *
     * @return left projection backed by this instance
     */
    public LeftProjection left() {
        return new LeftProjection();
    }

    /**
     * Returns a projection that operates on the right value, allowing {@code map}/{@code flatMap}
     * without an explicit type test.
     *
     * @return right projection backed by this instance
     */
    public RightProjection right() {
        return new RightProjection();
    }

    /**
     * View over the left side of the enclosing {@link Either}.
     *
     * <p>Mapping is a no-op when the enclosing instance is a {@link Right}: the original instance
     * is returned with an adjusted static type.</p>
     */
    public class LeftProjection implements Projection<A> {

        /**
         * Maps the left value with the supplied function, leaving a right value untouched.
         *
         * @param f mapping function applied to the left value
         * @param <C> type of the mapped left value
         * @return a new {@link Left} holding the mapped value, or this instance cast when right
         */
        public <C> Either<C, B> map(Function<A, C> f) {
            if (isLeft()) {
                return new Left<>(f.apply(getLeft()));
            }
            return (Either<C, B>) Either.this;
        }

        /**
         * Flat-maps the left value with the supplied function, leaving a right value untouched.
         *
         * @param f function producing the next {@link Either} from the left value
         * @param <C> type of the next left value
         * @param <D> type of the next right value
         * @return the {@link Either} produced by {@code f}, or this instance cast when right
         */
        public <C, D> Either<C, D> flatMap(Function<A, Either<C, D>> f) {
            if (isLeft()) {
                return f.apply(getLeft());
            }
            return (Either<C, D>) Either.this;
        }

        /**
         * Returns the left value of the enclosing instance.
         *
         * @return left value
         * @throws NoSuchElementException if the enclosing instance is a {@link Right}
         */
        @Override
        public A get() {
            return getLeft();
        }
    }

    /**
     * View over the right side of the enclosing {@link Either}.
     *
     * <p>Mapping is a no-op when the enclosing instance is a {@link Left}: the original instance
     * is returned with an adjusted static type.</p>
     */
    public class RightProjection implements Projection<B> {

        /**
         * Maps the right value with the supplied function, leaving a left value untouched.
         *
         * @param f mapping function applied to the right value
         * @param <C> type of the mapped right value
         * @return a new {@link Right} holding the mapped value, or this instance cast when left
         */
        public <C> Either<A, C> map(Function<B, C> f) {
            if (isRight()) {
                return new Right<>(f.apply(getRight()));
            }
            return (Either<A, C>) Either.this;
        }

        /**
         * Flat-maps the right value with the supplied function, leaving a left value untouched.
         *
         * @param f function producing the next {@link Either} from the right value
         * @param <C> type of the next left value
         * @param <D> type of the next right value
         * @return the {@link Either} produced by {@code f}, or this instance cast when left
         */
        public <C, D> Either<C, D> flatMap(Function<B, Either<C, D>> f) {
            if (isRight()) {
                return f.apply(getRight());
            }
            return (Either<C, D>) Either.this;
        }

        /**
         * Returns the right value of the enclosing instance.
         *
         * @return right value
         * @throws NoSuchElementException if the enclosing instance is a {@link Left}
         */
        @Override
        public B get() {
            return getRight();
        }
    }

    /**
     * Common contract of the left and right views.
     *
     * @param <T> type of the value exposed by the projection
     */
    public interface Projection<T> {

        /**
         * Returns the projected value.
         *
         * @return value of the projected side
         */
        T get();
    }
}
