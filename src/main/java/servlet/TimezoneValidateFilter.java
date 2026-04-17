package servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.TimeZone;

@WebFilter("/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String timeZone = req.getParameter("timezone");

        if (timeZone != null && !timeZone.isEmpty()) {
            String normalized = timeZone.replace(" ", "+");
            String getFormat = normalized.replace("UTC", "GMT");
            TimeZone tz = TimeZone.getTimeZone(getFormat);

            if ("GMT".equals(tz.getID()) && !"GMT".equals(getFormat)) {
                resp.setStatus(400);
                resp.setContentType("text/html; charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.println("Invalid timezone");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
