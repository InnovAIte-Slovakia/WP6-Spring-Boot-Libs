grammar Match4;

@header {
        import com.gratex.rqlAntlr.match.*;
}

@parser::members {
	private java.util.Map<String, MtNode> resolve;
	
	public Match4Parser(TokenStream input, java.util.Map<String, MtNode> resolve){
		this(input);
		this.resolve = resolve;
	}
}

query returns[MtNode node]:	
  (  ( o=logIf { $node = $o.node; } )
    |(  oo=anyOrGlobal { $node = new AnyOr($oo.p); }  
        ( ( p1=anyOrGlobal { ((AnyOr)$node).add($p1.p); } ) |
          ( q1=anyAndGlobal { ((AnyOr)$node).addWithPath($q1.p); } ) )*
     )
    |( oa=anyAndGlobal { $node = new AnyAnd($oa.p); } ) 
       ( ( p2=anyAndGlobal { ((AnyAnd)$node).add($p2.p); }) |
         ( q2=anyOrGlobal { ((AnyAnd)$node).addWithPath($q2.p); } ) )* 
     ) | ( '@' tm=treeMatch { $node = $tm.node; } )
   EOF
;

// new stack

treeMatch returns[MtNode node]:	
                                  
;

// old stack

logIf returns[MtNode node]:	
	n=logIfIf { $node = $n.node; } ( ( '=>' t=logIfIf { $node = new MtIf($node, $t.node); } )? )
	
;

logIfIf returns[MtNode node]:	
	n=onlOr { $node = $n.node; } ( ( '<=>' t=onlOr { $node = new MtIfIf($node, $t.node); } )? )
	
;

onlOr returns[MtNode node]:	
	a=onlAnd { $node = $a.node; }
	( '||' n=onlAnd { 
                 if(!($node instanceof OnlOr)){
                    $node = new OnlOr($node);
                 }
                 ((OnlOr)$node).add($n.node);
               } 
        )*	
;

onlAnd returns[MtNode node]:	// indOr
	a=anyOr { $node = $a.node; }
	( '&&' n=anyOr { 
                 if(!($node instanceof OnlAnd)){
                    $node = new OnlAnd($node);
                 }
                 ((OnlAnd)$node).add($n.node);
               } 
        )*	
;

anyOrGlobal returns[GlobalParam p]: { $p = new GlobalParam(); }
    ( ( '[:|'  ( n=or { $p.add($n.node); }
    ) ) | ( '[+|'  ( n=or { $p.add($n.node); $p.flat(); }
              ) ) )


    ( '?|' n=or { $p.add($n.node); }
    )* ']' ( 
        ( '{' s=card { $p.min($s.num).max($s.num); } ( '-' e=card { $p.max($e.num); } )?  '}' ) 
        | ( '+' { $p.min(1); } )
      )?
;

anyAndGlobal returns[GlobalParam p]: { $p = new GlobalParam(); }
    ( ( '[:&'  ( n=or { $p.add($n.node); }
    ) ) | ( '[+&'  ( n=or { $p.add($n.node); $p.flat(); }
              ) ) )

    ( '?&' n=or { $p.add($n.node); }
    )* ']' ( 
        ( '{' s=card { $p.min($s.num).max($s.num); } ( '-' e=card { $p.max($e.num); } )?  '}' ) 
        | ( '+' { $p.min(1); } )
      )?
;

anyOr returns[MtNode node]:	
   ( ':|' a=anyAnd { $node = new AnyOr( $a.node ); } 
      (  
        ( p=anyOrGlobal { ((AnyOr)$node).add($p.p); } ) |
        (  q=anyAndGlobal { ((AnyOr)$node).addWithPath($q.p); } )
      )*
   ) | ( a=anyAnd { $node = $a.node; } )
;

anyAnd returns[MtNode node]:	
   ( ':&' a=indOr { $node = new AnyAnd( $a.node ); } 
      (  
        (p=anyAndGlobal { ((AnyAnd)$node).add($p.p); }) |
        ( q=anyOrGlobal { ((AnyAnd)$node).addWithPath($q.p); } )
      )*
   ) | ( a=indOr { $node = $a.node; } )
;

indOr returns[MtNode node]:	
	a=indAnd { $node = $a.node; }
	( '?|' n=indAnd { 
                 if(!($node instanceof IndexOr)){
                    $node = new IndexOr($node);
                 }
                 ((IndexOr)$node).add($n.node);
               } 
        )*
        (  '?' ( ( '{' c=card { 
                  if(!($node instanceof IndexOr)){
                     $node = new IndexOr($node);
                  }         
                  ((IndexOr)$node).setMin($c.num); 
                  ((IndexOr)$node).setMax($c.num); 
                } 
             ( '-' c=card { ((IndexOr)$node).setMax($c.num); } )?  
          '}' ) | ( '+' {
                    if(!($node instanceof IndexOr)){
                       $node = new IndexOr($node);
                    }         
                    ((IndexOr)$node).setMin(1);    
                    ((IndexOr)$node).setMax(1);    
                 } ) ) 
        )?
;

indAnd returns[MtNode node]: 
	e=orOpt { $node = $e.node; }
	( '?&' n=orOpt {
                 if(!($node instanceof IndexAnd)){
                    $node = new IndexAnd($node);
                 }
                 ((IndexAnd)$node).add($n.node);
                } 
        )*
        (  '?' ( ( '{' c=card { 
                  if(!($node instanceof IndexAnd)){
                     $node = new IndexAnd($node);
                  }         
                  ((IndexAnd)$node).setMin($c.num); 
                  ((IndexAnd)$node).setMax($c.num); 
                } 
             ( '-' c=card { ((IndexAnd)$node).setMax($c.num); } )?  
          '}' ) | ( '+' {
                    if(!($node instanceof IndexAnd)){
                       $node = new IndexAnd($node);
                    }         
                    ((IndexAnd)$node).setMin(1);    
                    ((IndexAnd)$node).setMax(1);    
                 } ) ) 
        )?
;

orOpt returns[MtNode node]:	
    (   (  (a=andOpt { $node = $a.node; })
	   ( ( o=orOptIn[$node] { $node = $o.node; } ) (
      ( n=orOptIn[null] { 
         if($node instanceof Chioice){
            ((Chioice)$node).add($n.node);
         }else if($node instanceof OptOr){
            $node = new Chioice((OptOr)$node);
            ((Chioice)$node).add($n.node);
         }else{
            $node = new OptOr($node);
            ((OptOr)$node).add($n.node);
         }
       } )*
    ) )?
        ) | (
            ( o=orOptIn[null] { $node = $o.node; } )
            (
      ( n=orOptIn[null] { 
         if($node instanceof Chioice){
            ((Chioice)$node).add($n.node);
         }else if($node instanceof OptOr){
            $node = new Chioice((OptOr)$node);
            ((Chioice)$node).add($n.node);
         }else{
            $node = new OptOr($node);
            ((OptOr)$node).add($n.node);
         }
       } )*
    )
        )
    )    
;

orOptIn[MtNode inn] returns[OptOr node]: { $node = new OptOr($inn); }
        '[|' ( n=or { 
             $node.add($n.node);
           } 
         ) ( '?|' n=or { 
             $node.add($n.node);
           } 
         )* ']' ( ( '+' { $node.requiredOne(); } )? )
;

andOpt returns[MtNode node]: 
    (	(  (e=or { $node = $e.node; })
           (o=andOptIn[$node] { $node = $o.node; } (
      ( n=andOptIn[null] { 
         if($node instanceof Chioice){
            ((Chioice)$node).add($n.node);
         }else if($node instanceof OptAnd){
            $node = new Chioice((OptAnd)$node);
            ((Chioice)$node).add($n.node);
         }else{
            $node = new OptAnd($node);
            ((OptAnd)$node).add($n.node);
         }
       } )*
    ) )?
        ) |
        ( 
            ( o=andOptIn[null] { $node = $o.node; } )(
      ( n=andOptIn[null] { 
         if($node instanceof Chioice){
            ((Chioice)$node).add($n.node);
         }else if($node instanceof OptAnd){
            $node = new Chioice((OptAnd)$node);
            ((Chioice)$node).add($n.node);
         }else{
            $node = new OptAnd($node);
            ((OptAnd)$node).add($n.node);
         }
       } )*
    )
        )	
    )
;

andOptIn[MtNode inn] returns[OptAnd node]: { $node = new OptAnd($inn); }
	'[&' ( n=or {
                 $node.add($n.node);
                } 
        ) ( '?&' n=or {
                 $node.add($n.node);
                } 
        )* ']' ( ( '+' { $node.requiredOne(); } )? )
;

or returns[MtNode node]:	
	a=and { $node = $a.node; }
	( '|' n=and { 
                 if(!($node instanceof MtOr)){
                    $node = new MtOr($node);
                 }
                 ((MtOr)$node).add($n.node);
               } 
        )*	
;

and returns[MtNode node]: 
	e=element { $node = $e.node; }
	( '&' n=element {
                 if(!($node instanceof MtAnd)){
                    $node = new MtAnd($node);
                 }
                 ((MtAnd)$node).add($n.node);
                } 
        )*
;

group returns[MtNode node]:
	'(' n=logIf ')' { $node = $n.node; }
;

not returns[MtNode node]:
      '!' e=element { $node = new Not($e.node); }
    ;

onAll returns[MtNode node]:
      '/' e=element { $node = new OnAll($e.node); }
    ;

element	returns[MtNode node]:
	(g=group { $node = $g.node; } )| 
        (m=match { $node = $m.node; } )|
        (qa=andOptIn[null] { $node = $qa.node; } )|
        (qo=orOptIn[null] { $node = $qo.node; } )|
        ('+' { $node = new Like(); } )|
        (s=shortMatch { $node = $s.node; } )|
        (n=not { $node = $n.node; } )|        
        (oa=onAll { $node = $oa.node; } )|        
        ( 
        	'*' ( (nm=NAME { $node = new MtResolver($nm.getText(), resolve); } )? ) {
        		if($node == null) $node = new Any();        		 
        	}
        )        
;

card returns[Integer num]:
    (n=NUM {$num = Integer.parseInt($n.getText()); }) | 
    ( '*' { $num = null; } )
;

idf returns[StringBuilder sb]: { $sb = new StringBuilder(); } (
	(n=NAME { $sb.append($n.getText()); } ( '.' nn=NAME { $sb.append('.').append($nn.getText()); } )* ) |
	(r=REXP { $sb.append($r.getText()); } )
    )
;

array returns[java.util.List<String> l] : { $l = new java.util.ArrayList<String>(); }
    '('
        e = idf { $l.add($e.sb.toString()); } (
         (',' n=idf { $l.add($n.sb.toString()); } )*
        )
    ')'
;

shortMatch returns[MtElm node]: { $node = new MtElm(); }
	n=idf '=' { $node.add($n.sb.toString()); } (                
                ( op=NAME '=' { $node.addName($op.getText()); } )?                
          ) (  
            ( '*' { $node.add( new Any() ); } ) |
            ( val=idf { $node.addName("eq"); $node.add($n.sb.toString()); } )
          )
              
;

match returns[MtElm node]: { $node = new MtElm(); }
        ( ':' { $node.recursive(); } 
          (  c=card { 
                  ((MtElm)$node).setMin($c.num); 
                  ((MtElm)$node).setMax($c.num); 
                } 
             ( '-' c=card { ((MtElm)$node).setMax($c.num); } )?  
           ':' )?        
        )?
	( (n=NAME { $node.addName($n.getText()); } ) 
        | ( '{' n=NAME { $node.addName($n.getText()); } ( ',' n=NAME { $node.addName($n.getText()); } )* '}' ) 
        | '?' ) 
    
        '('  ( ( '?' { $node.one(); } )? )
             ( ( (  (   (o=logIf { $node.add($o.node); } ) | ( ( '!' r=idf { $node.addNot($r.sb.toString()); } ) |
        																												( r=idf { $node.add($r.sb.toString()); } ) 
        																										 ) | (
        																										  	a=array { $node.add($a.l); }
        																										 ) ) 
               ( ',' ( (o=logIf { $node.add($o.node); } ) | ( 
               																									( '!' r=idf { $node.addNot($r.sb.toString()); } )|
               																									( r=idf { $node.add($r.sb.toString()); } ) 
               																							) | (
               																									a=array { $node.add($a.l); }
               																							) ) )* 
             ) | (
               ( nm=idf '/' tp=NAME { 
                        $node.add($nm.sb.toString()); 
                        $node.add(new MtResolver($tp.getText(), resolve));
                    }  )
             ) )? ) 
         ')' // ( 
         // '{'  c=card { $node.setMin($c.num); } 
         //    ( '-' c=card { $node.setMax($c.num); } )?  
         // '}' // ) | ( '?' { $node.setMin(0); $node.setMax(1); } )
        // )?
;

//TOKEN_IOR : '|?' ;
//TOKEN_IAND : '&?' ;

TOKEN_DOT : '.' ;

TOKEN_NOT : '!';

TOKEN_IF : '=>';
TOKEN_IFIF : '<=>';

TOKEN_OOR : '?|' ;
TOKEN_OAND : '?&' ;

TOKEN_OPTOR : '[|' ;

TOKEN_OPTAND : '[&' ;

TOKEN_REC_OPTOR : '[:|' ;

TOKEN_REC_OPTAND : '[:&' ;

TOKEN_OPTEND : ']' ;

OR_REC: ':|';
AND_REC: ':&';

TOKEN_EQ: '=';
TOKEN_M: '-';
TOKEN_C: ',';
TOKEN_DOUBLEDOT: ':';
TOKEN_STAR: '*';

TOKEN_SLASH: '/';

TOKEN_PLUS: '+';

TOKEN_OR_OR : '||' ;
TOKEN_AND_AND : '&&' ;

TOKEN_OR : '|' ;
TOKEN_AND : '&' ;

TOKEN_Q: '?';

//TOKEN_LIKE: '%';

TOKEN_ZS: '(';
TOKEN_ZE: ')';

TOKEN_BS: '{';
TOKEN_BE: '}';

TOKEN_A2: '@';

REXP 	:  
	( '\'' 
        (    ( '\\' ( '\'' | '\\'  ) )
        |   ~( '\\' | '\'' )        
        )* 
        '\'' ) | ( '`' 
        (    ( '\\' ( '`' | '\\'  ) )
        |   ~( '\\' | '`' )        
        )* 
        '`' ) | ( '"' 
        (    ( '\\' ( '"' | '\\'  ) )
        |   ~( '\\' | '"' )        
        )* 
        '"' )
;

NAME: (('a'..'z')|('A'..'Z')|'_') ( ((('a'..'z')|('A'..'Z')|('0'..'9')|'_'|'-'))* ) ;
NUM: ('0'..'9')+ ;

WS : [ \t\r\n]+ -> skip;
