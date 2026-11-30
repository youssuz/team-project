package model.service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import model.dao.mybatis.RoutineRepository;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;
import model.service.exception.RoutineNotFoundException;

/*
 * 루틴 관리 API를 사용하는 개발자들이 직접 접근하게 되는 클래스.
 * RoutineDAO 등을 이용하여 데이터베이스 연동 및 처리 작업이 가능하도록 하며,
 * 데이터베이스의 데이터들을 이용하여 비지니스 로직을 수행하는 역할을 한다.
 * 비지니스 로직이 복잡한 경우에는 비지니스 로직만을 전담하는 클래스를 별도로 둘 수 있다.
*/

public class RoutineManager {
    private static RoutineManager routineMan = new RoutineManager();
    private RoutineRepository routineRepo;
    
    public RoutineManager() {
    		try {
    			routineRepo = new RoutineRepository();
        } catch (Exception e) {
            e.printStackTrace();
        }   
    }
    
    public static RoutineManager getInstance() {
        return routineMan;
    }
    
//    public int create(Routine routine) throws SQLException, ExistingRoutineException {
//        if (routineDAO.existingUser(routine.getRoutineName()) == true) {
//            throw new ExistingRoutineException(routine.getRoutineName() + "는 존재하는 루틴 이름입니다.");
//        }
//        return routineDAO.create(routine);
//    }
//    public int update(Routine routine) throws SQLException, UserNotFoundException
//    public int delete(String routineId) throws SQLException, UserNotFoundException
    
    public RoutineDTO findRoutine(int routineId) throws SQLException, RoutineNotFoundException {
        return routineRepo.findRoutineById(routineId);
    }    
    
    // 역할에 따라 생성 혹은 배정 루틴 조회
    public List<RoutineDTO> findRoutineList(String userId, String role) throws SQLException {
        List<RoutineDTO> routines = routineRepo.getAllRoutinesByRole(userId, role);
        
        // routines null 검사
        
        for (RoutineDTO routine: routines) {
            routine.setItems(findRoutineItems(routine.getRoutineId()));
        }
        return routines;
    }
    
    public List<RoutineItemDTO> findRoutineItems(int routineId) throws SQLException {
        List<RoutineItemDTO>items = routineRepo.getAllRoutineItems(routineId);
        for (RoutineItemDTO item : items) {
            if (item.getBNames() != null)
                item.setBodyPartList(Arrays.asList(item.getBNames().split(",")));
        }
        return items;
    }
    public List<RoutinePlanDTO> findRoutinePlans(int routineId, int personalTrainingId) throws SQLException {
        List<RoutinePlanDTO> plans = routineRepo.getAllRoutinePlans(routineId, personalTrainingId);
        for (RoutinePlanDTO plan : plans) {
            if (plan.getbNames() != null)
            	    plan.setBodyPartList(Arrays.asList(plan.getbNames().split(",")));
        }
        return plans;
    }
    public List<String> findRoutineMembers(int routineId) {
        return routineRepo.getRoutineMembers(routineId);
    }

}