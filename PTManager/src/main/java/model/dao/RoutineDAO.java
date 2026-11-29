package model.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import service.dto.RoutineDTO;
import service.dto.RoutineItemDTO;
import service.dto.RoutinePlanDTO;
import model.mybatis.RoutineMapper;

public class RoutineDAO {
    private SqlSessionFactory sqlSessionFactory = createSqlSessionFactory();
    
    private SqlSessionFactory createSqlSessionFactory() {
        String resource = "mybatis/config/mybatis-config.xml"; 
        InputStream inputStream;
        try {
            inputStream = Resources.getResourceAsStream(resource);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
        return new SqlSessionFactoryBuilder().build(inputStream);
    }
    
    public RoutineDTO findRoutineById(int routineId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
                return sqlSession.getMapper(RoutineMapper.class)
                        .findRoutineById(routineId);
            }finally {sqlSession.close();}
     }
        
        public List<RoutineItemDTO> getAllRoutineItems(int routineId) {
            SqlSession sqlSession = sqlSessionFactory.openSession();
            
            try {
                // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class)
                    .getAllRoutineItems(routineId);
        }finally {sqlSession.close();}
    }
    public List<RoutinePlanDTO> getAllRoutinePlans(int routineId, int personalTrainingId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class)
                    .getAllRoutinePlans(routineId, personalTrainingId);
        }finally {sqlSession.close();}
    }
    
    public List<RoutineDTO> getAllRoutinesByRole(String userId, String role) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(RoutineMapper.class)
                    .getAllRoutinesByRole(userId, role);
        }finally {sqlSession.close();}
    }
    
    
    public Map<Integer, List<RoutineItemDTO>> getAllRoutineItemsByIds(List<Integer> routineIds) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
                return sqlSession.getMapper(RoutineMapper.class)
                        .getAllRoutineItemsByIds(routineIds);
            }finally {sqlSession.close();}
    }
    
    public List<String> getRoutineMembers(int routineId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
                 return sqlSession.getMapper(RoutineMapper.class)
                        .getRoutineMembers(routineId);
            }finally {sqlSession.close();}
    }
}