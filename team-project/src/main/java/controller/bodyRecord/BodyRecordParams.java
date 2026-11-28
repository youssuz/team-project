package controller.bodyRecord;

import java.sql.Date;

import jakarta.servlet.http.HttpServletRequest;
import service.dto.BodyRecordDTO;

/** 신체 기록 폼 파라미터 → BodyRecordDTO 변환 (등록/수정 공통) */
class BodyRecordParams {

    /** 폼 값으로 DTO 생성. 형식이 틀리면 IllegalArgumentException (메시지는 화면에 그대로 표시됨) */
    static BodyRecordDTO toDTO(HttpServletRequest req, String userId) {
        BodyRecordDTO r = new BodyRecordDTO();
        r.setMemberId(userId);
        r.setMeasureDate(toDate(req.getParameter("measureDate")));
        r.setWeight(toDouble(req.getParameter("weight"), "체중"));
        r.setMuscleMass(toDouble(req.getParameter("muscleMass"), "골격근량"));
        r.setBodyFatRate(toDouble(req.getParameter("bodyFatRate"), "체지방률"));
        return r;
    }

    static Date toDate(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Date.valueOf(s.trim()); // yyyy-MM-dd (input type="date" 형식)
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("날짜 형식이 올바르지 않습니다.");
        }
    }

    static Double toDouble(String s, String label) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Double.valueOf(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + "은(는) 숫자로 입력하세요.");
        }
    }

    /** bodyId 파라미터. 없거나 숫자가 아니면 -1 */
    static int toBodyId(HttpServletRequest req) {
        try {
            return Integer.parseInt(req.getParameter("bodyId"));
        } catch (Exception e) {
            return -1;
        }
    }
}