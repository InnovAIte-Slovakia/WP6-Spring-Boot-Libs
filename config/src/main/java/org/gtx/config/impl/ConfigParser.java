// Generated from /config/src/main/java/org/gtx/config/impl/Config.g4 by ANTLR 4.10.1
package org.gtx.config.impl;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.ParserATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.gtx.config.Config;
import org.gtx.config.Path;

import java.util.ArrayList;
import java.util.List;

import static org.gtx.config.impl.Utils.*;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast"})
public class ConfigParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.10.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		DOBLE_DOT=1, SEPARATOR=2, ARRAY_START=3, ARRAY_END=4, FUNC_START=5, FUNC_END=6, 
		NODE_START=7, NODE_END=8, EQ=9, COMMA=10, STR=11, NAME=12, LINE_COMMENT=13, 
		COMMENT=14, WS=15;
	public static final int
		RULE_config = 0, RULE_func = 1, RULE_node = 2, RULE_value = 3, RULE_array = 4, 
		RULE_pair = 5, RULE_path = 6, RULE_args = 7, RULE_id = 8;
	private static String[] makeRuleNames() {
		return new String[] {
			"config", "func", "node", "value", "array", "pair", "path", "args", "id"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "':'", null, "'['", "']'", "'('", "')'", "'{'", "'}'", "'='", "','"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "DOBLE_DOT", "SEPARATOR", "ARRAY_START", "ARRAY_END", "FUNC_START", 
			"FUNC_END", "NODE_START", "NODE_END", "EQ", "COMMA", "STR", "NAME", "LINE_COMMENT", 
			"COMMENT", "WS"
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
	public String getGrammarFileName() { return "Config.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public ConfigParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	public static class ConfigContext extends ParserRuleContext {
		public Config c;
		public TerminalNode EOF() { return getToken(ConfigParser.EOF, 0); }
		public List<NodeContext> node() {
			return getRuleContexts(NodeContext.class);
		}
		public NodeContext node(int i) {
			return getRuleContext(NodeContext.class,i);
		}
		public List<FuncContext> func() {
			return getRuleContexts(FuncContext.class);
		}
		public FuncContext func(int i) {
			return getRuleContext(FuncContext.class,i);
		}
		public ConfigContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_config; }
	}

	public final ConfigContext config() throws RecognitionException {
		ConfigContext _localctx = new ConfigContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_config);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((ConfigContext)_localctx).c =  new Config(); 
			{
			setState(23);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==STR || _la==NAME) {
				{
				setState(21);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,0,_ctx) ) {
				case 1:
					{
					{
					setState(19);
					node( _localctx.c, emptyPath() );
					}
					}
					break;
				case 2:
					{
					{
					setState(20);
					func( _localctx.c );
					}
					}
					break;
				}
				}
				setState(25);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
			setState(26);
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

	public static class FuncContext extends ParserRuleContext {
		public Config cnf;
		public IdContext i;
		public ArgsContext p;
		public ValueContext v;
		public TerminalNode FUNC_START() { return getToken(ConfigParser.FUNC_START, 0); }
		public TerminalNode FUNC_END() { return getToken(ConfigParser.FUNC_END, 0); }
		public TerminalNode EQ() { return getToken(ConfigParser.EQ, 0); }
		public IdContext id() {
			return getRuleContext(IdContext.class,0);
		}
		public ArgsContext args() {
			return getRuleContext(ArgsContext.class,0);
		}
		public ValueContext value() {
			return getRuleContext(ValueContext.class,0);
		}
		public FuncContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public FuncContext(ParserRuleContext parent, int invokingState, Config cnf) {
			super(parent, invokingState);
			this.cnf = cnf;
		}
		@Override public int getRuleIndex() { return RULE_func; }
	}

	public final FuncContext func(Config cnf) throws RecognitionException {
		FuncContext _localctx = new FuncContext(_ctx, getState(), cnf);
		enterRule(_localctx, 2, RULE_func);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(28);
			((FuncContext)_localctx).i = id();
			setState(29);
			match(FUNC_START);
			setState(30);
			((FuncContext)_localctx).p = args();
			setState(31);
			match(FUNC_END);
			setState(32);
			match(EQ);
			setState(33);
			((FuncContext)_localctx).v = value();
			 cnf.add(((FuncContext)_localctx).i.s, pathValue(((FuncContext)_localctx).p.p), ((FuncContext)_localctx).v.o); 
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

	public static class NodeContext extends ParserRuleContext {
		public Config cnf;
		public List<String> p;
		public PathContext c;
		public ValueContext v;
		public PathContext path() {
			return getRuleContext(PathContext.class,0);
		}
		public TerminalNode NODE_START() { return getToken(ConfigParser.NODE_START, 0); }
		public TerminalNode NODE_END() { return getToken(ConfigParser.NODE_END, 0); }
		public TerminalNode EQ() { return getToken(ConfigParser.EQ, 0); }
		public ValueContext value() {
			return getRuleContext(ValueContext.class,0);
		}
		public List<NodeContext> node() {
			return getRuleContexts(NodeContext.class);
		}
		public NodeContext node(int i) {
			return getRuleContext(NodeContext.class,i);
		}
		public NodeContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public NodeContext(ParserRuleContext parent, int invokingState, Config cnf, List<String> p) {
			super(parent, invokingState);
			this.cnf = cnf;
			this.p = p;
		}
		@Override public int getRuleIndex() { return RULE_node; }
	}

	public final NodeContext node(Config cnf,List<String> p) throws RecognitionException {
		NodeContext _localctx = new NodeContext(_ctx, getState(), cnf, p);
		enterRule(_localctx, 4, RULE_node);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(36);
			((NodeContext)_localctx).c = path();
			 List<String> a = combinePath(p, ((NodeContext)_localctx).c.p); 
			setState(56);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NODE_START:
				{
				{
				setState(38);
				match(NODE_START);
				{
				setState(43);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==EQ) {
					{
					setState(39);
					match(EQ);
					setState(40);
					((NodeContext)_localctx).v = value();
					 _localctx.cnf.put( new Path(a), ((NodeContext)_localctx).v.o); 
					}
				}

				}
				{
				setState(48);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==STR || _la==NAME) {
					{
					{
					setState(45);
					node( cnf, a );
					}
					}
					setState(50);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				setState(51);
				match(NODE_END);
				}
				}
				break;
			case EQ:
				{
				{
				setState(52);
				match(EQ);
				setState(53);
				((NodeContext)_localctx).v = value();
				 _localctx.cnf.put( new Path(a), ((NodeContext)_localctx).v.o); 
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

	public static class ValueContext extends ParserRuleContext {
		public Object o;
		public PathContext p;
		public ArrayContext a;
		public PathContext path() {
			return getRuleContext(PathContext.class,0);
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
		enterRule(_localctx, 6, RULE_value);
		try {
			setState(64);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case STR:
			case NAME:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(58);
				((ValueContext)_localctx).p = path();
				 ((ValueContext)_localctx).o =  pathValue(((ValueContext)_localctx).p.p); 
				}
				}
				break;
			case ARRAY_START:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(61);
				((ValueContext)_localctx).a = array();
				 ((ValueContext)_localctx).o =  ((ValueContext)_localctx).a.a; 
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

	public static class ArrayContext extends ParserRuleContext {
		public Object a;
		public PairContext p;
		public TerminalNode ARRAY_START() { return getToken(ConfigParser.ARRAY_START, 0); }
		public TerminalNode ARRAY_END() { return getToken(ConfigParser.ARRAY_END, 0); }
		public TerminalNode DOBLE_DOT() { return getToken(ConfigParser.DOBLE_DOT, 0); }
		public List<PairContext> pair() {
			return getRuleContexts(PairContext.class);
		}
		public PairContext pair(int i) {
			return getRuleContext(PairContext.class,i);
		}
		public List<TerminalNode> COMMA() { return getTokens(ConfigParser.COMMA); }
		public TerminalNode COMMA(int i) {
			return getToken(ConfigParser.COMMA, i);
		}
		public ArrayContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_array; }
	}

	public final ArrayContext array() throws RecognitionException {
		ArrayContext _localctx = new ArrayContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_array);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 PairArray a = new PairArray(); 
			setState(67);
			match(ARRAY_START);
			setState(81);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case DOBLE_DOT:
				{
				{
				setState(68);
				match(DOBLE_DOT);
				 a.empty(); 
				}
				}
				break;
			case ARRAY_START:
			case STR:
			case NAME:
				{
				{
				setState(70);
				((ArrayContext)_localctx).p = pair();
				 a.add(((ArrayContext)_localctx).p.p); 
				setState(78);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==COMMA) {
					{
					{
					setState(72);
					match(COMMA);
					setState(73);
					((ArrayContext)_localctx).p = pair();
					 a.add(((ArrayContext)_localctx).p.p); 
					}
					}
					setState(80);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				break;
			case ARRAY_END:
				break;
			default:
				break;
			}
			setState(83);
			match(ARRAY_END);
			 ((ArrayContext)_localctx).a =  a. value(); 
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

	public static class PairContext extends ParserRuleContext {
		public Pair p;
		public ValueContext v;
		public List<ValueContext> value() {
			return getRuleContexts(ValueContext.class);
		}
		public ValueContext value(int i) {
			return getRuleContext(ValueContext.class,i);
		}
		public TerminalNode DOBLE_DOT() { return getToken(ConfigParser.DOBLE_DOT, 0); }
		public PairContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_pair; }
	}

	public final PairContext pair() throws RecognitionException {
		PairContext _localctx = new PairContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_pair);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(86);
			((PairContext)_localctx).v = value();
			 ((PairContext)_localctx).p =  new Pair(((PairContext)_localctx).v.o); 
			{
			setState(92);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==DOBLE_DOT) {
				{
				setState(88);
				match(DOBLE_DOT);
				setState(89);
				((PairContext)_localctx).v = value();
				 _localctx.p.set(((PairContext)_localctx).v.o); 
				}
			}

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

	public static class PathContext extends ParserRuleContext {
		public ArrayList<String> p;
		public IdContext i;
		public Token s;
		public List<IdContext> id() {
			return getRuleContexts(IdContext.class);
		}
		public IdContext id(int i) {
			return getRuleContext(IdContext.class,i);
		}
		public List<TerminalNode> SEPARATOR() { return getTokens(ConfigParser.SEPARATOR); }
		public TerminalNode SEPARATOR(int i) {
			return getToken(ConfigParser.SEPARATOR, i);
		}
		public PathContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_path; }
	}

	public final PathContext path() throws RecognitionException {
		PathContext _localctx = new PathContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_path);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((PathContext)_localctx).p =  new ArrayList<>(); 
			setState(95);
			((PathContext)_localctx).i = id();
			 _localctx.p.add(((PathContext)_localctx).i.s); 
			setState(104);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==SEPARATOR) {
				{
				{
				setState(97);
				((PathContext)_localctx).s = match(SEPARATOR);
				 _localctx.p.add(((PathContext)_localctx).s.getText()); 
				setState(99);
				((PathContext)_localctx).i = id();
				 _localctx.p.add(((PathContext)_localctx).i.s); 
				}
				}
				setState(106);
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

	public static class ArgsContext extends ParserRuleContext {
		public ArrayList<String> p;
		public Token s;
		public IdContext i;
		public List<TerminalNode> SEPARATOR() { return getTokens(ConfigParser.SEPARATOR); }
		public TerminalNode SEPARATOR(int i) {
			return getToken(ConfigParser.SEPARATOR, i);
		}
		public List<IdContext> id() {
			return getRuleContexts(IdContext.class);
		}
		public IdContext id(int i) {
			return getRuleContext(IdContext.class,i);
		}
		public ArgsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_args; }
	}

	public final ArgsContext args() throws RecognitionException {
		ArgsContext _localctx = new ArgsContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_args);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((ArgsContext)_localctx).p =  new ArrayList<>(); 
			setState(113); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				setState(113);
				_errHandler.sync(this);
				switch (_input.LA(1)) {
				case SEPARATOR:
					{
					{
					setState(108);
					((ArgsContext)_localctx).s = match(SEPARATOR);
					 _localctx.p.add(((ArgsContext)_localctx).s.getText()); 
					}
					}
					break;
				case STR:
				case NAME:
					{
					{
					setState(110);
					((ArgsContext)_localctx).i = id();
					 _localctx.p.add(((ArgsContext)_localctx).i.s); 
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				}
				setState(115); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( (((_la) & ~0x3f) == 0 && ((1L << _la) & ((1L << SEPARATOR) | (1L << STR) | (1L << NAME))) != 0) );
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

	public static class IdContext extends ParserRuleContext {
		public String s;
		public Token v;
		public TerminalNode STR() { return getToken(ConfigParser.STR, 0); }
		public TerminalNode NAME() { return getToken(ConfigParser.NAME, 0); }
		public IdContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_id; }
	}

	public final IdContext id() throws RecognitionException {
		IdContext _localctx = new IdContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_id);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(117);
			((IdContext)_localctx).v = _input.LT(1);
			_la = _input.LA(1);
			if ( !(_la==STR || _la==NAME) ) {
				((IdContext)_localctx).v = (Token)_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			 ((IdContext)_localctx).s = str(((IdContext)_localctx).v.getText()); 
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
		"\u0004\u0001\u000fy\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0001\u0000\u0001\u0000\u0001\u0000\u0005\u0000\u0016\b\u0000"+
		"\n\u0000\f\u0000\u0019\t\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001"+
		"\u0002\u0001\u0002\u0003\u0002,\b\u0002\u0001\u0002\u0005\u0002/\b\u0002"+
		"\n\u0002\f\u00022\t\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0003\u00029\b\u0002\u0001\u0003\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0001\u0003\u0003\u0003A\b\u0003\u0001\u0004"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0005\u0004M\b\u0004\n\u0004\f\u0004"+
		"P\t\u0004\u0003\u0004R\b\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001"+
		"\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0003"+
		"\u0005]\b\u0005\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001"+
		"\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0005\u0006g\b\u0006\n\u0006"+
		"\f\u0006j\t\u0006\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001"+
		"\u0007\u0001\u0007\u0004\u0007r\b\u0007\u000b\u0007\f\u0007s\u0001\b\u0001"+
		"\b\u0001\b\u0001\b\u0000\u0000\t\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010"+
		"\u0000\u0001\u0001\u0000\u000b\f|\u0000\u0012\u0001\u0000\u0000\u0000"+
		"\u0002\u001c\u0001\u0000\u0000\u0000\u0004$\u0001\u0000\u0000\u0000\u0006"+
		"@\u0001\u0000\u0000\u0000\bB\u0001\u0000\u0000\u0000\nV\u0001\u0000\u0000"+
		"\u0000\f^\u0001\u0000\u0000\u0000\u000ek\u0001\u0000\u0000\u0000\u0010"+
		"u\u0001\u0000\u0000\u0000\u0012\u0017\u0006\u0000\uffff\uffff\u0000\u0013"+
		"\u0016\u0003\u0004\u0002\u0000\u0014\u0016\u0003\u0002\u0001\u0000\u0015"+
		"\u0013\u0001\u0000\u0000\u0000\u0015\u0014\u0001\u0000\u0000\u0000\u0016"+
		"\u0019\u0001\u0000\u0000\u0000\u0017\u0015\u0001\u0000\u0000\u0000\u0017"+
		"\u0018\u0001\u0000\u0000\u0000\u0018\u001a\u0001\u0000\u0000\u0000\u0019"+
		"\u0017\u0001\u0000\u0000\u0000\u001a\u001b\u0005\u0000\u0000\u0001\u001b"+
		"\u0001\u0001\u0000\u0000\u0000\u001c\u001d\u0003\u0010\b\u0000\u001d\u001e"+
		"\u0005\u0005\u0000\u0000\u001e\u001f\u0003\u000e\u0007\u0000\u001f \u0005"+
		"\u0006\u0000\u0000 !\u0005\t\u0000\u0000!\"\u0003\u0006\u0003\u0000\""+
		"#\u0006\u0001\uffff\uffff\u0000#\u0003\u0001\u0000\u0000\u0000$%\u0003"+
		"\f\u0006\u0000%8\u0006\u0002\uffff\uffff\u0000&+\u0005\u0007\u0000\u0000"+
		"\'(\u0005\t\u0000\u0000()\u0003\u0006\u0003\u0000)*\u0006\u0002\uffff"+
		"\uffff\u0000*,\u0001\u0000\u0000\u0000+\'\u0001\u0000\u0000\u0000+,\u0001"+
		"\u0000\u0000\u0000,0\u0001\u0000\u0000\u0000-/\u0003\u0004\u0002\u0000"+
		".-\u0001\u0000\u0000\u0000/2\u0001\u0000\u0000\u00000.\u0001\u0000\u0000"+
		"\u000001\u0001\u0000\u0000\u000013\u0001\u0000\u0000\u000020\u0001\u0000"+
		"\u0000\u000039\u0005\b\u0000\u000045\u0005\t\u0000\u000056\u0003\u0006"+
		"\u0003\u000067\u0006\u0002\uffff\uffff\u000079\u0001\u0000\u0000\u0000"+
		"8&\u0001\u0000\u0000\u000084\u0001\u0000\u0000\u00009\u0005\u0001\u0000"+
		"\u0000\u0000:;\u0003\f\u0006\u0000;<\u0006\u0003\uffff\uffff\u0000<A\u0001"+
		"\u0000\u0000\u0000=>\u0003\b\u0004\u0000>?\u0006\u0003\uffff\uffff\u0000"+
		"?A\u0001\u0000\u0000\u0000@:\u0001\u0000\u0000\u0000@=\u0001\u0000\u0000"+
		"\u0000A\u0007\u0001\u0000\u0000\u0000BC\u0006\u0004\uffff\uffff\u0000"+
		"CQ\u0005\u0003\u0000\u0000DE\u0005\u0001\u0000\u0000ER\u0006\u0004\uffff"+
		"\uffff\u0000FG\u0003\n\u0005\u0000GN\u0006\u0004\uffff\uffff\u0000HI\u0005"+
		"\n\u0000\u0000IJ\u0003\n\u0005\u0000JK\u0006\u0004\uffff\uffff\u0000K"+
		"M\u0001\u0000\u0000\u0000LH\u0001\u0000\u0000\u0000MP\u0001\u0000\u0000"+
		"\u0000NL\u0001\u0000\u0000\u0000NO\u0001\u0000\u0000\u0000OR\u0001\u0000"+
		"\u0000\u0000PN\u0001\u0000\u0000\u0000QD\u0001\u0000\u0000\u0000QF\u0001"+
		"\u0000\u0000\u0000QR\u0001\u0000\u0000\u0000RS\u0001\u0000\u0000\u0000"+
		"ST\u0005\u0004\u0000\u0000TU\u0006\u0004\uffff\uffff\u0000U\t\u0001\u0000"+
		"\u0000\u0000VW\u0003\u0006\u0003\u0000W\\\u0006\u0005\uffff\uffff\u0000"+
		"XY\u0005\u0001\u0000\u0000YZ\u0003\u0006\u0003\u0000Z[\u0006\u0005\uffff"+
		"\uffff\u0000[]\u0001\u0000\u0000\u0000\\X\u0001\u0000\u0000\u0000\\]\u0001"+
		"\u0000\u0000\u0000]\u000b\u0001\u0000\u0000\u0000^_\u0006\u0006\uffff"+
		"\uffff\u0000_`\u0003\u0010\b\u0000`h\u0006\u0006\uffff\uffff\u0000ab\u0005"+
		"\u0002\u0000\u0000bc\u0006\u0006\uffff\uffff\u0000cd\u0003\u0010\b\u0000"+
		"de\u0006\u0006\uffff\uffff\u0000eg\u0001\u0000\u0000\u0000fa\u0001\u0000"+
		"\u0000\u0000gj\u0001\u0000\u0000\u0000hf\u0001\u0000\u0000\u0000hi\u0001"+
		"\u0000\u0000\u0000i\r\u0001\u0000\u0000\u0000jh\u0001\u0000\u0000\u0000"+
		"kq\u0006\u0007\uffff\uffff\u0000lm\u0005\u0002\u0000\u0000mr\u0006\u0007"+
		"\uffff\uffff\u0000no\u0003\u0010\b\u0000op\u0006\u0007\uffff\uffff\u0000"+
		"pr\u0001\u0000\u0000\u0000ql\u0001\u0000\u0000\u0000qn\u0001\u0000\u0000"+
		"\u0000rs\u0001\u0000\u0000\u0000sq\u0001\u0000\u0000\u0000st\u0001\u0000"+
		"\u0000\u0000t\u000f\u0001\u0000\u0000\u0000uv\u0007\u0000\u0000\u0000"+
		"vw\u0006\b\uffff\uffff\u0000w\u0011\u0001\u0000\u0000\u0000\f\u0015\u0017"+
		"+08@NQ\\hqs";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}