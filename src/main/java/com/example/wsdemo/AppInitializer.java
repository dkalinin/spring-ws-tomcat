package com.example.wsdemo;

import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import javax.servlet.ServletContext;
import javax.servlet.ServletRegistration;

public class AppInitializer implements WebApplicationInitializer {
    @Override
    public void onStartup(ServletContext servletContext) {
        AnnotationConfigWebApplicationContext appCtx = new AnnotationConfigWebApplicationContext();
        appCtx.register(WebMvcConfig.class, WebSocketConfig.class);

        ServletRegistration.Dynamic dispatcher =
                servletContext.addServlet("dispatcher", new DispatcherServlet(appCtx));
        dispatcher.setLoadOnStartup(1);
        dispatcher.addMapping("/");

        /**
         * 1. Ми реєструємо основний сервлет (у даному випадку DispatcherServlet) на рівні стандартного Servlet API, без web.xml.
         *
         * У старих проєктах Spring MVC реєстрація виглядала так у web.xml:
         *
         * <servlet>
         *   <servlet-name>dispatcher</servlet-name>
         *   <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
         *   <load-on-startup>1</load-on-startup>
         * </servlet>
         *
         * <servlet-mapping>
         *   <servlet-name>dispatcher</servlet-name>
         *   <url-pattern>/</url-pattern>
         * </servlet-mapping>
         *
         * У нашому коді це ж саме, але через Java API (ServletContext.addServlet(...)), тому web.xml не потрібен.
         *
         * 2. Чому саме DispatcherServlet
         *
         * DispatcherServlet — це серце Spring MVC.
         * Він:
         * - отримує всі HTTP-запити (/),
         * - маршрутизує їх до контролерів, WebSocket-ендпоїнтів, ресурсів тощо,
         * - інтегрує інші Spring-механізми (interceptors, view-resolvers, message converters і т.д.).
         *
         * Без нього твій /ws/echo просто сприймається Tomcat’ом як статичний шлях, тому handshake до WebSocket не доходить до Spring.
         *
         * 3. Що таке ServletRegistration.Dynamic
         *
         * Dynamic — це об’єкт, який дозволяє:
         * - налаштувати mapping (через addMapping()),
         * - задати load-on-startup (через setLoadOnStartup()),
         * - додати init-параметри, якщо потрібно.
         *
         * Наш код:
         * dispatcher.setLoadOnStartup(1);
         * dispatcher.addMapping("/");
         * означає:
         * - ініціалізуй DispatcherServlet при старті (а не при першому запиті),
         * - і обробляй усі запити, які не співпадають з іншими сервлетами (тобто /).
         *
         * 4. Чому це важливо для WebSocket
         *
         * Коли клієнт відкриває WebSocket:
         * - Спочатку робиться HTTP handshake (GET /ws/echo, з заголовками Upgrade: websocket).
         * - Цей HTTP-запит повинен потрапити в Spring, де WebSocketHandlerMapping перехоплює /ws/echo.
         * - Якщо DispatcherServlet не зареєстрований, Tomcat віддає 404, і handshake не відбувається.
         *
         * Отже, цей рядок — ключовий для інтеграції Spring MVC з контейнером сервлетів.
         */
    }
}
