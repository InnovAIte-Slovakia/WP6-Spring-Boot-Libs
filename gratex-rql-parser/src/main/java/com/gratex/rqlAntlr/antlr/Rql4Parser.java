// Generated from /gratex-rql-parser/src/main/java/com/gratex/rqlAntlr/antlr/Rql4.g4 by ANTLR 4.13.2
package com.gratex.rqlAntlr.antlr;

        import com.gratex.rqlAntlr.model.*;
	import com.gratex.rqlAntlr.model.impl.*;

import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class Rql4Parser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		TOKEN_NEROVNE=1, TOKEN_MENSIEROVNE=2, TOKEN_VEDCIEROVNE=3, TOKEN_OR=4, 
		TOKEN_AND=5, TOKEN_DOUBLEDOT=6, TOKEN_CARKA=7, TOKEN_MENSIE=8, TOKEN_VEDCIE=9, 
		TOKEN_ROVNE=10, TOKEN_ZS=11, TOKEN_ZE=12, NAME=13, NAME_ONE_N=14;
	public static final int
		RULE_query = 0, RULE_or = 1, RULE_and = 2, RULE_group = 3, RULE_operator = 4, 
		RULE_callOperator = 5, RULE_argument = 6, RULE_value = 7, RULE_array = 8, 
		RULE_fnComparison = 9, RULE_comparison = 10, RULE_typedVal = 11, RULE_typedValue = 12, 
		RULE_typedValCmp = 13, RULE_typedValueCmp = 14, RULE_nameType = 15;
	private static String[] makeRuleNames() {
		return new String[] {
			"query", "or", "and", "group", "operator", "callOperator", "argument", 
			"value", "array", "fnComparison", "comparison", "typedVal", "typedValue", 
			"typedValCmp", "typedValueCmp", "nameType"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'<>'", "'<='", "'>='", "'|'", "'&'", "':'", "','", "'<'", "'>'", 
			"'='", "'('", "')'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "TOKEN_NEROVNE", "TOKEN_MENSIEROVNE", "TOKEN_VEDCIEROVNE", "TOKEN_OR", 
			"TOKEN_AND", "TOKEN_DOUBLEDOT", "TOKEN_CARKA", "TOKEN_MENSIE", "TOKEN_VEDCIE", 
			"TOKEN_ROVNE", "TOKEN_ZS", "TOKEN_ZE", "NAME", "NAME_ONE_N"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "Rql4.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }


		private INodeFactory nodeFactory;
		public Rql4Parser(TokenStream input, INodeFactory nodeFactory){
			this(input);
			this.nodeFactory = nodeFactory;
		}

	public Rql4Parser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class QueryContext extends ParserRuleContext {
		public Object node;
		public OrContext n;
		public TerminalNode EOF() { return getToken(Rql4Parser.EOF, 0); }
		public OrContext or() {
			return getRuleContext(OrContext.class,0);
		}
		public QueryContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_query; }
	}

	public final QueryContext query() throws RecognitionException {
		QueryContext _localctx = new QueryContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_query);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(32);
			((QueryContext)_localctx).n = or();
			 ((QueryContext)_localctx).node =  ((QueryContext)_localctx).n.node; 
			setState(34);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class OrContext extends ParserRuleContext {
		public Object node;
		public AndContext nf;
		public AndContext nn;
		public List<AndContext> and() {
			return getRuleContexts(AndContext.class);
		}
		public AndContext and(int i) {
			return getRuleContext(AndContext.class,i);
		}
		public List<TerminalNode> TOKEN_OR() { return getTokens(Rql4Parser.TOKEN_OR); }
		public TerminalNode TOKEN_OR(int i) {
			return getToken(Rql4Parser.TOKEN_OR, i);
		}
		public OrContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_or; }
	}

	public final OrContext or() throws RecognitionException {
		OrContext _localctx = new OrContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_or);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(36);
			((OrContext)_localctx).nf = and();
			setState(43);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OR) {
				{
				{
				setState(37);
				match(TOKEN_OR);
				setState(38);
				((OrContext)_localctx).nn = and();
				 
							if(((OrContext)_localctx).nn.node != null){
								if(_localctx.node != null) ((AndOr)_localctx.node).add("|", ((OrContext)_localctx).nn.node); 
								// ((OrContext)_localctx).node =  nodeFactory.andOr(nn);
								else{
									if(((OrContext)_localctx).nf.node == null) ((OrContext)_localctx).nf.node = ((OrContext)_localctx).nn.node;
									else{ // _localctx.node je null
										((OrContext)_localctx).node =  nodeFactory.andOr(((OrContext)_localctx).nf.node);
										((AndOr)_localctx.node).add("|", ((OrContext)_localctx).nn.node); 
									}
								}
							}
						
				}
				}
				setState(45);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			 
					if(!(_localctx.node instanceof AndOr)) ((OrContext)_localctx).node =  ((OrContext)_localctx).nf.node;
					
				
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class AndContext extends ParserRuleContext {
		public Object node;
		public OperatorContext nf;
		public OperatorContext nn;
		public List<OperatorContext> operator() {
			return getRuleContexts(OperatorContext.class);
		}
		public OperatorContext operator(int i) {
			return getRuleContext(OperatorContext.class,i);
		}
		public List<TerminalNode> TOKEN_AND() { return getTokens(Rql4Parser.TOKEN_AND); }
		public TerminalNode TOKEN_AND(int i) {
			return getToken(Rql4Parser.TOKEN_AND, i);
		}
		public AndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_and; }
	}

	public final AndContext and() throws RecognitionException {
		AndContext _localctx = new AndContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_and);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(48);
			((AndContext)_localctx).nf = operator();
			setState(55);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_AND) {
				{
				{
				setState(49);
				match(TOKEN_AND);
				setState(50);
				((AndContext)_localctx).nn = operator();
				 
							if(((AndContext)_localctx).nn.node != null){
								if(_localctx.node != null) ((AndOr)_localctx.node).add("&", ((AndContext)_localctx).nn.node); 
								// ((AndContext)_localctx).node =  nodeFactory.andOr(nn);
								else{
									if(((AndContext)_localctx).nf.node == null) ((AndContext)_localctx).nf.node = ((AndContext)_localctx).nn.node;
									else{ // _localctx.node je null
										((AndContext)_localctx).node =  nodeFactory.andOr(((AndContext)_localctx).nf.node);
										((AndOr)_localctx.node).add("&", ((AndContext)_localctx).nn.node); 
									}
								}
							}
						
				}
				}
				setState(57);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			 
					if(!(_localctx.node instanceof AndOr)) ((AndContext)_localctx).node =  ((AndContext)_localctx).nf.node;
					
				
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class GroupContext extends ParserRuleContext {
		public Object node;
		public OrContext n;
		public TerminalNode TOKEN_ZS() { return getToken(Rql4Parser.TOKEN_ZS, 0); }
		public TerminalNode TOKEN_ZE() { return getToken(Rql4Parser.TOKEN_ZE, 0); }
		public OrContext or() {
			return getRuleContext(OrContext.class,0);
		}
		public GroupContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_group; }
	}

	public final GroupContext group() throws RecognitionException {
		GroupContext _localctx = new GroupContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_group);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(60);
			match(TOKEN_ZS);
			setState(61);
			((GroupContext)_localctx).n = or();
			setState(62);
			match(TOKEN_ZE);
			 ((GroupContext)_localctx).node =  ((GroupContext)_localctx).n.node; 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class OperatorContext extends ParserRuleContext {
		public Object node;
		public ComparisonContext c;
		public CallOperatorContext co;
		public GroupContext g;
		public ComparisonContext comparison() {
			return getRuleContext(ComparisonContext.class,0);
		}
		public CallOperatorContext callOperator() {
			return getRuleContext(CallOperatorContext.class,0);
		}
		public GroupContext group() {
			return getRuleContext(GroupContext.class,0);
		}
		public OperatorContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_operator; }
	}

	public final OperatorContext operator() throws RecognitionException {
		OperatorContext _localctx = new OperatorContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_operator);
		try {
			setState(74);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,2,_ctx) ) {
			case 1:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(65);
				((OperatorContext)_localctx).c = comparison();
				 ((OperatorContext)_localctx).node = ((OperatorContext)_localctx).c.cmp; 
				}
				}
				break;
			case 2:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(68);
				((OperatorContext)_localctx).co = callOperator();
				 ((OperatorContext)_localctx).node = ((OperatorContext)_localctx).co.call; 
				}
				}
				break;
			case 3:
				enterOuterAlt(_localctx, 3);
				{
				{
				setState(71);
				((OperatorContext)_localctx).g = group();
				 ((OperatorContext)_localctx).node = ((OperatorContext)_localctx).g.node; 
				}
				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CallOperatorContext extends ParserRuleContext {
		public Object call;
		public NameTypeContext no;
		public ArgumentContext a;
		public ArgumentContext an;
		public TerminalNode TOKEN_ZS() { return getToken(Rql4Parser.TOKEN_ZS, 0); }
		public TerminalNode TOKEN_ZE() { return getToken(Rql4Parser.TOKEN_ZE, 0); }
		public NameTypeContext nameType() {
			return getRuleContext(NameTypeContext.class,0);
		}
		public List<TerminalNode> TOKEN_CARKA() { return getTokens(Rql4Parser.TOKEN_CARKA); }
		public TerminalNode TOKEN_CARKA(int i) {
			return getToken(Rql4Parser.TOKEN_CARKA, i);
		}
		public List<ArgumentContext> argument() {
			return getRuleContexts(ArgumentContext.class);
		}
		public ArgumentContext argument(int i) {
			return getRuleContext(ArgumentContext.class,i);
		}
		public CallOperatorContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_callOperator; }
	}

	public final CallOperatorContext callOperator() throws RecognitionException {
		CallOperatorContext _localctx = new CallOperatorContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_callOperator);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 boolean e = true; 
			setState(77);
			((CallOperatorContext)_localctx).no = nameType();
			 ((CallOperatorContext)_localctx).call =  nodeFactory.callOperator(((CallOperatorContext)_localctx).no.ret); 
			setState(79);
			match(TOKEN_ZS);
			{
			{
			setState(81);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 28494L) != 0)) {
				{
				setState(80);
				((CallOperatorContext)_localctx).a = argument();
				}
			}

			 if( _localctx.a != null && ((CallOperatorContext)_localctx).a.args!=null)((CallOperator)_localctx.call).add(((CallOperatorContext)_localctx).a.args); 
			}
			setState(92);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_CARKA) {
				{
				{
				setState(85);
				match(TOKEN_CARKA);
				setState(87);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 28494L) != 0)) {
					{
					setState(86);
					((CallOperatorContext)_localctx).an = argument();
					}
				}

				 
					     		if(e && _localctx.a == null || ((CallOperatorContext)_localctx).a.args ==null){
					     			e = false;
					     			((CallOperator)_localctx.call).add(nodeFactory.typedValue(null, ""));
					     		}
					     		if( _localctx.an != null && ((CallOperatorContext)_localctx).an.args!=null)((CallOperator)_localctx.call).add(((CallOperatorContext)_localctx).an.args); 
					     		else ((CallOperator)_localctx.call).add(nodeFactory.typedValue(null, ""));
				                        
				                        _localctx.an = null;
					     		
					     	
				}
				}
				setState(94);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
			setState(95);
			match(TOKEN_ZE);
			 ((CallOperatorContext)_localctx).call =  ((CallOperator)_localctx.call).check(); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ArgumentContext extends ParserRuleContext {
		public Object args;
		public CallOperatorContext ca;
		public FnComparisonContext cb;
		public ValueContext v;
		public CallOperatorContext callOperator() {
			return getRuleContext(CallOperatorContext.class,0);
		}
		public FnComparisonContext fnComparison() {
			return getRuleContext(FnComparisonContext.class,0);
		}
		public ValueContext value() {
			return getRuleContext(ValueContext.class,0);
		}
		public ArgumentContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_argument; }
	}

	public final ArgumentContext argument() throws RecognitionException {
		ArgumentContext _localctx = new ArgumentContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_argument);
		try {
			setState(107);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,6,_ctx) ) {
			case 1:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(98);
				((ArgumentContext)_localctx).ca = callOperator();
				 ((ArgumentContext)_localctx).args =  ((ArgumentContext)_localctx).ca.call; 
				}
				}
				break;
			case 2:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(101);
				((ArgumentContext)_localctx).cb = fnComparison();
				 ((ArgumentContext)_localctx).args =  ((ArgumentContext)_localctx).cb.cmp; 
				}
				}
				break;
			case 3:
				enterOuterAlt(_localctx, 3);
				{
				{
				setState(104);
				((ArgumentContext)_localctx).v = value();
				 ((ArgumentContext)_localctx).args =  ((ArgumentContext)_localctx).v.oval; 
				}
				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ValueContext extends ParserRuleContext {
		public Object oval;
		public TypedValueContext tv;
		public ArrayContext a;
		public TypedValueContext typedValue() {
			return getRuleContext(TypedValueContext.class,0);
		}
		public ArrayContext array() {
			return getRuleContext(ArrayContext.class,0);
		}
		public ValueContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_value; }
	}

	public final ValueContext value() throws RecognitionException {
		ValueContext _localctx = new ValueContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_value);
		try {
			setState(115);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_NEROVNE:
			case TOKEN_MENSIEROVNE:
			case TOKEN_VEDCIEROVNE:
			case TOKEN_DOUBLEDOT:
			case TOKEN_MENSIE:
			case TOKEN_VEDCIE:
			case TOKEN_ROVNE:
			case NAME:
			case NAME_ONE_N:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(109);
				((ValueContext)_localctx).tv = typedValue();
				 ((ValueContext)_localctx).oval = ((ValueContext)_localctx).tv.oval; 
				}
				}
				break;
			case TOKEN_ZS:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(112);
				((ValueContext)_localctx).a = array();
				 ((ValueContext)_localctx).oval = ((ValueContext)_localctx).a.arr; 
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ArrayContext extends ParserRuleContext {
		public Object arr;
		public ValueContext v;
		public ValueContext vn;
		public List<TerminalNode> TOKEN_ZS() { return getTokens(Rql4Parser.TOKEN_ZS); }
		public TerminalNode TOKEN_ZS(int i) {
			return getToken(Rql4Parser.TOKEN_ZS, i);
		}
		public List<TerminalNode> TOKEN_ZE() { return getTokens(Rql4Parser.TOKEN_ZE); }
		public TerminalNode TOKEN_ZE(int i) {
			return getToken(Rql4Parser.TOKEN_ZE, i);
		}
		public List<TerminalNode> TOKEN_CARKA() { return getTokens(Rql4Parser.TOKEN_CARKA); }
		public TerminalNode TOKEN_CARKA(int i) {
			return getToken(Rql4Parser.TOKEN_CARKA, i);
		}
		public List<ValueContext> value() {
			return getRuleContexts(ValueContext.class);
		}
		public ValueContext value(int i) {
			return getRuleContext(ValueContext.class,i);
		}
		public ArrayContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_array; }
	}

	public final ArrayContext array() throws RecognitionException {
		ArrayContext _localctx = new ArrayContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_array);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((ArrayContext)_localctx).arr =  nodeFactory.array(); boolean e = true; boolean fn = false; 
			setState(118);
			match(TOKEN_ZS);
			{
			{
			setState(120);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,8,_ctx) ) {
			case 1:
				{
				setState(119);
				((ArrayContext)_localctx).v = value();
				}
				break;
			}
			 fn = false; 
			setState(126);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_ZS) {
				{
				setState(123);
				match(TOKEN_ZS);
				setState(124);
				match(TOKEN_ZE);
				 fn = true; 
				}
			}

			 if( _localctx.v != null && ((ArrayContext)_localctx).v.oval != null) nodeFactory.addToArray(_localctx.arr, ((ArrayContext)_localctx).v.oval, fn);  
			}
			setState(143);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_CARKA) {
				{
				{
				setState(130);
				match(TOKEN_CARKA);
				setState(132);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,10,_ctx) ) {
				case 1:
					{
					setState(131);
					((ArrayContext)_localctx).vn = value();
					}
					break;
				}
				 fn = false; 
				setState(138);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_ZS) {
					{
					setState(135);
					match(TOKEN_ZS);
					setState(136);
					match(TOKEN_ZE);
					 fn = true; 
					}
				}

				 // ak prve je nic a je tam ciarka
					      		if(e && ( _localctx.v == null || ((ArrayContext)_localctx).v.oval == null) ){
					      			e = false;
					      			nodeFactory.addToArray(_localctx.arr, nodeFactory.typedValue(null, "", fn), fn);
					      		}
					      		nodeFactory.addToArray(_localctx.arr, _localctx.vn == null || ((ArrayContext)_localctx).vn.oval == null ? nodeFactory.typedValue(null, "") : ((ArrayContext)_localctx).vn.oval, fn);
				                        _localctx.vn = null;
					      	
				}
				}
				setState(145);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
			setState(146);
			match(TOKEN_ZE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FnComparisonContext extends ParserRuleContext {
		public Object cmp;
		public NameTypeContext no;
		public NameTypeContext t;
		public TypedValueContext v;
		public List<NameTypeContext> nameType() {
			return getRuleContexts(NameTypeContext.class);
		}
		public NameTypeContext nameType(int i) {
			return getRuleContext(NameTypeContext.class,i);
		}
		public List<TerminalNode> TOKEN_ROVNE() { return getTokens(Rql4Parser.TOKEN_ROVNE); }
		public TerminalNode TOKEN_ROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_ROVNE, i);
		}
		public TypedValueContext typedValue() {
			return getRuleContext(TypedValueContext.class,0);
		}
		public FnComparisonContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_fnComparison; }
	}

	public final FnComparisonContext fnComparison() throws RecognitionException {
		FnComparisonContext _localctx = new FnComparisonContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_fnComparison);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 String op = "eq"; 
			setState(149);
			((FnComparisonContext)_localctx).no = nameType();
			{
			{
			setState(150);
			match(TOKEN_ROVNE);
			setState(155);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,13,_ctx) ) {
			case 1:
				{
				setState(151);
				((FnComparisonContext)_localctx).t = nameType();
				setState(152);
				match(TOKEN_ROVNE);
				 op = ((FnComparisonContext)_localctx).t.ret; 
				}
				break;
			}
			}
			}
			{
			setState(158);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 26446L) != 0)) {
				{
				setState(157);
				((FnComparisonContext)_localctx).v = typedValue();
				}
			}

			}
			 
			            ((FnComparisonContext)_localctx).cmp =  nodeFactory.callOperator(op); 
			            ((CallOperator)_localctx.cmp).add(nodeFactory.typedValue(null, ((FnComparisonContext)_localctx).no.ret));
			            ((CallOperator)_localctx.cmp).add(((FnComparisonContext)_localctx).v.oval);
			        
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ComparisonContext extends ParserRuleContext {
		public Object cmp;
		public NameTypeContext no;
		public Token o;
		public NameTypeContext t;
		public TypedValueCmpContext v;
		public List<NameTypeContext> nameType() {
			return getRuleContexts(NameTypeContext.class);
		}
		public NameTypeContext nameType(int i) {
			return getRuleContext(NameTypeContext.class,i);
		}
		public List<TerminalNode> TOKEN_ROVNE() { return getTokens(Rql4Parser.TOKEN_ROVNE); }
		public TerminalNode TOKEN_ROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_ROVNE, i);
		}
		public TerminalNode TOKEN_NEROVNE() { return getToken(Rql4Parser.TOKEN_NEROVNE, 0); }
		public TerminalNode TOKEN_MENSIE() { return getToken(Rql4Parser.TOKEN_MENSIE, 0); }
		public TerminalNode TOKEN_MENSIEROVNE() { return getToken(Rql4Parser.TOKEN_MENSIEROVNE, 0); }
		public TerminalNode TOKEN_VEDCIEROVNE() { return getToken(Rql4Parser.TOKEN_VEDCIEROVNE, 0); }
		public TerminalNode TOKEN_VEDCIE() { return getToken(Rql4Parser.TOKEN_VEDCIE, 0); }
		public TypedValueCmpContext typedValueCmp() {
			return getRuleContext(TypedValueCmpContext.class,0);
		}
		public ComparisonContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_comparison; }
	}

	public final ComparisonContext comparison() throws RecognitionException {
		ComparisonContext _localctx = new ComparisonContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_comparison);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(162);
			((ComparisonContext)_localctx).no = nameType();
			setState(170);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_ROVNE:
				{
				{
				setState(163);
				((ComparisonContext)_localctx).o = match(TOKEN_ROVNE);
				setState(167);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,15,_ctx) ) {
				case 1:
					{
					setState(164);
					((ComparisonContext)_localctx).t = nameType();
					setState(165);
					match(TOKEN_ROVNE);
					}
					break;
				}
				}
				}
				break;
			case TOKEN_NEROVNE:
			case TOKEN_MENSIEROVNE:
			case TOKEN_VEDCIEROVNE:
			case TOKEN_MENSIE:
			case TOKEN_VEDCIE:
				{
				{
				setState(169);
				((ComparisonContext)_localctx).o = _input.LT(1);
				_la = _input.LA(1);
				if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 782L) != 0)) ) {
					((ComparisonContext)_localctx).o = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			{
			setState(173);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 26574L) != 0)) {
				{
				setState(172);
				((ComparisonContext)_localctx).v = typedValueCmp();
				}
			}

			}
			 ((ComparisonContext)_localctx).cmp =  nodeFactory.comparison(((ComparisonContext)_localctx).no.ret, 
			                                            ((ComparisonContext)_localctx).o != null ? ((ComparisonContext)_localctx).o.getText() : null, 
			                                            _localctx.t != null && ((ComparisonContext)_localctx).t.ret != null ? ((ComparisonContext)_localctx).t.ret : null, 
			                                            _localctx.v == null || ((ComparisonContext)_localctx).v.oval == null ? nodeFactory.typedValue(null, "") : ((ComparisonContext)_localctx).v.oval 
			                                        ); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypedValContext extends ParserRuleContext {
		public StringBuilder oval;
		public Token v;
		public List<TerminalNode> NAME() { return getTokens(Rql4Parser.NAME); }
		public TerminalNode NAME(int i) {
			return getToken(Rql4Parser.NAME, i);
		}
		public List<TerminalNode> NAME_ONE_N() { return getTokens(Rql4Parser.NAME_ONE_N); }
		public TerminalNode NAME_ONE_N(int i) {
			return getToken(Rql4Parser.NAME_ONE_N, i);
		}
		public List<TerminalNode> TOKEN_DOUBLEDOT() { return getTokens(Rql4Parser.TOKEN_DOUBLEDOT); }
		public TerminalNode TOKEN_DOUBLEDOT(int i) {
			return getToken(Rql4Parser.TOKEN_DOUBLEDOT, i);
		}
		public List<TerminalNode> TOKEN_MENSIE() { return getTokens(Rql4Parser.TOKEN_MENSIE); }
		public TerminalNode TOKEN_MENSIE(int i) {
			return getToken(Rql4Parser.TOKEN_MENSIE, i);
		}
		public List<TerminalNode> TOKEN_VEDCIE() { return getTokens(Rql4Parser.TOKEN_VEDCIE); }
		public TerminalNode TOKEN_VEDCIE(int i) {
			return getToken(Rql4Parser.TOKEN_VEDCIE, i);
		}
		public List<TerminalNode> TOKEN_ROVNE() { return getTokens(Rql4Parser.TOKEN_ROVNE); }
		public TerminalNode TOKEN_ROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_ROVNE, i);
		}
		public List<TerminalNode> TOKEN_NEROVNE() { return getTokens(Rql4Parser.TOKEN_NEROVNE); }
		public TerminalNode TOKEN_NEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_NEROVNE, i);
		}
		public List<TerminalNode> TOKEN_MENSIEROVNE() { return getTokens(Rql4Parser.TOKEN_MENSIEROVNE); }
		public TerminalNode TOKEN_MENSIEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_MENSIEROVNE, i);
		}
		public List<TerminalNode> TOKEN_VEDCIEROVNE() { return getTokens(Rql4Parser.TOKEN_VEDCIEROVNE); }
		public TerminalNode TOKEN_VEDCIEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_VEDCIEROVNE, i);
		}
		public TypedValContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public TypedValContext(ParserRuleContext parent, int invokingState, StringBuilder oval) {
			super(parent, invokingState);
			this.oval = oval;
		}
		@Override public int getRuleIndex() { return RULE_typedVal; }
	}

	public final TypedValContext typedVal(StringBuilder oval) throws RecognitionException {
		TypedValContext _localctx = new TypedValContext(_ctx, getState(), oval);
		enterRule(_localctx, 22, RULE_typedVal);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(181);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 26446L) != 0)) {
				{
				{
				setState(177);
				((TypedValContext)_localctx).v = _input.LT(1);
				_la = _input.LA(1);
				if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 26446L) != 0)) ) {
					((TypedValContext)_localctx).v = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				oval.append(((TypedValContext)_localctx).v.getText());
				}
				}
				setState(183);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypedValueContext extends ParserRuleContext {
		public Object oval;
		public Token t;
		public Token v;
		public TypedValContext typedVal() {
			return getRuleContext(TypedValContext.class,0);
		}
		public TerminalNode NAME() { return getToken(Rql4Parser.NAME, 0); }
		public TerminalNode NAME_ONE_N() { return getToken(Rql4Parser.NAME_ONE_N, 0); }
		public TerminalNode TOKEN_DOUBLEDOT() { return getToken(Rql4Parser.TOKEN_DOUBLEDOT, 0); }
		public TerminalNode TOKEN_MENSIE() { return getToken(Rql4Parser.TOKEN_MENSIE, 0); }
		public TerminalNode TOKEN_VEDCIE() { return getToken(Rql4Parser.TOKEN_VEDCIE, 0); }
		public TerminalNode TOKEN_ROVNE() { return getToken(Rql4Parser.TOKEN_ROVNE, 0); }
		public TerminalNode TOKEN_NEROVNE() { return getToken(Rql4Parser.TOKEN_NEROVNE, 0); }
		public TerminalNode TOKEN_MENSIEROVNE() { return getToken(Rql4Parser.TOKEN_MENSIEROVNE, 0); }
		public TerminalNode TOKEN_VEDCIEROVNE() { return getToken(Rql4Parser.TOKEN_VEDCIEROVNE, 0); }
		public TypedValueContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_typedValue; }
	}

	public final TypedValueContext typedValue() throws RecognitionException {
		TypedValueContext _localctx = new TypedValueContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_typedValue);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 StringBuilder sb = new StringBuilder(); String type=null; 
			setState(199);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NAME:
				{
				{
				setState(185);
				((TypedValueContext)_localctx).t = match(NAME);
				setState(190);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,19,_ctx) ) {
				case 1:
					{
					{
					setState(186);
					match(TOKEN_DOUBLEDOT);
					type = ((TypedValueContext)_localctx).t.getText();
					setState(188);
					typedVal(sb);
					}
					}
					break;
				case 2:
					{
					{
					setState(189);
					typedVal(sb);
					}
					}
					break;
				}
				 
				                if(type == null){
				                    ((TypedValueContext)_localctx).oval =  nodeFactory.typedValue(null, ((TypedValueContext)_localctx).t.getText()+sb.toString() );  
				                }else{
				                    ((TypedValueContext)_localctx).oval =  nodeFactory.typedValue(type, sb.toString() );  
				                }
				           
				}
				}
				break;
			case TOKEN_NEROVNE:
			case TOKEN_MENSIEROVNE:
			case TOKEN_VEDCIEROVNE:
			case TOKEN_DOUBLEDOT:
			case TOKEN_MENSIE:
			case TOKEN_VEDCIE:
			case TOKEN_ROVNE:
			case NAME_ONE_N:
				{
				{
				setState(194);
				((TypedValueContext)_localctx).v = _input.LT(1);
				_la = _input.LA(1);
				if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 18254L) != 0)) ) {
					((TypedValueContext)_localctx).v = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				sb.append(((TypedValueContext)_localctx).v.getText());
				setState(196);
				typedVal(sb);
				 ((TypedValueContext)_localctx).oval =  nodeFactory.typedValue(null, sb.toString() );  
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypedValCmpContext extends ParserRuleContext {
		public StringBuilder oval;
		public Token v;
		public List<TerminalNode> NAME() { return getTokens(Rql4Parser.NAME); }
		public TerminalNode NAME(int i) {
			return getToken(Rql4Parser.NAME, i);
		}
		public List<TerminalNode> NAME_ONE_N() { return getTokens(Rql4Parser.NAME_ONE_N); }
		public TerminalNode NAME_ONE_N(int i) {
			return getToken(Rql4Parser.NAME_ONE_N, i);
		}
		public List<TerminalNode> TOKEN_DOUBLEDOT() { return getTokens(Rql4Parser.TOKEN_DOUBLEDOT); }
		public TerminalNode TOKEN_DOUBLEDOT(int i) {
			return getToken(Rql4Parser.TOKEN_DOUBLEDOT, i);
		}
		public List<TerminalNode> TOKEN_MENSIE() { return getTokens(Rql4Parser.TOKEN_MENSIE); }
		public TerminalNode TOKEN_MENSIE(int i) {
			return getToken(Rql4Parser.TOKEN_MENSIE, i);
		}
		public List<TerminalNode> TOKEN_VEDCIE() { return getTokens(Rql4Parser.TOKEN_VEDCIE); }
		public TerminalNode TOKEN_VEDCIE(int i) {
			return getToken(Rql4Parser.TOKEN_VEDCIE, i);
		}
		public List<TerminalNode> TOKEN_ROVNE() { return getTokens(Rql4Parser.TOKEN_ROVNE); }
		public TerminalNode TOKEN_ROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_ROVNE, i);
		}
		public List<TerminalNode> TOKEN_NEROVNE() { return getTokens(Rql4Parser.TOKEN_NEROVNE); }
		public TerminalNode TOKEN_NEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_NEROVNE, i);
		}
		public List<TerminalNode> TOKEN_MENSIEROVNE() { return getTokens(Rql4Parser.TOKEN_MENSIEROVNE); }
		public TerminalNode TOKEN_MENSIEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_MENSIEROVNE, i);
		}
		public List<TerminalNode> TOKEN_VEDCIEROVNE() { return getTokens(Rql4Parser.TOKEN_VEDCIEROVNE); }
		public TerminalNode TOKEN_VEDCIEROVNE(int i) {
			return getToken(Rql4Parser.TOKEN_VEDCIEROVNE, i);
		}
		public List<TerminalNode> TOKEN_CARKA() { return getTokens(Rql4Parser.TOKEN_CARKA); }
		public TerminalNode TOKEN_CARKA(int i) {
			return getToken(Rql4Parser.TOKEN_CARKA, i);
		}
		public TypedValCmpContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public TypedValCmpContext(ParserRuleContext parent, int invokingState, StringBuilder oval) {
			super(parent, invokingState);
			this.oval = oval;
		}
		@Override public int getRuleIndex() { return RULE_typedValCmp; }
	}

	public final TypedValCmpContext typedValCmp(StringBuilder oval) throws RecognitionException {
		TypedValCmpContext _localctx = new TypedValCmpContext(_ctx, getState(), oval);
		enterRule(_localctx, 26, RULE_typedValCmp);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(205);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 26574L) != 0)) {
				{
				{
				setState(201);
				((TypedValCmpContext)_localctx).v = _input.LT(1);
				_la = _input.LA(1);
				if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 26574L) != 0)) ) {
					((TypedValCmpContext)_localctx).v = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				oval.append(((TypedValCmpContext)_localctx).v.getText());
				}
				}
				setState(207);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypedValueCmpContext extends ParserRuleContext {
		public Object oval;
		public Token t;
		public Token v;
		public TypedValCmpContext typedValCmp() {
			return getRuleContext(TypedValCmpContext.class,0);
		}
		public TerminalNode NAME() { return getToken(Rql4Parser.NAME, 0); }
		public TerminalNode NAME_ONE_N() { return getToken(Rql4Parser.NAME_ONE_N, 0); }
		public TerminalNode TOKEN_DOUBLEDOT() { return getToken(Rql4Parser.TOKEN_DOUBLEDOT, 0); }
		public TerminalNode TOKEN_MENSIE() { return getToken(Rql4Parser.TOKEN_MENSIE, 0); }
		public TerminalNode TOKEN_VEDCIE() { return getToken(Rql4Parser.TOKEN_VEDCIE, 0); }
		public TerminalNode TOKEN_ROVNE() { return getToken(Rql4Parser.TOKEN_ROVNE, 0); }
		public TerminalNode TOKEN_NEROVNE() { return getToken(Rql4Parser.TOKEN_NEROVNE, 0); }
		public TerminalNode TOKEN_MENSIEROVNE() { return getToken(Rql4Parser.TOKEN_MENSIEROVNE, 0); }
		public TerminalNode TOKEN_VEDCIEROVNE() { return getToken(Rql4Parser.TOKEN_VEDCIEROVNE, 0); }
		public TerminalNode TOKEN_CARKA() { return getToken(Rql4Parser.TOKEN_CARKA, 0); }
		public TypedValueCmpContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_typedValueCmp; }
	}

	public final TypedValueCmpContext typedValueCmp() throws RecognitionException {
		TypedValueCmpContext _localctx = new TypedValueCmpContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_typedValueCmp);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 StringBuilder sb = new StringBuilder(); String type=null; 
			setState(223);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NAME:
				{
				{
				setState(209);
				((TypedValueCmpContext)_localctx).t = match(NAME);
				setState(214);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,22,_ctx) ) {
				case 1:
					{
					{
					setState(210);
					match(TOKEN_DOUBLEDOT);
					type = ((TypedValueCmpContext)_localctx).t.getText();
					setState(212);
					typedValCmp(sb);
					}
					}
					break;
				case 2:
					{
					{
					setState(213);
					typedValCmp(sb);
					}
					}
					break;
				}
				 
				                if(type == null){
				                    ((TypedValueCmpContext)_localctx).oval =  nodeFactory.typedValue(null, ((TypedValueCmpContext)_localctx).t.getText()+sb.toString() );  
				                }else{
				                    ((TypedValueCmpContext)_localctx).oval =  nodeFactory.typedValue(type, sb.toString() );  
				                }
				           
				}
				}
				break;
			case TOKEN_NEROVNE:
			case TOKEN_MENSIEROVNE:
			case TOKEN_VEDCIEROVNE:
			case TOKEN_DOUBLEDOT:
			case TOKEN_CARKA:
			case TOKEN_MENSIE:
			case TOKEN_VEDCIE:
			case TOKEN_ROVNE:
			case NAME_ONE_N:
				{
				{
				setState(218);
				((TypedValueCmpContext)_localctx).v = _input.LT(1);
				_la = _input.LA(1);
				if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 18382L) != 0)) ) {
					((TypedValueCmpContext)_localctx).v = (Token)_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				sb.append(((TypedValueCmpContext)_localctx).v.getText());
				setState(220);
				typedValCmp(sb);
				 ((TypedValueCmpContext)_localctx).oval =  nodeFactory.typedValue(null, sb.toString() );  
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class NameTypeContext extends ParserRuleContext {
		public String ret;
		public Token nm;
		public TerminalNode NAME() { return getToken(Rql4Parser.NAME, 0); }
		public TerminalNode NAME_ONE_N() { return getToken(Rql4Parser.NAME_ONE_N, 0); }
		public NameTypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_nameType; }
	}

	public final NameTypeContext nameType() throws RecognitionException {
		NameTypeContext _localctx = new NameTypeContext(_ctx, getState());
		enterRule(_localctx, 30, RULE_nameType);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(227);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NAME:
				{
				{
				setState(225);
				((NameTypeContext)_localctx).nm = match(NAME);
				}
				}
				break;
			case NAME_ONE_N:
				{
				{
				setState(226);
				((NameTypeContext)_localctx).nm = match(NAME_ONE_N);
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			 ((NameTypeContext)_localctx).ret =  ((NameTypeContext)_localctx).nm.getText(); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u000e\u00e8\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001"+
		"\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004"+
		"\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007"+
		"\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b"+
		"\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007"+
		"\u000f\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0005\u0001*\b\u0001\n\u0001"+
		"\f\u0001-\t\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001"+
		"\u0002\u0001\u0002\u0001\u0002\u0005\u00026\b\u0002\n\u0002\f\u00029\t"+
		"\u0002\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003\u0001\u0003\u0001"+
		"\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001"+
		"\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0003\u0004K\b"+
		"\u0004\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0003"+
		"\u0005R\b\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0003"+
		"\u0005X\b\u0005\u0001\u0005\u0005\u0005[\b\u0005\n\u0005\f\u0005^\t\u0005"+
		"\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006\u0001\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006"+
		"\u0003\u0006l\b\u0006\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0003\u0007t\b\u0007\u0001\b\u0001\b\u0001\b"+
		"\u0003\by\b\b\u0001\b\u0001\b\u0001\b\u0001\b\u0003\b\u007f\b\b\u0001"+
		"\b\u0001\b\u0001\b\u0001\b\u0003\b\u0085\b\b\u0001\b\u0001\b\u0001\b\u0001"+
		"\b\u0003\b\u008b\b\b\u0001\b\u0005\b\u008e\b\b\n\b\f\b\u0091\t\b\u0001"+
		"\b\u0001\b\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0003"+
		"\t\u009c\b\t\u0001\t\u0003\t\u009f\b\t\u0001\t\u0001\t\u0001\n\u0001\n"+
		"\u0001\n\u0001\n\u0001\n\u0003\n\u00a8\b\n\u0001\n\u0003\n\u00ab\b\n\u0001"+
		"\n\u0003\n\u00ae\b\n\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0005\u000b"+
		"\u00b4\b\u000b\n\u000b\f\u000b\u00b7\t\u000b\u0001\f\u0001\f\u0001\f\u0001"+
		"\f\u0001\f\u0001\f\u0003\f\u00bf\b\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001"+
		"\f\u0001\f\u0001\f\u0003\f\u00c8\b\f\u0001\r\u0001\r\u0005\r\u00cc\b\r"+
		"\n\r\f\r\u00cf\t\r\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001"+
		"\u000e\u0001\u000e\u0003\u000e\u00d7\b\u000e\u0001\u000e\u0001\u000e\u0001"+
		"\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0003\u000e\u00e0"+
		"\b\u000e\u0001\u000f\u0001\u000f\u0003\u000f\u00e4\b\u000f\u0001\u000f"+
		"\u0001\u000f\u0001\u000f\u0000\u0000\u0010\u0000\u0002\u0004\u0006\b\n"+
		"\f\u000e\u0010\u0012\u0014\u0016\u0018\u001a\u001c\u001e\u0000\u0005\u0002"+
		"\u0000\u0001\u0003\b\t\u0004\u0000\u0001\u0003\u0006\u0006\b\n\r\u000e"+
		"\u0004\u0000\u0001\u0003\u0006\u0006\b\n\u000e\u000e\u0003\u0000\u0001"+
		"\u0003\u0006\n\r\u000e\u0003\u0000\u0001\u0003\u0006\n\u000e\u000e\u00f2"+
		"\u0000 \u0001\u0000\u0000\u0000\u0002$\u0001\u0000\u0000\u0000\u00040"+
		"\u0001\u0000\u0000\u0000\u0006<\u0001\u0000\u0000\u0000\bJ\u0001\u0000"+
		"\u0000\u0000\nL\u0001\u0000\u0000\u0000\fk\u0001\u0000\u0000\u0000\u000e"+
		"s\u0001\u0000\u0000\u0000\u0010u\u0001\u0000\u0000\u0000\u0012\u0094\u0001"+
		"\u0000\u0000\u0000\u0014\u00a2\u0001\u0000\u0000\u0000\u0016\u00b5\u0001"+
		"\u0000\u0000\u0000\u0018\u00b8\u0001\u0000\u0000\u0000\u001a\u00cd\u0001"+
		"\u0000\u0000\u0000\u001c\u00d0\u0001\u0000\u0000\u0000\u001e\u00e3\u0001"+
		"\u0000\u0000\u0000 !\u0003\u0002\u0001\u0000!\"\u0006\u0000\uffff\uffff"+
		"\u0000\"#\u0005\u0000\u0000\u0001#\u0001\u0001\u0000\u0000\u0000$+\u0003"+
		"\u0004\u0002\u0000%&\u0005\u0004\u0000\u0000&\'\u0003\u0004\u0002\u0000"+
		"\'(\u0006\u0001\uffff\uffff\u0000(*\u0001\u0000\u0000\u0000)%\u0001\u0000"+
		"\u0000\u0000*-\u0001\u0000\u0000\u0000+)\u0001\u0000\u0000\u0000+,\u0001"+
		"\u0000\u0000\u0000,.\u0001\u0000\u0000\u0000-+\u0001\u0000\u0000\u0000"+
		"./\u0006\u0001\uffff\uffff\u0000/\u0003\u0001\u0000\u0000\u000007\u0003"+
		"\b\u0004\u000012\u0005\u0005\u0000\u000023\u0003\b\u0004\u000034\u0006"+
		"\u0002\uffff\uffff\u000046\u0001\u0000\u0000\u000051\u0001\u0000\u0000"+
		"\u000069\u0001\u0000\u0000\u000075\u0001\u0000\u0000\u000078\u0001\u0000"+
		"\u0000\u00008:\u0001\u0000\u0000\u000097\u0001\u0000\u0000\u0000:;\u0006"+
		"\u0002\uffff\uffff\u0000;\u0005\u0001\u0000\u0000\u0000<=\u0005\u000b"+
		"\u0000\u0000=>\u0003\u0002\u0001\u0000>?\u0005\f\u0000\u0000?@\u0006\u0003"+
		"\uffff\uffff\u0000@\u0007\u0001\u0000\u0000\u0000AB\u0003\u0014\n\u0000"+
		"BC\u0006\u0004\uffff\uffff\u0000CK\u0001\u0000\u0000\u0000DE\u0003\n\u0005"+
		"\u0000EF\u0006\u0004\uffff\uffff\u0000FK\u0001\u0000\u0000\u0000GH\u0003"+
		"\u0006\u0003\u0000HI\u0006\u0004\uffff\uffff\u0000IK\u0001\u0000\u0000"+
		"\u0000JA\u0001\u0000\u0000\u0000JD\u0001\u0000\u0000\u0000JG\u0001\u0000"+
		"\u0000\u0000K\t\u0001\u0000\u0000\u0000LM\u0006\u0005\uffff\uffff\u0000"+
		"MN\u0003\u001e\u000f\u0000NO\u0006\u0005\uffff\uffff\u0000OQ\u0005\u000b"+
		"\u0000\u0000PR\u0003\f\u0006\u0000QP\u0001\u0000\u0000\u0000QR\u0001\u0000"+
		"\u0000\u0000RS\u0001\u0000\u0000\u0000ST\u0006\u0005\uffff\uffff\u0000"+
		"T\\\u0001\u0000\u0000\u0000UW\u0005\u0007\u0000\u0000VX\u0003\f\u0006"+
		"\u0000WV\u0001\u0000\u0000\u0000WX\u0001\u0000\u0000\u0000XY\u0001\u0000"+
		"\u0000\u0000Y[\u0006\u0005\uffff\uffff\u0000ZU\u0001\u0000\u0000\u0000"+
		"[^\u0001\u0000\u0000\u0000\\Z\u0001\u0000\u0000\u0000\\]\u0001\u0000\u0000"+
		"\u0000]_\u0001\u0000\u0000\u0000^\\\u0001\u0000\u0000\u0000_`\u0005\f"+
		"\u0000\u0000`a\u0006\u0005\uffff\uffff\u0000a\u000b\u0001\u0000\u0000"+
		"\u0000bc\u0003\n\u0005\u0000cd\u0006\u0006\uffff\uffff\u0000dl\u0001\u0000"+
		"\u0000\u0000ef\u0003\u0012\t\u0000fg\u0006\u0006\uffff\uffff\u0000gl\u0001"+
		"\u0000\u0000\u0000hi\u0003\u000e\u0007\u0000ij\u0006\u0006\uffff\uffff"+
		"\u0000jl\u0001\u0000\u0000\u0000kb\u0001\u0000\u0000\u0000ke\u0001\u0000"+
		"\u0000\u0000kh\u0001\u0000\u0000\u0000l\r\u0001\u0000\u0000\u0000mn\u0003"+
		"\u0018\f\u0000no\u0006\u0007\uffff\uffff\u0000ot\u0001\u0000\u0000\u0000"+
		"pq\u0003\u0010\b\u0000qr\u0006\u0007\uffff\uffff\u0000rt\u0001\u0000\u0000"+
		"\u0000sm\u0001\u0000\u0000\u0000sp\u0001\u0000\u0000\u0000t\u000f\u0001"+
		"\u0000\u0000\u0000uv\u0006\b\uffff\uffff\u0000vx\u0005\u000b\u0000\u0000"+
		"wy\u0003\u000e\u0007\u0000xw\u0001\u0000\u0000\u0000xy\u0001\u0000\u0000"+
		"\u0000yz\u0001\u0000\u0000\u0000z~\u0006\b\uffff\uffff\u0000{|\u0005\u000b"+
		"\u0000\u0000|}\u0005\f\u0000\u0000}\u007f\u0006\b\uffff\uffff\u0000~{"+
		"\u0001\u0000\u0000\u0000~\u007f\u0001\u0000\u0000\u0000\u007f\u0080\u0001"+
		"\u0000\u0000\u0000\u0080\u0081\u0006\b\uffff\uffff\u0000\u0081\u008f\u0001"+
		"\u0000\u0000\u0000\u0082\u0084\u0005\u0007\u0000\u0000\u0083\u0085\u0003"+
		"\u000e\u0007\u0000\u0084\u0083\u0001\u0000\u0000\u0000\u0084\u0085\u0001"+
		"\u0000\u0000\u0000\u0085\u0086\u0001\u0000\u0000\u0000\u0086\u008a\u0006"+
		"\b\uffff\uffff\u0000\u0087\u0088\u0005\u000b\u0000\u0000\u0088\u0089\u0005"+
		"\f\u0000\u0000\u0089\u008b\u0006\b\uffff\uffff\u0000\u008a\u0087\u0001"+
		"\u0000\u0000\u0000\u008a\u008b\u0001\u0000\u0000\u0000\u008b\u008c\u0001"+
		"\u0000\u0000\u0000\u008c\u008e\u0006\b\uffff\uffff\u0000\u008d\u0082\u0001"+
		"\u0000\u0000\u0000\u008e\u0091\u0001\u0000\u0000\u0000\u008f\u008d\u0001"+
		"\u0000\u0000\u0000\u008f\u0090\u0001\u0000\u0000\u0000\u0090\u0092\u0001"+
		"\u0000\u0000\u0000\u0091\u008f\u0001\u0000\u0000\u0000\u0092\u0093\u0005"+
		"\f\u0000\u0000\u0093\u0011\u0001\u0000\u0000\u0000\u0094\u0095\u0006\t"+
		"\uffff\uffff\u0000\u0095\u0096\u0003\u001e\u000f\u0000\u0096\u009b\u0005"+
		"\n\u0000\u0000\u0097\u0098\u0003\u001e\u000f\u0000\u0098\u0099\u0005\n"+
		"\u0000\u0000\u0099\u009a\u0006\t\uffff\uffff\u0000\u009a\u009c\u0001\u0000"+
		"\u0000\u0000\u009b\u0097\u0001\u0000\u0000\u0000\u009b\u009c\u0001\u0000"+
		"\u0000\u0000\u009c\u009e\u0001\u0000\u0000\u0000\u009d\u009f\u0003\u0018"+
		"\f\u0000\u009e\u009d\u0001\u0000\u0000\u0000\u009e\u009f\u0001\u0000\u0000"+
		"\u0000\u009f\u00a0\u0001\u0000\u0000\u0000\u00a0\u00a1\u0006\t\uffff\uffff"+
		"\u0000\u00a1\u0013\u0001\u0000\u0000\u0000\u00a2\u00aa\u0003\u001e\u000f"+
		"\u0000\u00a3\u00a7\u0005\n\u0000\u0000\u00a4\u00a5\u0003\u001e\u000f\u0000"+
		"\u00a5\u00a6\u0005\n\u0000\u0000\u00a6\u00a8\u0001\u0000\u0000\u0000\u00a7"+
		"\u00a4\u0001\u0000\u0000\u0000\u00a7\u00a8\u0001\u0000\u0000\u0000\u00a8"+
		"\u00ab\u0001\u0000\u0000\u0000\u00a9\u00ab\u0007\u0000\u0000\u0000\u00aa"+
		"\u00a3\u0001\u0000\u0000\u0000\u00aa\u00a9\u0001\u0000\u0000\u0000\u00ab"+
		"\u00ad\u0001\u0000\u0000\u0000\u00ac\u00ae\u0003\u001c\u000e\u0000\u00ad"+
		"\u00ac\u0001\u0000\u0000\u0000\u00ad\u00ae\u0001\u0000\u0000\u0000\u00ae"+
		"\u00af\u0001\u0000\u0000\u0000\u00af\u00b0\u0006\n\uffff\uffff\u0000\u00b0"+
		"\u0015\u0001\u0000\u0000\u0000\u00b1\u00b2\u0007\u0001\u0000\u0000\u00b2"+
		"\u00b4\u0006\u000b\uffff\uffff\u0000\u00b3\u00b1\u0001\u0000\u0000\u0000"+
		"\u00b4\u00b7\u0001\u0000\u0000\u0000\u00b5\u00b3\u0001\u0000\u0000\u0000"+
		"\u00b5\u00b6\u0001\u0000\u0000\u0000\u00b6\u0017\u0001\u0000\u0000\u0000"+
		"\u00b7\u00b5\u0001\u0000\u0000\u0000\u00b8\u00c7\u0006\f\uffff\uffff\u0000"+
		"\u00b9\u00be\u0005\r\u0000\u0000\u00ba\u00bb\u0005\u0006\u0000\u0000\u00bb"+
		"\u00bc\u0006\f\uffff\uffff\u0000\u00bc\u00bf\u0003\u0016\u000b\u0000\u00bd"+
		"\u00bf\u0003\u0016\u000b\u0000\u00be\u00ba\u0001\u0000\u0000\u0000\u00be"+
		"\u00bd\u0001\u0000\u0000\u0000\u00bf\u00c0\u0001\u0000\u0000\u0000\u00c0"+
		"\u00c1\u0006\f\uffff\uffff\u0000\u00c1\u00c8\u0001\u0000\u0000\u0000\u00c2"+
		"\u00c3\u0007\u0002\u0000\u0000\u00c3\u00c4\u0006\f\uffff\uffff\u0000\u00c4"+
		"\u00c5\u0003\u0016\u000b\u0000\u00c5\u00c6\u0006\f\uffff\uffff\u0000\u00c6"+
		"\u00c8\u0001\u0000\u0000\u0000\u00c7\u00b9\u0001\u0000\u0000\u0000\u00c7"+
		"\u00c2\u0001\u0000\u0000\u0000\u00c8\u0019\u0001\u0000\u0000\u0000\u00c9"+
		"\u00ca\u0007\u0003\u0000\u0000\u00ca\u00cc\u0006\r\uffff\uffff\u0000\u00cb"+
		"\u00c9\u0001\u0000\u0000\u0000\u00cc\u00cf\u0001\u0000\u0000\u0000\u00cd"+
		"\u00cb\u0001\u0000\u0000\u0000\u00cd\u00ce\u0001\u0000\u0000\u0000\u00ce"+
		"\u001b\u0001\u0000\u0000\u0000\u00cf\u00cd\u0001\u0000\u0000\u0000\u00d0"+
		"\u00df\u0006\u000e\uffff\uffff\u0000\u00d1\u00d6\u0005\r\u0000\u0000\u00d2"+
		"\u00d3\u0005\u0006\u0000\u0000\u00d3\u00d4\u0006\u000e\uffff\uffff\u0000"+
		"\u00d4\u00d7\u0003\u001a\r\u0000\u00d5\u00d7\u0003\u001a\r\u0000\u00d6"+
		"\u00d2\u0001\u0000\u0000\u0000\u00d6\u00d5\u0001\u0000\u0000\u0000\u00d7"+
		"\u00d8\u0001\u0000\u0000\u0000\u00d8\u00d9\u0006\u000e\uffff\uffff\u0000"+
		"\u00d9\u00e0\u0001\u0000\u0000\u0000\u00da\u00db\u0007\u0004\u0000\u0000"+
		"\u00db\u00dc\u0006\u000e\uffff\uffff\u0000\u00dc\u00dd\u0003\u001a\r\u0000"+
		"\u00dd\u00de\u0006\u000e\uffff\uffff\u0000\u00de\u00e0\u0001\u0000\u0000"+
		"\u0000\u00df\u00d1\u0001\u0000\u0000\u0000\u00df\u00da\u0001\u0000\u0000"+
		"\u0000\u00e0\u001d\u0001\u0000\u0000\u0000\u00e1\u00e4\u0005\r\u0000\u0000"+
		"\u00e2\u00e4\u0005\u000e\u0000\u0000\u00e3\u00e1\u0001\u0000\u0000\u0000"+
		"\u00e3\u00e2\u0001\u0000\u0000\u0000\u00e4\u00e5\u0001\u0000\u0000\u0000"+
		"\u00e5\u00e6\u0006\u000f\uffff\uffff\u0000\u00e6\u001f\u0001\u0000\u0000"+
		"\u0000\u0019+7JQW\\ksx~\u0084\u008a\u008f\u009b\u009e\u00a7\u00aa\u00ad"+
		"\u00b5\u00be\u00c7\u00cd\u00d6\u00df\u00e3";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}