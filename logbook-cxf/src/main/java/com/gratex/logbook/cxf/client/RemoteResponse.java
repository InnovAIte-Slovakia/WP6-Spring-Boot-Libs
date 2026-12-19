package com.gratex.logbook.cxf.client;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.cxf.helpers.CastUtils;
import org.apache.cxf.helpers.IOUtils;
import org.apache.cxf.message.Message;
import org.apache.http.entity.ContentType;
import org.zalando.logbook.HttpHeaders;
import org.zalando.logbook.Origin;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;
import static lombok.AccessLevel.PROTECTED;
import static org.zalando.fauxpas.FauxPas.throwingUnaryOperator;

@AllArgsConstructor
final class RemoteResponse implements org.zalando.logbook.HttpResponse {

    private final AtomicReference<State> state = new AtomicReference<>(new Unbuffered());
    private final Message message;

    private interface State {

        default State with() {
            return this;
        }

        default State without() {
            return this;
        }

        default State buffer(final Message message) throws IOException {
            return this;
        }

        default InputStream getInputStream(final Message message) throws IOException {
            return message.getContent(InputStream.class);
        }

        default byte[] getBody() {
            return new byte[0];
        }

    }

    private static final class Unbuffered implements State {

        @Override
        public State with() {
            return new Offering();
        }

    }

    private static final class Offering implements State {

        @Override
        public State without() {
            return new Unbuffered();
        }

        @Override
        public State buffer(final Message message) throws IOException {
            InputStream is = message.getContent(InputStream.class);
            if (is == null) {
                return new Passing();
            }
            Buffering buffering = new Buffering(IOUtils.readBytesFromStream(is));
            message.setContent(InputStream.class, buffering.getInputStream(message));
            return buffering;
        }

    }

    @AllArgsConstructor
    private static abstract class Streaming implements State {

        @Getter(PROTECTED)
        private final ByteArrayInputStream stream;

        @Override
        public InputStream getInputStream(final Message message) {
            return stream;
        }
    }

    private static final class Buffering extends Streaming {

        private final byte[] body;

        Buffering(final byte[] body) {
            this(body, new ByteArrayInputStream(body));
        }

        Buffering(final byte[] body, final ByteArrayInputStream stream) {
            super(stream);
            this.body = body;
        }

        @Override
        public State without() {
            return new Ignoring(body);
        }

        @Override
        public byte[] getBody() {
            return body;
        }

    }

    private static final class Ignoring extends Streaming {

        private final byte[] body;

        Ignoring(final byte[] body) {
            super(new ByteArrayInputStream(body));
            this.body = body;
        }

        @Override
        public State with() {
            return new Buffering(body, getStream());
        }

    }

    private static final class Passing implements State {

    }

    @Override
    public Origin getOrigin() {
        return Origin.REMOTE;
    }

    @Override
    public String getProtocolVersion() {
        return "HTTP/1.1";//response.getStatusLine().getProtocolVersion().toString();
    }

    @Override
    public int getStatus() {
        return (int) message.get(Message.RESPONSE_CODE);
    }

    @Override
    public HttpHeaders getHeaders() {
        HttpHeaders headers = HttpHeaders.empty();
        final Map<String, List<Object>> headerMap = CastUtils.cast((Map<?, ?>) message.get(Message.PROTOCOL_HEADERS));

        for (final Map.Entry<String, List<Object>> entry : headerMap.entrySet()) {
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
    public org.zalando.logbook.HttpResponse withBody() throws IOException {
        state.updateAndGet(State::with);
        return this;
    }

    @Override
    public RemoteResponse withoutBody() {
        state.updateAndGet(State::without);
        return this;
    }

    @Override
    public byte[] getBody() {
        return state.updateAndGet(throwingUnaryOperator(state ->
                state.buffer(message))).getBody();
    }
}
