grammar Rql3;

query  : (':' statement)+ ;

statement : function ( ('.'|'.?') function )* ;

function: NAME 
            ('[' arg ']' ) ? 
            ('(' ( arg (',' arg)* )? ')' )?
            ( '{' arg '}' )?           
        ;

arg: expresion | terA ;

terA: terB ('?' terB ':' terB )? ;   

terB: and ('?:' and)? ;   

and : or ('&' or)? ;
or: cmp ('|' cmp)? ;

cmp: not ( ('='|'>'|'<'|'<='|'>='|'!=') not)? ;

not: add | ('!' add);

add: mul ( ('+'|'-') mul)*;

mul: range ( ('*'|'/') range)*;

range : unarry ('..' unarry)?;

unarry : ('+'|'-')? expresion ;

expresion : 
          ( '(' statement ')' )
          | map
          | list
          | statement
          | (STR | NUMBER | TRUE | FALSE)
           ;

map: '[' (
         (':') 
         | ( item (',' item)* ) 
     ) ']'
   ;

item : arg ':' arg;

list: '[' ( arg (',' arg)* )? ']' ;

TOKEN_Q : '?';
TOKEN_QD : '?:';

TOKEN_OR : '|';
TOKEN_AND : '&';

TOKEN_ADD : '+';
TOKEN_SUB : '-';

TOKEN_MUL : '*';
TOKEN_DIV : '/';

TOKEN_NOT : '!';

TOKEN_EQ : '=';
TOKEN_NE : '!=';

TOKEN_LT : '<';
TOKEN_LE : '<=';

TOKEN_GT : '>';
TOKEN_GE : '>=';

TOKEN_RANGE : '..';

TOKEN_SEP : ',';

TOKEN_DOT : '.';
TOKEN_DOTQM : '.?';

TOKEN_DOUBLEDOT : ':';

TOKEN_ZS : '(';
TOKEN_ZE : ')';

TOKEN_DS : '[';
TOKEN_DE : ']';

TOKEN_CS : '{';
TOKEN_CE : '}';

TRUE : 'true';
FALSE : 'false';

// $ == it
NAME: ('a'..'z'|'A'..'Z'|'_'|'$')
      ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*;

NUMBER : (('+'|'-'))?('0'..'9')+
         ('.'('0'..'9'+))?
         ('E'(('+'|'-')?)('0'..'9'+))?
       ;

STR :
        '\'' 
        (    ( '\\' ( '\'' | '\\'  ) )
        |   ~( '\\' | '\'' )        
        )* 
        '\''
    ;

WS : [ \t\r\n]+ -> skip;
