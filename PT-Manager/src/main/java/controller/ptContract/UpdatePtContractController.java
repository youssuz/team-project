package controller.ptContract;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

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

public class UpdatePtContractController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(UpdatePtContractController.class);
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        
        PtContractManager contractMan = PtContractManager.getInstance();
        
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);
        
        int ptContractId = Integer.parseInt(request.getParameter("ptContractId"));
        PtContractDTO contract = contractMan.findPtContractByKey(Map.of("ptContractId", ptContractId));
        
        if (request.getMethod().equals("GET")) {    // GET request
            request.setAttribute("contract", contract);
            return "/ptContract/ptContractUpdateForm.jsp";
        }
        
        // POST request
        try {
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String dayOfTheWeek = request.getParameter("dayOfTheWeek");
            String trainingAtStr = request.getParameter("trainingAt");
            String note = request.getParameter("note");
            
            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);
            
            LocalDateTime trainingAt = null;
            if (trainingAtStr != null && !trainingAtStr.isBlank())
                trainingAt = startDate.atTime(LocalTime.parse(trainingAtStr));
            
            if (!startDate.isBefore(endDate)) {
                throw new IllegalArgumentException("시작일은 종료일보다 빨라야 합니다.");
            }
            
            PtContractDTO updateContract = new PtContractDTO(ptContractId, startDate, endDate, dayOfTheWeek, trainingAt, note, userId);
            log.debug("Update contract: {}", updateContract);
            
            contractMan.update(updateContract);
            
            return "redirect:/ptContract/list";
        } catch (Exception e) {
            e.printStackTrace();
            
            request.setAttribute("exception", e);
            request.setAttribute("contract", contract);
            return "/ptContract/ptContractUpdateForm.jsp";
        }
    }
}
