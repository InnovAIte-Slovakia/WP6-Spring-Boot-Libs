package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.match.MtNode;

import java.util.List;

public class ResolvedList {

	private final List<MtNode> objects;

	public ResolvedList(List<MtNode> objects) {
		this.objects = objects;
	}

	public List<MtNode> getObjects() {
		return objects;
	}	
	
}
