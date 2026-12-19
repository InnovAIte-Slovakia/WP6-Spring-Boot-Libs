package com.gratex.bl.xlsx;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

public interface DateConvertor {

    Date convertLocalDate(LocalDate date);

    Date convertLocalDateTime(LocalDateTime date);
}
