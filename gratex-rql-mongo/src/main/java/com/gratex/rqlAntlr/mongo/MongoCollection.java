package com.gratex.rqlAntlr.mongo;

/* public class MongoCollection implements IMongoCollection{
	
	private final DBCollection col;
	
	public MongoCollection(DB con, String collectionName) {
		col = con.getCollection(collectionName);
	}

	public MongoCollection(DBCollection col) {
		this.col = col;
	}
	
	@Override
	public Object count(DBObject q) {
		return col.count(q);
	}

	private DBCursor c = null;
	
	private DBCursor process(DBCursor c){
		this.c = c;
		if(lim >= 0) c.limit(lim);
		if(skip >= 0) c.skip(skip);
		if(sort != null){
//			BasicDBList l = new BasicDBList();
//			l.addAll(sort);
			c.sort(sort);
		}
		return c;
	}

	@Override
	public Iterator<DBObject> find(DBObject q, BasicDBObject select) {
		return find(q, select, null);
	}

	@Override
	public Iterator<DBObject> find(DBObject q, BasicDBObject select, List<Lookup> lookup) {
		return process(col.find(q, select));
	}

	private int lim = -1;
	
	@Override
	public void limit(int i) {
		if(c == null) lim = i;
		else c.limit(i);
	}

	private int skip = -1;
	
	@Override
	public void skip(int i) {
		if(c == null) skip = i;
		else c.skip(i);
	}

	private BasicDBObject sort = null;
	
	@Override
	public void sort(BasicDBObject o) {
		if(c == null) sort = o;
		else {
//			BasicDBList l = new BasicDBList();
//			l.addAll(o);
			c.sort(o);
		}
	}
	
} */
