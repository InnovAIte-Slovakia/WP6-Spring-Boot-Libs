package com.gratex.bl.boot.utils.filter

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.utils.filters.PredicateSupportConfig
import com.gratex.rqlAntlr.model.Type
import com.gratex.rqlAntlr.mongo.MongoBuilderValidator
import com.gratex.rqlAntlr.mongo.conf.TypeInfo
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport
import com.gratex.rqlAntlr.xpath.convert.UniformComarable
import com.gratex.rqlAntlr.xpath.{Like, XFlike, XLike, YLike}
import com.gratex.rqlAntlr.{Localize, RqlException}
import com.mongodb.BasicDBObject
import org.bson.Document

import java.text.Collator
import java.time.*
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

class PredicateSupport() extends RqlMongoConfigurationSupport{

  override def onXLike(like: Like): Unit = {
    val cnf = new PredicateSupportConfig()

    like match {
      case _:YLike => // escaped regex
        val e = cnf.yLike
        if(!e)
          throw new RqlException(Localize.localize("rqlRestrictions.rlike.disabled", "escaped regex is disabled")).httpStatus(400).errorCode("rqlRestrictionError")

      case _:XFlike => // fuzzy search
        val e = cnf.fLike
        if(!e)
          throw new RqlException(Localize.localize("rqlRestrictions.rlike.disabled", "fuzzy search is disabled")).httpStatus(400).errorCode("rqlRestrictionError")

      case _:XLike => // regex
       val e = cnf.xLike
        if(!e)
          throw new RqlException(Localize.localize("rqlRestrictions.rlike.disabled", "regex is disabled")).httpStatus(400).errorCode("rqlRestrictionError")

      case _ =>
    }
  }

  override def onRlike(t: Type, ti: TypeInfo, obj: Document, mbv:MongoBuilderValidator): Document = {
    val searchCharsMin = 0; //ConfigProvider.context().geti("application.rql.searchCharsMin",0);
    val searchExistsCharsMin = 0; //ConfigProvider.context().geti("application.rql.searchExistsCharsMin",0);
    val rlikeb = true; //ConfigProvider.context().getb("rql.rlike.enable",true);

    if( (!rlikeb) && t == Type.rlike) throw new RqlException(Localize.localize("rqlRestrictions.rlike.disabled", "rlike is not allowed"))

    if(searchCharsMin > 0 || searchExistsCharsMin > 0){
      val rlike = obj.values().asScala.head.asInstanceOf[java.util.Map[String, Object]]
      val v = rlike.get("$regex").toString
      val cnt = v.toCharArray.count(Character.isLetterOrDigit)

      if(searchExistsCharsMin > 0){
        mbv.add(cnt >= searchExistsCharsMin, searchExistsCharsMin)
      }

      if(searchCharsMin > 0 && cnt < searchCharsMin)
        throw new RqlException(Localize.localize("rqlRestrictions.search.min.length","At least " + searchCharsMin + " chars are required")).httpStatus(400).errorCode("rqlRestrictionError")

    }

    super.onRlike(t, ti, obj, mbv)
  }

  class Switch[A, B](c:UniformComarable[B, A]) extends UniformComarable[A, B]{
    override def compaere(a: A, b: B) = -1 * c.compaere(b, a)
  }

  override def uniformComarable(a: Class[_], b: Class[_]):UniformComarable[_,_] = {
    val r = uniformCmp(a, b)
    if(r != null) r
    else{
      val v = uniformCmp(b, a)
      if(v != null) new Switch(v) else v
    }
  }

  def uniformCmp(a: Class[_], b: Class[_]) = {
    if(a == classOf[LocalDateTime] && b == classOf[LocalDate]) {
      new UniformComarable[LocalDateTime, LocalDate] {
        override def compaere(a: LocalDateTime, b: LocalDate) = {
          a.compareTo(b.atStartOfDay())
        }
      }
    }else if(a == classOf[String] && b == classOf[LocalDateTime]){
      new UniformComarable[String, LocalDateTime] {
        override def compaere(a: String, b: LocalDateTime) = {
          if(a.matches("[0-9]+-[0-9]+-[0-9]+")){
            LocalDate.parse(a).atStartOfDay().compareTo(b)
          }else if(a.matches("[0-9]+-[0-9]+-[0-9]+T[0-9]+\\:[0-9]+\\:[0-9]+\\.[0-9]+Z")) {
            val x = ZonedDateTime.of(b, ZoneId.of("UTC").normalized())
            ZonedDateTime.parse(a).compareTo(x)
          }else {
            LocalDateTime.parse(a).compareTo(b)
          }
        }
      }
    }else if(a == classOf[String] && b == classOf[LocalDate]){
      new UniformComarable[String, LocalDate] {
        override def compaere(a: String, b: LocalDate) = {
          LocalDate.parse(a).compareTo(b)
        }
      }
    }else null
  }

  override def getCollator() = {
    val ctx = getApplicationContext
    if (ctx != null) {
      try {
        val ct = ctx.getBean(classOf[TransactionContext])

        val lang = ct.getLanguage
        val coll = Collator.getInstance(lang)
        coll.setStrength(Collator.PRIMARY)
        coll
      } catch {
        case NonFatal(_) =>
          super.getCollator
      }
    } else {
      super.getCollator
    }
  }

}
