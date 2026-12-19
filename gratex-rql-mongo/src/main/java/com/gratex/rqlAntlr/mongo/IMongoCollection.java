package com.gratex.rqlAntlr.mongo;

import org.bson.Document;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

public interface IMongoCollection {

	Object count(Document q);

	Iterator<Document> find(Document q, Document select, List<Lookup> lookup);

	Iterator<Document> find(Document q, Document select);

	void limit(int i);
	
	void skip(int i);

	void sort(Map o);
	
}
