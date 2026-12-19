package com.gratex.bl.scope;

import com.gratex.bl.utils.Pair;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class ExecutionScopeFilter extends OncePerRequestFilter {
    private static final ThreadLocal<Pair<HttpServletRequest,HttpServletResponse>> http = new ThreadLocal<>();

    public static Pair<HttpServletRequest,HttpServletResponse> get(){
        Pair<HttpServletRequest,HttpServletResponse> p = http.get();
        if(p == null) http.remove();
        return p;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        boolean active = ExecutionScopeContextHolder.init();
        try {
            http.set(new Pair<>(request, response));
            filterChain.doFilter(request, response);
        } finally {
            http.remove();
            if(active) {
                ExecutionScopeContextHolder.destroy();
            }
        }
    }
}
