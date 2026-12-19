package com.mongodb

import com.mongodb.client.FilterGroup
import com.mongodb.client.model.Filters
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

class QueryGroupTest extends AnyFunSuite with should.Matchers {

  test("simple1"){
    val f1 = Filters.eq("abc", 1)
    val f2 = Filters.eq("abc", 2)

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( x1.sameTree(x2) )
  }

  test("simple2"){
    val f1 = Filters.lt("abc", 1)
    val f2 = Filters.lt("abc", 2)

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( x1.sameTree(x2) )
  }

  test("simple3"){
    val f1 = Filters.and(Filters.gte("abc", 1), Filters.lte("abcd", 2) )
    val f2 = Filters.and(Filters.lte("abcd", 3), Filters.gte("abc", 4) )

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( x1.sameTree(x2) )
  }

  test("simple4"){
    val f1 = Filters.and(Filters.gte("abc", 1), Filters.lte("abcde", 1) )
    val f2 = Filters.and(Filters.gte("abc", 1), Filters.lte("abcd", 1) )

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( ! x1.sameTree(x2) )
  }

  test("simple5"){
    val f1 = Filters.and(Filters.gte("abc", 1), Filters.or( Filters.lte("abcd", 2), Filters.eq("abcde", 2) ) )
    val f2 = Filters.and(Filters.or( Filters.eq("abcde", 2), Filters.lte("abcd", 2) ), Filters.gte("abc", 4) )

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( x1.sameTree(x2) )
  }

  test("simple6"){
    val f1 = Filters.and(Filters.gte("abc", 1), Filters.or( Filters.lte("abcd", 2), Filters.ne("abcde", 2) ) )
    val f2 = Filters.and(Filters.or( Filters.ne("abcde", 2), Filters.lte("abcd", 2) ), Filters.gte("abc", 4) )

    val x1 = FilterGroup.apply(f1).get
    val x2 = FilterGroup.apply(f2).get

    assert( x1.sameTree(x2) )
  }


}
