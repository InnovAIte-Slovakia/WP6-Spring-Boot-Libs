package com.gratex.logbook.cxf.client;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.io.output.TeeOutputStream;
import org.apache.cxf.helpers.CastUtils;
import org.apache.cxf.message.Message;
import org.apache.http.entity.ContentType;
import org.zalando.logbook.HttpHeaders;
import org.zalando.logbook.Origin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;
import static lombok.AccessLevel.PROTECTED;
import static org.zalando.fauxpas.FauxPas.throwingUnaryOperator;

final class LocalRequest implements org.zalando.logbook.HttpRequest {

    private final AtomicReference<State> state = new AtomicReference<>(new Unbuffered());

    private final Message message;
    private final URI originalRequestUri;

    private interface State {

        default State with(final Message message) {
            return this;
        }

        default State without(final Message message) {
            return this;
        }

        default State buffer(final Message request) throws IOException {
            return this;
        }

        default OutputStream getOutputStream(final Message message) throws IOException {
            return message.getContent(OutputStream.class);
        }

        default void flush() throws IOException {
            // nothing to do here
        }

        default byte[] getBody() {
            return new byte[0];
        }

    }

    private static final class Unbuffered implements State {

        @Override
        public State with(final Message message) {
            return new Offering(message);
        }

    }

    private static final class Offering implements State {
        private Tee tee;

        public Offering(Message message){
            OutputStream os = message.getContent(OutputStream.class);
            tee = new Tee(os);
            message.setContent(OutputStream.class, tee.getOutputStream());
        }

        @Override
        public State without(final Message message) {
            return new Unbuffered();
        }

        @Override
        public State buffer(final Message message) throws IOException {
           return new Buffering(tee);
        }
    }

    @AllArgsConstructor
    private static abstract class Streaming implements State {

        @Getter(PROTECTED)
        private final Tee tee;

        @Override
        public OutputStream getOutputStream(final Message message) {
            return tee.getOutputStream();
        }

        @Override
        public void flush() throws IOException {
            tee.flush();
        }
    }

    private static final class Buffering extends Streaming {
        Buffering(final Tee tee) {
            super(tee);
        }

        @Override
        public State without(final Message message) {
            return new Ignoring(getTee());
        }

        @Override
        public byte[] getBody() {
            return getTee().getBytes();
        }

    }

    private static final class Ignoring extends Streaming {

        Ignoring(final Tee tee) {
            super(tee);
        }

        @Override
        public State with(final Message message) {
            return new Buffering(getTee());
        }

    }


    LocalRequest(final Message message) {
        this.message = message;
        this.originalRequestUri = getOriginalRequestUri(message);
    }

    private static URI getOriginalRequestUri(final Message message) {
        return URI.create(getUri(message));
    }

    private static String safeGet(Message message, String key) {
        if (message == null || !message.containsKey(key)) {
            return null;
        }
        Object value = message.get(key);
        return (value instanceof String) ? value.toString() : null;
    }

    private static String getUri(Message message) {
        String uri = safeGet(message, Message.REQUEST_URL);
        if (uri == null) {
            String address = safeGet(message, Message.ENDPOINT_ADDRESS);
            uri = safeGet(message, Message.REQUEST_URI);
            if (uri != null && uri.startsWith("/")) {
                if (address != null && !address.startsWith(uri)) {
                    if (address.endsWith("/") && address.length() > 1) {
                        address = address.substring(0, address.length() - 1);
                    }
                    uri = address + uri;
                }
            } else if (address != null) {
                uri = address;
            }
        }
        String query = safeGet(message, Message.QUERY_STRING);
        if (query != null) {
            return uri + "?" + query;
        }
        return uri;
    }

    @Override
    public Origin getOrigin() {
        return Origin.LOCAL;
    }

    @Override
    public String getProtocolVersion() {
        return "HTTP/1.1";//message..getRequestLine().getProtocolVersion().toString();
    }

    @Override
    public String getRemote() {
        return "localhost";
    }

    @Override
    public String getMethod() {
        return safeGet(message, Message.HTTP_REQUEST_METHOD);
    }

    @Override
    public String getScheme() {
        return originalRequestUri.getScheme();
    }

    @Override
    public String getHost() {
        return originalRequestUri.getHost();
    }

    @Override
    public Optional<Integer> getPort() {
        return Optional.of(originalRequestUri.getPort()).filter(p -> p != -1);
    }

    @Override
    public String getPath() {
        return originalRequestUri.getPath();
    }

    @Override
    public String getQuery() {
        return Optional.ofNullable(originalRequestUri.getQuery()).orElse("");
    }

    @Override
    public HttpHeaders getHeaders() {
        HttpHeaders headers = HttpHeaders.empty();
        final Map<String, List<Object>> headerMap = CastUtils.cast((Map<?, ?>) message.get(Message.PROTOCOL_HEADERS));

        for (final Entry<String, List<Object>> entry : headerMap.entrySet()) {
            final String name = entry.getKey();
            final List<String> values = entry.getValue().stream().map(Object::toString).collect(Collectors.toList());

            headers = headers.update(name, values);
        }

        return headers;
    }

    @Override
    public String getContentType() {
        return Optional.of(message)
                .map(m -> m.get(Message.CONTENT_TYPE))
                .map(Object::toString)
                .orElse("");
    }

    @Override
    public Charset getCharset() {
        return Optional.of(message)
                .map(m -> m.get(Message.CONTENT_TYPE))
                .map(Object::toString)
                .map(ContentType::parse)
                .map(ContentType::getCharset)
                .orElse(UTF_8);
    }

    @Override
    public org.zalando.logbook.HttpRequest withBody() {
        state.updateAndGet(state -> state.with(message));
        //state.updateAndGet(State::with(message) );
        return this;
    }

    @Override
    public org.zalando.logbook.HttpRequest withoutBody() {
        state.updateAndGet(state -> state.without(message));
        //state.updateAndGet(State::without);
        return this;
    }

    @Override
    public byte[] getBody() {
        return buffer().getBody();
    }

    private State buffer() {
        return state.updateAndGet(throwingUnaryOperator(state -> state.buffer(message)));
    }

    private static class Tee {
        private final ByteArrayOutputStream branch;
        private final TeeOutputStream output;

        private byte[] bytes;

        private Tee(final OutputStream original) {
            this.branch = new ByteArrayOutputStream();
            this.output = new TeeOutputStream(original, branch);
        }

        OutputStream getOutputStream() {
            return output;
        }

        void flush() throws IOException {
            output.flush();
        }

        byte[] getBytes() {
            if (bytes == null) {
                bytes = branch.toByteArray();
            }
            return bytes;
        }
    }
}

