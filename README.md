## 1) Що встановити


* Java 11 (Tomcat 9 чудово працює з 11; Spring 5.3 теж).
* [Apache Tomcat 9.0.x](https://tomcat.apache.org/download-90.cgi) - zip:

розпакуйте, запам’ятайте CATALINA_HOME

старт/стоп: `bin/startup.sh|bat`, `bin/shutdown.sh|bat`

## 2) Збірка WAR

З кореня проєкту:
`./gradlew clean build`

Отримаєте файл: build/libs/spring-ws-tomcat.war

## 3) Деплой на Tomcat 9

Скопіюйте WAR у `${CATALINA_HOME}/webapps/`:
`cp build/libs/spring-ws-tomcat.war $CATALINA_HOME/webapps/`

Запустіть Tomcat:
`$CATALINA_HOME/bin/startup.sh`

Перевірте, що контекст розгорнувся:
* у логах `${CATALINA_HOME}/logs/catalina.out`
* у браузері відкрийте
http://localhost:8080/spring-ws-tomcat/

## 4) Тест WebSocket

* Відкрийте http://localhost:8080/spring-ws-tomcat/.
* Натисніть Connect.
* В полі введення залиште hello і натисніть Send.

Маєте побачити в логу:
```
SEND: hello
RECV: PONG: hello
```
