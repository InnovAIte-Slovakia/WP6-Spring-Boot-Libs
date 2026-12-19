package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.INodeTree.Item;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.impl.AndOrModel;

import java.util.ArrayList;

public class IndAndOr extends AndOr{

	private final String op;
	
	public IndAndOr(String op, MtNode n) {
		super(n);
		this.op = op;
	}

	private Integer min = null;
	public void setMin(Integer min) { this.min = min; }
	
	private Integer max = null;
	public void setMax(Integer max) { this.max = max; }
	
	@Override
	public boolean match(ITerm t) {
		if(t instanceof AndOrModel m){

            if(op.equals(m.getType().getName())){
				int cnt = 0; //aspon jeden musi bit
				for(Item i : m.getItems()){
					boolean ok = false;
					for(MtNode ch : childs) {
						if(ch.match(i.getNode())){
							ok = true;
							break;
						}
					}
					if(!ok) {
						return false;
					} else {
						cnt ++;
					}
				}

        return !(min != null && min > cnt) && !(max != null && max < cnt) && cnt > 0;
      }
			
		}
		
		// && (max == null || max == 1)
		if(min == null || min == 1) {
			for(MtNode m : childs) {
				if(m.match(t)) {
					return true;
				}
			}
		}
			
		return false;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "group_"+op);
        ArrayList<Object> ll = new ArrayList<>(childs.size());
        for(MtNode m : childs) ll.add( m.traverse(b) );
        b.addProperty(v, "nodes", ll);

        if(min != null) b.addProperty(v, "min", min);
        if(max != null) b.addProperty(v, "max", max);

        return v;
    }
}
