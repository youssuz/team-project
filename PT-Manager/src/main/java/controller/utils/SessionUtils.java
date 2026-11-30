package controller.utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionUtils {
    public static final String USER_ID = "userId";

    public static String getLoginUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object id = (session == null) ? null : session.getAttribute(USER_ID);
        return (id != null) ? id.toString() : null;
    }

    public static boolean isPost(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod());
    }
}