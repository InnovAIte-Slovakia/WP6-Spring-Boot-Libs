package com.gratex.bl.cache.kryoserializers;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;

public class ListExtSerializer extends Serializer<ListExt> {
    
    private static final BiMap<DslModelItem, Integer> biMap = HashBiMap.create();

    @Override
    public void write(Kryo kryo, Output output, ListExt object) {
        DslModelItem m = object.getModel();

        int i;
        synchronized (biMap){
            Integer ind = biMap.get(m);
            if(ind == null){
                ind = biMap.size();
                biMap.put(m, ind);
            }
            i = ind;
        }

        output.writeInt(i);
        output.writeInt(object.size());

        for(Object z : object){
            kryo.writeClassAndObject(output, z);
        }
    }

    @Override
    public ListExt read(Kryo kryo, Input input, Class<? extends ListExt> type) {
        int i = input.readInt();
        int size = input.readInt();

        DslModelItem a;
        synchronized (biMap) {
            a = biMap.inverse().get(i);
        }

        try {
            ListExt l;

            if ( a instanceof DslObject)
                l = new ListExt((DslObject)a);
            else
                l = new ListExt((DslOneOf)a);

            for(int j = 0; j < size; j++){
                MapExt v = (MapExt)kryo.readClassAndObject(input);
                l.add(v);
            }
            return l;
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }

    }
}
