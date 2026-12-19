package org.gtx.config;

import java.util.*;

public class Node implements Iterable<Node>, Map<String, Node>{

	private final String name;
	public String name() { return name; }

	private volatile Object value;
	public Object value() { return value; }
	public void value(Object value) { this.value = value; }
	
	private final HashMap<String, Node> childs = new HashMap<>();
  private final ArrayList<Node> nodes = new ArrayList<>();

	private void add(Node n){
		childs.put(n.name, n);
    nodes.add(n);
	}

    public List<Node> childs(){
        return Collections.unmodifiableList(nodes);
    }

    public int childsCount(){
        return nodes.size();
    }

    public Node child(int i){
        return nodes.get(i);
    }

	public Node(String name) {
		this.name = name;
	}

    public Node child(String nm){
        return childs.get(nm);
    }

    public Node path(String p){
        return path(new Path(Arrays.asList(p.split("[\\./]"))));
    }

    public Node path(Path p){
        Node n = this;
        for(String nm : p){
            n = n.child(nm);
            if(n == null) return null;
        }
        return n;
    }

    public Object get(String p){
        return get(new Path(Arrays.asList(p.split("[\\./]"))));
    }

    public Object get(Path p){
        Node n = path(p);
        return n == null ? null : n.value();
    }

    public Node create(String nm){
        Node n = childs.get(nm);
        if(n == null) add(n = new Node(nm));
        return n;
    }

    public void put(Path p, Object value){
        Node n = this;
        for (String nm : p) n = n.create(nm);
        n.value(value);
    }

    // override stuff
    // map

    @Override
    public int size() {
        return childs.size();
    }

    @Override
    public boolean isEmpty() {
        return childs.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return childs.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return childs.containsValue(value);
    }

    @Override
    public Node get(Object key) {
        return childs.get(key);
    }

    @Override
    public Node put(String key, Node value) {
        return childs.put(key, value);
    }

    @Override
    public Node remove(Object key) {
        return childs.remove(key);
    }

    @Override
    public void putAll(Map<? extends String, ? extends  Node> m) {
        childs.putAll(m);
    }

    @Override
    public void clear() {
        childs.clear();
    }

    @Override
    public Set<String> keySet() {
        return childs.keySet();
    }

    @Override
    public Collection<Node> values() {
        return childs.values();
    }

    @Override
    public Set<Entry<String, Node>> entrySet() {
        return childs.entrySet();
    }

    // iterable

    @Override
    public Iterator<Node> iterator() {
        return childs().iterator();
    }

    @Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		
		Node other = (Node) obj;
		if (name == null) {
            return other.name == null;
		} else return name.equals(other.name);
    }

	@Override
	public String toString() {
		return name;
	}
	
}
