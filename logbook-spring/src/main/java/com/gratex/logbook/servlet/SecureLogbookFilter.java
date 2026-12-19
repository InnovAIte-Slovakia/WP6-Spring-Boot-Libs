package com.gratex.logbook.servlet;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.zalando.logbook.Logbook;
import org.zalando.logbook.core.SecurityStrategy;

import java.io.IOException;

public final class SecureLogbookFilter implements HttpFilter {
    private final HttpFilter filter;

    public SecureLogbookFilter() {
        this(Logbook.create());
    }

    public SecureLogbookFilter(final Logbook logbook) {
        this.filter = new LogbookFilter(logbook, new SecurityStrategy());
    }

    public void doFilter(final HttpServletRequest request, final HttpServletResponse response, final FilterChain chain) throws ServletException, IOException {
        this.filter.doFilter(request, response, chain);
    }
}

