package org.gtx.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** immutable  */
public class Path implements Iterable<String>{

	private final List<String> elements;
	
	public List<String> elements(){ return elements; }

	public Path(List<String> elements){
		this.elements = elements;
	}
	
	public Path(){
		elements = Collections.emptyList();
	}

//	public Path(String ... p){
//        elements = Arrays.asList(p); new ArrayList<>();
//        for (String s : p){
//            if(s == null || s.isEmpty() || "/".equals(s)) continue;
//            elements.addAll(Arrays.asList(s.split("[\\./]")));
//        }
//	}

//    public Path(Path ... elements){
//        int size = 0;
//        for (Path element : elements) size += element.elements().size();
//        this.elements = new ArrayList<>(size);
//        for (Path element : elements) this.elements.addAll(element.elements());
//    }
//
//	public Path(Iterable<String> ... elements){
//		this.elements = new ArrayList<>();
//        for (Iterable<String> element : elements) for (String s : element) this.elements.addAll(Arrays.asList(s.split("[\\./]")));
//	}
	
//	public Path(Path parent, String p){
//		if(parent == null){
//			elements = Arrays.asList(p.split("[\\./]"));
//		}else{
//			List<String> el = Arrays.asList(p.split("[\\./]"));
//			elements = new ArrayList<>(parent.elements.size() + el.size());
//			elements.addAll(parent.elements);
//			elements.addAll(el);
//		}
//	}
//	
//	public Path parent(){
//		if(elements.isEmpty()) return null;
//		return new Path(elements.subList(0, elements.size()-1));
//	}
	
	public Path add(String p){
		ArrayList<String> l = new ArrayList<String>(this.elements.size() + 1);
		l.addAll(this.elements);
		l.add(p);
		return new Path(l);
	}

//    public Path add(Path ... p){
//        Path pp[] = new Path[1+p.length];
//        pp[0] = this;
//        System.arraycopy(p,0, pp, 1, p.length);
//        return new Path(pp);
//    }

    @Override
    public Iterator<String> iterator() {
        return elements.iterator();
    }

    @Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((elements == null) ? 0 : elements.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		
		if (getClass() != obj.getClass()) return false;
		
		Path other = (Path) obj;
		if (elements == null) {
            return other.elements == null;
		} else return elements.equals(other.elements);
    }

	@Override
	public String toString() {
		if(elements.isEmpty()) return "/";
		StringBuilder sb = new StringBuilder();
		for(String s : elements){
			if(sb.length() > 0) sb.append(".");
			sb.append(s);
		}
		return sb.toString();
	}
	
}
