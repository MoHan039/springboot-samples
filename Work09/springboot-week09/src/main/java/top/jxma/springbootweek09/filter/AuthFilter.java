package top.jxma.springbootweek09.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("AuthFilter 初始化");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();
        String authToken = httpRequest.getHeader("Authorization");

        log.info("请求到达认证过滤器: Path={}, Authorization={}", path, authToken);
        if ("admin".equals(authToken)) {
            log.info("AuthFilter 认证通过，放行请求");
            chain.doFilter(request, response);
            log.info("接口执行完毕，返回 AuthFilter 处理");
            return;
        }

        log.info("AuthFilter 认证失败，拦截请求");
        httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        httpResponse.setContentType("text/plain;charset=UTF-8");
        httpResponse.getWriter().write("Unauthorized");
    }

    @Override
    public void destroy() {
        log.info("AuthFilter 销毁");
    }
}
