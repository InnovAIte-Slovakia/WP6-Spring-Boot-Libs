grammar Rql4;

@header {
        import com.gratex.rqlAntlr.model.*;
	import com.gratex.rqlAntlr.model.impl.*;
}

@parser::members {
	private INodeFactory nodeFactory;
	public Rql4Parser(TokenStream input, INodeFactory nodeFactory){
		this(input);
		this.nodeFactory = nodeFactory;
	}
}

query returns [Object node]: 
	n=or { $node = $n.node; }
	EOF
;

or returns [Object node]:
	nf=and // { if(nf != null) $node = nodeFactory.andOr(nf); }
	( '|' nn=and { 
			if($nn.node != null){
				if($node != null) ((AndOr)$node).add("|", $nn.node); 
				// $node = nodeFactory.andOr(nn);
				else{
					if($nf.node == null) $nf.node = $nn.node;
					else{ // $node je null
						$node = nodeFactory.andOr($nf.node);
						((AndOr)$node).add("|", $nn.node); 
					}
				}
			}
		} )*
	{ 
		if(!($node instanceof AndOr)) $node = $nf.node;
		
	}
;

and returns [Object node]:
	nf=operator // { if(nf != null) $node = nodeFactory.andOr(nf); }
	( '&' nn=operator { 
			if($nn.node != null){
				if($node != null) ((AndOr)$node).add("&", $nn.node); 
				// $node = nodeFactory.andOr(nn);
				else{
					if($nf.node == null) $nf.node = $nn.node;
					else{ // $node je null
						$node = nodeFactory.andOr($nf.node);
						((AndOr)$node).add("&", $nn.node); 
					}
				}
			}
		} )*
	{ 
		if(!($node instanceof AndOr)) $node = $nf.node;
		
	}
;


group returns [Object node]: 
	'(' n=or ')' { $node = $n.node; }
;

operator returns [Object node]:
	( c=comparison { $node=$c.cmp; } )
	|(  co=callOperator { $node=$co.call; } )
	|( g=group { $node=$g.node; } )
;

callOperator returns [Object call] : { boolean e = true; }
	no=nameType { $call = nodeFactory.callOperator($no.ret); }
	'(' ( ( a=argument? { if( _localctx.a != null && $a.args!=null)((CallOperator)$call).add($a.args); } )
	     ( ',' an=argument? { 
	     		if(e && _localctx.a == null || $a.args ==null){
	     			e = false;
	     			((CallOperator)$call).add(nodeFactory.typedValue(null, ""));
	     		}
	     		if( _localctx.an != null && $an.args!=null)((CallOperator)$call).add($an.args); 
	     		else ((CallOperator)$call).add(nodeFactory.typedValue(null, ""));
                        
                        _localctx.an = null;
	     		
	     	} )* 
	    ) ')'
	{ $call = ((CallOperator)$call).check(); }
;

argument returns [Object args]: 
	( ca=callOperator { $args = $ca.call; } ) 
        | ( cb=fnComparison { $args = $cb.cmp; } ) 
	| ( v = value { $args = $v.oval; } )
;

value returns [Object oval]: 
	(tv=typedValue { $oval=$tv.oval; } ) 
	| (a=array { $oval=$a.arr; })
;
	
array returns [Object arr]: { $arr = nodeFactory.array(); boolean e = true; boolean fn = false; }
	'(' ( ( v=value? { fn = false; } ( '(' ')' { fn = true; } )? { if( _localctx.v != null && $v.oval != null) nodeFactory.addToArray($arr, $v.oval, fn);  } )
	      ( ',' vn=value? { fn = false; } ( '(' ')' { fn = true; } )? { // ak prve je nic a je tam ciarka
	      		if(e && ( _localctx.v == null || $v.oval == null) ){
	      			e = false;
	      			nodeFactory.addToArray($arr, nodeFactory.typedValue(null, "", fn), fn);
	      		}
	      		nodeFactory.addToArray($arr, _localctx.vn == null || $vn.oval == null ? nodeFactory.typedValue(null, "") : $vn.oval, fn);
                        _localctx.vn = null;
	      	} )* 
	    ) ')'
;

fnComparison returns [Object cmp]:
                                     { String op = "eq"; }
	no=nameType (
		( '=' ( t=nameType '=' { op = $t.ret; }  )? ) 
	) (v=typedValue?)
	{ 
            $cmp = nodeFactory.callOperator(op); 
            ((CallOperator)$cmp).add(nodeFactory.typedValue(null, $no.ret));
            ((CallOperator)$cmp).add($v.oval);
        }
;

comparison returns [Object cmp]:
	no=nameType (
		( o='=' ( t=nameType '=' )? ) |
		( o=('<>'|'<'|'<='|'>='|'>') )
	) (v=typedValueCmp?)
	{ $cmp = nodeFactory.comparison($no.ret, 
                                            $o != null ? $o.getText() : null, 
                                            _localctx.t != null && $t.ret != null ? $t.ret : null, 
                                            _localctx.v == null || $v.oval == null ? nodeFactory.typedValue(null, "") : $v.oval 
                                        ); }
;

typedVal[StringBuilder oval]:
	(v=(NAME|NAME_ONE_N|':'|'<'|'>'|'='|'<>'|'<='|'>=') {oval.append($v.getText());} )* // nie & | , ) (
;

typedValue returns [Object oval]: { StringBuilder sb = new StringBuilder(); String type=null; } (
        ( 
           t=NAME  
           ( ( ':' {type = $t.getText();} typedVal[sb]
             ) | (
                typedVal[sb]
             ) ) // ?
           { 
                if(type == null){
                    $oval = nodeFactory.typedValue(null, $t.getText()+sb.toString() );  
                }else{
                    $oval = nodeFactory.typedValue(type, sb.toString() );  
                }
           }
        ) | ( 
           v=(NAME_ONE_N|':'|'<'|'>'|'='|'<>'|'<='|'>=') {sb.append($v.getText());} 
           typedVal[sb]
           { $oval = nodeFactory.typedValue(null, sb.toString() );  }
        )
    )
;

typedValCmp[StringBuilder oval]:
	(v=(NAME|NAME_ONE_N|':'|'<'|'>'|'='|'<>'|'<='|'>='|',') {oval.append($v.getText());} )* // nie & | ) (
;

typedValueCmp returns [Object oval]: { StringBuilder sb = new StringBuilder(); String type=null; } (
        ( 
           t=NAME  
           ( (
                ':' {type = $t.getText();} typedValCmp[sb]
             )|(
                typedValCmp[sb]
             ) ) //?
           { 
                if(type == null){
                    $oval = nodeFactory.typedValue(null, $t.getText()+sb.toString() );  
                }else{
                    $oval = nodeFactory.typedValue(type, sb.toString() );  
                }
           }
        ) | ( 
           v=(NAME_ONE_N|':'|'<'|'>'|'='|'<>'|'<='|'>='|',') {sb.append($v.getText());} 
           typedValCmp[sb]
           { $oval = nodeFactory.typedValue(null, sb.toString() );  }
        )
    )
;

nameType returns[String ret] :
    ((nm=NAME) |
     (nm=NAME_ONE_N))
    { $ret = $nm.getText(); }
;

TOKEN_NEROVNE : '<>';

TOKEN_MENSIEROVNE : '<=';
TOKEN_VEDCIEROVNE : '>=';

TOKEN_OR : '|' ;
TOKEN_AND : '&';
TOKEN_DOUBLEDOT : ':';
TOKEN_CARKA : ',';
TOKEN_MENSIE : '<';
TOKEN_VEDCIE : '>';

TOKEN_ROVNE : '=';

TOKEN_ZS : '(';
TOKEN_ZE : ')';

NAME: (('a'..'z')|('A'..'Z'))+ ;
NAME_ONE_N: ~('&'|'|'|'='|':'|'<'|'>'|','|'('|')')+ ;
