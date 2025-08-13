package com.ddm.common.server.http.server;

import BaseCommon.CommClass;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class HttpDispather implements HttpHandler {

    private Map<HttpMethod, MethodAdapater> methodAdapaters = new HashMap<>();

    public void init(String pack) throws Exception {
        Set<Class<?>> dealers = CommClass.getClasses(pack);

        for (Class<?> cs : dealers) {
            Object instance = null;
            for (Method method : cs.getMethods()) {
                RequestMapping mapping = method.getAnnotation(RequestMapping.class);
                if (mapping == null) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 2) {
                    throw new IllegalArgumentException("[" + method.getName() + "]不是固定2个参数");
                }
                if (params[0] != HttpRequest.class) {
                    throw new IllegalArgumentException("[" + method.getName() + "]第一个参数不是HttpRequest");
                }
                if (params[1] != HttpResponse.class) {
                    throw new IllegalArgumentException("[" + method.getName() + "]第二个参数不是HttpResponse");
                }
                if (instance == null) {
                    instance = CommClass.forName(cs.getName()).newInstance();
                }
                for (HttpMethod httpMethod : mapping.method()) {
                    if (methodAdapaters.get(httpMethod) == null) {
                        methodAdapaters.put(httpMethod, new MethodAdapater());
                    }
                    methodAdapaters.get(httpMethod).addAdapter(mapping.uri(), new HttpAdaperter(instance, method));
                }
            }
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HttpResponse response = new HttpResponse(exchange);
        SyncTaskManager.task(() -> {
            try {
                HttpMethod method = null;
                try {
                    String methodname = exchange.getRequestMethod().trim().toUpperCase();
                    method = HttpMethod.valueOf(methodname);

                } catch (Exception e) {
                    method = HttpMethod.GET;
                }
                MethodAdapater methodAdapater = methodAdapaters.get(method);
                if (methodAdapater == null) {
                    response.response(404, "File Not Found");
                    return;
                }
                HttpAdaperter adaperter = methodAdapater.getAdaperter(exchange.getRequestURI().getPath());
                if (adaperter == null) {

                    response.response(404, "File Not Found");
                    return;
                }
                HttpRequest request = new HttpRequest(exchange);
                
                System.out.println("request.getReuestURI() : "+request.getReuestURI());
                adaperter.invoke(request, response);
            } catch (Exception e) {
                Throwable cause = e.getCause();
                if (cause != null && cause instanceof RequestException) {
                    RequestException re = (RequestException) cause;
                    response.error(re.getCode(), re.getMessage());
                } else {
                    response.error(300001, "服务器发生未知错误，错误信息：%s", e.getMessage());
                }
            }
        });
    }
}
