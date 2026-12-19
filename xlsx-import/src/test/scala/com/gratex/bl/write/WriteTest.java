package com.gratex.bl.write;

import oracle.jdbc.pool.OracleDataSource;
import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class WriteTest {

    OracleDataSource dataSource() throws Exception{
        OracleDataSource s = new OracleDataSource();
        s.setDriverType("thin");
        s.setServerName("db.example.com");
        s.setPortNumber(1521);
        s.setServiceName("UWREL");
        s.setUser("uwtool_app");
        s.setPassword("vascodealpha");
        return s;
    }

    String sql = "select 3 as \"Num\", 'abc' as \"String\", TO_DATE('2003/07/09', 'yyyy/mm/dd') as \"Date\" from dual union select 4, 'def', TO_DATE('2003/06/09', 'yyyy/mm/dd') from dual";

//    @Test
    public void test03() throws Exception{
        try(Connection c = dataSource().getConnection()){
            try(OutputStream out = new ByteArrayOutputStream();
                XlsxWrite w = new XlsxWrite(out)){

                int i = 0;
                for(String s : new String[]{sql, sql}) {
                    try(PreparedStatement ps = c.prepareStatement(s)) {
                        new SqlDataWrite().write("nm"+i++,ps, w);
                    }
                }
            }
        }
    }

    @Test
    public void test00() throws Exception{
        new SqlDataWrite();
    }

//    @Test
    public void test01() throws Exception{
        try(Connection c = dataSource().getConnection()){
            try(PreparedStatement ps = c.prepareStatement(sql);
                FileOutputStream out = new FileOutputStream("out.xlsx");
                XlsxWrite w = new XlsxWrite(out)){

                new SqlDataWrite().write(null, ps, w);
            }
        }
    }

//    @Test
    public void test02() throws Exception{
        try(Connection c = dataSource().getConnection()){
            try(PreparedStatement ps = c.prepareStatement(sql);
                PrintStream out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
                CsvWrite w = new CsvWrite(CSVFormat.DEFAULT, out)){

                new SqlDataWrite().write( null ,ps, w);
            }
        }
    }

}
