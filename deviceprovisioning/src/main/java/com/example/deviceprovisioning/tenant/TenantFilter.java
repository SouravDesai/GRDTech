package com.example.deviceprovisioning.tenant;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter to extract companyId from request header and set it in TenantContext.
 * Every API request must include the X-Company-Id header.
 */
@Component
@Order(1)
public class TenantFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(TenantFilter.class);
    
    public static final String COMPANY_ID_HEADER = "X-Company-Id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String companyId = httpRequest.getHeader(COMPANY_ID_HEADER);

        // Skip tenant check for health/actuator endpoints
        String requestUri = httpRequest.getRequestURI();
        if (requestUri.startsWith("/actuator") || requestUri.equals("/health")) {
            chain.doFilter(request, response);
            return;
        }

        if (companyId == null || companyId.isBlank()) {
            log.warn("Missing {} header in request to {}", COMPANY_ID_HEADER, requestUri);
            httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write(
                    "{\"error\": \"Missing required header: " + COMPANY_ID_HEADER + "\"}"
            );
            return;
        }

        try {
            log.debug("Setting tenant context for companyId={}", companyId);
            TenantContext.setCurrentTenant(companyId);
            chain.doFilter(request, response);
        } finally {
            // Always clear tenant context to prevent memory leaks
            TenantContext.clear();
        }
    }
}



