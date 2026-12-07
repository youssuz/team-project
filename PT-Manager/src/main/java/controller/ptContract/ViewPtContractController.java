package controller.ptContract;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.Trainer;
import model.dto.PtContractDTO;
import model.service.PtContractManager;

public class ViewPtContractController implements Controller {

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            // return "redirect:/user/login/form";      
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        String userId = UserSessionUtils.getLoginUserId(session); // PTMEMBER
        request.setAttribute("curUserId", userId);
        PtContractManager manager = PtContractManager.getInstance();
        
        try {
            Map<String, Object> param = Map.of("memberId", userId);
            PtContractDTO contract = manager.findPtContractByKey(param);
            
            // 다음 수업
            LocalDateTime nextClassDate = manager.findNextClassDate(contract.getDayOfTheWeek(), contract.getTrainingAt());
            String nextClassDateFormatted = DateTimeFormatter.ofPattern("MM'월' dd'일' (E) HH:mm", Locale.KOREAN).format(nextClassDate);
            // 트레이너 정보
            Trainer trainer = manager.getTrainerInfo(contract.getTrainerId());
            
            request.setAttribute("contract", contract);
            request.setAttribute("nextClassDate", nextClassDate);    
            request.setAttribute("nextClassDateFormatted", nextClassDateFormatted);
            request.setAttribute("trainer", trainer);
        } catch (Exception e) {
            request.setAttribute("exception", e);
        }
        

        return "/ptContract/ptContractView.jsp";        
    }

}