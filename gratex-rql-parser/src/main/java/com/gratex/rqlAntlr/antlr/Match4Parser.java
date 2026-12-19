// Generated from /gratex-rql-parser/src/main/java/com/gratex/rqlAntlr/antlr/Match4.g4 by ANTLR 4.10.1
package com.gratex.rqlAntlr.antlr;

import com.gratex.rqlAntlr.match.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.ParserATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast"})
public class Match4Parser extends Parser {
	static { RuntimeMetaData.checkVersion("4.10.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, TOKEN_DOT=3, TOKEN_NOT=4, TOKEN_IF=5, TOKEN_IFIF=6, TOKEN_OOR=7, 
		TOKEN_OAND=8, TOKEN_OPTOR=9, TOKEN_OPTAND=10, TOKEN_REC_OPTOR=11, TOKEN_REC_OPTAND=12, 
		TOKEN_OPTEND=13, OR_REC=14, AND_REC=15, TOKEN_EQ=16, TOKEN_M=17, TOKEN_C=18, 
		TOKEN_DOUBLEDOT=19, TOKEN_STAR=20, TOKEN_SLASH=21, TOKEN_PLUS=22, TOKEN_OR_OR=23, 
		TOKEN_AND_AND=24, TOKEN_OR=25, TOKEN_AND=26, TOKEN_Q=27, TOKEN_ZS=28, 
		TOKEN_ZE=29, TOKEN_BS=30, TOKEN_BE=31, TOKEN_A2=32, REXP=33, NAME=34, 
		NUM=35, WS=36;
	public static final int
		RULE_query = 0, RULE_treeMatch = 1, RULE_logIf = 2, RULE_logIfIf = 3, 
		RULE_onlOr = 4, RULE_onlAnd = 5, RULE_anyOrGlobal = 6, RULE_anyAndGlobal = 7, 
		RULE_anyOr = 8, RULE_anyAnd = 9, RULE_indOr = 10, RULE_indAnd = 11, RULE_orOpt = 12, 
		RULE_orOptIn = 13, RULE_andOpt = 14, RULE_andOptIn = 15, RULE_or = 16, 
		RULE_and = 17, RULE_group = 18, RULE_not = 19, RULE_onAll = 20, RULE_element = 21, 
		RULE_card = 22, RULE_idf = 23, RULE_array = 24, RULE_shortMatch = 25, 
		RULE_match = 26;
	private static String[] makeRuleNames() {
		return new String[] {
			"query", "treeMatch", "logIf", "logIfIf", "onlOr", "onlAnd", "anyOrGlobal", 
			"anyAndGlobal", "anyOr", "anyAnd", "indOr", "indAnd", "orOpt", "orOptIn", 
			"andOpt", "andOptIn", "or", "and", "group", "not", "onAll", "element", 
			"card", "idf", "array", "shortMatch", "match"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'[+|'", "'[+&'", "'.'", "'!'", "'=>'", "'<=>'", "'?|'", "'?&'", 
			"'[|'", "'[&'", "'[:|'", "'[:&'", "']'", "':|'", "':&'", "'='", "'-'", 
			"','", "':'", "'*'", "'/'", "'+'", "'||'", "'&&'", "'|'", "'&'", "'?'", 
			"'('", "')'", "'{'", "'}'", "'@'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, "TOKEN_DOT", "TOKEN_NOT", "TOKEN_IF", "TOKEN_IFIF", 
			"TOKEN_OOR", "TOKEN_OAND", "TOKEN_OPTOR", "TOKEN_OPTAND", "TOKEN_REC_OPTOR", 
			"TOKEN_REC_OPTAND", "TOKEN_OPTEND", "OR_REC", "AND_REC", "TOKEN_EQ", 
			"TOKEN_M", "TOKEN_C", "TOKEN_DOUBLEDOT", "TOKEN_STAR", "TOKEN_SLASH", 
			"TOKEN_PLUS", "TOKEN_OR_OR", "TOKEN_AND_AND", "TOKEN_OR", "TOKEN_AND", 
			"TOKEN_Q", "TOKEN_ZS", "TOKEN_ZE", "TOKEN_BS", "TOKEN_BE", "TOKEN_A2", 
			"REXP", "NAME", "NUM", "WS"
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
	public String getGrammarFileName() { return "Match4.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }


		private java.util.Map<String, MtNode> resolve;
		
		public Match4Parser(TokenStream input, java.util.Map<String, MtNode> resolve){
			this(input);
			this.resolve = resolve;
		}

	public Match4Parser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	public static class QueryContext extends ParserRuleContext {
		public MtNode node;
		public LogIfContext o;
		public AnyOrGlobalContext oo;
		public AnyOrGlobalContext p1;
		public AnyAndGlobalContext q1;
		public AnyAndGlobalContext oa;
		public AnyAndGlobalContext p2;
		public AnyOrGlobalContext q2;
		public TreeMatchContext tm;
		public LogIfContext logIf() {
			return getRuleContext(LogIfContext.class,0);
		}
		public List<AnyOrGlobalContext> anyOrGlobal() {
			return getRuleContexts(AnyOrGlobalContext.class);
		}
		public AnyOrGlobalContext anyOrGlobal(int i) {
			return getRuleContext(AnyOrGlobalContext.class,i);
		}
		public List<AnyAndGlobalContext> anyAndGlobal() {
			return getRuleContexts(AnyAndGlobalContext.class);
		}
		public AnyAndGlobalContext anyAndGlobal(int i) {
			return getRuleContext(AnyAndGlobalContext.class,i);
		}
		public TerminalNode EOF() { return getToken(Match4Parser.EOF, 0); }
		public TerminalNode TOKEN_A2() { return getToken(Match4Parser.TOKEN_A2, 0); }
		public TreeMatchContext treeMatch() {
			return getRuleContext(TreeMatchContext.class,0);
		}
		public QueryContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_query; }
	}

	public final QueryContext query() throws RecognitionException {
		QueryContext _localctx = new QueryContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_query);
		int _la;
		try {
			setState(92);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__0:
			case T__1:
			case TOKEN_NOT:
			case TOKEN_OPTOR:
			case TOKEN_OPTAND:
			case TOKEN_REC_OPTOR:
			case TOKEN_REC_OPTAND:
			case OR_REC:
			case AND_REC:
			case TOKEN_DOUBLEDOT:
			case TOKEN_STAR:
			case TOKEN_SLASH:
			case TOKEN_PLUS:
			case TOKEN_Q:
			case TOKEN_ZS:
			case TOKEN_BS:
			case REXP:
			case NAME:
				enterOuterAlt(_localctx, 1);
				{
				setState(84);
				_errHandler.sync(this);
				switch (_input.LA(1)) {
				case TOKEN_NOT:
				case TOKEN_OPTOR:
				case TOKEN_OPTAND:
				case OR_REC:
				case AND_REC:
				case TOKEN_DOUBLEDOT:
				case TOKEN_STAR:
				case TOKEN_SLASH:
				case TOKEN_PLUS:
				case TOKEN_Q:
				case TOKEN_ZS:
				case TOKEN_BS:
				case REXP:
				case NAME:
					{
					{
					setState(54);
					((QueryContext)_localctx).o = logIf();
					 ((QueryContext)_localctx).node =  ((QueryContext)_localctx).o.node; 
					}
					}
					break;
				case T__0:
				case TOKEN_REC_OPTOR:
					{
					{
					setState(57);
					((QueryContext)_localctx).oo = anyOrGlobal();
					 ((QueryContext)_localctx).node =  new AnyOr(((QueryContext)_localctx).oo.p); 
					setState(67);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while ((((_la) & ~0x3f) == 0 && ((1L << _la) & ((1L << T__0) | (1L << T__1) | (1L << TOKEN_REC_OPTOR) | (1L << TOKEN_REC_OPTAND))) != 0)) {
						{
						setState(65);
						_errHandler.sync(this);
						switch (_input.LA(1)) {
						case T__0:
						case TOKEN_REC_OPTOR:
							{
							{
							setState(59);
							((QueryContext)_localctx).p1 = anyOrGlobal();
							 ((AnyOr)_localctx.node).add(((QueryContext)_localctx).p1.p); 
							}
							}
							break;
						case T__1:
						case TOKEN_REC_OPTAND:
							{
							{
							setState(62);
							((QueryContext)_localctx).q1 = anyAndGlobal();
							 ((AnyOr)_localctx.node).addWithPath(((QueryContext)_localctx).q1.p); 
							}
							}
							break;
						default:
							throw new NoViableAltException(this);
						}
						}
						setState(69);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
					}
					break;
				case T__1:
				case TOKEN_REC_OPTAND:
					{
					{
					setState(70);
					((QueryContext)_localctx).oa = anyAndGlobal();
					 ((QueryContext)_localctx).node =  new AnyAnd(((QueryContext)_localctx).oa.p); 
					}
					setState(81);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while ((((_la) & ~0x3f) == 0 && ((1L << _la) & ((1L << T__0) | (1L << T__1) | (1L << TOKEN_REC_OPTOR) | (1L << TOKEN_REC_OPTAND))) != 0)) {
						{
						setState(79);
						_errHandler.sync(this);
						switch (_input.LA(1)) {
						case T__1:
						case TOKEN_REC_OPTAND:
							{
							{
							setState(73);
							((QueryContext)_localctx).p2 = anyAndGlobal();
							 ((AnyAnd)_localctx.node).add(((QueryContext)_localctx).p2.p); 
							}
							}
							break;
						case T__0:
						case TOKEN_REC_OPTOR:
							{
							{
							setState(76);
							((QueryContext)_localctx).q2 = anyOrGlobal();
							 ((AnyAnd)_localctx.node).addWithPath(((QueryContext)_localctx).q2.p); 
							}
							}
							break;
						default:
							throw new NoViableAltException(this);
						}
						}
						setState(83);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				}
				break;
			case TOKEN_A2:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(86);
				match(TOKEN_A2);
				setState(87);
				((QueryContext)_localctx).tm = treeMatch();
				 ((QueryContext)_localctx).node =  ((QueryContext)_localctx).tm.node; 
				}
				setState(90);
				match(EOF);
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

	public static class TreeMatchContext extends ParserRuleContext {
		public MtNode node;
		public TreeMatchContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_treeMatch; }
	}

	public final TreeMatchContext treeMatch() throws RecognitionException {
		TreeMatchContext _localctx = new TreeMatchContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_treeMatch);
		try {
			enterOuterAlt(_localctx, 1);
			{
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

	public static class LogIfContext extends ParserRuleContext {
		public MtNode node;
		public LogIfIfContext n;
		public LogIfIfContext t;
		public List<LogIfIfContext> logIfIf() {
			return getRuleContexts(LogIfIfContext.class);
		}
		public LogIfIfContext logIfIf(int i) {
			return getRuleContext(LogIfIfContext.class,i);
		}
		public TerminalNode TOKEN_IF() { return getToken(Match4Parser.TOKEN_IF, 0); }
		public LogIfContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_logIf; }
	}

	public final LogIfContext logIf() throws RecognitionException {
		LogIfContext _localctx = new LogIfContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_logIf);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(96);
			((LogIfContext)_localctx).n = logIfIf();
			 ((LogIfContext)_localctx).node =  ((LogIfContext)_localctx).n.node; 
			{
			setState(102);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_IF) {
				{
				setState(98);
				match(TOKEN_IF);
				setState(99);
				((LogIfContext)_localctx).t = logIfIf();
				 ((LogIfContext)_localctx).node =  new MtIf(_localctx.node, ((LogIfContext)_localctx).t.node); 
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

	public static class LogIfIfContext extends ParserRuleContext {
		public MtNode node;
		public OnlOrContext n;
		public OnlOrContext t;
		public List<OnlOrContext> onlOr() {
			return getRuleContexts(OnlOrContext.class);
		}
		public OnlOrContext onlOr(int i) {
			return getRuleContext(OnlOrContext.class,i);
		}
		public TerminalNode TOKEN_IFIF() { return getToken(Match4Parser.TOKEN_IFIF, 0); }
		public LogIfIfContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_logIfIf; }
	}

	public final LogIfIfContext logIfIf() throws RecognitionException {
		LogIfIfContext _localctx = new LogIfIfContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_logIfIf);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(104);
			((LogIfIfContext)_localctx).n = onlOr();
			 ((LogIfIfContext)_localctx).node =  ((LogIfIfContext)_localctx).n.node; 
			{
			setState(110);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_IFIF) {
				{
				setState(106);
				match(TOKEN_IFIF);
				setState(107);
				((LogIfIfContext)_localctx).t = onlOr();
				 ((LogIfIfContext)_localctx).node =  new MtIfIf(_localctx.node, ((LogIfIfContext)_localctx).t.node); 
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

	public static class OnlOrContext extends ParserRuleContext {
		public MtNode node;
		public OnlAndContext a;
		public OnlAndContext n;
		public List<OnlAndContext> onlAnd() {
			return getRuleContexts(OnlAndContext.class);
		}
		public OnlAndContext onlAnd(int i) {
			return getRuleContext(OnlAndContext.class,i);
		}
		public List<TerminalNode> TOKEN_OR_OR() { return getTokens(Match4Parser.TOKEN_OR_OR); }
		public TerminalNode TOKEN_OR_OR(int i) {
			return getToken(Match4Parser.TOKEN_OR_OR, i);
		}
		public OnlOrContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_onlOr; }
	}

	public final OnlOrContext onlOr() throws RecognitionException {
		OnlOrContext _localctx = new OnlOrContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_onlOr);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(112);
			((OnlOrContext)_localctx).a = onlAnd();
			 ((OnlOrContext)_localctx).node =  ((OnlOrContext)_localctx).a.node; 
			setState(120);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OR_OR) {
				{
				{
				setState(114);
				match(TOKEN_OR_OR);
				setState(115);
				((OnlOrContext)_localctx).n = onlAnd();
				 
				                 if(!(_localctx.node instanceof OnlOr)){
				                    ((OnlOrContext)_localctx).node =  new OnlOr(_localctx.node);
				                 }
				                 ((OnlOr)_localctx.node).add(((OnlOrContext)_localctx).n.node);
				               
				}
				}
				setState(122);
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

	public static class OnlAndContext extends ParserRuleContext {
		public MtNode node;
		public AnyOrContext a;
		public AnyOrContext n;
		public List<AnyOrContext> anyOr() {
			return getRuleContexts(AnyOrContext.class);
		}
		public AnyOrContext anyOr(int i) {
			return getRuleContext(AnyOrContext.class,i);
		}
		public List<TerminalNode> TOKEN_AND_AND() { return getTokens(Match4Parser.TOKEN_AND_AND); }
		public TerminalNode TOKEN_AND_AND(int i) {
			return getToken(Match4Parser.TOKEN_AND_AND, i);
		}
		public OnlAndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_onlAnd; }
	}

	public final OnlAndContext onlAnd() throws RecognitionException {
		OnlAndContext _localctx = new OnlAndContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_onlAnd);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(123);
			((OnlAndContext)_localctx).a = anyOr();
			 ((OnlAndContext)_localctx).node =  ((OnlAndContext)_localctx).a.node; 
			setState(131);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_AND_AND) {
				{
				{
				setState(125);
				match(TOKEN_AND_AND);
				setState(126);
				((OnlAndContext)_localctx).n = anyOr();
				 
				                 if(!(_localctx.node instanceof OnlAnd)){
				                    ((OnlAndContext)_localctx).node =  new OnlAnd(_localctx.node);
				                 }
				                 ((OnlAnd)_localctx.node).add(((OnlAndContext)_localctx).n.node);
				               
				}
				}
				setState(133);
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

	public static class AnyOrGlobalContext extends ParserRuleContext {
		public GlobalParam p;
		public OrContext n;
		public CardContext s;
		public CardContext e;
		public TerminalNode TOKEN_OPTEND() { return getToken(Match4Parser.TOKEN_OPTEND, 0); }
		public List<TerminalNode> TOKEN_OOR() { return getTokens(Match4Parser.TOKEN_OOR); }
		public TerminalNode TOKEN_OOR(int i) {
			return getToken(Match4Parser.TOKEN_OOR, i);
		}
		public TerminalNode TOKEN_REC_OPTOR() { return getToken(Match4Parser.TOKEN_REC_OPTOR, 0); }
		public List<OrContext> or() {
			return getRuleContexts(OrContext.class);
		}
		public OrContext or(int i) {
			return getRuleContext(OrContext.class,i);
		}
		public TerminalNode TOKEN_BS() { return getToken(Match4Parser.TOKEN_BS, 0); }
		public TerminalNode TOKEN_BE() { return getToken(Match4Parser.TOKEN_BE, 0); }
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public List<CardContext> card() {
			return getRuleContexts(CardContext.class);
		}
		public CardContext card(int i) {
			return getRuleContext(CardContext.class,i);
		}
		public TerminalNode TOKEN_M() { return getToken(Match4Parser.TOKEN_M, 0); }
		public AnyOrGlobalContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_anyOrGlobal; }
	}

	public final AnyOrGlobalContext anyOrGlobal() throws RecognitionException {
		AnyOrGlobalContext _localctx = new AnyOrGlobalContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_anyOrGlobal);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((AnyOrGlobalContext)_localctx).p =  new GlobalParam(); 
			setState(143);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_REC_OPTOR:
				{
				{
				setState(135);
				match(TOKEN_REC_OPTOR);
				{
				setState(136);
				((AnyOrGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyOrGlobalContext)_localctx).n.node); 
				}
				}
				}
				break;
			case T__0:
				{
				{
				setState(139);
				match(T__0);
				{
				setState(140);
				((AnyOrGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyOrGlobalContext)_localctx).n.node); _localctx.p.flat(); 
				}
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			setState(151);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OOR) {
				{
				{
				setState(145);
				match(TOKEN_OOR);
				setState(146);
				((AnyOrGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyOrGlobalContext)_localctx).n.node); 
				}
				}
				setState(153);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(154);
			match(TOKEN_OPTEND);
			setState(168);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_BS:
				{
				{
				setState(155);
				match(TOKEN_BS);
				setState(156);
				((AnyOrGlobalContext)_localctx).s = card();
				 _localctx.p.min(((AnyOrGlobalContext)_localctx).s.num).max(((AnyOrGlobalContext)_localctx).s.num); 
				setState(162);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_M) {
					{
					setState(158);
					match(TOKEN_M);
					setState(159);
					((AnyOrGlobalContext)_localctx).e = card();
					 _localctx.p.max(((AnyOrGlobalContext)_localctx).e.num); 
					}
				}

				setState(164);
				match(TOKEN_BE);
				}
				}
				break;
			case TOKEN_PLUS:
				{
				{
				setState(166);
				match(TOKEN_PLUS);
				 _localctx.p.min(1); 
				}
				}
				break;
			case EOF:
			case T__0:
			case T__1:
			case TOKEN_IF:
			case TOKEN_IFIF:
			case TOKEN_REC_OPTOR:
			case TOKEN_REC_OPTAND:
			case TOKEN_C:
			case TOKEN_OR_OR:
			case TOKEN_AND_AND:
			case TOKEN_ZE:
				break;
			default:
				break;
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

	public static class AnyAndGlobalContext extends ParserRuleContext {
		public GlobalParam p;
		public OrContext n;
		public CardContext s;
		public CardContext e;
		public TerminalNode TOKEN_OPTEND() { return getToken(Match4Parser.TOKEN_OPTEND, 0); }
		public List<TerminalNode> TOKEN_OAND() { return getTokens(Match4Parser.TOKEN_OAND); }
		public TerminalNode TOKEN_OAND(int i) {
			return getToken(Match4Parser.TOKEN_OAND, i);
		}
		public TerminalNode TOKEN_REC_OPTAND() { return getToken(Match4Parser.TOKEN_REC_OPTAND, 0); }
		public List<OrContext> or() {
			return getRuleContexts(OrContext.class);
		}
		public OrContext or(int i) {
			return getRuleContext(OrContext.class,i);
		}
		public TerminalNode TOKEN_BS() { return getToken(Match4Parser.TOKEN_BS, 0); }
		public TerminalNode TOKEN_BE() { return getToken(Match4Parser.TOKEN_BE, 0); }
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public List<CardContext> card() {
			return getRuleContexts(CardContext.class);
		}
		public CardContext card(int i) {
			return getRuleContext(CardContext.class,i);
		}
		public TerminalNode TOKEN_M() { return getToken(Match4Parser.TOKEN_M, 0); }
		public AnyAndGlobalContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_anyAndGlobal; }
	}

	public final AnyAndGlobalContext anyAndGlobal() throws RecognitionException {
		AnyAndGlobalContext _localctx = new AnyAndGlobalContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_anyAndGlobal);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((AnyAndGlobalContext)_localctx).p =  new GlobalParam(); 
			setState(179);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_REC_OPTAND:
				{
				{
				setState(171);
				match(TOKEN_REC_OPTAND);
				{
				setState(172);
				((AnyAndGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyAndGlobalContext)_localctx).n.node); 
				}
				}
				}
				break;
			case T__1:
				{
				{
				setState(175);
				match(T__1);
				{
				setState(176);
				((AnyAndGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyAndGlobalContext)_localctx).n.node); _localctx.p.flat(); 
				}
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			setState(187);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OAND) {
				{
				{
				setState(181);
				match(TOKEN_OAND);
				setState(182);
				((AnyAndGlobalContext)_localctx).n = or();
				 _localctx.p.add(((AnyAndGlobalContext)_localctx).n.node); 
				}
				}
				setState(189);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(190);
			match(TOKEN_OPTEND);
			setState(204);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_BS:
				{
				{
				setState(191);
				match(TOKEN_BS);
				setState(192);
				((AnyAndGlobalContext)_localctx).s = card();
				 _localctx.p.min(((AnyAndGlobalContext)_localctx).s.num).max(((AnyAndGlobalContext)_localctx).s.num); 
				setState(198);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_M) {
					{
					setState(194);
					match(TOKEN_M);
					setState(195);
					((AnyAndGlobalContext)_localctx).e = card();
					 _localctx.p.max(((AnyAndGlobalContext)_localctx).e.num); 
					}
				}

				setState(200);
				match(TOKEN_BE);
				}
				}
				break;
			case TOKEN_PLUS:
				{
				{
				setState(202);
				match(TOKEN_PLUS);
				 _localctx.p.min(1); 
				}
				}
				break;
			case EOF:
			case T__0:
			case T__1:
			case TOKEN_IF:
			case TOKEN_IFIF:
			case TOKEN_REC_OPTOR:
			case TOKEN_REC_OPTAND:
			case TOKEN_C:
			case TOKEN_OR_OR:
			case TOKEN_AND_AND:
			case TOKEN_ZE:
				break;
			default:
				break;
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

	public static class AnyOrContext extends ParserRuleContext {
		public MtNode node;
		public AnyAndContext a;
		public AnyOrGlobalContext p;
		public AnyAndGlobalContext q;
		public TerminalNode OR_REC() { return getToken(Match4Parser.OR_REC, 0); }
		public AnyAndContext anyAnd() {
			return getRuleContext(AnyAndContext.class,0);
		}
		public List<AnyOrGlobalContext> anyOrGlobal() {
			return getRuleContexts(AnyOrGlobalContext.class);
		}
		public AnyOrGlobalContext anyOrGlobal(int i) {
			return getRuleContext(AnyOrGlobalContext.class,i);
		}
		public List<AnyAndGlobalContext> anyAndGlobal() {
			return getRuleContexts(AnyAndGlobalContext.class);
		}
		public AnyAndGlobalContext anyAndGlobal(int i) {
			return getRuleContext(AnyAndGlobalContext.class,i);
		}
		public AnyOrContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_anyOr; }
	}

	public final AnyOrContext anyOr() throws RecognitionException {
		AnyOrContext _localctx = new AnyOrContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_anyOr);
		int _la;
		try {
			setState(223);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case OR_REC:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(206);
				match(OR_REC);
				setState(207);
				((AnyOrContext)_localctx).a = anyAnd();
				 ((AnyOrContext)_localctx).node =  new AnyOr( ((AnyOrContext)_localctx).a.node ); 
				setState(217);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & ((1L << T__0) | (1L << T__1) | (1L << TOKEN_REC_OPTOR) | (1L << TOKEN_REC_OPTAND))) != 0)) {
					{
					setState(215);
					_errHandler.sync(this);
					switch (_input.LA(1)) {
					case T__0:
					case TOKEN_REC_OPTOR:
						{
						{
						setState(209);
						((AnyOrContext)_localctx).p = anyOrGlobal();
						 ((AnyOr)_localctx.node).add(((AnyOrContext)_localctx).p.p); 
						}
						}
						break;
					case T__1:
					case TOKEN_REC_OPTAND:
						{
						{
						setState(212);
						((AnyOrContext)_localctx).q = anyAndGlobal();
						 ((AnyOr)_localctx.node).addWithPath(((AnyOrContext)_localctx).q.p); 
						}
						}
						break;
					default:
						throw new NoViableAltException(this);
					}
					}
					setState(219);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				break;
			case TOKEN_NOT:
			case TOKEN_OPTOR:
			case TOKEN_OPTAND:
			case AND_REC:
			case TOKEN_DOUBLEDOT:
			case TOKEN_STAR:
			case TOKEN_SLASH:
			case TOKEN_PLUS:
			case TOKEN_Q:
			case TOKEN_ZS:
			case TOKEN_BS:
			case REXP:
			case NAME:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(220);
				((AnyOrContext)_localctx).a = anyAnd();
				 ((AnyOrContext)_localctx).node =  ((AnyOrContext)_localctx).a.node; 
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

	public static class AnyAndContext extends ParserRuleContext {
		public MtNode node;
		public IndOrContext a;
		public AnyAndGlobalContext p;
		public AnyOrGlobalContext q;
		public TerminalNode AND_REC() { return getToken(Match4Parser.AND_REC, 0); }
		public IndOrContext indOr() {
			return getRuleContext(IndOrContext.class,0);
		}
		public List<AnyAndGlobalContext> anyAndGlobal() {
			return getRuleContexts(AnyAndGlobalContext.class);
		}
		public AnyAndGlobalContext anyAndGlobal(int i) {
			return getRuleContext(AnyAndGlobalContext.class,i);
		}
		public List<AnyOrGlobalContext> anyOrGlobal() {
			return getRuleContexts(AnyOrGlobalContext.class);
		}
		public AnyOrGlobalContext anyOrGlobal(int i) {
			return getRuleContext(AnyOrGlobalContext.class,i);
		}
		public AnyAndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_anyAnd; }
	}

	public final AnyAndContext anyAnd() throws RecognitionException {
		AnyAndContext _localctx = new AnyAndContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_anyAnd);
		try {
			int _alt;
			setState(242);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case AND_REC:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(225);
				match(AND_REC);
				setState(226);
				((AnyAndContext)_localctx).a = indOr();
				 ((AnyAndContext)_localctx).node =  new AnyAnd( ((AnyAndContext)_localctx).a.node ); 
				setState(236);
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,22,_ctx);
				while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER ) {
					if ( _alt==1 ) {
						{
						setState(234);
						_errHandler.sync(this);
						switch (_input.LA(1)) {
						case T__1:
						case TOKEN_REC_OPTAND:
							{
							{
							setState(228);
							((AnyAndContext)_localctx).p = anyAndGlobal();
							 ((AnyAnd)_localctx.node).add(((AnyAndContext)_localctx).p.p); 
							}
							}
							break;
						case T__0:
						case TOKEN_REC_OPTOR:
							{
							{
							setState(231);
							((AnyAndContext)_localctx).q = anyOrGlobal();
							 ((AnyAnd)_localctx.node).addWithPath(((AnyAndContext)_localctx).q.p); 
							}
							}
							break;
						default:
							throw new NoViableAltException(this);
						}
						} 
					}
					setState(238);
					_errHandler.sync(this);
					_alt = getInterpreter().adaptivePredict(_input,22,_ctx);
				}
				}
				}
				break;
			case TOKEN_NOT:
			case TOKEN_OPTOR:
			case TOKEN_OPTAND:
			case TOKEN_DOUBLEDOT:
			case TOKEN_STAR:
			case TOKEN_SLASH:
			case TOKEN_PLUS:
			case TOKEN_Q:
			case TOKEN_ZS:
			case TOKEN_BS:
			case REXP:
			case NAME:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(239);
				((AnyAndContext)_localctx).a = indOr();
				 ((AnyAndContext)_localctx).node =  ((AnyAndContext)_localctx).a.node; 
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

	public static class IndOrContext extends ParserRuleContext {
		public MtNode node;
		public IndAndContext a;
		public IndAndContext n;
		public CardContext c;
		public List<IndAndContext> indAnd() {
			return getRuleContexts(IndAndContext.class);
		}
		public IndAndContext indAnd(int i) {
			return getRuleContext(IndAndContext.class,i);
		}
		public List<TerminalNode> TOKEN_OOR() { return getTokens(Match4Parser.TOKEN_OOR); }
		public TerminalNode TOKEN_OOR(int i) {
			return getToken(Match4Parser.TOKEN_OOR, i);
		}
		public TerminalNode TOKEN_Q() { return getToken(Match4Parser.TOKEN_Q, 0); }
		public TerminalNode TOKEN_BS() { return getToken(Match4Parser.TOKEN_BS, 0); }
		public TerminalNode TOKEN_BE() { return getToken(Match4Parser.TOKEN_BE, 0); }
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public List<CardContext> card() {
			return getRuleContexts(CardContext.class);
		}
		public CardContext card(int i) {
			return getRuleContext(CardContext.class,i);
		}
		public TerminalNode TOKEN_M() { return getToken(Match4Parser.TOKEN_M, 0); }
		public IndOrContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_indOr; }
	}

	public final IndOrContext indOr() throws RecognitionException {
		IndOrContext _localctx = new IndOrContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_indOr);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(244);
			((IndOrContext)_localctx).a = indAnd();
			 ((IndOrContext)_localctx).node =  ((IndOrContext)_localctx).a.node; 
			setState(252);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OOR) {
				{
				{
				setState(246);
				match(TOKEN_OOR);
				setState(247);
				((IndOrContext)_localctx).n = indAnd();
				 
				                 if(!(_localctx.node instanceof IndexOr)){
				                    ((IndOrContext)_localctx).node =  new IndexOr(_localctx.node);
				                 }
				                 ((IndexOr)_localctx.node).add(((IndOrContext)_localctx).n.node);
				               
				}
				}
				setState(254);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(271);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_Q) {
				{
				setState(255);
				match(TOKEN_Q);
				setState(269);
				_errHandler.sync(this);
				switch (_input.LA(1)) {
				case TOKEN_BS:
					{
					{
					setState(256);
					match(TOKEN_BS);
					setState(257);
					((IndOrContext)_localctx).c = card();
					 
					                  if(!(_localctx.node instanceof IndexOr)){
					                     ((IndOrContext)_localctx).node =  new IndexOr(_localctx.node);
					                  }         
					                  ((IndexOr)_localctx.node).setMin(((IndOrContext)_localctx).c.num); 
					                  ((IndexOr)_localctx.node).setMax(((IndOrContext)_localctx).c.num); 
					                
					setState(263);
					_errHandler.sync(this);
					_la = _input.LA(1);
					if (_la==TOKEN_M) {
						{
						setState(259);
						match(TOKEN_M);
						setState(260);
						((IndOrContext)_localctx).c = card();
						 ((IndexOr)_localctx.node).setMax(((IndOrContext)_localctx).c.num); 
						}
					}

					setState(265);
					match(TOKEN_BE);
					}
					}
					break;
				case TOKEN_PLUS:
					{
					{
					setState(267);
					match(TOKEN_PLUS);

					                    if(!(_localctx.node instanceof IndexOr)){
					                       ((IndOrContext)_localctx).node =  new IndexOr(_localctx.node);
					                    }         
					                    ((IndexOr)_localctx.node).setMin(1);    
					                    ((IndexOr)_localctx.node).setMax(1);    
					                 
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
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

	public static class IndAndContext extends ParserRuleContext {
		public MtNode node;
		public OrOptContext e;
		public OrOptContext n;
		public CardContext c;
		public List<OrOptContext> orOpt() {
			return getRuleContexts(OrOptContext.class);
		}
		public OrOptContext orOpt(int i) {
			return getRuleContext(OrOptContext.class,i);
		}
		public List<TerminalNode> TOKEN_OAND() { return getTokens(Match4Parser.TOKEN_OAND); }
		public TerminalNode TOKEN_OAND(int i) {
			return getToken(Match4Parser.TOKEN_OAND, i);
		}
		public TerminalNode TOKEN_Q() { return getToken(Match4Parser.TOKEN_Q, 0); }
		public TerminalNode TOKEN_BS() { return getToken(Match4Parser.TOKEN_BS, 0); }
		public TerminalNode TOKEN_BE() { return getToken(Match4Parser.TOKEN_BE, 0); }
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public List<CardContext> card() {
			return getRuleContexts(CardContext.class);
		}
		public CardContext card(int i) {
			return getRuleContext(CardContext.class,i);
		}
		public TerminalNode TOKEN_M() { return getToken(Match4Parser.TOKEN_M, 0); }
		public IndAndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_indAnd; }
	}

	public final IndAndContext indAnd() throws RecognitionException {
		IndAndContext _localctx = new IndAndContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_indAnd);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(273);
			((IndAndContext)_localctx).e = orOpt();
			 ((IndAndContext)_localctx).node =  ((IndAndContext)_localctx).e.node; 
			setState(281);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OAND) {
				{
				{
				setState(275);
				match(TOKEN_OAND);
				setState(276);
				((IndAndContext)_localctx).n = orOpt();

				                 if(!(_localctx.node instanceof IndexAnd)){
				                    ((IndAndContext)_localctx).node =  new IndexAnd(_localctx.node);
				                 }
				                 ((IndexAnd)_localctx.node).add(((IndAndContext)_localctx).n.node);
				                
				}
				}
				setState(283);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(300);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,31,_ctx) ) {
			case 1:
				{
				setState(284);
				match(TOKEN_Q);
				setState(298);
				_errHandler.sync(this);
				switch (_input.LA(1)) {
				case TOKEN_BS:
					{
					{
					setState(285);
					match(TOKEN_BS);
					setState(286);
					((IndAndContext)_localctx).c = card();
					 
					                  if(!(_localctx.node instanceof IndexAnd)){
					                     ((IndAndContext)_localctx).node =  new IndexAnd(_localctx.node);
					                  }         
					                  ((IndexAnd)_localctx.node).setMin(((IndAndContext)_localctx).c.num); 
					                  ((IndexAnd)_localctx.node).setMax(((IndAndContext)_localctx).c.num); 
					                
					setState(292);
					_errHandler.sync(this);
					_la = _input.LA(1);
					if (_la==TOKEN_M) {
						{
						setState(288);
						match(TOKEN_M);
						setState(289);
						((IndAndContext)_localctx).c = card();
						 ((IndexAnd)_localctx.node).setMax(((IndAndContext)_localctx).c.num); 
						}
					}

					setState(294);
					match(TOKEN_BE);
					}
					}
					break;
				case TOKEN_PLUS:
					{
					{
					setState(296);
					match(TOKEN_PLUS);

					                    if(!(_localctx.node instanceof IndexAnd)){
					                       ((IndAndContext)_localctx).node =  new IndexAnd(_localctx.node);
					                    }         
					                    ((IndexAnd)_localctx.node).setMin(1);    
					                    ((IndexAnd)_localctx.node).setMax(1);    
					                 
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				}
				break;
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

	public static class OrOptContext extends ParserRuleContext {
		public MtNode node;
		public AndOptContext a;
		public OrOptInContext o;
		public OrOptInContext n;
		public AndOptContext andOpt() {
			return getRuleContext(AndOptContext.class,0);
		}
		public List<OrOptInContext> orOptIn() {
			return getRuleContexts(OrOptInContext.class);
		}
		public OrOptInContext orOptIn(int i) {
			return getRuleContext(OrOptInContext.class,i);
		}
		public OrOptContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_orOpt; }
	}

	public final OrOptContext orOpt() throws RecognitionException {
		OrOptContext _localctx = new OrOptContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_orOpt);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(329);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,35,_ctx) ) {
			case 1:
				{
				{
				{
				setState(302);
				((OrOptContext)_localctx).a = andOpt();
				 ((OrOptContext)_localctx).node =  ((OrOptContext)_localctx).a.node; 
				}
				setState(316);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_OPTOR) {
					{
					{
					setState(305);
					((OrOptContext)_localctx).o = orOptIn(_localctx.node);
					 ((OrOptContext)_localctx).node =  ((OrOptContext)_localctx).o.node; 
					}
					{
					setState(313);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while (_la==TOKEN_OPTOR) {
						{
						{
						setState(308);
						((OrOptContext)_localctx).n = orOptIn(null);
						 
						         if(_localctx.node instanceof Chioice){
						            ((Chioice)_localctx.node).add(((OrOptContext)_localctx).n.node);
						         }else if(_localctx.node instanceof OptOr){
						            ((OrOptContext)_localctx).node =  new Chioice((OptOr)_localctx.node);
						            ((Chioice)_localctx.node).add(((OrOptContext)_localctx).n.node);
						         }else{
						            ((OrOptContext)_localctx).node =  new OptOr(_localctx.node);
						            ((OptOr)_localctx.node).add(((OrOptContext)_localctx).n.node);
						         }
						       
						}
						}
						setState(315);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
					}
				}

				}
				}
				break;
			case 2:
				{
				{
				{
				setState(318);
				((OrOptContext)_localctx).o = orOptIn(null);
				 ((OrOptContext)_localctx).node =  ((OrOptContext)_localctx).o.node; 
				}
				{
				setState(326);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==TOKEN_OPTOR) {
					{
					{
					setState(321);
					((OrOptContext)_localctx).n = orOptIn(null);
					 
					         if(_localctx.node instanceof Chioice){
					            ((Chioice)_localctx.node).add(((OrOptContext)_localctx).n.node);
					         }else if(_localctx.node instanceof OptOr){
					            ((OrOptContext)_localctx).node =  new Chioice((OptOr)_localctx.node);
					            ((Chioice)_localctx.node).add(((OrOptContext)_localctx).n.node);
					         }else{
					            ((OrOptContext)_localctx).node =  new OptOr(_localctx.node);
					            ((OptOr)_localctx.node).add(((OrOptContext)_localctx).n.node);
					         }
					       
					}
					}
					setState(328);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				}
				break;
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

	public static class OrOptInContext extends ParserRuleContext {
		public MtNode inn;
		public OptOr node;
		public OrContext n;
		public TerminalNode TOKEN_OPTOR() { return getToken(Match4Parser.TOKEN_OPTOR, 0); }
		public TerminalNode TOKEN_OPTEND() { return getToken(Match4Parser.TOKEN_OPTEND, 0); }
		public List<OrContext> or() {
			return getRuleContexts(OrContext.class);
		}
		public OrContext or(int i) {
			return getRuleContext(OrContext.class,i);
		}
		public List<TerminalNode> TOKEN_OOR() { return getTokens(Match4Parser.TOKEN_OOR); }
		public TerminalNode TOKEN_OOR(int i) {
			return getToken(Match4Parser.TOKEN_OOR, i);
		}
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public OrOptInContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public OrOptInContext(ParserRuleContext parent, int invokingState, MtNode inn) {
			super(parent, invokingState);
			this.inn = inn;
		}
		@Override public int getRuleIndex() { return RULE_orOptIn; }
	}

	public final OrOptInContext orOptIn(MtNode inn) throws RecognitionException {
		OrOptInContext _localctx = new OrOptInContext(_ctx, getState(), inn);
		enterRule(_localctx, 26, RULE_orOptIn);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((OrOptInContext)_localctx).node =  new OptOr(_localctx.inn); 
			setState(332);
			match(TOKEN_OPTOR);
			{
			setState(333);
			((OrOptInContext)_localctx).n = or();
			 
			             _localctx.node.add(((OrOptInContext)_localctx).n.node);
			           
			}
			setState(342);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OOR) {
				{
				{
				setState(336);
				match(TOKEN_OOR);
				setState(337);
				((OrOptInContext)_localctx).n = or();
				 
				             _localctx.node.add(((OrOptInContext)_localctx).n.node);
				           
				}
				}
				setState(344);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(345);
			match(TOKEN_OPTEND);
			{
			setState(348);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_PLUS) {
				{
				setState(346);
				match(TOKEN_PLUS);
				 _localctx.node.requiredOne(); 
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

	public static class AndOptContext extends ParserRuleContext {
		public MtNode node;
		public OrContext e;
		public AndOptInContext o;
		public AndOptInContext n;
		public OrContext or() {
			return getRuleContext(OrContext.class,0);
		}
		public List<AndOptInContext> andOptIn() {
			return getRuleContexts(AndOptInContext.class);
		}
		public AndOptInContext andOptIn(int i) {
			return getRuleContext(AndOptInContext.class,i);
		}
		public AndOptContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_andOpt; }
	}

	public final AndOptContext andOpt() throws RecognitionException {
		AndOptContext _localctx = new AndOptContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_andOpt);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(376);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,41,_ctx) ) {
			case 1:
				{
				{
				{
				setState(350);
				((AndOptContext)_localctx).e = or();
				 ((AndOptContext)_localctx).node =  ((AndOptContext)_localctx).e.node; 
				}
				setState(363);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_OPTAND) {
					{
					setState(353);
					((AndOptContext)_localctx).o = andOptIn(_localctx.node);
					 ((AndOptContext)_localctx).node =  ((AndOptContext)_localctx).o.node; 
					{
					setState(360);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while (_la==TOKEN_OPTAND) {
						{
						{
						setState(355);
						((AndOptContext)_localctx).n = andOptIn(null);
						 
						         if(_localctx.node instanceof Chioice){
						            ((Chioice)_localctx.node).add(((AndOptContext)_localctx).n.node);
						         }else if(_localctx.node instanceof OptAnd){
						            ((AndOptContext)_localctx).node =  new Chioice((OptAnd)_localctx.node);
						            ((Chioice)_localctx.node).add(((AndOptContext)_localctx).n.node);
						         }else{
						            ((AndOptContext)_localctx).node =  new OptAnd(_localctx.node);
						            ((OptAnd)_localctx.node).add(((AndOptContext)_localctx).n.node);
						         }
						       
						}
						}
						setState(362);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
					}
				}

				}
				}
				break;
			case 2:
				{
				{
				{
				setState(365);
				((AndOptContext)_localctx).o = andOptIn(null);
				 ((AndOptContext)_localctx).node =  ((AndOptContext)_localctx).o.node; 
				}
				{
				setState(373);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==TOKEN_OPTAND) {
					{
					{
					setState(368);
					((AndOptContext)_localctx).n = andOptIn(null);
					 
					         if(_localctx.node instanceof Chioice){
					            ((Chioice)_localctx.node).add(((AndOptContext)_localctx).n.node);
					         }else if(_localctx.node instanceof OptAnd){
					            ((AndOptContext)_localctx).node =  new Chioice((OptAnd)_localctx.node);
					            ((Chioice)_localctx.node).add(((AndOptContext)_localctx).n.node);
					         }else{
					            ((AndOptContext)_localctx).node =  new OptAnd(_localctx.node);
					            ((OptAnd)_localctx.node).add(((AndOptContext)_localctx).n.node);
					         }
					       
					}
					}
					setState(375);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				}
				break;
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

	public static class AndOptInContext extends ParserRuleContext {
		public MtNode inn;
		public OptAnd node;
		public OrContext n;
		public TerminalNode TOKEN_OPTAND() { return getToken(Match4Parser.TOKEN_OPTAND, 0); }
		public TerminalNode TOKEN_OPTEND() { return getToken(Match4Parser.TOKEN_OPTEND, 0); }
		public List<OrContext> or() {
			return getRuleContexts(OrContext.class);
		}
		public OrContext or(int i) {
			return getRuleContext(OrContext.class,i);
		}
		public List<TerminalNode> TOKEN_OAND() { return getTokens(Match4Parser.TOKEN_OAND); }
		public TerminalNode TOKEN_OAND(int i) {
			return getToken(Match4Parser.TOKEN_OAND, i);
		}
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public AndOptInContext(ParserRuleContext parent, int invokingState) { super(parent, invokingState); }
		public AndOptInContext(ParserRuleContext parent, int invokingState, MtNode inn) {
			super(parent, invokingState);
			this.inn = inn;
		}
		@Override public int getRuleIndex() { return RULE_andOptIn; }
	}

	public final AndOptInContext andOptIn(MtNode inn) throws RecognitionException {
		AndOptInContext _localctx = new AndOptInContext(_ctx, getState(), inn);
		enterRule(_localctx, 30, RULE_andOptIn);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((AndOptInContext)_localctx).node =  new OptAnd(_localctx.inn); 
			setState(379);
			match(TOKEN_OPTAND);
			{
			setState(380);
			((AndOptInContext)_localctx).n = or();

			                 _localctx.node.add(((AndOptInContext)_localctx).n.node);
			                
			}
			setState(389);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OAND) {
				{
				{
				setState(383);
				match(TOKEN_OAND);
				setState(384);
				((AndOptInContext)_localctx).n = or();

				                 _localctx.node.add(((AndOptInContext)_localctx).n.node);
				                
				}
				}
				setState(391);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(392);
			match(TOKEN_OPTEND);
			{
			setState(395);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_PLUS) {
				{
				setState(393);
				match(TOKEN_PLUS);
				 _localctx.node.requiredOne(); 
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

	public static class OrContext extends ParserRuleContext {
		public MtNode node;
		public AndContext a;
		public AndContext n;
		public List<AndContext> and() {
			return getRuleContexts(AndContext.class);
		}
		public AndContext and(int i) {
			return getRuleContext(AndContext.class,i);
		}
		public List<TerminalNode> TOKEN_OR() { return getTokens(Match4Parser.TOKEN_OR); }
		public TerminalNode TOKEN_OR(int i) {
			return getToken(Match4Parser.TOKEN_OR, i);
		}
		public OrContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_or; }
	}

	public final OrContext or() throws RecognitionException {
		OrContext _localctx = new OrContext(_ctx, getState());
		enterRule(_localctx, 32, RULE_or);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(397);
			((OrContext)_localctx).a = and();
			 ((OrContext)_localctx).node =  ((OrContext)_localctx).a.node; 
			setState(405);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_OR) {
				{
				{
				setState(399);
				match(TOKEN_OR);
				setState(400);
				((OrContext)_localctx).n = and();
				 
				                 if(!(_localctx.node instanceof MtOr)){
				                    ((OrContext)_localctx).node =  new MtOr(_localctx.node);
				                 }
				                 ((MtOr)_localctx.node).add(((OrContext)_localctx).n.node);
				               
				}
				}
				setState(407);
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

	public static class AndContext extends ParserRuleContext {
		public MtNode node;
		public ElementContext e;
		public ElementContext n;
		public List<ElementContext> element() {
			return getRuleContexts(ElementContext.class);
		}
		public ElementContext element(int i) {
			return getRuleContext(ElementContext.class,i);
		}
		public List<TerminalNode> TOKEN_AND() { return getTokens(Match4Parser.TOKEN_AND); }
		public TerminalNode TOKEN_AND(int i) {
			return getToken(Match4Parser.TOKEN_AND, i);
		}
		public AndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_and; }
	}

	public final AndContext and() throws RecognitionException {
		AndContext _localctx = new AndContext(_ctx, getState());
		enterRule(_localctx, 34, RULE_and);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(408);
			((AndContext)_localctx).e = element();
			 ((AndContext)_localctx).node =  ((AndContext)_localctx).e.node; 
			setState(416);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_AND) {
				{
				{
				setState(410);
				match(TOKEN_AND);
				setState(411);
				((AndContext)_localctx).n = element();

				                 if(!(_localctx.node instanceof MtAnd)){
				                    ((AndContext)_localctx).node =  new MtAnd(_localctx.node);
				                 }
				                 ((MtAnd)_localctx.node).add(((AndContext)_localctx).n.node);
				                
				}
				}
				setState(418);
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

	public static class GroupContext extends ParserRuleContext {
		public MtNode node;
		public LogIfContext n;
		public TerminalNode TOKEN_ZS() { return getToken(Match4Parser.TOKEN_ZS, 0); }
		public TerminalNode TOKEN_ZE() { return getToken(Match4Parser.TOKEN_ZE, 0); }
		public LogIfContext logIf() {
			return getRuleContext(LogIfContext.class,0);
		}
		public GroupContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_group; }
	}

	public final GroupContext group() throws RecognitionException {
		GroupContext _localctx = new GroupContext(_ctx, getState());
		enterRule(_localctx, 36, RULE_group);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(419);
			match(TOKEN_ZS);
			setState(420);
			((GroupContext)_localctx).n = logIf();
			setState(421);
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

	public static class NotContext extends ParserRuleContext {
		public MtNode node;
		public ElementContext e;
		public TerminalNode TOKEN_NOT() { return getToken(Match4Parser.TOKEN_NOT, 0); }
		public ElementContext element() {
			return getRuleContext(ElementContext.class,0);
		}
		public NotContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_not; }
	}

	public final NotContext not() throws RecognitionException {
		NotContext _localctx = new NotContext(_ctx, getState());
		enterRule(_localctx, 38, RULE_not);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(424);
			match(TOKEN_NOT);
			setState(425);
			((NotContext)_localctx).e = element();
			 ((NotContext)_localctx).node =  new Not(((NotContext)_localctx).e.node); 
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

	public static class OnAllContext extends ParserRuleContext {
		public MtNode node;
		public ElementContext e;
		public TerminalNode TOKEN_SLASH() { return getToken(Match4Parser.TOKEN_SLASH, 0); }
		public ElementContext element() {
			return getRuleContext(ElementContext.class,0);
		}
		public OnAllContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_onAll; }
	}

	public final OnAllContext onAll() throws RecognitionException {
		OnAllContext _localctx = new OnAllContext(_ctx, getState());
		enterRule(_localctx, 40, RULE_onAll);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(428);
			match(TOKEN_SLASH);
			setState(429);
			((OnAllContext)_localctx).e = element();
			 ((OnAllContext)_localctx).node =  new OnAll(((OnAllContext)_localctx).e.node); 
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

	public static class ElementContext extends ParserRuleContext {
		public MtNode node;
		public GroupContext g;
		public MatchContext m;
		public AndOptInContext qa;
		public OrOptInContext qo;
		public ShortMatchContext s;
		public NotContext n;
		public OnAllContext oa;
		public Token nm;
		public GroupContext group() {
			return getRuleContext(GroupContext.class,0);
		}
		public MatchContext match() {
			return getRuleContext(MatchContext.class,0);
		}
		public AndOptInContext andOptIn() {
			return getRuleContext(AndOptInContext.class,0);
		}
		public OrOptInContext orOptIn() {
			return getRuleContext(OrOptInContext.class,0);
		}
		public TerminalNode TOKEN_PLUS() { return getToken(Match4Parser.TOKEN_PLUS, 0); }
		public ShortMatchContext shortMatch() {
			return getRuleContext(ShortMatchContext.class,0);
		}
		public NotContext not() {
			return getRuleContext(NotContext.class,0);
		}
		public OnAllContext onAll() {
			return getRuleContext(OnAllContext.class,0);
		}
		public TerminalNode TOKEN_STAR() { return getToken(Match4Parser.TOKEN_STAR, 0); }
		public TerminalNode NAME() { return getToken(Match4Parser.NAME, 0); }
		public ElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_element; }
	}

	public final ElementContext element() throws RecognitionException {
		ElementContext _localctx = new ElementContext(_ctx, getState());
		enterRule(_localctx, 42, RULE_element);
		int _la;
		try {
			setState(461);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,47,_ctx) ) {
			case 1:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(432);
				((ElementContext)_localctx).g = group();
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).g.node; 
				}
				}
				break;
			case 2:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(435);
				((ElementContext)_localctx).m = match();
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).m.node; 
				}
				}
				break;
			case 3:
				enterOuterAlt(_localctx, 3);
				{
				{
				setState(438);
				((ElementContext)_localctx).qa = andOptIn(null);
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).qa.node; 
				}
				}
				break;
			case 4:
				enterOuterAlt(_localctx, 4);
				{
				{
				setState(441);
				((ElementContext)_localctx).qo = orOptIn(null);
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).qo.node; 
				}
				}
				break;
			case 5:
				enterOuterAlt(_localctx, 5);
				{
				{
				setState(444);
				match(TOKEN_PLUS);
				 ((ElementContext)_localctx).node =  new Like(); 
				}
				}
				break;
			case 6:
				enterOuterAlt(_localctx, 6);
				{
				{
				setState(446);
				((ElementContext)_localctx).s = shortMatch();
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).s.node; 
				}
				}
				break;
			case 7:
				enterOuterAlt(_localctx, 7);
				{
				{
				setState(449);
				((ElementContext)_localctx).n = not();
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).n.node; 
				}
				}
				break;
			case 8:
				enterOuterAlt(_localctx, 8);
				{
				{
				setState(452);
				((ElementContext)_localctx).oa = onAll();
				 ((ElementContext)_localctx).node =  ((ElementContext)_localctx).oa.node; 
				}
				}
				break;
			case 9:
				enterOuterAlt(_localctx, 9);
				{
				{
				setState(455);
				match(TOKEN_STAR);
				{
				setState(458);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==NAME) {
					{
					setState(456);
					((ElementContext)_localctx).nm = match(NAME);
					 ((ElementContext)_localctx).node =  new MtResolver(((ElementContext)_localctx).nm.getText(), resolve); 
					}
				}

				}

				        		if(_localctx.node == null) ((ElementContext)_localctx).node =  new Any();        		 
				        	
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

	public static class CardContext extends ParserRuleContext {
		public Integer num;
		public Token n;
		public TerminalNode NUM() { return getToken(Match4Parser.NUM, 0); }
		public TerminalNode TOKEN_STAR() { return getToken(Match4Parser.TOKEN_STAR, 0); }
		public CardContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_card; }
	}

	public final CardContext card() throws RecognitionException {
		CardContext _localctx = new CardContext(_ctx, getState());
		enterRule(_localctx, 44, RULE_card);
		try {
			setState(467);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NUM:
				enterOuterAlt(_localctx, 1);
				{
				{
				setState(463);
				((CardContext)_localctx).n = match(NUM);
				((CardContext)_localctx).num =  Integer.parseInt(((CardContext)_localctx).n.getText()); 
				}
				}
				break;
			case TOKEN_STAR:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(465);
				match(TOKEN_STAR);
				 ((CardContext)_localctx).num =  null; 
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

	public static class IdfContext extends ParserRuleContext {
		public StringBuilder sb;
		public Token n;
		public Token nn;
		public Token r;
		public List<TerminalNode> NAME() { return getTokens(Match4Parser.NAME); }
		public TerminalNode NAME(int i) {
			return getToken(Match4Parser.NAME, i);
		}
		public TerminalNode REXP() { return getToken(Match4Parser.REXP, 0); }
		public List<TerminalNode> TOKEN_DOT() { return getTokens(Match4Parser.TOKEN_DOT); }
		public TerminalNode TOKEN_DOT(int i) {
			return getToken(Match4Parser.TOKEN_DOT, i);
		}
		public IdfContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_idf; }
	}

	public final IdfContext idf() throws RecognitionException {
		IdfContext _localctx = new IdfContext(_ctx, getState());
		enterRule(_localctx, 46, RULE_idf);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((IdfContext)_localctx).sb =  new StringBuilder(); 
			setState(482);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NAME:
				{
				{
				setState(470);
				((IdfContext)_localctx).n = match(NAME);
				 _localctx.sb.append(((IdfContext)_localctx).n.getText()); 
				setState(477);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==TOKEN_DOT) {
					{
					{
					setState(472);
					match(TOKEN_DOT);
					setState(473);
					((IdfContext)_localctx).nn = match(NAME);
					 _localctx.sb.append('.').append(((IdfContext)_localctx).nn.getText()); 
					}
					}
					setState(479);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				break;
			case REXP:
				{
				{
				setState(480);
				((IdfContext)_localctx).r = match(REXP);
				 _localctx.sb.append(((IdfContext)_localctx).r.getText()); 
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

	public static class ArrayContext extends ParserRuleContext {
		public java.util.List<String> l;
		public IdfContext e;
		public IdfContext n;
		public TerminalNode TOKEN_ZS() { return getToken(Match4Parser.TOKEN_ZS, 0); }
		public TerminalNode TOKEN_ZE() { return getToken(Match4Parser.TOKEN_ZE, 0); }
		public List<IdfContext> idf() {
			return getRuleContexts(IdfContext.class);
		}
		public IdfContext idf(int i) {
			return getRuleContext(IdfContext.class,i);
		}
		public List<TerminalNode> TOKEN_C() { return getTokens(Match4Parser.TOKEN_C); }
		public TerminalNode TOKEN_C(int i) {
			return getToken(Match4Parser.TOKEN_C, i);
		}
		public ArrayContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_array; }
	}

	public final ArrayContext array() throws RecognitionException {
		ArrayContext _localctx = new ArrayContext(_ctx, getState());
		enterRule(_localctx, 48, RULE_array);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((ArrayContext)_localctx).l =  new java.util.ArrayList<String>(); 
			setState(485);
			match(TOKEN_ZS);
			setState(486);
			((ArrayContext)_localctx).e = idf();
			 _localctx.l.add(((ArrayContext)_localctx).e.sb.toString()); 
			{
			setState(494);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==TOKEN_C) {
				{
				{
				setState(488);
				match(TOKEN_C);
				setState(489);
				((ArrayContext)_localctx).n = idf();
				 _localctx.l.add(((ArrayContext)_localctx).n.sb.toString()); 
				}
				}
				setState(496);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
			setState(497);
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

	public static class ShortMatchContext extends ParserRuleContext {
		public MtElm node;
		public IdfContext n;
		public Token op;
		public IdfContext val;
		public List<TerminalNode> TOKEN_EQ() { return getTokens(Match4Parser.TOKEN_EQ); }
		public TerminalNode TOKEN_EQ(int i) {
			return getToken(Match4Parser.TOKEN_EQ, i);
		}
		public List<IdfContext> idf() {
			return getRuleContexts(IdfContext.class);
		}
		public IdfContext idf(int i) {
			return getRuleContext(IdfContext.class,i);
		}
		public TerminalNode TOKEN_STAR() { return getToken(Match4Parser.TOKEN_STAR, 0); }
		public TerminalNode NAME() { return getToken(Match4Parser.NAME, 0); }
		public ShortMatchContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_shortMatch; }
	}

	public final ShortMatchContext shortMatch() throws RecognitionException {
		ShortMatchContext _localctx = new ShortMatchContext(_ctx, getState());
		enterRule(_localctx, 50, RULE_shortMatch);
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((ShortMatchContext)_localctx).node =  new MtElm(); 
			setState(500);
			((ShortMatchContext)_localctx).n = idf();
			setState(501);
			match(TOKEN_EQ);
			 _localctx.node.add(((ShortMatchContext)_localctx).n.sb.toString()); 
			{
			setState(506);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,52,_ctx) ) {
			case 1:
				{
				setState(503);
				((ShortMatchContext)_localctx).op = match(NAME);
				setState(504);
				match(TOKEN_EQ);
				 _localctx.node.addName(((ShortMatchContext)_localctx).op.getText()); 
				}
				break;
			}
			}
			setState(513);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case TOKEN_STAR:
				{
				{
				setState(508);
				match(TOKEN_STAR);
				 _localctx.node.add( new Any() ); 
				}
				}
				break;
			case REXP:
			case NAME:
				{
				{
				setState(510);
				((ShortMatchContext)_localctx).val = idf();
				 _localctx.node.addName("eq"); _localctx.node.add(((ShortMatchContext)_localctx).n.sb.toString()); 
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

	public static class MatchContext extends ParserRuleContext {
		public MtElm node;
		public CardContext c;
		public Token n;
		public LogIfContext o;
		public IdfContext r;
		public ArrayContext a;
		public IdfContext nm;
		public Token tp;
		public TerminalNode TOKEN_ZS() { return getToken(Match4Parser.TOKEN_ZS, 0); }
		public TerminalNode TOKEN_ZE() { return getToken(Match4Parser.TOKEN_ZE, 0); }
		public List<TerminalNode> TOKEN_Q() { return getTokens(Match4Parser.TOKEN_Q); }
		public TerminalNode TOKEN_Q(int i) {
			return getToken(Match4Parser.TOKEN_Q, i);
		}
		public List<TerminalNode> TOKEN_DOUBLEDOT() { return getTokens(Match4Parser.TOKEN_DOUBLEDOT); }
		public TerminalNode TOKEN_DOUBLEDOT(int i) {
			return getToken(Match4Parser.TOKEN_DOUBLEDOT, i);
		}
		public TerminalNode TOKEN_BS() { return getToken(Match4Parser.TOKEN_BS, 0); }
		public TerminalNode TOKEN_BE() { return getToken(Match4Parser.TOKEN_BE, 0); }
		public List<TerminalNode> NAME() { return getTokens(Match4Parser.NAME); }
		public TerminalNode NAME(int i) {
			return getToken(Match4Parser.NAME, i);
		}
		public List<CardContext> card() {
			return getRuleContexts(CardContext.class);
		}
		public CardContext card(int i) {
			return getRuleContext(CardContext.class,i);
		}
		public List<TerminalNode> TOKEN_C() { return getTokens(Match4Parser.TOKEN_C); }
		public TerminalNode TOKEN_C(int i) {
			return getToken(Match4Parser.TOKEN_C, i);
		}
		public TerminalNode TOKEN_M() { return getToken(Match4Parser.TOKEN_M, 0); }
		public TerminalNode TOKEN_SLASH() { return getToken(Match4Parser.TOKEN_SLASH, 0); }
		public List<IdfContext> idf() {
			return getRuleContexts(IdfContext.class);
		}
		public IdfContext idf(int i) {
			return getRuleContext(IdfContext.class,i);
		}
		public List<LogIfContext> logIf() {
			return getRuleContexts(LogIfContext.class);
		}
		public LogIfContext logIf(int i) {
			return getRuleContext(LogIfContext.class,i);
		}
		public List<ArrayContext> array() {
			return getRuleContexts(ArrayContext.class);
		}
		public ArrayContext array(int i) {
			return getRuleContext(ArrayContext.class,i);
		}
		public List<TerminalNode> TOKEN_NOT() { return getTokens(Match4Parser.TOKEN_NOT); }
		public TerminalNode TOKEN_NOT(int i) {
			return getToken(Match4Parser.TOKEN_NOT, i);
		}
		public MatchContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_match; }
	}

	public final MatchContext match() throws RecognitionException {
		MatchContext _localctx = new MatchContext(_ctx, getState());
		enterRule(_localctx, 52, RULE_match);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			 ((MatchContext)_localctx).node =  new MtElm(); 
			setState(530);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==TOKEN_DOUBLEDOT) {
				{
				setState(516);
				match(TOKEN_DOUBLEDOT);
				 _localctx.node.recursive(); 
				setState(528);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==TOKEN_STAR || _la==NUM) {
					{
					setState(518);
					((MatchContext)_localctx).c = card();
					 
					                  ((MtElm)_localctx.node).setMin(((MatchContext)_localctx).c.num); 
					                  ((MtElm)_localctx.node).setMax(((MatchContext)_localctx).c.num); 
					                
					setState(524);
					_errHandler.sync(this);
					_la = _input.LA(1);
					if (_la==TOKEN_M) {
						{
						setState(520);
						match(TOKEN_M);
						setState(521);
						((MatchContext)_localctx).c = card();
						 ((MtElm)_localctx.node).setMax(((MatchContext)_localctx).c.num); 
						}
					}

					setState(526);
					match(TOKEN_DOUBLEDOT);
					}
				}

				}
			}

			setState(547);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case NAME:
				{
				{
				setState(532);
				((MatchContext)_localctx).n = match(NAME);
				 _localctx.node.addName(((MatchContext)_localctx).n.getText()); 
				}
				}
				break;
			case TOKEN_BS:
				{
				{
				setState(534);
				match(TOKEN_BS);
				setState(535);
				((MatchContext)_localctx).n = match(NAME);
				 _localctx.node.addName(((MatchContext)_localctx).n.getText()); 
				setState(542);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==TOKEN_C) {
					{
					{
					setState(537);
					match(TOKEN_C);
					setState(538);
					((MatchContext)_localctx).n = match(NAME);
					 _localctx.node.addName(((MatchContext)_localctx).n.getText()); 
					}
					}
					setState(544);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(545);
				match(TOKEN_BE);
				}
				}
				break;
			case TOKEN_Q:
				{
				setState(546);
				match(TOKEN_Q);
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			setState(549);
			match(TOKEN_ZS);
			{
			setState(552);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,59,_ctx) ) {
			case 1:
				{
				setState(550);
				match(TOKEN_Q);
				 _localctx.node.one(); 
				}
				break;
			}
			}
			{
			setState(599);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,65,_ctx) ) {
			case 1:
				{
				{
				setState(569);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,61,_ctx) ) {
				case 1:
					{
					{
					setState(554);
					((MatchContext)_localctx).o = logIf();
					 _localctx.node.add(((MatchContext)_localctx).o.node); 
					}
					}
					break;
				case 2:
					{
					setState(564);
					_errHandler.sync(this);
					switch (_input.LA(1)) {
					case TOKEN_NOT:
						{
						{
						setState(557);
						match(TOKEN_NOT);
						setState(558);
						((MatchContext)_localctx).r = idf();
						 _localctx.node.addNot(((MatchContext)_localctx).r.sb.toString()); 
						}
						}
						break;
					case REXP:
					case NAME:
						{
						{
						setState(561);
						((MatchContext)_localctx).r = idf();
						 _localctx.node.add(((MatchContext)_localctx).r.sb.toString()); 
						}
						}
						break;
					default:
						throw new NoViableAltException(this);
					}
					}
					break;
				case 3:
					{
					{
					setState(566);
					((MatchContext)_localctx).a = array();
					 _localctx.node.add(((MatchContext)_localctx).a.l); 
					}
					}
					break;
				}
				setState(591);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==TOKEN_C) {
					{
					{
					setState(571);
					match(TOKEN_C);
					setState(587);
					_errHandler.sync(this);
					switch ( getInterpreter().adaptivePredict(_input,63,_ctx) ) {
					case 1:
						{
						{
						setState(572);
						((MatchContext)_localctx).o = logIf();
						 _localctx.node.add(((MatchContext)_localctx).o.node); 
						}
						}
						break;
					case 2:
						{
						setState(582);
						_errHandler.sync(this);
						switch (_input.LA(1)) {
						case TOKEN_NOT:
							{
							{
							setState(575);
							match(TOKEN_NOT);
							setState(576);
							((MatchContext)_localctx).r = idf();
							 _localctx.node.addNot(((MatchContext)_localctx).r.sb.toString()); 
							}
							}
							break;
						case REXP:
						case NAME:
							{
							{
							setState(579);
							((MatchContext)_localctx).r = idf();
							 _localctx.node.add(((MatchContext)_localctx).r.sb.toString()); 
							}
							}
							break;
						default:
							throw new NoViableAltException(this);
						}
						}
						break;
					case 3:
						{
						{
						setState(584);
						((MatchContext)_localctx).a = array();
						 _localctx.node.add(((MatchContext)_localctx).a.l); 
						}
						}
						break;
					}
					}
					}
					setState(593);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
				}
				break;
			case 2:
				{
				{
				{
				setState(594);
				((MatchContext)_localctx).nm = idf();
				setState(595);
				match(TOKEN_SLASH);
				setState(596);
				((MatchContext)_localctx).tp = match(NAME);
				 
				                        _localctx.node.add(((MatchContext)_localctx).nm.sb.toString()); 
				                        _localctx.node.add(new MtResolver(((MatchContext)_localctx).tp.getText(), resolve));
				                    
				}
				}
				}
				break;
			}
			}
			setState(601);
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

	public static final String _serializedATN =
		"\u0004\u0001$\u025c\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002"+
		"\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007\u000f"+
		"\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011\u0002\u0012\u0007\u0012"+
		"\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014\u0002\u0015\u0007\u0015"+
		"\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017\u0002\u0018\u0007\u0018"+
		"\u0002\u0019\u0007\u0019\u0002\u001a\u0007\u001a\u0001\u0000\u0001\u0000"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0005\u0000B\b\u0000\n\u0000\f\u0000"+
		"E\t\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0005\u0000P\b\u0000"+
		"\n\u0000\f\u0000S\t\u0000\u0003\u0000U\b\u0000\u0001\u0000\u0001\u0000"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0003\u0000]\b\u0000"+
		"\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0001\u0002\u0003\u0002g\b\u0002\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0003\u0003o\b\u0003"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0005\u0004w\b\u0004\n\u0004\f\u0004z\t\u0004\u0001\u0005\u0001\u0005"+
		"\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0005\u0005\u0082\b\u0005"+
		"\n\u0005\f\u0005\u0085\t\u0005\u0001\u0006\u0001\u0006\u0001\u0006\u0001"+
		"\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0003"+
		"\u0006\u0090\b\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0005"+
		"\u0006\u0096\b\u0006\n\u0006\f\u0006\u0099\t\u0006\u0001\u0006\u0001\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006"+
		"\u0003\u0006\u00a3\b\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006"+
		"\u0003\u0006\u00a9\b\u0006\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0003\u0007"+
		"\u00b4\b\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0005\u0007"+
		"\u00ba\b\u0007\n\u0007\f\u0007\u00bd\t\u0007\u0001\u0007\u0001\u0007\u0001"+
		"\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0003"+
		"\u0007\u00c7\b\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0003"+
		"\u0007\u00cd\b\u0007\u0001\b\u0001\b\u0001\b\u0001\b\u0001\b\u0001\b\u0001"+
		"\b\u0001\b\u0001\b\u0005\b\u00d8\b\b\n\b\f\b\u00db\t\b\u0001\b\u0001\b"+
		"\u0001\b\u0003\b\u00e0\b\b\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\t\u0001\t\u0001\t\u0005\t\u00eb\b\t\n\t\f\t\u00ee\t\t\u0001\t"+
		"\u0001\t\u0001\t\u0003\t\u00f3\b\t\u0001\n\u0001\n\u0001\n\u0001\n\u0001"+
		"\n\u0001\n\u0005\n\u00fb\b\n\n\n\f\n\u00fe\t\n\u0001\n\u0001\n\u0001\n"+
		"\u0001\n\u0001\n\u0001\n\u0001\n\u0001\n\u0003\n\u0108\b\n\u0001\n\u0001"+
		"\n\u0001\n\u0001\n\u0003\n\u010e\b\n\u0003\n\u0110\b\n\u0001\u000b\u0001"+
		"\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0005\u000b\u0118"+
		"\b\u000b\n\u000b\f\u000b\u011b\t\u000b\u0001\u000b\u0001\u000b\u0001\u000b"+
		"\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0003\u000b"+
		"\u0125\b\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0003\u000b"+
		"\u012b\b\u000b\u0003\u000b\u012d\b\u000b\u0001\f\u0001\f\u0001\f\u0001"+
		"\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f\u0005\f\u0138\b\f\n\f\f\f\u013b"+
		"\t\f\u0003\f\u013d\b\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f"+
		"\u0005\f\u0145\b\f\n\f\f\f\u0148\t\f\u0003\f\u014a\b\f\u0001\r\u0001\r"+
		"\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0005\r\u0155"+
		"\b\r\n\r\f\r\u0158\t\r\u0001\r\u0001\r\u0001\r\u0003\r\u015d\b\r\u0001"+
		"\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001"+
		"\u000e\u0001\u000e\u0005\u000e\u0167\b\u000e\n\u000e\f\u000e\u016a\t\u000e"+
		"\u0003\u000e\u016c\b\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e"+
		"\u0001\u000e\u0001\u000e\u0005\u000e\u0174\b\u000e\n\u000e\f\u000e\u0177"+
		"\t\u000e\u0003\u000e\u0179\b\u000e\u0001\u000f\u0001\u000f\u0001\u000f"+
		"\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f"+
		"\u0005\u000f\u0184\b\u000f\n\u000f\f\u000f\u0187\t\u000f\u0001\u000f\u0001"+
		"\u000f\u0001\u000f\u0003\u000f\u018c\b\u000f\u0001\u0010\u0001\u0010\u0001"+
		"\u0010\u0001\u0010\u0001\u0010\u0001\u0010\u0005\u0010\u0194\b\u0010\n"+
		"\u0010\f\u0010\u0197\t\u0010\u0001\u0011\u0001\u0011\u0001\u0011\u0001"+
		"\u0011\u0001\u0011\u0001\u0011\u0005\u0011\u019f\b\u0011\n\u0011\f\u0011"+
		"\u01a2\t\u0011\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012"+
		"\u0001\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0001\u0014\u0001\u0014"+
		"\u0001\u0014\u0001\u0014\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015"+
		"\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015"+
		"\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015"+
		"\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015"+
		"\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0003\u0015\u01cb\b\u0015"+
		"\u0001\u0015\u0003\u0015\u01ce\b\u0015\u0001\u0016\u0001\u0016\u0001\u0016"+
		"\u0001\u0016\u0003\u0016\u01d4\b\u0016\u0001\u0017\u0001\u0017\u0001\u0017"+
		"\u0001\u0017\u0001\u0017\u0001\u0017\u0005\u0017\u01dc\b\u0017\n\u0017"+
		"\f\u0017\u01df\t\u0017\u0001\u0017\u0001\u0017\u0003\u0017\u01e3\b\u0017"+
		"\u0001\u0018\u0001\u0018\u0001\u0018\u0001\u0018\u0001\u0018\u0001\u0018"+
		"\u0001\u0018\u0001\u0018\u0005\u0018\u01ed\b\u0018\n\u0018\f\u0018\u01f0"+
		"\t\u0018\u0001\u0018\u0001\u0018\u0001\u0019\u0001\u0019\u0001\u0019\u0001"+
		"\u0019\u0001\u0019\u0001\u0019\u0001\u0019\u0003\u0019\u01fb\b\u0019\u0001"+
		"\u0019\u0001\u0019\u0001\u0019\u0001\u0019\u0001\u0019\u0003\u0019\u0202"+
		"\b\u0019\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001"+
		"\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0003\u001a\u020d\b\u001a\u0001"+
		"\u001a\u0001\u001a\u0003\u001a\u0211\b\u001a\u0003\u001a\u0213\b\u001a"+
		"\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0005\u001a\u021d\b\u001a\n\u001a\f\u001a\u0220"+
		"\t\u001a\u0001\u001a\u0001\u001a\u0003\u001a\u0224\b\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0003\u001a\u0229\b\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0003\u001a\u0235\b\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0003\u001a\u023a\b\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0001\u001a\u0003\u001a\u0247\b\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0003\u001a\u024c\b\u001a\u0005\u001a\u024e\b\u001a\n\u001a"+
		"\f\u001a\u0251\t\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0001\u001a\u0003\u001a\u0258\b\u001a\u0001\u001a\u0001\u001a\u0001\u001a"+
		"\u0000\u0000\u001b\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010\u0012\u0014"+
		"\u0016\u0018\u001a\u001c\u001e \"$&(*,.024\u0000\u0000\u0290\u0000\\\u0001"+
		"\u0000\u0000\u0000\u0002^\u0001\u0000\u0000\u0000\u0004`\u0001\u0000\u0000"+
		"\u0000\u0006h\u0001\u0000\u0000\u0000\bp\u0001\u0000\u0000\u0000\n{\u0001"+
		"\u0000\u0000\u0000\f\u0086\u0001\u0000\u0000\u0000\u000e\u00aa\u0001\u0000"+
		"\u0000\u0000\u0010\u00df\u0001\u0000\u0000\u0000\u0012\u00f2\u0001\u0000"+
		"\u0000\u0000\u0014\u00f4\u0001\u0000\u0000\u0000\u0016\u0111\u0001\u0000"+
		"\u0000\u0000\u0018\u0149\u0001\u0000\u0000\u0000\u001a\u014b\u0001\u0000"+
		"\u0000\u0000\u001c\u0178\u0001\u0000\u0000\u0000\u001e\u017a\u0001\u0000"+
		"\u0000\u0000 \u018d\u0001\u0000\u0000\u0000\"\u0198\u0001\u0000\u0000"+
		"\u0000$\u01a3\u0001\u0000\u0000\u0000&\u01a8\u0001\u0000\u0000\u0000("+
		"\u01ac\u0001\u0000\u0000\u0000*\u01cd\u0001\u0000\u0000\u0000,\u01d3\u0001"+
		"\u0000\u0000\u0000.\u01d5\u0001\u0000\u0000\u00000\u01e4\u0001\u0000\u0000"+
		"\u00002\u01f3\u0001\u0000\u0000\u00004\u0203\u0001\u0000\u0000\u00006"+
		"7\u0003\u0004\u0002\u000078\u0006\u0000\uffff\uffff\u00008U\u0001\u0000"+
		"\u0000\u00009:\u0003\f\u0006\u0000:C\u0006\u0000\uffff\uffff\u0000;<\u0003"+
		"\f\u0006\u0000<=\u0006\u0000\uffff\uffff\u0000=B\u0001\u0000\u0000\u0000"+
		">?\u0003\u000e\u0007\u0000?@\u0006\u0000\uffff\uffff\u0000@B\u0001\u0000"+
		"\u0000\u0000A;\u0001\u0000\u0000\u0000A>\u0001\u0000\u0000\u0000BE\u0001"+
		"\u0000\u0000\u0000CA\u0001\u0000\u0000\u0000CD\u0001\u0000\u0000\u0000"+
		"DU\u0001\u0000\u0000\u0000EC\u0001\u0000\u0000\u0000FG\u0003\u000e\u0007"+
		"\u0000GH\u0006\u0000\uffff\uffff\u0000HQ\u0001\u0000\u0000\u0000IJ\u0003"+
		"\u000e\u0007\u0000JK\u0006\u0000\uffff\uffff\u0000KP\u0001\u0000\u0000"+
		"\u0000LM\u0003\f\u0006\u0000MN\u0006\u0000\uffff\uffff\u0000NP\u0001\u0000"+
		"\u0000\u0000OI\u0001\u0000\u0000\u0000OL\u0001\u0000\u0000\u0000PS\u0001"+
		"\u0000\u0000\u0000QO\u0001\u0000\u0000\u0000QR\u0001\u0000\u0000\u0000"+
		"RU\u0001\u0000\u0000\u0000SQ\u0001\u0000\u0000\u0000T6\u0001\u0000\u0000"+
		"\u0000T9\u0001\u0000\u0000\u0000TF\u0001\u0000\u0000\u0000U]\u0001\u0000"+
		"\u0000\u0000VW\u0005 \u0000\u0000WX\u0003\u0002\u0001\u0000XY\u0006\u0000"+
		"\uffff\uffff\u0000YZ\u0001\u0000\u0000\u0000Z[\u0005\u0000\u0000\u0001"+
		"[]\u0001\u0000\u0000\u0000\\T\u0001\u0000\u0000\u0000\\V\u0001\u0000\u0000"+
		"\u0000]\u0001\u0001\u0000\u0000\u0000^_\u0001\u0000\u0000\u0000_\u0003"+
		"\u0001\u0000\u0000\u0000`a\u0003\u0006\u0003\u0000af\u0006\u0002\uffff"+
		"\uffff\u0000bc\u0005\u0005\u0000\u0000cd\u0003\u0006\u0003\u0000de\u0006"+
		"\u0002\uffff\uffff\u0000eg\u0001\u0000\u0000\u0000fb\u0001\u0000\u0000"+
		"\u0000fg\u0001\u0000\u0000\u0000g\u0005\u0001\u0000\u0000\u0000hi\u0003"+
		"\b\u0004\u0000in\u0006\u0003\uffff\uffff\u0000jk\u0005\u0006\u0000\u0000"+
		"kl\u0003\b\u0004\u0000lm\u0006\u0003\uffff\uffff\u0000mo\u0001\u0000\u0000"+
		"\u0000nj\u0001\u0000\u0000\u0000no\u0001\u0000\u0000\u0000o\u0007\u0001"+
		"\u0000\u0000\u0000pq\u0003\n\u0005\u0000qx\u0006\u0004\uffff\uffff\u0000"+
		"rs\u0005\u0017\u0000\u0000st\u0003\n\u0005\u0000tu\u0006\u0004\uffff\uffff"+
		"\u0000uw\u0001\u0000\u0000\u0000vr\u0001\u0000\u0000\u0000wz\u0001\u0000"+
		"\u0000\u0000xv\u0001\u0000\u0000\u0000xy\u0001\u0000\u0000\u0000y\t\u0001"+
		"\u0000\u0000\u0000zx\u0001\u0000\u0000\u0000{|\u0003\u0010\b\u0000|\u0083"+
		"\u0006\u0005\uffff\uffff\u0000}~\u0005\u0018\u0000\u0000~\u007f\u0003"+
		"\u0010\b\u0000\u007f\u0080\u0006\u0005\uffff\uffff\u0000\u0080\u0082\u0001"+
		"\u0000\u0000\u0000\u0081}\u0001\u0000\u0000\u0000\u0082\u0085\u0001\u0000"+
		"\u0000\u0000\u0083\u0081\u0001\u0000\u0000\u0000\u0083\u0084\u0001\u0000"+
		"\u0000\u0000\u0084\u000b\u0001\u0000\u0000\u0000\u0085\u0083\u0001\u0000"+
		"\u0000\u0000\u0086\u008f\u0006\u0006\uffff\uffff\u0000\u0087\u0088\u0005"+
		"\u000b\u0000\u0000\u0088\u0089\u0003 \u0010\u0000\u0089\u008a\u0006\u0006"+
		"\uffff\uffff\u0000\u008a\u0090\u0001\u0000\u0000\u0000\u008b\u008c\u0005"+
		"\u0001\u0000\u0000\u008c\u008d\u0003 \u0010\u0000\u008d\u008e\u0006\u0006"+
		"\uffff\uffff\u0000\u008e\u0090\u0001\u0000\u0000\u0000\u008f\u0087\u0001"+
		"\u0000\u0000\u0000\u008f\u008b\u0001\u0000\u0000\u0000\u0090\u0097\u0001"+
		"\u0000\u0000\u0000\u0091\u0092\u0005\u0007\u0000\u0000\u0092\u0093\u0003"+
		" \u0010\u0000\u0093\u0094\u0006\u0006\uffff\uffff\u0000\u0094\u0096\u0001"+
		"\u0000\u0000\u0000\u0095\u0091\u0001\u0000\u0000\u0000\u0096\u0099\u0001"+
		"\u0000\u0000\u0000\u0097\u0095\u0001\u0000\u0000\u0000\u0097\u0098\u0001"+
		"\u0000\u0000\u0000\u0098\u009a\u0001\u0000\u0000\u0000\u0099\u0097\u0001"+
		"\u0000\u0000\u0000\u009a\u00a8\u0005\r\u0000\u0000\u009b\u009c\u0005\u001e"+
		"\u0000\u0000\u009c\u009d\u0003,\u0016\u0000\u009d\u00a2\u0006\u0006\uffff"+
		"\uffff\u0000\u009e\u009f\u0005\u0011\u0000\u0000\u009f\u00a0\u0003,\u0016"+
		"\u0000\u00a0\u00a1\u0006\u0006\uffff\uffff\u0000\u00a1\u00a3\u0001\u0000"+
		"\u0000\u0000\u00a2\u009e\u0001\u0000\u0000\u0000\u00a2\u00a3\u0001\u0000"+
		"\u0000\u0000\u00a3\u00a4\u0001\u0000\u0000\u0000\u00a4\u00a5\u0005\u001f"+
		"\u0000\u0000\u00a5\u00a9\u0001\u0000\u0000\u0000\u00a6\u00a7\u0005\u0016"+
		"\u0000\u0000\u00a7\u00a9\u0006\u0006\uffff\uffff\u0000\u00a8\u009b\u0001"+
		"\u0000\u0000\u0000\u00a8\u00a6\u0001\u0000\u0000\u0000\u00a8\u00a9\u0001"+
		"\u0000\u0000\u0000\u00a9\r\u0001\u0000\u0000\u0000\u00aa\u00b3\u0006\u0007"+
		"\uffff\uffff\u0000\u00ab\u00ac\u0005\f\u0000\u0000\u00ac\u00ad\u0003 "+
		"\u0010\u0000\u00ad\u00ae\u0006\u0007\uffff\uffff\u0000\u00ae\u00b4\u0001"+
		"\u0000\u0000\u0000\u00af\u00b0\u0005\u0002\u0000\u0000\u00b0\u00b1\u0003"+
		" \u0010\u0000\u00b1\u00b2\u0006\u0007\uffff\uffff\u0000\u00b2\u00b4\u0001"+
		"\u0000\u0000\u0000\u00b3\u00ab\u0001\u0000\u0000\u0000\u00b3\u00af\u0001"+
		"\u0000\u0000\u0000\u00b4\u00bb\u0001\u0000\u0000\u0000\u00b5\u00b6\u0005"+
		"\b\u0000\u0000\u00b6\u00b7\u0003 \u0010\u0000\u00b7\u00b8\u0006\u0007"+
		"\uffff\uffff\u0000\u00b8\u00ba\u0001\u0000\u0000\u0000\u00b9\u00b5\u0001"+
		"\u0000\u0000\u0000\u00ba\u00bd\u0001\u0000\u0000\u0000\u00bb\u00b9\u0001"+
		"\u0000\u0000\u0000\u00bb\u00bc\u0001\u0000\u0000\u0000\u00bc\u00be\u0001"+
		"\u0000\u0000\u0000\u00bd\u00bb\u0001\u0000\u0000\u0000\u00be\u00cc\u0005"+
		"\r\u0000\u0000\u00bf\u00c0\u0005\u001e\u0000\u0000\u00c0\u00c1\u0003,"+
		"\u0016\u0000\u00c1\u00c6\u0006\u0007\uffff\uffff\u0000\u00c2\u00c3\u0005"+
		"\u0011\u0000\u0000\u00c3\u00c4\u0003,\u0016\u0000\u00c4\u00c5\u0006\u0007"+
		"\uffff\uffff\u0000\u00c5\u00c7\u0001\u0000\u0000\u0000\u00c6\u00c2\u0001"+
		"\u0000\u0000\u0000\u00c6\u00c7\u0001\u0000\u0000\u0000\u00c7\u00c8\u0001"+
		"\u0000\u0000\u0000\u00c8\u00c9\u0005\u001f\u0000\u0000\u00c9\u00cd\u0001"+
		"\u0000\u0000\u0000\u00ca\u00cb\u0005\u0016\u0000\u0000\u00cb\u00cd\u0006"+
		"\u0007\uffff\uffff\u0000\u00cc\u00bf\u0001\u0000\u0000\u0000\u00cc\u00ca"+
		"\u0001\u0000\u0000\u0000\u00cc\u00cd\u0001\u0000\u0000\u0000\u00cd\u000f"+
		"\u0001\u0000\u0000\u0000\u00ce\u00cf\u0005\u000e\u0000\u0000\u00cf\u00d0"+
		"\u0003\u0012\t\u0000\u00d0\u00d9\u0006\b\uffff\uffff\u0000\u00d1\u00d2"+
		"\u0003\f\u0006\u0000\u00d2\u00d3\u0006\b\uffff\uffff\u0000\u00d3\u00d8"+
		"\u0001\u0000\u0000\u0000\u00d4\u00d5\u0003\u000e\u0007\u0000\u00d5\u00d6"+
		"\u0006\b\uffff\uffff\u0000\u00d6\u00d8\u0001\u0000\u0000\u0000\u00d7\u00d1"+
		"\u0001\u0000\u0000\u0000\u00d7\u00d4\u0001\u0000\u0000\u0000\u00d8\u00db"+
		"\u0001\u0000\u0000\u0000\u00d9\u00d7\u0001\u0000\u0000\u0000\u00d9\u00da"+
		"\u0001\u0000\u0000\u0000\u00da\u00e0\u0001\u0000\u0000\u0000\u00db\u00d9"+
		"\u0001\u0000\u0000\u0000\u00dc\u00dd\u0003\u0012\t\u0000\u00dd\u00de\u0006"+
		"\b\uffff\uffff\u0000\u00de\u00e0\u0001\u0000\u0000\u0000\u00df\u00ce\u0001"+
		"\u0000\u0000\u0000\u00df\u00dc\u0001\u0000\u0000\u0000\u00e0\u0011\u0001"+
		"\u0000\u0000\u0000\u00e1\u00e2\u0005\u000f\u0000\u0000\u00e2\u00e3\u0003"+
		"\u0014\n\u0000\u00e3\u00ec\u0006\t\uffff\uffff\u0000\u00e4\u00e5\u0003"+
		"\u000e\u0007\u0000\u00e5\u00e6\u0006\t\uffff\uffff\u0000\u00e6\u00eb\u0001"+
		"\u0000\u0000\u0000\u00e7\u00e8\u0003\f\u0006\u0000\u00e8\u00e9\u0006\t"+
		"\uffff\uffff\u0000\u00e9\u00eb\u0001\u0000\u0000\u0000\u00ea\u00e4\u0001"+
		"\u0000\u0000\u0000\u00ea\u00e7\u0001\u0000\u0000\u0000\u00eb\u00ee\u0001"+
		"\u0000\u0000\u0000\u00ec\u00ea\u0001\u0000\u0000\u0000\u00ec\u00ed\u0001"+
		"\u0000\u0000\u0000\u00ed\u00f3\u0001\u0000\u0000\u0000\u00ee\u00ec\u0001"+
		"\u0000\u0000\u0000\u00ef\u00f0\u0003\u0014\n\u0000\u00f0\u00f1\u0006\t"+
		"\uffff\uffff\u0000\u00f1\u00f3\u0001\u0000\u0000\u0000\u00f2\u00e1\u0001"+
		"\u0000\u0000\u0000\u00f2\u00ef\u0001\u0000\u0000\u0000\u00f3\u0013\u0001"+
		"\u0000\u0000\u0000\u00f4\u00f5\u0003\u0016\u000b\u0000\u00f5\u00fc\u0006"+
		"\n\uffff\uffff\u0000\u00f6\u00f7\u0005\u0007\u0000\u0000\u00f7\u00f8\u0003"+
		"\u0016\u000b\u0000\u00f8\u00f9\u0006\n\uffff\uffff\u0000\u00f9\u00fb\u0001"+
		"\u0000\u0000\u0000\u00fa\u00f6\u0001\u0000\u0000\u0000\u00fb\u00fe\u0001"+
		"\u0000\u0000\u0000\u00fc\u00fa\u0001\u0000\u0000\u0000\u00fc\u00fd\u0001"+
		"\u0000\u0000\u0000\u00fd\u010f\u0001\u0000\u0000\u0000\u00fe\u00fc\u0001"+
		"\u0000\u0000\u0000\u00ff\u010d\u0005\u001b\u0000\u0000\u0100\u0101\u0005"+
		"\u001e\u0000\u0000\u0101\u0102\u0003,\u0016\u0000\u0102\u0107\u0006\n"+
		"\uffff\uffff\u0000\u0103\u0104\u0005\u0011\u0000\u0000\u0104\u0105\u0003"+
		",\u0016\u0000\u0105\u0106\u0006\n\uffff\uffff\u0000\u0106\u0108\u0001"+
		"\u0000\u0000\u0000\u0107\u0103\u0001\u0000\u0000\u0000\u0107\u0108\u0001"+
		"\u0000\u0000\u0000\u0108\u0109\u0001\u0000\u0000\u0000\u0109\u010a\u0005"+
		"\u001f\u0000\u0000\u010a\u010e\u0001\u0000\u0000\u0000\u010b\u010c\u0005"+
		"\u0016\u0000\u0000\u010c\u010e\u0006\n\uffff\uffff\u0000\u010d\u0100\u0001"+
		"\u0000\u0000\u0000\u010d\u010b\u0001\u0000\u0000\u0000\u010e\u0110\u0001"+
		"\u0000\u0000\u0000\u010f\u00ff\u0001\u0000\u0000\u0000\u010f\u0110\u0001"+
		"\u0000\u0000\u0000\u0110\u0015\u0001\u0000\u0000\u0000\u0111\u0112\u0003"+
		"\u0018\f\u0000\u0112\u0119\u0006\u000b\uffff\uffff\u0000\u0113\u0114\u0005"+
		"\b\u0000\u0000\u0114\u0115\u0003\u0018\f\u0000\u0115\u0116\u0006\u000b"+
		"\uffff\uffff\u0000\u0116\u0118\u0001\u0000\u0000\u0000\u0117\u0113\u0001"+
		"\u0000\u0000\u0000\u0118\u011b\u0001\u0000\u0000\u0000\u0119\u0117\u0001"+
		"\u0000\u0000\u0000\u0119\u011a\u0001\u0000\u0000\u0000\u011a\u012c\u0001"+
		"\u0000\u0000\u0000\u011b\u0119\u0001\u0000\u0000\u0000\u011c\u012a\u0005"+
		"\u001b\u0000\u0000\u011d\u011e\u0005\u001e\u0000\u0000\u011e\u011f\u0003"+
		",\u0016\u0000\u011f\u0124\u0006\u000b\uffff\uffff\u0000\u0120\u0121\u0005"+
		"\u0011\u0000\u0000\u0121\u0122\u0003,\u0016\u0000\u0122\u0123\u0006\u000b"+
		"\uffff\uffff\u0000\u0123\u0125\u0001\u0000\u0000\u0000\u0124\u0120\u0001"+
		"\u0000\u0000\u0000\u0124\u0125\u0001\u0000\u0000\u0000\u0125\u0126\u0001"+
		"\u0000\u0000\u0000\u0126\u0127\u0005\u001f\u0000\u0000\u0127\u012b\u0001"+
		"\u0000\u0000\u0000\u0128\u0129\u0005\u0016\u0000\u0000\u0129\u012b\u0006"+
		"\u000b\uffff\uffff\u0000\u012a\u011d\u0001\u0000\u0000\u0000\u012a\u0128"+
		"\u0001\u0000\u0000\u0000\u012b\u012d\u0001\u0000\u0000\u0000\u012c\u011c"+
		"\u0001\u0000\u0000\u0000\u012c\u012d\u0001\u0000\u0000\u0000\u012d\u0017"+
		"\u0001\u0000\u0000\u0000\u012e\u012f\u0003\u001c\u000e\u0000\u012f\u0130"+
		"\u0006\f\uffff\uffff\u0000\u0130\u013c\u0001\u0000\u0000\u0000\u0131\u0132"+
		"\u0003\u001a\r\u0000\u0132\u0133\u0006\f\uffff\uffff\u0000\u0133\u0139"+
		"\u0001\u0000\u0000\u0000\u0134\u0135\u0003\u001a\r\u0000\u0135\u0136\u0006"+
		"\f\uffff\uffff\u0000\u0136\u0138\u0001\u0000\u0000\u0000\u0137\u0134\u0001"+
		"\u0000\u0000\u0000\u0138\u013b\u0001\u0000\u0000\u0000\u0139\u0137\u0001"+
		"\u0000\u0000\u0000\u0139\u013a\u0001\u0000\u0000\u0000\u013a\u013d\u0001"+
		"\u0000\u0000\u0000\u013b\u0139\u0001\u0000\u0000\u0000\u013c\u0131\u0001"+
		"\u0000\u0000\u0000\u013c\u013d\u0001\u0000\u0000\u0000\u013d\u014a\u0001"+
		"\u0000\u0000\u0000\u013e\u013f\u0003\u001a\r\u0000\u013f\u0140\u0006\f"+
		"\uffff\uffff\u0000\u0140\u0146\u0001\u0000\u0000\u0000\u0141\u0142\u0003"+
		"\u001a\r\u0000\u0142\u0143\u0006\f\uffff\uffff\u0000\u0143\u0145\u0001"+
		"\u0000\u0000\u0000\u0144\u0141\u0001\u0000\u0000\u0000\u0145\u0148\u0001"+
		"\u0000\u0000\u0000\u0146\u0144\u0001\u0000\u0000\u0000\u0146\u0147\u0001"+
		"\u0000\u0000\u0000\u0147\u014a\u0001\u0000\u0000\u0000\u0148\u0146\u0001"+
		"\u0000\u0000\u0000\u0149\u012e\u0001\u0000\u0000\u0000\u0149\u013e\u0001"+
		"\u0000\u0000\u0000\u014a\u0019\u0001\u0000\u0000\u0000\u014b\u014c\u0006"+
		"\r\uffff\uffff\u0000\u014c\u014d\u0005\t\u0000\u0000\u014d\u014e\u0003"+
		" \u0010\u0000\u014e\u014f\u0006\r\uffff\uffff\u0000\u014f\u0156\u0001"+
		"\u0000\u0000\u0000\u0150\u0151\u0005\u0007\u0000\u0000\u0151\u0152\u0003"+
		" \u0010\u0000\u0152\u0153\u0006\r\uffff\uffff\u0000\u0153\u0155\u0001"+
		"\u0000\u0000\u0000\u0154\u0150\u0001\u0000\u0000\u0000\u0155\u0158\u0001"+
		"\u0000\u0000\u0000\u0156\u0154\u0001\u0000\u0000\u0000\u0156\u0157\u0001"+
		"\u0000\u0000\u0000\u0157\u0159\u0001\u0000\u0000\u0000\u0158\u0156\u0001"+
		"\u0000\u0000\u0000\u0159\u015c\u0005\r\u0000\u0000\u015a\u015b\u0005\u0016"+
		"\u0000\u0000\u015b\u015d\u0006\r\uffff\uffff\u0000\u015c\u015a\u0001\u0000"+
		"\u0000\u0000\u015c\u015d\u0001\u0000\u0000\u0000\u015d\u001b\u0001\u0000"+
		"\u0000\u0000\u015e\u015f\u0003 \u0010\u0000\u015f\u0160\u0006\u000e\uffff"+
		"\uffff\u0000\u0160\u016b\u0001\u0000\u0000\u0000\u0161\u0162\u0003\u001e"+
		"\u000f\u0000\u0162\u0168\u0006\u000e\uffff\uffff\u0000\u0163\u0164\u0003"+
		"\u001e\u000f\u0000\u0164\u0165\u0006\u000e\uffff\uffff\u0000\u0165\u0167"+
		"\u0001\u0000\u0000\u0000\u0166\u0163\u0001\u0000\u0000\u0000\u0167\u016a"+
		"\u0001\u0000\u0000\u0000\u0168\u0166\u0001\u0000\u0000\u0000\u0168\u0169"+
		"\u0001\u0000\u0000\u0000\u0169\u016c\u0001\u0000\u0000\u0000\u016a\u0168"+
		"\u0001\u0000\u0000\u0000\u016b\u0161\u0001\u0000\u0000\u0000\u016b\u016c"+
		"\u0001\u0000\u0000\u0000\u016c\u0179\u0001\u0000\u0000\u0000\u016d\u016e"+
		"\u0003\u001e\u000f\u0000\u016e\u016f\u0006\u000e\uffff\uffff\u0000\u016f"+
		"\u0175\u0001\u0000\u0000\u0000\u0170\u0171\u0003\u001e\u000f\u0000\u0171"+
		"\u0172\u0006\u000e\uffff\uffff\u0000\u0172\u0174\u0001\u0000\u0000\u0000"+
		"\u0173\u0170\u0001\u0000\u0000\u0000\u0174\u0177\u0001\u0000\u0000\u0000"+
		"\u0175\u0173\u0001\u0000\u0000\u0000\u0175\u0176\u0001\u0000\u0000\u0000"+
		"\u0176\u0179\u0001\u0000\u0000\u0000\u0177\u0175\u0001\u0000\u0000\u0000"+
		"\u0178\u015e\u0001\u0000\u0000\u0000\u0178\u016d\u0001\u0000\u0000\u0000"+
		"\u0179\u001d\u0001\u0000\u0000\u0000\u017a\u017b\u0006\u000f\uffff\uffff"+
		"\u0000\u017b\u017c\u0005\n\u0000\u0000\u017c\u017d\u0003 \u0010\u0000"+
		"\u017d\u017e\u0006\u000f\uffff\uffff\u0000\u017e\u0185\u0001\u0000\u0000"+
		"\u0000\u017f\u0180\u0005\b\u0000\u0000\u0180\u0181\u0003 \u0010\u0000"+
		"\u0181\u0182\u0006\u000f\uffff\uffff\u0000\u0182\u0184\u0001\u0000\u0000"+
		"\u0000\u0183\u017f\u0001\u0000\u0000\u0000\u0184\u0187\u0001\u0000\u0000"+
		"\u0000\u0185\u0183\u0001\u0000\u0000\u0000\u0185\u0186\u0001\u0000\u0000"+
		"\u0000\u0186\u0188\u0001\u0000\u0000\u0000\u0187\u0185\u0001\u0000\u0000"+
		"\u0000\u0188\u018b\u0005\r\u0000\u0000\u0189\u018a\u0005\u0016\u0000\u0000"+
		"\u018a\u018c\u0006\u000f\uffff\uffff\u0000\u018b\u0189\u0001\u0000\u0000"+
		"\u0000\u018b\u018c\u0001\u0000\u0000\u0000\u018c\u001f\u0001\u0000\u0000"+
		"\u0000\u018d\u018e\u0003\"\u0011\u0000\u018e\u0195\u0006\u0010\uffff\uffff"+
		"\u0000\u018f\u0190\u0005\u0019\u0000\u0000\u0190\u0191\u0003\"\u0011\u0000"+
		"\u0191\u0192\u0006\u0010\uffff\uffff\u0000\u0192\u0194\u0001\u0000\u0000"+
		"\u0000\u0193\u018f\u0001\u0000\u0000\u0000\u0194\u0197\u0001\u0000\u0000"+
		"\u0000\u0195\u0193\u0001\u0000\u0000\u0000\u0195\u0196\u0001\u0000\u0000"+
		"\u0000\u0196!\u0001\u0000\u0000\u0000\u0197\u0195\u0001\u0000\u0000\u0000"+
		"\u0198\u0199\u0003*\u0015\u0000\u0199\u01a0\u0006\u0011\uffff\uffff\u0000"+
		"\u019a\u019b\u0005\u001a\u0000\u0000\u019b\u019c\u0003*\u0015\u0000\u019c"+
		"\u019d\u0006\u0011\uffff\uffff\u0000\u019d\u019f\u0001\u0000\u0000\u0000"+
		"\u019e\u019a\u0001\u0000\u0000\u0000\u019f\u01a2\u0001\u0000\u0000\u0000"+
		"\u01a0\u019e\u0001\u0000\u0000\u0000\u01a0\u01a1\u0001\u0000\u0000\u0000"+
		"\u01a1#\u0001\u0000\u0000\u0000\u01a2\u01a0\u0001\u0000\u0000\u0000\u01a3"+
		"\u01a4\u0005\u001c\u0000\u0000\u01a4\u01a5\u0003\u0004\u0002\u0000\u01a5"+
		"\u01a6\u0005\u001d\u0000\u0000\u01a6\u01a7\u0006\u0012\uffff\uffff\u0000"+
		"\u01a7%\u0001\u0000\u0000\u0000\u01a8\u01a9\u0005\u0004\u0000\u0000\u01a9"+
		"\u01aa\u0003*\u0015\u0000\u01aa\u01ab\u0006\u0013\uffff\uffff\u0000\u01ab"+
		"\'\u0001\u0000\u0000\u0000\u01ac\u01ad\u0005\u0015\u0000\u0000\u01ad\u01ae"+
		"\u0003*\u0015\u0000\u01ae\u01af\u0006\u0014\uffff\uffff\u0000\u01af)\u0001"+
		"\u0000\u0000\u0000\u01b0\u01b1\u0003$\u0012\u0000\u01b1\u01b2\u0006\u0015"+
		"\uffff\uffff\u0000\u01b2\u01ce\u0001\u0000\u0000\u0000\u01b3\u01b4\u0003"+
		"4\u001a\u0000\u01b4\u01b5\u0006\u0015\uffff\uffff\u0000\u01b5\u01ce\u0001"+
		"\u0000\u0000\u0000\u01b6\u01b7\u0003\u001e\u000f\u0000\u01b7\u01b8\u0006"+
		"\u0015\uffff\uffff\u0000\u01b8\u01ce\u0001\u0000\u0000\u0000\u01b9\u01ba"+
		"\u0003\u001a\r\u0000\u01ba\u01bb\u0006\u0015\uffff\uffff\u0000\u01bb\u01ce"+
		"\u0001\u0000\u0000\u0000\u01bc\u01bd\u0005\u0016\u0000\u0000\u01bd\u01ce"+
		"\u0006\u0015\uffff\uffff\u0000\u01be\u01bf\u00032\u0019\u0000\u01bf\u01c0"+
		"\u0006\u0015\uffff\uffff\u0000\u01c0\u01ce\u0001\u0000\u0000\u0000\u01c1"+
		"\u01c2\u0003&\u0013\u0000\u01c2\u01c3\u0006\u0015\uffff\uffff\u0000\u01c3"+
		"\u01ce\u0001\u0000\u0000\u0000\u01c4\u01c5\u0003(\u0014\u0000\u01c5\u01c6"+
		"\u0006\u0015\uffff\uffff\u0000\u01c6\u01ce\u0001\u0000\u0000\u0000\u01c7"+
		"\u01ca\u0005\u0014\u0000\u0000\u01c8\u01c9\u0005\"\u0000\u0000\u01c9\u01cb"+
		"\u0006\u0015\uffff\uffff\u0000\u01ca\u01c8\u0001\u0000\u0000\u0000\u01ca"+
		"\u01cb\u0001\u0000\u0000\u0000\u01cb\u01cc\u0001\u0000\u0000\u0000\u01cc"+
		"\u01ce\u0006\u0015\uffff\uffff\u0000\u01cd\u01b0\u0001\u0000\u0000\u0000"+
		"\u01cd\u01b3\u0001\u0000\u0000\u0000\u01cd\u01b6\u0001\u0000\u0000\u0000"+
		"\u01cd\u01b9\u0001\u0000\u0000\u0000\u01cd\u01bc\u0001\u0000\u0000\u0000"+
		"\u01cd\u01be\u0001\u0000\u0000\u0000\u01cd\u01c1\u0001\u0000\u0000\u0000"+
		"\u01cd\u01c4\u0001\u0000\u0000\u0000\u01cd\u01c7\u0001\u0000\u0000\u0000"+
		"\u01ce+\u0001\u0000\u0000\u0000\u01cf\u01d0\u0005#\u0000\u0000\u01d0\u01d4"+
		"\u0006\u0016\uffff\uffff\u0000\u01d1\u01d2\u0005\u0014\u0000\u0000\u01d2"+
		"\u01d4\u0006\u0016\uffff\uffff\u0000\u01d3\u01cf\u0001\u0000\u0000\u0000"+
		"\u01d3\u01d1\u0001\u0000\u0000\u0000\u01d4-\u0001\u0000\u0000\u0000\u01d5"+
		"\u01e2\u0006\u0017\uffff\uffff\u0000\u01d6\u01d7\u0005\"\u0000\u0000\u01d7"+
		"\u01dd\u0006\u0017\uffff\uffff\u0000\u01d8\u01d9\u0005\u0003\u0000\u0000"+
		"\u01d9\u01da\u0005\"\u0000\u0000\u01da\u01dc\u0006\u0017\uffff\uffff\u0000"+
		"\u01db\u01d8\u0001\u0000\u0000\u0000\u01dc\u01df\u0001\u0000\u0000\u0000"+
		"\u01dd\u01db\u0001\u0000\u0000\u0000\u01dd\u01de\u0001\u0000\u0000\u0000"+
		"\u01de\u01e3\u0001\u0000\u0000\u0000\u01df\u01dd\u0001\u0000\u0000\u0000"+
		"\u01e0\u01e1\u0005!\u0000\u0000\u01e1\u01e3\u0006\u0017\uffff\uffff\u0000"+
		"\u01e2\u01d6\u0001\u0000\u0000\u0000\u01e2\u01e0\u0001\u0000\u0000\u0000"+
		"\u01e3/\u0001\u0000\u0000\u0000\u01e4\u01e5\u0006\u0018\uffff\uffff\u0000"+
		"\u01e5\u01e6\u0005\u001c\u0000\u0000\u01e6\u01e7\u0003.\u0017\u0000\u01e7"+
		"\u01ee\u0006\u0018\uffff\uffff\u0000\u01e8\u01e9\u0005\u0012\u0000\u0000"+
		"\u01e9\u01ea\u0003.\u0017\u0000\u01ea\u01eb\u0006\u0018\uffff\uffff\u0000"+
		"\u01eb\u01ed\u0001\u0000\u0000\u0000\u01ec\u01e8\u0001\u0000\u0000\u0000"+
		"\u01ed\u01f0\u0001\u0000\u0000\u0000\u01ee\u01ec\u0001\u0000\u0000\u0000"+
		"\u01ee\u01ef\u0001\u0000\u0000\u0000\u01ef\u01f1\u0001\u0000\u0000\u0000"+
		"\u01f0\u01ee\u0001\u0000\u0000\u0000\u01f1\u01f2\u0005\u001d\u0000\u0000"+
		"\u01f21\u0001\u0000\u0000\u0000\u01f3\u01f4\u0006\u0019\uffff\uffff\u0000"+
		"\u01f4\u01f5\u0003.\u0017\u0000\u01f5\u01f6\u0005\u0010\u0000\u0000\u01f6"+
		"\u01fa\u0006\u0019\uffff\uffff\u0000\u01f7\u01f8\u0005\"\u0000\u0000\u01f8"+
		"\u01f9\u0005\u0010\u0000\u0000\u01f9\u01fb\u0006\u0019\uffff\uffff\u0000"+
		"\u01fa\u01f7\u0001\u0000\u0000\u0000\u01fa\u01fb\u0001\u0000\u0000\u0000"+
		"\u01fb\u0201\u0001\u0000\u0000\u0000\u01fc\u01fd\u0005\u0014\u0000\u0000"+
		"\u01fd\u0202\u0006\u0019\uffff\uffff\u0000\u01fe\u01ff\u0003.\u0017\u0000"+
		"\u01ff\u0200\u0006\u0019\uffff\uffff\u0000\u0200\u0202\u0001\u0000\u0000"+
		"\u0000\u0201\u01fc\u0001\u0000\u0000\u0000\u0201\u01fe\u0001\u0000\u0000"+
		"\u0000\u02023\u0001\u0000\u0000\u0000\u0203\u0212\u0006\u001a\uffff\uffff"+
		"\u0000\u0204\u0205\u0005\u0013\u0000\u0000\u0205\u0210\u0006\u001a\uffff"+
		"\uffff\u0000\u0206\u0207\u0003,\u0016\u0000\u0207\u020c\u0006\u001a\uffff"+
		"\uffff\u0000\u0208\u0209\u0005\u0011\u0000\u0000\u0209\u020a\u0003,\u0016"+
		"\u0000\u020a\u020b\u0006\u001a\uffff\uffff\u0000\u020b\u020d\u0001\u0000"+
		"\u0000\u0000\u020c\u0208\u0001\u0000\u0000\u0000\u020c\u020d\u0001\u0000"+
		"\u0000\u0000\u020d\u020e\u0001\u0000\u0000\u0000\u020e\u020f\u0005\u0013"+
		"\u0000\u0000\u020f\u0211\u0001\u0000\u0000\u0000\u0210\u0206\u0001\u0000"+
		"\u0000\u0000\u0210\u0211\u0001\u0000\u0000\u0000\u0211\u0213\u0001\u0000"+
		"\u0000\u0000\u0212\u0204\u0001\u0000\u0000\u0000\u0212\u0213\u0001\u0000"+
		"\u0000\u0000\u0213\u0223\u0001\u0000\u0000\u0000\u0214\u0215\u0005\"\u0000"+
		"\u0000\u0215\u0224\u0006\u001a\uffff\uffff\u0000\u0216\u0217\u0005\u001e"+
		"\u0000\u0000\u0217\u0218\u0005\"\u0000\u0000\u0218\u021e\u0006\u001a\uffff"+
		"\uffff\u0000\u0219\u021a\u0005\u0012\u0000\u0000\u021a\u021b\u0005\"\u0000"+
		"\u0000\u021b\u021d\u0006\u001a\uffff\uffff\u0000\u021c\u0219\u0001\u0000"+
		"\u0000\u0000\u021d\u0220\u0001\u0000\u0000\u0000\u021e\u021c\u0001\u0000"+
		"\u0000\u0000\u021e\u021f\u0001\u0000\u0000\u0000\u021f\u0221\u0001\u0000"+
		"\u0000\u0000\u0220\u021e\u0001\u0000\u0000\u0000\u0221\u0224\u0005\u001f"+
		"\u0000\u0000\u0222\u0224\u0005\u001b\u0000\u0000\u0223\u0214\u0001\u0000"+
		"\u0000\u0000\u0223\u0216\u0001\u0000\u0000\u0000\u0223\u0222\u0001\u0000"+
		"\u0000\u0000\u0224\u0225\u0001\u0000\u0000\u0000\u0225\u0228\u0005\u001c"+
		"\u0000\u0000\u0226\u0227\u0005\u001b\u0000\u0000\u0227\u0229\u0006\u001a"+
		"\uffff\uffff\u0000\u0228\u0226\u0001\u0000\u0000\u0000\u0228\u0229\u0001"+
		"\u0000\u0000\u0000\u0229\u0257\u0001\u0000\u0000\u0000\u022a\u022b\u0003"+
		"\u0004\u0002\u0000\u022b\u022c\u0006\u001a\uffff\uffff\u0000\u022c\u023a"+
		"\u0001\u0000\u0000\u0000\u022d\u022e\u0005\u0004\u0000\u0000\u022e\u022f"+
		"\u0003.\u0017\u0000\u022f\u0230\u0006\u001a\uffff\uffff\u0000\u0230\u0235"+
		"\u0001\u0000\u0000\u0000\u0231\u0232\u0003.\u0017\u0000\u0232\u0233\u0006"+
		"\u001a\uffff\uffff\u0000\u0233\u0235\u0001\u0000\u0000\u0000\u0234\u022d"+
		"\u0001\u0000\u0000\u0000\u0234\u0231\u0001\u0000\u0000\u0000\u0235\u023a"+
		"\u0001\u0000\u0000\u0000\u0236\u0237\u00030\u0018\u0000\u0237\u0238\u0006"+
		"\u001a\uffff\uffff\u0000\u0238\u023a\u0001\u0000\u0000\u0000\u0239\u022a"+
		"\u0001\u0000\u0000\u0000\u0239\u0234\u0001\u0000\u0000\u0000\u0239\u0236"+
		"\u0001\u0000\u0000\u0000\u023a\u024f\u0001\u0000\u0000\u0000\u023b\u024b"+
		"\u0005\u0012\u0000\u0000\u023c\u023d\u0003\u0004\u0002\u0000\u023d\u023e"+
		"\u0006\u001a\uffff\uffff\u0000\u023e\u024c\u0001\u0000\u0000\u0000\u023f"+
		"\u0240\u0005\u0004\u0000\u0000\u0240\u0241\u0003.\u0017\u0000\u0241\u0242"+
		"\u0006\u001a\uffff\uffff\u0000\u0242\u0247\u0001\u0000\u0000\u0000\u0243"+
		"\u0244\u0003.\u0017\u0000\u0244\u0245\u0006\u001a\uffff\uffff\u0000\u0245"+
		"\u0247\u0001\u0000\u0000\u0000\u0246\u023f\u0001\u0000\u0000\u0000\u0246"+
		"\u0243\u0001\u0000\u0000\u0000\u0247\u024c\u0001\u0000\u0000\u0000\u0248"+
		"\u0249\u00030\u0018\u0000\u0249\u024a\u0006\u001a\uffff\uffff\u0000\u024a"+
		"\u024c\u0001\u0000\u0000\u0000\u024b\u023c\u0001\u0000\u0000\u0000\u024b"+
		"\u0246\u0001\u0000\u0000\u0000\u024b\u0248\u0001\u0000\u0000\u0000\u024c"+
		"\u024e\u0001\u0000\u0000\u0000\u024d\u023b\u0001\u0000\u0000\u0000\u024e"+
		"\u0251\u0001\u0000\u0000\u0000\u024f\u024d\u0001\u0000\u0000\u0000\u024f"+
		"\u0250\u0001\u0000\u0000\u0000\u0250\u0258\u0001\u0000\u0000\u0000\u0251"+
		"\u024f\u0001\u0000\u0000\u0000\u0252\u0253\u0003.\u0017\u0000\u0253\u0254"+
		"\u0005\u0015\u0000\u0000\u0254\u0255\u0005\"\u0000\u0000\u0255\u0256\u0006"+
		"\u001a\uffff\uffff\u0000\u0256\u0258\u0001\u0000\u0000\u0000\u0257\u0239"+
		"\u0001\u0000\u0000\u0000\u0257\u0252\u0001\u0000\u0000\u0000\u0257\u0258"+
		"\u0001\u0000\u0000\u0000\u0258\u0259\u0001\u0000\u0000\u0000\u0259\u025a"+
		"\u0005\u001d\u0000\u0000\u025a5\u0001\u0000\u0000\u0000BACOQT\\fnx\u0083"+
		"\u008f\u0097\u00a2\u00a8\u00b3\u00bb\u00c6\u00cc\u00d7\u00d9\u00df\u00ea"+
		"\u00ec\u00f2\u00fc\u0107\u010d\u010f\u0119\u0124\u012a\u012c\u0139\u013c"+
		"\u0146\u0149\u0156\u015c\u0168\u016b\u0175\u0178\u0185\u018b\u0195\u01a0"+
		"\u01ca\u01cd\u01d3\u01dd\u01e2\u01ee\u01fa\u0201\u020c\u0210\u0212\u021e"+
		"\u0223\u0228\u0234\u0239\u0246\u024b\u024f\u0257";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}