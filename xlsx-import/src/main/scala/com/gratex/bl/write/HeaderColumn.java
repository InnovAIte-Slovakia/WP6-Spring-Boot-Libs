package com.gratex.bl.write;

public class HeaderColumn {

    String name;

    /** for xlsx: Set the width (in units of 1/256th of a character width)
     * @see org.apache.poi.xssf.streaming.SXSSFSheet#setColumnWidth(int, int) */
    int width;

    String format;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public HeaderColumn(String name) {
        this(name, -1, null);
    }

    public HeaderColumn(String name, int width, String format) {
        this.name = name;
        this.width = width;
        this.format = format;
    }
}
