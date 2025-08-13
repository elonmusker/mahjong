package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;

import java.io.File;

public class TestPHPRequest {

    @RequestMapping(uri = "/game/test/index")
    public void index(HttpRequest request, HttpResponse response) {
        response.response(new File("configs/server/httpserver/test.html"));
    }
}
