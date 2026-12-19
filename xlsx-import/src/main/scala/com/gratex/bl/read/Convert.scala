package com.gratex.bl.read

import com.gratex.bl.database.PathInfo
import org.bson.types.ObjectId

import java.time.{LocalDate, LocalDateTime, LocalTime}
import java.{lang, util}
import scala.util.control.NonFatal

object Convert {
  val undeffined = new Object

  def apply(nm:String, vf:Object, vo:Object, pi: PathInfo, tc: TypeConverter, row: util.Map[String, AnyRef]) : Object = {
    try {
      pi.getType(java.util.Arrays.asList(nm)) match {
        case PathInfo.Type.String =>
          tc.asString(vf)
        case PathInfo.Type.Boolean =>
          tc.asBoolean(vf)
        case PathInfo.Type.Binary =>
          tc.asBinary(vf)
        case PathInfo.Type.ObjectId =>
          tc.asObjectId(vf)
        case PathInfo.Type.Time =>
          tc.asLocalTime(vf)
        case PathInfo.Type.Date =>
          tc.asLocalDate(vf)
        case PathInfo.Type.Datetime =>
          tc.asLocalDateTime(vf)
        case PathInfo.Type.DatetimeOffset =>
          tc.asDateTime(vf)
        case PathInfo.Type.Int =>
          tc.asInt(vf)
        case PathInfo.Type.Long =>
          tc.asLong(vf)
        case PathInfo.Type.Decimal =>
          tc.asBigDecimal(vo)
        case PathInfo.Type.Currency =>
          tc.asCurrency(vo)
        case PathInfo.Type.LocalizedString =>
          tc.asLocalizedString(vf)
        case _ => undeffined
      }
    }catch {
      case NonFatal(e) =>
        throw tc.handleError(nm, vf, row, e)

    }
  }

}
