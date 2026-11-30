package controller.routine;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.service.RoutineManager;

public class ListRoutineController implements Controller{
    // private static final int countPerPage = 100; // 한 화면에 출력할 사용자 수

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
//        if (!UserSessionUtils.hasLogined(request.getSession())) {
//            // return "redirect:/user/login/form";      
//            return "redirect:/user/login";      // login form 요청으로 redirect
//        }
        
        /*
        String currentPageStr = request.getParameter("currentPage");    
        int currentPage = 1;
        if (currentPageStr != null && !currentPageStr.equals("")) {
            currentPage = Integer.parseInt(currentPageStr);
        }       
        */
        
        RoutineManager manager = RoutineManager.getInstance();
        
        String userId = "trainer01";
        String role = "trainer";
        boolean canCreateRoutine = true;
        if (role.equals("ptMember"))
                canCreateRoutine = false;
        
        List<RoutineDTO> routineList = manager.findRoutineList(userId, role); 
        // List<User> userList = manager.findUserList(currentPage, countPerPage);

        Map<Integer, Integer> itemCounts = new HashMap<>(); // routine 당 item 갯수
        Map<Integer, List<String>> bodyPartsByRoutine = new HashMap<>(); // routine 당 운동 부위
        
        for (RoutineDTO routine : routineList) {
            int routineId = routine.getRoutineId();
            List<RoutineItemDTO> items = routine.getItems();
            if (items == null)
                continue;
            
            itemCounts.put(routineId, items.size());
            
            Set<String> bodyParts = new LinkedHashSet<>();
            for (RoutineItemDTO item : items) {
                if (item.getBodyPartList() != null)
                    bodyParts.addAll(item.getBodyPartList());
            }
            bodyPartsByRoutine.put(routineId, List.copyOf(bodyParts));
        }
        

        // userList 객체와 현재 로그인한 사용자 ID를 request에 저장하여 전달
        request.setAttribute("routineList", routineList);
        request.setAttribute("canCreateRoutine", canCreateRoutine);
        request.setAttribute("itemCounts", itemCounts);
        request.setAttribute("bodyPartsByRoutine", bodyPartsByRoutine);
//        request.setAttribute("curUserId", 
//                UserSessionUtils.getLoginUserId(request.getSession()));     

        // 사용자 리스트 화면으로 이동(forwarding)
        return "/routine/routineList.jsp";        
    }

}