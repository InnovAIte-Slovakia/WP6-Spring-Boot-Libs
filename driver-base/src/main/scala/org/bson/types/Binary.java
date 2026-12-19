package org.bson.types;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Base64;

/**
 * Generic binary holder.
 */
public class Binary implements Serializable {
    private static final long serialVersionUID = 7902997490338209467L;

    private final byte[] data;

    /**
     * Creates a Binary object
     *
     * @param data raw data
     */
    public Binary(final byte[] data) {
        this.data = data.clone();
    }

    public Binary(String data) {
        this.data = Base64.getDecoder().decode(data);
    }

    /**
     * Get a copy of the binary value.
     *
     * @return a copy of the binary value.
     */
    public byte[] getData() {
        return data.clone();
    }

    /**
     * Get the length of the data.
     *
     * @return the length of the binary array.
     */
    public int length() {
        return data.length;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Binary binary = (Binary) o;

        return Arrays.equals(data, binary.data);
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = 31 * result + Arrays.hashCode(data);
        return result;
    }

    @Override
    public String toString() {
        return Base64.getEncoder().encodeToString(data);
    }
}
