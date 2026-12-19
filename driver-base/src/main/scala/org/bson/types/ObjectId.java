package org.bson.types;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.UUID;

public class ObjectId implements Comparable<ObjectId> {

    private final static String HEX_STRING = "0123456789ABCDEF";

    final UUID val;

    public ObjectId() {
        val = UUID.randomUUID();
    }

    public ObjectId(String val) {
        if (val == null) {
            this.val = null;
        } else if (val.contains("-")) {
            this.val = UUID.fromString(val);
        } else if (val.length() == 24) {
            byte[] b = hexStringToByteArray(val);
            ByteBuffer bb = ByteBuffer.wrap(b);
            this.val = new UUID(bb.getLong(), bb.getInt());
        } else {
            byte[] b = hexStringToByteArray(val);
            ByteBuffer bb = ByteBuffer.wrap(b);
            this.val = new UUID(bb.getLong(), bb.getLong());
        }
    }

    @Override
    public String toString() {
        return toHexString();
    }

    public String toHexString() {
        return val.toString().toLowerCase();
    }

    public byte[] toByteArray() {
        ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
        bb.putLong(val.getMostSignificantBits());
        bb.putLong(val.getLeastSignificantBits());
        return bb.array();
    }

    @Override
    public int compareTo(ObjectId o) {
        return val.compareTo(o.val);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ObjectId objectId = (ObjectId) o;
        return Objects.equals(val, objectId.val);
    }

    @Override
    public int hashCode() {
        return Objects.hash(val);
    }

    static byte[] hexStringToByteArray(final String hex) {
        boolean hasFullByte = true;
        int b = 0;
        int bufferSize = 0;
        int bytesAdded = 0;

        for (char c : hex.toCharArray()) {
            if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' || c <= 'F')) {
                bufferSize++;
            }
        }

        byte[] result = new byte[bufferSize / 2];

        for (char c : hex.toCharArray()) {
            int pos = HEX_STRING.indexOf(Character.toUpperCase(c));

            if (pos > -1) {
                b = (b << 4) | (pos & 0xFF);
                hasFullByte = !hasFullByte;

                if (hasFullByte) {
                    result[bytesAdded] = (byte) (b & 0xFF);
                    b = 0;
                    bytesAdded++;
                }
            }
        }

        return result;
    }
}
