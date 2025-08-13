package com.ddm;

import bsh.EvalError;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.core.server.GameServer;
import org.springframework.boot.Banner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;

@SpringBootApplication(exclude = {JacksonAutoConfiguration.class, GsonAutoConfiguration.class})
public class Application implements CommandLineRunner {
    public static void main(String[] args)  {
        SpringApplication springApplication = new SpringApplication(Application.class);
        springApplication.setWebApplicationType(WebApplicationType.NONE);
        springApplication.setBannerMode(Banner.Mode.OFF);
        SpringApplication.run(Application.class, args);

    }

    @Override
    public void run(String... args) throws Exception {
        GameServer app = new GameServer();
        try {
            app.startup(args);
        } catch (Exception e) {
            CommLogD.error("GameServer startup error", e);
            throw new RuntimeException(e);
        }
    }
}
