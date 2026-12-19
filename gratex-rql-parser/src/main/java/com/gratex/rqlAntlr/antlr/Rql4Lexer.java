// Generated from /gratex-rql-parser/src/main/java/com/gratex/rqlAntlr/antlr/Rql4.g4 by ANTLR 4.13.2
package com.gratex.rqlAntlr.antlr;

        import com.gratex.rqlAntlr.model.*;
	import com.gratex.rqlAntlr.model.impl.*;

import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.misc.*;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class Rql4Lexer extends Lexer {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		TOKEN_NEROVNE=1, TOKEN_MENSIEROVNE=2, TOKEN_VEDCIEROVNE=3, TOKEN_OR=4, 
		TOKEN_AND=5, TOKEN_DOUBLEDOT=6, TOKEN_CARKA=7, TOKEN_MENSIE=8, TOKEN_VEDCIE=9, 
		TOKEN_ROVNE=10, TOKEN_ZS=11, TOKEN_ZE=12, NAME=13, NAME_ONE_N=14;
	public static String[] channelNames = {
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN"
	};

	public static String[] modeNames = {
		"DEFAULT_MODE"
	};

	private static String[] makeRuleNames() {
		return new String[] {
			"TOKEN_NEROVNE", "TOKEN_MENSIEROVNE", "TOKEN_VEDCIEROVNE", "TOKEN_OR", 
			"TOKEN_AND", "TOKEN_DOUBLEDOT", "TOKEN_CARKA", "TOKEN_MENSIE", "TOKEN_VEDCIE", 
			"TOKEN_ROVNE", "TOKEN_ZS", "TOKEN_ZE", "NAME", "NAME_ONE_N"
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


	public Rql4Lexer(CharStream input) {
		super(input);
		_interp = new LexerATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@Override
	public String getGrammarFileName() { return "Rql4.g4"; }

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
		"\u0004\u0000\u000eB\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002\u0001"+
		"\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004"+
		"\u0007\u0004\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007"+
		"\u0007\u0007\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b"+
		"\u0007\u000b\u0002\f\u0007\f\u0002\r\u0007\r\u0001\u0000\u0001\u0000\u0001"+
		"\u0000\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001"+
		"\u0002\u0001\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0005\u0001"+
		"\u0005\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\b\u0001\b"+
		"\u0001\t\u0001\t\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0001\f\u0004"+
		"\f:\b\f\u000b\f\f\f;\u0001\r\u0004\r?\b\r\u000b\r\f\r@\u0000\u0000\u000e"+
		"\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t\u0005\u000b\u0006\r"+
		"\u0007\u000f\b\u0011\t\u0013\n\u0015\u000b\u0017\f\u0019\r\u001b\u000e"+
		"\u0001\u0000\u0002\u0002\u0000AZaz\u0006\u0000&&(),,::<>||C\u0000\u0001"+
		"\u0001\u0000\u0000\u0000\u0000\u0003\u0001\u0000\u0000\u0000\u0000\u0005"+
		"\u0001\u0000\u0000\u0000\u0000\u0007\u0001\u0000\u0000\u0000\u0000\t\u0001"+
		"\u0000\u0000\u0000\u0000\u000b\u0001\u0000\u0000\u0000\u0000\r\u0001\u0000"+
		"\u0000\u0000\u0000\u000f\u0001\u0000\u0000\u0000\u0000\u0011\u0001\u0000"+
		"\u0000\u0000\u0000\u0013\u0001\u0000\u0000\u0000\u0000\u0015\u0001\u0000"+
		"\u0000\u0000\u0000\u0017\u0001\u0000\u0000\u0000\u0000\u0019\u0001\u0000"+
		"\u0000\u0000\u0000\u001b\u0001\u0000\u0000\u0000\u0001\u001d\u0001\u0000"+
		"\u0000\u0000\u0003 \u0001\u0000\u0000\u0000\u0005#\u0001\u0000\u0000\u0000"+
		"\u0007&\u0001\u0000\u0000\u0000\t(\u0001\u0000\u0000\u0000\u000b*\u0001"+
		"\u0000\u0000\u0000\r,\u0001\u0000\u0000\u0000\u000f.\u0001\u0000\u0000"+
		"\u0000\u00110\u0001\u0000\u0000\u0000\u00132\u0001\u0000\u0000\u0000\u0015"+
		"4\u0001\u0000\u0000\u0000\u00176\u0001\u0000\u0000\u0000\u00199\u0001"+
		"\u0000\u0000\u0000\u001b>\u0001\u0000\u0000\u0000\u001d\u001e\u0005<\u0000"+
		"\u0000\u001e\u001f\u0005>\u0000\u0000\u001f\u0002\u0001\u0000\u0000\u0000"+
		" !\u0005<\u0000\u0000!\"\u0005=\u0000\u0000\"\u0004\u0001\u0000\u0000"+
		"\u0000#$\u0005>\u0000\u0000$%\u0005=\u0000\u0000%\u0006\u0001\u0000\u0000"+
		"\u0000&\'\u0005|\u0000\u0000\'\b\u0001\u0000\u0000\u0000()\u0005&\u0000"+
		"\u0000)\n\u0001\u0000\u0000\u0000*+\u0005:\u0000\u0000+\f\u0001\u0000"+
		"\u0000\u0000,-\u0005,\u0000\u0000-\u000e\u0001\u0000\u0000\u0000./\u0005"+
		"<\u0000\u0000/\u0010\u0001\u0000\u0000\u000001\u0005>\u0000\u00001\u0012"+
		"\u0001\u0000\u0000\u000023\u0005=\u0000\u00003\u0014\u0001\u0000\u0000"+
		"\u000045\u0005(\u0000\u00005\u0016\u0001\u0000\u0000\u000067\u0005)\u0000"+
		"\u00007\u0018\u0001\u0000\u0000\u00008:\u0007\u0000\u0000\u000098\u0001"+
		"\u0000\u0000\u0000:;\u0001\u0000\u0000\u0000;9\u0001\u0000\u0000\u0000"+
		";<\u0001\u0000\u0000\u0000<\u001a\u0001\u0000\u0000\u0000=?\b\u0001\u0000"+
		"\u0000>=\u0001\u0000\u0000\u0000?@\u0001\u0000\u0000\u0000@>\u0001\u0000"+
		"\u0000\u0000@A\u0001\u0000\u0000\u0000A\u001c\u0001\u0000\u0000\u0000"+
		"\u0004\u00009;@\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}