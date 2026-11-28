package be.warmtewerk.demo.config;

import java.util.Locale;

import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.SimpleLocaleContext;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.util.WebUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Dutch by default. {@code ?lang=nl} or {@code ?lang=fr} switches immediately
 * and is remembered in the session.
 */
public class DemoLocaleResolver extends SessionLocaleResolver {

    public DemoLocaleResolver() {
        setDefaultLocale(Locale.forLanguageTag("nl"));
    }

    @Override
    public LocaleContext resolveLocaleContext(HttpServletRequest request) {
        String lang = request.getParameter("lang");
        if (lang != null) {
            String code = lang.toLowerCase(Locale.ROOT);
            if ("nl".equals(code) || "fr".equals(code)) {
                Locale locale = Locale.forLanguageTag(code);
                WebUtils.setSessionAttribute(request, LOCALE_SESSION_ATTRIBUTE_NAME, locale);
                return new SimpleLocaleContext(locale);
            }
        }
        return super.resolveLocaleContext(request);
    }
}
