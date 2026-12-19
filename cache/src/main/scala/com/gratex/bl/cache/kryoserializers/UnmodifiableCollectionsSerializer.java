package com.gratex.bl.cache.kryoserializers;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.util.*;

/**
 * A kryo {@link Serializer} for unmodifiable {@link Collection}s and {@link Map}s
 * created via {@link Collections}.
 */
public class UnmodifiableCollectionsSerializer extends Serializer<Object> {

    @Override
    public Object read(final Kryo kryo, final Input input, final Class<? extends Object> clazz) {
        final int ordinal = input.readInt( true );
        final UnmodifiableCollection unmodifiableCollection = UnmodifiableCollection.values()[ordinal];
        final Object sourceCollection = kryo.readClassAndObject( input );
        return unmodifiableCollection.create( sourceCollection );
    }

    @Override
    public void write(final Kryo kryo, final Output output, final Object object) {
        try {
            final UnmodifiableCollection unmodifiableCollection = UnmodifiableCollection.valueOfType( object.getClass() );
            // the ordinal could be replaced by s.th. else (e.g. a explicitely managed "id")
            output.writeInt( unmodifiableCollection.ordinal(), true );

            kryo.writeClassAndObject( output, unmodifiableCollection.get( object ) );
        } catch ( final RuntimeException e ) {
            // Don't eat and wrap RuntimeExceptions because the ObjectBuffer.write...
            // handles SerializationException specifically (resizing the buffer)...
            throw e;
        } catch ( final Exception e ) {
            throw new RuntimeException( e );
        }
    }

    @Override
    public Object copy(Kryo kryo, Object original) {
        try {
            final UnmodifiableCollection unmodifiableCollection = UnmodifiableCollection.valueOfType( original.getClass() );
            Object sourceCollectionCopy = kryo.copy(unmodifiableCollection.get(original));
            return unmodifiableCollection.create( sourceCollectionCopy );
        } catch ( final RuntimeException e ) {
            // Don't eat and wrap RuntimeExceptions
            throw e;
        } catch ( final Exception e ) {
            throw new RuntimeException( e );
        }
    }

    private enum UnmodifiableCollection {
        COLLECTION( Collections.unmodifiableCollection(List.of("")).getClass() ){
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableCollection( (Collection<?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new ArrayList((List<?>) sourceCollection);
            }
        },
        RANDOM_ACCESS_LIST( Collections.unmodifiableList( new ArrayList<Void>() ).getClass() ){
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableList( (List<?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new ArrayList((List<?>) sourceCollection);
            }
        },
        LIST( Collections.unmodifiableList( new LinkedList<Void>() ).getClass() ){
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableList( (List<?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new ArrayList((List<?>) sourceCollection);
            }
        },
        SET( Collections.unmodifiableSet( new HashSet<Void>() ).getClass() ){
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableSet( (Set<?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new LinkedHashSet((Set<?>) sourceCollection);
            }
        },
        SORTED_SET( Collections.unmodifiableSortedSet( new TreeSet<Void>() ).getClass() ){
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableSortedSet( (SortedSet<?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new TreeSet((Set<?>) sourceCollection);
            }
        },
        MAP( Collections.unmodifiableMap( new HashMap<Void, Void>() ).getClass() ) {

            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableMap( (Map<?, ?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new LinkedHashMap((Map<?, ?>) sourceCollection);
            }
        },
        SORTED_MAP( Collections.unmodifiableSortedMap( new TreeMap<Void, Void>() ).getClass() ) {
            @Override
            public Object create( final Object sourceCollection ) {
                return Collections.unmodifiableSortedMap( (SortedMap<?, ?>) sourceCollection );
            }

            @Override
            public Object get(Object sourceCollection) {
                return new TreeMap((Map<?, ?>) sourceCollection);
            }
        };

        private final Class<?> type;

        UnmodifiableCollection( final Class<?> type ) {
            this.type = type;
        }

        /**
         * @param sourceCollection
         */
        public abstract Object create( Object sourceCollection );
        public abstract Object get( Object sourceCollection );

        static UnmodifiableCollection valueOfType( final Class<?> type ) {
            for( final UnmodifiableCollection item : values() ) {
                if ( item.type.equals( type ) ) {
                    return item;
                }
            }
            throw new IllegalArgumentException( "The type " + type + " is not supported." );
        }

    }

    /**
     * Creates a new {@link UnmodifiableCollectionsSerializer} and registers its serializer
     * for the several unmodifiable Collections that can be created via {@link Collections},
     * including {@link Map}s.
     *
     * @param kryo the {@link Kryo} instance to set the serializer on.
     *
     * @see Collections#unmodifiableCollection(Collection)
     * @see Collections#unmodifiableList(List)
     * @see Collections#unmodifiableSet(Set)
     * @see Collections#unmodifiableSortedSet(SortedSet)
     * @see Collections#unmodifiableMap(Map)
     * @see Collections#unmodifiableSortedMap(SortedMap)
     */
    public static void registerSerializers( final Kryo kryo ) {
        final UnmodifiableCollectionsSerializer serializer = new UnmodifiableCollectionsSerializer();
        UnmodifiableCollection.values();
        for ( final UnmodifiableCollection item : UnmodifiableCollection.values() ) {
            kryo.register( item.type, serializer );
        }
    }

}
