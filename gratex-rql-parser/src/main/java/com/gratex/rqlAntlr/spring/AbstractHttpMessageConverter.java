package com.gratex.rqlAntlr.spring;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.GenericHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class AbstractHttpMessageConverter implements GenericHttpMessageConverter<Object>{

	private final GenericHttpMessageConverter<Object> converter;
	
	public AbstractHttpMessageConverter(GenericHttpMessageConverter<?> converter) {
		this.converter = (GenericHttpMessageConverter)converter;
	}

	@Override
	public boolean canRead(Class<?> clazz, MediaType mediaType) {
		return converter.canRead(clazz, mediaType);
	}

	@Override
	public boolean canWrite(Class<?> clazz, MediaType mediaType) {
		return converter.canWrite(clazz, mediaType);
	}

	@Override
	public List<MediaType> getSupportedMediaTypes() {
		return converter.getSupportedMediaTypes();
	}

	@Override
	public Object read(Class clazz, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
		return converter.read(clazz, inputMessage);
	}

	@Override
	public void write(Object t, MediaType contentType, HttpOutputMessage outputMessage) throws IOException, HttpMessageNotWritableException {
		converter.write(t, contentType, outputMessage);
	}

	
	@Override
	public boolean canRead(Type type, Class<?> contextClass, MediaType mediaType) {
		return converter.canRead(type, contextClass, mediaType);
	}

	@Override
	public Object read(Type type, Class<?> contextClass, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
		return converter.read(type, contextClass, inputMessage);
	}

	@Override
	public boolean canWrite(Type type, Class<?> clazz, MediaType mediaType) {
		return converter.canWrite(type, clazz, mediaType);
	}

	@Override
	public void write(Object t, Type type, MediaType contentType, HttpOutputMessage outputMessage) throws IOException, HttpMessageNotWritableException {
		converter.write(t, type, contentType, outputMessage);		
	}

}
