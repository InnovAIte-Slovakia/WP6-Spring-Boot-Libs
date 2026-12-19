package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.IType;

import java.util.ArrayList;
import java.util.List;

public class RqlContext implements IRqlContext{

	private final ITraverse root;
	public RqlContext(ITraverse root) {
		this.root = root;
	}

	private final List<ITraverse> stx = new ArrayList<>();
	private final List<IType> tpSt = new ArrayList<>();
	
	public void add(ITraverse t){
		stx.add(t);
		if(t instanceof IType) {
			tpSt.add((IType)t);
		} else {
			tpSt.add(null);
		}		
	}
	
	public void remove(){
		stx.remove(stx.size()-1); 
		tpSt.remove(tpSt.size()-1);
	}
	
	@Override
	public List<ITraverse> stack(){
		return stx;
	}
	
	@Override
	public List<IType> typeStack(){
		return tpSt;
	}

	@Override
	public boolean isIn(IOpType... t) {
		for(IType tp : tpSt) {
			if(tp != null){
				IOpType i = tp.getType();
				for(IOpType tmp : t) {
					if(tmp.equals(i)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	public boolean isAfter(IOpType... t) {
		Boolean tmp = root.isAfter(stx.get(stx.size() - 1), t);
		if(tmp == null) {
			return false;
		}
		return tmp;
	}
	
	@Override
	public boolean isBefore(IOpType... t) {
		Boolean tmp = root.isBefore(stx.get(stx.size() - 1), t);
		if(tmp == null) {
			return false;
		}
		return tmp;
	}
	
}
