package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.antlr.Match4Lexer;
import com.gratex.rqlAntlr.antlr.Match4Parser;
import com.gratex.rqlAntlr.model.ITraverse;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.util.Collections;
import java.util.Map;

public class RqlMatcher {

	private final String str;
	private final Map<String, MtNode> resolve;
	
	public RqlMatcher(String str) {
		this(str, Collections.EMPTY_MAP);
	}
	
	public RqlMatcher(String str, Map<String, MtNode> resolve) {
		if(resolve == null) {
			resolve = Collections.emptyMap();
		}
		this.str = str;
		this.resolve = resolve;		
	}

	public MtNode build(){
		Match4Lexer lexer = new Match4Lexer(CharStreams.fromString(str));
		org.antlr.v4.runtime.CommonTokenStream tokens = new  org.antlr.v4.runtime.CommonTokenStream(lexer);
		Match4Parser parser = new Match4Parser(tokens, resolve);
		parser.setErrorHandler(new BailErrorStrategy());
		try{
			return parser.query().node;
		}catch(ParseCancellationException exc){
			tokens.reset();
			final StringBuilder sb = new StringBuilder();
			parser.addErrorListener(new BaseErrorListener() {
				@Override
				public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
					sb.append(line).append(" : ").append(msg);
				}				
			});
			parser.setErrorHandler(new DefaultErrorStrategy());
			parser.query();			
			throw new ParseCancellationException(sb.toString(), exc);
		}
	}
	
	private MtNode n;
	
	public boolean match(ITraverse t){
		if(n == null) {
			n = build();
		}		
		return n.match(t);
	}
	
}
