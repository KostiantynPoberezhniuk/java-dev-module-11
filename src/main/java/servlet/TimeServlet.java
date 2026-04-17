package servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private static final String COOKIE_NAME = "lastTimezone";
    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private transient TemplateEngine templateEngine;

    @Override
    public void init() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String timeZone = resolveTimezone(req, resp);

        ZoneId zoneId = ZoneId.of(timeZone.replace(" ", "+"));
        String now = ZonedDateTime.now(zoneId).format(FORMATTER);

        Context context = new Context();
        context.setVariable("time", now);
        context.setVariable("timezone", timeZone);

        resp.setContentType("text/html; charset=UTF-8");
        String html = templateEngine.process("time", context);
        resp.getWriter().write(html);
    }

    private String resolveTimezone(HttpServletRequest req, HttpServletResponse resp) {
        String fromQuery = req.getParameter("timezone");
        if (fromQuery != null && !fromQuery.isEmpty()) {
            String normalized = fromQuery.replace(" ", "+");
            saveCookie(resp, normalized);
            return normalized;
        }

        String fromCookie = readCookie(req);
        if (fromCookie != null && !fromCookie.isEmpty()) {
            return fromCookie;
        }

        return DEFAULT_TIMEZONE;
    }

    private String readCookie(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private void saveCookie(HttpServletResponse resp, String timezone) {
        String encoded = URLEncoder.encode(timezone, StandardCharsets.UTF_8);
        Cookie cookie = new Cookie(COOKIE_NAME, encoded);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 30); // 30 днів
        resp.addCookie(cookie);
    }
}