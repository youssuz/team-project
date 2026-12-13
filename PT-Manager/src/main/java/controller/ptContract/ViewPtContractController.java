package controller.ptContract;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PtContractDTO;
import model.dto.TrainerDTO;
import model.service.PtContractManager;

public class ViewPtContractController implements Controller {

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        String userId = UserSessionUtils.getLoginUserId(session); // PTMEMBER
        request.setAttribute("curUserId", userId);
        PtContractManager manager = PtContractManager.getInstance();
        
        try {
            List<PtContractDTO> contractList = manager.findContractList(null, userId); // memberId로 조회
            
            // 다음 수업
            if (contractList != null && !contractList.isEmpty()) {
                PtContractDTO first = contractList.getFirst();
             // 트레이너 정보
                TrainerDTO trainer = manager.getTrainerInfo(first.getTrainerId());
                request.setAttribute("trainer", trainer);
                if ("ACTIVE".equals(first.getStatus())) {
                    PtContractDTO nextContract = first;
                    LocalDateTime nextClassDate = manager.findNextClassDate(nextContract.getDayOfTheWeek(), nextContract.getTrainingAt());
                    String nextClassDateFormatted = DateTimeFormatter.ofPattern("MM'월' dd'일' (E) HH:mm", Locale.KOREAN).format(nextClassDate);
                    
                    request.setAttribute("nextContract", nextContract);  
                    request.setAttribute("nextClassDateFormatted", nextClassDateFormatted);
                }
            }
            
            request.setAttribute("contractList", contractList);
        } catch (Exception e) {
            request.setAttribute("exception", e);
        }

        return "/ptContract/ptContractView.jsp";        
    }

}