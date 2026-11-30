package model.dao.mybatis;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.*;

import model.dao.mybatis.mapper.PtContractMapper;
import model.dto.PtContractDTO;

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

    public PtContractDTO findPtContractById(int ptContractId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(PtContractMapper.class)
                    .findPtContractById(ptContractId);
        }finally {sqlSession.close();}
    }

    public List<PtContractDTO> getAllContractsByRole(String userId, String role) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            // mapped statement에 parameter setting 질의 실행, 결과 객체 생성, 반환
            return sqlSession.getMapper(PtContractMapper.class)
                    .getAllContractsByRole(userId, role);
        }finally {sqlSession.close();}
    }
    
    public int countPtRelation(String trainerId, String memberId) {
        SqlSession sqlSession = sqlSessionFactory.openSession();
        
        try {
            int result = sqlSession.getMapper(PtContractMapper.class)
                    .countPtRelation(trainerId, memberId);
            return result;
        } finally {sqlSession.close();}
    }
}
