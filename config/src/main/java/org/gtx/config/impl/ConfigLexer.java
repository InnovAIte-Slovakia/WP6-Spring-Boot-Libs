// Generated from /config/src/main/java/org/gtx/config/impl/Config.g4 by ANTLR 4.10.1
package org.gtx.config.impl;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.LexerATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast"})
public class ConfigLexer extends Lexer {
	static { RuntimeMetaData.checkVersion("4.10.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		DOBLE_DOT=1, SEPARATOR=2, ARRAY_START=3, ARRAY_END=4, FUNC_START=5, FUNC_END=6, 
		NODE_START=7, NODE_END=8, EQ=9, COMMA=10, STR=11, NAME=12, LINE_COMMENT=13, 
		COMMENT=14, WS=15;
	public static String[] channelNames = {
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN"
	};

	public static String[] modeNames = {
		"DEFAULT_MODE"
	};

	private static String[] makeRuleNames() {
		return new String[] {
			"DOBLE_DOT", "SEPARATOR", "ARRAY_START", "ARRAY_END", "FUNC_START", "FUNC_END", 
			"NODE_START", "NODE_END", "EQ", "COMMA", "STR", "NAME", "LINE_COMMENT", 
			"COMMENT", "WS"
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


	public ConfigLexer(CharStream input) {
		super(input);
		_interp = new LexerATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@Override
	public String getGrammarFileName() { return "Config.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public String[] getChannelNames() { return channelNames; }

	@Override
	public String[] getModeNames() { return modeNames; }

	@Override
	public ATN getATN() { return _ATN; }

	public static final String _serializedATN =
		"\u0004\u0000\u000fu\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002\u0001"+
		"\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004"+
		"\u0007\u0004\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007"+
		"\u0007\u0007\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b"+
		"\u0007\u000b\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0001"+
		"\u0000\u0001\u0000\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001"+
		"\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0001"+
		"\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\b\u0001\b\u0001\t\u0001"+
		"\t\u0001\n\u0001\n\u0001\n\u0001\n\u0005\n8\b\n\n\n\f\n;\t\n\u0001\n\u0001"+
		"\n\u0001\n\u0001\n\u0001\n\u0005\nB\b\n\n\n\f\nE\t\n\u0001\n\u0003\nH"+
		"\b\n\u0001\u000b\u0004\u000bK\b\u000b\u000b\u000b\f\u000bL\u0001\f\u0001"+
		"\f\u0001\f\u0001\f\u0005\fS\b\f\n\f\f\fV\t\f\u0001\f\u0003\fY\b\f\u0001"+
		"\f\u0001\f\u0003\f]\b\f\u0001\f\u0001\f\u0001\r\u0001\r\u0001\r\u0001"+
		"\r\u0005\re\b\r\n\r\f\rh\t\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001"+
		"\u000e\u0004\u000ep\b\u000e\u000b\u000e\f\u000eq\u0001\u000e\u0001\u000e"+
		"\u0002Tf\u0000\u000f\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t"+
		"\u0005\u000b\u0006\r\u0007\u000f\b\u0011\t\u0013\n\u0015\u000b\u0017\f"+
		"\u0019\r\u001b\u000e\u001d\u000f\u0001\u0000\u0005\u0003\u0000##%%./\u0002"+
		"\u0000\"\"\\\\\u0002\u0000\'\'\\\\\u0007\u0000$$++--09AZ__az\u0003\u0000"+
		"\t\n\r\r  \u007f\u0000\u0001\u0001\u0000\u0000\u0000\u0000\u0003\u0001"+
		"\u0000\u0000\u0000\u0000\u0005\u0001\u0000\u0000\u0000\u0000\u0007\u0001"+
		"\u0000\u0000\u0000\u0000\t\u0001\u0000\u0000\u0000\u0000\u000b\u0001\u0000"+
		"\u0000\u0000\u0000\r\u0001\u0000\u0000\u0000\u0000\u000f\u0001\u0000\u0000"+
		"\u0000\u0000\u0011\u0001\u0000\u0000\u0000\u0000\u0013\u0001\u0000\u0000"+
		"\u0000\u0000\u0015\u0001\u0000\u0000\u0000\u0000\u0017\u0001\u0000\u0000"+
		"\u0000\u0000\u0019\u0001\u0000\u0000\u0000\u0000\u001b\u0001\u0000\u0000"+
		"\u0000\u0000\u001d\u0001\u0000\u0000\u0000\u0001\u001f\u0001\u0000\u0000"+
		"\u0000\u0003!\u0001\u0000\u0000\u0000\u0005#\u0001\u0000\u0000\u0000\u0007"+
		"%\u0001\u0000\u0000\u0000\t\'\u0001\u0000\u0000\u0000\u000b)\u0001\u0000"+
		"\u0000\u0000\r+\u0001\u0000\u0000\u0000\u000f-\u0001\u0000\u0000\u0000"+
		"\u0011/\u0001\u0000\u0000\u0000\u00131\u0001\u0000\u0000\u0000\u0015G"+
		"\u0001\u0000\u0000\u0000\u0017J\u0001\u0000\u0000\u0000\u0019N\u0001\u0000"+
		"\u0000\u0000\u001b`\u0001\u0000\u0000\u0000\u001do\u0001\u0000\u0000\u0000"+
		"\u001f \u0005:\u0000\u0000 \u0002\u0001\u0000\u0000\u0000!\"\u0007\u0000"+
		"\u0000\u0000\"\u0004\u0001\u0000\u0000\u0000#$\u0005[\u0000\u0000$\u0006"+
		"\u0001\u0000\u0000\u0000%&\u0005]\u0000\u0000&\b\u0001\u0000\u0000\u0000"+
		"\'(\u0005(\u0000\u0000(\n\u0001\u0000\u0000\u0000)*\u0005)\u0000\u0000"+
		"*\f\u0001\u0000\u0000\u0000+,\u0005{\u0000\u0000,\u000e\u0001\u0000\u0000"+
		"\u0000-.\u0005}\u0000\u0000.\u0010\u0001\u0000\u0000\u0000/0\u0005=\u0000"+
		"\u00000\u0012\u0001\u0000\u0000\u000012\u0005,\u0000\u00002\u0014\u0001"+
		"\u0000\u0000\u000039\u0005\"\u0000\u000045\u0005\\\u0000\u000058\u0007"+
		"\u0001\u0000\u000068\b\u0001\u0000\u000074\u0001\u0000\u0000\u000076\u0001"+
		"\u0000\u0000\u00008;\u0001\u0000\u0000\u000097\u0001\u0000\u0000\u0000"+
		"9:\u0001\u0000\u0000\u0000:<\u0001\u0000\u0000\u0000;9\u0001\u0000\u0000"+
		"\u0000<H\u0005\"\u0000\u0000=C\u0005\'\u0000\u0000>?\u0005\\\u0000\u0000"+
		"?B\u0007\u0002\u0000\u0000@B\b\u0002\u0000\u0000A>\u0001\u0000\u0000\u0000"+
		"A@\u0001\u0000\u0000\u0000BE\u0001\u0000\u0000\u0000CA\u0001\u0000\u0000"+
		"\u0000CD\u0001\u0000\u0000\u0000DF\u0001\u0000\u0000\u0000EC\u0001\u0000"+
		"\u0000\u0000FH\u0005\'\u0000\u0000G3\u0001\u0000\u0000\u0000G=\u0001\u0000"+
		"\u0000\u0000H\u0016\u0001\u0000\u0000\u0000IK\u0007\u0003\u0000\u0000"+
		"JI\u0001\u0000\u0000\u0000KL\u0001\u0000\u0000\u0000LJ\u0001\u0000\u0000"+
		"\u0000LM\u0001\u0000\u0000\u0000M\u0018\u0001\u0000\u0000\u0000NO\u0005"+
		"/\u0000\u0000OP\u0005/\u0000\u0000PT\u0001\u0000\u0000\u0000QS\t\u0000"+
		"\u0000\u0000RQ\u0001\u0000\u0000\u0000SV\u0001\u0000\u0000\u0000TU\u0001"+
		"\u0000\u0000\u0000TR\u0001\u0000\u0000\u0000U\\\u0001\u0000\u0000\u0000"+
		"VT\u0001\u0000\u0000\u0000WY\u0005\r\u0000\u0000XW\u0001\u0000\u0000\u0000"+
		"XY\u0001\u0000\u0000\u0000YZ\u0001\u0000\u0000\u0000Z]\u0005\n\u0000\u0000"+
		"[]\u0005\u0000\u0000\u0001\\X\u0001\u0000\u0000\u0000\\[\u0001\u0000\u0000"+
		"\u0000]^\u0001\u0000\u0000\u0000^_\u0006\f\u0000\u0000_\u001a\u0001\u0000"+
		"\u0000\u0000`a\u0005/\u0000\u0000ab\u0005*\u0000\u0000bf\u0001\u0000\u0000"+
		"\u0000ce\t\u0000\u0000\u0000dc\u0001\u0000\u0000\u0000eh\u0001\u0000\u0000"+
		"\u0000fg\u0001\u0000\u0000\u0000fd\u0001\u0000\u0000\u0000gi\u0001\u0000"+
		"\u0000\u0000hf\u0001\u0000\u0000\u0000ij\u0005*\u0000\u0000jk\u0005/\u0000"+
		"\u0000kl\u0001\u0000\u0000\u0000lm\u0006\r\u0000\u0000m\u001c\u0001\u0000"+
		"\u0000\u0000np\u0007\u0004\u0000\u0000on\u0001\u0000\u0000\u0000pq\u0001"+
		"\u0000\u0000\u0000qo\u0001\u0000\u0000\u0000qr\u0001\u0000\u0000\u0000"+
		"rs\u0001\u0000\u0000\u0000st\u0006\u000e\u0000\u0000t\u001e\u0001\u0000"+
		"\u0000\u0000\f\u000079ACGLTX\\fq\u0001\u0006\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}