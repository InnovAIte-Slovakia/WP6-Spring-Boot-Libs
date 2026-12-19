package com.gratex.rqlAntlr;

import com.gratex.rqlAntlr.antlr.Rql4Lexer;
import com.gratex.rqlAntlr.antlr.Rql4Parser;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.INodeTree.Item;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.impl.AndOrModel;
import com.gratex.rqlAntlr.model.impl.CallOperatorModel;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Rql implements IRql{

	protected String q;
//	private boolean rqlCheck;
	protected boolean asDnf = false;
	
	public Rql(boolean asDnf, String q) {
		this(q);
		this.asDnf = asDnf;
	}
	
	/** if true - povoli funkcie ako hodnoty */
	public boolean allowFunction(){
		return false;
	}
	
//	public Rql(String q) {
//		this(false, q);
//	}
	
	public Rql(String q) { // , boolean rqlCheck
		this.q = q;
//		this.rqlCheck = rqlCheck;
	}

	@Override
	public IOpType get(String name){
		return Type.get(name);
	}
	
	protected String dnfEscape(String q){
        StringBuilder sb = new StringBuilder();
        for(char c : q.toCharArray()) {
            switch (c) {
                case '(': case ')': case ':': case ',':// case '<': case '>':
                    sb.append(URLEncoder.encode(Character.toString(c), StandardCharsets.UTF_8));
                break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
	
	protected Object process(){ // , IRqlBuilder<?> b
		if(q == null || q.isEmpty()) {
			return null;
		}
		String tmp = asDnf ? dnfEscape(q) : q;
		Rql4Lexer lexer = new Rql4Lexer(CharStreams.fromString(tmp));
		org.antlr.v4.runtime.CommonTokenStream tokens = new  org.antlr.v4.runtime.CommonTokenStream(lexer);
		NodeFactory fn = new NodeFactory(this);
		Rql4Parser parser = new Rql4Parser(tokens, fn);
		parser.setErrorHandler(new BailErrorStrategy());
		try{
			return parser.query().node;
		}catch(ParseCancellationException exc){
			tokens.seek(0);
			final StringBuilder sb = new StringBuilder();
			parser.addErrorListener(new BaseErrorListener() {
				@Override
				public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
					sb.append(line).append(" : ").append(msg);
				}				
			});
			parser.setErrorHandler(new DefaultErrorStrategy());
			parser.query();			
			throw new RqlException(sb.toString(), exc).httpStatus(400).errorCode("parseError");
		}
	}
	
	private ITraverse tree = null;	
	@Override
	public ITraverse parse(){
		if(tree == null) {
			tree = (ITraverse)process();
		} 
		return tree;
	}

	/* (non-Javadoc)
	 * @see com.gratex.rqlAntlr.IRql#traverse(java.lang.String, com.gratex.rqlAntlr.model.builder.IRqlBuilder)
	 */
	@Override
	public Object traverse(IRqlBuilder<?> b){
//		if(rqlCheck){
		ITraverse mod = parse();
		return mod.traverse(b);
//		}
//		return process(q);
	}
	
	private Boolean dnf = null;
	
	@Override
	public boolean isDnf() {
		if(isSimple()) {
			return true;
		}
		if(dnf == null){ // top je or
			dnf = true;
			ITraverse t = tree;
			if(t instanceof AndOrModel m){
                while(m.getItems().size() == 1 && (m.getItems().get(0).getNode() instanceof AndOrModel) ) {
					m = (AndOrModel)m.getItems().get(0).getNode();
				}
				for(Item i : m.getItems()){
					if(i.getOp() == get("and")){
						dnf = false;
						break;
					}
					if(i.getNode() instanceof AndOrModel){
						if(!isSimple( i.getNode() )){
							dnf = false;
							break;
						}
					}else if(!testCmp(i.getNode())){
						dnf = false;
						break;
					}
				}
			}else if(t instanceof CallOperatorModel m){

                if(m.getType() == get("or")){
					boolean valid = true;
					for(IArgument a : m.getArguments()){
						if(a instanceof ITraverse tt){
                            if( !isSimple(tt) && !testCmp(tt) ){
								valid = false;
								break;
							}
						}else{
							valid = false;
							break;
						}
					}
					if(!valid && !testCmp(t) ) {
						dnf = false;
					}					
				}else if( !testCmp(t) ) {
					dnf = false;
				}
				
			}else if( !testCmp(t) ) {
				dnf = false;
			}
		}
		return dnf;
	}
	
	private boolean testCmp(ITraverse  i){
		while( i instanceof AndOrModel && ((AndOrModel)i).getItems().size() == 1 ) {
			i = ((AndOrModel)i).getItems().get(0).getNode();
		}
		
		if(i instanceof IType c){

            return c.getType() == get("eq") || c.getType() == get("ne") || c.getType() == get("le") || c.getType() == get("lt") || c.getType() == get("ge") || c.getType() == get("gt");
//		}
//		else if(i instanceof ICallOperator){
//			ICallOperator c = (ICallOperator)i;
//			if(c.getType() != Type.eq && c.getType() != Type.ne && c.getType() != Type.le && c.getType() != Type.lt && c.getType() != Type.ge && c.getType() != Type.gt){
//				return false;
//			}
		} else {
			return false;
		}
    }
	
	private Boolean simple = null;
	
	private boolean isSimple(ITraverse t) {
		if(t instanceof AndOrModel m){
            while(m.getItems().size() == 1 && (m.getItems().get(0).getNode() instanceof AndOrModel) ) {
				m = (AndOrModel)m.getItems().get(0).getNode();
			}
			for(Item i : m.getItems()){
				if(i.getOp() == get("or")) {
					return false;
				}
				if(!testCmp(i.getNode())) {
					return false;
				}			
			}
			return true;
		}else if(t instanceof CallOperatorModel m){
            if(m.getType() == get("and")){
				boolean valid = true;
				for(IArgument a : m.getArguments()){
					if(!(a instanceof ITraverse) || !testCmp((ITraverse)a)){
						valid = false;
						break;
					}
				}
				if(valid) {
					return true;
				}
			}
		}
		return testCmp(t);
	}
	
	@Override
	public boolean isSimple() {
//		if(!rqlCheck) throw new IllegalStateException();
		parse();
		if(simple == null) {
			simple = isSimple(tree);
		}			
		return simple;
	}
		
}
