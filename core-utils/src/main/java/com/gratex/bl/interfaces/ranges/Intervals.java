package com.gratex.bl.interfaces.ranges;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Function;

/** vstupne Iterable musi byt sort-nute  */
public class Intervals {

    private static class CloseableIterable<A, B, T> implements Iterable<B>{
        private final Iterable<? extends A> i;
        private final Function<A, T> fn;
        private final boolean distinct;

        private final Function<A, Integer> fnWeight;

        CloseableIterable(Iterable<? extends A> i, Function<A, T> fn, boolean distinct, Function<A, Integer> fnWeight) {
            this.i = i;
            this.fn = fn;
            this.distinct = distinct;
            this.fnWeight = fnWeight;
        }

        private static class CloseableIterator<A, B, T> implements Iterator<B>, AutoCloseable{
            private final Iterator<? extends A> it;
            private final Function<A, T> fn;
            private final boolean distinct;

            private final Function<A, Integer> fnWeight;

            public CloseableIterator(Iterator<? extends A> i, Function<A, T> fn, boolean distinct, Function<A, Integer> fnWeight) {
                this.it = i;
                this.fn = fn;
                this.distinct = distinct;
                this.fnWeight = fnWeight;

                if(distinct){
                    doNext();
                }
            }

            T last = null;
            int lastWeight = 0;

            @Override
            public boolean hasNext() {
                if(distinct) {
                    return last != null;
                }
                return it.hasNext();
            }

            void doNext() {
                if(it.hasNext()){
                    A a = it.next();
                    T t = fn.apply(a);
                    int w = fnWeight == null ? 0 : fnWeight.apply(a);

                    if(last != null){
                        while (t != null && Objects.equals(last, t)){
                            if(it.hasNext()){
                                a = it.next();
                                t = fn.apply(a);
                                w = fnWeight == null ? 0 : fnWeight.apply(a);
                            }else{
                                t = null;
                                w = 0;
                            }
                        }
                    }
                    last = t;
                    lastWeight = w;
                }else{
                    last = null;
                    lastWeight = 0;
                }
            }

            @Override
            public B next() {
                if (distinct) {
                    if(last == null){
                        throw new NoSuchElementException();
                    }

                    T v = last;
                    int w = lastWeight;

                    doNext();

                    if(fnWeight != null){
                        return (B) new WeightedValue<T>(v, w);
                    }

                    return (B)v;
                }

                A a = it.next();
                T x = fn.apply(a);

                if(fnWeight != null){
                    int w = fnWeight.apply(a);
                    return (B) new WeightedValue<T>(x, w);
                }

                return (B) x;
            }

            @Override
            public void close() throws Exception {
                if(it instanceof AutoCloseable){
                    ((AutoCloseable) it).close();
                }
            }
        }

        @Override
        public Iterator<B> iterator() {
            return new CloseableIterator<A, B, T>(i.iterator(), fn, distinct, fnWeight);
        }
    }

    public static <A, T> Iterable<T> map(Iterable<? extends A> i, Function<A, T> fn){
        return new CloseableIterable<A, T, T>(i, fn, false, null);
    }

    public static <A, T> Iterable<T> map(Iterable<? extends A> i, boolean distinct, Function<A, T> fn){
        return new CloseableIterable<A, T, T>(i, fn, distinct, null);
    }

    public static <A, T> Iterable<WeightedValue<T>> map(Iterable<? extends A> i, boolean distinct, Function<A, T> fn, Function<A, Integer> fnWeight){
        return new CloseableIterable<A, WeightedValue<T>, T>(i, fn, distinct, fnWeight);
    }

    public static <T> Interval<T> create(Iterable<T> i){
        return ListInterval.apply(i);
    }

    public static <T> Interval<Range<T>> create(Iterable<T> i, int size){
        return ListInterval.apply(i, size);
    }

    public static <T> Interval<Range<T>> create(Iterable<WeightedValue<T>> i, int size, int maxWeight){
        return ListInterval.apply(i, size, maxWeight);
    }

}
