package com.shop;

import com.shop.config.Config;
import java.io.File;
import java.nio.file.Files;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/** Запуск приложения во встроенном Tomcat: http://localhost:8080 */
public class Main {

    public static void main(String[] args) throws Exception {
        String host = Config.get("server.host");
        int port = Config.getInt("server.port", 8080);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("sport-shop-tomcat").toString());
        Connector connector = tomcat.getConnector();
        connector.setPort(port);
        connector.setProperty("address", host);
        connector.setURIEncoding("UTF-8");

        File webapp = new File("src/main/webapp").getAbsoluteFile();
        Context ctx = tomcat.addWebapp("", webapp.getPath());
        ctx.setParentClassLoader(Main.class.getClassLoader());

        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println("[sport-shop] Магазин запущен: http://" + (host.equals("0.0.0.0") ? "localhost" : host) + ":" + port);
        tomcat.getServer().await();
    }
}
