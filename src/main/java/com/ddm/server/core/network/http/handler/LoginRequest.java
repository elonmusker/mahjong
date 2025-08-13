package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.server.core.server.ServerConfig;

import java.io.File;

public class LoginRequest {

    @RequestMapping(uri = "/game/loginkey/index")
    public void index(HttpRequest request, HttpResponse response) {
        response.response(new File("configs/server/httpserver/login.html"));
    }

    @RequestMapping(uri = "/game/loginkey/refresh")
    public void create(HttpRequest request, HttpResponse response) {
        response.response("{\"loginKey\":" + ServerConfig.refreshLoginKey() + "}");
    }

    @RequestMapping(uri = "/game/loginkey/get")
    public void get(HttpRequest request, HttpResponse response) {
        response.response("{\"loginKey\":" + ServerConfig.getLoginKey() + "}");
    }
}
