package com.gratex.bl.write;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlDataWrite {

    public int getWidth(int ind, String nm, ResultSetMetaData mt){
        return -1;
    }

    public String getFormat(int ind, String nm, ResultSetMetaData mt){
        try {
            String nmTpe = mt.getColumnTypeName(ind + 1);
            if("date".equalsIgnoreCase(nmTpe)){
                return "yyyy-MM-dd";
            }else if ( "datetime".equalsIgnoreCase(nmTpe)  // https://docs.microsoft.com/en-us/sql/t-sql/functions/date-and-time-data-types-and-functions-transact-sql?view=sql-server-ver15#DateandTimeDataTypes
                    || "datetimeoffset".equalsIgnoreCase(nmTpe)
                    || "smalldatetime".equalsIgnoreCase(nmTpe)
                    || "datetime2".equalsIgnoreCase(nmTpe)){
                return "yyyy-MM-dd h:mm:ss";
            }

            int tpe = mt.getColumnType(ind + 1);
            if(tpe == Types.DATE){
                return "yyyy-MM-dd";
            }else if(tpe == Types.TIMESTAMP || tpe == Types.TIMESTAMP_WITH_TIMEZONE){
                return "yyyy-MM-dd h:mm:ss";
            }
        }catch (SQLException exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
        return null;
    }

    protected Object data(ResultSet rs, int index, HeaderColumn c)throws Exception{
        return rs.getObject(index);
    }

    public void write(String name, PreparedStatement ps, DataWrite write) throws Exception{
        try(ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData mt = rs.getMetaData();
            List<HeaderColumn> l = new ArrayList<>(mt.getColumnCount());
            for (int i = 0; i < mt.getColumnCount(); i++) {
                String nm = mt.getColumnName(i + 1);
                HeaderColumn c = new HeaderColumn(nm, getWidth(i, nm, mt), getFormat(i, nm, mt));
                l.add(c);
            }
            write.header(name, l);

            while (rs.next()) {
                ArrayList<Object> v = new ArrayList<>(l.size());
                for (int i = 0; i < l.size(); i++) {
                    Object x = data(rs,i + 1, l.get(i));
                    v.add(x);
                }
                write.write(v);
            }
        }
    }

}
