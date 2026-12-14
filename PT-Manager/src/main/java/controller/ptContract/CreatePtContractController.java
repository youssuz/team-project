package controller.ptContract;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.AccountDTO;
import model.dto.PtContractDTO;
import model.service.PtContractManager;
import model.service.UserManager;
import model.service.exception.UserNotFoundException;

public class CreatePtContractController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(CreatePtContractController.class);
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        
        PtContractManager contractMan = PtContractManager.getInstance();
        UserManager userMan = UserManager.getInstance();
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);

        LocalDate startDate = LocalDate.now();
        request.setAttribute("startDate", startDate);
        if (request.getMethod().equals("GET")) {    // GET request
            return "/ptContract/ptContractForm.jsp";
        }

        // member id 찾기
        AccountDTO member = null;
        if ("searchMember".equals(request.getParameter("actionType"))) {
            String searchId = request.getParameter("memberIdQuery");
            try {
                if (searchId != null && !searchId.trim().isEmpty()) {
                    member = userMan.findMemberAccount(searchId.trim());
                }
                if (member != null) {
                    request.setAttribute("foundMember", member);
                }

            } catch(UserNotFoundException e) {
                request.setAttribute("memberException", e);
            } catch(Exception e) {
                request.setAttribute("exception", e);
            }
            return "/ptContract/ptContractForm.jsp";
        }
        
        // POST request
        try {
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String dayOfTheWeek = request.getParameter("dayOfTheWeek");
            String trainingAtStr = request.getParameter("trainingAt");
            String note = request.getParameter("note");
            String memberId = request.getParameter("memberId");
            startDate = LocalDate.parse(startDateStr);
            
            LocalDate endDate = LocalDate.parse(endDateStr);
            
            LocalDateTime trainingAt = null;
            if (trainingAtStr != null && !trainingAtStr.isBlank())
                trainingAt = startDate.atTime(LocalTime.parse(trainingAtStr));
            
            if (!startDate.isBefore(endDate)) {
                throw new IllegalArgumentException("시작일은 종료일보다 빨라야 합니다.");
            }
            PtContractDTO contract = new PtContractDTO(startDate, endDate, dayOfTheWeek, trainingAt, note, userId, memberId);
            log.debug("Create contract: {}", contract);
            
            contractMan.create(contract);
            
            return "redirect:/ptContract/list";
        } catch (Exception e) {
            e.printStackTrace();
            
            request.setAttribute("exception", e);
            return "/ptContract/ptContractForm.jsp";
        }
    }
}
