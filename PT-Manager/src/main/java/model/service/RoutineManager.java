package model.service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import model.dao.mybatis.RoutineRepository;
import model.dto.ExerciseCandidateDTO;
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
    
    // 생성
    public int createRoutine(RoutineDTO routine, List<Integer> exerciseList) throws SQLException {
        return routineRepo.createRoutine(routine, exerciseList);
    }
    public int createPlan(int ptContractId, List<RoutinePlanDTO> planList) throws SQLException {
        return routineRepo.createRoutinePlan(ptContractId, planList);
    }
    
//    public int update(Routine routine) throws SQLException, UserNotFoundException
    
    // 삭제
    public int deleteRoutine(int routineId, String userId) throws SQLException {
        RoutineDTO routine = routineRepo.findRoutineById(routineId);
        if (routine == null) {
            return 0;
        }
        // 권한 체크
        if (userId == null || !userId.equals(routine.getCreatorId())) {
            throw new IllegalStateException("해당 루틴을 삭제할 권한이 없습니다.");
        }
        
        return routineRepo.deleteRoutine(routineId, userId);
    }
    
    public int deleteRoutineItem(int routineItemId) throws SQLException {
        return routineRepo.deleteRoutineItem(routineItemId);
    }
    public int deleteRoutinePlan(int routineId, int ptContractId) {
        return routineRepo.deleteRoutinePlan(routineId, ptContractId);
    }
    
    // select
    public RoutineDTO findRoutine(int routineId) throws SQLException, RoutineNotFoundException {
        RoutineDTO routine = routineRepo.findRoutineById(routineId);
        if (routine == null) {
            throw new RoutineNotFoundException("루틴을 찾을 수 없습니다. id=" + routineId);
        }
        return routine;
    }    
    
    // 역할에 따라 생성 혹은 배정 루틴 조회
    public List<RoutineDTO> findRoutineList(String userId, String role) throws SQLException {
        List<RoutineDTO> routines = routineRepo.getAllRoutinesByRole(userId, role);

        for (RoutineDTO routine: routines) {
            routine.setItems(findRoutineItems(routine.getRoutineId()));
        }
        return routines;
    }
    
    // 루틴 아이템 조회
    public List<RoutineItemDTO> findRoutineItems(int routineId) throws SQLException {
        List<RoutineItemDTO>items = routineRepo.getAllRoutineItems(routineId);
        for (RoutineItemDTO item : items) {
            if (item.getbNames() != null)
                item.setBodyPartList(Arrays.asList(item.getbNames().split(",")));
        }
        return items;
    }
    // 루틴 계획 조회
    public List<RoutinePlanDTO> findRoutinePlans(int routineId, int personalTrainingId) throws SQLException {
        List<RoutinePlanDTO> plans = routineRepo.getAllRoutinePlans(routineId, personalTrainingId);
        for (RoutinePlanDTO plan : plans) {
            if (plan.getbNames() != null)
            	    plan.setBodyPartList(Arrays.asList(plan.getbNames().split(",")));
        }
        return plans;
    }
    
    // 루틴에 배정된 멤버 조회
    public List<Map<String, Object>> findRoutineMembers(int routineId, String trainerId) throws SQLException  {
        return routineRepo.getRoutineMembers(routineId, trainerId);
    }
    public int findRoutineMemberContractId(int routineId, String memberId) {
        return routineRepo.getRoutineMemberContractId(routineId, memberId);
    }
    
    // 모든 운동 조회
    public List<ExerciseCandidateDTO>getAllExcerises() throws SQLException {
        List<ExerciseCandidateDTO> exerciseList = routineRepo.getAllExcerises();
        for (ExerciseCandidateDTO exercise : exerciseList) {
            if (exercise.getbNames() != null)
                exercise.setBodyPartList(Arrays.asList(exercise.getbNames().split(",")));
        }
        return exerciseList;
    }
}