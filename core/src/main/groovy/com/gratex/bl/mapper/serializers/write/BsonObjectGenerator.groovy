package com.gratex.bl.mapper.serializers.write

import com.fasterxml.jackson.core.*
import com.gratex.bl.mapper.serializers.write.node.AbstractNode
import com.gratex.bl.mapper.serializers.write.node.ArrayNode
import com.gratex.bl.mapper.serializers.write.node.ObjectNode
import com.gratex.bl.mapper.serializers.write.node.RootValueNode
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.types.Decimal128

/** {@see https://github.com/mongojack/mongojack/blob/master/src/main/java/org/mongojack/internal/object/BsonObjectGenerator.java} */
@CompileStatic
class BsonObjectGenerator extends JsonGenerator {

    private AbstractNode rootNode
    private AbstractNode currentNode

    Document getDocument() {
        if (rootNode instanceof ObjectNode) {
            return ((ObjectNode) rootNode).get()
        }else {
            throw new IllegalStateException()
        }
    }

    void setValue(Object value){
        if (rootNode == null) {
            rootNode = new RootValueNode(value)
        } else {
            currentNode.set(value)
        }
    }

    @Override
    void writeStartArray() throws IOException {
        if (rootNode == null) {
            rootNode = new ArrayNode(null)
            currentNode = rootNode
        } else {
            currentNode = new ArrayNode(currentNode)
        }
    }

    @Override
    void writeEndArray() throws IOException {
        Object array = currentNode.get()
        currentNode = currentNode.getParent()
        if (currentNode != null) {
            currentNode.set(array)
        }
    }

    @Override
    void writeStartObject() throws IOException {
        if (rootNode == null) {
            rootNode = new ObjectNode(null)
            currentNode = rootNode
        } else {
            currentNode = new ObjectNode(currentNode)
        }
    }

    @Override
    void writeEndObject() throws IOException {
        Object object = currentNode.get()
        currentNode = currentNode.getParent()
        if (currentNode != null) {
            currentNode.set(object)
        }
    }

    @Override
    void writeFieldName(String name) throws IOException {
        currentNode.setName(name)
    }

    @Override
    void writeFieldName(SerializableString name) throws IOException {
        writeFieldName(name.value)
    }

    @Override
    void writeString(String text) throws IOException {
        setValue(text)
    }

    @Override
    void writeString(char[] text, int offset, int len) throws IOException {
        writeString(new String(text, offset, len))
    }

    @Override
    void writeString(SerializableString text) throws IOException {
        writeString(text.value)
    }

    @Override
    void writeRawUTF8String(byte[] text, int offset, int length) throws IOException {
        setValue(new String(text, offset, length, "UTF-8"))
    }

    @Override
    void writeUTF8String(byte[] text, int offset, int length) throws IOException {
        setValue(new String(text, offset, length, "UTF-8"))
    }

    @Override
    void writeRaw(String text) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRaw(String text, int offset, int len) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRaw(char[] text, int offset, int len) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRaw(char c) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRawValue(String text) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRawValue(String text, int offset, int len) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeRawValue(char[] text, int offset, int len) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeBinary(Base64Variant bv, byte[] data, int offset, int len) throws IOException {
        if (offset != 0 || len != data.length) {
            byte[] subset = new byte[len]
            System.arraycopy(data, offset, subset, 0, len)
            data = subset
        }
        setValue(data)
    }

    @Override
    int writeBinary(Base64Variant bv, InputStream data, int dataLength) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    void writeNumber(int v) throws IOException {
        setValue(v)
    }

    @Override
    void writeNumber(long v) throws IOException {
        setValue(v)
    }

    @Override
    void writeNumber(BigInteger v) throws IOException {
        setValue(new Decimal128(new BigDecimal(v)))
    }

    @Override
    void writeNumber(double v) throws IOException {
        setValue(v)
    }

    @Override
    void writeNumber(float v) throws IOException {
        setValue(v)
    }

    @Override
    void writeNumber(BigDecimal v) throws IOException {
        setValue(new Decimal128(v))
    }

    @Override
    void writeNumber(String encodedValue) throws IOException {
        setValue(encodedValue)
    }

    @Override
    void writeBoolean(boolean state) throws IOException {
        setValue(state)
    }

    @Override
    void writeNull() throws IOException {
        setValue(null)
    }

    @Override
    void writeObject(Object pojo) throws IOException {
        setValue(pojo)
    }

    @Override
    void writeTree(TreeNode rootNode) throws IOException {
        throw new UnsupportedOperationException()
    }

    @Override
    JsonStreamContext getOutputContext() {
        return currentNode
    }

    // dummy methods

    boolean closed = false

    @Override
    boolean isClosed() {
        return closed
    }

    @Override
    void close() throws IOException {
        closed = true
    }

    @Override
    void flush() throws IOException {}

    ObjectCodec objectCodec

    @Override
    ObjectCodec getCodec() {
        objectCodec
    }

    @Override
    JsonGenerator setCodec(ObjectCodec oc) {
        this.objectCodec = oc
        return this
    }

    @Override
    Version version() {
        throw new UnsupportedOperationException()
    }

    @Override
    JsonGenerator enable(JsonGenerator.Feature f) {
        return this
    }

    @Override
    JsonGenerator disable(JsonGenerator.Feature f) {
        return this
    }

    @Override
    boolean isEnabled(JsonGenerator.Feature f) {
        return false
    }

    @Override
    int getFeatureMask() {
        return JsonGenerator.Feature.collectDefaults()
    }

    @Override
    JsonGenerator setFeatureMask(int values) {
        return this
    }

    @Override
    JsonGenerator useDefaultPrettyPrinter() {
        return this
    }

}
