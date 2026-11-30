package controller.ptContract;

import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PtContractDTO;
import model.service.PtContractManager;

public class ListPtContractController implements Controller {

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            // return "redirect:/user/login/form";      
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        String userId = UserSessionUtils.getLoginUserId(session);
        
        PtContractManager manager = PtContractManager.getInstance();
        
        List<PtContractDTO> contractList = manager.findContracts(userId);
        
        request.setAttribute("contractList", contractList);
////            request.setAttribute("curUserId", 
////                    UserSessionUtils.getLoginUserId(request.getSession()));     

        return "/ptContract/ptContractList.jsp";        
    }

}