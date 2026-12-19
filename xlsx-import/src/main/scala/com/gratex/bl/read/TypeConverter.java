package com.gratex.bl.read;

import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.exception.FrameworkException;
import org.bson.types.Binary;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.gratex.bl.exception.code.ValidationExceptions.CONVERSION_VALIDATION_ERROR;

public class TypeConverter {

    private final List<DateTimeFormatter> dateFormats;

    public TypeConverter(List<String> df) {
        if(df == null || df.isEmpty()){
            dateFormats = null;
        }else{
            dateFormats = new ArrayList<>(df.size());
            for(String s : df){
                dateFormats.add(DateTimeFormatter.ofPattern(s));
            }
        }
    }

    public String asString(Object x){
        if(x == null) return null;
        return x.toString();
    }

    public Boolean asBoolean(Object x){
        if(x == null) return null;
        if(x instanceof Boolean) return (Boolean) x;
        return Boolean.parseBoolean(x.toString());
    }

    public ObjectId asObjectId(Object x){
        if(x == null) return null;
        return new ObjectId(x.toString());
    }
    public Binary asBinary(Object x){
        if(x == null) return null;
        return new Binary(Base64.getDecoder().decode(x.toString()));
    }

    public LocalTime asLocalTime(Object x){
        if(x == null) return null;
        if(x instanceof java.util.Date){
            return LocalTime.ofInstant(((java.util.Date)x).toInstant(), ZoneId.systemDefault() );
        }

        if(dateFormats != null){
            for(DateTimeFormatter f : this.dateFormats){
                try {
                    return LocalTime.parse(x.toString(), f);
                }catch (Exception exc){
                    // ignore
                }
            }
        }

        return LocalTime.parse(x.toString());
    }

    public LocalDate asLocalDate(Object x){
        if(x == null) return null;
        if(x instanceof java.util.Date) return LocalDate.ofInstant( ((java.util.Date)x).toInstant(), ZoneId.systemDefault() );

        if(dateFormats != null){
            for(DateTimeFormatter f : this.dateFormats){
                try {
                    return LocalDate.parse(x.toString(), f);
                }catch (Exception exc){
                    // ignore
                }
            }

        }

        return LocalDate.parse(x.toString());
    }

    public ZonedDateTime asDateTime(Object x){
        if(x == null) return null;
        if(x instanceof Date){
            LocalDateTime t = LocalDateTime.ofInstant( ((java.util.Date)x).toInstant(), ZoneId.systemDefault() );
            return t.atZone(ApplicationEnvironmentStatic.getDefaultTimeZone());
        }

        if(dateFormats != null){
            for(DateTimeFormatter f : this.dateFormats){
                try {
                    return ZonedDateTime.parse(x.toString(), f);
                }catch (Exception exc){
                    // ignore
                }
            }
        }

        return ZonedDateTime.parse(x.toString());
    }

    public LocalDateTime asLocalDateTime(Object x){
        if(x == null) return null;
        if(x instanceof java.util.Date) return LocalDateTime.ofInstant( ((java.util.Date)x).toInstant(), ZoneId.systemDefault()  );

        if(dateFormats != null){
            for(DateTimeFormatter f : this.dateFormats){
                try {
                    return LocalDateTime.parse(x.toString(), f);
                }catch (Exception exc){
                    // ignore
                }
            }
        }

        return LocalDateTime.parse(x.toString());
    }

    public Integer asInt(Object x){
        if(x == null) return null;
        if(x instanceof Number) return ((Number) x).intValue();
        return Integer.parseInt(x.toString());
    }

    public Long asLong(Object x){
        if(x == null) return null;
        if(x instanceof Number) return ((Number) x).longValue();
        return Long.parseLong(x.toString());
    }

    public BigDecimal asBigDecimal(Object x){
        if(x == null) return null;
        return new BigDecimal(x.toString());
    }

    public BigDecimal asCurrency(Object x){
        return asBigDecimal(x);
    }

    public String asLocalizedString(Object x){
        return asString(x);
    }

    public RuntimeException handleError(String nm, Object v, Map<String, Object> m, Throwable t){
        return new FrameworkException(CONVERSION_VALIDATION_ERROR, t, v, nm );
    //    return new RuntimeException("parsing failed at: "+nm+" : "+v+" in : ", t);
    }

}
