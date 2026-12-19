grammar Config;

@header {
    import org.gtx.config.*;
    import java.util.ArrayList;
    import static org.gtx.config.impl.Utils.*;
}

config returns[Config c]: { $c = new Config(); }
       ( (
            (node[{ $c, emptyPath() }]) |
            (func[{ $c }])
       )* )
       EOF
    ;

func[Config cnf]:
        i=id '(' p=args ')' '=' v=value
        { cnf.add($i.s, pathValue($p.p), $v.o); }
    ;

node [Config cnf, List<String> p]:
        c=path { List<String> a = combinePath(p, $c.p); } ( 
            ( '{' ( ( '=' v=value { $cnf.put( new Path(a), $v.o); } )? )
                ( node[{ cnf, a }]* ) '}' ) 
            | ( '=' v=value { $cnf.put( new Path(a), $v.o); } ) 
        )
    ;

value returns[Object o]:
          (p=path { $o = pathValue($p.p); } ) | ( a=array { $o = $a.a; } )
      ;

array returns[Object a]: { PairArray a = new PairArray(); }
       '[' ( (':' { a.empty(); } )
           | (
             p=pair { a.add($p.p); } (',' p=pair { a.add($p.p); } )*
           ) )? ']'
       { $a = a. value(); }
   ;

pair returns [Pair p]:
         v=value { $p = new Pair($v.o); } ( (':' v=value { $p.set($v.o); } )? )
     ;

path returns [ArrayList<String> p]: { $p = new ArrayList<>(); }
        i=id { $p.add($i.s); } ( s=SEPARATOR { $p.add($s.getText()); } i=id { $p.add($i.s); } )*
    ;

args returns [ArrayList<String> p]: { $p = new ArrayList<>(); }
        ( (s=SEPARATOR { $p.add($s.getText()); } )|
          (i=id { $p.add($i.s); } )
        )+
    ;

id returns [String s]: v=(STR|NAME) { $s =str($v.getText()); } ;

DOBLE_DOT: ':';
SEPARATOR: '.'|'/'|'#'|'%';

ARRAY_START: '[';
ARRAY_END: ']';

FUNC_START: '(';
FUNC_END: ')';

NODE_START: '{';
NODE_END: '}';

EQ: '=';

COMMA: ',';

STR : ( '"' ( ( '\\' ( '"'  | '\\' ) ) | ~( '\\' | '"'  ) )*  '"' ) 
     |( '\'' ( ( '\\' ( '\''  | '\\' ) ) | ~( '\\' | '\''  ) )*  '\'' ) ;

NAME: ('a'..'z'|'A'..'Z'|'0'..'9'|'+'|'-'|'_'|'$')+ ;

LINE_COMMENT : '//' .*? (('\r'? '\n')|EOF) -> skip ; // Match "//" stuff '\n'
COMMENT : '/*' .*? '*/' -> skip ;            // Match "/*" stuff "*/"

WS : [ \t\r\n]+ -> skip;
