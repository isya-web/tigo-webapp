# TIGO on Render: Java 8 + Tomcat 9
FROM tomcat:9.0-jdk8-temurin

ENV PORT=10000
ENV JAVA_OPTS="-Xms64m -Xmx256m"
ENV LANG=C.UTF-8

COPY docker/server.xml /usr/local/tomcat/conf/server.xml
COPY web/ /usr/local/tomcat/webapps/ROOT/
COPY src/java/ /tmp/src/

# Libraries that GlassFish has but Tomcat does not, plus the Postgres driver
ADD https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.4/postgresql-42.7.4.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/
ADD https://repo1.maven.org/maven2/javax/servlet/jstl/1.2/jstl-1.2.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/
ADD https://repo1.maven.org/maven2/com/sun/mail/javax.mail/1.6.2/javax.mail-1.6.2.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/

# Compile the Java files
RUN mkdir -p webapps/ROOT/WEB-INF/classes \
 && find /tmp/src -name "*.java" > /tmp/files.txt \
 && javac -encoding UTF-8 -source 1.8 -target 1.8 \
      -cp "lib/*:webapps/ROOT/WEB-INF/lib/*" \
      -d webapps/ROOT/WEB-INF/classes @/tmp/files.txt \
 && rm -rf /tmp/src /tmp/files.txt

CMD ["sh", "-c", "export CATALINA_OPTS=\"-DPORT=$PORT\"; exec catalina.sh run"]
