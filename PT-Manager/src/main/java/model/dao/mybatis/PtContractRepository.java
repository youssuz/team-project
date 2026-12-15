package model.dao.mybatis;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.*;

import model.dao.mybatis.mapper.AccountMapper;
import model.dao.mybatis.mapper.PtContractMapper;
import model.dao.mybatis.mapper.RoutineMapper;
import model.dto.PtContractDTO;
import model.dto.TrainerDTO;

public class PtContractRepository {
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

    public PtContractDTO getPtContractByKey(Map<String, Object> param) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(PtContractMapper.class)
                    .getPtContractByKey(param);
        }finally {sqlSession.close();}
    }

    public List<PtContractDTO> getAllContracts(String trainerId, String memberId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(PtContractMapper.class)
                    .getAllContracts(trainerId, memberId);
        } finally {sqlSession.close();}
    }
    
    public List<PtContractDTO> getAllActiveContracts(String trainerId, String memberId) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
    	
    	try {
    		return sqlSession.getMapper(PtContractMapper.class).getAllActiveContracts(trainerId, memberId);
    	} finally {
    		sqlSession.close();
    	}
    }
    
    public int countPtRelation(String trainerId, String memberId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            return sqlSession.getMapper(PtContractMapper.class)
                    .countPtRelation(trainerId, memberId);
        } finally {sqlSession.close();}
    }

    public String getMemberNameByptContractId(int ptContractId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            return sqlSession.getMapper(PtContractMapper.class)
                    .getMemberNameByptContractId(ptContractId);
        } finally {sqlSession.close();}
    }
    public TrainerDTO getTrainerById(String trainerId) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(PtContractMapper.class).selectTrainerById(trainerId);
		} finally {
			sqlSession.close();
		}
	}
    
    public int create(PtContractDTO contract) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            int result = sqlSession.getMapper(PtContractMapper.class)
                    .createContract(contract);
            //회원 역할 변경
            if (result > 0) {
                sqlSession.getMapper(AccountMapper.class).updateRole(contract.getMemberId());
                sqlSession.commit();}
            else {sqlSession.rollback();}
            return result;
        }  catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    public int update(PtContractDTO contract) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            int result = sqlSession.getMapper(PtContractMapper.class)
                    .updateContract(contract);
            sqlSession.commit();
            return result;
        }  catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
    
    /* routinePlan과 ptContract 함께 삭제*/
    public int delete(int ptContractId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // routinePlan 삭제
            sqlSession.getMapper(RoutineMapper.class).deleteRoutineItemPlans(Map.of("ptContractId", ptContractId));
            int result = sqlSession.getMapper(PtContractMapper.class)
                    .deleteContract(ptContractId);
            if (result > 0) {
                sqlSession.commit();}
            else {sqlSession.rollback();}
            return result;
        }  catch(Exception e) {
            sqlSession.rollback();
            throw e;
        } finally {sqlSession.close();}
    }
}
