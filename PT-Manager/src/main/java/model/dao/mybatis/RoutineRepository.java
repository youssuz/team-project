package model.dao.mybatis;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import model.dao.mybatis.mapper.RoutineMapper;
import model.dto.ExerciseCandidateDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;

public class RoutineRepository {
    private SqlSessionFactory sqlSessionFactory = createSqlSessionFactory();
    
    private SqlSessionFactory createSqlSessionFactory() {
        String resource = "mybatis/mybatis-config.xml"; 
        InputStream inputStream;
        try {
            inputStream = Resources.getResourceAsStream(resource);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
        return new SqlSessionFactoryBuilder().build(inputStream);
    }
    
    /*루틴 id*/
    public RoutineDTO findRoutineById(int routineId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class).findRoutineById(routineId);
        } finally {
        		sqlSession.close();
        	}
     }
        
    /*루틴 id로 item 리스트*/
    public List<RoutineItemDTO> getAllRoutineItems(int routineId) {
    		SqlSession sqlSession = sqlSessionFactory.openSession();
            
    		try {
    			// mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
    			return sqlSession.getMapper(RoutineMapper.class).getAllRoutineItems(routineId);
        } finally {
        		sqlSession.close();
        	}
    }
    
    /*루틴id와 ptId로 plan 리스트*/
    public List<RoutinePlanDTO> getAllRoutinePlans(int routineId, int personalTrainingId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class).getAllRoutinePlans(routineId, personalTrainingId);
        } finally { 
        		sqlSession.close();
        	}
    }
    
    /*role에 따라 루틴 반환*/
    public List<RoutineDTO> getAllRoutinesByRole(String userId, String role, String keyword) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class).getAllRoutinesByRole(userId, role, keyword);
        } finally {
        		sqlSession.close();
        	}
    }
    
    /*루틴 배정 멤버 반환*/
    public List<Map<String, Object>>  getRoutineMembers(int routineId, String trainerId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
             return sqlSession.getMapper(RoutineMapper.class)
                        .getRoutineMembers(routineId, trainerId);
            }finally {sqlSession.close();}
    }
    public int getRoutineMemberContractId(int routineId, String memberId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
             return sqlSession.getMapper(RoutineMapper.class)
                        .getRoutineMemberContractId(routineId, memberId);
            }finally {sqlSession.close();}
    }
    
    /*모든 운동 리스트 반환*/
    public List<ExerciseCandidateDTO> getAllExcerises(){
       SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
             return sqlSession.getMapper(RoutineMapper.class)
                        .getAllExcerises();
            } catch(Exception e) {
                throw e;
            } finally {sqlSession.close();}
    }
    
    /* item이랑 routine이랑 같이 생성*/
    public int createRoutine(RoutineDTO routine, List<Integer> exerciseList) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            int result1 = mapper.createRoutine(routine);
            if (result1 <= 0) {
                sqlSession.rollback();
                return 0;
            }
            int itemCount = 0;
            if (exerciseList != null && !exerciseList.isEmpty()) {
                for (int i = 0; i < exerciseList.size(); i++) {
                    int inserted = mapper.createRoutineItem(i + 1, routine.getRoutineId(), exerciseList.get(i));
                    if (inserted <= 0) {
                        sqlSession.rollback();
                        return 0;
                    }
                    itemCount += inserted;
                }
            }
            sqlSession.commit();
            return result1 + itemCount;
        } catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    /* routinePlan 생성*/
    public int createRoutinePlan(int ptContractId, List<RoutinePlanDTO> planList) {
        if (planList == null || planList.isEmpty()) {
            return 0;
        }
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            int itemCount = 0;

            for (RoutinePlanDTO plan : planList) {
                int inserted = mapper.createRoutineItemPlan(ptContractId, plan);
                if (inserted != 1) {
                    sqlSession.rollback();
                    return 0;
                }
                itemCount += inserted;
            }
            sqlSession.commit();
            return itemCount;
        } catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }

    /* routine 수정 / 수정 루틴, 수정 아이템 리스트, 기존 운동에서 삭제된 아이템 리스트*/
    public int updateRoutine(RoutineDTO updateRoutine, List<RoutineItemDTO> newItemList, List<Integer> deleteItemIds) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            // 루틴 기본 정보 update
            int result = mapper.updateRoutine(updateRoutine);
            if (result <= 0) {
                sqlSession.rollback();
                return 0;
            }
            // 삭제된 운동 delete
            for (Integer itemId : deleteItemIds) {

                if (mapper.countItemReferences(itemId) > 0) {
                    throw new IllegalStateException("운동 계획이나 수행 기록이 있는 운동은 삭제할 수 없습니다.");
                }
                mapper.deleteRoutineItem(Map.of("routineItemId", itemId));
            }
            
            int sequence = 1;
            for (RoutineItemDTO item : newItemList) {
                if (item.getRoutineItemId() == null) { // 신규 운동 insert
                    mapper.createRoutineItem(sequence++, updateRoutine.getRoutineId(), item.getExerciseId());

                } else { // 기존 운동 sequence update
                    mapper.updateRoutineItemSequence(sequence++, item.getRoutineItemId());
                }
            }

            sqlSession.commit();
            return result;
        } catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    /* routineItemPlan 수정 */
    public int updateRoutinePlan(int ptContractId, List<RoutinePlanDTO> newPlanList) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            int itemCount = 0;

            for (RoutinePlanDTO plan : newPlanList) {
                int updated = mapper.updateRoutinePlan(ptContractId, plan);
                if (updated <= 0) {
                    sqlSession.rollback();
                    return 0;
                }
                itemCount += updated;
            }
            sqlSession.commit();
            return itemCount;
        } catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}        
    }
    
    /*plan - item - routine 삭제*/
    public int deleteRoutine(int routineId, String creatorId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            mapper.deleteRoutineItemPlans(Map.of("routineId", routineId));
            mapper.deleteRoutineItem(Map.of("routineId", routineId));
            
            int deleted = mapper.deleteRoutine(routineId, creatorId);
            
            if (deleted != 1) {
                sqlSession.rollback();
                return 0;
            }
            sqlSession.commit();
            return deleted;
        } catch(RuntimeException e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    // itemId로 plan - item 삭제
    public int deleteRoutineItem(int routineItemId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            mapper.deleteRoutinePlanByItemId(routineItemId);
            
            int deleted = mapper.deleteRoutineItem(Map.of("routineItemId", routineItemId));
            if (deleted != 1) {
                sqlSession.rollback();
                return 0;
            }
            sqlSession.commit();
            return deleted;
        } catch(RuntimeException e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    // routineId + ptContractId / ptContractId 배정 삭제
    public int deleteRoutinePlans(Map<String, Object> param) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        RoutineMapper mapper = sqlSession.getMapper(RoutineMapper.class);
        try {
            int deleted = mapper.deleteRoutineItemPlans(param);
            
            if (deleted == 0) {
                sqlSession.rollback();
                return 0;
            }
            sqlSession.commit();
            return deleted;
        } catch(RuntimeException e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
}