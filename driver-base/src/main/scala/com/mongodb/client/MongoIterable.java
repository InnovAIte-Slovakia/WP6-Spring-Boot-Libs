package com.mongodb.client;

import java.io.IOException;
import java.util.function.Consumer;

public interface MongoIterable<TResult> extends Iterable<TResult> {

    MongoCursor<TResult> iterator();

    TResult first();

    @Override
    default void forEach(Consumer<? super TResult> block){
        MongoCursor<TResult> c = iterator();
        try {
            while (c.hasNext()) {
                block.accept(c.next());
            }
        }finally {
            try {
                c.close();
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage() ,e);
            }
        }
    }

}
