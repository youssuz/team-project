package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 모든 요청(/)을 받아 RequestMapping에서 찾은 컨트롤러로 넘기는 Front Controller */
public class DispatcherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private RequestMapping rm;

    @Override
    public void init() throws ServletException {
        rm = new RequestMapping();
        rm.initMapping();
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String servletPath = request.getServletPath();

        Controller controller = rm.findController(servletPath);
        if (controller == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "등록되지 않은 요청입니다: " + servletPath);
            return;
        }

        try {
            String uri = controller.execute(request, response);
            if (uri == null) return; // 컨트롤러가 직접 응답한 경우

            if (uri.startsWith("redirect:")) {
                response.sendRedirect(request.getContextPath() + uri.substring("redirect:".length()));
            } else {
                request.getRequestDispatcher(uri).forward(request, response);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}