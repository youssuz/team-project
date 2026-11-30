package controller.utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionUtils {
    public static final String USER_ID = "userId";

    /**
     * TODO: 로그인 기능이랑 합치면 null로 바꾸기 또는 삭제?
     * 화면 테스트하려고 만든값임
     */
    private static final String DEV_USER_ID = "testuser";

    public static String getLoginUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object id = (session == null) ? null : session.getAttribute(USER_ID);
        return (id != null) ? id.toString() : DEV_USER_ID;
    }

    public static boolean isPost(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod());
    }
}