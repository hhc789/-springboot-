package com.parking.interceptor;

import com.parking.common.RequireRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) return true;
        if (!(handler instanceof HandlerMethod)) return true;

        HandlerMethod hm = (HandlerMethod) handler;
        RequireRole methodAnno = hm.getMethodAnnotation(RequireRole.class);
        RequireRole classAnno = hm.getBeanType().getAnnotation(RequireRole.class);
        RequireRole anno = methodAnno != null ? methodAnno : classAnno;
        if (anno == null) return true;

        String roleCode = (String) request.getAttribute("roleCode");
        if (roleCode != null && Arrays.asList(anno.value()).contains(roleCode)) {
            return true;
        }

        writeForbidden(response);
        return false;
    }

    private void writeForbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"无权限访问\",\"data\":null}");
    }
}
